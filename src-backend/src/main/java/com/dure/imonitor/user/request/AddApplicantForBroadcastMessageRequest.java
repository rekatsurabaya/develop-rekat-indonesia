package com.dure.imonitor.user.request;

import java.util.List;

import lombok.Data;

@Data
public class AddApplicantForBroadcastMessageRequest {
	
	private String communityId;
	private Long userId;
	private String broadCastMessage;
	private List<BroadcastUserList> applicantsList;
	private String socialType;

}
