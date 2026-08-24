package ch.fhnw.inttech.fitnessstudio;

import ch.fhnw.inttech.fitnessstudio.persistence.Member;
import ch.fhnw.inttech.fitnessstudio.persistence.MemberRepository;
import ch.fhnw.inttech.fitnessstudio.persistence.Membership;
import ch.fhnw.inttech.fitnessstudio.persistence.MembershipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.annotation.PostConstruct;

@SpringBootApplication
public class Application {

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private MembershipRepository membershipRepository;

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    // testdaten beim start erstellen
    @PostConstruct
    public void createTestData() {

        Member m1 = new Member();
        m1.setFirstname("Anna");
        m1.setLastname("Meier");
        m1.setEmail("anna.meier@example.com");
        m1.setActive(true);
        memberRepository.save(m1);

     
        Membership ms1 = new Membership();
        ms1.setType("PREMIUM");
        ms1.setPrice(69.0);
        ms1.setStartDate("2025-01-01");
        ms1.setEndDate("2026-12-31");
        ms1.setActive(true);
        ms1.setMember(m1);
        membershipRepository.save(ms1);

        Member m2 = new Member();
        m2.setFirstname("Luca");
        m2.setLastname("Rossi");
        m2.setEmail("luca.rossi@example.com");
        m2.setActive(true);
        memberRepository.save(m2);

        Membership ms2 = new Membership();
        ms2.setType("BASIC");
        ms2.setPrice(39.0);
        ms2.setStartDate("2025-03-01");
        ms2.setEndDate("2025-08-31");
        ms2.setActive(false);
        ms2.setMember(m2);
        membershipRepository.save(ms2);

        Member m3 = new Member();
        m3.setFirstname("Sarah");
        m3.setLastname("Keller");
        m3.setEmail("sarah.keller@example.com");
        m3.setActive(false);
        memberRepository.save(m3);

   
    }

}
