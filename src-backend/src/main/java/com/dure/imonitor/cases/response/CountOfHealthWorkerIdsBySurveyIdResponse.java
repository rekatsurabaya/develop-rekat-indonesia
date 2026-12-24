package com.dure.imonitor.cases.response;

import java.util.List;

import com.dure.imonitor.cases.pojo.CountOfHealthWorkerIdsBySurveyIdData;
import com.dure.imonitor.getinvolved.model.MasterSurvey;

import lombok.Data;

@Data
public class CountOfHealthWorkerIdsBySurveyIdResponse {
	List<CountOfHealthWorkerIdsBySurveyIdData> countOfHealthWorkerIdsBySurveyIdData;
	List<MasterSurvey> surveyList;
}
