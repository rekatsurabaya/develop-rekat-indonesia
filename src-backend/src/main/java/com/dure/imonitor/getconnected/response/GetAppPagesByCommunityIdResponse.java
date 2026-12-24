package com.dure.imonitor.getconnected.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetAppPagesByCommunityIdResponse {

	private Long id;

    private String communityId;

    private String appPageName;
    
    private Boolean isactive;
}
