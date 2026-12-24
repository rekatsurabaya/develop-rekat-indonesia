package com.dure.imonitor.dynamicdashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.dto.ChartConfigSurveySectionQuestionDTO;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "chart_config_survey_section_question")
public class ChartConfigSurveySectionQuestion extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "chart_config_survey_section_question_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@Indexed
	private Long chartConfigId;

	@Indexed
	private Long surveyId;
	
	@Indexed
	private Long sectionId;

	@Indexed
	private Long languageId;
	
	@Indexed
	private Long questionId;

	private String questionName;

	private String optionSelectedId;

	private String optionSelectedName;

	private String colour;

	private Boolean isActive = Boolean.TRUE;

	public ChartConfigSurveySectionQuestionDTO getChartConfigSurveySectionQuestionDTO() {
		return new ChartConfigSurveySectionQuestionDTO(id, chartConfigId, surveyId, sectionId, languageId, questionId, questionName, optionSelectedId, optionSelectedName, colour, isActive, createdDate, lastModifiedDate, createdBy,
				lastModifiedBy);
	}

}
