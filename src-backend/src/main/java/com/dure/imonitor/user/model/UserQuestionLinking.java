package com.dure.imonitor.user.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Document(collection = "user_question_linking")
public class UserQuestionLinking extends BaseDocument {

	@Transient
    public static final String SEQUENCE_NAME = "user_question_linking_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	@NotNull
	private Long questionId;
	
	private String communityId;
	
	
	public UserQuestionLinking(Long id, Long questionId) {
		this.id = id;
		this.questionId = questionId;
	}
	
	public UserQuestionLinking() {
		
	}

}




