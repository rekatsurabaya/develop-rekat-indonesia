package com.dure.imonitor.paymentgateway.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import net.sf.json.JSONObject;

@Data
@Document(collection = "mpesa_paymentRequestresult")
@AllArgsConstructor
public class PaymentResultURL {
	
	@Transient
    public static final String SEQUENCE_NAME = "paymentresult_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	private String conversationId;
	private String originatorConversationId;
	private String resultDesc;
	private Integer resultCode;
	private String transactionID;
	private JSONObject resultParameters;
	
}
