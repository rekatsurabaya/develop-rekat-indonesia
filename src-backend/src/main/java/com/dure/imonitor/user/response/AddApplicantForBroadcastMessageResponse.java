package com.dure.imonitor.user.response;

import java.util.List;

import com.dure.imonitor.user.request.BroadcastUserList;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AddApplicantForBroadcastMessageResponse {

	private Long id;
	
	private String communityId;
	
	private Long userId;
	
	private String broadcastMessage;

	private List<BroadcastUserList> applicantList;
	
}
