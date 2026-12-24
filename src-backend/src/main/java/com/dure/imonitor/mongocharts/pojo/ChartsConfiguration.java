package com.dure.imonitor.mongocharts.pojo;

import java.util.Map;

import lombok.Data;

@Data
public class ChartsConfiguration {

	private String chartType;
	private Integer colWidth;
	private Map<Integer,String>languageChartId;
}
