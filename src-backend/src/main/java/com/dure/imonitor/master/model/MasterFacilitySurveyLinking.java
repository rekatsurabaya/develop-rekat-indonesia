package com.dure.imonitor.master.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.master.pojo.NearmeWiseIndicator;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "master_facility_linking")
public class MasterFacilitySurveyLinking {

	@Transient
	public static final String SEQUENCE_NAME = "mapping_sequence";

	@Id
	@Indexed(unique = true)
	private long id;

	@NotBlank
	@Size(max = 20)
	@Indexed

	@NotNull
	private String communityId;

	private String code;
	
	@NotNull
	private String cohortName;
	
	private List<Long> surveyId;
	
	private List<NearmeWiseIndicator> nearmeCaseCount;
	
	//Map<String, Map<String,Long>> indicatorCountFacilityWise;
	
	private Boolean isActive;
	
	
	
	

	



	
}
