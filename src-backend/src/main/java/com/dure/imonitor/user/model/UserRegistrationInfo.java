package com.dure.imonitor.user.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.RegistrationInfoList;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "user_registrationInfo")
public class UserRegistrationInfo {
	

	@Transient
    public static final String SEQUENCE_NAME = "userregistrationInfo_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	@NotNull
	private Long userId;
	
	private String socialUID;
	
	@NotNull
	private String userName;

	@NotNull
	private String userType;
	
	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;
		
	private RegistrationInfoList registrationInfoList;
	
	private LocationDetails locationDetails;
	
	private Boolean isActive=Boolean.TRUE; // added for account deletion feature
	
	private Integer questionIndex = 0;
	
	private String userRegistrationStatus;
	
	private Boolean isAboutToFinish = Boolean.FALSE;
	
	private Boolean geoLocation;
	
	 private Profile profile;
	 
	 private Boolean updated;
	
	
	public UserRegistrationInfo(Long id,@NotNull Long userId, @NotNull String userName, @NotNull String userType,
			@NotBlank @Size(max = 20) String communityId, RegistrationInfoList registrationInfoList ,LocationDetails locationDetails,Boolean isActive) {

    	this.id = id;
		this.userId = userId;
		this.userName = userName;
		this.userType = userType;
		this.communityId = communityId;
		this.registrationInfoList = registrationInfoList;
		this.locationDetails = locationDetails;
		this.isActive=isActive;
	}
	
	public UserRegistrationInfo(Long id,@NotNull Long userId, @NotNull String userName, @NotNull String userType,
			@NotBlank @Size(max = 20) String communityId, RegistrationInfoList registrationInfoList ,LocationDetails locationDetails,Boolean isActive,Integer questionIndex,
			String userRegistrationStatus,Boolean isAboutToFinish) {

    	this.id = id;
		this.userId = userId;
		this.userName = userName;
		this.userType = userType;
		this.communityId = communityId;
		this.registrationInfoList = registrationInfoList;
		this.locationDetails = locationDetails;
		this.isActive=isActive;
		this.questionIndex = questionIndex;
		this.userRegistrationStatus = userRegistrationStatus;
		this.isAboutToFinish = isAboutToFinish;
	}

	public UserRegistrationInfo() {
		
	}

	public Date getOnboardingDate() {
		// TODO Auto-generated method stub
		return null;
	}


}
