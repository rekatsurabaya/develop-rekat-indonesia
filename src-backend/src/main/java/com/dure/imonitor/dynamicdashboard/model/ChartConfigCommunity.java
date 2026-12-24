package com.dure.imonitor.dynamicdashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.dto.ChartConfigCommunityDTO;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "chart_config_community")
public class ChartConfigCommunity extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "chart_config_community_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@Indexed
	private Long chartConfigId;

	@Indexed
	private String communityId;

	@Indexed
	private Long languageId;

	private Long componentId;
	
	private Integer caseStatusId;

	private String caseStatus;
	
	private Long submissionTypeId;
	
	private String submissionType;

	private String colour;

	private Boolean isActive = Boolean.TRUE;

	public ChartConfigCommunityDTO getChartConfigCommunityDTO() {
		return new ChartConfigCommunityDTO(id, chartConfigId, communityId, languageId, componentId, 
				caseStatusId, caseStatus, submissionTypeId, submissionType, colour, isActive, createdDate, lastModifiedDate, createdBy, lastModifiedBy);
	}

}
