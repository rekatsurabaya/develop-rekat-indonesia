package com.dure.imonitor.paymentgateway.response;

import lombok.Data;

@Data
public class SaveNewPaymentGatewayModeResponse {
	private Long id;
	private String paymentGatewayType;
	private String paymentGatewayName;
	private String paymentGatewayShortName;
	private String isActive;
}
