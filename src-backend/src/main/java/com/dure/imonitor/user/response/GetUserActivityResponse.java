package com.dure.imonitor.user.response;

import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetUserActivityResponse {

	private String communityId;
	private Long userId;
	private String userName;
	private Date userCheckedIn;
	private Date userCheckedOut;
	private Date createdDate;
	private String totalTime;
	private String checkinAddress;
	private String checkoutAddress;
	
	 private List<SessionResponse> sessions;

	    @Data
	    @AllArgsConstructor
	    @NoArgsConstructor
	    public static class SessionResponse {
	        private Date userCheckedIn;
	        private Date userCheckedOut;
	        private String checkinAddress;
	        private String checkoutAddress;
	        private String totalTime;
	    }

		
	}
	

