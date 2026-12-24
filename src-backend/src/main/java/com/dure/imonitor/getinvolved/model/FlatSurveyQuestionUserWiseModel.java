package com.dure.imonitor.getinvolved.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "whatsapp_user_survey")
public class FlatSurveyQuestionUserWiseModel {
	
	
	@Id
	private String _id;
	
	List<FlatSurveyQuestions> surveyQuestions;
	String communityId;
	Long languageId;
	String socialUID;
	Long surveyId;
	Long sectionId;
	Long userId;
	String surveyName;
	
	

}
