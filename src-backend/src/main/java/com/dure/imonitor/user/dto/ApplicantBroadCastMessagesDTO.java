package com.dure.imonitor.user.dto;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.core.dto.BaseDTO;
import com.dure.imonitor.user.request.BroadcastUserList;

import lombok.Data;


@Data
public class ApplicantBroadCastMessagesDTO extends BaseDTO{
	
	private Long id;
	
	private String communityId;
	
	private Long userId;
	
	private String broadcastMessage;
	
	private List<BroadcastUserList> applicantList;
	
	private String socialType;
	
	public ApplicantBroadCastMessagesDTO(Long id, String communityId, Long userId, String broadcastMessage,
			List<BroadcastUserList> applicantList, String socialType, Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.userId = userId;
		this.broadcastMessage = broadcastMessage;
		this.applicantList = applicantList;
		this.socialType = socialType;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	
	

}
