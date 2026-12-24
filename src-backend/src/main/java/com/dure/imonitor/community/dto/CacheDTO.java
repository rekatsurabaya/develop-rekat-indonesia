package com.dure.imonitor.community.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CacheDTO {
    private String communityId;
    private String cacheProvider;
    private boolean fromCache = true;
}
