package com.dure.imonitor.dynamicdashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.dto.ChartConfigServiceDTO;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "chart_config_service")
public class ChartConfigService extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "chart_config_service_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@Indexed
	private Long chartConfigId;

	@Indexed
	private String communityId;

	@Indexed
	private Long serviceId;

	@Indexed
	private Long languageId;

	private String serviceName;

	private Integer caseStatusId;

	private String caseStatus;

	private String colour;

	private Boolean isActive = Boolean.TRUE;

	public ChartConfigServiceDTO getChartConfigServiceDTO() {
		return new ChartConfigServiceDTO(id, chartConfigId, communityId, serviceId, languageId, serviceName,
				caseStatusId, caseStatus, colour, isActive, createdDate, lastModifiedDate, createdBy, lastModifiedBy);
	}

}
