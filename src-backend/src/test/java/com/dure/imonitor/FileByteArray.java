package com.dure.imonitor;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Base64;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class FileByteArray {

	private static final Logger logger = LogManager.getLogger(FileByteArray.class);
	
	public static void main(String[] args) {
		
		String filePath = "C:\\Users\\rahul\\Downloads\\case_1658818380093.pdf";
		
		File file = new File(filePath);
		
		//FileToByteArray fileToByteArray = new FileToByteArray();
		
		try {
			
			/*byte[] fileDataArray = readFile(filePath);
			
			System.out.println(fileDataArray);
			
			InputStream is = new FileInputStream(file);
	        String temp = Hex.encodeHexString(IOUtils.toByteArray(is));
	        byte[] bytes = IOUtils.toByteArray(is);
	        
	        System.out.println(bytes);*/
	        
	        
	        /*String tempData = Base64.encodeBase64String(IOUtils.toByteArray(is));            
	        byte[] b = Base64.decodeBase64(tempData);
	        System.out.println(b);*/
			
			String encodingStr = encoder(filePath);
			
			logger.info("encodingString : "+encodingStr);
			
			System.out.println(encodingStr);
			
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	

	}
	
	public static byte[] readFile(String file) throws IOException {
		 
		   File f = new File(file);
		 
		   // work only for 2GB file, because array index can only up to Integer.MAX
		 
		   byte[] buffer = new byte[(int)f.length()];
		 
		   FileInputStream is = new FileInputStream(file);
		 
		   is.read(buffer);
		 
		   is.close();
		 
		   return  buffer;
		 
		}
	
	public static String encoder(String filePath) {
        String base64File = "";
        File file = new File(filePath);
        try (FileInputStream imageInFile = new FileInputStream(file)) {
            // Reading a file from file system
            byte fileData[] = new byte[(int) file.length()];
            imageInFile.read(fileData);
            base64File = Base64.getEncoder().encodeToString(fileData);
        } catch (FileNotFoundException e) {
            System.out.println("File not found" + e);
        } catch (IOException ioe) {
            System.out.println("Exception while reading the file " + ioe);
        }
        return base64File;
    }
}
	

