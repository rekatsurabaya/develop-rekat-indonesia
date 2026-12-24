package com.dure.imonitor.legend.request;

import lombok.Data;

@Data
public class UpdateLegendRequest {
	private Long id;
	private String locationLevel;
	private Integer rangeFrom;
	private Integer rangeTo;
	private String colour;
	private String label;

}
