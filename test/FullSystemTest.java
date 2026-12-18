import relief.InventoryService;
import relief.InventoryRepository;
import relief.ReliefRequest;
import relief.ReliefRequestFacade;
import relief.dispatch.DispatchRequest;
import relief.dispatch.MatchingEngine;
import relief.dispatch.Skill;
import relief.dispatch.Urgency;
import relief.dispatch.Volunteer;
import relief.donations.Donation;
import relief.donations.DonationRepository;
import relief.donations.DonationService;
import relief.donations.FoodPackageBuilder;
import relief.donations.AidItem;
import relief.donations.AidPackage;
import relief.donations.AidPackageDirector;
import relief.notify.PartnerNotifier;
import relief.notify.ReliefEvent;
import relief.notify.ReliefEventPublisher;
import relief.notify.ReportService;
import relief.notify.ShortageEscalator;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;

/**
 * Full end-to-end test of the Community Relief System.
 * Covers every module and every implemented pattern on one fresh database.
 */
public class FullSystemTest {

    private static int passed = 0, failed = 0;

    public static void main(String[] args) throws Exception {
        Path db = Files.createTempFile("full-test", ".db");
        Files.deleteIfExists(db); // fresh database

        ReliefEventPublisher publisher = new ReliefEventPublisher();
        PartnerNotifier partners = new PartnerNotifier(Arrays.asList(
            ReliefEvent.Kind.REQUEST_SUBMITTED,
            ReliefEvent.Kind.REQUEST_PROCESSED,
            ReliefEvent.Kind.DONATION_RECEIVED,
            ReliefEvent.Kind.DELIVERY_DONE));
        publisher.subscribe(partners);
        ShortageEscalator escalator = new ShortageEscalator(5);
        publisher.subscribe(escalator);

        ReliefRequestFacade requests = new ReliefRequestFacade(db, publisher);
        InventoryService inventory = new InventoryService(new InventoryRepository(db));
        DonationService donations = new DonationService(new DonationRepository(db), inventory, publisher);
        ReportService reports = new ReportService(inventory, requests, publisher, partners, escalator);

        // === 1. Requests: Factory Method + Facade ===
        section("1. Assistance Requests (Factory Method + Facade)");
        ReliefRequest food = requests.submitRequest(ReliefRequest.Type.FOOD, "Al-Amal Family", "Weekly food box");
        ReliefRequest medical = requests.submitRequest(ReliefRequest.Type.MEDICAL, "Hope Center", "First aid kits");
        ReliefRequest shelter = requests.submitRequest(ReliefRequest.Type.SHELTER, "Civic Shelter Org", "10 blankets + mats");
        check("3 requests submitted", requests.listRequests().size() == 3);
        check("types are distinct", food.type() == ReliefRequest.Type.FOOD
            && medical.type() == ReliefRequest.Type.MEDICAL
            && shelter.type() == ReliefRequest.Type.SHELTER);
        check("validation rejects empty beneficiary", expectError(() -> { requests.submitRequest(ReliefRequest.Type.FOOD, " ", "x"); }));
        requests.processRequest(food.id);
        check("request processed", requests.listRequests().get(2).status == ReliefRequest.Status.PROCESSED);
        check("event published to partners", partners.getCount() == 4); // 3 submitted + 1 processed

        // === 2. Donations with expiration (Member 6 addition) ===
        section("2. Donations with expiration dates");
        Donation d1 = donations.registerDonation("Tarek", "Rice", 100, "2027-05-31");
        Donation d2 = donations.registerDonation("Nour", "Flour", 40, "2026-08-15");
        Donation d3 = donations.registerDonation("Sara", "Bandages", 200, "");
        check("3 donations registered", donations.getAllDonations().size() == 3);
        check("expiration stored", "2027-05-31".equals(d1.getExpirationDate()));
        donations.verifyDonation(d1);
        donations.verifyDonation(d2);
        donations.verifyDonation(d3);
        check("verified donations are VERIFIED", d1.getStatus().name().equals("VERIFIED"));

        // === 3. Verified donations joined stock (Member 6 integration) ===
        section("3. Donation -> Inventory integration");
        long riceId = inventory.findOrCreateItem("Rice");
        long flourId = inventory.findOrCreateItem("Flour");
        check("Rice quantity in stock = 100", inventory.getItemQuantity(riceId) == 100);
        check("Flour quantity in stock = 40", inventory.getItemQuantity(flourId) == 40);
        check("findOrCreateItem reuses existing id", inventory.findOrCreateItem("Rice") == riceId);

        // === 4. Composite: warehouse hierarchy + report ===
        section("4. Inventory Composite + Inventory Report");
        long wh = inventory.createWarehouse("Central Warehouse");
        long sec = inventory.createSection(wh, "Dry Goods");
        long loc = inventory.createLocation(sec, "Shelf A1");
        inventory.updateStock(riceId, 150); // moved into managed stock view via update path
        check("total inventory counts verified items", inventory.getTotalInventory() >= 100 + 40 + 200);
        String invReport = reports.inventoryReport();
        check("report shows warehouse tree", invReport.contains("Central Warehouse")
            && invReport.contains("Dry Goods") && invReport.contains("Rice"));

        // === 5. Builder: aid package from stock ===
        section("5. Aid Package (Builder + Director)");
        AidPackageDirector director = new AidPackageDirector();
        List<AidItem> items = new ArrayList<>();
        items.add(new AidItem(riceId, "Rice", 20));
        items.add(new AidItem(flourId, "Flour", 10));
        AidPackage pack = new PackagePrepHelper(director, inventory).prepare(new FoodPackageBuilder(), items);
        check("package built with 2 item lines", pack.getItems().size() == 2);
        check("stock reserved by preparation (Rice 150->130)", inventory.getItemQuantity(riceId) == 130);
        check("stock reserved by preparation (Flour 40->30)", inventory.getItemQuantity(flourId) == 30);
        check("over-reservation rejected", expectISE(() ->
            new PackagePrepHelper(director, inventory).prepare(new FoodPackageBuilder(),
                List.of(new AidItem(flourId, "Flour", 9999)))));

        // === 6. Volunteer dispatch: Strategy ===
        section("6. Volunteer Matching (Strategy)");
        Volunteer v1 = new Volunteer("V001", "Amal", EnumSet.of(Skill.LOGISTICS), true);
        Volunteer v2 = new Volunteer("V002", "Bilal", EnumSet.of(Skill.MEDICAL_AID), true);
        DispatchRequest dr = new DispatchRequest("R-1", "Deliver medical kit",
            EnumSet.of(Skill.MEDICAL_AID), Urgency.HIGH);
        MatchingEngine engine = new MatchingEngine(
            new relief.dispatch.VolunteerMatchingService(new relief.dispatch.SkillBasedMatchingStrategy()));
        relief.dispatch.MatchingResult result = engine.runMatching(List.of(v1, v2), List.of(dr));
        List<relief.dispatch.VolunteerAssignment> assignments = engine.createAssignments(result);
        check("medical request matched to Bilal", !assignments.isEmpty()
            && assignments.get(0).getVolunteer().getName().equals("Bilal"));

        // === 7. Notifications & Reports (Member 6 - Observer) ===
        section("7. Notifications, Shortages & Reports (Observer)");
        publisher.publish(new ReliefEvent(ReliefEvent.Kind.STOCK_LOW, "Item Flour has 3 left"));
        publisher.publish(new ReliefEvent(ReliefEvent.Kind.STOCK_LOW, "Item Rice has 9 left"));
        check("escalator raised alert only for level<=5", escalator.getAlerts().size() == 1
            && escalator.getAlerts().get(0).contains("Flour"));
        check("partner notifier saw donation events", partners.getCount() >= 5);
        String full = reports.fullReport();
        check("pending requests report shows 2 pending", full.contains("Pending count: 2"));
        check("notifications report lists events", reports.notificationsReport().contains("DONATION_RECEIVED"));
        check("shortage alert appears in report", reports.notificationsReport().contains("SHORTAGE ALERT"));

        System.out.println();
        System.out.println("=================================");
        System.out.println("RESULT: " + passed + " passed, " + failed + " failed");
        System.out.println("=================================");
        if (failed > 0) System.exit(1);
    }

    // thin wrapper so package-private preparation logic is reachable from the test
    static class PackagePrepHelper {
        private final AidPackageDirector director;
        private final InventoryService inventory;
        PackagePrepHelper(AidPackageDirector director, InventoryService inventory) {
            this.director = director; this.inventory = inventory;
        }
        AidPackage prepare(relief.donations.AidPackageBuilder builder, List<AidItem> items) {
            relief.donations.PackagePreparationService svc =
                new relief.donations.PackagePreparationService(director, inventory);
            return svc.preparePackage(builder, items);
        }
    }

    static void section(String t) { System.out.println("\n--- " + t + " ---"); }
    static void check(String name, boolean ok) {
        if (ok) { passed++; System.out.println("  [PASS] " + name); }
        else    { failed++; System.out.println("  [FAIL] " + name); }
    }
    static boolean expectIAE(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException e) { return true; }
    }
    interface ThrowingAction { void run() throws Exception; }
    static boolean expectError(ThrowingAction a) {
        try { a.run(); return false; } catch (IllegalArgumentException e) { return true; }
        catch (Exception e) { return false; }
    }
    static boolean expectISE(Runnable r) {
        try { r.run(); return false; } catch (RuntimeException e) { return true; }
    }
}
