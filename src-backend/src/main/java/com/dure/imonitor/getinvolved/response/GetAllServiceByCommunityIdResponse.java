package com.dure.imonitor.getinvolved.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetAllServiceByCommunityIdResponse extends GetServiceByCommunityIdResponse {

	private List<GetQuestionsByServiceResponse> getQuestionsByServiceResponseList;

}
