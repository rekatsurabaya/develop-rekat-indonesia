package com.dure.imonitor.community.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetCommunityPaymentGatewayConfigurationResponse {

	private Long id;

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
