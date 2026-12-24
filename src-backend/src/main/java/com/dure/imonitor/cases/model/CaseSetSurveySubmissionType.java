package com.dure.imonitor.cases.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "caseset_survey_submission_type")
public class CaseSetSurveySubmissionType extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "caseset_survey_submission_type_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	private String name;

}
