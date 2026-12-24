package com.dure.imonitor.cases.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.pojo.ServiceData;
import com.dure.imonitor.cases.pojo.UserRegistrationQuestions;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Document(collection = "overviewProgramDashboardData")
public class OverviewProgramDashboardData extends BaseDocument {
	
	@Transient
    public static final String SEQUENCE_NAME = "overviewProgramDashboardData_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	@Indexed(unique = true)
	private String communityId;
	
	private UserRegistrationQuestions userRegistrationQuestions;
	
	private List<ServiceData> serviceDataList;

	public OverviewProgramDashboardData(Long id, String communityId,
			UserRegistrationQuestions userRegistrationQuestions, List<ServiceData> serviceDataList) {
		this.id = id;
		this.communityId = communityId;
		this.userRegistrationQuestions = userRegistrationQuestions;
		this.serviceDataList = serviceDataList;
	}
	
	
	
	

}
