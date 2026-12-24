package com.dure.imonitor.cases.model;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.getinvolved.pojo.ServiceQuestionIndicatorData;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "userserviceindicatordata")
public class UserServiceIndicatorData{

	@Transient
    public static final String SEQUENCE_NAME = "user_serviceindicatordata_sequence";
	
	@Id
	@Indexed(unique = true)
	private long id;
	
	private Long userId;
	
	@NotBlank
    @Size(max = 20)	
    @Indexed
	private String communityId;
	
	private Map<Long,Map<Long,LinkedList<ServiceQuestionIndicatorData>>> serviceIdIndicator;
	
	private List<Long> caseSetIds;
	
	private List<RegistrationData> registrationData;
	
	private Boolean isActive;
}
