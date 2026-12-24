package com.dure.imonitor.rasabot.response;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponseAnalysis;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class CaseListDetailsForServiceRasaBot {
	
	private Long caseId;
	private String status;
	private Long serviceId;
	private String serviceName;
	private String userName;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date createdDate;
	//private String fcmId;
	private String channel;
	//private String snatchbotuser;
	private Boolean caseReadByAdmin;
// 	private List<Double> coordinates ;
	private Long languageId;
	private String caseStatusResponse;
	private CaseStatus caseStatus;
	private List<CaseStatus> caseHistory;
	private List<QuestionResponseAnalysis> questionResponseList;
	private CommunicationDetails communicationDetails;
}
