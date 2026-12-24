package com.dure.imonitor.rasabot.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "Broadcast_notificationStatus")
@AllArgsConstructor
@NoArgsConstructor
public class BroadcastNotificationStatus extends BaseDocument {

	
	@Transient
    public static final String SEQUENCE_NAME = "broadcast_notificationStatus_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	private String communityId;
	
	private Long userId;
	
	private Long applicantId;
	
	private String socialUID;
	
	private Long broadcastId;
	
	private Boolean readStatus = Boolean.FALSE;
}