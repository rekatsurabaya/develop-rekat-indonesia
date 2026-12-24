package com.dure.imonitor.dynamicdashboard.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.dto.MasterChartDTO;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "master_chart")
public class MasterChart extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "master_chart_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	private String name;

	private Boolean isdualaxis;

	private List<String> axisDetails;

	private Boolean isActive = Boolean.TRUE;

	public MasterChartDTO getMasterChartDTO() {
		return new MasterChartDTO(id, name, isdualaxis, axisDetails, isActive, createdDate, lastModifiedDate, createdBy,
				lastModifiedBy);
	}

}
