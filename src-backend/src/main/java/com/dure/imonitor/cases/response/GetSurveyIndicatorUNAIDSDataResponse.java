package com.dure.imonitor.cases.response;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.cases.pojo.UnAidsSurveyIndicator;

import lombok.Data;

@Data
public class GetSurveyIndicatorUNAIDSDataResponse {

	private  Map<String,List<UnAidsSurveyIndicator>> questionIndicator;
	private Integer facilityCount;
	private Integer surveySubmiitedCount;
}
