package com.dure.imonitor.cases.model;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.request.AddCaseForServiceRequest;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@Document(collection = "migrated_caseSetServiceDetails")
@AllArgsConstructor
public class MigratedCaseSetServiceDetails extends BaseDocument{

	@Transient
    public static final String SEQUENCE_NAME = "Migrated_CaseSetServiceDetails_sequence";

	private Long id;

	private Integer caseId;
	
	private AddCaseForServiceRequest addCaseForServiceRequest;
	
	private Long generatedCaseId;
	
	private String communityId;
}