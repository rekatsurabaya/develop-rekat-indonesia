package com.dure.imonitor.cases.pojo;

import java.util.List;

import com.dure.imonitor.nearme.service.pojo.ServiceQuestion;

import lombok.Data;

@Data
public class ServiceData {
	private Long id;
	private Integer count;
	private String serviceName;
	private List<ServiceQuestion> serviceQuestionDataList;
}
