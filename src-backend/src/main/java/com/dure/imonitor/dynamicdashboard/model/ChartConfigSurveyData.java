package com.dure.imonitor.dynamicdashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.dto.ChartConfigSurveyDataDTO;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "chart_config_survey_data")
public class ChartConfigSurveyData extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "chart_config_survey_data_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@Indexed
	private Long chartConfigSurveyId;

	@Indexed
	private String communityId;

	@Indexed
	private Long surveyId;

	@Indexed
	private Long languageId;

	private String surveyName;
	
	private Long submissionTypeId;
	
	private String submissionType;

	private Long count;

	private Boolean isActive = Boolean.TRUE;

	public ChartConfigSurveyDataDTO getChartConfigSurveyDataDTO() {
		return new ChartConfigSurveyDataDTO(id, chartConfigSurveyId, communityId, surveyId, languageId,
				surveyName, submissionTypeId, submissionType, count, isActive, createdDate, lastModifiedDate, createdBy, lastModifiedBy);
	}

}
