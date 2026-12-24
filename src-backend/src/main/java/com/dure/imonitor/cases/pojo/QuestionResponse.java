package com.dure.imonitor.cases.pojo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class QuestionResponse {

	private Long id;
	private String title;
	private String description;
	private String question;
	private String type;
	private Map<String, String> optionMap = new HashMap<String,String>();
	private Map<String,Integer> optionWeightageMap=new HashMap<String,Integer>(); //recently added for weightage functionality
	private Response response;
	private ResponseExtension responseExtension = new ResponseExtension();
	private List<QuestionResponse> dependentQuestionResponse = new ArrayList<QuestionResponse>();
	private List<String> selectedOption = new ArrayList<String>();
	private Long surveySectionQuestionId;
	private Long referenceSurveySectionQuestionId;   /// to merge dependent question inside of surveySectionQuestionId in bot api (take a survey)
	private Long referenceSurveySectionSubQuestionId;   /// to merge dependent question inside of surveySectionQuestionId in bot api (take a survey)
    private Long referenceSurveySectionDependentSubQuestionId;   /// to merge dependent question inside of surveySectionQuestionId in bot api (take a survey)
    private Long serviceQuestionId;
	private Long referenceServiceQuestionId;   /// to merge dependent question inside of surveySectionQuestionId in bot api (take a survey)
	private Long referenceServiceSubQuestionId;   /// to merge dependent question inside of surveySectionQuestionId in bot api (take a survey)
    private Long referenceServiceDependentSubQuestionId;   /// to merge dependent question inside of surveySectionQuestionId in bot api (take a survey)
    private Boolean dependentQuestionFlag = Boolean.FALSE;
    private String questionIndicator; //added for unaids for identifying the category(Availablity,Accesibility etc)
	private Boolean isMandatory;
	private Map<String,Map<Long,List<String>>> multipleSectionDependentKeys;
}