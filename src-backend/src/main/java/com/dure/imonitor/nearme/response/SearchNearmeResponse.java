package com.dure.imonitor.nearme.response;

import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SearchNearmeResponse {

	private Long id;
	private String communityId;
	private String facilityCode;
	private String region;
	private String province;
	private String municipality;
	private String name;
	private String oldCode;
	private String newCode;
	private String address;
	private String ownership;
	private String type;
	private String functionalStatus;
	private List<String> services;
	private String itis;
	private String ppmd;
	private String hivCategory;
	private String postalCode;
	private String landline;
	private String mobile;
	private String fax;
	private String email;
	private String engager;
	private String level;
	private Date startOperational;
	private Date stopOperational;
	private Date lastCertified;
	private Date lastAccredited;
	private String latitude;
	private String longitude;
	private String otherRemarks;
	
}
