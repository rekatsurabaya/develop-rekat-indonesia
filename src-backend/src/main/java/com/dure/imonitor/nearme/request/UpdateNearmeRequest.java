package com.dure.imonitor.nearme.request;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class UpdateNearmeRequest {
	
	private long id;
	
	private long nearmeId;
	
	private String communityId;
	
	private String name;
	
	private String description;
	
	private String code;
	
	private String email;
	
	private String phone;
	
	private String latitude;
	
	private String longitude;
	
	private String country;
	
	private String state;
	
	private String district;
	
	private String city;
	
	private String area;
	
	private String postalCode;
	
	private String type;
	
	private String subtype;
	
	private JSONArray tags;
	
	private String scope;
	
	private Integer applicantsCount;
	
	private Integer avgRatings;
	
	private String address;
	
	private String additionalInfo;
	
	private String otherRemarks;
	
	private Integer isactive;
	
	private Integer languageId = Constants.DEFAULT_LANGUAGE_ID.intValue();
	
	private Boolean withoutNearmeIdFlag=Boolean.FALSE;
	
	private String category;
}
