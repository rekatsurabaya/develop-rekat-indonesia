package com.dure.imonitor.getinvolved.model;

import java.util.HashMap;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Document(collection="survey_score_details")
@Data
@AllArgsConstructor
public class SurveyScoreDetails extends BaseDocument{

	
	  @Transient
	  public static final String SURVEY_SEQUENCE_NAME = "survey_weightage_legends_sequence";

	    @Id
	    @Indexed(unique = true)
	    private Long id;

	    @NotBlank
	    @Size(max = 20)
	    @Indexed
	    private String communityId;
	    
	    @Indexed
	    private Long caseSetSurveyId;
	    
	    @Indexed
	    private Long userId;
	    
	    @Indexed
	    private Long surveyId;
	    
	    @Indexed
	    private Long sectionId;
	    
	    
	    private Long languageId;
	    
	    private Map<String,Integer> scoreDetails=new HashMap<String,Integer>();
	
	
	
}
