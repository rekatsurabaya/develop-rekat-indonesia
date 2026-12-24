package com.dure.imonitor.community.request;

import java.util.HashMap;
import java.util.Map;

import com.dure.imonitor.community.pojo.CasesCounts;

import lombok.Data;

@Data
public class GetServiceMetaDataResponse {
	
//	 private long activeUsersCount;
//	 private Map<String, Long> CasesCount;
//	 private Map<String, Long> openCasesCount;
//	 private Map<String, Long> resolvedCasesCount;
	
	 private long activeUserCount;
	 
	 private Map<String, CasesCounts> serviceCasesCount = new HashMap<>();

}
