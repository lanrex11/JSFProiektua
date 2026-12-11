package beanak;

import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.primefaces.event.SelectEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

import businessLogic.BLFacade;
import domain.Sale;
import enums.SaleStatusType;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("bilatuEskaintzaDesk")
@SessionScoped
public class BilatuEskaintzakDeskribapenaBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private String iragazkia;
	private List<Sale> sales;
	private BLFacade facadeBL;
	private Sale selectedSale;
	private String reportReason;
	private Set<Integer> favoriteSaleNumbers = new HashSet<>();
	@Inject
	private LoginBean loginBean;

	public BilatuEskaintzakDeskribapenaBean() {
		facadeBL = FacadeBean.getBusinessLogic();
		sales = new ArrayList<Sale>();
		iragazkia = "";
	}

	public String getFiltro() {
		return iragazkia;
	}

	public void setFiltro(String filtro) {
		this.iragazkia = filtro;
	}

	public List<Sale> getSales() {
		return sales;
	}

	public List<Sale> querySales() {
		sales = facadeBL.getPublishedSalesByDesk(iragazkia, new Date());
		return sales;
	}

	public void loadAllSales() {
		iragazkia = "";
		querySales();
		favoriteSaleNumbers.clear();
		if (loginBean.isSeller() && loginBean.getCurrentUserEmail() != null) {
			for (Sale favorite : facadeBL.getWishList(loginBean.getCurrentUserEmail())) {
				favoriteSaleNumbers.add(favorite.getSaleNumber());
			}
		}
	}

	public boolean isFavorite(Integer saleNumber) {
		return saleNumber != null && favoriteSaleNumbers.contains(saleNumber);
	}

	public void addSaleToWishList(Integer saleNumber) {
		FacesContext context = FacesContext.getCurrentInstance();
		if (loginBean == null || !loginBean.isSeller() || loginBean.getCurrentUserEmail() == null) {
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Saioa hasi behar duzu eskaintzak gogokoetan gordetzeko.", null));
			return;
		}

		boolean added = facadeBL.addToWishList(loginBean.getCurrentUserEmail(), saleNumber);
		if (added) {
			favoriteSaleNumbers.add(saleNumber);
		}
		String message = added ? "Eskaintza gogokoetan gorde da."
				: "Eskaintza ezin izan da gorde.";
		FacesMessage.Severity severity = added ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_WARN;
		context.addMessage(null, new FacesMessage(severity, message, null));
	}

	public Sale getSelectedSale() {
		return selectedSale;
	}

	public void setSelectedSale(Sale selectedSale) {
		this.selectedSale = selectedSale;
	}

	public String getReportReason() {
		return reportReason;
	}

	public void setReportReason(String reportReason) {
		this.reportReason = reportReason;
	}

	public boolean isSelectedSaleOnSale() {
		return selectedSale != null && selectedSale.getSaleStatus() == SaleStatusType.ON_SALE;
	}

	public String reportSelectedSale() {
		FacesContext context = FacesContext.getCurrentInstance();
		
		if (selectedSale == null || reportReason == null || reportReason.isBlank()) {
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Aukeratu eskaintza bat eta idatzi arrazoia.", null));
			return null;
		}

		Integer saleNumber = selectedSale.getSaleNumber();
		if (!facadeBL.reportSale(saleNumber, reportReason)) {
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Eskaintza ezin izan da katalogotik kendu.", null));
			return null;
		}

		selectedSale.setSaleStatus(SaleStatusType.ADMIN_REPORTED);
		for (int i = 0; i < sales.size(); i++) {
			if (saleNumber.equals(sales.get(i).getSaleNumber())) {
				sales.remove(i);
				break;
			}
		}
		selectedSale = null;
		reportReason = null;
		context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
				"Eskaintza katalogotik kendu da eta txostena gorde da.", null));
		context.getExternalContext().getFlash().setKeepMessages(true);
		return "reportatuta";
	}
	
	public void onRowDblSelect(SelectEvent<Sale> event) throws IOException {
	    //Gertaera altxatu duen Sale lortu
		this.selectedSale = event.getObject(); 
		System.out.println("selectedSale: " + selectedSale);
	    
		//birbidaltzeko url prestatu: BASE(getRequestContextPath) + ofertaXehetasunak 
		ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
	    ec.redirect(ec.getRequestContextPath() + "/ofertaXehetasunakDesk.xhtml");
	}
	
	
	
	public StreamedContent getArgazkia() {
	    if (selectedSale == null || selectedSale.getFile() == null) {
	        return null;
	    }
	    //Sale klaseak definitu BASE_PATH hau
	    Path path = Paths.get("src/main/resources/images/", selectedSale.getFile());
	    System.out.println(path.toAbsolutePath() + " existe: " + Files.exists(path));
	    if (!Files.exists(path)) {
	        return null;
	    }
	    return DefaultStreamedContent.builder()
	            .contentType("image/png")
	            .stream(() -> {
	                try {
	                    return Files.newInputStream(path);
	                } catch (IOException e) {
	                    throw new RuntimeException(e);
	                }
	            })
	            .build();
	}
	
	


}
