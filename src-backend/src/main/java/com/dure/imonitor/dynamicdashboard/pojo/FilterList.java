package com.dure.imonitor.dynamicdashboard.pojo;

import java.util.List;

import com.dure.imonitor.cases.pojo.FormQuestionForFilter;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class FilterList {

	private JSONArray registrationBasedLocations;
	
	private JSONArray caseRaiseBasedLocations;
	
	private List<FormQuestionForFilter> questionList;

	private List<ServicesForFilter> serviceList;
	
}
