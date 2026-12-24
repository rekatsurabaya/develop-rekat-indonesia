package com.dure.imonitor.nearme.response;

import java.util.Date;

import com.dure.imonitor.user.pojo.Location;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetNearmeByNameResponse {
	private long id;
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
	private Object tags;
	private String scope;
	private Integer applicantsCount;
	private Integer avgRatings;
	private String address;
	private String additionalInfo;
	private String otherRemarks;
	private Integer isactive;
	private Integer languageId;
	private Location location;
	
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createdDate;
	
	private String createdBy;
	
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date lastModifiedDate;

	private String lastModifiedBy;
	private String barangay;
	private String region;
}
