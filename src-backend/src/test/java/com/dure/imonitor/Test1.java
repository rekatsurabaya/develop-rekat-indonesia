package com.dure.imonitor;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ValueRange;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

public class Test1 {

	public static void main(String args[]) throws IOException, org.codehaus.jettison.json.JSONException {
		/*
		 * BufferedReader reader = new BufferedReader(new
		 * InputStreamReader(((HttpURLConnection) (new URL(
		 * "https://oneimpact-uat-default-rtdb.firebaseio.com/f4399405dc48e9bf94bd06b3f06bbe2f/user_usage.json"
		 * )) .openConnection()).getInputStream(), Charset.forName("UTF-8")));
		 * 
		 * 
		 * 
		 * StringBuilder sb = new StringBuilder(); for (int c; (c = reader.read()) >=
		 * 0;) sb.append((char) c); String response = sb.toString();
		 * if(!response.equals("null")) {
		 * 
		 * JSONObject json = JSONObject.fromObject(response); for(int
		 * i=0;i<json.size();i++) {
		 * 
		 * }
		 * 
		 * 
		 * }
		 */
		Integer a = 2023%4;
		System.out.println(a);
		
		LocalDateTime fromDate = LocalDateTime.parse("2024"+"-"+"03"+"-31T23:59:59");
		//LocalDateTime fromDate = LocalDateTime.parse("2018-05-05T11:50:55");
		LocalDateTime toDate = LocalDateTime.parse("2024"+"-"+"03"+"-01T00:00:00");
		DateTimeFormatter dateTimeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
	    try {
			Date startDate = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").parse(fromDate.format(dateTimeFormat));
			Date endDate = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").parse(toDate.format(dateTimeFormat));
		System.out.println(startDate+"----------------->"+endDate);
	    } catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	    
		 
		
		
		
		String hhhh = "1";
		hhhh = String.valueOf(hhhh.charAt(hhhh.length()-1));
		System.out.println(hhhh);
		
		String dataStr = "123,456";
		Integer dataInteger = Integer.valueOf(dataStr);
		System.out.println(dataInteger);
		
	boolean dataFlag = getFlagData(null);
	System.out.println(dataFlag);
	
		
		String dataInt = "1234656767";
		
		System.out.println(Integer.valueOf(dataInt));
		
		
		
		
	
			Date d=new Date();
		Instant now = Instant.now(); //current date
		Instant before = now.minus(Duration.ofDays(50));
		Instant AfterOneDay = now.minus(Duration.ofDays(6));
		Date dateBefore = Date.from(before);
		Date datenow = Date.from(now);
		Calendar calendar = new GregorianCalendar();
		calendar.setTime(dateBefore);
		calendar.get(Calendar.MONTH);
		calendar.get(Calendar.JANUARY
				);

		System.out.println(calendar.get(Calendar.MONTH)+":"+datenow.getMonth());
	
		
		
		 Set<Integer> monthList1 = new HashSet<>(Arrays.asList(Calendar.JANUARY, Calendar.FEBRUARY));
	        Date date1 = new GregorianCalendar(2023, Calendar.MARCH, 1).getTime();
	        List<Integer> missingMonths1 = MonthListHelper.getMissingMonths(monthList1, date1);
	        System.out.println(missingMonths1); // Output: [3]
	        
	        // Example 2: Input date is June 2022
	        Set<Integer> monthList2 = new HashSet<>(Arrays.asList(Calendar.JANUARY, Calendar.FEBRUARY));
	        Date date2 = new GregorianCalendar(2022, Calendar.JUNE, 1).getTime();
	        List<Integer> missingMonths2 = MonthListHelper.getMissingMonths(monthList2, date2);
	        System.out.println(missingMonths2); // Output: [6, 7, 8, 9, 10, 11, 12, 1, 2, 3]
		
		
		
		
		
		Date afterOneDay = Date.from(AfterOneDay);
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		try {
			Date currentDate = sdf.parse(sdf.format(datenow));
			Date minusSixDate = sdf.parse(sdf.format(afterOneDay));
			Date minusSevenDate = sdf.parse(sdf.format(dateBefore));
			System.out.println(sdf.format(currentDate));
			System.out.println(sdf.format(minusSixDate));
			System.out.println(sdf.format(minusSevenDate));
			
		} catch (Exception e) {
			e.printStackTrace();
			e.printStackTrace();
		}
		
		
		
		
		String str = "0,0,1,1,1,0,1,1,0,0";
		String strArr[] = str.split(",");
		boolean flag = false;
		for(String var : strArr) {
			if("1".equalsIgnoreCase(var)) {
				System.out.println("start timing");
				flag=true;
			}
			else if("0".equalsIgnoreCase(var)) {
				System.out.println("stop timing");
				flag=false;
			}
		}
		
		if(flag)
			System.out.println("machine start");
		else
			System.out.println("machine stop");
		
		

		String s="5";
		System.out.println(Integer.valueOf(s));
		LocalDate date=LocalDate.now();
		System.out.println(date);
		Integer month=date.getMonth().getValue();
		System.out.println(month);
		// Map<String,Map<String,ValueRange>> map1=new HashMap<String,Map<String,ValueRange>>();
		  Map<String,String> count= new HashMap<String,String>();
		  count.put("Hello", "0-10");
		  
		  //map1.put("Test",count);
			
			  for(Map.Entry<String,String> tst:count.entrySet()) {
				 String[] parts= tst.getValue().split("-",2);
				  System.out.println(parts[0]+parts[1]);
				ValueRange vr=  ValueRange.of(Integer.valueOf(parts[0]), Integer.valueOf(parts[1]));
				System.out.println(vr.isValidIntValue(5));
			  }
			 
		  
			/*
			 * Gson gson = new GsonBuilder().setPrettyPrinting().create(); String json =
			 * gson.toJson ( map1); org.codehaus.jettison.json.JSONObject obj=new
			 * org.codehaus.jettison.json.JSONObject(json); //System.out.println(map1);
			 * System.out.println(new Gson().toJson(map1));
			 */
			  
			  
			  
			  
			  
			  List<Integer> firstList = new ArrayList<>();
			  firstList.add(787);firstList.add(791);firstList.add(784);firstList.add(790);firstList.add(785);  //dataarray
			  List<Integer> secondList = new ArrayList<>();
			  secondList.add(784);secondList.add(785);secondList.add(787);secondList.add(790);secondList.add(791); //predefined set
			  List<Integer> thirdList = new ArrayList<>();
			  for(int i=0;i<secondList.size();i++) {
				  if(firstList.get(i).equals(secondList.get(i))) {
					  thirdList.add(i,firstList.get(i));
				  }
				  else {
					 
					  Integer index = secondList.indexOf(firstList.get(i));
					  thirdList.add(i, firstList.get(index));
				  }
			  }
			  System.out.println(thirdList);
			  
			  
			  
			  
			  List<String> data = new ArrayList<>();
			  
			  String str1 = new String("What is COVID-19 fAQ's");
			  String str2 = new String("What is COVIDtra-19");
			  String str3 = new String("COVIDTRA 19");
			  
			  List<String> responseString = new ArrayList<>();
			  
			  data.add(str1); data.add(str2); data.add(str3);
			  
			  String searchTearm = "covid-19";
			  
			  for(String dataString : data) {
				 if(dataString.toLowerCase().contains(searchTearm.toLowerCase())) {
					 responseString.add(dataString);
				}
			  }
			  
			  System.out.println(responseString);
			  
			  
			  Date today = new Date();
			  Calendar cal = new GregorianCalendar();
			  cal.setTime(today);
			  cal.add(Calendar.DAY_OF_MONTH, -30);
			  Date today30 = cal.getTime();
			  
			  System.out.println(today);
			  System.out.println(today30);
			  
			
				String todayFormattedDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(today);
				String today30FormattedDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(today30);
				System.out.println(todayFormattedDate);
				System.out.println(today30FormattedDate);
				
				JSONObject dataObject = new JSONObject();
				dataObject.put("data",new String("""
						[
						  {
						    "Mozambique": {
						      "Manica": [
						        "Sussundenga"
						      ],
						      "Sofala": [
						        "Muanza"
						      ],
						      "Cabo Delgado": [
						        "Montepuez"
						      ],
						      "Maputo": [
						        "Magude"
						      ],
						      "Nampula": [
						        "Cidade de Nampula"
						      ],
						      "Inhambane": [
						        "Inhambane"
						      ],
						      "Tete Province": [
						        "Mutarara",
						        "Cahora-Bassa"
						      ],
						      "Tete": [
						        "Mutarara"
						      ],
						      "ZambÃ©zia": [
						        "Quelimane",
						        "Milange",
						        "Morrumbala",
						        "Lugela"
						      ],
						      "Nampula Province": [
						        "Angoche"
						      ],
						      "Zambezia Province": [
						        "Quelimane",
						        "Milange",
						        "Morrumbala"
						      ]
						    },
						    "India": {
						      "à¤®à¤¹à¤¾à¤°à¤¾à¤·à¥à¤Ÿà¥à¤°": [
						        "à¤ à¤¾à¤£à¥‡"
						      ],
						      "Maharashtra": [
						        "Thane",
						        "Mumbai Suburban"
						      ]
						    }
						  }
						]\
						"""));
				
				
				System.out.println(dataObject.get("data"));
				
				List<String> country = new ArrayList<>();
				List<String> province = new ArrayList<>();
				List<String> district = new ArrayList<>();
				
				JSONArray dataObjectArray = dataObject.getJSONArray("data");
				
				for (int i = 0; i < dataObjectArray.size(); i++) {
					JSONObject dataArrayObject = dataObjectArray.getJSONObject(i);
					System.out.println(dataArrayObject);
					Set<String> keys = dataArrayObject.keySet();
					for (String countryDataKeys : keys) {
						System.out.println("Data Country Keys---------->>>" + countryDataKeys);
						country.add(countryDataKeys);
						JSONObject countryData = dataArrayObject.getJSONObject(countryDataKeys);
						Set<String> provincekeys = countryData.keySet();
						for (String provinceDataKeys : provincekeys) {
							System.out.println("Data Province Keys---------->>>" + provinceDataKeys);
							province.add(provinceDataKeys);
							JSONArray districtData = countryData.getJSONArray(provinceDataKeys);
							for(int k=0;k<districtData.size();k++) {
								district.add(districtData.getString(k));
							}
						}
					}
				}
				
				
				System.out.println(country);
				System.out.println(province);
				System.out.println(district);
				
				Set<Long> set1 = new HashSet<Long>();
				set1.add(1l);
				set1.add(2l);
				
				Set<Long> set2 = new HashSet<Long>();
				set2.add(1l);
				//set1.add(2l);
				
				Set<Long> commonresult = new HashSet<>();
				Set<Long> uncommonResult = new HashSet<>();
				
				
			    for (Long el: set1) {
			      if (!set2.contains(el)) {
			    	  uncommonResult.add(el);
			      }
			    }
			    for (Long el: set2) {
			      if (!set1.contains(el)) {
			    	  uncommonResult.add(el);
			      }
			    }
			    System.out.println("Uncommon elements of set a and set b is : "
			        + uncommonResult);
			    
			   
			    for (Long el: set1) {
			      if (set2.contains(el)) {
			    	  commonresult.add(el);
			      }
			    }
			    for (Long el: set2) {
			      if (set1.contains(el)) {
			    	  commonresult.add(el);
			      }
			    }
			    System.out.println("Uncommon elements of set a and set b is : "
				        + commonresult);
			    
			    
			    String str11 = "2@#%ស្រ្តី";
			    String str22 = "2@#%ស្រ្តី";
			    
			    if(str11.equalsIgnoreCase(str22)) {
			    	System.out.println(str11);
			    }
			    
				
				
				//System.out.println(set2);
				//System.out.println(set2);
			    
			    /*List<String> dataListYu = new ArrayList<>();
			    dataListYu.add("a");dataListYu.add("b");dataListYu.add("c");
			    String[] arr = dataListYu.stream().toArray(String[] ::new);
			   System.out.println(arr);*/
			    
			    
			    Integer [] dataNum = {1,2,3,4,55,66,77};
			    Map<Integer, Integer> map = Arrays
			            .stream(dataNum)
			            .collect(Collectors.groupingBy(e -> e,
			                    Collectors.reducing(0, e -> 1, Integer::sum)));
			    
			    
			    
			    System.out.println(map.containsKey(88) ? 88 : -1);
			    
			    
			    
			    String abc = "<p> this is mine.</p>";
			    abc = abc.replaceAll("<[^>]*>", "").replaceAll("&nbsp.,", "");
			    	
			    System.out.println(abc);
			    
			    
			    DateTimeFormatter format =
			            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'23:59:59");

			      //LocalDateTime todaysDate = LocalDateTime.parse("2022-08-10T23:44:44");
			   
			    LocalDateTime todaysDate = LocalDateTime.now();
			      System.out.println(todaysDate);
			      for(int t=0;t<15;t++) {
			    	  LocalDateTime then = todaysDate.minusDays(t);

				        System.out.println(
								//  "Now:  %s\nThen: %s",
							//   todaysDate.format(format),
								then.format(format).formatted());  
			      }
			        
			 
			 

	}

	private static boolean getFlagData(String data) {
		return data != null && "Rahul".equalsIgnoreCase(data);
	}
	
	

	
	
	
}
