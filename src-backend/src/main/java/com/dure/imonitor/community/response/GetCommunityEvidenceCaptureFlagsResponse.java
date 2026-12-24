package com.dure.imonitor.community.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetCommunityEvidenceCaptureFlagsResponse {
	
    private Boolean isImageCapture = Boolean.TRUE;
	
	private Boolean isCameraCapture = Boolean.TRUE;
	
    private Boolean isVideoCapture = Boolean.TRUE;
	
	private Boolean isAudioCapture = Boolean.TRUE;

}
