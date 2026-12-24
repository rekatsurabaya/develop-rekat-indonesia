package com.dure.imonitor.user.request;

import java.util.List;

import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeDetails;

import lombok.Data;

@Data
public class OfflineServiceData {

	    private Long healthWorkerId;
	    
	    private String communityId;
	    
	    private Long languageId;
	    
	    private Long serviceId;
	    
	    private String offlineDate;
		
	    private Long userId;
	    
	    private String serviceName;
	    
	    private UserDetails userDetails;
	    
	    private List<QuestionResponse> questionResponse;
	    
	    private CaseStatus caseStatus;
	    
	    private NearmeCaseIdDetails nearmeCaseIdDetails;
	    
	    private NearmeDetails nearmeDetails;
	    
	    private String healthWorkerUserName;
	    
	    private String caseIdStatus;
	    
}
