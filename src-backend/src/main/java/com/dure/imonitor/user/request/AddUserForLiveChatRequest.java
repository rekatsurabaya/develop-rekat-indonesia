package com.dure.imonitor.user.request;

import java.util.List;

import com.atlassian.util.concurrent.NotNull;
import com.dure.imonitor.user.pojo.LiveUserDetails;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AddUserForLiveChatRequest {
	
	@NotNull
	private String communityId;
	
	private Long id;
	
	private List<LiveUserDetails> usersList;

}
