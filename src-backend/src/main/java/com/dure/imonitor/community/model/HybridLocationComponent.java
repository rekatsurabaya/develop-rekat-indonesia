package com.dure.imonitor.community.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.community.pojo.ComponentData;
import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Document(collection = "hybridLocationComponent")
public class HybridLocationComponent extends BaseDocument {
	@Transient
    public static final String SEQUENCE_NAME = "hybridLocationComponent_sequence";
	@Id
	private Long id;
	private String communityId;
	private String hybridLocationComponentName;
	private FilterCriteriaBasedOnLocations locationFilters;
	private UserRegistrationQuestionOptionData userRegistrationQuestionOptionData;
	private List<ComponentData> componentData;
	private Boolean isActive = Boolean.TRUE;
	
	public HybridLocationComponent(Long id, String communityId, String hybridLocationComponentName,
			FilterCriteriaBasedOnLocations locationFilters,
			UserRegistrationQuestionOptionData userRegistrationQuestionOptionData, List<ComponentData> componentData,
			Boolean isActive,Date createdDate,Date lastModifiedDate ) {
		this.id = id;
		this.communityId = communityId;
		this.hybridLocationComponentName = hybridLocationComponentName;
		this.locationFilters = locationFilters;
		this.userRegistrationQuestionOptionData = userRegistrationQuestionOptionData;
		this.componentData = componentData;
		this.isActive = isActive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	
}
