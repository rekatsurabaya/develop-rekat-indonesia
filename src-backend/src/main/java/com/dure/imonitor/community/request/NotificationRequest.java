package com.dure.imonitor.community.request;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class NotificationRequest {

	@NotEmpty (message = "CommunityId cannot be blank")
	private String communityId;
	@JsonInclude(Include.NON_NULL)
	private String messageBody;
	@JsonInclude(Include.NON_NULL)
	private List<String> channelTypes = new ArrayList<String>();
}
