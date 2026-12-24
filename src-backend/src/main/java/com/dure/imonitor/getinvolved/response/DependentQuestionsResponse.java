package com.dure.imonitor.getinvolved.response;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.dure.imonitor.cms.pojo.QuestionValidations;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DependentQuestionsResponse {

	private Long id;
	private Long questionId;
	private Long languageId;
	private Long subQuestionId;
	private Long dependentQuestionId;
	private String title;
	private JSONArray selectedOption;
	private String question;
	private String name;
	private String type;
	private Map<String, String> optionMap;
	private Map<String , Boolean> hiddenOptions;
	private Map<String,Integer> optionWeightageMap;//recently added
	private Map<String, String> optionLabelMap;
    private Boolean isValidation = Boolean.FALSE;
	private List<QuestionValidations> validations;
	private Boolean isMandatory;
	private List<DependentQuestionsResponse> dependentQuestionsList;
	private Long sequenceId;
	private Boolean isActive;
	private String questionIndicator;
	private Long serviceId;
	private String commonIdentifier;
	private List<String> imageTags;
	private Set<String> terminateQues;
	private Boolean terminateQuesFlag = Boolean.FALSE;
	private Map<String,Map<Long,List<Long>>> dependentQuesMap;
	private Map<String,Map<Long,List<String>>> multipleSectionDependentKeys;
	private String questionIdentifier;
	private List<String> audioURL;
	private String iconUrlMobile;
	private String colourCode;
	private Boolean isVisibleforApp  = Boolean.TRUE;

	
	public DependentQuestionsResponse(Long id, Long questionId, Long languageId, Long subQuestionId,
			Long dependentQuestionId, String title, JSONArray selectedOption, String question, String type,
			Map<String, String> optionMap,Map<String, Integer> optionWeightageMap ,Boolean isMandatory,
			List<DependentQuestionsResponse> dependentQuestionsList,Long sequenceId,Boolean isActive,String questionIndicator,
			String commonIdentifier,List<String> imageTags,Set<String> terminateQues,Boolean terminateQuesFlag,	Map<String,Map<Long,List<Long>>> dependentQuesMap,
			Map<String,Map<Long,List<String>>> multipleSectionDependentKeys,String questionIdentifier, List<String> audioURL,String iconUrlMobile,String colourCodes) {
		super();
		this.id = id;
		this.questionId = questionId;
		this.languageId = languageId;
		this.subQuestionId = subQuestionId;
		this.dependentQuestionId = dependentQuestionId;
		this.title = title;
		this.selectedOption = selectedOption;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.optionWeightageMap = optionWeightageMap;
		this.isMandatory = isMandatory;
		this.dependentQuestionsList = dependentQuestionsList;
		this.sequenceId = sequenceId;
		this.isActive = isActive;
		this.questionIndicator=questionIndicator;
		this.commonIdentifier = commonIdentifier;
		this.imageTags=imageTags;
		this.terminateQues=terminateQues;
		this.terminateQuesFlag=terminateQuesFlag;
		this.dependentQuesMap=dependentQuesMap;
		this.multipleSectionDependentKeys = multipleSectionDependentKeys;
		this.questionIdentifier=questionIdentifier;
		this.audioURL = audioURL;
		this.iconUrlMobile = iconUrlMobile;
		this.colourCode = colourCode;
	}
	
	public DependentQuestionsResponse(Long id, Long questionId, Long languageId, Long subQuestionId,
			Long dependentQuestionId, String title, JSONArray selectedOption, String question, String type,
			Map<String, String> optionMap,Map<String, String> optionLabelMap,Map<String, Integer> optionWeightageMap, Boolean isMandatory,
			List<DependentQuestionsResponse> dependentQuestionsList,Long sequenceId,Boolean isActive,List<String> imageTags,Set<String> terminateQues,Boolean terminateQuesFlag,Map<String,Map<Long,List<Long>>> dependentQuesMap,
			Map<String,Map<Long,List<String>>> multipleSectionDependentKeys, String questionIdentifier,List<String> audioURL,String iconUrlMobile,String colourCode) {
		super();
		this.id = id;
		this.questionId = questionId;
		this.languageId = languageId;
		this.subQuestionId = subQuestionId;
		this.dependentQuestionId = dependentQuestionId;
		this.title = title;
		this.selectedOption = selectedOption;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.optionWeightageMap = optionWeightageMap;
		this.optionLabelMap = optionLabelMap;
		this.isMandatory = isMandatory;
		this.dependentQuestionsList = dependentQuestionsList;
		this.sequenceId = sequenceId;
		this.isActive = isActive;
		this.imageTags=imageTags;
		this.terminateQues=terminateQues;
		this.terminateQuesFlag=terminateQuesFlag;
		this.dependentQuesMap=dependentQuesMap;
		this.multipleSectionDependentKeys= multipleSectionDependentKeys; 
		this.questionIdentifier=questionIdentifier;
		this.audioURL = audioURL;
		this.iconUrlMobile = iconUrlMobile;
		this.colourCode = colourCode;
	}
	
	
	
	public DependentQuestionsResponse(Long id, Long questionId, Long languageId, Long subQuestionId,
			Long dependentQuestionId, String title, JSONArray selectedOption, String question, String type,
			Map<String, String> optionMap, Map<String , Boolean> hiddenOptions, Map<String, Integer> optionWeightageMap ,Boolean isMandatory,
			List<DependentQuestionsResponse> dependentQuestionsList,Long sequenceId,Boolean isActive,String questionIndicator,
			String commonIdentifier,List<String> imageTags,Set<String> terminateQues,Boolean terminateQuesFlag,	Map<String,Map<Long,List<Long>>> dependentQuesMap,
			Map<String,Map<Long,List<String>>> multipleSectionDependentKeys,String questionIdentifier, List<String> audioURL,String iconUrlMobile,String colourCodes , Boolean isVisibleforApp) {
		super();
		this.id = id;
		this.questionId = questionId;
		this.languageId = languageId;
		this.subQuestionId = subQuestionId;
		this.dependentQuestionId = dependentQuestionId;
		this.title = title;
		this.selectedOption = selectedOption;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.hiddenOptions = hiddenOptions;
		this.optionWeightageMap = optionWeightageMap;
		this.isMandatory = isMandatory;
		this.dependentQuestionsList = dependentQuestionsList;
		this.sequenceId = sequenceId;
		this.isActive = isActive;
		this.questionIndicator=questionIndicator;
		this.commonIdentifier = commonIdentifier;
		this.imageTags=imageTags;
		this.terminateQues=terminateQues;
		this.terminateQuesFlag=terminateQuesFlag;
		this.dependentQuesMap=dependentQuesMap;
		this.multipleSectionDependentKeys = multipleSectionDependentKeys;
		this.questionIdentifier=questionIdentifier;
		this.audioURL = audioURL;
		this.iconUrlMobile = iconUrlMobile;
		this.colourCode = colourCode;
		this.isVisibleforApp = isVisibleforApp;
	}
	

	/*
	 * public DependentQuestionsResponse(Long id, Long questionId, Long languageId,
	 * Long subQuestionId, Long dependentQuestionId, String title, JSONArray
	 * selectedOption, String question, String type, Map<String, String>
	 * optionMap,Map<String, String> optionLabelMap, Boolean
	 * isMandatory,List<DependentQuestionsResponse> dependentQuestionsList, Long
	 * sequenceId, Boolean isActive) { super(); this.id = id; this.questionId =
	 * questionId; this.languageId = languageId; this.subQuestionId = subQuestionId;
	 * this.dependentQuestionId = dependentQuestionId; this.title = title;
	 * this.selectedOption = selectedOption; this.question = question; this.type =
	 * type; this.optionMap = optionMap; this.optionMap=optionLabelMap;
	 * this.isMandatory = isMandatory;
	 * this.dependentQuestionsList=dependentQuestionsList; this.sequenceId =
	 * sequenceId; this.isActive = isActive; }
	 */

	

	
	
	
}
