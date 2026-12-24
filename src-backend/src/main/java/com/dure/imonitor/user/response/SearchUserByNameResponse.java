package com.dure.imonitor.user.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SearchUserByNameResponse {

	private Long id;
    private String userName;
    private String nickName;
    private String avtaar;
    private Long roleId;
    private String roleType;
    private String communityId;
    private String deviceSerialNumber;
    private String fcmId;
    private Boolean isactive;
}
