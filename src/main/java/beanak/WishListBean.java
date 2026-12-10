package beanak;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import businessLogic.BLFacade;
import domain.Sale;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.view.ViewScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("wishList")
@ViewScoped
public class WishListBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private transient BLFacade facadeBL;
	private List<Sale> sales = new ArrayList<>();

	@Inject
	private LoginBean loginBean;

	public WishListBean() {
		facadeBL = FacadeBean.getBusinessLogic();
	}


	public void loadWishList() {
		if (loginBean.isSeller() && loginBean.getCurrentUserEmail() != null) {
			sales = facadeBL.getWishList(loginBean.getCurrentUserEmail());
		} else {
			sales = new ArrayList<>();
		}
	}

	public List<Sale> getSales() {
		return sales;
	}

	public void removeSale(Integer saleNumber) {
		FacesContext context = FacesContext.getCurrentInstance();
		
		if (!facadeBL.removeFromWishList(loginBean.getCurrentUserEmail(), saleNumber)) {
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Eskaintza ezin izan da gogokoetatik kendu.", null));
			return;
		}

		for (int i = 0; i < sales.size(); i++) {
			if (saleNumber.equals(sales.get(i).getSaleNumber())) {
				sales.remove(i);
				break;
			}
		}
		context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
				"Eskaintza gogokoetatik kendu da.", null));
	}
}
