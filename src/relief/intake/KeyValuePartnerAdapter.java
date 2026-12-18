package relief.intake;

import relief.ReliefRequest;
import relief.RequestData;
import relief.dispatch.Urgency;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class KeyValuePartnerAdapter implements PartnerRecordSource {
    private KeyValueRecordReader reader;

    public KeyValuePartnerAdapter(KeyValueRecordReader reader) {
        this.reader = reader;
    }

    @Override
    public List<IncomingRequest> readRequests(long partnerId) {
        List<IncomingRequest> result = new ArrayList<>();
        for (Map<String, String> record : reader.records()) {
            ReliefRequest.Type type = ReliefRequest.Type.valueOf(required(record, "category").toUpperCase());
            String family = required(record, "family");
            int members = Integer.parseInt(required(record, "members"));
            int units = Integer.parseInt(required(record, "units"));
            Urgency urgency = Urgency.valueOf(optional(record, "priority", "MEDIUM").toUpperCase());
            String notes = optional(record, "notes", "-");
            String item = optional(record, "item", "");

            RequestData data = new RequestData(partnerId, family, notes, urgency, members, item, units);
            result.add(new IncomingRequest(type, data));
        }
        return result;
    }

    private String required(Map<String, String> record, String key) {
        String value = record.get(key);
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Record is missing '" + key + "'.");
        }
        return value;
    }

    private String optional(Map<String, String> record, String key, String defaultValue) {
        if (record.containsKey(key)) {
            return record.get(key);
        }
        return defaultValue;
    }
}
