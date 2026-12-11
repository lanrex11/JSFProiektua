package businessLogic;

import java.io.File;
import java.util.Date;
import java.util.List;

import dataAccess.HibernateDataAccess;
import domain.Sale;
import domain.Report;
import domain.User;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import exceptions.UserAlreadyExistException;

import java.awt.image.BufferedImage;
import java.awt.Image;
import javax.imageio.ImageIO;
import java.io.IOException;

/**
 * It implements the business logic as a web service.
 */
public class BLFacadeImplementation implements BLFacade {
	private static final int baseSize = 160;

	private static final String basePath = "src/main/resources/images/";
	HibernateDataAccess dbManager;

	public BLFacadeImplementation(boolean hasieratuDB) {
		System.out.println("Creating BLFacadeImplementation instance");
		dbManager = new HibernateDataAccess();
		if (hasieratuDB) {
			dbManager.initializeDB();
			System.out.println("FACADEN hasieratua");
		}
	}

	/**
	 * {@inheritDoc}
	 */

	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file) throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {

		Sale product = dbManager.createSale(title, description, status, price, pubDate, sellerEmail, file);

		return product;
	};

	/**
	 * {@inheritDoc}
	 */

	public List<Sale> getPublishedSales(String iragazkia, Date pubDate, String email) {

		List<Sale> rides = dbManager.getPublishedSales(iragazkia, pubDate, email);

		return rides;
	}
	@Override
	public List<Sale> getPublishedSalesByDesk(String iragazkia, Date date) {
		List<Sale> rides = dbManager.getPublishedSalesByDesk(iragazkia, date);
		return rides;
	}


	public String register(String email, String name, String pass) throws UserAlreadyExistException {
		return dbManager.register(email, name, pass);
	}

	public User isLogin(String email, String pass) {
		return dbManager.isLogin(email, pass);
	}

	public boolean reportSale(Integer saleNumber, String reason) {
		return dbManager.reportSale(saleNumber, reason);
	}

	public List<Report> getReportsForSeller(String sellerEmail) {
		return dbManager.getReportsForSeller(sellerEmail);
	}

	public boolean addToWishList(String sellerEmail, Integer saleNumber) {
		return dbManager.addToWishList(sellerEmail, saleNumber);
	}

	public boolean removeFromWishList(String sellerEmail, Integer saleNumber) {
		return dbManager.removeFromWishList(sellerEmail, saleNumber);
	}

	public List<Sale> getWishList(String sellerEmail) {
		return dbManager.getWishList(sellerEmail);
	}

	/**
	 * {@inheritDoc}
	 */
	public BufferedImage getFile(String fileName) {
		return dbManager.getFile(fileName);
	}

	/**
	 * {@inheritDoc}
	 */

	public void initializeBD() {

		dbManager.initializeDB();

	}

	/**
	 * {@inheritDoc}
	 */
	public Image downloadImage(String imageName) {
		File image = new File(basePath + imageName);
		try {
			return ImageIO.read(image);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}


}
