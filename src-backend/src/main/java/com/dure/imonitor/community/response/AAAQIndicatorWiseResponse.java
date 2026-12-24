package com.dure.imonitor.community.response;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AAAQIndicatorWiseResponse {

	private Map<String, Map<String, Integer>> aaaqResponse;
	private Object aaaqResponseData;
}
