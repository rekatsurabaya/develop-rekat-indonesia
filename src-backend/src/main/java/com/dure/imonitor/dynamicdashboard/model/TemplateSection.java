package com.dure.imonitor.dynamicdashboard.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.dto.TemplateSectionDTO;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "template_section")
public class TemplateSection extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "template_section_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;
	
	@Indexed
	private String communityId;

	@Indexed
	private Long templateId;

	@Indexed
	private Long languageId;

	@Indexed
	private Long componentId;

	private String name;

	private String description;

	private String icon;

	private String contentAlignment;

	private List<Long> serviceIdList;

	private List<Long> surveyIdList;

	private List<Long> surveySectionIdList;

	private Long sequenceId;

	private Boolean isActive = Boolean.TRUE;

	public TemplateSectionDTO getTemplateSectionDTO() {
		return new TemplateSectionDTO(id, communityId, templateId, languageId, componentId, name, description, icon,
				contentAlignment, serviceIdList, surveyIdList, surveySectionIdList, sequenceId, isActive, createdDate,
				lastModifiedDate, createdBy, lastModifiedBy);
	}

}
