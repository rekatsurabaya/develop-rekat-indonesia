package com.dure.imonitor.getinvolved.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "master_survey_category")
public class MasterSurveyCategory extends BaseDocument {

    @Transient
    public static final String SEQUENCE_NAME = "master_survey_category_sequence";
    
    @Transient
    public static final String SURVEY_ID_SEQUENCE_NAME = "survey_category_id_sequence";

    @Id
    @Indexed(unique = true)
    private Long id;

    @NotBlank
    @Size(max = 20)
    @Indexed
    private String communityId;
    
    private Boolean isActive;
    
    private String surveyCategory;
    
    private String description;
    
    private String imageURL;
    
    public MasterSurveyCategory() {
    	
    }


	public MasterSurveyCategory(Long id, @NotBlank @Size(max = 20) String communityId, Boolean isActive,
			String surveyCategory, String description, String imageURL) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.isActive = isActive;
		this.surveyCategory = surveyCategory;
		this.description = description;
		this.imageURL = imageURL;
	}

	

}
