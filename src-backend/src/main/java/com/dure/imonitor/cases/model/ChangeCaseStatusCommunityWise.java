package com.dure.imonitor.cases.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "changeCaseStatusCommunityWise")
public class ChangeCaseStatusCommunityWise {
	@Id
	private String id;
	private Long userId;
	private String caseStatus;
}
