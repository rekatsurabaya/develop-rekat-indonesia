package com.dure.imonitor.paymentgateway.controller;

import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.paymentgateway.request.PaymentRequest;
import com.dure.imonitor.paymentgateway.request.SaveNewPaymentGatewayModeRequest;
import com.dure.imonitor.paymentgateway.response.PaymentRequestResponse;
import com.dure.imonitor.paymentgateway.response.SaveNewPaymentGatewayModeResponse;
import com.dure.imonitor.paymentgateway.service.PaymentGatewayService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@RestController
@RequestMapping("/v1.0/payment")
public class PaymentGatewayController {
	
	private static final Logger logger = LogManager.getLogger(PaymentGatewayController.class);
	
	@Autowired
	PaymentGatewayService paymentGatewayService;
	
	@PostMapping("/paymentRequest")
	public ResponseDTO<PaymentRequestResponse> paymentRequest( @RequestBody PaymentRequest paymentRequest, HttpServletResponse httpServletResponse,HttpServletRequest httpservletRequest) {

		logger.info("PaymentGatewayController - Inside paymentRequest method");

		ResponseDTO<PaymentRequestResponse> responseDTO = new ResponseDTO<PaymentRequestResponse>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated //tokenManager.getUser(accessToken);
		UserDTO userDTO = new UserDTO(); 

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(paymentGatewayService.paymentRequest(paymentRequest,userDTO,httpservletRequest));
			if(responseDTO.getData().getResponseCode() != null)
				responseDTO.setMessage(responseDTO.getData().getResponseDescription());
			else
				responseDTO.setMessage(DashboardMessages.MPESA_PAYMENT_REQUEST_FAILURE);
			
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	@PostMapping("/paymentReqResponse")
	public ResponseDTO<String> paymentReqResponse(HttpServletRequest httpServletRequest,HttpServletResponse httpServletResponse) {
		
		logger.info("PaymentGatewayController - Inside paymentReqResponse method");
		
		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated //tokenManager.getUser(accessToken);
		
		UserDTO userDTO = new UserDTO(); 

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(paymentGatewayService.paymentReqResponse(userDTO,httpServletRequest,httpServletResponse));
			
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
	}

	@PostMapping("/saveNewPaymentGatewayMode")
	public ResponseDTO<SaveNewPaymentGatewayModeResponse> saveNewPaymentGatewayMode(
			@RequestBody SaveNewPaymentGatewayModeRequest saveNewPaymentGatewayModeRequest,
			HttpServletResponse httpServletResponse, HttpServletRequest httpservletRequest) {

		logger.info("PaymentGatewayController - Inside saveNewPaymentGatewayMode method");

		ResponseDTO<SaveNewPaymentGatewayModeResponse> responseDTO = new ResponseDTO<SaveNewPaymentGatewayModeResponse>();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		// //tokenManager.getUser(accessToken);
		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(
					paymentGatewayService.saveNewPaymentGatewayMode(saveNewPaymentGatewayModeRequest, userDTO));

			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	

}
