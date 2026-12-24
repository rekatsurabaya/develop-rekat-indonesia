package com.dure.imonitor.getconnected.request;

import lombok.Data;

@Data
public class GetModeratorCountRequest {
	
  private String communityId;
	private Boolean isModeratorRequired;
}
