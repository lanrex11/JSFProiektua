package domain;

import jakarta.persistence.Entity;

@Entity
public class Admin extends User{
	private static final long serialVersionUID = 1L;

	public Admin() {
		super();
	}

	public Admin(String email, String pass) {
		super(email, pass);
	}

}
