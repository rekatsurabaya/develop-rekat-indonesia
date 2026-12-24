package com.dure.imonitor.getinvolved.model;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONArray;

@Data

@NoArgsConstructor
@Document(collection = "survey_dependent_questions")
public class SurveyDependentQuestions extends BaseDocument {
	
	
	@Transient
	public static final String SEQUENCE_NAME = "survey_dependent_questions_sequence";
	

    @Transient
    public static final String SURVEY_SUBQUESTIONS_ID_SEQUENCE_NAME = "survey_subquestionsid_sequence";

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
	private Map<String, Boolean> hiddenOptions;
	private Map<String,Integer> optionWeightageMap; //recently added 
	
	private Boolean isMandatory = Boolean.FALSE;
	
	private Boolean isActive = Boolean.TRUE;
	
	private Long sequenceId;
	private String managingStatus = "Open";
	
	private String communityId;
	
	private String questionIndicator; //added for unaids for identifying the category(Availablity,Accesibility etc)
	private String commonIdentifier;
	private List<String> imageTags;
	private Set<String> terminateQues;
	private Boolean terminateQuesFlag=Boolean.FALSE;
	private Map<String,Map<Long,List<Long>>> dependentQuesMap;
	private Map<String,Map<Long,List<String>>> multipleSectionDependentKeys;
	
	private String chartTitle;
	private Map<String, String> getCounterOptionMap;
	
	
	private Map<String, String> timeFrameFilter;
	private Boolean isVisibleforApp = Boolean.TRUE;
	
	public SurveyDependentQuestions(Long id, Long languageId, Long questionId, Long subQuestionId,
			Long dependentSubQuestionId, String title, JSONArray selectedOption, String question, String type,
			Map<String, String> optionMap, Map<String , Boolean> hiddenOptions , Map<String,Integer> optionWeightageMap, Boolean isMandatory, Boolean isActive, Long sequenceId,
			String managingStatus, String communityId,String questionIndicator,String commonIdentifier,List<String> imageTags,Set<String> terminateQues,Boolean terminateQuesFlag,Map<String,Map<Long,List<Long>>> dependentQuesMap
			, Map<String,Map<Long,List<String>>> multipleSectionDependentKeys, String chartTitle , Boolean isVisibleforApp ) {
	
		this.id = id;
		this.languageId = languageId;
		this.questionId = questionId;
		this.subQuestionId = subQuestionId;
		this.dependentSubQuestionId = dependentSubQuestionId;
		this.title = title;
		this.selectedOption = selectedOption;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.hiddenOptions = hiddenOptions;
		this.optionWeightageMap=optionWeightageMap;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.managingStatus = managingStatus;
		this.communityId = communityId;
		this.questionIndicator=questionIndicator;
		this.commonIdentifier = commonIdentifier;
		this.imageTags=imageTags;
		this.terminateQues=terminateQues;
		this.terminateQuesFlag=terminateQuesFlag;
		this.dependentQuesMap=dependentQuesMap;
		this.multipleSectionDependentKeys = multipleSectionDependentKeys;
		this.chartTitle = chartTitle;
		this.isVisibleforApp = Boolean.TRUE;
	}
	
}
