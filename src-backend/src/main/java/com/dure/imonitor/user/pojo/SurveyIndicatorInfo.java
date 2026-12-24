package com.dure.imonitor.user.pojo;

import lombok.Data;

@Data
public class SurveyIndicatorInfo {
	private Integer countOfSurveys;
	private Integer countOfSurveysOfLastWeek;
	private Integer countOfSurveysOfLastMonth;
	private Integer countOfAppRegister;
	private Integer countOfWhatsappRegister;
}
