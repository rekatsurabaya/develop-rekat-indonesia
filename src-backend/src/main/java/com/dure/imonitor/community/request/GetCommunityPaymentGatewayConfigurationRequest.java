package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class GetCommunityPaymentGatewayConfigurationRequest {
	
	private String communityId;

	private String configurationType;

	private String paymentGateway;

}
