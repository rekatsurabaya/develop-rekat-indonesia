package com.dure.imonitor.user.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResponsePendingForumUserList {
	
	private Long userId;
	private String userName;
	private String userType;
	private String roleType;
	private String avtaar;

}
