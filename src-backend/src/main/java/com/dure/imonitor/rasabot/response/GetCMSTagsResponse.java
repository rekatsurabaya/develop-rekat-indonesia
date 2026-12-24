package com.dure.imonitor.rasabot.response;

import java.util.List;

import lombok.Data;

@Data
public class GetCMSTagsResponse {
	private Long sourceContentId;
	private String sourceContentName;
	private List<String> sourceCmsTags;
	private List<CmsTagData> contentData;
	
	
}
