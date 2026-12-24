package com.dure.imonitor.user.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.user.dto.UserChatHistoryDTO;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document (collection = "user_chat_history")
public class UserChatHistory extends BaseDocument {

	@Transient
    public static final String SEQUENCE_NAME = "user_chat_history_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;

	@NotNull
	private Long msgSenderUserId;

	@NotNull
	private Long msgRecieverUserId;
	
	private Integer noOfMsgsSend;
	
	private String type;
	
	private Long groupId;
	
	private Boolean isActive=Boolean.FALSE;
			

	public UserChatHistory(Long id, @NotBlank @Size(max = 20) String communityId, @NotNull Long msgSenderUserId,
			@NotNull Long msgReciverUserId, Integer noOfMsgsSend,String type,Long groupId,Date createdDate,Date lastModifiedDate, Boolean isActive) {
		this.id = id;
		this.communityId = communityId;
		this.msgSenderUserId = msgSenderUserId;
		this.msgRecieverUserId = msgReciverUserId;
		this.noOfMsgsSend = noOfMsgsSend;
		this.type = type;
		this.groupId = groupId;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.isActive=isActive;
	}
	
	public UserChatHistory(Long id, @NotBlank @Size(max = 20) String communityId, @NotNull Long msgSenderUserId,
			@NotNull Long msgReciverUserId, Integer noOfMsgsSend,String type,Date createdDate,Date lastModifiedDate,Boolean isActive) {
		this.id = id;
		this.communityId = communityId;
		this.msgSenderUserId = msgSenderUserId;
		this.msgRecieverUserId = msgReciverUserId;
		this.noOfMsgsSend = noOfMsgsSend;
		this.type = type;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.isActive=isActive;
	}
	
	public UserChatHistory(){
		
	}
	
	public UserChatHistoryDTO getUserChatHistoryDTO() {
		return new UserChatHistoryDTO(id, communityId, msgSenderUserId,msgRecieverUserId, noOfMsgsSend,type,
				groupId,createdDate, lastModifiedDate);
	}
	
	
}
