package com.dure.imonitor.community.response;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetIndicatorWiseDemographicsByCommunityIdResponse {
	private Map<String,Map<String,Map<String,Long>>>  getIndicatorWiseDemographicsByCommunityId;
	private Object getIndicatorWiseDemographicsByCommunityIdData;
}
