package com.dure.imonitor.dynamicdashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.dto.ChartConfigDTO;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "chart_config")
public class ChartConfig extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "chart_config_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;
	
	@Indexed
	private String communityId;

	@Indexed
	private Long templateSectionId;

	@Indexed
	private Long templateSubSectionId;

	@Indexed
	private Long languageId;

	private Long chartId;

	private Long operationsId;
	
	private Long componentId;

	private String name;

	private String description;

	private Long sequenceId;

	private Boolean isActive = Boolean.TRUE;

	public ChartConfigDTO getChartConfigDTO() {
		return new ChartConfigDTO(id, communityId, templateSectionId, templateSubSectionId, languageId, chartId, operationsId, componentId, name,
				description, sequenceId, isActive, createdDate, lastModifiedDate, createdBy, lastModifiedBy);
	}

}
