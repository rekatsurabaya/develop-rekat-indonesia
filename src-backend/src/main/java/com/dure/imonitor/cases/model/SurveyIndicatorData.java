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
@Document(collection = "surveyIndicatorData")
public class SurveyIndicatorData extends BaseDocument{

	@Transient
    public static final String SEQUENCE_NAME = "surveyIndicatorData_sequence";
	
	@Id
	@Indexed(unique = true)
	private long id;
	
	
	@NotBlank
    @Size(max = 20)	
    @Indexed
	private String communityId;
	
	private List<SurveyIndicatorQuestionData> surveyIndicatorQuestionData;
	
	private Long surveyId;
	
	private String surveyName;
	
	private Long languageId;
	
	private Boolean isActive = Boolean.TRUE;
}

