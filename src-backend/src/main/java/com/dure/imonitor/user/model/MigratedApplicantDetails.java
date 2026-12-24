package com.dure.imonitor.user.model;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.user.request.AddApplicantRequest;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@Document(collection = "migrated_applicantDetails")
@AllArgsConstructor
public class MigratedApplicantDetails extends BaseDocument{


	@Transient
    public static final String SEQUENCE_NAME = "Migrated_ApplicantDetails";

	private Long id;

	private Integer applicantId;
	
	private AddApplicantRequest applicantDetails;
	
	private Long generatedUserId;
	
	private String communityId;
}