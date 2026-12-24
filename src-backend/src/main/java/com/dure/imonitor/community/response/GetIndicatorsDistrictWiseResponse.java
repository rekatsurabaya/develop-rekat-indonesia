package com.dure.imonitor.community.response;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class GetIndicatorsDistrictWiseResponse {
	private Map<String, List<Map<String, Long>>> getIndicatorsDistrictWiseResponse;
	private Object getIndicatorsDistrictWiseResponseData;
}
