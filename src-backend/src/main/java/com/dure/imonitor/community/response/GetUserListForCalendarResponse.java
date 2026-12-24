package com.dure.imonitor.community.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetUserListForCalendarResponse {
	
	private List<UserDetailsForCalendar> userCalendarDetails;

	private Integer currentPage;
	
	private Long totalItems;
	
	private Integer totalPages;
	
}
