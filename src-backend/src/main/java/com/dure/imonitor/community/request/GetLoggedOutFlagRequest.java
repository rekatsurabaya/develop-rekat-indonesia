package com.dure.imonitor.community.request;

import java.util.Date;

import lombok.Data;

@Data
public class GetLoggedOutFlagRequest {
	private String communityId;
	private Long userId;
	private String userName;
	private Date userLoggedIn;
	private Date userLoggedOut;
	private Date createdDate;
	

}
