package com.dure.imonitor.cases.response;

import java.util.LinkedList;
import java.util.Map;

import com.dure.imonitor.cases.pojo.ServiceParentChildQuestionData;

import lombok.Data;

@Data
public class GetServiceQuestionsForAllLangugageResponse {
	private Map<Long,LinkedList<ServiceParentChildQuestionData>> questionIds;
}
