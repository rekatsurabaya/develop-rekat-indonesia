package com.dure.imonitor.community.model;

import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "notification_configuration")
@AllArgsConstructor
@NoArgsConstructor
public class NotificationConfiguration {

	private String communityId;
	
	private String authorizationKey;
	
	private String fbAccessToken;
	
	private String telegramAccessToken;
	
	private String whatsappAccessToken;
	
	private String whatsapp_namespace;
	
	private String whatsappTemplateName;
	
	private String whatsappTemplateWord;
}

