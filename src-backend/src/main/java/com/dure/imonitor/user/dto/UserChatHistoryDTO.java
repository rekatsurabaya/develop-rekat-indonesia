package com.dure.imonitor.user.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class UserChatHistoryDTO extends BaseDTO {

    private Long id;
    private String communityId;
    private Long msgSenderUserId;
    private Long msgRecieverUserId;
    private Integer noOfMsgsSend;
    private String type;
    private Long groupId;
    
	public UserChatHistoryDTO(Long id, String communityId, Long msgSenderUserId, Long msgRecieverUserId,
			Integer noOfMsgsSend,Date createdDate, Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.msgSenderUserId = msgSenderUserId;
		this.msgRecieverUserId = msgRecieverUserId;
		this.noOfMsgsSend = noOfMsgsSend;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	public UserChatHistoryDTO(Long id, String communityId, Long msgSenderUserId, Long msgRecieverUserId,
			Integer noOfMsgsSend,String type,Long groupId,Date createdDate, Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.msgSenderUserId = msgSenderUserId;
		this.msgRecieverUserId = msgRecieverUserId;
		this.noOfMsgsSend = noOfMsgsSend;
		this.type = type;
		this.groupId = groupId;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	public UserChatHistoryDTO(){
	}
    
    

}
