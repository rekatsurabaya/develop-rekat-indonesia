package com.dure.imonitor.master.model;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "master_channeltype")
public class MasterChannelType extends BaseDocument{
	
	public static final String SEQUENCE_NAME = "materChannelType_sequence";
	@Id
	private Long id;

	private String channelType;
	
	private String channelName;
	
	private String channelShortName;
	
	private Boolean isactive = Boolean.TRUE;

	public MasterChannelType(Long id, String channelType, String channelName, String channelShortName, Boolean isactive) {
		super();
		this.id = id;
		this.channelType = channelType;
		this.channelName = channelName;
		this.channelShortName = channelShortName;
		this.isactive = isactive;
	}

	
	
}


