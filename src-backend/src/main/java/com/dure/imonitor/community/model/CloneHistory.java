package com.dure.imonitor.community.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "community_cloneHistory")
public class CloneHistory extends BaseDocument{


	@Transient
    public static final String SEQUENCE_NAME = "cloneHistory_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	private String communityId;
	private List<String> contentType;
	private String targetCommunityId;
	private Integer defaultLanguageId;
	private Integer targetLanguageId;
	private List<Long> serviceIdList;
	private List<Long> surveyIdList;
	private Boolean contentMgmt;
	private Boolean nearme;
	private Boolean services;
	private Boolean survey;
	private Boolean avtaar;
	private Boolean forumGroup;
	public CloneHistory(Long id, String communityId, List<String> contentType, String targetCommunityId,
			Integer defaultLanguageId, Integer targetLanguageId, List<Long> serviceIdList, List<Long> surveyIdList,
			Boolean contentMgmt, Boolean nearme, Boolean services, Boolean survey, Boolean avtaar, Boolean forumGroup,Date createdDate) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.contentType = contentType;
		this.targetCommunityId = targetCommunityId;
		this.defaultLanguageId = defaultLanguageId;
		this.targetLanguageId = targetLanguageId;
		this.serviceIdList = serviceIdList;
		this.surveyIdList = surveyIdList;
		this.contentMgmt = contentMgmt;
		this.nearme = nearme;
		this.services = services;
		this.survey = survey;
		this.avtaar = avtaar;
		this.forumGroup = forumGroup;
		this.createdDate = createdDate;
	}
	

	
}

