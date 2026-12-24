package com.dure.imonitor.cases.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "analytic_caseset_survey")
public class AnalyticCaseSetSurvey extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "analytic_caseset_survey_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;

	@Indexed
	private Long languageId;

	@Indexed
	private Long surveyId;

	private String surveyName;

	@Indexed
	private Long submissionTypeId;

	private String submissionType;

	private Long totalCount;
	
	private Boolean isActive = Boolean.TRUE;

}
