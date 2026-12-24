package com.dure.imonitor.core.constants;

public enum ChartComponent {

	SERVICE("Service"),

	SURVEY("Survey");

	private String componentName;

	ChartComponent(String componentName) {

		this.componentName = componentName;
	}

	public String getComponentName() {

		return componentName;
	}
}