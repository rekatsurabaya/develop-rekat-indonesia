package com.dure.imonitor.core.utils;

import java.security.SecureRandom;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class CommonUtils {

    public static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static Date getCurrentDate() throws ParseException {

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DATE_FORMAT);

        String dateString = simpleDateFormat.format(new Date());
        Date date = simpleDateFormat.parse(dateString);

        return date;
    }
    
    public static String generateRandomPassword(int len)
	{
		// ASCII range - alphanumeric (0-9, a-z, A-Z)
		final String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

		final String capitalLetters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
		final String lowerLetters = "abcdefghijklmnopqrstuvwxyz";
		final String numbers = "0123456789";
		final String specialCharacters = "@!#$%*+";
		SecureRandom random = new SecureRandom();
		StringBuilder sb = new StringBuilder();

		// each iteration of loop choose a character randomly from the given ASCII range
		// and append it to StringBuilder instance

		for (int i = 0; i < 4; i++) {
			int randomIndex = random.nextInt(capitalLetters.length());
			sb.append(capitalLetters.charAt(randomIndex));
		}
		for (int i = 0; i < 2; i++) {
			int randomIndex = random.nextInt(numbers.length());
			sb.append(numbers.charAt(randomIndex));
		}
		for (int i = 0; i < 2; i++) {
			int randomIndex = random.nextInt(specialCharacters.length());
			sb.append(specialCharacters.charAt(randomIndex));
		}
		
		for (int i = 0; i < 3; i++) {
			int randomIndex = random.nextInt(lowerLetters.length());
			sb.append(lowerLetters.charAt(randomIndex));
		}
		

		return sb.toString();
	}
    
	public static Date getStartDateForLastGivenDays(Integer numberOfDays) throws ParseException {

		numberOfDays = (numberOfDays != 0) ? (numberOfDays - 1) : numberOfDays;
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DATE, -numberOfDays);
		Date date = cal.getTime();
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		String dateString = format.format(date);
		
		return format.parse(dateString);
	}
	
	
	public static Date getStartDateForLastGivenMonth(Integer numberOfDays, Date to) throws ParseException {

		numberOfDays = (numberOfDays != 0) ? (numberOfDays - 1) : numberOfDays;
		Calendar cal = Calendar.getInstance();
		cal.setTime(to);
		cal.add(cal.DATE, -numberOfDays);
		Date date = cal.getTime();
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		String dateString = format.format(date);
		
		return format.parse(dateString);
	}
	
	//new 
	public static Date getRolling12MonthsStartDate(Date to) {

	    Calendar cal = Calendar.getInstance();
	    cal.setTime(to);

	    // Go back 11 months
	    cal.add(Calendar.MONTH, -11);

	    // First day of that month
	    cal.set(Calendar.DAY_OF_MONTH, 1);

	    // Remove time
	    cal.set(Calendar.HOUR_OF_DAY, 0);
	    cal.set(Calendar.MINUTE, 0);
	    cal.set(Calendar.SECOND, 0);
	    cal.set(Calendar.MILLISECOND, 0);

	    return cal.getTime();
	}
    
    public static Date getDate(String dateString) throws ParseException {
    	
    	SimpleDateFormat format = new SimpleDateFormat(DATE_FORMAT);
    	return format.parse(dateString);
    }
    
    public static String getDateString(Date date) {
    	
    	SimpleDateFormat format = new SimpleDateFormat(DATE_FORMAT);
    	return format.format(date);
    }

}
