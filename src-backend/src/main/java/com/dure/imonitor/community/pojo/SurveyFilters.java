package com.dure.imonitor.community.pojo;

import java.util.List;

import com.dure.imonitor.getinvolved.response.GetSurveySectionQuestionsBySectionIdResponse;

import lombok.Data;

@Data
public class SurveyFilters {
	
	private List<GetSurveySectionQuestionsBySectionIdResponse> surveyQuestions;

}
