package com.dure.imonitor.community.dto;

import java.io.Serializable;

import lombok.Data;

@Data
public class IndicatorCounters implements Serializable {

	private Integer peopleReported = 0;
	private Integer casesRaised= 0;
		
	
}
