package com.dure.imonitor;

import java.nio.charset.Charset;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import com.dure.imonitor.core.utils.MD5Utils;

public class CheckCharacterEncoding {
	 public static void main(String[] args) throws Exception {
	        System.out.println("file.encoding="  +System.getProperty("file.encoding"));
	        System.out.println("Charset.defaultCharset="+Charset.defaultCharset());
	         System.out.println(System.getProperty("java.io.tmpdir"));
		      ZoneId zoneId = ZoneId.systemDefault();
		        System.out.println("Server Time Zone: " +zoneId);

		        // Get the current time in the server's timezone
		        ZonedDateTime currentTime = ZonedDateTime.now(zoneId);
		        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");
		        System.out.println("Current Server Time: "  +currentTime.format(formatter));
		        System.out.println(MD5Utils.md5Hex("Kh@1234"));
         
	 }
}
