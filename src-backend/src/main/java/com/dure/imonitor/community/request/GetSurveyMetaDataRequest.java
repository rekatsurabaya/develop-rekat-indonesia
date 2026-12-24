package com.dure.imonitor.community.request;

import java.util.Map;

import lombok.Data;

@Data
public class GetSurveyMetaDataRequest {
	
	 private String communityId;
	 
	 private Long languageId;
	 
	 private String surveyCategory;
	 
	 private Map<String,Long> counter;
	 
	 private Map<String, Boolean> enableStaticCount;
	 
	 private Map<String, Boolean> enableChart;
	 
	 private Map<String,Object> translateChart;
	 
	 private Map<String,Long> orderChart;
	 
	 private Map<String, Boolean> enableResetedTranlate;
	 
	 private String lastCounterUpdatedBy;

	 private String lastEnableStaticCountUpdatedBy;
	 
	 private String lastEnableChartUpdatedBy;
	 
	 private String lastTranslateChartUpdatedBy;
	 
	 
	 private String lastOrderChartUpdatedBy;
	 
	 private String keyToDelete;
	 
	 private String deletedBy;
	 
	 
	 
}
