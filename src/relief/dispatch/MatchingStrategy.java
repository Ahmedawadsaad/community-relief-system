package relief.dispatch;

import java.util.List;
import java.util.Map;

public interface MatchingStrategy {

    Map<DispatchRequest, Volunteer> match(
            List<Volunteer> volunteers,
            List<DispatchRequest> requests
    );

}