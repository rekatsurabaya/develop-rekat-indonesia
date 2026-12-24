package com.dure.imonitor.cases.response;

import java.util.HashMap;

import lombok.Data;

@Data
public class GetSurveyQuestionsDataGenderWiseResponse {
	
	private HashMap<String,HashMap<String,Integer>> data;

}
