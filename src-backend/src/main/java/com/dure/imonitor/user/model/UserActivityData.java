package com.dure.imonitor.user.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document (collection = "userActivity_Data")
public class UserActivityData  {
	
@Id
private String id;
	private String communityId;
	private Long userId;
	private String userName;
	private Date userCheckedIn;
	private Date userCheckedOut;
	private Date createdDate;
	private String totalTime;
	private String checkinAddress;
	private String checkoutAddress;
	private Boolean autoCheckOut=Boolean.FALSE;
	
	private Double effectiveHours;   // e.g. 2.50 hours

	 // NEW: every check-in/checkout AFTER the first one, for the same day
    private List<SessionEntry> sessions = new ArrayList<>();
    
	public UserActivityData(String communityId, Long userId, String userName, Date userCheckedIn, Date userCheckedOut,
			Date createdDate, String totalTime,String checkinAddress ,String checkoutAddress) {
		super();
		this.communityId = communityId;
		this.userId = userId;
		this.userName = userName;
		this.userCheckedIn = userCheckedIn;
		this.userCheckedOut = userCheckedOut;
		this.createdDate = createdDate;
		this.totalTime = totalTime;
		this.checkinAddress = checkinAddress;
		this.checkoutAddress = checkoutAddress;
	}


	public UserActivityData() {
		// TODO Auto-generated constructor stub
	}


    @Data
    public static class SessionEntry {
        private Date userCheckedIn;
        private Date userCheckedOut;
        private String checkinAddress;
        private String checkoutAddress;
        private Double effectiveHours;
        private Boolean autoCheckOut = Boolean.FALSE;

        public SessionEntry() {}

        public SessionEntry(Date userCheckedIn, String checkinAddress) {
            this.userCheckedIn = userCheckedIn;
            this.checkinAddress = checkinAddress;
            this.autoCheckOut = Boolean.FALSE;
        }
    }


	
}
