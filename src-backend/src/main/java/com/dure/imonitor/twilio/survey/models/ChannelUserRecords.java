
package com.dure.imonitor.twilio.survey.models;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
public class ChannelUserRecords {
	@Transient
	public static final String SEQUENCE_NAME = "ChannelUserRecords_sequence";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private long id;

	private String phoneNumber;

	private List<String> serviceIds = new ArrayList<String>();

	private List<String> surveyIds = new ArrayList<String>();
	private List<String> channels = new ArrayList<String>();

	private String communityId;

}
