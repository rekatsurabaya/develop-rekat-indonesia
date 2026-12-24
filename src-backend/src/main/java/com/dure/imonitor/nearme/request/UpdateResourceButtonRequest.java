package com.dure.imonitor.nearme.request;

import com.atlassian.util.concurrent.NotNull;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateResourceButtonRequest {

	@NotNull
	  private Long resourceId;
	
         @NotBlank
	    private String communityId;
         @NotBlank
	    private String buttonId;

	    private String buttonLabel;

	    private String buttonType;

	    private String destinationValue;

	    private Boolean openInNewTab;

	    private String countryCode;

	    private String phoneNumber;

	    private String whatsappNumber;

	    private String preFilledMessage;

	    private String fileUrl;

	    private String fileName;

	    private String fileMimeType;

	    private Long fileSizeBytes;

//	    private String icon;
//
//	    private String buttonColor;

	    private Integer sortOrder;

		private Boolean isActive=Boolean.TRUE;
}
