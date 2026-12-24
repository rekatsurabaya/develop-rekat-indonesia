package com.dure.imonitor.getinvolved.request;

import com.dure.imonitor.community.pojo.DateFilter;

import lombok.Data;

@Data
public class GetOverallSurveyDataRequest {

	private String communityId;
	private Long languageId;
	private Boolean uniqueUsers= Boolean.FALSE;
	private DateFilter dateFilter;
}
