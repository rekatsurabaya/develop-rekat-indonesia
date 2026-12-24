package com.dure.imonitor.user.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddChatHistoryOnGroupUsingUserIdRequest {
	@NotNull
	private String communityId;
	
	@NotNull
	private Long msgSenderUserId;
	
	private Long msgRecieverUserId;
	
	private Integer noOfMsgsSend;
	
	private String type;
	
	private Long groupId;
	
	private Boolean moderatorApprovedUsers = Boolean.FALSE;
	
}
