package com.dure.imonitor.nearme.service.pojo;

import java.io.Serializable;
import java.util.List;

import lombok.Data;

@Data
public class ServiceQuestion implements Serializable {

	private Long id;
	private String name;
	private Integer count;
	private List<ServiceDependentQuestion> serviceDependentQuestionList;
}
