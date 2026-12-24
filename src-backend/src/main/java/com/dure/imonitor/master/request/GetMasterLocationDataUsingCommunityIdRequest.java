package com.dure.imonitor.master.request;

import java.util.List;

import lombok.Data;

@Data
public class GetMasterLocationDataUsingCommunityIdRequest {

	private String communityId;
	private List<Long> countryIds;
	private Integer levelId;
}
