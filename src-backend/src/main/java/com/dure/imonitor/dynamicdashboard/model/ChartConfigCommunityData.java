package com.dure.imonitor.dynamicdashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.dto.ChartConfigCommunityDataDTO;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "chart_config_community_data")
public class ChartConfigCommunityData extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "chart_config_community_data_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@Indexed
	private Long chartConfigCommunityId;

	@Indexed
	private String communityId;

	@Indexed
	private Long languageId;

	private Long componentId;
	
	private Integer caseStatusId;

	private String caseStatus;
	
	private Long submissionTypeId;
	
	private String submissionType;

	private Long count;

	private Boolean isActive = Boolean.TRUE;

	public ChartConfigCommunityDataDTO getChartConfigCommunityDataDTO() {
		return new ChartConfigCommunityDataDTO(id, chartConfigCommunityId, communityId, languageId, componentId,
				caseStatusId, caseStatus, submissionTypeId, submissionType, count, isActive, createdDate,
				lastModifiedDate, createdBy, lastModifiedBy);
	}

}
