package relief.intake;

import relief.ReliefRequest;
import relief.RequestData;
import relief.dispatch.Urgency;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class KeyValuePartnerAdapter implements PartnerRecordSource {

    private final KeyValueRecordReader reader;

    public KeyValuePartnerAdapter(KeyValueRecordReader reader) {
        this.reader = reader;
    }

    @Override
    public List<IncomingRequest> readRequests(long partnerId) {
        List<IncomingRequest> result = new ArrayList<>();
        for (Map<String, String> record : reader.records()) {
            ReliefRequest.Type type = ReliefRequest.Type.valueOf(value(record, "category").toUpperCase());
            String priority = record.containsKey("priority") ? record.get("priority") : "MEDIUM";
            RequestData data = new RequestData(partnerId,
                value(record, "family"),
                record.containsKey("notes") ? record.get("notes") : "-",
                Urgency.valueOf(priority.toUpperCase()),
                Integer.parseInt(value(record, "members")),
                record.containsKey("item") ? record.get("item") : "",
                Integer.parseInt(value(record, "units")));
            result.add(new IncomingRequest(type, data));
        }
        return result;
    }

    private String value(Map<String, String> record, String key) {
        String value = record.get(key);
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Record is missing '" + key + "'.");
        }
        return value;
    }
}
