package com.dure.imonitor.nearme.response;

import java.util.Date;

import com.dure.imonitor.user.pojo.Location;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
@JsonInclude(Include.NON_EMPTY)
@NoArgsConstructor
public class GetNearmeByCommunityIdResponse {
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
	private String typeIcon;
	private JSONArray extensionData;
	private String barangay;
	private String region;
	private String category;
	
	
	public GetNearmeByCommunityIdResponse(long id, String communityId, String name, String description, String email,
            String phone, String latitude, String longitude, String country, String state,String district, String city, String type,
            String scope, Integer avgRatings, String barangay, String region) {
        this.id = id;
        this.communityId = communityId;
        this.name = name;
        this.description = description;
        this.email = email;
        this.phone = phone;
        this.latitude = latitude;
        this.longitude = longitude;
        this.country = country;
        this.state = state;
        this.district = district;
        this.city = city;
        this.type = type;
        this.scope = scope;
        this.avgRatings = avgRatings;
        this.barangay = barangay;
        this.region = region;
        
    }
	public GetNearmeByCommunityIdResponse(long id, String communityId, String name, String description, String email,
            String phone, String latitude, String longitude, String country, String state,String district, String city, String type,
            String scope, Integer avgRatings, String barangay, String region,String category) {
        this.id = id;
        this.communityId = communityId;
        this.name = name;
        this.description = description;
        this.email = email;
        this.phone = phone;
        this.latitude = latitude;
        this.longitude = longitude;
        this.country = country;
        this.state = state;
        this.district = district;
        this.city = city;
        this.type = type;
        this.scope = scope;
        this.avgRatings = avgRatings;
        this.barangay = barangay;
        this.region = region;
        this.category=category;
        
    }
	
}

