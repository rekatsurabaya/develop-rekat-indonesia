package com.dure.imonitor.nearme.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;
import com.dure.imonitor.user.pojo.Location;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Transient;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONArray;

@NoArgsConstructor
@Data
public class NearmeDTO extends BaseDTO {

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
	
	@JsonIgnore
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
	
	@Transient
	private String distance;
	
	@JsonIgnore
	private JSONArray extensionData;
	
	@Transient
	private String barangay;
	
	@Transient
	private String region;
	
	private String category;
	
	
	
	

	public NearmeDTO(long id, String communityId, String name, String description, String code, String email, String phone,
			String latitude, String longitude, String country, String state, String district, String city, String area,
			String postalCode, String type, String subtype, Object tags, String scope, Integer applicantsCount,
			Integer avgRatings, String address, String additionalInfo, String otherRemarks, Integer isactive,
			Integer languageId, Location location, Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy,
			String distance) {
		this.id = id;
		this.communityId = communityId;
		this.name = name;
		this.description = description;
		this.code = code;
		this.email = email;
		this.phone = phone;
		this.latitude = latitude;
		this.longitude = longitude;
		this.country = country;
		this.state = state;
		this.district = district;
		this.city = city;
		this.area = area;
		this.postalCode = postalCode;
		this.type = type;
		this.subtype = subtype;
		this.tags = tags;
		this.scope = scope;
		this.applicantsCount = applicantsCount;
		this.avgRatings = avgRatings;
		this.address = address;
		this.additionalInfo = additionalInfo;
		this.otherRemarks = otherRemarks;
		this.isactive = isactive;
		this.languageId = languageId;
		this.location = location; 
		this.createdDate = createdDate;
        this.lastModifiedDate = lastModifiedDate;
        this.createdBy = createdBy;
        this.lastModifiedBy = lastModifiedBy;
        this.distance = distance;
    }
	
	public NearmeDTO(long id, String communityId, String name, String description, String code, String email, String phone,
			String latitude, String longitude, String country, String state, String district, String city, String area,
			String postalCode, String type, String subtype, Object tags, String scope, Integer applicantsCount,
			Integer avgRatings, String address, String additionalInfo, String otherRemarks, Integer isactive,
			Integer languageId, Location location, Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy,
			String distance,JSONArray extensionData,String barangay,String region,String category) {
		this.id = id;
		this.communityId = communityId;
		this.name = name;
		this.description = description;
		this.code = code;
		this.email = email;
		this.phone = phone;
		this.latitude = latitude;
		this.longitude = longitude;
		this.country = country;
		this.state = state;
		this.district = district;
		this.city = city;
		this.area = area;
		this.postalCode = postalCode;
		this.type = type;
		this.subtype = subtype;
		this.tags = tags;
		this.scope = scope;
		this.applicantsCount = applicantsCount;
		this.avgRatings = avgRatings;
		this.address = address;
		this.additionalInfo = additionalInfo;
		this.otherRemarks = otherRemarks;
		this.isactive = isactive;
		this.languageId = languageId;
		this.location = location; 
		this.createdDate = createdDate;
        this.lastModifiedDate = lastModifiedDate;
        this.createdBy = createdBy;
        this.lastModifiedBy = lastModifiedBy;
        this.distance = distance;
        this.extensionData = extensionData;
        this.barangay = barangay;
        this.region = region;
        this.category=category;
	}

	
}
