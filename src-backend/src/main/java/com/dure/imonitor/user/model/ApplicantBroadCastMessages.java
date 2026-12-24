package com.dure.imonitor.user.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.user.dto.ApplicantBroadCastMessagesDTO;
import com.dure.imonitor.user.request.BroadcastUserList;

import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Document (collection ="user_applicantBroadCastMessages")
public class ApplicantBroadCastMessages extends BaseDocument {
	
	@Transient
    public static final String SEQUENCE_NAME = "user_applicant_broadcast_messages_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	private String communityId;
	
	private Long userId;
	
	private String broadcastMessage;
	
	private List<BroadcastUserList> applicantList;
	
	private String socialType;
	
	public ApplicantBroadCastMessages(Long id, String communityId, Long userId, String broadcastMessage, List<BroadcastUserList> applicantList, String socialType,
			Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.userId = userId;
		this.broadcastMessage = broadcastMessage;
		this.applicantList = applicantList;
		this.socialType = socialType;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
}
	
	public ApplicantBroadCastMessagesDTO getApplicantBroadCastMessagesDTO() {
		return new ApplicantBroadCastMessagesDTO(id, communityId, userId, broadcastMessage, applicantList, socialType, createdDate, lastModifiedDate);
	}

}