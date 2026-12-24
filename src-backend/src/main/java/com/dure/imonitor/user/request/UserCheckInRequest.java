package com.dure.imonitor.user.request;

import java.util.Date;

import lombok.Data;

@Data
public class UserCheckInRequest {

	private String communityId;
	private Long userId;
	private String userName;
	private Date createdDate;
	private String checkinAddress;
	

}
