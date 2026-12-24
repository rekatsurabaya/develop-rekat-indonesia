package com.dure.imonitor.dynamicdashboard.pojo;

import java.util.List;

import lombok.Data;

@Data
public class ServiceDetails {

	private Long serviceId;
	private Long languageId;
	private List<ServiceQuestionDetails> serviceQuestionDetailsList;
}
