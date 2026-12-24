package com.dure.imonitor.cases.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CaseSetServiceCaseStatus {

	private Long caseStatusId;
	private String caseStatus;
	private Long count;
	
	public CaseSetServiceCaseStatus() {
		
	}
	
	

}
