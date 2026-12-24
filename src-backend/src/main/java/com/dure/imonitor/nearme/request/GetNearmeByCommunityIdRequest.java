package com.dure.imonitor.nearme.request;

import lombok.Data;

@Data
public class GetNearmeByCommunityIdRequest {

    private String communityId;
    private Integer languageId;
    private Integer isactive;
    private String country;
    private String state;
    private String district;
    private String city;
    private String region;
    private String barangay;
    private String category;
    
    
    
}
