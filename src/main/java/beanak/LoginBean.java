package beanak;

import java.io.Serializable;

import businessLogic.BLFacade;
import domain.Admin;
import domain.Seller;
import domain.User;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("login")
@SessionScoped
public class LoginBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private transient BLFacade facadeBL;
	private String email;
	private String currentUserEmail;
	private String password;
	private String currentUserName;
	private boolean currentUserIsSeller;
	private boolean currentUserIsAdmin;
	
	public LoginBean() {
		facadeBL = FacadeBean.getBusinessLogic();
	}

	public String login() {
		User authenticatedUser = facadeBL.isLogin(email, password.trim());
		if (authenticatedUser == null) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Emaila edo pasahitza ez dira zuzenak.", null));
			return null;
		}

		currentUserIsSeller = authenticatedUser instanceof Seller;
		currentUserIsAdmin = authenticatedUser instanceof Admin;
		currentUserEmail = authenticatedUser.getEmail();
		currentUserName = authenticatedUser instanceof Seller s
				? s.getName()
				: "Administrazaile modua";
		password = null;
		FacesContext.getCurrentInstance().addMessage(null,
				new FacesMessage(FacesMessage.SEVERITY_INFO, "Saioa hasi duzu.", null));
		FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
		return "ok_login";
	}

	public String logOut() {
		email = null;
		currentUserEmail = null;
		password = null;
		currentUserName = null;
		currentUserIsSeller = false;
		currentUserIsAdmin = false;
		FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
		return "logout";
	}


	public String getEmail() {
		return email;
	}

	public String getCurrentUserEmail() {
		return currentUserEmail;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getCurrentUserName() {
		return currentUserName;
	}

	public boolean isLoggedIn() {
		return currentUserName != null;
	}

	public boolean isSeller() {
		return currentUserIsSeller;
	}

	public boolean isAdmin() {
		return currentUserIsAdmin;
	}
}
