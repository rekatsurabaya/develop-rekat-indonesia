package com.dure.imonitor.rasabot.model;

import lombok.Data;

@Data
public class Intent {
	private Long id;
	private String name;
	private Double confidence;
}
