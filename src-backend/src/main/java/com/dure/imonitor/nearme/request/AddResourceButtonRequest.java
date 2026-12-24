package com.dure.imonitor.nearme.request;

import com.atlassian.util.concurrent.NotNull;

import lombok.Data;

@Data
public class AddResourceButtonRequest {
       
	   @NotNull 
	   private Long    resourceId; 
	   @NotNull// id of the parent Resources document
	    private String  communityId;

	    private String  buttonLabel;      // MANDATORY
	    private String  buttonType;       // MANDATORY: WEBSITE|PHONE|WHATSAPP|FILE_DOWNLOAD|EMAIL|INTERNAL_NAVIGATION

	    // WEBSITE / EMAIL / INTERNAL_NAVIGATION
	    private String  destinationValue;
	    private Boolean openInNewTab;     // WEBSITE only

	    // PHONE
	    private String  countryCode;      // e.g. "+27"
	    private String  phoneNumber;      // digits only, 7-15 chars

	    // WHATSAPP
	    private String  whatsappNumber;   // digits only, 7-15 chars
	    private String  preFilledMessage;

	    // FILE_DOWNLOAD
	    private String  fileUrl;
	    private String  fileName;
	    private String  fileMimeType;
	    private Long    fileSizeBytes;

	    // UI
	    private String  icon;
	    private String  buttonColor;
	    private Integer sortOrder;
	    private Boolean isActive;

}
