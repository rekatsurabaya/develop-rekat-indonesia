package com.dure.imonitor.cases.response;

import java.util.List;

import com.dure.imonitor.cases.model.SurveyIndicatorData;

import lombok.Data;

@Data
public class SurveyIndicatorDataResponse {
	private List<SurveyIndicatorData> surveyIndicatorDataList;
}
