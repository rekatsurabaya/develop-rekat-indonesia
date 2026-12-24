package com.dure.imonitor.cms.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cms.pojo.ChildContent;
import com.dure.imonitor.cms.pojo.Content;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@SuppressWarnings("serial")
@Data
@ToString
@Document(collection = "cms_data")
@AllArgsConstructor
@NoArgsConstructor
public class ContentData extends BaseDocument{

	@Transient
    public static final String SEQUENCE_NAME = "cmsdata_sequence";
	
	@Transient
    public static final String CONTENTID_SEQUENCE_NAME = "contentId_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;
	
	@Indexed
	private Long contentId;
	
	@Indexed
	private Long parentId;
	private String parentName;
	private String contentType;
	private String contentName;
	private List<Content> contentList;
	private List<ChildContent> child;
	private Boolean hasChild;
	@Indexed
	private Integer languageId;
	private String locale;
	private Boolean isactive = Boolean.TRUE;
	private Boolean socialEnable = Boolean.TRUE;
	private Boolean isPinData = Boolean.FALSE;
	private Boolean likeEnable = Boolean.TRUE;
	private Boolean commentEnable = Boolean.TRUE ;
	private Boolean enableAdminElearning = Boolean.FALSE;

	
	public ContentData(Long id, @NotBlank @Size(max = 20) String communityId, Long contentId, Long parentId,
			String parentName,String contentType, String contentName, List<Content> contentList, List<ChildContent> child,
			Boolean hasChild, Integer languageId,Boolean isPinData,Boolean socialEnable,Boolean likeEnable,Boolean commentEnable,Boolean enableAdminElearning) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.contentId = contentId;
		this.parentId = parentId;
		this.parentName = parentName;
		this.contentType = contentType;
		this.contentName = contentName;
		this.contentList = contentList;
		this.child = child;
		this.hasChild = hasChild;
		this.languageId = languageId;
		this.isPinData = isPinData;
		this.socialEnable = socialEnable;
		this.likeEnable = likeEnable;
		this.commentEnable = commentEnable;
		this.enableAdminElearning = enableAdminElearning;
		//this.locale = locale;
	}
	public ContentData(@NotBlank @Size(max = 20) String communityId, Long contentId, Long parentId, String contentName,
			List<Content> contentList,  Boolean hasChild,Integer languageId) {
		super();
		this.communityId = communityId;
		this.contentId = contentId;
		this.parentId = parentId;
		this.contentName = contentName;
		this.contentList = contentList;
		this.hasChild = hasChild;
		this.languageId = languageId;
	}
	
	
	
}