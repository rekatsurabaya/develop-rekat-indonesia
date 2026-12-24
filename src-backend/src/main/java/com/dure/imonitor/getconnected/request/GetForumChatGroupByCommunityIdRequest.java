package com.dure.imonitor.getconnected.request;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class GetForumChatGroupByCommunityIdRequest {

	private String communityId;
	private Integer languageId = Constants.DEFAULT_LANGUAGE_ID.intValue();
	private Boolean isactive;
	private Long userId;
}
