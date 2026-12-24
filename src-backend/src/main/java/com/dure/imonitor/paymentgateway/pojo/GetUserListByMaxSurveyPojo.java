package com.dure.imonitor.paymentgateway.pojo;

import lombok.Data;

@Data
public class GetUserListByMaxSurveyPojo {
	UserDetailsForIncentivization userDetailsForIncentivization;
	Long surveyCount;
	int userRank;
	
}
