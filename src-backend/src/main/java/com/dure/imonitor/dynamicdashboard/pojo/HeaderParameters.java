package com.dure.imonitor.dynamicdashboard.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class HeaderParameters {

	private String Label;
	private String type;
	private String key;
	private Integer sequenceId;
}
