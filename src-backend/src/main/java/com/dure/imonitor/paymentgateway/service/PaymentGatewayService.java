package com.dure.imonitor.paymentgateway.service;

import com.dure.imonitor.paymentgateway.request.PaymentRequest;
import com.dure.imonitor.paymentgateway.request.SaveNewPaymentGatewayModeRequest;
import com.dure.imonitor.paymentgateway.response.PaymentRequestResponse;
import com.dure.imonitor.paymentgateway.response.SaveNewPaymentGatewayModeResponse;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface PaymentGatewayService {

	PaymentRequestResponse paymentRequest(PaymentRequest paymentRequest, UserDTO userDTO, HttpServletRequest httpservletRequest);

	String paymentReqResponse(UserDTO userDTO, HttpServletRequest httpServletRequest,
			HttpServletResponse httpServletResponse);

	SaveNewPaymentGatewayModeResponse saveNewPaymentGatewayMode(SaveNewPaymentGatewayModeRequest saveNewPaymentGatewayModeRequest,
			UserDTO userDTO);

}
