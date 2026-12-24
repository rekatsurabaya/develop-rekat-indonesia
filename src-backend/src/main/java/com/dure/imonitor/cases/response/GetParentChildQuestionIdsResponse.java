package com.dure.imonitor.cases.response;

import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;

import com.dure.imonitor.cases.pojo.SurveyParentChildQuestionData;

import lombok.Data;

@Data
public class GetParentChildQuestionIdsResponse {
	private Map<Long,LinkedList<SurveyParentChildQuestionData>> questionIds = new LinkedHashMap<>();
	
	private Map<String,Map<Long,LinkedList<SurveyParentChildQuestionData>>> sectionWiseQuestionIds = new LinkedHashMap<>();
}
