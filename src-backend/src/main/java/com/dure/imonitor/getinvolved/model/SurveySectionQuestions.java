package com.dure.imonitor.getinvolved.model;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.getinvolved.dto.SurveySectionQuestionsDTO;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
@Document(collection = "survey_section_questions")
@AllArgsConstructor
@CompoundIndex(def = "{'communityId': 1, 'languageId': 1}")
public class SurveySectionQuestions extends BaseDocument {

    @Transient
    public static final String SEQUENCE_NAME = "survey_section_questions_sequence";
    
    @Transient
    public static final String SURVEY_SECTION_QUESTIONS_ID_SEQUENCE_NAME = "survey_section_questions_id_sequence";

    @Id
    @Indexed(unique = true)
    private Long id;

    @NotBlank
    @Size(max = 20)
    @Indexed
    private String communityId;
    
    @Indexed
    private Long surveySectionQuestionId;
    
    @Indexed
    private Long languageId;

    @NotNull
    @Indexed
    private Long surveyId;
    
    @Indexed
    private Long sectionId;
  
    private String title;
	private String description;
	private String question;
	private String type;
	private Map<String, String> optionMap;
	private Map<String, Boolean> hiddenOptions;
	private Map<String,Integer> optionWeightageMap;
	
	private Boolean isMandatory = Boolean.FALSE;
	private Boolean isActive = Boolean.TRUE;
	private Long sequenceId;
	private JSONArray dependentQuestion;
	private JSONArray dependentOption;
	private String managingStatus = "Open";
	private String questionIndicator; //added for unaids for identifying the category(Availablity,Accesibility etc)
	private Boolean allTypeDataFlag = Boolean.FALSE;
	private String commonIdentifier;
	private List<String> imageTags;
	private Set<String> terminateQues;
	private Boolean terminateQuesFlag=Boolean.FALSE;
	private Map<String,Map<Long,List<Long>>> dependentQuesMap;
    private Map<String,Map<Long,List<String>>> multipleSectionDependentKeys;
    private Map<String, String> genericMap;
    private String chartTitle;
    
    private Map<String ,Map<String, String>> getCounterOptionMap;
    
    private Map<String, String> timeFrameFilter;
    
    private Boolean isVisibleforApp = Boolean.TRUE;

    public SurveySectionQuestionsDTO getSurveySectionQuestionsDTO() {
        return new SurveySectionQuestionsDTO(id, communityId, surveySectionQuestionId, languageId,
        		surveyId, sectionId,  title, description, question, type, optionMap,hiddenOptions, optionWeightageMap,isMandatory,
        		isActive, sequenceId, createdDate, lastModifiedDate, createdBy, lastModifiedBy,questionIndicator,commonIdentifier,imageTags,terminateQues,terminateQuesFlag,dependentQuesMap,multipleSectionDependentKeys,surveySectionQuestionId+"_"+"Parent",chartTitle ,  isVisibleforApp);
    }

	public SurveySectionQuestions() {
		// TODO Auto-generated constructor stub
	}

	public SurveySectionQuestions(Long id, @NotBlank @Size(max = 20) String communityId, Long surveySectionQuestionId,
			Long languageId, @NotNull Long surveyId, Long sectionId, String title, String description, String question,
			String type, Map<String, String> optionMap, Boolean isMandatory, Boolean isActive, Long sequenceId,
			JSONArray dependentQuestion, JSONArray dependentOption) {
		this.id = id;
		this.communityId = communityId;
		this.surveySectionQuestionId = surveySectionQuestionId;
		this.languageId = languageId;
		this.surveyId = surveyId;
		this.sectionId = sectionId;
		this.title = title;
		this.description = description;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.dependentQuestion = dependentQuestion;
		this.dependentOption = dependentOption;
	}

	public SurveySectionQuestions(Long id, @NotBlank @Size(max = 20) String communityId, Long surveySectionQuestionId,
			Long languageId, @NotNull Long surveyId, Long sectionId, String title, String description, String question,
			String type, Map<String, String> optionMap,Map<String,Integer> optionWeightageMap, Boolean isMandatory, Boolean isActive, Long sequenceId,
			JSONArray dependentQuestion, JSONArray dependentOption) {
		this.id = id;
		this.communityId = communityId;
		this.surveySectionQuestionId = surveySectionQuestionId;
		this.languageId = languageId;
		this.surveyId = surveyId;
		this.sectionId = sectionId;
		this.title = title;
		this.description = description;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.optionWeightageMap=optionWeightageMap;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.dependentQuestion = dependentQuestion;
		this.dependentOption = dependentOption;
	}

	
	public SurveySectionQuestions(Long id, @NotBlank @Size(max = 20) String communityId, Long surveySectionQuestionId,
			Long languageId, @NotNull Long surveyId, Long sectionId, String title, String description, String question,
			String type, Map<String, String> optionMap, Map<String , Boolean> hiddenOptions , Boolean isMandatory, Boolean isActive, Long sequenceId) {
		this.id = id;
		this.communityId = communityId;
		this.surveySectionQuestionId = surveySectionQuestionId;
		this.languageId = languageId;
		this.surveyId = surveyId;
		this.sectionId = sectionId;
		this.title = title;
		this.description = description;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.hiddenOptions = hiddenOptions;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
	}

	public SurveySectionQuestions(Long id, @NotBlank @Size(max = 20) String communityId, Long surveySectionQuestionId,
			Long languageId, @NotNull Long surveyId, Long sectionId, String title, String description, String question,
			String type, Map<String, String> optionMap, Map<String,Integer> optionWeightageMap, Boolean isMandatory,
			Boolean isActive, Long sequenceId,String questionIndicator) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.surveySectionQuestionId = surveySectionQuestionId;
		this.languageId = languageId;
		this.surveyId = surveyId;
		this.sectionId = sectionId;
		this.title = title;
		this.description = description;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.optionWeightageMap = optionWeightageMap;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.questionIndicator=questionIndicator;
	}

	
	public SurveySectionQuestions(Long id, @NotBlank @Size(max = 20) String communityId, Long surveySectionQuestionId,
			Long languageId, @NotNull Long surveyId, Long sectionId, String title, String description, String question,
			String type, Map<String, String> optionMap, Map<String, Boolean> hiddenOptions, Map<String,Integer> optionWeightageMap, Boolean isMandatory,
			Boolean isActive, Long sequenceId,String questionIndicator , Boolean isVisibleforApp) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.surveySectionQuestionId = surveySectionQuestionId;
		this.languageId = languageId;
		this.surveyId = surveyId;
		this.sectionId = sectionId;
		this.title = title;
		this.description = description;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.hiddenOptions = hiddenOptions;
		this.optionWeightageMap = optionWeightageMap;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.questionIndicator=questionIndicator;
		this.isVisibleforApp = isVisibleforApp;
	}

	

	public SurveySectionQuestions(Long id, @NotBlank @Size(max = 20) String communityId, Long surveySectionQuestionId,
			Long languageId, @NotNull Long surveyId, Long sectionId, String title, String description, String question,
			String type, Map<String, String> optionMap, Map<String, Boolean> hiddenOptions ,Map<String,Integer> optionWeightageMap, Boolean isMandatory, Boolean isActive, Long sequenceId,
			JSONArray dependentQuestion, JSONArray dependentOption , Boolean isVisibleforApp) {
		this.id = id;
		this.communityId = communityId;
		this.surveySectionQuestionId = surveySectionQuestionId;
		this.languageId = languageId;
		this.surveyId = surveyId;
		this.sectionId = sectionId;
		this.title = title;
		this.description = description;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.hiddenOptions = hiddenOptions;
		this.optionWeightageMap=optionWeightageMap;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.dependentQuestion = dependentQuestion;
		this.dependentOption = dependentOption;
		this.isVisibleforApp = isVisibleforApp;
		
	}
	

//	public boolean getAllTypeDataFlag() {
//		return getAllTypeDataFlag();
//	}

	
	
	
	
	

	
}
