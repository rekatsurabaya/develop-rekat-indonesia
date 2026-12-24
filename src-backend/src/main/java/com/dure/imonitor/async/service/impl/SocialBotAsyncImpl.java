package com.dure.imonitor.async.service.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpHeaders;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.dure.imonitor.core.utils.NotificationsViaSocialChannelsUtility;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Service
public class SocialBotAsyncImpl {

	private static final Logger logger = LogManager.getLogger(SocialBotAsyncImpl.class);
	
	@Lazy
	@Autowired
	NotificationsViaSocialChannelsUtility notificationsViaSocialChannelsUtility;
	
	@Async
	public void jsonForButton(String socialUID, String url, HttpHeaders headers, String id, String name) {
		JSONObject main = new JSONObject();
		main.put("recipient_type", "individual");
		main.put("to", socialUID);
		main.put("type", "interactive");

		JSONObject interactive = new JSONObject();
		interactive.put("type", "button");

		JSONObject body = new JSONObject();
		body.put("text", name);

		interactive.put("body", body);

		JSONObject action = new JSONObject();

		JSONObject buttons = new JSONObject();

		JSONObject reply = new JSONObject();

		reply.put("id", id);
		reply.put("title", "Select");

		buttons.put("type", "reply");
		buttons.put("reply", reply);

		JSONArray buttons2 = new JSONArray();

		buttons2.add(buttons);

		action.put("buttons", buttons2);

		interactive.put("action", action);

		main.put("interactive", interactive);
		notificationsViaSocialChannelsUtility.sendRequest(url, headers, main);
	}
	
}
