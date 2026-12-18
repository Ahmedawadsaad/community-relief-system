package relief.intake;

import java.util.List;

public interface PartnerRecordSource {

    List<IncomingRequest> readRequests(long partnerId);
}
