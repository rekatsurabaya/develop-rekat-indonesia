package com.dure.imonitor.user.response;

import java.util.List;

import com.dure.imonitor.user.pojo.UserRegInfoWrapper;

import lombok.Data;

@Data
public class GetUserListByHealthWorkerIdResponse {

	private List<UserRegInfoWrapper> userList;
}
