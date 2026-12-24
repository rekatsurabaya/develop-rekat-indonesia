package com.dure.imonitor.nearme.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.nearme.dto.NearmeDTO;
import com.dure.imonitor.user.pojo.Location;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;
import net.sf.json.JSONArray;

@Data
@ToString
@Document(collection = "nearme")
public class Nearme extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "nearme_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed

	@NotNull
	private String communityId;

	private String name;

	private String description;

	private String code;

	private String email;
	

	private String phone;

	@NotNull
	private String latitude;

	@NotNull
	private String longitude;

	@NotNull
	private String country;

	@NotNull
	private String state;

	private String district;

	@NotNull
	private String city;

	private String area;
	private String postalCode;

	@NotNull
	private String type;
	private String subtype;
	private Object tags;
	private String scope;
	private Integer applicantsCount;
	private Integer avgRatings;
	private String address;
	private String additionalInfo;
	private String otherRemarks;
	

	@NotNull
	private Integer isactive;

	@NotNull
	private Integer languageId;
	
	@Transient
	private String distance;
	
	private Location location;
	
	private JSONArray extensionData;
	
	@Transient
	private String barangay;
	
	@Transient
	private String region;
	
	@Transient
	private Integer countOfCasesRaised;

	private String facilityCode;
	private String province;
	private String municipality;
	private String oldCode;
	private String newCode;
	private String ownership;
	private String functionalStatus;
	private List<String> services;
	private String itis;
	private String ppmd;
	private String hivCategory;
	private String landline;
	private String mobile;
	private String fax;
	private String engager;
	private String level;
	private Date startOperational;
	private Date stopOperational;
	private Date lastCertified;
	private Date lastAccredited;
	private String category;

	public NearmeDTO getNearmeDTO() {
		return new NearmeDTO(id, communityId, name, description, code, email, phone, latitude, longitude, country, state,
				district, city, area, postalCode, type, subtype, tags, scope, applicantsCount, avgRatings, address,
				additionalInfo, otherRemarks, isactive, languageId,location,createdDate, lastModifiedDate, createdBy, lastModifiedBy,distance);
	}
	
	public NearmeDTO getNearmeDTOWithExtensionData() {
		return new NearmeDTO(id, communityId, name, description, code, email, phone, latitude, longitude, country, state,
				district, city, area, postalCode, type, subtype, tags, scope, applicantsCount, avgRatings, address,
				additionalInfo, otherRemarks, isactive, languageId,location,createdDate, lastModifiedDate, createdBy, lastModifiedBy,distance,extensionData,barangay,region,category);
	}
	
	
	public Nearme (long id, String communityId, String name,
			String code, String latitude, String longitude,String type) {
		this.id = id;
		this.communityId = communityId;
		this.name = name;
		this.code = code;
		this.latitude = latitude;
		this.longitude = longitude;
		this.type = type;
	}

	public Nearme() {
		
	}

	public Nearme(long id, String communityId, long nearmeId, String name, String description,
			String code, String email, String phone, String latitude, String longitude,
			String country, String state, String district, String city, String area,
			String postalCode, String type, String subtype, Object tags, String scope,
			Integer applicantsCount, Integer avgRatings, String address, String additionalInfo, String otherRemarks,
			Integer isactive, Integer languageId,Location location,String createdBy) {
		this.id = id;
		this.communityId = communityId;
		 //added recently 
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
		this.createdBy =createdBy;
		this.lastModifiedBy = createdBy;
	}
	public Nearme(long id, String communityId, //long nearmeId,
			String name, String description,
			String code, String email, String phone, String latitude, String longitude,
			String country, String state, String district, String city, String area,
			String postalCode, String type, String subtype, Object tags, String scope,
			Integer applicantsCount, Integer avgRatings, String address, String additionalInfo, String otherRemarks,
			Integer isactive, Integer languageId,Location location,String createdBy) {
		this.id = id;
		this.communityId = communityId;
	//	this.nearmeId=nearmeId;   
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
		this.createdBy =createdBy;
		this.lastModifiedBy = createdBy;
	}
	
	public Nearme(long id, String communityId, String name, String description,
			String code, String email, String phone, String latitude, String longitude,
			String country, String state, String district, String city, String area,
			String postalCode, String type, String subtype, Object tags, String scope,
			Integer applicantsCount, Integer avgRatings, String address, String additionalInfo, String otherRemarks,
			Integer isactive, Integer languageId,Location location,JSONArray extensionData,String createdBy) {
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
		this.extensionData = extensionData;
		this.createdBy =createdBy;
		this.lastModifiedBy = createdBy;
	}

	

	@Override
	public String toString() {
		return Long.toString(id)+","+communityId+","+name+","+description+","+code+","+email+","+phone+","+latitude+","
				+longitude+","+country+","+state+","+district+","+city
				+","+area+","+ postalCode+","+type+","+subtype
				+","+tags+","+scope+","+applicantsCount+","
				+avgRatings+","+address+","+additionalInfo+","
				+otherRemarks+","+isactive+","+languageId+","+distance
				+","+location+","+extensionData+","+barangay+","
				+region+","+countOfCasesRaised+"";
	}

	public Nearme(long id, @NotBlank @Size(max = 20) @NotNull String communityId, String name, String email,
			@NotNull String latitude, @NotNull String longitude, String postalCode, @NotNull String type,
			String address, String otherRemarks, String region, String facilityCode, String province,
			String municipality, String oldCode, String newCode, String ownership, String functionalStatus,
			List<String> services, String itis, String ppmd, String hivCategory, String landline, String mobile,
			String fax, String engager, String level, Date startOperational, Date stopOperational, Date lastCertified,
			Date lastAccredited,String category) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.name = name;
		this.email = email;
		this.latitude = latitude;
		this.longitude = longitude;
		this.postalCode = postalCode;
		this.type = type;
		this.address = address;
		this.otherRemarks = otherRemarks;
		this.region = region;
		this.facilityCode = facilityCode;
		this.province = province;
		this.municipality = municipality;
		this.oldCode = oldCode;
		this.newCode = newCode;
		this.ownership = ownership;
		this.functionalStatus = functionalStatus;
		this.services = services;
		this.itis = itis;
		this.ppmd = ppmd;
		this.hivCategory = hivCategory;
		this.landline = landline;
		this.mobile = mobile;
		this.fax = fax;
		this.engager = engager;
		this.level = level;
		this.startOperational = startOperational;
		this.stopOperational = stopOperational;
		this.lastCertified = lastCertified;
		this.lastAccredited = lastAccredited;
		this.category=category;
	}
	
	public Nearme(long id, String communityId, //long nearmeId,
			String name, String description,
			String code, String email, String phone, String latitude, String longitude,
			String country, String state, String district, String city, String area,
			String postalCode, String type, String subtype, Object tags, String scope,
			Integer applicantsCount, Integer avgRatings, String address, String additionalInfo, String otherRemarks,
			Integer isactive, Integer languageId,Location location,String createdBy,String category) {
		this.id = id;
		this.communityId = communityId;
	//	this.nearmeId=nearmeId;   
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
		this.createdBy =createdBy;
		this.lastModifiedBy = createdBy;
		this.category=category;
	}


	
	
	
}
