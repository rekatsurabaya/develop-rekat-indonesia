package com.dure.imonitor.community.controller;

import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.community.request.DeleteCacheMapRequest;
import com.dure.imonitor.community.service.CacheService;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/v1.0/cache")
public class CacheController {

	private static final Logger logger = LogManager.getLogger(CacheController.class);

	@Autowired
	CacheService cacheService;

	// TODO: Need to uncomment once Token is Generated
	/*
	 * @Autowired private TokenManager tokenManager;
	 */

	@PostMapping("/deleteCacheMap")
	public ResponseDTO<String> deleteCacheMap(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody DeleteCacheMapRequest deleteCacheMapRequest, HttpServletResponse httpServletResponse) {

		logger.info("CacheController - Inside deleteCacheMap method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cacheService.deleteCacheMap(deleteCacheMapRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_CACHEMAP_DELETED);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

}
