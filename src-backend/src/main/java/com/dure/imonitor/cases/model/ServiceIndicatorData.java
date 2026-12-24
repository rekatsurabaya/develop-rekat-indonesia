package com.dure.imonitor.cases.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "serviceIndicatorData")
public class ServiceIndicatorData extends BaseDocument{

	@Transient
    public static final String SEQUENCE_NAME = "serviceIndicatorData_sequence";
	
	@Id
	@Indexed(unique = true)
	private long id;
	
	
	@NotBlank
    @Size(max = 20)	
    @Indexed
	private String communityId;
	
	private List<ServiceIndicatorQuestionData> serviceIndicatorQuestionData;
	
	private Long serviceId;
	
	private String serviceName;
	
	private Long languageId;
	
	private Boolean isActive = Boolean.TRUE;
}
