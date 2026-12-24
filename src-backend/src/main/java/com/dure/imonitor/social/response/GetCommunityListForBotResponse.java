package com.dure.imonitor.social.response;


import lombok.Data;
import net.sf.json.JSONArray;


@Data
public class GetCommunityListForBotResponse {

	private String getCommunityList;
	private JSONArray countOfCommunities;

}
