package com.dure.imonitor.getinvolved.response;

import java.util.List;

import lombok.Data;

@Data
public class GetAllSectionBySurveyIdResponse extends GetSectionBySurveyIdResponse {

	private List<GetAllSurveySectionQuestionsBySectionIdResponse> getAllSurveySectionQuestionsBySectionIdResponseList;
}
