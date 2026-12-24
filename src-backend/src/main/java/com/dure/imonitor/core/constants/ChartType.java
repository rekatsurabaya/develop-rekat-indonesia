package com.dure.imonitor.core.constants;

public enum ChartType {

	BLOCK("BLOCK"),

	BAR("BAR");

	private String type;

	ChartType(String type) {

		this.type = type;
	}

	public String getType() {

		return type;
	}
}