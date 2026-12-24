package com.dure.imonitor.rasabot.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.dure.imonitor.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
@Document("rasa_conversations")
public class RasaConversations  {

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
	
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	protected Date date;
	
	public RasaConversations(Object _id, String senderId, String communityId, Object active_loop,
			String followup_action, String latest_action_name, Double latest_event_time, String latest_input_channel,
			String paused, List<Events> events) {
		super();
		this._id = _id;
		this.senderId = senderId;
		this.communityId = communityId;
		this.active_loop = active_loop;
		this.followup_action = followup_action;
		this.latest_action_name = latest_action_name;
		this.latest_event_time = latest_event_time;
		this.latest_input_channel = latest_input_channel;
		this.paused = paused;
		this.events = events;
	}

	public RasaConversations() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	
	
	
}
