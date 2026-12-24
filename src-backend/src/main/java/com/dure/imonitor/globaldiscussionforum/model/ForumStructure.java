package com.dure.imonitor.globaldiscussionforum.model;

import java.util.Date;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
@Document(collection = "forum_discussion")
public class ForumStructure extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "global_forum_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;

	@NotNull
	private String forumName;

	private String label;

	private Long languageId;

	private Boolean isactive;

	private String forumDescription;

	public ForumStructure(Long id, String communityId, String forumName, String label, Long languageId,
			Boolean isactive, String forumDescription, Date createdDate, Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.forumName = forumName;
		this.label = label;
		this.languageId = languageId;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.forumDescription = forumDescription;

	}

}
