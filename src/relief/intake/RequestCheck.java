package relief.intake;

import relief.ReliefRequest;

import java.util.List;

public abstract class RequestCheck {

    private RequestCheck next;

    public RequestCheck then(RequestCheck next) {
        this.next = next;
        return next;
    }

    public void check(ReliefRequest request, List<ReliefRequest> existing) {
        checkRequest(request, existing);
        if (next != null) {
            next.check(request, existing);
        }
    }

    protected abstract void checkRequest(ReliefRequest request, List<ReliefRequest> existing);
}
