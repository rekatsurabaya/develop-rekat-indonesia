package com.dure.imonitor.cases.response;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class GetCaseListForInboxResponse {
	
	private Map<String,Map<String,List<CaseListDetailsForService>>> serviceCaseList;
	private Map<String,Integer> caseStatusCount;

}
