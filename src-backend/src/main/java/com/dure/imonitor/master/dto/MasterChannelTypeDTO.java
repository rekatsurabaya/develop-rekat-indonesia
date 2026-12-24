package com.dure.imonitor.master.dto;

import lombok.Data;

@Data
public class MasterChannelTypeDTO {

	private Long id;

	private String channelType;
	
	private String channelName;
	
	private String channelShortName;
	
	private Boolean isactive = Boolean.TRUE;

	public MasterChannelTypeDTO(Long id, String channelType, String channelName, String channelShortName, Boolean isactive) {
		super();
		this.id = id;
		this.channelType = channelType;
		this.channelName = channelName;
		this.channelShortName = channelShortName;
		this.isactive = isactive;
	}
	
	
}
