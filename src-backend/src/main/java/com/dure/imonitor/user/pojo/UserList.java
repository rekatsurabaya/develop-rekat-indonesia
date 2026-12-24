package com.dure.imonitor.user.pojo;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserList {

	private Long userId;
	private List<Long>selectedUsers;
	private List<Long>nonSelectedUsers;
	
}
