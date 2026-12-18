package relief;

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

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReliefRequestFacade {
    private RequestRepository repository;
    private ReliefEventPublisher publisher;
    private RequestCheck intakeChecks;
    private RequestCheck reviewChecks;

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

    public ReliefRequest submitRequest(ReliefRequest.Type type, String beneficiary, String details) throws SQLException {
        return submitRequest(type, new RequestData(beneficiary, details));
    }

    public ReliefRequest submitRequest(ReliefRequest.Type type, RequestData data) throws SQLException {
        RequestCreator creator = RequestCreator.forType(type);
        if (data.getItemName().isEmpty()) {
            data = data.withItem(creator.create(0, data, ReliefRequest.Status.SUBMITTED, 0, "", "").defaultItem());
        }
        ReliefRequest draft = creator.create(0, data, ReliefRequest.Status.SUBMITTED, 0, "", "");
        intakeChecks.check(draft, new ArrayList<ReliefRequest>());

        long id = repository.insert(type, data);
        publish(ReliefEvent.Kind.REQUEST_SUBMITTED,
            "Request #" + id + " (" + type + ") from " + data.getBeneficiary(), data.getPartnerId());
        return repository.find(id);
    }

    public List<String> importRequests(PartnerRecordSource source, long partnerId) throws SQLException {
        List<String> results = new ArrayList<>();
        for (IncomingRequest incoming : source.readRequests(partnerId)) {
            try {
                ReliefRequest saved = submitRequest(incoming.getType(), incoming.getData());
                results.add("Imported #" + saved.getId() + " " + saved.type() + " for " + saved.getBeneficiary());
            } catch (IllegalArgumentException e) {
                results.add("Skipped " + incoming.getData().getBeneficiary() + ": " + e.getMessage());
            }
        }
        return results;
    }

    public List<ReliefRequest> listRequests() throws SQLException {
        return repository.list();
    }

    public ReliefRequest findRequest(long id) throws SQLException {
        return repository.find(id);
    }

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
        repository.transition(id, ReliefRequest.Status.SUBMITTED, ReliefRequest.Status.APPROVED, "", "Only submitted requests can be approved.");
        publish(ReliefEvent.Kind.REQUEST_APPROVED,
            "Request #" + id + " for " + request.getBeneficiary() + " was approved", request.getPartnerId());
    }

    public void rejectRequest(long id, String reason) throws SQLException {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("A reason is required to reject a request.");
        }
        ReliefRequest request = repository.find(id);
        repository.transition(id, ReliefRequest.Status.SUBMITTED, ReliefRequest.Status.REJECTED, reason.trim(),
            "Only submitted requests can be rejected.");
        publish(ReliefEvent.Kind.REQUEST_REJECTED,
            "Request #" + id + " for " + request.getBeneficiary() + " was rejected: " + reason.trim(), request.getPartnerId());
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
