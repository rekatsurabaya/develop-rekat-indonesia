package com.dure.imonitor.cases.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.dto.AnalyticCaseSetServiceQuestionAnswersDTO;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponseAnalysis;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "analytic_caseset_service_quesresponse")
public class AnalyticCaseSetServiceQuestionAnswers {

	@Transient
	public static final String SEQUENCE_NAME = "analytic_caseset_service_quesresponse_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;
	private Long userId;
	private String communityId;
	private Long caseId;
	private Long languageId;
	private String userName;
	private String nickName;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date createdDate;
	private Long serviceId;
	private String serviceName;
	private String caseStatus;	
	private List<QuestionResponseAnalysis> questionResponseAnalysis;
	private Boolean isActive = Boolean.TRUE;
	private String channelType;
	private List<CommunityCaseCategory> caseCategory;
	private LocationDetails locationDetails;
	private List<CaseStatus> caseHistory;
	private List<CommunityCaseSupport> caseReport;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date lastModifiedDate;
	private String township;
	private Long healthWorkerId;
	public AnalyticCaseSetServiceQuestionAnswersDTO getAnalyticCaseSetServiceQuestionAnswersDTO() {
		return new AnalyticCaseSetServiceQuestionAnswersDTO(id,userId,communityId,caseId,languageId,userName,nickName,createdDate,serviceId,serviceName,caseStatus,questionResponseAnalysis,channelType, caseCategory,
				locationDetails, caseHistory,caseReport,lastModifiedDate,township,healthWorkerId);
	}
	
}
