package com.dure.imonitor.community.model;

import java.util.Date;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.user.pojo.LocationDetails;

import lombok.Data;
import lombok.NoArgsConstructor;
@Document(collection="userLogged_activity")
@Data
@NoArgsConstructor
public class UserLoggedActivity {
	
//	@Id
//	@Indexed(unique = true)
//	private Long Id;
	private String communityId;
	private Long userId;
	private String userName;
	private Date userLoggedIn;
	private Date userLoggedOut;
	private Date createdDate;
	private Double totalTime;
	private LocationDetails locationDetails;
	
	public UserLoggedActivity(String communityId2, Long userId2, String userName, Date loggedIn, Date createdDate2) {
		// TODO Auto-generated constructor stub
		this.communityId=communityId2;
		this.userId=userId2;
		this.userName=userName;
		this.userLoggedIn=loggedIn;
		this.createdDate=createdDate2;
	}
	public UserLoggedActivity(String communityId2, Long userId2,  Date loggedOut,String userName, Date createdDate2) {
		// TODO Auto-generated constructor stub
		this.communityId=communityId2;
		this.userId=userId2;
		this.userLoggedOut=loggedOut;
		this.userName=userName;
		this.createdDate=createdDate2;
	}


	

}