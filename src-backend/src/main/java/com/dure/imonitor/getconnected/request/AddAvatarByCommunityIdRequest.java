package com.dure.imonitor.getconnected.request;

import lombok.Data;

@Data
public class AddAvatarByCommunityIdRequest {
	private String communityId;
	private String nameOfAvatar;
	private String urlOfImage;
	private Boolean isactive;
}
