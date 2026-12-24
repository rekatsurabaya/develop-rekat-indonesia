package com.dure.imonitor.rasabot.request;

import lombok.Data;

@Data
public class GetCMSTagsRequest {
	private String communityId;
	private Integer languageId;
	private long contentId;
}
