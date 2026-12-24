package com.dure.imonitor.cases.pojo;

import java.io.Serializable;
import java.util.Date;

import com.dure.imonitor.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaseStatus implements Serializable{

	private Integer id;
	private String status;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	public Date createdDate;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	public Date lastModifiedDate;
	private Long caseResponderId;
	private String  caseResponderEmail;
	private String  caseResponderRoleType;
	private ResponseExtension caseStatusResponse;
	private Long escalateTo;
	private Long caseResponderRoleId;
	private String currentCaseLoc;
}
