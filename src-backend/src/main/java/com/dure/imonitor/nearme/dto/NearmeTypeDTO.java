package com.dure.imonitor.nearme.dto;

import lombok.Data;

@Data
public class NearmeTypeDTO {

	private long id;

	private String type;
	
	private String label;
	
	private String code;

	private String iconUrl;
	
	private Boolean isActive;
	
	private Boolean isExist;
	
	public NearmeTypeDTO() {}
	
	public NearmeTypeDTO(long id, String type, String label,String code, String iconUrl,Boolean isActive,Boolean isExist) {
		this.id = id;
		this.type = type;
		this.label = label;
		this.code = code;
		this.iconUrl = iconUrl;
		this.isActive = isActive;
		this.isExist = isExist;
	}

}
