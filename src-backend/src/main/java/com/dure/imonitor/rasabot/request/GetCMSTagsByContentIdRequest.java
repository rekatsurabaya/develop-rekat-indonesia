package com.dure.imonitor.rasabot.request;

import lombok.Data;

@Data
public class GetCMSTagsByContentIdRequest {
	private String communityId;
	private Integer languageId;
}
