package relief.intake;

import relief.ReliefRequest;
import relief.RequestData;

public class IncomingRequest {
    private ReliefRequest.Type type;
    private RequestData data;

    public IncomingRequest(ReliefRequest.Type type, RequestData data) {
        this.type = type;
        this.data = data;
    }

    public ReliefRequest.Type getType() {
        return type;
    }

    public RequestData getData() {
        return data;
    }
}
