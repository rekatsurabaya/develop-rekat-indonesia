package com.dure.imonitor.community.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetUserAdherenceResponse {

	private Long questionId;
	
	private String questionName;

	private List<Object> response;
	
	private String comments;

}
