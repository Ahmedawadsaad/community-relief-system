package relief.intake;

import relief.ReliefRequest;
import relief.people.PartnerOrganization;
import relief.people.PeopleRepository;

import java.util.List;

public class PartnerCheck extends RequestCheck {
    private PeopleRepository people;

    public PartnerCheck(PeopleRepository people) {
        this.people = people;
    }

    @Override
    protected void checkRequest(ReliefRequest request, List<ReliefRequest> existing) {
        if (request.getPartnerId() == null || people == null) {
            return;
        }
        PartnerOrganization partner = people.findPartner(request.getPartnerId());
        if (partner == null) {
            throw new IllegalArgumentException("Partner organization not found.");
        }
        if (!partner.isActive()) {
            throw new IllegalArgumentException("Partner " + partner.getName() + " is not active.");
        }
    }
}
