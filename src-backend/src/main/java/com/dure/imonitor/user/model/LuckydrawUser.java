package com.dure.imonitor.user.model;


import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.user.pojo.UserList;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document (collection = "luckydraw_user")		
public class LuckydrawUser extends BaseDocument{
	
	
	private String communityId;
	private UserList userIds;

	
}
