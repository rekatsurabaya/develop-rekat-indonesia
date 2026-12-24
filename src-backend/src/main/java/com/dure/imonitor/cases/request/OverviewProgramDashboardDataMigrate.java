package com.dure.imonitor.cases.request;

import com.dure.imonitor.cases.pojo.UserRegistrationQuestions;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class OverviewProgramDashboardDataMigrate {
	private UserRegistrationQuestions userRegistrationQuestions;
	private JSONArray caseServiceDetailsList;
	
}
