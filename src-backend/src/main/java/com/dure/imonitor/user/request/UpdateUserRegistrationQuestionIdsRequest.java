package com.dure.imonitor.user.request;



import java.util.List;

import lombok.Data;

@Data
public class UpdateUserRegistrationQuestionIdsRequest {
	private String communityId;
	private List<Integer> updateQuestionIds;
	
	
}
