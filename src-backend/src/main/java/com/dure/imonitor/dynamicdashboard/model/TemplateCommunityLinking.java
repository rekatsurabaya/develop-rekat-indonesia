package com.dure.imonitor.dynamicdashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.dto.TemplateCommunityLinkingDTO;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "template_community_linking")
public class TemplateCommunityLinking extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "template_community_linking_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@Indexed
	private String communityId;

	@Indexed
	private Long templateId;

	@Indexed
	private Long languageId;

	private String name;

	private String description;

	private String icon;

	private String contentAlignment;

	private Long sequenceId;

	private Boolean isActive = Boolean.TRUE;

	public TemplateCommunityLinkingDTO getTemplateCommunityLinkingDTO() {
		return new TemplateCommunityLinkingDTO(id, communityId, templateId, languageId, name, description, icon,
				contentAlignment, sequenceId, isActive, createdDate, lastModifiedDate, createdBy, lastModifiedBy);

	}

}
