package com.dure.imonitor.community.model;

import java.util.Date;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;
import net.sf.json.JSONObject;

@Data
@Document(collection = "mAndE")
public class MandE  
{
@Transient
public static final String SEQUENCE_NAME = "mAndE_sequence";
@Id
private Long id;
private String communityId;
private JSONObject jsonObject;
private FilterCriteriaBasedOnLocations locationDetails;
private Date createdDate;
private Date lastModifiedDate;
public MandE(Long id, String communityId, JSONObject jsonObject, FilterCriteriaBasedOnLocations locationDetails, Date createdDate,
		Date lastModifiedDate) {
	
	this.id = id;
	this.communityId = communityId;
	this.jsonObject = jsonObject;
	this.locationDetails = locationDetails;
	this.createdDate = createdDate;
	this.lastModifiedDate = lastModifiedDate;
}

}