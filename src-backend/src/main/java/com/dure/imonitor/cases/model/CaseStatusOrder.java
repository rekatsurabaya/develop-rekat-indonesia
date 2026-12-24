package com.dure.imonitor.cases.model;

import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "caseStatus_Order")
public class CaseStatusOrder {

	private Long id;
	private String label;
}
