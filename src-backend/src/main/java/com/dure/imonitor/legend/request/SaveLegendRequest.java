package com.dure.imonitor.legend.request;

import lombok.Data;

@Data
public class SaveLegendRequest {
	
	private String locationLevel;
	private Integer rangeFrom;
	private Integer rangeTo;
	private String colour;
	private String label;


}
