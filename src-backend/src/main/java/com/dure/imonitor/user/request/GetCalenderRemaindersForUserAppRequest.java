package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class GetCalenderRemaindersForUserAppRequest {
	private String communityId;
	private Long languageId;
	private String questionCategory;
}
