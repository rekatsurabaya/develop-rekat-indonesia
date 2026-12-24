package com.dure.imonitor.community.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class DeleteCacheMapRequest {

	@NotEmpty(message = "CacheMapName cannot be blank")
	private String cacheMapName;

}
