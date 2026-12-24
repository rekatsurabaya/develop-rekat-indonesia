package com.dure.imonitor.cases.pojo;

import java.util.List;

import com.dure.imonitor.cases.response.QuestionResponseData;

import lombok.Data;

@Data
public class FacilityCasesData {
	private Long caseId;
	private String caseRaisedDate;
	private String caseStatus;
	private String currentCaseStatusModificationDate;
	private String raisedBy;
	private String address;
	private Long userId;
	private List<QuestionResponseData> questionResponseDataList;
}
