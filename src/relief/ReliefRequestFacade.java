package relief;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import static relief.ReliefRequest.*;

public final class ReliefRequestFacade {
    private final RequestRepository repository;

    public ReliefRequestFacade(Path database) throws SQLException {
        repository = new RequestRepository(database);
    }

    public ReliefRequest submitRequest(Type type, String beneficiary, String details) throws SQLException {
        RequestCreator creator = RequestCreator.forType(type);
        String name = required(beneficiary, "Beneficiary");
        String description = required(details, "Details");
        long id = repository.insert(type, name, description);
        return creator.create(id, name, description, Status.SUBMITTED);
    }

    public List<ReliefRequest> listRequests() throws SQLException { return repository.list(); }

    public void processRequest(long id) throws SQLException { repository.process(id); }

    private static String required(String value, String field) {
        if (value == null || value.trim().isEmpty())
            throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }
}
