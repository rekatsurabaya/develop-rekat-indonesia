package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class UpdateCaseSetForServiceRequest {
	private long id;
	private Boolean isRead;
	private Boolean caseReadByAdmin;

}
