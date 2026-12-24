package com.dure.imonitor.social.request;

import java.text.SimpleDateFormat;
import java.util.Date;

public class TestSnatchbotRequest {

	public static void main(String[] args) {
		String requestParams = "Thu Feb 11 2021";
		try {
			SimpleDateFormat parser = new SimpleDateFormat("EEE MMM d yyyy");
			Date date = parser.parse(requestParams);
			SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
			String formattedDate = formatter.format(date);
			
			Date todaysDate = new Date();
			String formattedTodaysDate = formatter.format(todaysDate);
			
			String number = "55555555.0";
			
			long LongNum = Long.parseLong(String.valueOf(Integer.valueOf((int)Double.parseDouble(number))));
			
			
			System.out.println(LongNum);
			
						   
			   
			/*
			 * SimpleDateFormat sdfo = new SimpleDateFormat("EEE MMM dd yyyy"); Date
			 * pillDate = sdfo.parse(requestParams); Date todaysDate = sdfo.parse(new
			 * Date().toString());
			 */
			if(formattedDate.equals(formattedTodaysDate))
			{
				System.out.println("Dates are equal");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	/*
	 * public static Map<String, Object> splitValues(String query) throws
	 * UnsupportedEncodingException { Map<String, Object> query_pairs = new
	 * LinkedHashMap<String, Object>(); String[] pairs = query.split("&"); for
	 * (String pair : pairs) { int idx = pair.indexOf("=");
	 * query_pairs.put(URLDecoder.decode(pair.substring(0, idx), "UTF-8"),
	 * URLDecoder.decode(pair.substring(idx + 1), "UTF-8"));
	 * System.out.println(URLDecoder.decode(pair.substring(0, idx), "UTF-8") +
	 * "         " + URLDecoder.decode(pair.substring(idx+1), "UTF-8")); } return
	 * query_pairs; }
	 */
}
