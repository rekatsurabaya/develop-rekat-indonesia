package com.dure.imonitor.getconnected.request;

import lombok.Data;

@Data
public class UpdateAvatarByCommunityRequest {
	private Long id;
	private String communityId;
	private String nameOfAvatar;
	private String urlOfImage;
	private Boolean isactive;
}
