package com.dure.imonitor.cms.response;

import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.core.index.Indexed;

import com.dure.imonitor.cms.pojo.Content;
import com.dure.imonitor.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class CmsPinnedDataResponse {

	private Long id;
	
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
	
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date createdDate;

	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date lastModifiedDate;

	private String createdBy;
	private String lastModifiedBy;
	
	private Long totalViews;
	private Long totalLikes;
	private long totalComments;
//	private Boolean likeEnable = Boolean.TRUE;
//	private Boolean commentEnable = Boolean.TRUE ;
	
	

	
}
