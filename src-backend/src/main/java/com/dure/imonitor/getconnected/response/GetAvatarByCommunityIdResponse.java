package com.dure.imonitor.getconnected.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetAvatarByCommunityIdResponse {
	private Long id;
	
	private String communityId;

    private String nameOfAvatar;
    
    private String urlOfImage;
    
}
