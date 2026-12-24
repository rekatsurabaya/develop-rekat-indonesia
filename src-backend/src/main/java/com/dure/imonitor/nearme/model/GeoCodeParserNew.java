package com.dure.imonitor.nearme.model;

import java.io.IOException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.sf.json.JSONArray;



public class GeoCodeParserNew {
 public static void main(String [] args) throws IOException, ParseException {
	// IO
   List<Long> sectionIds = new ArrayList<Long>();
   List<Long> questionResponse = new ArrayList<Long>();
   JSONArray array = new JSONArray();
   
   sectionIds.add(1L);
   sectionIds.add(2L);
   
   
   for(Long l:sectionIds) {
	   questionResponse = new ArrayList<Long>();
	  if(l.equals(1L)) {
		  questionResponse.add(3L);
		  questionResponse.add(5L);  
	  }
	  else if(l.equals(2L)) {
		  questionResponse.add(4L);
		  questionResponse.add(6L);
	  }
	  array.add(questionResponse);
   }
   System.out.println(sectionIds);
   System.out.println(array);
   
   
   
   for(int i=0;i<sectionIds.size();i++) {
	   questionResponse = new ArrayList<Long>();
	   for(int j=i;j<array.size();j++) {
		   if(i==j) {
			   System.out.println(sectionIds.get(i));
			   System.out.println(array.get(j));
			   questionResponse = (List<Long>) array.get(j);
			   for (Long aQuestionResponse : questionResponse) {
				 System.out.println(aQuestionResponse);  
			   }
		   }
		   break;
	   }
	   System.out.println(sectionIds.get(i) + " " +questionResponse);
   }
   
   String dateString = "2021-12-12 14:14:00";
   
   SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
   Date date = simpleDateFormat.parse(dateString);
   System.out.println();
   
   String testDate = "2021-12-12 14:14:00";
   DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
   Date dateFormat = formatter.parse(testDate);
   System.out.println(dateFormat);
		   
   
   List<Integer> descUserList = new ArrayList<Integer>();
   List<Integer> randomList = new ArrayList<Integer>();
   
   List<Integer> finalList = new ArrayList<Integer>();
   
   descUserList.add(8);descUserList.add(6);descUserList.add(5);descUserList.add(4);descUserList.add(3);descUserList.add(2);descUserList.add(1);
   randomList.add(3);randomList.add(5);randomList.add(2);randomList.add(1);randomList.add(4);
   
  // List<Integer> common = randomList.stream().filter(descUserList::contains).collect(Collectors.toList());
   
   randomList.retainAll(descUserList);
   
   System.out.println(randomList);
   
   finalList.addAll(randomList);
   
   descUserList.removeAll(randomList);
   
   System.out.println(descUserList);
   
   finalList.addAll(descUserList);
   
   List<Integer> subList = new ArrayList<Integer>();
   if(10>finalList.size())
	   subList = finalList.subList(5, 150-(150-finalList.size()));
   else
	   subList = finalList.subList(5, finalList.size()); 
   
   System.out.println(subList);
   
   System.out.println(finalList);
   
   
   String all_vals = "Geneva,Generic,Basel,Ball,Kyiv,Bagen";
   all_vals=all_vals.trim();
   String checkValue = "Gen";
   List<String> list = Arrays.asList(all_vals.split(","));
   if (list.contains(checkValue)) {
	   System.out.println(checkValue);
   }
   for(String s : list) {
	   if(s.contains(checkValue)) {
		   System.out.println(s);
	   }
   }
   
   
   ArrayList<String> emails = new ArrayList<String>();  
   
   emails.add("javaTpoint@domain.co.in");   //true
   emails.add("javaTpoint@domain.com");  //true
   emails.add("javaTpoint.name@domain.com");  //true
   emails.add("javaTpoint#@domain.co.in");  //true
   //Add invalid emails in list  
   emails.add(".javaTpoint@yahoo.com");  //false
   emails.add("javaTpoint@yahoo.com.");  //false
   emails.add("javaTpoint@yahoo..com");  //false
   emails.add("javaTpoint@yahoo.c");  //false
   emails.add("javaTpoint@yahoo.corporate");  //false
   emails.add("java$Tpoint@outlook.com"); //false
   emails.add("\";return 'a'=='b' && ''='");//false
   emails.add("用户名@领域.电脑");//false
   //Regular Expression 
  // String regex = "^[\\w!#$%&'*+/=?`{|}~^-]+(?:\\.[\\w!#$%&'*+/=?`{|}~^-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,6}$";  
  String regex = "^(?=.{1,64}@)[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)*@[^-][A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,6})$";
   //Compile regular expression to get the pattern  
   Pattern pattern = Pattern.compile(regex);  
   //Iterate emails array list  
   for(String email : emails){  
       //Create instance of matcher   
       Matcher matcher = pattern.matcher(email);  
       System.out.println(email +" : "+ matcher.matches()+"\n");  
   }  
   
   
   
 }
	  

}


