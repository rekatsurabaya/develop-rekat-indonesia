package com.dure.imonitor.dynamicdashboard.pojo;

import java.util.List;

import lombok.Data;

@Data
public class ServiceQuestionDetails {

	private Long id;
	private String name;
	private List<OptionMapDetails> optionMapDetailsList;
	private List<ServiceDependentQuestionDetails> serviceDependentQuestionDetailsList;
}
