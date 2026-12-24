package com.dure.imonitor.social.request;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class RemainderNotificationUsingWhatsappRequest {
	private JSONArray pillDates;
	private String userNo;
}
