package com.dure.imonitor.user.response;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AddChatHistoryUsingUserIdResponse {
	
	private Long id;
	
	private String communityId;
	
	private Long msgSenderUserId;
	
	private Long msgRecieverUsedId;
	
	private Integer noOfMsgsSend;
	
	private String type;
	
	private Date createdDate;
	
	private Date lastModifiedDate;
	
	

}
