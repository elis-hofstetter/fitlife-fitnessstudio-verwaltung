package ch.fhnw.inttech.fitnessstudio.service;

import ch.fhnw.inttech.fitnessstudio.persistence.Member;
import ch.fhnw.inttech.fitnessstudio.persistence.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
@CrossOrigin
public class MemberController {

    @Autowired
    private MemberRepository memberRepository;

    // alle members zurückgeben
    @GetMapping
    public List<Member> getAll() {
        return memberRepository.findAll();
    }

    // neuen member erstellen
    @PostMapping
    public Member create(@RequestBody Member member) {
        Member saved = memberRepository.save(member);
        // System.out.println("member gespeichert: " + saved.getId());
        return saved;
    }
    //updaten
    @PutMapping("/{id}")
    public Member update(@PathVariable Integer id, @RequestBody Member updated) {
        updated.setId(id);
        return memberRepository.save(updated);
    }

    // löschen
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        memberRepository.deleteById(id);
    }

}
