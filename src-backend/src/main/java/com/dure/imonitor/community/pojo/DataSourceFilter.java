package com.dure.imonitor.community.pojo;

import java.util.List;

import lombok.Data;

@Data
public class DataSourceFilter {
	private List<String> service;
	private List<String> survey;
}
