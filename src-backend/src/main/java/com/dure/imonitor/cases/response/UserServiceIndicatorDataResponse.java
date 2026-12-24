package com.dure.imonitor.cases.response;

import java.util.List;

import com.dure.imonitor.cases.model.UserServiceIndicatorData;

import lombok.Data;

@Data
public class UserServiceIndicatorDataResponse {
	private List<UserServiceIndicatorData> userServiceIndicatorDataList;

}
