package com.dure.imonitor.master.dto;

import com.dure.imonitor.core.dto.BaseDTO;

import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data	
public class MasterRoleTypeDTO extends BaseDTO{

	
	@Id
	private Long id;

	@NotNull
	private String roleType;

	private Boolean isactive;
	

	public MasterRoleTypeDTO(Long id, @NotNull String roleType, Boolean isactive) {
		this.id = id;
		this.roleType = roleType;
		this.isactive = isactive;

	}
	
	public MasterRoleTypeDTO() {
		
	}
}
