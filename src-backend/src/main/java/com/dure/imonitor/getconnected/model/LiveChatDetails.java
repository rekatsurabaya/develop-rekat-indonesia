package com.dure.imonitor.getconnected.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.atlassian.util.concurrent.NotNull;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection="livechat_requestDetails")
@NoArgsConstructor
public class LiveChatDetails extends BaseDocument {
	
	@Transient
    public static final String SEQUENCE_NAME = "livechatDetails_sequence";
	
	@Id
	private Long id;
	
	@NotNull
	private String communityId;	
	@NotNull
	private Long userId;
	private String userName;
	private String status;
	private Long assignedTo;
	private Boolean isActive=Boolean.TRUE;
	private Long channelId;
	private String channelType;
	private String channelName;
	
	public LiveChatDetails(Long id, String communityId, Long userId,Boolean isActive, Long channelId, String channelType,
			String channelName,Date createdDate,Date lastModifiedDate) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.userId = userId;
		this.isActive = isActive;
		this.channelId = channelId;
		this.channelType = channelType;
		this.channelName = channelName;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	
}
