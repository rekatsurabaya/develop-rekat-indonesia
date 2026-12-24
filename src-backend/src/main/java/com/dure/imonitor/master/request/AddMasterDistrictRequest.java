package com.dure.imonitor.master.request;

import org.springframework.data.annotation.Id;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class AddMasterDistrictRequest {
	
	 @Id
	    private Long id;
	    private String communityId;
	    private Long countryid;
	    private Long provinceid;
	    private Long districtid;
	    private String districtisocode;
	    private String districtname;
	    private Integer levelId;
	    private JSONArray districtaliasname;
	    private Boolean isActive;

}
