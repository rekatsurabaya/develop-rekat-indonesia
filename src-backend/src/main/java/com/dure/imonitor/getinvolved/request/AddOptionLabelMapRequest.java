package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.getinvolved.pojo.Label;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddOptionLabelMapRequest {
	
	@NotNull
	private String communityId;
	private Long id;
	
	@NotNull
    private List<Label> optionName;
    
}