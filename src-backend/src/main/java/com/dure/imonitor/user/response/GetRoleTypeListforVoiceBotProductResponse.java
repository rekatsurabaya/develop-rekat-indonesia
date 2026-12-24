package com.dure.imonitor.user.response;

import java.util.List;

import lombok.Data;

@Data
public class GetRoleTypeListforVoiceBotProductResponse {

	List<String> roleListForProduct;
		// TODO Auto-generated method stub
	public GetRoleTypeListforVoiceBotProductResponse(List<String> roleListForProduct) {
		this.roleListForProduct = roleListForProduct;
	}
		public GetRoleTypeListforVoiceBotProductResponse() {
		}
		
	
}
