package com.dure.imonitor.token.controller;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import net.sf.json.JSONObject;

@RestController
@RequestMapping("/v1.0/token")
public class TokenRequestController {
	
	@PostMapping(value = "tokenRequest", produces = "application/json; charset=utf-8")
	public @ResponseBody JSONObject externalCaseNotification(HttpServletRequest request, HttpServletResponse response,
			@RequestBody String inputJsonString) {

		JSONObject outputJson = new JSONObject();
		JSONObject inputJson = extractJson(inputJsonString);
		JSONObject outputRespJson = new JSONObject();
		String urlParameters = "client_id="+inputJson.get("client_id")+"&"
				+"scope="+inputJson.get("scope")+"&"
				+"redirect_uri="+inputJson.get("redirect_uri")+"&"
				+"grant_type="+inputJson.get("grant_type")+"&"
			 +"client_secret="+inputJson.get("client_secret")+"&"
					 +"code="+inputJson.get("code");

		try {
			
			/*
			 * RestTemplate restTemplate = new RestTemplate();
			 * HttpComponentsClientHttpRequestFactory factory = new
			 * HttpComponentsClientHttpRequestFactory(); HttpClient httpClient =
			 * HttpClientBuilder.create().setRedirectStrategy(new
			 * LaxRedirectStrategy()).build(); factory.setHttpClient(httpClient);
			 * restTemplate.setRequestFactory(factory); HttpHeaders headers = new
			 * HttpHeaders(); headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
			 * HttpEntity<String> entity = new HttpEntity<String>(urlParameters, headers);
			 * ResponseEntity<String> result = restTemplate.exchange(
			 * "https://login.microsoftonline.com/common/oauth2/v2.0/token",
			 * HttpMethod.POST, entity, String.class); String incomingData =
			 * result.getBody().replace("\"", "");
			 * 
			 * //JSONObject opJson = extractJson(incomingData);
			 * 
			 * 
			 * System.out.println("result>>>>>>>>>>>" + incomingData);
			 	outputRespJson.put("message", result.getBody());*/
		} catch (Exception e) {
			e.printStackTrace();
		}

		return outputRespJson;
	}
	
	public JSONObject extractJson(String inputJsonString) {
        String jsonStringFormatted = "";
        String[] inputStringArray = inputJsonString.split("postData=");
        if (inputStringArray.length > 1) {
            try {
                jsonStringFormatted = URLDecoder.decode(inputStringArray[1], "UTF-8");
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
        } else {
            jsonStringFormatted = inputJsonString;
        }



       JSONObject temp = new JSONObject();
        temp.put("temp", jsonStringFormatted);
        return temp.getJSONObject("temp");
    }

	}
