package com.dure.imonitor.core.utils;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.Collections;

import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.dure.imonitor.async.service.impl.SocialBotAsyncImpl;
import com.dure.imonitor.community.model.MasterLanguage;
import com.dure.imonitor.community.model.NotificationConfiguration;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.repos.MasterLanguageRepository;
import com.dure.imonitor.community.repos.NotificationConfigurationRepository;
import com.dure.imonitor.community.response.CommunityListResponse;
import com.dure.imonitor.core.requestGenerator.FacebookRequest;
import com.dure.imonitor.core.requestGenerator.MessageFacebook;
import com.dure.imonitor.core.requestGenerator.Recipient;
import com.dure.imonitor.core.requestGenerator.RequestObject;
import com.dure.imonitor.social.dto.ResponseObjectList;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.pojo.ComponentVariables;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Component
public class NotificationsViaSocialChannelsUtility {

	private static final Logger logger = LogManager.getLogger(NotificationsViaSocialChannelsUtility.class);

	@Autowired
	NotificationConfigurationRepository notificationConfigurationRepository;
	
	@Autowired
	SocialBotAsyncImpl socialBotAsyncImpl;

	@Autowired
	FacebookRequest facebookRequest;

	@Value("${twilio.sid}")
	private String sid;

	@Value("${twilio.pwd}")
	private String pwd;

	@Value("${twilio.whasappnumber}")
	private String whatsappnumber;

	@Value("${twilio.phonenumber}")
	private String phonenumber;

	@Autowired
	MasterLanguageRepository masterLanguageRepository;

	public void sendNotificationUpdateViaFacebook(String communityId, String socialUID, String content) {

		logger.info("================= Sending notification via Facebook ================= ");

		NotificationConfiguration notificationConfiguration = new NotificationConfiguration();

		notificationConfiguration = notificationConfigurationRepository.findByCommunityId(communityId);

		if (notificationConfiguration == null)
			notificationConfiguration = notificationConfigurationRepository.findByCommunityId("Global");

		RequestObject request = new RequestObject();

		MessageFacebook message = new MessageFacebook();
		message.setText(content);
		request.setMessage(message);

		Recipient recipient = new Recipient();

		if (socialUID.contains("facebook_")) {

			socialUID = socialUID.replace("facebook_", "");
		}

		recipient.setId(socialUID);
		request.setRecipient(recipient);
		request.setAuthorization(notificationConfiguration.getFbAccessToken());

		try {

			facebookRequest.createPost(request);
		}

		catch (Exception e) {

			// TO do
		}

	}

	public void sendTwillioWhatsappMsg(User user, String socialUID, String message) {

		if (socialUID.contains("whatsapp_")) {

			socialUID = socialUID.replace("whatsapp_", "");
		}

		Twilio.init(sid, pwd);

		String whatsappPhoneNumber = "whatsapp:+" + socialUID;

		Message.creator(new com.twilio.type.PhoneNumber(whatsappPhoneNumber),
				new com.twilio.type.PhoneNumber(whatsappnumber), message).create();

	}

	public void sendSms(String toSendNumber, String message) {

		Twilio.init(sid, pwd);

		Message.creator(new com.twilio.type.PhoneNumber(toSendNumber), new com.twilio.type.PhoneNumber(phonenumber),
				message).create();

	}

	public void sendNotificationViaTelegram(String communityId, String socialUID, String content) {

		String urlString = "https://api.telegram.org/bot%s/sendMessage?chat_id=%s&text=%s";

		logger.info("================= Sending notification via Telegram ================= ");

		NotificationConfiguration notificationConfiguration = new NotificationConfiguration();

		notificationConfiguration = notificationConfigurationRepository.findByCommunityId(communityId);

		if (notificationConfiguration == null)
			notificationConfiguration = notificationConfigurationRepository.findByCommunityId("Global");

		// Add Telegram token (given Token is fake)
		String apiToken = notificationConfiguration.getTelegramAccessToken();

		// Add chatId (given chatId is fake)

		if (socialUID.contains("telegram_")) {

			socialUID = socialUID.replace("telegram_", "");
		}

		String chatId = socialUID;
		String text = content;

		urlString = urlString.formatted(apiToken, chatId, text.replace("%", "%25").replace("+", "%2B")
				.replace(" ", "%20").replace("|", "%7C").replace(System.lineSeparator(), "%0A"));

		try {
			URL url = new URL(urlString);
			URLConnection conn = url.openConnection();
			InputStream is = new BufferedInputStream(conn.getInputStream());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public void sendNotificationViaDialogue360(String message, String socialUID, String communityId) throws Exception {

		logger.info("================= Sending notification via Dialogue 360 ================= ");

		NotificationConfiguration notificationConfiguration = new NotificationConfiguration();

		notificationConfiguration = notificationConfigurationRepository.findByCommunityId(communityId);

		// request url
		String url = "https://waba.360dialog.io/v1/messages";
		// "https://waba-sandbox.360dialog.io/v1/messages";

		// create headers
		HttpHeaders headers = new HttpHeaders();
		// set `content-type` header
		headers.setContentType(MediaType.APPLICATION_JSON);
		// headers.add("D360-API-KEY", "35tc6P_sandbox");
		headers.add("D360-API-KEY", notificationConfiguration.getWhatsappAccessToken());
		// set `accept` header
		headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

		if (socialUID.contains("whatsapp")) {

			socialUID = socialUID.replace("whatsapp_", "");
		}

		// request body parameters

		/*
		 * JSONObject jsonObject=(JSONObject) JSONSerializer.toJSON("{\r\n" +
		 * "    \"recipient_type\": \"individual\",\r\n" + "    \"to\": \"91\", \r\n" +
		 * "    \"type\": \"text\",\r\n" + "    \"text\": {\r\n" +
		 * "        \"body\": \"Test message!\"\r\n" + "    }\r\n" + "}");
		 * 
		 * 
		 * 
		 * // String contact = jsonObject.getString("to"); jsonObject.put("to",
		 * socialUID); JSONObject textbody = jsonObject.getJSONObject("text");
		 * textbody.put("body", message);
		 * 
		 * jsonObject.put("text", textbody); // System.out.println(jsonObject);
		 * 
		 */

		JSONObject main = new JSONObject();

		main.put("recipient_type", "individual");
		main.put("to", socialUID);
		main.put("type", "interactive");

		JSONObject interactive = new JSONObject();
		interactive.put("type", "button");

		JSONObject body = new JSONObject();
		body.put("text", message);

		interactive.put("body", body);

		JSONObject action = new JSONObject();

		JSONObject buttons = new JSONObject();

		JSONObject reply = new JSONObject();

		reply.put("id", "__menu_main");
		reply.put("title", "Continue...");

		buttons.put("type", "reply");
		buttons.put("reply", reply);

		JSONArray buttons2 = new JSONArray();

		buttons2.add(buttons);

		action.put("buttons", buttons2);

		interactive.put("action", action);

		main.put("interactive", interactive);

		sendRequest(url, headers, main);

	}

	public void sendNotificationViaDialogue360Template(String phoneNumber, String communityId, Long languageId)
			throws Exception {

		logger.info("================= Sending notification via Dialogue 360 ================= ");

		NotificationConfiguration notificationConfiguration = new NotificationConfiguration();

		notificationConfiguration = notificationConfigurationRepository.findByCommunityId(communityId);

		// request url
		String url = "https://waba.360dialog.io/v1/messages";
		// "https://waba-sandbox.360dialog.io/v1/messages";

		// create headers
		HttpHeaders headers = new HttpHeaders();
		// set `content-type` header
		headers.setContentType(MediaType.APPLICATION_JSON);
		// headers.add("D360-API-KEY", "35tc6P_sandbox");
		headers.add("D360-API-KEY", notificationConfiguration.getWhatsappAccessToken());
		// set `accept` header
		headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

		// request body parameters

		/*
		 * JSONObject jsonObject=(JSONObject) JSONSerializer.toJSON("{\r\n" +
		 * "    \"recipient_type\": \"individual\",\r\n" + "    \"to\": \"91\", \r\n" +
		 * "    \"type\": \"text\",\r\n" + "    \"text\": {\r\n" +
		 * "        \"body\": \"Test message!\"\r\n" + "    }\r\n" + "}");
		 * 
		 * 
		 * 
		 * // String contact = jsonObject.getString("to"); jsonObject.put("to",
		 * socialUID); JSONObject textbody = jsonObject.getJSONObject("text");
		 * textbody.put("body", message);
		 * 
		 * jsonObject.put("text", textbody); // System.out.println(jsonObject);
		 * 
		 */

		JSONObject main = new JSONObject();

		main.put("to", phoneNumber);
		main.put("type", "template");

		JSONObject template = new JSONObject();
		template.put("namespace", notificationConfiguration.getWhatsapp_namespace());

		JSONObject language = new JSONObject();
		language.put("policy", "deterministic");

		String langCode = "en";
		if (languageId != null) {
			MasterLanguage masterLanguage = masterLanguageRepository.findByIdAndIsactive(languageId, Boolean.TRUE);

			if (masterLanguage != null && masterLanguage.getLocale() != null) {
				langCode = masterLanguage.getLocale();
			}
		}

		language.put("code", langCode);

		template.put("language", language);

		//template.put("name", "broadcast_template");
		
		template.put("name", notificationConfiguration.getWhatsappTemplateName());

		JSONObject components = new JSONObject();

		components.put("type", "body");

		JSONObject parameters = new JSONObject();

		parameters.put("type", "text");
		//parameters.put("text", "OneImpact");
		
		parameters.put("text", notificationConfiguration.getWhatsappTemplateWord());

		JSONArray parameters2 = new JSONArray();

		parameters2.add(parameters);

		components.put("parameters", parameters2);

		JSONArray components2 = new JSONArray();

		components2.add(components);

		template.put("components", components2);

		main.put("template", template);

		// System.out.println(main);

		sendRequest(url, headers, main);

	}

	public void responseToWhatsApp(ResponseObjectList responseObject, String socialUID, String communityId, String type,
			String nickName) throws Exception {

		logger.info("================= Sending notification via Dialogue 360 ================= ");

		NotificationConfiguration notificationConfiguration = new NotificationConfiguration();

		notificationConfiguration = notificationConfigurationRepository.findByCommunityId(communityId);

		// request url
		String url = "https://waba.360dialog.io/v1/messages";
		// "https://waba-sandbox.360dialog.io/v1/messages";

		// create headers
		HttpHeaders headers = new HttpHeaders();
		// set `content-type` header
		headers.setContentType(MediaType.APPLICATION_JSON);
		// headers.add("D360-API-KEY", "35tc6P_sandbox");
		headers.add("D360-API-KEY", "67odh9uhXEhN1Ut4iLQvwKfWAK");
		// set `accept` header
		headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
		logger.info("headers {} ", headers);
		if (socialUID.contains("whatsapp")) {

			socialUID = socialUID.replace("whatsapp_", "");
		}

		if ("MenuList".equalsIgnoreCase(type)) {
			JSONObject main = new JSONObject();
			main.put("recipient_type", "individual");
			main.put("to", socialUID);
			jsonForMenu(responseObject, main, nickName);
			sendRequest(url, headers, main);

		}
		if ("Text".equalsIgnoreCase(type))

		{
			JSONObject main = new JSONObject();
			main.put("recipient_type", "individual");
			main.put("to", socialUID);

//				// build the request
			sendRequest(url, headers, main);

		}
		if ("Button".equalsIgnoreCase(type))

		{
			if(null!=  responseObject.getCommunityList() && !responseObject.getCommunityList().isEmpty()) {
			for (CommunityListResponse community : responseObject.getCommunityList()) {
				try {
					socialBotAsyncImpl.jsonForButton(socialUID, url, headers, community.getCommunityId(), community.getCommunityName());
				}
				catch(Exception ex)
				{
					logger.error("Exception for community {} Exception {} ",community.getCommunityId(),ex);
				}
			}}
			
			if(null!=  responseObject.getLanguageList() && !responseObject.getLanguageList().isEmpty())
			{
			for (CommunityLanguageLinking language : responseObject.getLanguageList()) {
				try {
					socialBotAsyncImpl.jsonForButton(socialUID, url, headers, language.getLanguageId().toString(), language.getLanguageName());
			}
			catch(Exception ex)
			{
				logger.error("Exception for languageId {} Exception {} ",language.getLanguageId(),ex);
			}
			}}
		}
	}

		public void sendRequest(String url, HttpHeaders headers, JSONObject main) {
		HttpEntity<JSONObject> entity = new HttpEntity<>(main, headers);

		// send POST request
//		CloseableHttpClient httpClient = HttpClients.custom().setSSLHostnameVerifier(new NoopHostnameVerifier())
//				.build();
//		HttpComponentsClientHttpRequestFactory reqFactory = new HttpComponentsClientHttpRequestFactory();
//		reqFactory.setHttpClient(httpClient);
//
//		ResponseEntity<String> botResponse = new RestTemplate(reqFactory).exchange(url, HttpMethod.POST, entity,
//				String.class);// restTemplate.postForEntity(url, entity, String.class);

		
		CloseableHttpClient httpClient = HttpClients.custom().setSSLHostnameVerifier(new NoopHostnameVerifier())
				.build();
		HttpComponentsClientHttpRequestFactory reqFactory = new HttpComponentsClientHttpRequestFactory();
		reqFactory.setHttpClient((HttpClient) httpClient);

		ResponseEntity<String> botResponse = new RestTemplate(reqFactory).exchange(url, HttpMethod.POST, entity,
				String.class);
		
		// check response
		if (botResponse.getStatusCode() == HttpStatus.OK) {
			System.out.println("Request Successful");
			System.out.println(botResponse.getBody());
		} else {
			System.out.println("Request Failed");
			System.out.println(botResponse.getStatusCode());
		}
	}

	private void jsonForMenu(ResponseObjectList responseObject, JSONObject main, String nickName) {
		main.put("type", "interactive");

		JSONObject header = new JSONObject();
		header.put("type", "text");
		header.put("text", "Options");

		// Body
		JSONObject body = new JSONObject();

		if (!responseObject.getComponentList().isEmpty())
			body.put("text", "Hi " + nickName
					+ "! What can i do for you today? \r\n Use reset menu from Main Menu to update your nickname or to refer to the Terms of Service\r\n"
					+ "You can also click on the menu button on the bottom right corner to explore all the service available");
//			 else if(!responseObject.getCommunityList().isEmpty())
//				 body.put("text","Please Select Community from MenuList ");
//			 else if(!responseObject.getLanguageList().isEmpty())
//				 body.put("text","Please Select Language from MenuList ");

		JSONObject footer = new JSONObject();
		footer.put("text", "One Impact TB bot");

		JSONObject action = new JSONObject();
		action.put("button", "Options");

		JSONArray sections = new JSONArray();
if(null!= responseObject.getComponentList()) {
		for (ComponentVariables component : responseObject.getComponentList()) {
			JSONArray rows = new JSONArray();
			JSONObject rowDesc = new JSONObject();
			rowDesc.put("id", component.getComponentId() + component.getName());
			rowDesc.put("title", component.getName());
			// rowDesc.put("description","row-description-content");
			rows.add(rowDesc);
			JSONObject sectionList = new JSONObject();
			sectionList.put("title", component.getName());
			sectionList.put("rows", rows);
			sections.add(sectionList);
		}
}
		// MenuList for CommunityList and LanguageList
if(null!= responseObject.getCommunityList()) {
			 for(CommunityListResponse community:responseObject.getCommunityList())
			 {
			 JSONArray rows = new JSONArray();
			 JSONObject rowDesc = new JSONObject();
			 rowDesc.put("id",community.getCommunityId());
			 rowDesc.put("title",community.getCommunityName());
			// rowDesc.put("description","row-description-content");
			 rows.add(rowDesc);
			 JSONObject sectionList = new JSONObject();
			 sectionList.put("title",community.getCommunityName());
			 sectionList.put("rows",rows);
			 sections.add(sectionList);
			 }
}
if(null!= responseObject.getLanguageList()) {
			 for(CommunityLanguageLinking language:responseObject.getLanguageList())
			 {
			 JSONArray rows = new JSONArray();
			 JSONObject rowDesc = new JSONObject();
			 rowDesc.put("id",language.getLanguageId().toString());
			 rowDesc.put("title",language.getLanguageName());
			// rowDesc.put("description","row-description-content");
			 rows.add(rowDesc);
			 JSONObject sectionList = new JSONObject();
			 sectionList.put("title",language.getLanguageName());
			 sectionList.put("rows",rows);
			 sections.add(sectionList);
			 }
}
		action.put("sections", sections);
		JSONObject interactive = new JSONObject();
		interactive.put("type", "list");
		interactive.put("body", body);
		interactive.put("header", header);
		interactive.put("footer", footer);
		interactive.put("action", action);

		main.put("interactive", interactive);
	}

}
