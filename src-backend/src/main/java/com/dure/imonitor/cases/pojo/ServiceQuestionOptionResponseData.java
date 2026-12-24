package com.dure.imonitor.cases.pojo;

import java.util.List;

import lombok.Data;

@Data
public class ServiceQuestionOptionResponseData {
	private Long serviceId;
	private String serviceName;
	private List<QuestionResponse> questionResponseList;
}
