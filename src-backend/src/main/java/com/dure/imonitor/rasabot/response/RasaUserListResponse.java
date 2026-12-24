package com.dure.imonitor.rasabot.response;

import com.dure.imonitor.user.pojo.Profile;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RasaUserListResponse {

	private String userId;
	private String userName;
	private Profile userProfile;
}
