package com.dure.imonitor.nearme.pojo;

import java.util.Date;

import lombok.Data;

@Data 
public class ResourceButton {
	// Sequence name for buttonId generation
   
    private String buttonId;

    /** Display text shown on the button */
    private String buttonLabel;

    /**
     * WEBSITE | PHONE | WHATSAPP | FILE_DOWNLOAD | EMAIL | INTERNAL_NAVIGATION
     */
    private String buttonType;

    /**
     * Final resolved value used by frontend
     */
    private String destinationValue;

    // PHONE
    private String countryCode;

    // Optional if needed
    private String phoneNumber;

    // WHATSAPP
    private String preFilledMessage;

    // Optional if needed
    private String whatsappNumber;

    // FILE DOWNLOAD
    private String fileUrl;
    private String fileName;
    private String fileMimeType;
    private Long fileSizeBytes;

  
    // Sorting
    private Integer sortOrder;

    // Active/Inactive
    private Boolean isActive;

    // Audit
    private Date createdAt;
    private Date updatedAt;
}
