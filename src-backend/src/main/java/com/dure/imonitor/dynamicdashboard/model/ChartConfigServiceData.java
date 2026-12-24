package com.dure.imonitor.dynamicdashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.dto.ChartConfigServiceDataDTO;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "chart_config_service_data")
public class ChartConfigServiceData extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "chart_config_service_data_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@Indexed
	private Long chartConfigServiceId;

	@Indexed
	private String communityId;

	@Indexed
	private Long serviceId;

	@Indexed
	private Long languageId;

	private String serviceName;

	private Integer caseStatusId;

	private String caseStatus;

	private Long count;

	private Boolean isActive = Boolean.TRUE;

	public ChartConfigServiceDataDTO getChartConfigServiceDataDTO() {
		return new ChartConfigServiceDataDTO(id, chartConfigServiceId, communityId, serviceId, languageId, serviceName,
				caseStatusId, caseStatus, count, isActive, createdDate, lastModifiedDate, createdBy, lastModifiedBy);
	}

}
