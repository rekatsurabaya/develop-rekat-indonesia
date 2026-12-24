package com.dure.imonitor.cases.response;

import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetCaseListForMapResponse {

	private Long userId;
	private String userName;
	private Long caseId;
	private Long serviceId;
	private String serviceName;
	private Date createdDate;
	private List<Double> coordinates ;
	private String caseStatus;
	private Long languageId;
	private Date updatedDate;

}
