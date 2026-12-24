package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class ServiceAnalyticsDataRequest {
	private String communityId;
	private Long selectedLanguageId;
	private Integer limitFrom;
	private Integer limitTo;
	private Boolean limitFlag = Boolean.FALSE;
	private GlobalFilters globalFilters;
	private Long roleId;
	private Boolean isDefaultFilters = Boolean.TRUE;
	private String keyIdentifier;
	private List<Long> questionIds;
	private List<String> selectedOption;
	private List<Long> subQuestionIds;
    private List<Long> facilityQuestionIds;
}
