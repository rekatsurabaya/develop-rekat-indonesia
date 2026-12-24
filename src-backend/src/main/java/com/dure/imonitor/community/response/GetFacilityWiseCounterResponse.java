package com.dure.imonitor.community.response;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetFacilityWiseCounterResponse {
	private Map<String,List<Map<String, Long>>> getFacilityWiseCounterResponse;
	private Object getFacilityWiseCounterResponseData;
}
