package com.dure.imonitor.core.security.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.dto.ResponseDTO;

@RestController
public class SecurityController {
	
	
	
	private static final Logger logger = LogManager.getLogger(SecurityController.class);
	
	@RequestMapping(value="/tokenExpiredController",method={RequestMethod.POST,RequestMethod.GET})
	public ResponseDTO<String> tokenExpiredResponse(){

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		responseDTO.setStatus(HttpStatus.FORBIDDEN.value());
		responseDTO.setMessage("Session expired");
		responseDTO.setData("Your session has expired.");
		return responseDTO;

	}

	@RequestMapping(value="/tokenMalformedController",method={RequestMethod.POST,RequestMethod.GET})
	public ResponseDTO<String> tokenMalformedResponse(){
		
		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		responseDTO.setStatus(HttpStatus.FORBIDDEN.value());
		responseDTO.setMessage("Malformed input detected");
		responseDTO.setData("Malformed input detected");
		return responseDTO;
		}
	
	@RequestMapping(value="/tokenNotFoundController",method={RequestMethod.POST,RequestMethod.GET})
	public ResponseDTO<String> tokenNotFoundResponse(){

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		responseDTO.setStatus(HttpStatus.FORBIDDEN.value());
		responseDTO.setMessage("Access Token is missing");
		responseDTO.setData("Unauthorized access detected.");
		return responseDTO;
	}


	@RequestMapping(value="/GeneralError",method={RequestMethod.POST,RequestMethod.GET})
	public ResponseDTO<String> tokenNotFoundController(){

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		responseDTO.setStatus(HttpStatus.FORBIDDEN.value());
		responseDTO.setMessage("Unauthorized access detected. please login again.");
		responseDTO.setData("Unauthorized access detected. please login again.");
		return responseDTO;
		
	}
	
	
}