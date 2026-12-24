package com.dure.imonitor.getinvolved.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.getinvolved.dto.SurveySectionDTO;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "survey_section")
public class SurveySection extends BaseDocument {

    @Transient
    public static final String SEQUENCE_NAME = "survey_section_sequence";
    
    @Transient
    public static final String SURVEY_SECTION_ID_SEQUENCE_NAME = "survey_section_id_sequence";

    @Id
    @Indexed(unique = true)
    private Long id;

    @NotBlank
    @Size(max = 20)
    @Indexed
    private String communityId;
    
    @Indexed
    private Long sectionId;
    
    @Indexed
    private Long languageId;
    
    @Indexed
    private Long surveyId;
    
    private String name;
    
    private String description;
    
    private Boolean isActive = Boolean.TRUE;
    
    private Long sequenceId;
    private String managingStatus = "Open";
    
	private Boolean sectionScoreFlag=Boolean.FALSE;
    
    public SurveySectionDTO getSurveySectionDTO() {
        return new SurveySectionDTO(id, communityId, sectionId, languageId, surveyId, name, description, isActive, sequenceId,sectionScoreFlag,createdDate, lastModifiedDate, createdBy, lastModifiedBy);
    }

	

	
    
    

}
