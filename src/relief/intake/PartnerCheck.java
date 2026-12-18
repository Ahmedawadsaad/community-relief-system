package relief.intake;

import relief.ReliefRequest;
import relief.people.PartnerOrganization;
import relief.people.PeopleRepository;

import java.util.List;
import java.util.Optional;

public class PartnerCheck extends RequestCheck {

    private final PeopleRepository people;

    public PartnerCheck(PeopleRepository people) {
        this.people = people;
    }

    @Override
    protected void checkRequest(ReliefRequest request, List<ReliefRequest> existing) {
        if (request.partnerId == null || people == null) {
            return;
        }
        Optional<PartnerOrganization> partner = people.findPartner(request.partnerId);
        if (!partner.isPresent()) {
            throw new IllegalArgumentException("Partner organization not found.");
        }
        if (!partner.get().isActive()) {
            throw new IllegalArgumentException("Partner " + partner.get().getName() + " is not active.");
        }
    }
}
