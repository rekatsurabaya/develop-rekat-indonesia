package com.dure.imonitor.user.pojo;

import lombok.Data;

@Data
public class NotificationIndicator {
	private Boolean admin;
    private Boolean peer;
    private Boolean group;
    private Boolean cms;    
    private Boolean dicussionBoard;  
}
