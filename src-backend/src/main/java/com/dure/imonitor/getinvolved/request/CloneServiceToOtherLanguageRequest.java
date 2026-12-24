package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class CloneServiceToOtherLanguageRequest {

	private String communityId;
	private Long languageId;
	private Long targetLanguageId;
	private List<Long> serviceIdList;
}
