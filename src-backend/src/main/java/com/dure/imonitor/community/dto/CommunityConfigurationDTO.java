package com.dure.imonitor.community.dto;

import java.util.ArrayList;

import com.dure.imonitor.community.pojo.Page;
import com.dure.imonitor.core.dto.BaseDTO;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommunityConfigurationDTO extends BaseDTO {
	
	@Id
	private Long id;
	
	private String communityId;
	
	private ArrayList<Page> pages;

}
