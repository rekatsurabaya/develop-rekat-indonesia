package com.dure.imonitor.user.model;

import java.time.LocalDateTime;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Document (collection = "trackDailyData")
public class TrackDailyData extends BaseDocument{
	@Transient
	public static final String SEQUENCE_NAME = "trackDailyData_Sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	private String communityId;

	private Boolean  isUserOnboarded = Boolean.FALSE;

	private Boolean isCaseRaised=Boolean.FALSE;

	private Boolean isSurveyRaised = Boolean.FALSE;

	private LocalDateTime lastUserUpdated;

	private LocalDateTime lastCaseUpdated;

	private LocalDateTime lastSurveyUpdated;
	

}
