package com.dure.imonitor.user.dto;

import java.util.List;

public record CommunityQuestionAggregationRequest(    
		
		 List<String> communityIds,
		
        String commonIdentifier
) {}
