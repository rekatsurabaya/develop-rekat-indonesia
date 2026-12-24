package com.dure.imonitor.user.response;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.user.model.User;

import lombok.Data;

@Data
public class GetUserCountCountWiseByCommunityIdResponse {
	private Map<String,List<User>> userMapList;
}
