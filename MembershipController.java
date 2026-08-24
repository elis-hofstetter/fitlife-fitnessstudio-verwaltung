package ch.fhnw.inttech.fitnessstudio.service;

import ch.fhnw.inttech.fitnessstudio.business.MembershipValidation;
import ch.fhnw.inttech.fitnessstudio.persistence.Member;
import ch.fhnw.inttech.fitnessstudio.persistence.MemberRepository;
import ch.fhnw.inttech.fitnessstudio.persistence.Membership;
import ch.fhnw.inttech.fitnessstudio.persistence.MembershipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memberships")
@CrossOrigin
public class MembershipController {

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private MembershipValidation membershipValidation;

    // gibt alle memberships zurück
    @GetMapping
    public List<Membership> getAll() {
        return membershipRepository.findAll();
    }

    @PostMapping("/member/{memberId}")
    public String create(@PathVariable Integer memberId, @RequestBody Membership membership) {

        // System.out.println("DEBUG: membership type = " + membership.getType());

        // typ checken
        if (!membershipValidation.validateMembership(membership)) {
            return "Fehler: Typ muss BASIC oder PREMIUM sein.";
        }

        // preis setzen
        membershipValidation.setPrice(membership);

        // member laden und setzen - findById laedt gezielt einen Datensatz,
        // statt die ganze Tabelle zu holen und durchzugehen
        Member member = memberRepository.findById(memberId).orElse(null);
        if (member == null) {
            return "Fehler: Mitglied nicht gefunden.";
        }

        membership.setMember(member);
        membershipRepository.save(membership);

        return "OK";
    }

    // membership aktualisieren
    @PutMapping("/{id}")
    public String update(@PathVariable Integer id, @RequestBody Membership updated) {

        if (!membershipValidation.validateMembership(updated)) {
            return "Fehler: Typ muss BASIC oder PREMIUM sein.";
        }

        membershipValidation.setPrice(updated);
        updated.setId(id);

        // Das Frontend sendet beim Bearbeiten kein Mitglied mit. Ohne diese
        // Zeile wuerde die bestehende Zuordnung beim Speichern auf null gesetzt.
        Membership existing = membershipRepository.findById(id).orElse(null);
        if (existing == null) {
            return "Fehler: Membership nicht gefunden.";
        }
        updated.setMember(existing.getMember());

        membershipRepository.save(updated);
        return "OK";
    }

    // Löschen
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        membershipRepository.deleteById(id);
    }

}
