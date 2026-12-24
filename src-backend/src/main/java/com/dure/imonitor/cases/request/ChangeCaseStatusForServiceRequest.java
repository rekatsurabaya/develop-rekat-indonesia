package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.cases.model.CommunityCaseCategory;
import com.dure.imonitor.cases.pojo.CaseStatus;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChangeCaseStatusForServiceRequest {

	@NotNull
	private long caseSetId;
	
	@NotNull
	private CaseStatus caseStatus;
	
	private String communityId;

	private Integer previousCaseStatusId;
	
	private List<CommunityCaseCategory> communityCaseCategoryList;
	
	private String notificationMessage;
	
	private String postValidateStatus ;
	
	
}
