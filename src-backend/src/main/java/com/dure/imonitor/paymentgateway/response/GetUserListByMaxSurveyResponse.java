package com.dure.imonitor.paymentgateway.response;

import java.util.List;

import com.dure.imonitor.paymentgateway.pojo.GetUserListByMaxSurveyPojo;

import lombok.Data;

@Data
public class GetUserListByMaxSurveyResponse {
	List<GetUserListByMaxSurveyPojo> userListByMaxSurvey;
	String communityId;
	Long surveyId;
}
