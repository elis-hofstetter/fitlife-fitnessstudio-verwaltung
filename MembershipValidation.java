package ch.fhnw.inttech.fitnessstudio.business;

import ch.fhnw.inttech.fitnessstudio.persistence.Membership;
import org.springframework.stereotype.Service;

@Service
public class MembershipValidation {

    // typ pruefen - nur BASIC und PREMIUM erlaubt
    public boolean validateMembership(Membership m) {
        return m.getType().equals("BASIC") || m.getType().equals("PREMIUM");
    }

    // preis setzen je nach typ
    public void setPrice(Membership m) {
        if (m.getType().equals("BASIC")) {
            m.setPrice(39.0);
        } else {
            m.setPrice(69.0);
        }
    }

}
