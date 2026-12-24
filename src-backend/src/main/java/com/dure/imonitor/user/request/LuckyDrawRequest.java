package com.dure.imonitor.user.request;


import java.util.List;

import lombok.Data;

@Data
public class LuckyDrawRequest {
	
    private String communityId;
    private List<Long> userIds;
	
}
