package com.dure.imonitor.social.request;

import java.io.Serializable;

import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "survey_CasesetSocialDetails")
public class ChatbotConfiguration implements Serializable {

	private Long id;
	private String chatbot_service_url;
	private String twilio_account_sid;
	private String twilio_auth_token;
	private String communityId;
	private String twillio_service_url;
	private String twilio_new_sid;
	private String twilio_auth_token_new;
	private String twillio_account_mobile_no;
	private String twillio_msg_body;
}
