package relief;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import static relief.ReliefRequest.*;

import relief.intake.DuplicateCheck;
import relief.intake.EligibilityCheck;
import relief.intake.IncomingRequest;
import relief.intake.PartnerCheck;
import relief.intake.PartnerRecordSource;
import relief.intake.RequestCheck;
import relief.intake.RequiredFieldsCheck;
import relief.notify.ReliefEvent;
import relief.notify.ReliefEventPublisher;
import relief.people.PeopleRepository;

public final class ReliefRequestFacade {
    private final RequestRepository repository;
    private final ReliefEventPublisher publisher;
    private final RequestCheck intakeChecks;
    private final RequestCheck reviewChecks;

    public ReliefRequestFacade(Path database) throws SQLException {
        this(database, null, null);
    }

    public ReliefRequestFacade(Path database, ReliefEventPublisher publisher) throws SQLException {
        this(database, publisher, null);
    }

    public ReliefRequestFacade(Path database, ReliefEventPublisher publisher, PeopleRepository people) throws SQLException {
        repository = new RequestRepository(database);
        this.publisher = publisher;

        intakeChecks = new RequiredFieldsCheck();
        intakeChecks.then(new PartnerCheck(people)).then(new EligibilityCheck());

        reviewChecks = new RequiredFieldsCheck();
        reviewChecks.then(new PartnerCheck(people)).then(new EligibilityCheck()).then(new DuplicateCheck());
    }

    public ReliefRequest submitRequest(Type type, String beneficiary, String details) throws SQLException {
        return submitRequest(type, new RequestData(beneficiary, details));
    }

    public ReliefRequest submitRequest(Type type, RequestData data) throws SQLException {
        RequestCreator creator = RequestCreator.forType(type);
        if (data.itemName.isEmpty()) {
            data = data.withItem(creator.create(0, data, Status.SUBMITTED, 0, "", "").defaultItem());
        }
        ReliefRequest draft = creator.create(0, data, Status.SUBMITTED, 0, "", "");
        intakeChecks.check(draft, new ArrayList<ReliefRequest>());

        long id = repository.insert(type, data);
        publish(ReliefEvent.Kind.REQUEST_SUBMITTED,
            "Request #" + id + " (" + type + ") from " + data.beneficiary, data.partnerId);
        return repository.find(id);
    }

    public List<String> importRequests(PartnerRecordSource source, long partnerId) throws SQLException {
        List<String> results = new ArrayList<>();
        for (IncomingRequest incoming : source.readRequests(partnerId)) {
            try {
                ReliefRequest saved = submitRequest(incoming.type, incoming.data);
                results.add("Imported #" + saved.id + " " + saved.type() + " for " + saved.beneficiary);
            } catch (IllegalArgumentException e) {
                results.add("Skipped " + incoming.data.beneficiary + ": " + e.getMessage());
            }
        }
        return results;
    }

    public List<ReliefRequest> listRequests() throws SQLException { return repository.list(); }

    public ReliefRequest findRequest(long id) throws SQLException { return repository.find(id); }

    public String verifyRequest(long id) throws SQLException {
        ReliefRequest request = repository.find(id);
        try {
            reviewChecks.check(request, repository.list());
            return "OK";
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    public void approveRequest(long id) throws SQLException {
        ReliefRequest request = repository.find(id);
        reviewChecks.check(request, repository.list());
        repository.transition(id, Status.SUBMITTED, Status.APPROVED, "",
            "Only submitted requests can be approved.");
        publish(ReliefEvent.Kind.REQUEST_APPROVED,
            "Request #" + id + " for " + request.beneficiary + " was approved", request.partnerId);
    }

    public void rejectRequest(long id, String reason) throws SQLException {
        if (reason == null || reason.trim().isEmpty())
            throw new IllegalArgumentException("A reason is required to reject a request.");
        ReliefRequest request = repository.find(id);
        repository.transition(id, Status.SUBMITTED, Status.REJECTED, reason.trim(),
            "Only submitted requests can be rejected.");
        publish(ReliefEvent.Kind.REQUEST_REJECTED,
            "Request #" + id + " for " + request.beneficiary + " was rejected: " + reason.trim(), request.partnerId);
    }

    public void processRequest(long id) throws SQLException {
        repository.process(id);
        publish(ReliefEvent.Kind.REQUEST_PROCESSED, "Request #" + id + " was processed", null);
    }

    public void addAllocated(long id, int amount) throws SQLException {
        repository.changeAllocated(id, amount);
    }

    public void markDelivered(long id) throws SQLException {
        repository.markDelivered(id);
    }

    private void publish(ReliefEvent.Kind kind, String message, Long partnerId) {
        if (publisher != null) {
            publisher.publish(new ReliefEvent(kind, message, partnerId, null));
        }
    }
}
