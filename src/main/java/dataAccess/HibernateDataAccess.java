package dataAccess;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;

import javax.imageio.ImageIO;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import domain.Seller;
import domain.User;
import domain.Admin;
import domain.Report;
import domain.Sale;
import enums.SaleStatusType;
import configuration.UtilDate;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import exceptions.UserAlreadyExistException;

/**
 * It implements the data access to the objectDb database
 */
public class HibernateDataAccess {

	private static final int baseSize = 160;
	private static final String basePath = "src/main/resources/images/";

	public HibernateDataAccess() {

	}

	/**
	 * This method initializes the database with some products and sellers. This
	 * method is invoked by the business logic (constructor of
	 * BLFacadeImplementation) when the option "initialize" is declared in the tag
	 * dataBaseOpenMode of resources/config.xml file
	 */
	public void initializeDB() {

		EntityManager em = JPAUtil.getEntityManager();

		try {
			em.getTransaction().begin();

			// Create sellers
			Seller seller1 = new Seller("seller1@gmail.com", "Aitor Fernandez","123");
			Seller seller2 = new Seller("seller22@gmailasd.com", "Ane Gaztañaga","111");
			Seller seller3 = new Seller("seller3@gmail.com", "Test Seller","222");
			
			Admin admin = new Admin("ad1@admin.com", "admin");

			// Create products
			Date today = UtilDate.trim(new Date());

			seller1.addSale("futbol baloia", "oso polita, gutxi erabilita", 2, 10, today, null);
			seller1.addSale("salomon mendiko botak", "44 zenbakia, 3 ateraldi", 2, 20, today, null);
			seller1.addSale("samsung 42\" telebista", "berria, erabili gabe", 1, 175, today, null);

			seller2.addSale("imac 27", "7 urte, dena ondo dabil", 1, 200, today, null);
			seller2.addSale("iphone 17", "oso gutxi erabilita", 2, 400, today, null);
			seller2.addSale("orbea mendiko bizikleta", "29\" 10 urte, mantenua behar du", 3, 225, today, null);
			seller2.addSale("polar kilor erlojua", "Vantage M, ondo dago", 3, 30, today, null);

			seller3.addSale("sukaldeko mahaia", "1.8*0.8, 4 aulkiekin. Prezio finkoa", 3, 45, today, null);

			// Seller bat persistitzean bere Sale-ak ere ==> Cascadan persistitu
			// (Seller:@OneToMany(fetch=FetchType.EAGER, cascade=CascadeType.PERSIST))
			em.persist(seller1);
			em.persist(seller2);
			em.persist(seller3);
			em.persist(admin);

			em.getTransaction().commit();
			System.out.println("Db initialized");
			System.out.println("Hibernaten hasieratua");

		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			e.printStackTrace();
		}finally {
			em.close();
		}
	}

	/**
	 * This method creates/adds a product to a seller
	 * 
	 * @param title           of the product
	 * @param description     of the product
	 * @param status
	 * @param selling         price
	 * @param category        of a product
	 * @param publicationDate
	 * @return Product
	 * @throws SaleAlreadyExistException if the same product already exists for the
	 *                                   seller
	 * @throws ParamNullException
	 */
	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException, ParamNullException {

		System.out.println(">> DataAccess: createSale=> title= " + title + " seller=" + sellerEmail);
		if (title == null || description == null || pubDate == null || sellerEmail == null)
			throw new ParamNullException(
					//ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ParamNullException"));
					"DataAccess.ParamNullException");

		if (pubDate.before(UtilDate.trim(new Date()))) {
			throw new MustBeLaterThanTodayException(
					//ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ErrorSaleMustBeLaterThanToday"));
					"DataAccess.ErrorSaleMustBeLaterThanToday");
		}
		//if (file==null)
			//throw new FileNotUploadedException(
					//ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ErrorFileNotUploadedException"));
					//"DataAccess.ErrorFileNotUploadedException");
		
		EntityManager em = JPAUtil.getEntityManager();
		
		try {
			em.getTransaction().begin();

			Seller seller = em.find(Seller.class, sellerEmail);
			//seller null ==> Errorea
			if (seller.doesSaleExists(title)) {
				em.getTransaction().commit();
				throw new SaleAlreadyExistException(
						ResourceBundle.getBundle("Etiquetas").getString("DataAccess.SaleAlreadyExist"));
			}

			Sale sale = seller.addSale(title, description, status, price, pubDate, file);

			em.getTransaction().commit();
			System.out.println("sale stored " + sale + " " + seller);

			return sale;
		} catch (NullPointerException e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			//Sale a sortu ez bada, errorea altxa
			throw e;
		}finally {
			em.close();

		}
	}

	
	/**
	 * This method retrieves the products that contain a desc text in a title and
	 * the publicationDate today or before
	 * 
	 * @param iragazkia the text to search
	 * @return collection of products that contain desc in a title
	 */
	public List<Sale> getPublishedSales(String iragazkia, Date pubDate, String email) {
		System.out.println(">> DataAccess: getProducts=> from= " + iragazkia);
		EntityManager em = JPAUtil.getEntityManager();
		List<Sale> res = new ArrayList<Sale>();
		TypedQuery<Sale> query = em.createQuery(
				"SELECT s FROM Sale s WHERE s.title LIKE ?1 AND s.pubDate <= ?2 AND s.saleStatus = ?3",
				Sale.class);
		query.setParameter(1, "%" + iragazkia + "%");
		query.setParameter(2, pubDate);
		query.setParameter(3, SaleStatusType.ON_SALE);

		//Lazy erabiltzen bada, produktuak kargatu
		List<Sale> sales = query.getResultList();
		for (Sale sale : sales) {
			if (!sale.getSeller().getEmail().equals(email))
				res.add(sale);
		}
		em.close();
		return res;
	}
	
	public List<Sale> getPublishedSalesByDesk(String iragazkia, Date pubDate) {
		System.out.println(">> DataAccess: getProducts=> from= " + iragazkia);
		EntityManager em = JPAUtil.getEntityManager();
		List<Sale> res = new ArrayList<Sale>();
		TypedQuery<Sale> query = em.createQuery(
				"SELECT s FROM Sale s WHERE s.description LIKE ?1 AND s.pubDate <= ?2 AND s.saleStatus = ?3",
				Sale.class);
		query.setParameter(1, "%" + iragazkia + "%");
		query.setParameter(2, pubDate);
		query.setParameter(3, SaleStatusType.ON_SALE);

		//Lazy erabiltzen bada, produktuak kargatu
		List<Sale> sales = query.getResultList();
		for (Sale sale : sales) {
			res.add(sale);
		}
		em.close();
		return res;
	}

	public boolean addToWishList(String sellerEmail, Integer saleNumber) {
		if (sellerEmail == null || saleNumber == null) {
			return false;
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Seller seller = em.find(Seller.class, sellerEmail);
			Sale sale = em.find(Sale.class, saleNumber);
			if (seller == null || sale == null || sale.getSaleStatus() != SaleStatusType.ON_SALE) {
				em.getTransaction().rollback();
				return false;
			}

			if (!seller.addToWishList(sale)) {
				em.getTransaction().commit();
				return false;
			}

			em.getTransaction().commit();
			return true;
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public boolean removeFromWishList(String sellerEmail, Integer saleNumber) {
		if (sellerEmail == null || saleNumber == null) {
			return false;
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Seller seller = em.find(Seller.class, sellerEmail);
			if (seller == null || !seller.removeFromWishList(saleNumber)) {
				em.getTransaction().rollback();
				return false;
			}

			em.getTransaction().commit();
			return true;
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public List<Sale> getWishList(String sellerEmail) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Sale> query = em.createQuery(
					"SELECT s FROM Seller seller JOIN seller.wishList s WHERE seller.email = ?1 ORDER BY s.pubDate DESC",
					Sale.class);
			query.setParameter(1, sellerEmail);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	public boolean reportSale(Integer saleNumber, String reason) {
		if (saleNumber == null || reason == null || reason.length() == 0) {
			return false;
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Sale sale = em.find(Sale.class, saleNumber);
			
			//Arazoak ez egotea ziurtatu
			if (sale == null || sale.getSaleStatus() != SaleStatusType.ON_SALE) {
				em.getTransaction().rollback();
				return false;
			}

			sale.setSaleStatus(SaleStatusType.ADMIN_REPORTED);
			em.persist(new Report(reason.trim(), sale, sale.getSeller()));
			em.getTransaction().commit();
			return true;
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public List<Report> getReportsForSeller(String sellerEmail) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Report> query = em.createQuery(
					"SELECT r FROM Report r WHERE r.seller.email = ?1 ORDER BY r.reportDate DESC", Report.class);
			query.setParameter(1, sellerEmail);
			return query.getResultList();
		} finally {
			em.close();
		}
	}
	
	public String register(String email, String name, String pass) throws UserAlreadyExistException {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			if (em.find(Seller.class, email) != null) {
				throw new UserAlreadyExistException("User already exists: " + email);
			}

			Seller seller = new Seller(email, name, pass);
			em.persist(seller);
			em.getTransaction().commit();
			return "ok_register";
		} catch (UserAlreadyExistException e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		}  finally {
			em.close();
		}
	}

	public User isLogin(String email, String pass) {
		if (email == null || pass == null) {
			return null;
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<User> query = em.createQuery(
					"SELECT u FROM User u WHERE u.email = ?1 AND u.password = ?2", User.class);
			query.setParameter(1, email.trim());
			query.setParameter(2, pass.trim());
			List<User> users = query.getResultList();
			return users.isEmpty() ? null : users.get(0);
		} finally {
			em.close();
		}
	}



	

	public BufferedImage getFile(String fileName) {
		File file = new File(basePath + fileName);
		BufferedImage targetImg = null;
		try {
			targetImg = rescale(ImageIO.read(file));
		} catch (IOException ex) {
			// Logger.getLogger(MainAppFrame.class.getName()).log(Level.SEVERE, null, ex);
		}
		return targetImg;

	}

	public BufferedImage rescale(BufferedImage originalImage) {
		System.out.println("rescale " + originalImage);
		BufferedImage resizedImage = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = resizedImage.createGraphics();
		g.drawImage(originalImage, 0, 0, baseSize, baseSize, null);
		g.dispose();
		return resizedImage;
	}


}
