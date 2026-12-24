package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class SaveCommunityPaymentGatewayConfigurationRequest {
	private String communityId;
	private String configurationType;
	private String paymentGateway;
	private String mpesaAuth;
	private String mpesaClientKey;
	private String mpesaClientSecret;
	private String mpesaAuthenticationURL;
	private String contenttype;
	private String mpesaPaymentURL;
	private String mpesaShortCode;
	private String mpesaCredentials;
	private String mpesaInitiatorName;
	private String mpesaResultURL;
	private String mpesaTimeoutURL;
	private String responseMessage;
}
