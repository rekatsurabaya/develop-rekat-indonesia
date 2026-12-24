package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class SetConfiguarationForSurveyRequest {
	
	private String communityId;
	private List<Long> surveyIds;
	private Long languageId = Constants.DEFAULT_LANGUAGE_ID;
    private Boolean isImageCapture = Boolean.TRUE;
	
	private Boolean isCameraCapture = Boolean.TRUE;
	
	private Boolean isVideoCapture = Boolean.TRUE;
	
	private Boolean isAudioCapture = Boolean.TRUE;

}
