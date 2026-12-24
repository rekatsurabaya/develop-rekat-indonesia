package com.dure.imonitor.user.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.user.dto.UserRemainderSetPredefinedDTO;
import com.dure.imonitor.user.pojo.UserCalenderRemainderInfoList;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document (collection = "userRemainderSetPredefined")
public class UserRemainderSetPredefined extends BaseDocument {

	@Transient
    public static final String SEQUENCE_NAME = "user_remainder_set_predefined_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;

	@NotNull
	private String remainderType;
	
	@NotNull
	private String remainderOption;
	
	@NotNull
	private String remainderOptionResponse;
	

	private UserCalenderRemainderInfoList userCalenderRemainderInfoList;
	
	
	public UserRemainderSetPredefined(){
		
	}
	
	public UserRemainderSetPredefinedDTO getUserCalenderRemainderDTO() {
		return new UserRemainderSetPredefinedDTO(id, communityId,remainderType,remainderOption,remainderOptionResponse,userCalenderRemainderInfoList,createdDate,lastModifiedDate);
	}

	public UserRemainderSetPredefined(Long id, @NotBlank @Size(max = 20) String communityId,
			@NotNull String remainderType, @NotNull String remainderOption, @NotNull String remainderOptionResponse,
			UserCalenderRemainderInfoList userCalenderRemainderInfoList) {
		
		this.id = id;
		this.communityId = communityId;
		this.remainderType = remainderType;
		this.remainderOption = remainderOption;
		this.remainderOptionResponse = remainderOptionResponse;
		this.userCalenderRemainderInfoList = userCalenderRemainderInfoList;
	}

	
	
	
}
