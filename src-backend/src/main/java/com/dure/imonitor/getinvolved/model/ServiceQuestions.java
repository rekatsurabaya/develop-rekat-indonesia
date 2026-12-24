package com.dure.imonitor.getinvolved.model;

import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.getinvolved.dto.ServiceQuestionsDTO;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
@Document(collection = "service_questions")
public class ServiceQuestions extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "service_questions_sequence";
	
	@Transient
    public static final String SERVICE_QUESTIONS_ID_SEQUENCE_NAME = "service_questions_id_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;
	
	@Indexed
    private Long serviceQuestionId;

	@Indexed
	private Long languageId;

	@NotNull
	@Indexed
	private Long serviceId;
	
	private String title;
	private String description;
	private String question;
	private String type;
	private Map<String, String> optionMap;
	private Map<String , Boolean> hiddenOptions;
	private Map<String, String> optionLabelMap;
	private Boolean isMandatory = Boolean.FALSE;
	private Boolean isActive = Boolean.TRUE;
	private Long sequenceId;
	private JSONArray dependentQuestions;
	private JSONArray dependentOptions;
	private String managingStatus;
	private Long sectionId;
	private String commonIdentifier;
	private List<String> imageTags;
	private List<String>audioURL;
	private String chartTitle;
	private String iconUrlMobile;
	private String colourCode;
	private Boolean isVisibleforApp = Boolean.TRUE;

	
	private Map<String, String> isoCodeOptionMap;
	
	public ServiceQuestionsDTO getServiceQuestionsDTO() {
		return new ServiceQuestionsDTO(id, communityId, serviceId, serviceQuestionId, languageId, title, description,
				question, type, optionMap, hiddenOptions,optionLabelMap,isMandatory, isActive, sequenceId,dependentQuestions,dependentOptions,sectionId,commonIdentifier, createdDate,
				lastModifiedDate, createdBy, lastModifiedBy,imageTags,audioURL, chartTitle,iconUrlMobile,colourCode , isVisibleforApp);
	}
	
	

	public ServiceQuestions() {
		// TODO Auto-generated constructor stub
	}



	public ServiceQuestions(Long id, @NotBlank @Size(max = 20) String communityId, Long serviceQuestionId,
			Long languageId, @NotNull Long serviceId, String title, String description, String question, String type,
			Map<String, String> optionMap, Boolean isMandatory, Boolean isActive, Long sequenceId,List<String> imageTags,String iconUrlMobile,String colourCode) {
		this.id = id;
		this.communityId = communityId;
		this.serviceQuestionId = serviceQuestionId;
		this.languageId = languageId;
		this.serviceId = serviceId;
		this.title = title;
		this.description = description;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.imageTags=imageTags;
		this.iconUrlMobile=iconUrlMobile;
		this.colourCode=colourCode;
	}



	public ServiceQuestions(Long id, @NotBlank @Size(max = 20) String communityId, Long serviceQuestionId,
			Long languageId, @NotNull Long serviceId, String title, String description, String question, String type,
			Map<String, String> optionMap, Boolean isMandatory, Boolean isActive, Long sequenceId,
			JSONArray dependentQuestions, JSONArray dependentOptions,List<String> imageTags,String iconUrlMobile,String colourCode) {
		this.id = id;
		this.communityId = communityId;
		this.serviceQuestionId = serviceQuestionId;
		this.languageId = languageId;
		this.serviceId = serviceId;
		this.title = title;
		this.description = description;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.dependentQuestions = dependentQuestions;
		this.dependentOptions = dependentOptions;
		this.imageTags=imageTags;
		this.iconUrlMobile=iconUrlMobile;
		this.colourCode=colourCode;

		
	}
	
	public ServiceQuestions(Long id, @NotBlank @Size(max = 20) String communityId, Long serviceQuestionId,
			Long languageId, @NotNull Long serviceId, String title, String description, String question, String type,
			Map<String, String> optionMap, Map<String,Boolean> hiddenOptions, Map<String, String> optionLabelMap, Boolean isMandatory, Boolean isActive, Long sequenceId,
			JSONArray dependentQuestions, JSONArray dependentOptions,List<String> imageTags,List<String> audioURL , String chartTitle,String iconUrlMobile,String colourCode , Boolean isVisibleforApp) {
		this.id = id;
		this.communityId = communityId;
		this.serviceQuestionId = serviceQuestionId;
		this.languageId = languageId;
		this.serviceId = serviceId;
		this.title = title;
		this.description = description;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.hiddenOptions = hiddenOptions;
		this.optionLabelMap = optionLabelMap;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.dependentQuestions = dependentQuestions;
		this.dependentOptions = dependentOptions;
		this.imageTags=imageTags;
		this.audioURL = audioURL;
		this.chartTitle = chartTitle;
		this.iconUrlMobile=iconUrlMobile;
		this.colourCode=colourCode;
        this.isVisibleforApp =isVisibleforApp;
		
	}



	public ServiceQuestions(Long id, @NotBlank @Size(max = 20) String communityId, Long serviceQuestionId,
			Long languageId, @NotNull Long serviceId, String title, String description, String question, String type,
			Map<String, String> optionMap, Map<String , Boolean> hiddenOptions, Boolean isMandatory, Boolean isActive, Long sequenceId,List<String> imageTags,String iconUrlMobile,String colourCode, Boolean isVisibleforApp) {
		this.id = id;
		this.communityId = communityId;
		this.serviceQuestionId = serviceQuestionId;
		this.languageId = languageId;
		this.serviceId = serviceId;
		this.title = title;
		this.description = description;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.hiddenOptions = hiddenOptions;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.imageTags=imageTags;
		this.iconUrlMobile=iconUrlMobile;
		this.colourCode=colourCode;
		 this.isVisibleforApp =isVisibleforApp;
	}
	
	public ServiceQuestions(Long id, @NotBlank @Size(max = 20) String communityId, Long serviceQuestionId,
			Long languageId, @NotNull Long serviceId, String title, String description, String question, String type,
			Map<String, String> optionMap, Map<String , Boolean>  hiddenOptions, Boolean isMandatory, Boolean isActive, Long sequenceId,List<String> imageTags,String iconUrlMobile,String colourCode) {
		this.id = id;
		this.communityId = communityId;
		this.serviceQuestionId = serviceQuestionId;
		this.languageId = languageId;
		this.serviceId = serviceId;
		this.title = title;
		this.description = description;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.hiddenOptions = hiddenOptions;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.imageTags=imageTags;
		this.iconUrlMobile=iconUrlMobile;
		this.colourCode=colourCode;
	}
	
}
