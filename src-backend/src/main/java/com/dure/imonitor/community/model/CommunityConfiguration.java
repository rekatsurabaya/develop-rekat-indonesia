package com.dure.imonitor.community.model;

import java.util.ArrayList;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.pojo.Page;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "community_configuration")
public class CommunityConfiguration extends BaseDocument {
	
	@Transient
	public static final String SEQUENCE_NAME = "community_configuration_sequence";
	
	
	@Id
	private Long id;
	
	private String communityId;
	
	private ArrayList<Page> pages;
	

}
