package com.dure.imonitor.poll.service;

import java.util.List;

import com.dure.imonitor.poll.model.PollModel;
import com.dure.imonitor.poll.request.AddPollRequest;
import com.dure.imonitor.poll.request.GetAllPollsRequest;
import com.dure.imonitor.poll.request.GetAnalyticsRequest;
import com.dure.imonitor.poll.request.PollReplyRequest;
import com.dure.imonitor.poll.request.UpdatePollRequest;
import com.dure.imonitor.poll.response.ExcelForPollResponse;
import com.dure.imonitor.poll.response.GetAllPollsResponse;
import com.dure.imonitor.poll.response.GetAnalyticsResponse;
import com.dure.imonitor.poll.response.PollReplyResponse;
import com.dure.imonitor.user.dto.UserDTO;

public interface PollService {
	
	public PollModel addPoll(AddPollRequest addPollRequest, UserDTO userDTO);
	
	public String updatePoll(UpdatePollRequest updatePollRequest, UserDTO userDTO);
	
	PollReplyResponse pollReply(PollReplyRequest pollReplyRequest, UserDTO userDTO);
	
	public List<GetAllPollsResponse> getAllPolls(GetAllPollsRequest getAllPollsRequest, UserDTO userDTO);
	
	public List<GetAnalyticsResponse> getAnalytics(GetAnalyticsRequest GetAnalyticsRequest, UserDTO userDTO);
	
	ExcelForPollResponse generateExcelForPoll(GetAnalyticsRequest getAnalyticsRequest, UserDTO userDTO);

}
