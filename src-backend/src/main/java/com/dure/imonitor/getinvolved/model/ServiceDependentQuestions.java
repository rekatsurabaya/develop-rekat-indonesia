package com.dure.imonitor.getinvolved.model;

import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
@Document(collection = "service_dependent_questions")
public class ServiceDependentQuestions extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "service_dependent_questions_sequence";
	
    @Transient
    public static final String SERVICE_SUBQUESTIONS_ID_SEQUENCE_NAME = "service_subquestionsid_sequence";


	@Id
	@Indexed(unique = true)
	private Long id;
	
	@Indexed
	private Long languageId;

	@Indexed
	private Long questionId;
	
	@Indexed
	private Long subQuestionId;
	
	@Indexed
	private Long dependentSubQuestionId;
	
	private String title;

	private JSONArray selectedOption;

	private String question;

	private String type;

	private Map<String, String> optionMap;
	
	private Map<String , Boolean> hiddenOptions;
	
	private Map<String, String> optionLabelMap;
	
	private Boolean isMandatory = Boolean.FALSE;
	
	private Boolean isActive = Boolean.TRUE;
	
	private Long sequenceId;
	private String managingStatus = "Open";
	
	private String communityId;
	
	private String commonIdentifier;
	
	private List<String> imageTags;
	
	private List<String>audioURL;
	
	private String chartTitle;
	
	private String iconUrlMobile;
	
	private String colourCode;
	
	private Boolean isVisibleforApp = Boolean.TRUE;

	public ServiceDependentQuestions() {
		
	}
	
	
	

}
