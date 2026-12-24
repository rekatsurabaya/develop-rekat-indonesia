package com.dure.imonitor.cases.pojo;

import java.util.LinkedHashMap;
import java.util.LinkedList;

import lombok.Data;

@Data
public class ServiceQuestionResponseData {

	private Long serviceId;
	private Long userId;
	private String createdDate;
	private String serviceName;
	private String channelType;
	private LinkedList<LinkedHashMap<Long,LinkedList<String>>> serviceResponses;
	private Long healthWorkerId;
}
