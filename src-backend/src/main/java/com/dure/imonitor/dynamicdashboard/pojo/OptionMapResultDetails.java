package com.dure.imonitor.dynamicdashboard.pojo;

import lombok.Data;

@Data
public class OptionMapResultDetails {

	private String communityId;
	private Long serviceId;
	private Long surveyId;
	private Long sectionId;
	private Long questionId;
	private String questionName;
	private Long dependentQuestionId;
	private String dependentQuestionName;
	private Long languageId;
	private String id;
	private String name;
	private String colour;
	private Long count;
	private Boolean isService;
	private Boolean isDependentQuestion;
}
