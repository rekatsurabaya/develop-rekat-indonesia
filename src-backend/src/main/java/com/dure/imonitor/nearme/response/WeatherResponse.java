package com.dure.imonitor.nearme.response;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class WeatherResponse {

	private Map<String, Object> coord;
	private List<Map<String, Object>> weather;
	private Map<String, Object> main;
	private String name;
	private Map<String, Object> wind;

}
