package com.dure.imonitor.paymentgateway.response;

import lombok.Data;

@Data
public class PaymentRequestResponse {

	
	private String ConversationID;
	
	private String OriginatorConversationID;
	
	private String ResponseCode;
	
	private String ResponseDescription;
	
	private String requestId;
	
	private String errorCode;
	
	private String errorMessage;
}
