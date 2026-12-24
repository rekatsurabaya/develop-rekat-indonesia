package com.dure.imonitor.cases.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.user.pojo.CommunicationDetails;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "aicase_transferDetails")
public class AICaseRaisedTransferDetails {

	@Transient
    public static final String SEQUENCE_NAME = "aicase_transferDetails_sequence";
	
	@Id
	@Indexed(unique = true)
	private long id;
	
	private Long caseId;
	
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
	
	private List<QuestionResponse> questionResponse;

	
	private Date offlineDate;

	public AICaseRaisedTransferDetails(long id, Long caseId, @NotBlank @Size(max = 20) String communityId,
			@NotBlank @Size(max = 20) Long userId, String socialUID, CommunicationDetails communicationDetails,
			@NotNull Long serviceId, String serviceName, Long languageId, List<QuestionResponse> questionResponse,
		 Date offlineDate) {
		super();
		this.id = id;
		this.caseId = caseId;
		this.communityId = communityId;
		this.userId = userId;
		this.socialUID = socialUID;
		this.communicationDetails = communicationDetails;
		this.serviceId = serviceId;
		this.serviceName = serviceName;
		this.languageId = languageId;
		this.questionResponse = questionResponse;
		this.offlineDate = offlineDate;
	}

	public AICaseRaisedTransferDetails() {
	}

}
