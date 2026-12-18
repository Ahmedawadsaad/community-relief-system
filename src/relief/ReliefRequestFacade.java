package relief;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import static relief.ReliefRequest.*;

import relief.notify.ReliefEvent;
import relief.notify.ReliefEventPublisher;

public final class ReliefRequestFacade {
    private final RequestRepository repository;
    private final ReliefEventPublisher publisher;

    public ReliefRequestFacade(Path database) throws SQLException {
        this(database, null);
    }

    // Full constructor: requests can announce themselves to subscribers.
    public ReliefRequestFacade(Path database, ReliefEventPublisher publisher) throws SQLException {
        repository = new RequestRepository(database);
        this.publisher = publisher;
    }

    public ReliefRequest submitRequest(Type type, String beneficiary, String details) throws SQLException {
        RequestCreator creator = RequestCreator.forType(type);
        String name = required(beneficiary, "Beneficiary");
        String description = required(details, "Details");
        long id = repository.insert(type, name, description);
        if (publisher != null) {
            publisher.publish(new ReliefEvent(ReliefEvent.Kind.REQUEST_SUBMITTED,
                "Request #" + id + " (" + type + ") from " + name));
        }
        return creator.create(id, name, description, Status.SUBMITTED);
    }

    public List<ReliefRequest> listRequests() throws SQLException { return repository.list(); }

    public void processRequest(long id) throws SQLException {
        repository.process(id);
        if (publisher != null) {
            publisher.publish(new ReliefEvent(ReliefEvent.Kind.REQUEST_PROCESSED,
                "Request #" + id + " was processed"));
        }
    }

    private static String required(String value, String field) {
        if (value == null || value.trim().isEmpty())
            throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }
}
