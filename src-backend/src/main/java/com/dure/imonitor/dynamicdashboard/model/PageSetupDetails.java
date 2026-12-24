package com.dure.imonitor.dynamicdashboard.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.pojo.FilterCriteria;
import com.dure.imonitor.dynamicdashboard.pojo.HeaderParameters;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "pagesetup_details")
public class PageSetupDetails extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "pagesetup_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;
	
	private String communityId;
	
	private Long componentId;
	
	private String componentName;
	
	private FilterCriteria filterCriteria;
	
	private List<HeaderParameters> headerParameters;
	
	private Boolean isActive = Boolean.TRUE;
	

	public PageSetupDetails() {
	}

}
