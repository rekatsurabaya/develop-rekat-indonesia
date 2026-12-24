package com.dure.imonitor.dynamicdashboard.pojo;

import java.util.List;

import lombok.Data;

@Data
public class ServiceDependentQuestionDetails {

	private Long id;
	private String name;
	private List<OptionMapDetails> optionMapDetailsList;
}
