package relief.intake;

import relief.ReliefRequest;
import relief.RequestData;
import relief.dispatch.Urgency;

import java.util.ArrayList;
import java.util.List;

public class CsvPartnerAdapter implements PartnerRecordSource {

    private final CsvRecordReader reader;

    public CsvPartnerAdapter(CsvRecordReader reader) {
        this.reader = reader;
    }

    @Override
    public List<IncomingRequest> readRequests(long partnerId) {
        List<IncomingRequest> result = new ArrayList<>();
        int line = 0;
        for (String[] row : reader.rows()) {
            line++;
            if (row.length < 7) {
                throw new IllegalArgumentException("CSV row " + line
                    + ": expected type,beneficiary,household,item,quantity,urgency,details");
            }
            ReliefRequest.Type type = ReliefRequest.Type.valueOf(row[0].toUpperCase());
            RequestData data = new RequestData(partnerId, row[1], row[6],
                Urgency.valueOf(row[5].toUpperCase()), Integer.parseInt(row[2]), row[3], Integer.parseInt(row[4]));
            result.add(new IncomingRequest(type, data));
        }
        return result;
    }
}
