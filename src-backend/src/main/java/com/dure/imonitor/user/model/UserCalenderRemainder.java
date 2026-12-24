package com.dure.imonitor.user.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.user.dto.UserCalenderRemainderDTO;
import com.dure.imonitor.user.pojo.CalenderQuestionRegistrationInfo;
import com.dure.imonitor.user.pojo.UserCalenderRemainderInfoList;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document (collection = "userCalenderRemainder")
public class UserCalenderRemainder extends BaseDocument {

	@Transient
    public static final String SEQUENCE_NAME = "user_calender_remainder_sequence";
	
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
	
	@NotNull
	private String remainderFor;
	
	@NotNull
	private String remainderIcon;
	
	@NotNull
	private String remainderColor;
	
	@NotNull
	private List<CalenderQuestionRegistrationInfo> calenderQuestionRegistrationInfo; 
	
	@NotNull
	private UserCalenderRemainderInfoList userCalenderRemainderInfoList;
	
	public UserCalenderRemainder(){
		
	}
	
	public UserCalenderRemainderDTO getUserCalenderRemainderDTO() {
		return new UserCalenderRemainderDTO(id,communityId,remainderType,remainderOption,remainderOptionResponse,remainderFor,remainderIcon,remainderColor,calenderQuestionRegistrationInfo,userCalenderRemainderInfoList,createdDate,lastModifiedDate);
	}

	public UserCalenderRemainder(Long id, @NotBlank @Size(max = 20) String communityId,
			@NotNull String remainderType , @NotNull String remainderOption , @NotNull String remainderOptionResponse, 
			@NotNull String remainderFor,@NotNull String remainderIcon,@NotNull String remainderColor,@NotNull List<CalenderQuestionRegistrationInfo> calenderQuestionRegistrationInfo,@NotNull UserCalenderRemainderInfoList userCalenderRemainderInfoList) {
		this.id = id;
		this.communityId = communityId;
		this.remainderType = remainderType;
		this.remainderOption = remainderOption;
		this.remainderOptionResponse = remainderOptionResponse;
		this.remainderFor = remainderFor;
		this.remainderIcon = remainderIcon;
		this.remainderColor = remainderColor;
		this.calenderQuestionRegistrationInfo = calenderQuestionRegistrationInfo;
		this.userCalenderRemainderInfoList = userCalenderRemainderInfoList;
	}

}
	
