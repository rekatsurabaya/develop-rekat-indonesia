package com.dure.imonitor.cms.request;

import java.util.List;

import lombok.Data;

@Data
public class CloneAdditionalContentsRequest {

	private String targetCommunityId;
	private Integer languageId;
	private List<AdditionalCloneContentDetails> addictionalCloneContentList;
}
