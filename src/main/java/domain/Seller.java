package domain;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.*;

@Entity
public class Seller extends User implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private String name;

	@OneToMany(targetEntity = Sale.class, mappedBy = "seller", fetch = FetchType.EAGER, cascade = CascadeType.PERSIST)
	private List<Sale> sales = new ArrayList<Sale>();
	
	@ManyToMany(fetch = FetchType.LAZY) 
	//Sale bat hainbat erabiltzaileengatik gorde daiteke
	//Erabiltzaile bat hainbat sale gorde ditzake
	//M:N eralazioa
	private List<Sale> wishList = new ArrayList<>();

	public Seller() {
		super();
	}

	public Seller(String email, String name, String pass) {
		super(email, pass);
		this.name = name;
	}
	
	

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String toString() {
		return super.toString() + ";" + name + sales;
	}

	/**
	 * This method creates/adds a sale to a seller
	 * 
	 * @param title           of the sale
	 * @param description     of the sale
	 * @param status
	 * @param selling         price
	 * @param publicationDate
	 * @return Sale
	 */

	public Sale addSale(String title, String description, int status, float price, Date pubDate, File file) {

		Sale sale = new Sale(title, description, status, price, pubDate, file, this);
		sales.add(sale);
		return sale;
	}

	/**
	 * This method checks if the ride already exists for that driver
	 * 
	 * @param from the origin location
	 * @param to   the destination location
	 * @param date the date of the ride
	 * @return true if the ride exists and false in other case
	 */

	public boolean doesSaleExists(String title) {
		for (Sale s : sales)
			if (s.getTitle().compareTo(title) == 0)
				return true;
		return false;
	}

	public List<Sale> getWishList() {
		return wishList;
	}

	public boolean addToWishList(Sale sale) {
		//Parametro egokiak?
		if (sale == null || sale.getSaleNumber() == null) {
			return false;
		}
		//Jada badago?
		for (Sale favourite : wishList) {
			if (sale.getSaleNumber().equals(favourite.getSaleNumber())) {
				return false;
			}
		}
		return wishList.add(sale);
	}

	public boolean removeFromWishList(Integer saleNumber) {
		for (int i = 0; i < wishList.size(); i++) {
			if (saleNumber.equals(wishList.get(i).getSaleNumber())) {
				wishList.remove(i);
				return true;
			}
		}
		return false;
	}

	public Sale removeSale(String title, String description) {
		return null;
	}

}
