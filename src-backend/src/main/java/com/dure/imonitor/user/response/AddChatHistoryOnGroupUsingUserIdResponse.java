package com.dure.imonitor.user.response;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddChatHistoryOnGroupUsingUserIdResponse {
	private Long id;
	
	private String communityId;
	
	private Long msgSenderUserId;
	
	private Long msgRecieverUsedId;
	
	private Integer noOfMsgsSend;
	
	private String type;
	
	private Long groupId;
	
	private Date createdDate;
	
	private Date lastModifiedDate;
	
	
}
