package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class DumpServiceIndicatorDataUsingCommunityIdRequest {
	private String communityId;
	private Long languageId;
}
