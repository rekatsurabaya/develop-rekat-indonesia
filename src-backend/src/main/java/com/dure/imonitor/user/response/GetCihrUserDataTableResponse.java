package com.dure.imonitor.user.response;

import java.util.List;

import com.dure.imonitor.user.pojo.CihrUser;

import lombok.Data;

@Data
public class GetCihrUserDataTableResponse {

	private List<CihrUser> userList;
}
