package com.dure.imonitor.core.constants;

import java.util.ArrayList;
import java.util.List;

public class Constants {

	public static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
 
	// Community creation constants
	public static String DEFAULT_MAP_VIEW = "world";
	public static String DEFAULT_REGISTRATION_MODE = "Dashboard";
	public static Long DEFAULT_LANGUAGE_ID = 1l;
	public static String DEFAULT_LANGUAGE_NAME = "English(United States)";
	public static String DEFAULT_LOCALE = "en_US";
	public static String DEFAULT_COMMUNITY_VERSION = "V1.0";

	public static String DEFAULT_CLOUDINARY_NAME = "digz7clcj";
	public static String DEFAULT_CLOUDINARY_PRESET = "iao7k2qh";

	public static String DEFAULT_MIXPANEL_APIKEY = "ca16f214cf21bf19f8bfe6b21c72f03a";
	public static String DEFAULT_MIXPANEL_APISECRET = "3875b89407874173872185cdb4b1e075";
	public static String DEFAULT_MIXPANEL_TOKEN = "b0e4fa7601646bf8630d322fed6a2bd2";
	
	public static String DEFAULT_ONESIGNAL_APPID = "a680f738-67ff-11e5-9850-f7a9d3b9efd3";
	public static String DEFAULT_ONESIGNAL_EXPLORE_APPID = "7b2c955c-4cfc-41fc-bc49-68c28b48af2e";
	public static String DEFAULT_ONESIGNAL_EXPLORE_RESTAPI = "ZDZiODQ4YWQtYzE2MS00MjY2LTlkYjgtZmQ0ZDIyNWYxNzkw";
	public static String DEFAULT_ONESIGNAL_RESTAPI = "YTY4MGY3YTYtNjdmZi0xMWU1LTk4NTEtY2Y3ZDY3ZWM5YTZl";

	public static String DEFAULT_PIWIGOURL = "http://duredemos.com/imgserve";
	public static String DEFAULT_PIWIGO_USERNAME = "admin";
	public static String DEFAULT_PIWIGO_PASSWORD = "";

	public static Double DEFAULT_VERSION_ID = 0.0;
	public static String DEFAULT_VERSTION_STATUS = "DRAFTED";
	
	public static String APP_VERSION = "1.0.0";
	
	// community flow defining master datatype
	
	public static String DEFAULT_TRANSLATIONS = "labels";
	public static String DEFAULT_STATIC_CONTENT = "staticcontent";
	public static String DEFAULT_LABEL_TYPE = "Mobile";
	
	
	public static String[] DEFAULT_ROLE_TYPE = {"SuperAdmin", "Admin", "Applicant","GuestUser"};
	
	
	public static String DEFAULT_ROLE_SUPERADMIN = "SuperAdmin";
	public static Integer DEFAULT_ROLE_ID = 1;
	public static String DEFAULT_COMPONENT_TYPE = "MasterComponents";
	
	// Applicant login
	public static Integer APPLICANT_ROLE_ID = 3;
	public static String APPLICANT_ROLE = "Applicant";
	
	public static Integer GUEST_ROLE_ID = 4;
	public static String GUEST_ROLE = "GuestUser";
	
	
	public static Integer PATIENT_ROLE_ID = 5;
	public static String PATIENT_ROLE = "Patient";
	
	public static Integer PROVIDER_ROLE_ID = 6;
	public static String PROVIDER_ROLE = "Provider";

	// applicant type
	 public static List<String> APPLICANT_ROLE_TYPE = new ArrayList<String>(){{add("Applicant");add("GuestUser");add("Patient");add("MDR-TB");add("DS-TB");}};

	 // NEw 
	 public static List<String> APPLICANT_ROLE_LIST= new ArrayList<String>(){{add("Applicant");}};

	public static String CASEBASED_LOCATION_FILTER = "CaseBasedLocations";
	
	public static String REGISTRATIONBASED_LOCATION_FILTER = "RegistrationBasedLocations";


	public static  Long DEFAULT_VIEW_TYPE_ID = 1l;

	public static  String DEFAULT_VIEW_TYPE = "slideView";
	
	public static String USER_CALENDER_REMAINDER_PREDEFINED = "Pre-defined";
	
	public static String USER_CALENDER_REMAINDER_USER_SPECIFIC= "User Specific";

	public static String DEFAULT_AVTAAR = "avtaar";
	
	public static Integer PAGENUMBER = 0;
	
	public static Integer PAGESIZE = 10;

	public static String DEFAULT_SERVICE_TYPE = "General";

	public static String DEFAULT_TREATMENT_PLAN = "Standard Plan";

	public static String DEFAULT_QUESTION_CATEGORY = "Registration";
	
	public static String DEFAULT_AIBOTDATABASE_CONNECTION = "Global";
	
	public static String DEFAULT_REPORTFORMAT = "pdf";
	
	public static String Chat_Type = "peer";
	
	public static List<String> ROLE_TYPE =  new ArrayList<String>(){{add("Admin");add("Applicant");add("GuestUser");}};
	
	public static List<String> APPLICANT_GUESTUSER_TYPE =  new ArrayList<String>(){{add("Applicant");add("GuestUser");}};
	
	public static List<String> BOT_INITIATE_CHAT_WORDS =  new ArrayList<String>(){{add("Hi");add("Hello");add("hello");add("hi");}};
	
	public static List<String> BOT_RESET_WORDS =  new ArrayList<String>(){{add("Reset");add("RESET");}};

	public static String REDIS = "Redis";
	public static String MONGODB = "MongoDB";
	
	public static List<String> USER_ROLE_TYPE = new ArrayList<String>(){{add("Admin");add("Health Worker");add("SuperAdmin");}};
	
	public static List<String> DeclinedAndDeActivated = new ArrayList<String>(){{add("Declined");add("Deactivate");}};
}