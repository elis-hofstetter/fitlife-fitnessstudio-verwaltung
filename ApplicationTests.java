package ch.fhnw.inttech.fitnessstudio;

import ch.fhnw.inttech.fitnessstudio.business.MembershipValidation;
import ch.fhnw.inttech.fitnessstudio.persistence.Membership;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ApplicationTests {

	@Autowired
	private MembershipValidation membershipValidation;
	
	//prüft ob Anwendung fehlerfrei startet.
	@Test
	void contextLoads() {
	}

	// prüft ob BASIC als gültiger typ erkannt wird
	@Test
	void testValidTypeBasic() {
		Membership m = new Membership();
		m.setType("BASIC");
		assertTrue(membershipValidation.validateMembership(m));
	}
	//prüft ob keine anderen Membership typen erlaubt sind
	@Test
	void testInvalidType() {
		Membership m = new Membership();
		m.setType("VIP"); // nicht erlaubt
		assertFalse(membershipValidation.validateMembership(m));
	}

	// prüft ob preis korrekt gesetzt wird
	@Test
	void testSetPriceBasic() {
		Membership m = new Membership();
		m.setType("BASIC");
		membershipValidation.setPrice(m);
		assertEquals(39.0, m.getPrice());
	}
	//testet ob Preis richtig gezetzt wird.
	@Test
	void testSetPricePremium() {
		Membership m = new Membership();
		m.setType("PREMIUM");
		membershipValidation.setPrice(m);
		assertEquals(69.0, m.getPrice());
	}

}
