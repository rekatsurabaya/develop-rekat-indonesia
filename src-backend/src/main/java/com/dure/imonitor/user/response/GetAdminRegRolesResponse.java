package com.dure.imonitor.user.response;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetAdminRegRolesResponse {
	
	 private Map<Long, String> adminRegRoles;

}
