package com.dure.imonitor.master.request;

import org.springframework.data.annotation.Id;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class AddMasterProvinceRequest {
	
    @Id
    private Long id;
    private String communityId;
    private Long countryid;
    private Long provinceid;
    private String provinceisocode;
    private String provincename;
    private Integer levelId;
    private JSONArray provincealiasname;
    private Boolean isActive;

}
