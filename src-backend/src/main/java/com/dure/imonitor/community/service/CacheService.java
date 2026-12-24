package com.dure.imonitor.community.service;

import com.dure.imonitor.community.request.DeleteCacheMapRequest;
import com.dure.imonitor.user.dto.UserDTO;

public interface CacheService {

	String deleteCacheMap(DeleteCacheMapRequest deleteCacheMapRequest, UserDTO userDTO);
}
