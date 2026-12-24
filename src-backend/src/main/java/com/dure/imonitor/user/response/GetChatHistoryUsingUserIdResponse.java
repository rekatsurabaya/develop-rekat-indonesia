package com.dure.imonitor.user.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetChatHistoryUsingUserIdResponse {
	private Long id;
	
	private String communityId;

	private Long msgSenderUserId;

	private Long msgRecieverUserId;
	
	private Integer noOfMsgsSend;
	
	private String type;
}
