package com.dure.imonitor.cases.model;

import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.dto.CaseSetForServiceDTO;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeDetails;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.LocationDetails;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;


@Data
@ToString
@Document(collection = "caseset_service")
public class CaseSetForService extends BaseDocument{


	@Transient
    public static final String SEQUENCE_NAME = "casesetservice_sequence";
	
	@Id
	@Indexed(unique = true)
	private long id;
	
	
	@NotBlank
    @Size(max = 20)	
    @Indexed
	private String communityId;
	
	@NotBlank
    @Size(max = 20)
	@Indexed
	private Long userId;
	
	private String socialUID;
		
	private CommunicationDetails communicationDetails;
	
	@NotNull
	private Long serviceId;
			
	private String serviceName; 
	
	private Long languageId;
	
	private UserDetails userDetails;
	
	private CaseStatus caseStatus;
	
	private List<CaseStatus> caseHistory;
	
	private List<QuestionResponse> questionResponse;
	
	private List<CommunityCaseCategory> caseCategory;
	
	private List<CommunityCaseSupport> caseReport;
	
	private LocationDetails locationDetails;
	
	private LocationDetails userRegLocationDetails;
	
	private String caseIdStatus;
	
	private Boolean caseReadByAdmin = Boolean.FALSE;
	
	private Date offlineDate;
	
	public Boolean isActive = Boolean.TRUE;
	private Boolean isAboutToFinish = Boolean.FALSE;
	private String startTime;
	private String serviceFrom;
	private String endTime;
	private int questionIndex;
	private String serviceType;
	private String fromNumber;
	private String serviceStatus;
	private String managingStatus = "Open";
	private NearmeCaseIdDetails nearmeCaseIdDetails;
	private NearmeDetails nearmeDetails;
	private Long healthWorkerId;
	private String healthWorkerUsername;
	private String serviceInfo;
	private Boolean communityService = Boolean.FALSE;
	private Boolean isRead=Boolean.FALSE;
	private String dataSourceId;
	private String postValidateStatus;
	
	private Boolean isIndexUser = null;
	private Long indexUserId = null;
	private String currentAppVersion;
	private String feedbackType;

	/** Immutable Project IDs matched at submission / migration time */
	private List<Long> projectIds;

	public CaseSetForService(long id, @NotBlank @Size(max = 20) String communityId, @NotBlank @Size(max = 20) Long userId,CommunicationDetails communicationDetails,
			@NotNull Long serviceId,String serviceName, Long languageId, UserDetails userDetails, CaseStatus caseStatus,
			List<QuestionResponse> questionResponse, Date offlineDate) {
		this.id = id;
		this.communityId = communityId;
		this.userId = userId;
		this.communicationDetails = communicationDetails;
		this.serviceId = serviceId;
		this.serviceName = serviceName;
		this.languageId = languageId;
		this.userDetails = userDetails;
		this.caseStatus = caseStatus;
		this.questionResponse = questionResponse;
		this.offlineDate = offlineDate;
	//	this.isRead=isRead;
		
	}



	public CaseSetForService(long id, @NotBlank @Size(max = 20) String communityId,
			@NotBlank @Size(max = 20) Long userId, CommunicationDetails communicationDetails, @NotNull Long serviceId,
			String serviceName, Long languageId, UserDetails userDetails, CaseStatus caseStatus,
			List<CaseStatus> caseHistory, List<QuestionResponse> questionResponse,List<CommunityCaseSupport> caseReport,Boolean caseReadByAdmin,String createdBy,Date createdDate) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.userId = userId;
		this.communicationDetails = communicationDetails;
		this.serviceId = serviceId;
		this.serviceName = serviceName;
		this.languageId = languageId;
		this.userDetails = userDetails;
		this.caseStatus = caseStatus;
		this.caseHistory = caseHistory;
		this.questionResponse = questionResponse;
		this.caseReport = caseReport;
		this.caseReadByAdmin = caseReadByAdmin;
		this.createdBy = createdBy;
		this.createdDate = createdDate;
		//this.isRead=isRead;
	}

	public CaseSetForService() {}
	
	
	public CaseSetForServiceDTO getCaseSetForServiceDTO() {
		return new CaseSetForServiceDTO(id, communityId, userId, communicationDetails, serviceId,
				serviceName, languageId, userDetails, caseStatus, caseHistory, questionResponse,
				locationDetails, caseReadByAdmin,
				((Objects.nonNull(offlineDate)) ? CommonUtils.getDateString(offlineDate) : null), createdDate,
				lastModifiedDate, createdBy, lastModifiedBy, communicationDetails!=null?communicationDetails.getChannel():null, caseCategory,caseReport,nearmeCaseIdDetails,nearmeDetails,
						healthWorkerId,healthWorkerUsername,serviceInfo,communityService);
	}
	
	
	public CaseSetForService(long id, @NotBlank @Size(max = 20) String communityId,
			@NotBlank @Size(max = 20) Long userId, CommunicationDetails communicationDetails, @NotNull Long serviceId,
			String serviceName, Long languageId, UserDetails userDetails, CaseStatus caseStatus,
			List<CaseStatus> caseHistory, List<QuestionResponse> questionResponse,List<CommunityCaseSupport> caseReport,Boolean caseReadByAdmin,String createdBy,Date createdDate,
			NearmeCaseIdDetails nearmeCaseIdDetails,NearmeDetails nearmeDetails,Long healthWorkerId,String healthWorkerUsername,String feedbackType ) {
		this.id = id;
		this.communityId = communityId;
		this.userId = userId;
		this.communicationDetails = communicationDetails;
		this.serviceId = serviceId;
		this.serviceName = serviceName;
		this.languageId = languageId;
		this.userDetails = userDetails;
		this.caseStatus = caseStatus;
		this.caseHistory = caseHistory;
		this.questionResponse = questionResponse;
		this.caseReport = caseReport;
		this.caseReadByAdmin = caseReadByAdmin;
		this.createdBy = createdBy;
		this.createdDate = createdDate;
		//this.isRead=isRead;
		this.nearmeCaseIdDetails = nearmeCaseIdDetails;
		this.nearmeDetails = nearmeDetails;
		this.healthWorkerId = healthWorkerId;
		this.healthWorkerUsername = healthWorkerUsername;
		this.feedbackType = feedbackType;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		if (!super.equals(o)) return false;
		CaseSetForService that = (CaseSetForService) o;
		return id == that.id && Objects.equals(communityId, that.communityId) && Objects.equals(userId, that.userId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(super.hashCode(), id, communityId, userId);
	}
}
