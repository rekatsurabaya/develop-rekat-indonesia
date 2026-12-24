package com.dure.imonitor.globaldiscussionforum.model;

import java.util.Date;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
@Document(collection = "forum_tag")
public class TagStructure extends BaseDocument {
	@Transient
	public static final String SEQUENCE_NAME = "cms_tags_sequence";
	@Id
	private Long id;

	@NotNull
	private String communityId;

	private String title;

	public TagStructure(Long id, String communityId, String title, Date createdDate, Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.title = title;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
}
