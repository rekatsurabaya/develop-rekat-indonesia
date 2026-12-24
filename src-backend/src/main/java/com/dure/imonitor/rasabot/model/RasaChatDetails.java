package com.dure.imonitor.rasabot.model;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Field;

import com.dure.imonitor.core.dto.BaseDocument;

import lombok.Data;

@Data
public class RasaChatDetails extends BaseDocument {

	private static final long serialVersionUID = 1L;
	private Object _id;
	@Field("sender_id")
	private String senderId;
	private String communityId;
	private Object active_loop;
	private String followup_action;
	private String latest_action_name;
	private Double latest_event_time;
	private String latest_input_channel;
	private String paused;
	private List<Events> events;
	
}
