package beanak;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import businessLogic.BLFacade;
import domain.Report;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("reportakIkusi")
@ViewScoped
public class ReportakIkusiBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private transient BLFacade facadeBL;
	private List<Report> reports = new ArrayList<>();

	@Inject
	private LoginBean loginBean;

	public ReportakIkusiBean() {
		facadeBL = FacadeBean.getBusinessLogic();
	}

	public void loadReports() {
		if (loginBean.isSeller() && loginBean.getCurrentUserEmail() != null) {
			reports = facadeBL.getReportsForSeller(loginBean.getCurrentUserEmail());
		}
	}

	public List<Report> getReports() {
		return reports;
	}
}
