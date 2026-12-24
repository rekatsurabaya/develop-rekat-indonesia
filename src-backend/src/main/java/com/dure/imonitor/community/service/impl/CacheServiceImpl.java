package com.dure.imonitor.community.service.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import com.dure.imonitor.community.request.DeleteCacheMapRequest;
import com.dure.imonitor.community.service.CacheService;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.user.dto.UserDTO;

@Service
public class CacheServiceImpl implements CacheService {

	private static final Logger logger = LogManager.getLogger(CacheServiceImpl.class);

	
	@Override
	public String deleteCacheMap(DeleteCacheMapRequest deleteCacheMapRequest, UserDTO userDTO) {

		logger.info("CacheServiceImpl - Inside deleteCacheMap method");
		try {

			//cacheUtils.deleteCacheMap(deleteCacheMapRequest.getCacheMapName());
			
			return AppMessages.MSG_CACHEMAP_DELETED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

}
