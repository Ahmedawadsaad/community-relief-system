import relief.ReliefRequest;
import relief.RequestData;
import relief.Warehouse;
import relief.InventoryComponent;
import relief.allocation.AllocationLine;
import relief.allocation.AllocationPlan;
import relief.allocation.AllocationPolicy;
import relief.allocation.FairSharePolicy;
import relief.allocation.FifoPolicy;
import relief.allocation.UrgencyFirstPolicy;
import relief.app.DemoData;
import relief.app.ReliefCoordinator;
import relief.app.ReliefSystem;
import relief.app.SecuredOperations;
import relief.audit.AuditEntry;
import relief.delivery.Delivery;
import relief.dispatch.SkillBasedMatchingStrategy;
import relief.dispatch.Skill;
import relief.dispatch.Urgency;
import relief.intake.PartnerRecordSources;
import relief.kits.KitComponent;
import relief.kits.KitDefinition;
import relief.notify.ReliefEvent;
import relief.people.PartnerOrganization;
import relief.people.Role;
import relief.people.UserAccount;
import relief.people.UserSession;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class PatternScenarios {
    private static int passed = 0, failed = 0;

    public static void main(String[] args) throws Exception {
        Path db = Files.createTempFile("scenarios", ".db");
        Files.deleteIfExists(db);
        ReliefSystem system = new ReliefSystem(db);
        DemoData.seedIfEmpty(system);
        ReliefCoordinator coordinator = new ReliefCoordinator(system);
        SecuredOperations sara = signIn(system, coordinator, "sara");

        long kitchen = partnerId(system, "Riverside Community Kitchen");
        long hopeBridge = partnerId(system, "Hope Bridge Shelter Network");

        section("1. Factory Method - each request type creates its own product");
        ReliefRequest hygiene = system.getRequests().submitRequest(ReliefRequest.Type.HYGIENE,
            new RequestData(kitchen, "Scenario Family", "Test", Urgency.HIGH, 2, "", 2));
        check("HYGIENE request is a hygiene product", hygiene.type() == ReliefRequest.Type.HYGIENE);
        check("default item comes from the product", hygiene.getItemName().equals("Hygiene Kit"));
        check("required skill comes from the product", hygiene.requiredSkill() == Skill.HYGIENE_SUPPORT);

        section("2. Builder - kits are built from components and stock is reserved");
        int soapBefore = qty(system, "Soap Bar");
        int kitsBefore = qty(system, "Hygiene Kit");
        sara.assembleKits("Hygiene Kit", 2);
        check("4 soap bars used", qty(system, "Soap Bar") == soapBefore - 4);
        check("2 hygiene kits added", qty(system, "Hygiene Kit") == kitsBefore + 2);
        check("cannot build more kits than the stock allows", fails(() -> sara.assembleKits("Shelter Kit", 999)));
        check("failed build rolled back blankets", qty(system, "Blanket") == 22);

        section("3. Prototype - a kit definition is copied into a variant");
        KitDefinition copy = sara.duplicateKit("Family Food Kit", "Large Family Food Kit");
        KitDefinition original = find(sara.listKits(), "Family Food Kit");
        check("copy has the same contents", copy.getComponents().size() == original.getComponents().size());
        KitDefinition bigger = copy.withComponent(new KitComponent("Rice (1kg)", 2));
        check("changing the copy does not change the original",
            bigger.getComponents().size() == original.getComponents().size() + 1
                && find(sara.listKits(), "Family Food Kit").getComponents().size() == original.getComponents().size());

        section("4. Composite - warehouse totals come from the whole tree");
        Warehouse main = system.getInventory().getAllWarehouses().get(0);
        int sum = 0;
        for (InventoryComponent child : main.getChildren()) {
            sum += child.getTotalQuantity();
        }
        check("warehouse total = sum of its sections", main.getTotalQuantity() == sum);
        check("leaf items have no children", main.getChildren().get(0).getChildren().get(0)
            .getChildren().get(0).getChildren().isEmpty());

        section("5. Adapter - partners send records in different formats");
        List<String> csv = sara.importPartnerRecords(kitchen,
            PartnerRecordSources.sample(PartnerOrganization.RecordFormat.CSV));
        List<String> kv = sara.importPartnerRecords(hopeBridge,
            PartnerRecordSources.sample(PartnerOrganization.RecordFormat.KEY_VALUE));
        check("CSV records imported", csv.size() == 2 && csv.get(0).startsWith("Imported"));
        check("key:value records imported", kv.size() == 2 && kv.get(1).startsWith("Imported"));

        section("6. Chain of Responsibility - intake and review checks");
        check("required field check", fails(() -> sara.submitRequest(ReliefRequest.Type.FOOD,
            new RequestData(kitchen, "", "x", Urgency.LOW, 1, "", 1))));
        check("eligibility check (too many kits for household)", fails(() -> sara.submitRequest(ReliefRequest.Type.SHELTER,
            new RequestData(kitchen, "Big Ask", "x", Urgency.LOW, 1, "", 5))));
        sara.setPartnerActive(kitchen, false);
        check("inactive partner check", fails(() -> sara.submitRequest(ReliefRequest.Type.FOOD,
            new RequestData(kitchen, "Someone", "x", Urgency.LOW, 1, "", 1))));
        sara.setPartnerActive(kitchen, true);
        ReliefRequest dup = system.getRequests().submitRequest(ReliefRequest.Type.HYGIENE,
            new RequestData(kitchen, "Scenario Family", "again", Urgency.LOW, 2, "", 1));
        String duplicateMessage = "";
        try {
            sara.approveRequest(dup.getId());
        } catch (IllegalArgumentException e) {
            duplicateMessage = e.getMessage();
        }
        check("duplicate open request found on review", duplicateMessage.startsWith("Duplicate"));
        sara.rejectRequest(dup.getId(), "Duplicate of #" + hygiene.getId());
        check("rejection keeps the reason", system.getRequests().findRequest(dup.getId()).getReason().startsWith("Duplicate"));

        section("7. Strategy - FIFO / urgency-first / fair-share give different allocations");
        int[] fifo = shelterPlan(sara, new FifoPolicy());
        int[] urgent = shelterPlan(sara, new UrgencyFirstPolicy());
        int[] fair = shelterPlan(sara, new FairSharePolicy());
        check("no policy gives more than the stock", fifo[3] <= 4 && urgent[3] <= 4 && fair[3] <= 4);
        check("FIFO serves the oldest first (Mira 2, Tamer 2, Rana 0)", fifo[0] == 2 && fifo[1] == 2 && fifo[2] == 0);
        check("urgency-first serves CRITICAL Tamer, then HIGH Rana", urgent[1] == 2 && urgent[2] == 1 && urgent[0] == 1);
        check("fair-share spreads stock to everyone", fair[0] >= 1 && fair[1] >= 1 && fair[2] == 1);

        section("8. Facade - one call allocates, reserves stock and creates deliveries");
        int shelterKits = qty(system, "Shelter Kit");
        sara.commitAllocation(new UrgencyFirstPolicy());
        check("shelter kits reserved", qty(system, "Shelter Kit") == 0 && shelterKits == 4);
        check("deliveries created", sara.listDeliveries().size() >= 5);
        check("over-allocation prevented: stock never negative", qty(system, "Family Food Kit") >= 0);

        section("9. Proxy - roles limit what each account can do");
        SecuredOperations donor = signIn(system, coordinator, "mona");
        check("donor cannot approve requests", denied(() -> donor.approveRequest(hygiene.getId())));
        SecuredOperations rami = signIn(system, coordinator, "rck");
        boolean onlyOwn = true;
        for (ReliefRequest r : rami.listRequests()) {
            if (r.getPartnerId() == null || r.getPartnerId() != kitchen) {
                onlyOwn = false;
            }
        }
        check("partner rep only sees own requests", onlyOwn && !rami.listRequests().isEmpty());
        check("partner rep cannot submit for another partner", denied(() -> rami.submitRequest(ReliefRequest.Type.FOOD,
            new RequestData(hopeBridge, "X", "y", Urgency.LOW, 1, "", 1))));
        SecuredOperations omar = signIn(system, coordinator, "omar");
        ReliefRequest reviewed = system.getRequests().submitRequest(ReliefRequest.Type.FOOD,
            new RequestData(kitchen, "Reviewed By Omar", "x", Urgency.LOW, 1, "", 1));
        omar.rejectRequest(reviewed.getId(), "Missing information");
        check("volunteer with REVIEW duty may review requests",
            system.getRequests().findRequest(reviewed.getId()).getStatus() == ReliefRequest.Status.REJECTED);

        section("10. State - delivery lifecycle with cancel and retry");
        List<String> assigned = sara.autoAssign(new SkillBasedMatchingStrategy());
        check("strategy matched volunteers to deliveries", assigned.get(0).startsWith("Delivery #"));
        Delivery d = firstWithStatus(sara, "Assigned");
        check("cannot confirm handoff before pickup", fails(() -> sara.confirmHandoff(d.getId(), "Someone")));
        sara.schedulePickup(d.getId(), "2027-01-05 10:00");
        sara.confirmPickup(d.getId());
        sara.reportFailure(d.getId(), "Road closed");
        check("failed delivery frees the volunteer",
            system.getPeople().findVolunteer(d.getVolunteer().getId()).isAvailable());
        sara.retryDelivery(d.getId());
        check("retry returns the delivery to Pending", system.getDeliveries().find(d.getId()).getStatus().equals("Pending")
            && system.getDeliveries().find(d.getId()).getAttempts() == 2);
        int kitsBeforeCancel = qty(system, d.getItemName());
        sara.cancelDelivery(d.getId(), "Family relocated");
        check("cancel returns stock", qty(system, d.getItemName()) == kitsBeforeCancel + d.getQuantity());

        Delivery e = firstWithStatus(sara, "Assigned");
        sara.schedulePickup(e.getId(), "2027-01-06 09:30");
        sara.confirmPickup(e.getId());
        sara.confirmHandoff(e.getId(), "Head of household");
        check("handoff confirmed", system.getDeliveries().find(e.getId()).getStatus().equals("Delivered"));

        section("11. Command - every dispatch action is audited");
        int before = sara.auditLog().size();
        check("invalid action is refused", fails(() -> sara.retryDelivery(e.getId())));
        List<AuditEntry> log = sara.auditLog();
        check("refused action recorded", log.size() == before + 1 && log.get(0).getOutcome().startsWith("REFUSED"));
        boolean hasHandoff = false;
        for (AuditEntry entry : log) {
            if (entry.getAction().startsWith("Confirm handoff")) {
                hasHandoff = true;
            }
        }
        check("handoff recorded with who did it", hasHandoff && log.get(0).getActor().contains("Coordinator"));

        section("12. Observer - partners and coordinators are notified");
        check("partner sees its own updates", !system.getPartnerNotifier().getNotificationsFor(hopeBridge).isEmpty());
        boolean onlyTheirs = true;
        for (ReliefEvent ev : system.getPartnerNotifier().getNotificationsFor(hopeBridge)) {
            if (ev.getPartnerId() != hopeBridge) {
                onlyTheirs = false;
            }
        }
        check("partner only gets their own updates", onlyTheirs);
        check("shortage escalated", !system.getEscalator().getAlerts().isEmpty());
        check("event log stored for the reports screen", sara.notifications().contains("DELIVERY_DONE"));
        check("operations report lists delivery outcomes", sara.operationsReport().contains("Delivered"));

        System.out.println();
        System.out.println("=================================");
        System.out.println("RESULT: " + passed + " passed, " + failed + " failed");
        System.out.println("=================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    interface Step {
        void run() throws Exception;
    }

    static SecuredOperations signIn(ReliefSystem s, ReliefCoordinator c, String username) {
        for (UserAccount a : s.getPeople().listAccounts()) {
            if (a.getUsername().equals(username)) {
                UserSession session = new UserSession(a, a.getRole() == Role.VOLUNTEER
                    ? s.getPeople().findVolunteer(a.getVolunteerId()) : null);
                return new SecuredOperations(new ReliefCoordinator(s), session, s.getAudit());
            }
        }
        throw new IllegalArgumentException(username);
    }

    static long partnerId(ReliefSystem s, String name) {
        for (PartnerOrganization p : s.getPeople().listPartners()) {
            if (p.getName().equals(name)) {
                return p.getId();
            }
        }
        throw new IllegalArgumentException(name);
    }

    static int qty(ReliefSystem s, String item) {
        return s.getInventory().getItemQuantity(s.getInventory().findItemIdByName(item));
    }

    static KitDefinition find(List<KitDefinition> kits, String name) {
        for (KitDefinition k : kits) {
            if (k.getName().equals(name)) {
                return k;
            }
        }
        throw new IllegalArgumentException(name);
    }

    static int[] shelterPlan(SecuredOperations ops, AllocationPolicy policy) throws Exception {
        int[] result = new int[4];
        for (AllocationPlan plan : ops.previewAllocation(policy)) {
            if (!plan.getItemName().equals("Shelter Kit")) {
                continue;
            }
            for (AllocationLine line : plan.getLines()) {
                String who = line.getRequest().getBeneficiary();
                int i = who.startsWith("Mira") ? 0 : who.startsWith("Tamer") ? 1 : who.startsWith("Rana") ? 2 : -1;
                if (i >= 0) {
                    result[i] = line.getGranted();
                }
            }
            result[3] = plan.getTotalGranted();
        }
        return result;
    }

    static Delivery firstWithStatus(SecuredOperations ops, String status) {
        for (Delivery d : ops.listDeliveries()) {
            if (d.getStatus().equals(status)) {
                return d;
            }
        }
        throw new IllegalStateException("No delivery in state " + status);
    }

    static boolean fails(Step step) {
        try {
            step.run();
            return false;
        } catch (SecurityException e) {
            return false;
        } catch (Exception e) {
            return true;
        }
    }

    static boolean denied(Step step) {
        try {
            step.run();
            return false;
        } catch (SecurityException e) {
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static void section(String title) {
        System.out.println("\n--- " + title + " ---");
    }

    static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("  [PASS] " + name);
        } else {
            failed++;
            System.out.println("  [FAIL] " + name);
        }
    }
}
