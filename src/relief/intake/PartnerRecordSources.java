package relief.intake;

import relief.people.PartnerOrganization;

public final class PartnerRecordSources {

    private PartnerRecordSources() {
    }

    public static PartnerRecordSource forFormat(PartnerOrganization.RecordFormat format, String text) {
        if (format == PartnerOrganization.RecordFormat.KEY_VALUE) {
            return new KeyValuePartnerAdapter(new KeyValueRecordReader(text));
        }
        return new CsvPartnerAdapter(new CsvRecordReader(text));
    }

    public static String sample(PartnerOrganization.RecordFormat format) {
        if (format == PartnerOrganization.RecordFormat.KEY_VALUE) {
            return "category: HYGIENE\nfamily: Rahma Family\nmembers: 3\nunits: 2\npriority: HIGH\nnotes: Newborn in household\n---\n"
                + "category: FOOD\nfamily: Selim Household\nmembers: 2\nunits: 3\nnotes: Weekly support\n";
        }
        return "# type,beneficiary,household,item,quantity,urgency,details\n"
            + "FOOD,Karam Family,4,Family Food Kit,4,HIGH,Lost income this month\n"
            + "SHELTER,Mira Household,2,Shelter Kit,1,CRITICAL,Roof damaged by storm\n";
    }
}
