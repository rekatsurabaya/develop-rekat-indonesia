package com.dure.imonitor.getinvolved.response;

import java.util.List;

import lombok.Data;

@Data
public class GetAllSurveyByCommunityIdResponse extends GetSurveyByCommunityIdResponse {

	private List<GetAllSectionBySurveyIdResponse> getAllSectionBySurveyIdResponseList;
}
