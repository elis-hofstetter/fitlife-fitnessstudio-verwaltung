package ch.fhnw.inttech.fitnessstudio.persistence;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;

@Entity
public class Membership {

	@Id
	@GeneratedValue
	private Integer id;

	private String type;
	private double price;
	private String startDate;
	private String endDate;

	private boolean active;

	// jede membership gehoert zu einem member
	@ManyToOne
	private Member member;

	public Integer getId() {
		return id;
	}
	public void setId(Integer id) { this.id = id; }

	// typ getter/setter
	public String getType() { return type; }
	public void setType(String type) {
		this.type = type;
	}

	public double getPrice() { return price; }

	public void setPrice(double price) {
		this.price = price;
	}

	public String getStartDate() { return startDate; }
	public void setStartDate(String startDate) { this.startDate = startDate; }

	public String getEndDate() {
		return endDate;
	}

	public void setEndDate(String endDate) { this.endDate = endDate; }

	public boolean isActive() { return active; }
	public void setActive(boolean active) { this.active = active; }

	public Member getMember() { return member; }
	public void setMember(Member member) {
		this.member = member;
	}

}
