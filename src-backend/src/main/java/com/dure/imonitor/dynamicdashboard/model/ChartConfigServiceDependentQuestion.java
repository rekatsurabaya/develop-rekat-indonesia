package com.dure.imonitor.dynamicdashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.dto.ChartConfigServiceDependentQuestionDTO;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "chart_config_service_dependent_question")
public class ChartConfigServiceDependentQuestion extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "chart_config_service_dependent_question_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@Indexed
	private Long chartConfigId;

	@Indexed
	private Long serviceId;

	@Indexed
	private Long languageId;

	@Indexed
	private Long questionId;

	@Indexed
	private Long dependentQuestionId;

	private String dependentQuestionName;

	private String optionSelectedId;

	private String optionSelectedName;

	private String colour;

	private Boolean isActive = Boolean.TRUE;

	public ChartConfigServiceDependentQuestionDTO getChartConfigServiceDependentQuestionDTO() {
		return new ChartConfigServiceDependentQuestionDTO(id, chartConfigId, serviceId, languageId, questionId,
				dependentQuestionId, dependentQuestionName, optionSelectedId, optionSelectedName, colour, isActive,
				createdDate, lastModifiedDate, createdBy, lastModifiedBy);
	}

}
