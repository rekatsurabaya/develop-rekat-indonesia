package com.dure.imonitor.paymentgateway.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@Document(collection = "mpesa_paymentRequestInfo")
@AllArgsConstructor
public class PaymentRequestInfo extends BaseDocument {
	
	@Transient
    public static final String SEQUENCE_NAME = "paymentreq_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	private String phoneNumber;
	
	private String initiatorName;
	
	private String CommandID;
	
	private String amount;
	
	private String remark;

	private String ConversationID;
	
	private String OriginatorConversationID;
	
	private String ResponseCode;
	
	private String ResponseDescription;
	
	private String requestId;
	
	private String errorCode;
	
	private String errorMessage;

	private String paymentRequestStatus;
	
}
