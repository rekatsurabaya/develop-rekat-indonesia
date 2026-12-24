package com.dure.imonitor.community.request;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.community.pojo.RemainderQuestionnaire;

import lombok.Data;

@Data
public class UpdateAutomatedRemainderWithQuestionnaireRequest {
	private Long id;
	private String communityId;
	private String remainderType;
	private String remainderDescription;
	private List<String> timezone;
	private String time;
	private Date fromDate;
	private Date toDate;
	private RemainderQuestionnaire remainderQuestionnaire;
	private Long languageId;
	private Boolean isActive = Boolean.TRUE;
}
