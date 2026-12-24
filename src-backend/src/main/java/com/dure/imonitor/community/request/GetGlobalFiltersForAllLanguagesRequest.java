package com.dure.imonitor.community.request;

import java.util.List;

import lombok.Data;

@Data
public class GetGlobalFiltersForAllLanguagesRequest {
	
	private String communityId;
	
	private List<Long> languageIds;

}
