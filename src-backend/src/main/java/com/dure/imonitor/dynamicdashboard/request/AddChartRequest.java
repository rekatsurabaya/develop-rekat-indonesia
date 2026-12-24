package com.dure.imonitor.dynamicdashboard.request;

import java.util.List;

import lombok.Data;

@Data
public class AddChartRequest {

	private String name;
	private Boolean isDualaxis;
	List<String> axisDetails;
}
