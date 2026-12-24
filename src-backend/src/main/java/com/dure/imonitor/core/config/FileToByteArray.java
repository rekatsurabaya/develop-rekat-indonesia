package com.dure.imonitor.core.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Base64;

import org.springframework.stereotype.Component;

@Component
public class FileToByteArray {
	public byte[] method(File file)
	        throws IOException
	    {
			// Creating an object of FileInputStream to
	        // read from a file
	        FileInputStream fl = new FileInputStream(file);
	  
	        // Now creating byte array of same length as file
	        byte[] arr = new byte[(int)file.length()];
	  
	        // Reading file content to byte array
	        // using standard read() method
	        fl.read(arr);
	  
	        // lastly closing an instance of file input stream
	        // to avoid memory leakage
	        fl.close();
	  
	        // Returning above byte array
	        return arr;
	    }
	
	public String encoder(String filePath) {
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
