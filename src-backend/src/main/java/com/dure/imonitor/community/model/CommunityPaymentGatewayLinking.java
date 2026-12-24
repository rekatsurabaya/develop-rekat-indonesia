package com.dure.imonitor.community.model;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "community_paymentgatewaylinking")
public class CommunityPaymentGatewayLinking {

	@Transient
	public static final String SEQUENCE_NAME = "communitychannellinking_sequence";

	@Id
	@Indexed(unique = true)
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

	public CommunityPaymentGatewayLinking(Long id, String communityId, String configurationType, String paymentGateway,
			String mpesaAuth, String mpesaClientKey, String mpesaClientSecret, String mpesaAuthenticationURL,
			String contenttype, String mpesaPaymentURL, String mpesaShortCode, String mpesaCredentials,
			String mpesaInitiatorName, String mpesaResultURL, String mpesaTimeoutURL, String responseMessage) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.configurationType = configurationType;
		this.paymentGateway = paymentGateway;
		this.mpesaAuth = mpesaAuth;
		this.mpesaClientKey = mpesaClientKey;
		this.mpesaClientSecret = mpesaClientSecret;
		this.mpesaAuthenticationURL = mpesaAuthenticationURL;
		this.contenttype = contenttype;
		this.mpesaPaymentURL = mpesaPaymentURL;
		this.mpesaShortCode = mpesaShortCode;
		this.mpesaCredentials = mpesaCredentials;
		this.mpesaInitiatorName = mpesaInitiatorName;
		this.mpesaResultURL = mpesaResultURL;
		this.mpesaTimeoutURL = mpesaTimeoutURL;
		this.responseMessage = responseMessage;
	}

	public CommunityPaymentGatewayLinking() {
		// TODO Auto-generated constructor stub
	}


	
}
