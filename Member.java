package ch.fhnw.inttech.fitnessstudio.persistence;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

// Entity klasse fuer Mitglieder
@Entity
public class Member {

    @Id
    @GeneratedValue
    private Integer id;

    private String firstname;
    private String lastname;
    private String email;
    private boolean active;

    public Integer getId() { return id; }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFirstname() { return firstname; }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }
    public void setLastname(String lastname) { this.lastname = lastname; }

    public String getEmail() { return email; }

    public void setEmail(String email) {
        this.email = email;
    }

    // getter
    public boolean isActive() { return active; }
    
    public void setActive(boolean active) { this.active = active; }

}
