package com.dure.imonitor.user.dto;

import java.util.Map;

public record CommunityAggregationResponse(
        Map<String, Map<String, Long>> countsByCommunity
) {}