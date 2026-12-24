package com.dure.imonitor.dynamicdashboard.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaseStatusSpecificCount {


	private Long caseStatusId;
	
	private String caseStatus;
	
	private Long count;
}
