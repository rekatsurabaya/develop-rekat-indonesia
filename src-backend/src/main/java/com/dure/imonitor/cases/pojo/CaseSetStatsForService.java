package com.dure.imonitor.cases.pojo;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CaseSetStatsForService {
	
	private Long serviceId;
	private String serviceName;
	List<CaseSetServiceCaseStatus> caseStatusDetails;
	private Long totalCount;

}
