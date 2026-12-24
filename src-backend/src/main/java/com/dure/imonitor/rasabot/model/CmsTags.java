package com.dure.imonitor.rasabot.model;
import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Document(collection = "cms_tags")
public class CmsTags extends BaseDocument {
	@Transient
	public static final String SEQUENCE_NAME = "cms_tags_sequence";
	@Id
	private Long id;
	
	@NotNull
	private String communityId;
	
	private long contentId;
	
	private String contentName;
	
	private List<String> tags;
	
	private Integer languageId;

	private Boolean isactive;

	public CmsTags(Long id, @NotNull String communityId, long contentId, String contentName, List<String> tags,Integer languageId,
			Boolean isactive,Date createdDate,Date lastModifiedDate,String createdBy,String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.contentId = contentId;
		this.contentName = contentName;
		this.tags = tags;
		this.languageId = languageId;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
	
	public CmsTags(Long id, @NotNull String communityId, long contentId, String contentName, List<String> tags,Integer languageId,
			Boolean isactive,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.contentId = contentId;
		this.contentName = contentName;
		this.tags = tags;
		this.languageId = languageId;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	public CmsTags() {
		
	}
}
