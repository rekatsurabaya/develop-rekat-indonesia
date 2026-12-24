package com.dure.imonitor.user.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.UserRegistrationQuestion;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "userAggregatedData")
public class UserAggregatedData extends BaseDocument{

	@Transient
    public static final String SEQUENCE_NAME = "user_aggregated_data_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	@NotNull
	private Long userId;
	
	private String communityId;
	
	private LocationDetails locationDetails;
	
	private List<UserRegistrationQuestion> userRegistrationQuestionList;
	
	private String channel;
	
	private Boolean isActive = Boolean.TRUE;
	
	private Date userCreatedDate;
	
	private Date userLastModifiedDate;
	
	public UserAggregatedData(Long id, @NotNull Long userId,String communityId, LocationDetails locationDetails,
			List<UserRegistrationQuestion> userRegistrationQuestionList, String channel, Boolean isActive, Date userCreatedDate,
			Date userLastModifiedDate,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.userId = userId;
		this.communityId = communityId;
		this.locationDetails = locationDetails;
		this.userRegistrationQuestionList = userRegistrationQuestionList;
		this.channel = channel;
		this.isActive = isActive;
		this.userCreatedDate = userCreatedDate;
		this.userLastModifiedDate = userLastModifiedDate;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
