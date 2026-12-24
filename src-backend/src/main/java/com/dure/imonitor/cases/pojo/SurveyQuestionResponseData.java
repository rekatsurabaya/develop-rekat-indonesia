package com.dure.imonitor.cases.pojo;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedList;

import lombok.Data;

@Data
public class SurveyQuestionResponseData {
	private Long id;
	private Long surveyId;
	private Long surveyRefId;
	private Long userId;
	private Date createdDate;
	private String surveyName;
	private String channelType;
	private LinkedList<LinkedHashMap<Long,LinkedList<String>>> surveyResponses;
	private Long healthWorkerId;
	private String healthWorkerUserName;
	private String userName;
	private Long sectionId;
	private LinkedList<LinkedList<LinkedHashMap<Long,LinkedList<String>>>> multipleSurveySectionResponses;
	private ResponseExtension responseExtension = new ResponseExtension();
	//UNAIDS specific
	//private Boolean isEditted;
	//private Date editTimestamp;
	
}
