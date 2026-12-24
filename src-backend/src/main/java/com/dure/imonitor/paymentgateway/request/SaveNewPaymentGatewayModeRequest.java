package com.dure.imonitor.paymentgateway.request;

import lombok.Data;

@Data
public class SaveNewPaymentGatewayModeRequest {
	
	private String paymentGatewayType;
	private String paymentGatewayName;
	private String paymentGatewayShortName;

}
