package com.dure.imonitor.cases.response;

import java.util.List;

import com.dure.imonitor.cases.pojo.DistrictWiseScoreCard;
import com.dure.imonitor.cases.pojo.StateWiseScoreCard;

import lombok.Data;

@Data
public class GetUNAIDSFacilityScoreDataResponse {

	private List<StateWiseScoreCard> stateList;  //displays this data when only state is selected
	
	private List<DistrictWiseScoreCard> districtList;  //displays this data when both state & district is selected
	
}
