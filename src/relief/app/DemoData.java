package relief.app;

import relief.ReliefRequest;
import relief.RequestData;
import relief.dispatch.Skill;
import relief.dispatch.Urgency;
import relief.dispatch.Volunteer;
import relief.donations.Donation;
import relief.kits.KitComponent;
import relief.kits.KitDefinition;
import relief.people.DutyRole;
import relief.people.PartnerOrganization;
import relief.people.Role;

import java.util.Arrays;
import java.util.EnumSet;

public final class DemoData {

    private DemoData() {
    }

    public static boolean seedIfEmpty(ReliefSystem s) throws Exception {
        if (!s.people.listPartners().isEmpty()) {
            return false;
        }

        long kitchen = s.people.addPartner("Riverside Community Kitchen", "kitchen@example.org",
            PartnerOrganization.RecordFormat.CSV);
        long shelter = s.people.addPartner("Hope Bridge Shelter Network", "intake@example.org",
            PartnerOrganization.RecordFormat.KEY_VALUE);
        long northside = s.people.addPartner("Northside Family Aid", "office@example.org",
            PartnerOrganization.RecordFormat.MANUAL);

        Volunteer amal = s.people.addVolunteer("Amal Haddad", EnumSet.of(Skill.LOGISTICS, Skill.FOOD_DISTRIBUTION),
            EnumSet.of(DutyRole.DISPATCH), "Weekdays 09:00-14:00");
        s.people.addVolunteer("Bassem Nader", EnumSet.of(Skill.FIRST_AID, Skill.MEDICAL_AID),
            EnumSet.of(DutyRole.DISPATCH), "Evenings and weekends");
        Volunteer nour = s.people.addVolunteer("Nour Saleh", EnumSet.of(Skill.FOOD_DISTRIBUTION, Skill.HYGIENE_SUPPORT),
            EnumSet.of(DutyRole.DISPATCH, DutyRole.INTAKE), "Mon/Wed/Fri");
        s.people.addVolunteer("Layla Mansour", EnumSet.of(Skill.SHELTER_SUPPORT, Skill.LOGISTICS),
            EnumSet.of(DutyRole.DISPATCH), "Weekends");
        Volunteer omar = s.people.addVolunteer("Omar Fadel", EnumSet.of(Skill.LOGISTICS),
            EnumSet.of(DutyRole.REVIEW), "Tue/Thu afternoons");

        s.people.addAccount("sara", "Sara Coordinator", Role.COORDINATOR, null, null);
        s.people.addAccount("khaled", "Khaled Stores", Role.WAREHOUSE_STAFF, null, null);
        s.people.addAccount("mona", "Mona Donor", Role.DONOR, null, null);
        s.people.addAccount("rck", "Rami (Riverside Kitchen)", Role.PARTNER_REP, kitchen, null);
        s.people.addAccount("hbs", "Huda (Hope Bridge)", Role.PARTNER_REP, shelter, null);
        s.people.addAccount("amal", amal.getName(), Role.VOLUNTEER, null, amal.getId());
        s.people.addAccount("nour", nour.getName(), Role.VOLUNTEER, null, nour.getId());
        s.people.addAccount("omar", omar.getName(), Role.VOLUNTEER, null, omar.getId());

        stock(s, "Dry Goods", "Shelf A1", "Rice (1kg)", 120);
        stock(s, "Dry Goods", "Shelf A1", "Lentils (1kg)", 80);
        stock(s, "Dry Goods", "Shelf A2", "Cooking Oil (1L)", 40);
        stock(s, "Dry Goods", "Shelf A2", "Canned Beans", 60);
        stock(s, "Hygiene", "Shelf B1", "Soap Bar", 90);
        stock(s, "Hygiene", "Shelf B1", "Toothpaste", 50);
        stock(s, "Hygiene", "Shelf B2", "Sanitary Pads", 40);
        stock(s, "Hygiene", "Shelf B2", "Towel", 30);
        stock(s, "Shelter", "Bay C1", "Blanket", 30);
        stock(s, "Shelter", "Bay C1", "Tarpaulin", 12);
        stock(s, "Shelter", "Bay C2", "Sleeping Mat", 20);
        stock(s, "Medical", "Cabinet D1", "Bandage Roll", 100);
        stock(s, "Medical", "Cabinet D1", "Antiseptic (100ml)", 25);

        s.kits.defineKit(new KitDefinition("Family Food Kit", ReliefRequest.Type.FOOD, Arrays.asList(
            new KitComponent("Rice (1kg)", 2), new KitComponent("Lentils (1kg)", 1),
            new KitComponent("Cooking Oil (1L)", 1), new KitComponent("Canned Beans", 2))));
        s.kits.defineKit(new KitDefinition("Hygiene Kit", ReliefRequest.Type.HYGIENE, Arrays.asList(
            new KitComponent("Soap Bar", 2), new KitComponent("Toothpaste", 1),
            new KitComponent("Sanitary Pads", 1), new KitComponent("Towel", 1))));
        s.kits.defineKit(new KitDefinition("Shelter Kit", ReliefRequest.Type.SHELTER, Arrays.asList(
            new KitComponent("Blanket", 2), new KitComponent("Tarpaulin", 1), new KitComponent("Sleeping Mat", 1))));
        s.kits.defineKit(new KitDefinition("First Aid Kit", ReliefRequest.Type.MEDICAL, Arrays.asList(
            new KitComponent("Bandage Roll", 5), new KitComponent("Antiseptic (100ml)", 1))));

        s.kits.assembleKits("Family Food Kit", 8);
        s.kits.assembleKits("Hygiene Kit", 6);
        s.kits.assembleKits("Shelter Kit", 4);
        s.kits.assembleKits("First Aid Kit", 5);

        Donation rice = s.donations.registerDonation("Mona Donor", "Rice (1kg)", 40, "2027-06-30");
        s.donations.verifyDonation(rice);
        s.donations.registerDonation("Green Valley Bakery (fictional)", "Bread Loaf", 30,
            java.time.LocalDate.now().plusDays(3).toString());
        s.donations.registerDonation("Anonymous", "Baby Formula", 12,
            java.time.LocalDate.now().plusDays(45).toString());

        request(s, ReliefRequest.Type.FOOD, kitchen, "Karam Family", 4, 4, Urgency.MEDIUM, "Lost income this month", true);
        request(s, ReliefRequest.Type.FOOD, kitchen, "Haddad Household", 2, 3, Urgency.CRITICAL, "Elderly couple, no cooking gas", true);
        request(s, ReliefRequest.Type.FOOD, northside, "Yasin Family", 5, 4, Urgency.HIGH, "Five children", true);
        request(s, ReliefRequest.Type.SHELTER, shelter, "Mira Household", 2, 2, Urgency.LOW, "Leaking roof", true);
        request(s, ReliefRequest.Type.SHELTER, shelter, "Tamer Family", 3, 2, Urgency.CRITICAL, "Home flooded", true);
        request(s, ReliefRequest.Type.SHELTER, northside, "Rana Household", 1, 1, Urgency.HIGH, "Temporary housing", true);
        request(s, ReliefRequest.Type.HYGIENE, shelter, "Rahma Family", 3, 2, Urgency.HIGH, "Newborn in household", true);
        request(s, ReliefRequest.Type.MEDICAL, northside, "Sami Aziz", 1, 1, Urgency.MEDIUM, "Minor burn care", false);
        request(s, ReliefRequest.Type.HYGIENE, kitchen, "Farah Household", 2, 2, Urgency.LOW, "Monthly hygiene support", false);

        s.audit.record("system", "Loaded fictional demo data", "DONE");
        return true;
    }

    private static void stock(ReliefSystem s, String section, String location, String item, int quantity) {
        long id = s.inventory.findOrCreateItemIn("Main Warehouse", section, location, item);
        s.inventory.releaseStock(id, quantity);
    }

    private static void request(ReliefSystem s, ReliefRequest.Type type, long partnerId, String beneficiary,
                                int household, int quantity, Urgency urgency, String details,
                                boolean approve) throws Exception {
        ReliefRequest r = s.requests.submitRequest(type,
            new RequestData(partnerId, beneficiary, details, urgency, household, "", quantity));
        if (approve) {
            s.requests.approveRequest(r.id);
        }
    }
}
