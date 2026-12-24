package com.dure.imonitor.getinvolved.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Document(collection = "service_questionlinking")
public class ServiceQuestionsLinking {

    @Transient
    public static final String SEQUENCE_NAME = "service_questionlinking_sequence";
 
    @Id
    @Indexed(unique = true)
    private Long id;
	
    private String communityId;
    
    private Long serviceId;
    
    private Long questionId;
    
    private Long targetServiceId;
    
    private Long targetQuestionId;
    
    private List<String> targetOptionId;
    
    private Long targetSubQuestionId;
    
    private List<String> targetSubQuestionOptionId;
    
    private Boolean isactive = Boolean.TRUE;

	public ServiceQuestionsLinking(Long id, String communityId, Long serviceId, Long questionId, Long targetServiceId,
			Long targetQuestionId, List<String> targetOptionId, Long targetSubQuestionId, List<String> targetSubQuestionOptionId,
			Boolean isactive) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.serviceId = serviceId;
		this.questionId = questionId;
		this.targetServiceId = targetServiceId;
		this.targetQuestionId = targetQuestionId;
		this.targetOptionId = targetOptionId;
		this.targetSubQuestionId = targetSubQuestionId;
		this.targetSubQuestionOptionId = targetSubQuestionOptionId;
		this.isactive = isactive;
	}
    
}
