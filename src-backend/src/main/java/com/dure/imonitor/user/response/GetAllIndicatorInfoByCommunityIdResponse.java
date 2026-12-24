package com.dure.imonitor.user.response;

import com.dure.imonitor.user.pojo.ContentDataIndicatorInfo;
import com.dure.imonitor.user.pojo.ServiceIndicatorInfo;
import com.dure.imonitor.user.pojo.SurveyIndicatorInfo;
import com.dure.imonitor.user.pojo.UserIndicatorInfo;

import lombok.Data;

@Data
public class GetAllIndicatorInfoByCommunityIdResponse {

	private UserIndicatorInfo userIndicatorInfo;
	private ContentDataIndicatorInfo contentDataIndicatorInfo;
	private SurveyIndicatorInfo surveyIndicatorInfo;
	private ServiceIndicatorInfo serviceIndicatorInfo;
	
}
