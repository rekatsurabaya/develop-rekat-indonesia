package com.dure.imonitor.getinvolved.response;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetServiceEvidenceCaptureFlagsResponse {
	
    private Boolean isImageCapture = Boolean.TRUE;
	
	private Boolean isCameraCapture = Boolean.TRUE;
	
    private Boolean isVideoCapture = Boolean.TRUE;
	
	private Boolean isAudioCapture = Boolean.TRUE;

}
