package com.dure.imonitor.cms.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cms.pojo.Content;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Document(collection = "cms_pinned_data")
@NoArgsConstructor
public class CmsPinnedData extends BaseDocument{

	@Transient
    public static final String SEQUENCE_NAME = "cms_pinned_data_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;
	
	@Indexed
	private Long contentId;
	
	private String contentName;
	
	private Integer languageId;
	
	private Boolean isPin;
	
	private List<Content> contentList;
	private Boolean hasChild;
	private Long parentId;
	private Boolean isActive = Boolean.TRUE;
	
	private String parentName;
	
	private Boolean likeEnable = Boolean.TRUE;
    private Boolean commentEnable = Boolean.TRUE;

	public CmsPinnedData(Long id, @NotBlank @Size(max = 20) String communityId, Long contentId, String contentName,
			Integer languageId, Boolean isPin,List<Content> contentList,Boolean hasChild, Long parentId,Boolean isActive ,String parentName,Boolean likeEnable ,Boolean commentEnable,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.contentId = contentId;
		this.contentName = contentName;
		this.languageId = languageId;
		this.isPin = isPin;
		this.contentList = contentList;
		this.hasChild = hasChild;
		this.parentId = parentId;
		this.isActive= isActive;
		this.parentName = parentName;
		this.likeEnable = likeEnable;
		this.commentEnable = commentEnable;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	

	
}
