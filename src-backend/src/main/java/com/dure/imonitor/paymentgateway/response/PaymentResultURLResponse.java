package com.dure.imonitor.paymentgateway.response;

import lombok.Data;
import net.sf.json.JSONObject;

@Data
public class PaymentResultURLResponse {

	private String conversationId;
	private String originatorConversationId;
	private String resultDesc;
	private Integer resultType;
	private Integer resultCode;
	private String transactionID;
	private JSONObject resultParameters;
}

