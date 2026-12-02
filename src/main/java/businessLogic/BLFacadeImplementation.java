package businessLogic;
import java.io.File;
import java.util.Date;
import java.util.List;

import dataAccess.DataAccess;
import dataAccess.HibernateDataAccess;
import domain.Sale;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

import java.awt.image.BufferedImage;
import java.awt.Image;
import javax.imageio.ImageIO;
import java.io.IOException;


/**
 * It implements the business logic as a web service.
 */
public class BLFacadeImplementation  implements BLFacade {
	 private static final int baseSize = 160;

		private static final String basePath="src/main/resources/images/";
	HibernateDataAccess dbManager;

	public BLFacadeImplementation()  {		
		System.out.println("Creating BLFacadeImplementation instance");
		dbManager=new HibernateDataAccess();		
	}
	
    public BLFacadeImplementation(HibernateDataAccess da)  {
		System.out.println("Creating BLFacadeImplementation instance with DataAccess parameter");
		dbManager=da;		
	}
    

	/**
	 * {@inheritDoc}
	 */
   
	public Sale createSale(String title, String description,int status, float price, Date pubDate, String sellerEmail, File file) throws  ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		
		Sale product=dbManager.createSale(title, description, status, price, pubDate, sellerEmail, file);		
		
		return product;
   };
	
   /**
    * {@inheritDoc}
    */
	 
	public List<Sale> getSales(String desc){
		
		List<Sale>  rides=dbManager.getSales(desc);
		
		return rides;
	}
	
	/**
	    * {@inheritDoc}
	    */
		 
		public List<Sale> getPublishedSales(String desc, Date pubDate) {
			
			List<Sale>  rides=dbManager.getPublishedSales(desc,pubDate);
			
			return rides;
		}
	/**
	    * {@inheritDoc}
	    */
	 public BufferedImage getFile(String fileName) {
		return dbManager.getFile(fileName);
	}

    
	public void close() {
		DataAccess dB4oManager=new DataAccess();
		dB4oManager.close();

	}

	/**
	 * {@inheritDoc}
	 */
    	
	 public void initializeBD(){
    	
		dbManager.initializeDB();
		
	}
    /**
	 * {@inheritDoc}
	 */
     public Image downloadImage(String imageName) {
        File image = new File(basePath+imageName);
        try {
            return ImageIO.read(image);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    
}