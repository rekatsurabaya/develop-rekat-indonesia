package com.dure.imonitor.cases.pojo;

import java.util.List;

import lombok.Data;

@Data
public class ServiceQuestionData {
	private Long id;
	private Integer count;
	private String name;
	private List<ServiceQuestionData> serviceQuestionDataList;
}
