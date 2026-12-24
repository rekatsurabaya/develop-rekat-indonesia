package com.dure.imonitor.cases.response;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OverAllDisruptionResponse {

	List<DisruptionResponse> disruptionResponse;
	Map<String,Long> counter;
}
