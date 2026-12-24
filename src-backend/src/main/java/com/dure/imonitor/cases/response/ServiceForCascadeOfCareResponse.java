package com.dure.imonitor.cases.response;

import java.util.LinkedList;
import java.util.Map;

import com.dure.imonitor.cases.pojo.ServiceParentChildQuestionData;
import com.dure.imonitor.cases.pojo.ServiceQuestionResponseData;

import lombok.Data;

@Data
public class ServiceForCascadeOfCareResponse {
	private Map<Long,LinkedList<ServiceParentChildQuestionData>> questionIds;
	private LinkedList<ServiceQuestionResponseData> serviceQuestionResponseData;
	private Integer serviceQuestionResponseDataSize;
}
