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
@Document(collection = "whatsapp_user_registration")
public class FlatRegistrationQuestionUserWiseModel {
	
	
	@Id
	private String _id;
	
	List<FlatRegistrationQuestion> registrationQuestions;
	String communityId;
	Long languageId;
	String socialUID;
	Long userId;
	

}
