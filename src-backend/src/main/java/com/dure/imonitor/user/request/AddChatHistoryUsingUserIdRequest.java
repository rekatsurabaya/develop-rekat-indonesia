package com.dure.imonitor.user.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddChatHistoryUsingUserIdRequest {
	
	@NotNull
	private String communityId;
	
	@NotNull
	private Long msgSenderUserId;
	
	@NotNull
	private Long msgRecieverUserId;
	
	private Integer noOfMsgsSend;
	
	private String type;
}
