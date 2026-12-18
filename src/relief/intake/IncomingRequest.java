package relief.intake;

import relief.ReliefRequest;
import relief.RequestData;

public final class IncomingRequest {
    public final ReliefRequest.Type type;
    public final RequestData data;

    public IncomingRequest(ReliefRequest.Type type, RequestData data) {
        this.type = type;
        this.data = data;
    }
}
