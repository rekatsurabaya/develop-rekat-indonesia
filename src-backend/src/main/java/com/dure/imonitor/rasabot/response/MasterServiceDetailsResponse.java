package com.dure.imonitor.rasabot.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MasterServiceDetailsResponse {

	    private Long serviceId;

	    private Long languageId;
	    
	    private String name;
	    
	    private String description;
	    
	    private String channelType;
	    
	    private String iconUrl;
	    
	    private Long sequenceId;
	    
}
