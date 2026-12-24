package com.dure.imonitor.community.model;

import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.Indexed;

import com.dure.imonitor.core.dto.BaseDocument;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommunityCategoryQuestionResponse extends BaseDocument{

	@Transient
	public static final String SEQUENCE_NAME = "adherencequestions_response_sequence";


	@Id
	@Indexed(unique = true)
	private Long id;

	private Long userId;
	
	private String socialUID;
	
	private Long adherenceJobId;
	
	private String questionCategory;
	
	private String subType;
	
	private Long questionId;
	
	private String questionName;
	
	private Map<Integer, String> optionMap;

	private List<Object> response;
	
	private Long languageId;
	
	private String comments;
	
	private Boolean isactive;

	public CommunityCategoryQuestionResponse(Long id, Long userId, Long adherenceJobId, String questionCategory, String subType, Long questionId,
			String questionName, Map<Integer, String> optionMap, List<Object> response, Long languageId, String comments) {
		super();
		this.id = id;
		this.userId = userId;
		this.adherenceJobId = adherenceJobId;
		this.questionCategory = questionCategory;
		this.subType = subType;
		this.questionId = questionId;
		this.questionName = questionName;
		this.optionMap = optionMap;
		this.response = response;
		this.languageId = languageId;
		this.comments = comments;
	}
	
	
}
