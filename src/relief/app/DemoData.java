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

import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumSet;

public class DemoData {
    public static boolean seedIfEmpty(ReliefSystem system) throws Exception {
        if (!system.getPeople().listPartners().isEmpty()) {
            return false;
        }

        long kitchen = system.getPeople().addPartner("Riverside Community Kitchen", "kitchen@example.org",
            PartnerOrganization.RecordFormat.CSV);
        long shelter = system.getPeople().addPartner("Hope Bridge Shelter Network", "intake@example.org",
            PartnerOrganization.RecordFormat.KEY_VALUE);
        long northside = system.getPeople().addPartner("Northside Family Aid", "office@example.org",
            PartnerOrganization.RecordFormat.MANUAL);

        Volunteer amal = system.getPeople().addVolunteer("Amal Haddad", EnumSet.of(Skill.LOGISTICS, Skill.FOOD_DISTRIBUTION),
            EnumSet.of(DutyRole.DISPATCH), "Weekdays 09:00-14:00");
        system.getPeople().addVolunteer("Bassem Nader", EnumSet.of(Skill.FIRST_AID, Skill.MEDICAL_AID),
            EnumSet.of(DutyRole.DISPATCH), "Evenings and weekends");
        Volunteer nour = system.getPeople().addVolunteer("Nour Saleh", EnumSet.of(Skill.FOOD_DISTRIBUTION, Skill.HYGIENE_SUPPORT),
            EnumSet.of(DutyRole.DISPATCH, DutyRole.INTAKE), "Mon/Wed/Fri");
        system.getPeople().addVolunteer("Layla Mansour", EnumSet.of(Skill.SHELTER_SUPPORT, Skill.LOGISTICS),
            EnumSet.of(DutyRole.DISPATCH), "Weekends");
        Volunteer omar = system.getPeople().addVolunteer("Omar Fadel", EnumSet.of(Skill.LOGISTICS),
            EnumSet.of(DutyRole.REVIEW), "Tue/Thu afternoons");

        system.getPeople().addAccount("sara", "Sara Coordinator", Role.COORDINATOR, null, null);
        system.getPeople().addAccount("khaled", "Khaled Stores", Role.WAREHOUSE_STAFF, null, null);
        system.getPeople().addAccount("mona", "Mona Donor", Role.DONOR, null, null);
        system.getPeople().addAccount("rck", "Rami (Riverside Kitchen)", Role.PARTNER_REP, kitchen, null);
        system.getPeople().addAccount("hbs", "Huda (Hope Bridge)", Role.PARTNER_REP, shelter, null);
        system.getPeople().addAccount("amal", amal.getName(), Role.VOLUNTEER, null, amal.getId());
        system.getPeople().addAccount("nour", nour.getName(), Role.VOLUNTEER, null, nour.getId());
        system.getPeople().addAccount("omar", omar.getName(), Role.VOLUNTEER, null, omar.getId());

        stock(system, "Dry Goods", "Shelf A1", "Rice (1kg)", 120);
        stock(system, "Dry Goods", "Shelf A1", "Lentils (1kg)", 80);
        stock(system, "Dry Goods", "Shelf A2", "Cooking Oil (1L)", 40);
        stock(system, "Dry Goods", "Shelf A2", "Canned Beans", 60);
        stock(system, "Hygiene", "Shelf B1", "Soap Bar", 90);
        stock(system, "Hygiene", "Shelf B1", "Toothpaste", 50);
        stock(system, "Hygiene", "Shelf B2", "Sanitary Pads", 40);
        stock(system, "Hygiene", "Shelf B2", "Towel", 30);
        stock(system, "Shelter", "Bay C1", "Blanket", 30);
        stock(system, "Shelter", "Bay C1", "Tarpaulin", 12);
        stock(system, "Shelter", "Bay C2", "Sleeping Mat", 20);
        stock(system, "Medical", "Cabinet D1", "Bandage Roll", 100);
        stock(system, "Medical", "Cabinet D1", "Antiseptic (100ml)", 25);

        system.getKits().defineKit(new KitDefinition("Family Food Kit", ReliefRequest.Type.FOOD, Arrays.asList(
            new KitComponent("Rice (1kg)", 2), new KitComponent("Lentils (1kg)", 1),
            new KitComponent("Cooking Oil (1L)", 1), new KitComponent("Canned Beans", 2))));
        system.getKits().defineKit(new KitDefinition("Hygiene Kit", ReliefRequest.Type.HYGIENE, Arrays.asList(
            new KitComponent("Soap Bar", 2), new KitComponent("Toothpaste", 1),
            new KitComponent("Sanitary Pads", 1), new KitComponent("Towel", 1))));
        system.getKits().defineKit(new KitDefinition("Shelter Kit", ReliefRequest.Type.SHELTER, Arrays.asList(
            new KitComponent("Blanket", 2), new KitComponent("Tarpaulin", 1), new KitComponent("Sleeping Mat", 1))));
        system.getKits().defineKit(new KitDefinition("First Aid Kit", ReliefRequest.Type.MEDICAL, Arrays.asList(
            new KitComponent("Bandage Roll", 5), new KitComponent("Antiseptic (100ml)", 1))));

        system.getKits().assembleKits("Family Food Kit", 8);
        system.getKits().assembleKits("Hygiene Kit", 6);
        system.getKits().assembleKits("Shelter Kit", 4);
        system.getKits().assembleKits("First Aid Kit", 5);

        Donation rice = system.getDonations().registerDonation("Mona Donor", "Rice (1kg)", 40, "2027-06-30");
        system.getDonations().verifyDonation(rice);
        system.getDonations().registerDonation("Green Valley Bakery (fictional)", "Bread Loaf", 30,
            LocalDate.now().plusDays(3).toString());
        system.getDonations().registerDonation("Anonymous", "Baby Formula", 12,
            LocalDate.now().plusDays(45).toString());

        request(system, ReliefRequest.Type.FOOD, kitchen, "Karam Family", 4, 4, Urgency.MEDIUM,
            "Lost income this month", true);
        request(system, ReliefRequest.Type.FOOD, kitchen, "Haddad Household", 2, 3, Urgency.CRITICAL,
            "Elderly couple, no cooking gas", true);
        request(system, ReliefRequest.Type.FOOD, northside, "Yasin Family", 5, 4, Urgency.HIGH,
            "Five children", true);
        request(system, ReliefRequest.Type.SHELTER, shelter, "Mira Household", 2, 2, Urgency.LOW,
            "Leaking roof", true);
        request(system, ReliefRequest.Type.SHELTER, shelter, "Tamer Family", 3, 2, Urgency.CRITICAL,
            "Home flooded", true);
        request(system, ReliefRequest.Type.SHELTER, northside, "Rana Household", 1, 1, Urgency.HIGH,
            "Temporary housing", true);
        request(system, ReliefRequest.Type.HYGIENE, shelter, "Rahma Family", 3, 2, Urgency.HIGH,
            "Newborn in household", true);
        request(system, ReliefRequest.Type.MEDICAL, northside, "Sami Aziz", 1, 1, Urgency.MEDIUM,
            "Minor burn care", false);
        request(system, ReliefRequest.Type.HYGIENE, kitchen, "Farah Household", 2, 2, Urgency.LOW,
            "Monthly hygiene support", false);

        system.getAudit().record("system", "Loaded fictional demo data", "DONE");
        return true;
    }

    private static void stock(ReliefSystem system, String section, String location, String item, int quantity) {
        long id = system.getInventory().findOrCreateItemIn("Main Warehouse", section, location, item);
        system.getInventory().releaseStock(id, quantity);
    }

    private static void request(ReliefSystem system, ReliefRequest.Type type, long partnerId, String beneficiary,
                                int household, int quantity, Urgency urgency, String details,
                                boolean approve) throws Exception {
        ReliefRequest request = system.getRequests().submitRequest(type,
            new RequestData(partnerId, beneficiary, details, urgency, household, "", quantity));
        if (approve) {
            system.getRequests().approveRequest(request.getId());
        }
    }
}
