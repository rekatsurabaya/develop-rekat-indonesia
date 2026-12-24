package com.dure.imonitor.cases.controller;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import jakarta.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.cases.model.MappedCommunityCountry;
import com.dure.imonitor.cases.request.DisruptionRequest;
import com.dure.imonitor.cases.response.OverAllDisruptionResponse;
import com.dure.imonitor.cases.service.impl.DisruptionAcrossCommunitiesImpl;
import com.dure.imonitor.cases.service.impl.MergedCountryServerDisruption;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.user.dto.UserDTO;

@RestController
@RequestMapping("/v1.0/disruption")
public class DisruptionAcrossCommunitiesController {

	private static final Logger logger = LogManager.getLogger(DisruptionAcrossCommunitiesController.class);

	@Autowired
	DisruptionAcrossCommunitiesImpl disruptionAcrossCommunitiesImpl;
//	
	@Autowired
	MergedCountryServerDisruption mergedCountryServerDisruption;
	

	@GetMapping("/mappedCommunities")
	public ResponseDTO<List<MappedCommunityCountry>> mappedCommunities(
			HttpServletResponse httpServletResponse) {

		logger.info("DisruptionAcrossCommunitiesController - Inside mappedCommunities method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<MappedCommunityCountry>> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(disruptionAcrossCommunitiesImpl.mappedCommunities());
			responseDTO.setMessage("Retrived Community List");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/disruptionResponse")
	public ResponseDTO<OverAllDisruptionResponse> distruptionResponse(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody DisruptionRequest request,
			HttpServletResponse httpServletResponse) {

		logger.info("DisruptionAcrossCommunitiesController - Inside distruptionResponse method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<OverAllDisruptionResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(disruptionAcrossCommunitiesImpl.distruptionResponse(request, userDTO));
			responseDTO.setMessage(" Responses over Survey Question ");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getCountByCountry")
	public ResponseDTO<Map<String, Long>> getCountByCountry(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody DisruptionRequest request,
			HttpServletResponse httpServletResponse) {

		logger.info("DisruptionAcrossCommunitiesController - Inside distruptionResponse method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<Map<String, Long>> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(disruptionAcrossCommunitiesImpl.getCountByCountry(request, userDTO));
			responseDTO.setMessage(" Responses over Survey Question ");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/disruptionResponseMerged")
	public ResponseDTO<OverAllDisruptionResponse> disruptionResponseMerged(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody DisruptionRequest request,
			HttpServletResponse httpServletResponse) {

		logger.info("DisruptionAcrossCommunitiesController - Inside Merged distruptionResponse method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<OverAllDisruptionResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(mergedCountryServerDisruption.getMergedDisruptionData(request));
			responseDTO.setMessage(" Responses over Survey Question ");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getCountByCountryMerged")
	public ResponseDTO<Map<String, Long>> getCountByCountryMerged(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody DisruptionRequest request,
			HttpServletResponse httpServletResponse) {

		logger.info("DisruptionAcrossCommunitiesController - Inside Merged distruptionResponse method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<Map<String, Long>> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(mergedCountryServerDisruption.getMergedCountByCountry(request));
			responseDTO.setMessage(" Responses over Survey Question ");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/ageGenderResponse")
	public ResponseDTO<OverAllDisruptionResponse> ageGenderResponse(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody DisruptionRequest request,
			HttpServletResponse httpServletResponse) {

		logger.info("DisruptionAcrossCommunitiesController - Inside distruptionResponse method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<OverAllDisruptionResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(disruptionAcrossCommunitiesImpl.ageGenderResponse(request));
			responseDTO.setMessage(" Responses over Survey Question ");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/pledgeQuestionResponse")
	public ResponseDTO<List<Map<String, Object>>> pledgeQuestionResponse(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody DisruptionRequest request,
			HttpServletResponse httpServletResponse) {

		logger.info("DisruptionAcrossCommunitiesController - Inside distruptionResponse method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<Map<String, Object>>> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(disruptionAcrossCommunitiesImpl.pledgeQuestionResponse(request));
			responseDTO.setMessage(" Responses over Survey Question ");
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
