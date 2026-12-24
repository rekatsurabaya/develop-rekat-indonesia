package com.dure.imonitor.project.response;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class ProjectScopeSummaryResponse {

	private List<Long> projectIds = new ArrayList<>();
	private List<String> stateNames = new ArrayList<>();
	private Integer serviceCount;
	private Integer surveyCount;
	private String overlapNote;
}
