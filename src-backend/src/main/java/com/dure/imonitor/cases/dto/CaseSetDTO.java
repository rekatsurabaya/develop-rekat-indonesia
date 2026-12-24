package com.dure.imonitor.cases.dto;

import java.util.List;

import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.core.dto.BaseDTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class CaseSetDTO extends BaseDTO{

	private long id;
	
	@NotNull
	private String communityId;
	
	@NotNull
	private Long userId;
	
	@NotNull
	private Long serviceId;
	
	private String serviceName;
	
	private Long languageId;
	
	private UserDetails userDetails;
	
	private CaseStatus caseStatus;
	
	private List<CaseStatus> caseHistory;
		
	private List<QuestionResponse> questionResponse;
	
	private Boolean caseReadByAdmin = Boolean.FALSE;

	
	
}
