package com.dure.imonitor.cms.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cms.pojo.ContentType;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.Data;
import lombok.ToString;


@SuppressWarnings("serial")
@Data
@ToString
@Document(collection = "community_contentList")
public class CommunityContentList extends BaseDocument{

	@Transient
    public static final String SEQUENCE_NAME = "CommunityContentList_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	private String communityId;
	
	private List<ContentType> contentTypeList;

	public CommunityContentList(Long id, String communityId, List<ContentType> contentTypeList) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.contentTypeList = contentTypeList;
	}

	public CommunityContentList() {
	}
	
	
}
