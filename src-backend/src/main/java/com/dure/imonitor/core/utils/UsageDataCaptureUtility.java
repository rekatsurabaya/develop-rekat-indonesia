package com.dure.imonitor.core.utils;

import java.util.Date;

import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import com.dure.imonitor.community.model.FireBaseConfiguration;
import com.dure.imonitor.community.repos.FireBaseConfigurationRepository;

import net.sf.json.JSONObject;

public class UsageDataCaptureUtility {
	
	@Autowired
	private FireBaseConfigurationRepository fireBaseConfigurationRepository;
	
public void saveUsageData(String community, Long userId, String module, String channel) {
	
	
	FireBaseConfiguration config = new FireBaseConfiguration();
	
	config= fireBaseConfigurationRepository.findByCommunityId(community);
	
	String url = config.getDatabaseURL() + '/' + community + "/user_usage/" + userId +".json";
	//"https://waba-sandbox.360dialog.io/v1/messages";


//create headers
HttpHeaders headers = new HttpHeaders();
//set `content-type` header
headers.setContentType(MediaType.APPLICATION_JSON);
//headers.add("D360-API-KEY", "35tc6P_sandbox");

//set `accept` header


//request body parameters

/* JSONObject  jsonObject=(JSONObject) JSONSerializer.toJSON("{\r\n" + 
		"    \"userId\": 779967,\r\n" + 
		"    \"to\": \"91\", \r\n" + 
		"    \"type\": \"text\",\r\n" + 
		"    \"text\": {\r\n" + 
		"        \"body\": \"Test message!\"\r\n" + 
		"    }\r\n" + 
		"}");*/

// String contact = jsonObject.getString("to");

Date timestamp = new Date();
JSONObject jsonObject = new JSONObject();

jsonObject.put("userId", userId);
jsonObject.put("module", module);
jsonObject.put("submodule", 0);
jsonObject.put("timestamp", timestamp.getTime());
jsonObject.put("channel", channel);



////build the request
HttpEntity<JSONObject> entity = new HttpEntity<>(jsonObject , headers);

//send POST request
//CloseableHttpClient httpClient = HttpClients.custom().setSSLHostnameVerifier(new NoopHostnameVerifier())
//	.build();
//HttpComponentsClientHttpRequestFactory reqFactory = new HttpComponentsClientHttpRequestFactory();
//reqFactory.setHttpClient(httpClient);
//
//ResponseEntity<String> botResponse = new RestTemplate(reqFactory).exchange(url, HttpMethod.POST, entity,
//	String.class);// restTemplate.postForEntity(url, entity, String.class);


CloseableHttpClient httpClient = HttpClients.custom().setSSLHostnameVerifier(new NoopHostnameVerifier())
.build();
HttpComponentsClientHttpRequestFactory reqFactory = new HttpComponentsClientHttpRequestFactory();
reqFactory.setHttpClient((HttpClient) httpClient);

ResponseEntity<String> botResponse = new RestTemplate(reqFactory).exchange(url, HttpMethod.POST, entity,
String.class);

//check response
if (botResponse.getStatusCode() == HttpStatus.OK) {
System.out.println("Request Successful");
System.out.println(botResponse.getBody());
} else {
System.out.println("Request Failed");
System.out.println(botResponse.getStatusCode());
}

}

}


