package com.dure.imonitor.social.controller;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.apache.hc.core5.net.URIBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.social.repos.ChatBotRepository;
import com.dure.imonitor.social.request.Applicant;
import com.dure.imonitor.social.request.ChatBotUser;
import com.dure.imonitor.social.request.ChatbotConfiguration;
import com.dure.imonitor.social.request.Community;
import com.dure.imonitor.social.request.ListOfValuesByLanguage;
import com.dure.imonitor.social.request.PushDetailsBO;
import com.dure.imonitor.social.request.RemainderNotificationUsingWhatsappRequest;
import com.dure.imonitor.social.response.ChatBroadcastMessage;
import com.dure.imonitor.social.response.ChatMessage;
import com.dure.imonitor.social.response.ChatMessageResponse;
import com.dure.imonitor.social.response.ChatReply;
import com.dure.imonitor.social.service.ChatbotService;
import com.dure.imonitor.user.dto.UserDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.twilio.Twilio;
import com.twilio.exception.ApiException;
import com.twilio.rest.api.v2010.account.Message;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping(value = {"/v1.0/whatsapp/"})
public class ChatbotController {
	private static final Logger logger = LogManager.getLogger(ChatbotController.class);
	
	
	@Autowired
	ChatBotRepository chatbotRepo;
	
	@Autowired
	ChatbotService chatbotService;
	
	public Map<String, String> splitValues(String query) throws UnsupportedEncodingException {
	    Map<String, String> query_pairs = new LinkedHashMap<String, String>();
	    String[] pairs = query.split("&");
	    for (String pair : pairs) {
	        int idx = pair.indexOf("=");
	        query_pairs.put(URLDecoder.decode(pair.substring(0, idx), "UTF-8"), URLDecoder.decode(pair.substring(idx + 1), "UTF-8"));
	    }
	    return query_pairs;
	}
	
	public ChatMessage getChatMessageFromValues(Map<String, String> parameters) {
		
		ChatMessage message = new ChatMessage();
		
		if(parameters != null && parameters.size() > 0)
		{
			if(parameters.get("ApiVersion") != null)
			{
				message.setApiVersion((String)parameters.get("ApiVersion"));
			}
			if(parameters.get("From") != null)
			{
				message.setFrom((String)parameters.get("From"));
			}
			if(parameters.get("To") != null)
			{
				message.setTo((String)parameters.get("To"));
			}
			if(parameters.get("Body") != null)
			{
				message.setBody((String)parameters.get("Body"));
			}
			if(parameters.get("MessageSid") != null)
			{
				message.setMessageSid((String)parameters.get("MessageSid"));
			}
			if(parameters.get("SmsMessageSid") != null)
			{
				message.setSmsMessageSid((String)parameters.get("SmsMessageSid"));
			}
			if(parameters.get("NumMedia") != null)
			{
				message.setNumMedia((String)parameters.get("NumMedia"));
			}
			if(parameters.get("SmsSid") != null)
			{
				message.setSmsSid((String)parameters.get("SmsSid"));
			}
			if(parameters.get("SmsStatus") != null)
			{
				message.setSmsStatus((String)parameters.get("SmsStatus"));
			}
			if(parameters.get("NumSegments") != null)
			{
				message.setNumSegments((String)parameters.get("NumSegments"));
			}			
			if(parameters.get("AccountSid") != null)
			{
				message.setAccountSid((String)parameters.get("AccountSid"));
			}		
			if(parameters.get("Latitude") != null)
			{
				message.setLatitude((String)parameters.get("Latitude"));
			}		
			if(parameters.get("Longitude") != null)
			{
				message.setLongitude((String)parameters.get("Longitude"));
			}					
			
		}
		
		return message;
	}
	
	
	@PostMapping("/surveyWhatsapp")
	public ResponseDTO<String> surveyWhatsapp(// @RequestHeader(value = "accessToken") String accessToken,
			//@RequestBody AddCaseSetSurveyRequest addCaseSetSurveyRequest, HttpServletResponse httpServletResponse) {
		@RequestBody final String requestString, HttpServletResponse httpServletResponse) {
		
		logger.info("ChatbotMessengerController - Inside surveySubmissionUsingWhatsapp method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<String> responseDTO = new ResponseDTO();
		
		int httpStatusCode;
		
		if(requestString != null && !requestString.isEmpty())
		{
			logger.info("Input parameters :"+requestString);
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(chatbotService.surveyWhatsapp(requestString, userDTO));
				responseDTO.setMessage(AppMessages.MSG_ADDED_CASESET_SURVEY);
				httpStatusCode = HttpStatus.OK.value();
			} else {
				
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}
		}
		else
		{
			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}
		return responseDTO;
		
	}	
		
	public boolean isLocationMessage(ChatMessage message) {
		
		boolean isLocation = false;
		
		if (message.getLatitude() != null && message.getLongitude() != null && message.getLatitude().length() > 0 && message.getLongitude().length() > 0)
		{
			isLocation = true;
		}
		
		return isLocation; 
	}
	
	private void processMessage(ChatMessage message) throws Exception {
		
		ObjectMapper objectMapper = new ObjectMapper();
		
		ChatbotConfiguration configDetails = chatbotRepo.findAll().get(0);
		
		if(!isLocationMessage(message))
		{
			String chatBotURL = configDetails.getTwillio_service_url();
		
			List<NameValuePair> urlParams = new ArrayList<>();
			urlParams.add(new BasicNameValuePair("user_id", message.getFromPhoneNumber()));
			//urlParams.add(new BasicNameValuePair("message", message.getBody()));
			
			HttpPost httpPost = new HttpPost(chatBotURL + "?user_id="+message.getFromPhoneNumber());

		    String messageJSONString = "{\"message\":\"" + message.getBody() + "\"}";
		    
		    //System.out.println(messageJSONString);
			
			StringEntity messageJSON = new StringEntity(messageJSONString);
			httpPost.setEntity(messageJSON);
			httpPost.setHeader("Accept", "application/json");
		    httpPost.setHeader("Content-type", "application/json");

			//System.out.println("POST REQ \n"+ httpPost.getURI());
			
			 try (CloseableHttpClient httpClient = HttpClients.createDefault();
		          CloseableHttpResponse response = httpClient.execute(httpPost)) {

				 String chatResponseString = EntityUtils.toString(response.getEntity());
				 
				 //System.out.println("CHATBOT SERVICE RESPONSE\n" + chatResponseString );
				 
				 ChatMessageResponse messageResponse = objectMapper.readValue(chatResponseString, ChatMessageResponse.class);
				 
				 
				 if(messageResponse != null)
				 {
					 ChatReply [] messageParts = messageResponse.getMessages();
					 String [] suggestions = messageResponse.getSuggested();
					 String chatReplyString ="";
					 if(messageParts != null && messageParts.length > 0)
					 {
						 chatReplyString = (messageParts[0]).getMessage();
					 }
					 if(suggestions != null && suggestions.length > 0)
					 {
						 for (String suggestion : suggestions) {
							 chatReplyString = chatReplyString + "\n" + suggestion + "\n";
						 }
					 }
					 //System.out.println(chatReplyString);
					 // System.out.println("to: "+message.getToPhoneNumber() + " from : "+message.getFromPhoneNumber());
				     String messageSID =  sendTwilioMessage(message.getToPhoneNumber(),message.getFromPhoneNumber(),chatReplyString);
				 
					 // Log the success some where for reports later.
					 //System.out.println("Sucessfully sent message to " + message.getFrom() + " with message SID " + messageSID);
				 }
				else
				{
					throw new Exception("\n Error in processing message on ChatBot " + chatBotURL );			
				}					 
			}
			
		}
		else
		{
			// Location Message Processing
		}
		
		
	}
	
	private String sendTwilioMessage(String to, String from, String messageResponse) throws Exception {
		ChatbotConfiguration configDetails = chatbotRepo.findAll().get(0);
		Twilio.init(configDetails.getTwilio_new_sid(),configDetails.getTwilio_auth_token_new());
		String messageSID = "";
		try {
			//System.out.println("Sending message from: " + to + ", to :" + from + "  Java Version" + Twilio.JAVA_VERSION + "\n" + messageResponse);
	        Message message = Message.creator(
	                new com.twilio.type.PhoneNumber("whatsapp:"+ "+14155238886"),
	                new com.twilio.type.PhoneNumber("whatsapp:"+ "+917738492127"), //WHATSAPP ACCOUNT NUMBER
	                messageResponse)
	         .create();
		    
		    messageSID = message.getSid();
		    
		} catch (final ApiException e) {
			System.out.println("Twilio APIException " + e.getMessage());
			throw new Exception("\n Error sending Twilio message to " + to + " from " + from + " , Error" + e.getMessage());
		}
		 catch (final Exception e) {
			 	System.out.println("Twilio Exception " + e.getMessage());	
				throw new Exception("\n Error sending Twilio message to " + to + " from " + from + " , Error" + e.getMessage());
		}		
		
		return messageSID;	
		
	}
	private boolean registerUser(String messageFrom) throws Exception {
		
		boolean registered = false;
		ObjectMapper objectMapper = new ObjectMapper();
		
		ChatBotUser chatUser = new ChatBotUser();
		
		ChatbotConfiguration configDetails = chatbotRepo.findAll().get(0);
		
		Applicant applicant = new Applicant();
		applicant.setPhone(messageFrom);
		
		applicant.setName("");
		applicant.setLatitude("0");
		applicant.setLongitude("0");
		applicant.setCountry("Belarus");
		applicant.setUserType("General");
		applicant.setSocialMediaChannel("Whatsapp");
		ListOfValuesByLanguage lL = new ListOfValuesByLanguage();
		lL.setId(7);
		applicant.setListOfValuesByLanguage(lL);
		Community community = new Community();
		community.setUuid(configDetails.getCommunityId());
		applicant.setCommunity(community);
		PushDetailsBO pushDetailsBO = new PushDetailsBO();
		pushDetailsBO.setBrowserType("");
		
		chatUser.setApplicant(applicant);
		chatUser.setPushDetailsBO(pushDetailsBO);

		
		String registrationURL = "localhost:8080/imonotor";
		
	    URIBuilder uriBuilder = new URIBuilder(registrationURL);
		
	    HttpPost postRequest = new HttpPost(uriBuilder.build());
	    postRequest.setHeader("Content-Type", "application/json");
	    
		
		StringEntity userJSON = new StringEntity(objectMapper.writeValueAsString(chatUser));
		//System.out.println("Registration Request \n" + userJSON);
		postRequest.setEntity(userJSON);
		
		 try (CloseableHttpClient httpClient = HttpClients.createDefault();
	          CloseableHttpResponse response = httpClient.execute(postRequest)) {

			 String registrationResponse = EntityUtils.toString(response.getEntity()); 
			 
			 
			 if(registrationResponse != null)
			 {
				 //System.out.println(registrationResponse);	 
				 // Log the success some where for reports later.
				 if(registrationResponse.indexOf("SUCCESS") > 0)
				 {
					 //System.out.println("Registered new Chatbot User " + messageFrom );
					 registered = true;
				 }
				 else if(registrationResponse.indexOf("DUPLICATE") > 0) {
					 //System.out.println("Chatbot User registration already exists for " + messageFrom );
					 registered = true;
				 }
				 else
				 {
					 throw new Exception("\n Error in Chatbot user registration \n" + registrationResponse );	
				 }
				 
			 }
			else
			{
				throw new Exception("\n Error in Chatbot user registration " + registrationURL );			
			}					 
		}
		 
		return registered;
	}	
	
	// Send broadcast
	@PostMapping({ "/broadcast" })
	public @ResponseBody void sendBroadcast(@RequestBody final String broadcastString)
			throws Exception {

		try {
			Gson gson = new Gson();
			ChatBroadcastMessage broadcast = gson.fromJson(broadcastString, ChatBroadcastMessage.class);

			Iterator<String> fromPhoneItr =  broadcast.getFromPhones().iterator();
			
			while (fromPhoneItr.hasNext()) {
				String phone = fromPhoneItr.next();
				String messageSID = "error";

				messageSID = sendTwilioMessage(broadcast.getToPhone(), phone, broadcast.getBroadcastMessage());

				if ("error".equalsIgnoreCase(messageSID))
					System.out.println("BROADCAST ERROR: " + phone);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

	}
	
	
	@PostMapping("/remainderNotificationUsingWhatsapp")
	public ResponseDTO<String> remainderNotificationUsingWhatsapp(// @RequestHeader(value = "accessToken") String
																	// accessToken,
			@RequestBody RemainderNotificationUsingWhatsappRequest remainderNotificationUsingWhatsappRequest,
			HttpServletResponse httpServletResponse) {
		logger.info("ChatbotController - Inside remainderNotificationUsingWhatsapp method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;
		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(chatbotService.remainderNotificationUsingWhatsapp(remainderNotificationUsingWhatsappRequest, userDTO));
			responseDTO.setMessage(responseDTO.getData());

			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;

	}
	
	@PostMapping("/survey")
	public Map<String,String> survey( @RequestBody(required = false) String requestParameters) { // @Valid annotation used for validate all parameters comes from request
		Map<String,String> responseJSON = new HashMap<String, String>();
		try {
			if(requestParameters != null && !requestParameters.isEmpty())
				System.out.println(requestParameters);
				responseJSON.put("success", requestParameters);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseJSON;
	}
	
}
