package com.dure.imonitor.cases.response;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.dure.imonitor.cases.pojo.SurveyParentChildQuestionData;
import com.dure.imonitor.cases.pojo.SurveyQuestionResponseData;
import com.mongodb.BasicDBObject;

import lombok.Data;

@Data
public class SurveyAnalyticsDataResponse {

	private Map<Long,LinkedList<SurveyParentChildQuestionData>> questionIds;
	private LinkedList<SurveyQuestionResponseData> surveyQuestionResponseData;
	private Long surveyQuestionResponseDataSize;
	private SurveyQuestionOptionCount surveyQuestionOptionCount;
	private BasicDBObject questionOptionObject;
	private Map<Long,List<SurveyQuestionResponseData>> surveyQuestionResponseMapData=new TreeMap<>(Comparator.reverseOrder());
}
