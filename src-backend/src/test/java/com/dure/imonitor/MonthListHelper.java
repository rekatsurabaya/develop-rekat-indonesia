package com.dure.imonitor;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Set;

public class MonthListHelper {
public static List<Integer> getMissingMonths(Set<Integer> monthList, Date date) {
        
        // Create a Calendar object with the current date and time
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        Date d=new Date();  
    
        int currentyear=d.getYear()+1900; 
        
        
        Calendar cal = Calendar.getInstance();
        calendar.setTime(date);
        	
        // Set the month and year of the input date to the Calendar object
        calendar.setTime(date);
        
        // Get the month and year of the input date
        int inputMonth = cal.get(Calendar.MONTH);
        int inputYear = cal.get(Calendar.YEAR);
        
        // Create a list to store the missing months
        List<Integer> missingMonths = new ArrayList<>();
        
        // Loop through the months from the input date until the current month
        for (int year = inputYear; year <= calendar.get(Calendar.YEAR); year++) {
            int startMonth = (year == currentyear) ? inputMonth:0; //0 for Calendar.JANUARY
            int endMonth = (year == currentyear) ? calendar.get(Calendar.MONTH) : 11; //11 for Calendar.DECEMBER
            for (int month = startMonth; month <= endMonth; month++) {
                // Check if the month is not in the monthList
                if (!monthList.contains(month)) {
                    // Add the month to the missingMonths list
                    missingMonths.add(month);
                }
            }
        }
        
        return missingMonths;
    }
    
   
}
