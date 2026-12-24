package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.cases.pojo.IndicatorQuestionMapping;

import lombok.Data;

@Data
public class AddUpdateIndicatorQuestionMappingRequest {
	private Long id;
	private String communityId;
	private List<IndicatorQuestionMapping> indicatorQuestionMapping;
}
