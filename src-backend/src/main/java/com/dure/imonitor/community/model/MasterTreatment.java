package com.dure.imonitor.community.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@Document(collection = "master_treatment")
@AllArgsConstructor
public class MasterTreatment extends BaseDocument{

	@Transient
    public static final String SEQUENCE_NAME = "master_treatment_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	private String treatmentName;
	
	private String disease;

	private String treatmentPlan = Constants.DEFAULT_TREATMENT_PLAN;
	
	private Long numberOfDays;
	
	private List<TreatmentConfiguration> configurationList;
	
	private String cronExpression;

	private Boolean isLocked = Boolean.FALSE;
	
	private Boolean isactive = Boolean.TRUE;

}