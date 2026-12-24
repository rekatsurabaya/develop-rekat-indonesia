package com.dure.imonitor.dynamicdashboard.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetMasterChartResponse {

	private Long id;
	private String name;
	private Boolean isdualaxis;
	private List<String> axisDetails;

}
