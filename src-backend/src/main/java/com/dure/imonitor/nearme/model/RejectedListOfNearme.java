package com.dure.imonitor.nearme.model;

import lombok.Data;

@Data
public class RejectedListOfNearme {
	private Long id;
	private String name;
	private String latitude;
	private String longitude;
	private String reason;
}
