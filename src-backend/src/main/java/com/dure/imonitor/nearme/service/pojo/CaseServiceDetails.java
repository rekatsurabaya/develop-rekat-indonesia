package com.dure.imonitor.nearme.service.pojo;

import java.io.Serializable;
import java.util.List;

import lombok.Data;

@Data
public class CaseServiceDetails implements Serializable {

	private long id;
	private String serviceName;
	private Integer count;
	private Long caseCount;
	private Integer userCount;
	private List<Long> userIds;
	private List<ServiceQuestion> serviceQuestionList;
	
}
