package com.dure.imonitor.user.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UpdateChatHistoryUsingUserIdResponse {
	
	private Long id;
	
	private String communityId;
	
	private Long msgSenderUserId;
	
	private Long msgRecieverUsedId;
	
	private Integer noOfMsgsSend;
	
	private String type;

}
