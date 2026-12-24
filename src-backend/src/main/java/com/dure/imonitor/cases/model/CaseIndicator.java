package com.dure.imonitor.cases.model;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class CaseIndicator {
	private Long serviceId;
	

	private List<Map<Long,List<CaseQuestionIndicator>>> questionIndicator;
}
