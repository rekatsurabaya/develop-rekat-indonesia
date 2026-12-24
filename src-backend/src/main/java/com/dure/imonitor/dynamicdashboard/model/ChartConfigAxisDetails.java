package com.dure.imonitor.dynamicdashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.dto.ChartConfigAxisDetailsDTO;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "chart_config_axis_details")
public class ChartConfigAxisDetails extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "chart_config_axis_details_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@Indexed
	private Long chartConfigId;

	private String name;

	private String label;

	private String colour;

	private Boolean isActive = Boolean.TRUE;

	public ChartConfigAxisDetailsDTO getChartConfigAxisDetailsDTO() {
		return new ChartConfigAxisDetailsDTO(id, chartConfigId, name, label, colour, isActive, createdDate,
				lastModifiedDate, createdBy, lastModifiedBy);
	}

}
