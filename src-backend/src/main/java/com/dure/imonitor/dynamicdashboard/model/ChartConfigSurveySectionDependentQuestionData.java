package com.dure.imonitor.dynamicdashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.dto.ChartConfigSurveySectionDependentQuestionDataDTO;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "chart_config_survey_section_dependent_question_data")
public class ChartConfigSurveySectionDependentQuestionData extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "chart_config_survey_section_dependent_question_data_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@Indexed
	private Long chartConfigDependentQuestionId;

	@Indexed
	private Long surveyId;

	@Indexed
	private Long sectionId;

	@Indexed
	private Long languageId;

	@Indexed
	private Long questionId;

	@Indexed
	private Long dependentQuestionId;

	private String optionSelectedId;

	private String optionSelectedName;

	private Long count;

	private Boolean isActive = Boolean.TRUE;

	public ChartConfigSurveySectionDependentQuestionDataDTO getChartConfigSurveySectionDependentQuestionDataDTO() {
		return new ChartConfigSurveySectionDependentQuestionDataDTO(id, chartConfigDependentQuestionId, surveyId,
				sectionId, languageId, questionId, dependentQuestionId, optionSelectedId, optionSelectedName, count,
				isActive, createdDate, lastModifiedDate, createdBy, lastModifiedBy);
	}

}
