package com.dure.imonitor.master.request;

import org.springframework.data.annotation.Id;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class AddMasterCountryRequest {

    @Id
    private Long id;
    private String communityId;
    private Long countryid;
    private String countryisocode;
    private String countryname;
    private Long levelId;
    private JSONArray countryaliasname;
    private Boolean isActive;
    private String countryisocode2;
	
}
