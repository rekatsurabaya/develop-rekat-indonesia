package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class UpdateChatHistoryOnGroupUsingUserIdRequest {
	private Long id;
	private String communityId;
	private Long msgSenderUserId;
	private Long msgRecieverUserId;
	private Integer noOfMsgsSend;
	private String type;
	private Long groupId;
}
