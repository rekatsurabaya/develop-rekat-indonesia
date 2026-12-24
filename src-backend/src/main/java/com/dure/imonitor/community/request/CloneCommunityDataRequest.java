package com.dure.imonitor.community.request;

import java.util.List;

import lombok.Data;

@Data
public class CloneCommunityDataRequest {

	private String communityId;
	private List<String> contentTypeList;
	private String targetCommunityId;
	private Integer defaultLanguageId;
	private Integer targetLanguageId;
	private List<Long> serviceIdList;
	private List<Long> surveyIdList;
	private Boolean contentMgmt = Boolean.FALSE;
	private Boolean nearme = Boolean.FALSE;
	private Boolean services = Boolean.FALSE;
	private Boolean survey = Boolean.FALSE;
	private Boolean avtaar = Boolean.FALSE;
	private Boolean forumGroup = Boolean.FALSE;
}
