package com.dure.imonitor.user.model;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@Document("user_appVersion")
@AllArgsConstructor
public class UserAppVersion {
	
	@Transient
    public static final String SEQUENCE_NAME = "userappVersion_sequence";
	
	@Id
	private Long id;
	
	private String communityId;
	
	private Long userId;
	
	private String currentAppVersion;

}
