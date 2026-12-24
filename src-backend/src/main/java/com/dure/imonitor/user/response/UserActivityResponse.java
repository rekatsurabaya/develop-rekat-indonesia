package com.dure.imonitor.user.response;

import java.util.Date;

import com.dure.imonitor.user.pojo.LocationDetails;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserActivityResponse {

	private String communityId;
	private Long userId;
	private String userName;
	private Date userLoggedIn;
	private Date userLoggedOut;
	private Date createdDate;
	private Double totalTime;
	private LocationDetails locationDetails;
	
}
