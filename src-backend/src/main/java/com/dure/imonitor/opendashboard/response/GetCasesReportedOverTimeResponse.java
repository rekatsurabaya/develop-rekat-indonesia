package com.dure.imonitor.opendashboard.response;

import java.util.Map;

import lombok.Data;

@Data
public class GetCasesReportedOverTimeResponse {
	private Map<String,Long> casesReportedOverTime;
}
