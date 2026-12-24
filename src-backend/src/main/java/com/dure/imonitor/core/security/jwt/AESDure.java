package com.dure.imonitor.core.security.jwt;

import java.security.Key;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;

public class AESDure {
	
	static final String passphrase ="dure@techno";
	private static final String ALGO = "AES";
	  private static final byte[] keyValue =
	            new byte[]{'D', 'u', 'r', 'e', 'T', 'e', 'c', 'H', 'n', 'o', 'L', 'o', 'g', 'i', 'e', 'S'};

	    /**
	     * Encrypt a string with AES algorithm.
	     *
	     * @param data is a string
	     * @return the encrypted string
	     */
	    public static String encrypt(String data) throws Exception {
	        Key key = generateKey();
	        Cipher c = Cipher.getInstance(ALGO);
	        c.init(Cipher.ENCRYPT_MODE, key);
	        byte[] encVal = c.doFinal(data.getBytes());
	        return Base64.encodeBase64String(encVal);
	    }

	    /**
	     * Decrypt a string with AES algorithm.
	     *
	     * @param encryptedData is a string
	     * @return the decrypted string
	     */
	    public static String decrypt(String encryptedData) throws Exception {
	        Key key = generateKey();
	        Cipher c = Cipher.getInstance(ALGO);
	        c.init(Cipher.DECRYPT_MODE, key);
	        byte[] decordedValue = Base64.decodeBase64(encryptedData);
	        byte[] decValue = c.doFinal(decordedValue);
	        return new String(decValue);
	    }

	    /**
	     * Generate a new encryption key.
	     */
	    private static Key generateKey() throws Exception {
	        return new SecretKeySpec(keyValue, ALGO);
	    }
	    
	    public static String decryptString(String encryptedString,String salt, String iv){
	    	String decrptedString = "";
	    	int iterationCount = 1000;
	        int keySize = 256;
	        	         
	        AesUtil aesUtil = new AesUtil(keySize, iterationCount);
	        decrptedString = aesUtil.decrypt(salt, iv, passphrase, encryptedString);
	        
	        return decrptedString;
	    }
	    
	    public static void main(String[] args) {
       
	    	

        String salt = "fe3387ac3501871171a08a140d2edab2";
	    	String iv = "d5241611f942bc1fbd49ff31dc6557d7";
	    	String encryptedString = "FDVlFlLJQD0ptxg3rWeXUpYKkdaIBK/5ZsFH4aHz1LsH5YSHkXOEn9ivocvG1yvlut/tUEWtopBHbPoGBKijBZeVn/eh+MrSLiaI0tOwzAz7WxvxkyqMfVlVc/surMDAgiHBmQlaXvjTTz/coyfOUnojH2WSackU5OCg1A1Bg3KyII3uQdyKWkdLpA07FGaWlvorUN3AOGmVoCGafgWJFwX+kSBYYLXGb2kfGlIzf1GYZQVYBuuaXMhk5dcQ1i45PlDFu8fUMKMXQPBmCiss1sgNRVDGf9WM0R5MuCLzBeLUw9Ns/ziW5lY7FwRMH3DsM0/WdnEM5hSTKm5BMS4SAwygEBkbq6IEP7uthvatPo4ST//aHtd8O55uQuthHsoE/LHu4H4yOg6CF2UysGyHWFySZjlF0gc1iaHy1VPa8u88dm4gUA+63mp81n0/bFy9X3zbVNQrpHDR284NOgByvQd7eQyMjE0UJalgg+NsE5hsCXkjEiyckOpl4SMRIJJrv2IvUCzRYlay61ullHI2dVFBKFgdj2L6gzDYZ/w33fDN8q1MNr/SMHZTDn1mz5umqv8BfDdy/hXFwg3PKm76n26NAeQMqdGjjqQpvX9TP9o+1ilRS5U7NkqAe5QF2fS50d+kLHaJEpNWWLYHFiL9fg==";	    	
	    	System.out.println("Decrypted Request = "+decryptString(encryptedString,salt,iv));
	    }
	
}