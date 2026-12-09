package domain;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.*;

@Entity
public class Report implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String reason;
	private Date reportDate;

	@ManyToOne(targetEntity = Sale.class)
	private Sale sale;

	@ManyToOne(targetEntity = Seller.class)
	private Seller seller;

	public Report() {
		super();
	}

	public Report(String reason, Sale sale, Seller seller) {
		this.reason = reason;
		this.sale = sale;
		this.seller = seller;
		this.reportDate = new Date();
	}


	public Long getId() {
		return id;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public Date getReportDate() {
		return reportDate;
	}

	public Sale getSale() {
		return sale;
	}

	public void setSale(Sale sale) {
		this.sale = sale;
	}

	public Seller getSeller() {
		return seller;
	}

	public void setSeller(Seller seller) {
		this.seller = seller;
	}
}
