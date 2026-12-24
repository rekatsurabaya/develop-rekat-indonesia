package com.dure.imonitor.nearme.service.pojo;

import com.dure.imonitor.nearme.response.CaseRaisedUserDetails;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONObject;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NearmeCaseIdDetails {
	private long id;
	private String name;
	private String latitude;
	private String longitude;
	private String address;
	private String nearmeConfiguration;
	private CaseRaisedUserDetails caseRaisedUserDetails;
	private JSONObject regionNearmeList; 
	
}
