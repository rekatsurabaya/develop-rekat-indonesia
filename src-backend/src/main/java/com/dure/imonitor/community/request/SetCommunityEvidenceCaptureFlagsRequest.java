package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class SetCommunityEvidenceCaptureFlagsRequest {
	
	private String communityId;
	
	private Boolean isImageCapture = Boolean.TRUE;
	
	private Boolean isCameraCapture = Boolean.TRUE;
	
    private Boolean isVideoCapture = Boolean.TRUE;
	
	private Boolean isAudioCapture = Boolean.TRUE;

}
