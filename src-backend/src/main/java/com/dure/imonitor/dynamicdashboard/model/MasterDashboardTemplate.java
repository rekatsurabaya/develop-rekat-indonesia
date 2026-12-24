package com.dure.imonitor.dynamicdashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.dto.MasterDashboardTemplateDTO;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "master_dashboard_template")
public class MasterDashboardTemplate extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "master_dashboard_template_sequence";

	@Transient
	public static final String DASHBOARD_TEMPLATE_ID_SEQUENCE_NAME = "dashboard_template_id_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@Indexed
	private Long dashboardTemplateId;

	@Indexed
	private Long languageId;

	private String name;

	private String description;

	private String icon;

	private String contentAlignment;

	private Boolean isActive = Boolean.TRUE;

	public MasterDashboardTemplateDTO getMasterDashboardTemplateDTO() {
		return new MasterDashboardTemplateDTO(id, dashboardTemplateId, languageId, name, description, icon, contentAlignment, isActive,
				createdDate, lastModifiedDate, createdBy, lastModifiedBy);

	}

}
