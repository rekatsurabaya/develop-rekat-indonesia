package com.dure.imonitor.opendashboard.response;

import java.util.Map;

import lombok.Data;

@Data
public class GetCasesCountByStatusResponse {

	private Map<String,Long> caseStatusCount;
}
