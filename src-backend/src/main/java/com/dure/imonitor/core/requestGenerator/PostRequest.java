package com.dure.imonitor.core.requestGenerator;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class PostRequest {
	
	private final RestTemplate restTemplate;

    public PostRequest(RestTemplateBuilder restTemplateBuilder) {
        this.restTemplate = restTemplateBuilder.build();
    }
	
	public  ResponseObject createPost(RequestObject requestObj) {
	    String url = "https://fcm.googleapis.com/fcm/send";

	    // create headers
	    HttpHeaders headers = new HttpHeaders();
	    // set `content-type` header
	    headers.setContentType(MediaType.APPLICATION_JSON);
	    // set `accept` header
	    headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
	    headers.set("Authorization", requestObj.getAuthorization());
	    
	    // create a map for post parameters
	    Map<String, Object> map = new HashMap<>();
	    map.put("to", requestObj.getTo());
	    map.put("notification", requestObj.getNotification());

	    // build the request
	    HttpEntity<Map<String, Object>> entity = new HttpEntity<>(map, headers);

	    // send POST request
	    ResponseEntity<ResponseObject> response = this.restTemplate.postForEntity(url, entity, ResponseObject.class);

	    // check response status code
	    if (response.getStatusCode() == HttpStatus.CREATED) {
	        return response.getBody();
	    } else {
	        return null;
	    }
	}
}
