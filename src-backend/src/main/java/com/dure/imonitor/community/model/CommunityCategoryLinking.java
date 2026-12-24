package com.dure.imonitor.community.model;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.ToString;


@Data
@ToString
@Document(collection = "community_category")
public class CommunityCategoryLinking extends BaseDocument{

	@Transient
	public static final String SEQUENCE_NAME = "communitycategory_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;
	
	private String communityId;
	
	private Long categoryId;
	
	private String categoryName;
	
	private String categoryDescription;
		
	
	public CommunityCategoryLinking() {}


	public CommunityCategoryLinking(Long id, String communityId, Long categoryId, String categoryName,
			String categoryDescription) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.categoryId = categoryId;
		this.categoryName = categoryName;
		this.categoryDescription = categoryDescription;
	}
}