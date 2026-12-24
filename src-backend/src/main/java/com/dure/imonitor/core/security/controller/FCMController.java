package com.dure.imonitor.core.security.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.core.security.jwt.AccessTokenProvider;
import com.dure.imonitor.core.security.jwt.FCMCredentials;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/v1.0/token")
public class FCMController {
	
	@Autowired
	AccessTokenProvider tokenProvider;
		
	@PostMapping("/getAccessToken")
    public ResponseDTO<String> getAccessToken(@RequestBody FCMTokenRequest fcmTokenRequest, HttpServletResponse httpServletResponse) {
        ResponseDTO<String> responseDTO = new ResponseDTO<>();
        int httpStatusCode;
        try {
            String accessToken = tokenProvider.getAccessToken(fcmTokenRequest.getCommunityId());
            responseDTO.setData(accessToken);
            httpStatusCode = HttpStatus.OK.value();
            responseDTO.setStatus(httpStatusCode);
            responseDTO.setMessage("Access token retrieved successfully");
        } catch (IOException e) {
        	httpStatusCode = HttpStatus.UNAUTHORIZED.value();
        	responseDTO.setStatus(httpStatusCode);
            responseDTO.setMessage("Failed to retrieve access token: " + e.getMessage());
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
        	httpStatusCode = HttpStatus.UNAUTHORIZED.value();
        	responseDTO.setStatus(httpStatusCode);
            responseDTO.setMessage("FCM credentials not found for communityId: " + fcmTokenRequest.getCommunityId());
            e.printStackTrace();
        } catch (Exception e) {
        	httpStatusCode = HttpStatus.UNAUTHORIZED.value();
        	responseDTO.setStatus(httpStatusCode);
            responseDTO.setMessage("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
        return responseDTO;
    }

	
	@PostMapping("/getFCMCreds")
    public ResponseDTO<FCMCredentials> getFCMCred(@RequestBody FCMTokenRequest fcmTokenRequest, HttpServletResponse httpServletResponse) {
        ResponseDTO<FCMCredentials> responseDTO = new ResponseDTO<>();
        int httpStatusCode;
        try {
        	FCMCredentials accessToken = tokenProvider.getFCMCreds(fcmTokenRequest.getCommunityId());
            responseDTO.setData(accessToken);
            httpStatusCode = HttpStatus.OK.value();
            responseDTO.setStatus(httpStatusCode);
            responseDTO.setMessage("Access token retrieved successfully");
        } catch (Exception e) {
        	httpStatusCode = HttpStatus.UNAUTHORIZED.value();
        	responseDTO.setStatus(httpStatusCode);
            responseDTO.setMessage("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
        return responseDTO;
    }
	
	
	
	@PostMapping("/addUpdateFCMCreds")
    public ResponseDTO<String> addUpdateFCMCreds(@RequestBody AddUpdateFCMCredsRequest addUpdateFCMCredsRequest, HttpServletResponse httpServletResponse) {
        ResponseDTO<String> responseDTO = new ResponseDTO<>();
        int httpStatusCode;
        try {
        	String accessToken = tokenProvider.addUpdateFCMCreds(addUpdateFCMCredsRequest);
            responseDTO.setData(accessToken);
            httpStatusCode = HttpStatus.OK.value();
            responseDTO.setStatus(httpStatusCode);
            responseDTO.setMessage("FCM Update");
        } catch (Exception e) {
        	httpStatusCode = HttpStatus.UNAUTHORIZED.value();
        	responseDTO.setStatus(httpStatusCode);
            responseDTO.setMessage("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
        return responseDTO;
    }
}
