package com.dure.imonitor.dynamicdashboard.pojo;

import java.util.List;

import lombok.Data;

@Data
public class SurveyDetails {

	private Long surveyId;
	private Long languageId;
	private List<SectionDetails> sectionDetailsList;
}
