package beanak;

import java.io.Serializable;
import java.util.Objects;

import businessLogic.BLFacade;
import exceptions.UserAlreadyExistException;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

@Named("register")
@ViewScoped
public class RegisterBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private BLFacade facadeBL;
	private String email;
	private String name;
	private String password;
	private String repeatedPassword;

	public RegisterBean() {
		facadeBL = FacadeBean.getBusinessLogic();
	}

	public String register() {
		if (!password.equals(repeatedPassword)) {
			addMessage(FacesMessage.SEVERITY_ERROR, "Pasahitzak ez datoz bat.");
			return null;
		}
		try {
			facadeBL.register(email.trim(), name.trim(), password.trim());
			addMessage(FacesMessage.SEVERITY_INFO, "Erregistroa osatu da.");
			FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
			return "Main?faces-redirect=true";
		} catch (UserAlreadyExistException e) {
			addMessage(FacesMessage.SEVERITY_ERROR, "Email hau dagoeneko erregistratuta dago.");
			return null;
		}
	}

	private void addMessage(FacesMessage.Severity severity, String message) {
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, message, null));
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getRepeatedPassword() {
		return repeatedPassword;
	}

	public void setRepeatedPassword(String repeatedPassword) {
		this.repeatedPassword = repeatedPassword;
	}

}
