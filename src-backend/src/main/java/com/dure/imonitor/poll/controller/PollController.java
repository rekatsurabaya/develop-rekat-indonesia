package com.dure.imonitor.poll.controller;

import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.getconnected.controller.GetConnectedController;
import com.dure.imonitor.poll.model.PollModel;
import com.dure.imonitor.poll.request.AddPollRequest;
import com.dure.imonitor.poll.request.GetAllPollsRequest;
import com.dure.imonitor.poll.request.GetAnalyticsRequest;
import com.dure.imonitor.poll.request.PollReplyRequest;
import com.dure.imonitor.poll.request.UpdatePollRequest;
import com.dure.imonitor.poll.response.ExcelForPollResponse;
import com.dure.imonitor.poll.response.GetAllPollsResponse;
import com.dure.imonitor.poll.response.GetAnalyticsResponse;
import com.dure.imonitor.poll.response.PollReplyResponse;
import com.dure.imonitor.poll.service.PollService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1.0/poll")
public class PollController {
	private static final Logger logger = LogManager.getLogger(GetConnectedController.class);

	@Autowired
	PollService pollService;

	@PostMapping("/addPoll")
	public ResponseDTO<PollModel> addPoll( // @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddPollRequest addPollRequest, HttpServletResponse httpServletResponse) {

		logger.info("PollController - Inside addPoll method");

		ResponseDTO<PollModel> responseDTO = new ResponseDTO<PollModel>();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(pollService.addPoll(addPollRequest, userDTO));
			responseDTO.setMessage("Poll added successfully");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/updatePoll")
	public ResponseDTO<String> updatePoll(@RequestBody @Valid UpdatePollRequest updatePollRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("PollController - Inside updatePoll method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(pollService.updatePoll(updatePollRequest, userDTO));
			responseDTO.setMessage("Poll updated successfully");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	 @PostMapping("/pollReply")
	    public ResponseDTO<PollReplyResponse> pollReply(@RequestBody PollReplyRequest pollReplyRequest,
	                                                                          HttpServletResponse httpServletResponse) {

	        logger.info("PollController - Inside pollReply method");

	        ResponseDTO<PollReplyResponse> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(pollService.pollReply(pollReplyRequest, userDTO));
	            responseDTO.setMessage("");
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }

		@PostMapping("/getAllPolls")
		public ResponseDTO<List<GetAllPollsResponse>> getAllPolls(@RequestBody @Valid GetAllPollsRequest getAllPollsRequest,
				HttpServletResponse httpServletResponse) {

			logger.info("PollController - Inside getAllPolls method");

			ResponseDTO<List<GetAllPollsResponse>> responseDTO = new ResponseDTO<List<GetAllPollsResponse>>();
			int httpStatusCode;

			UserDTO userDTO = new UserDTO();

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(pollService.getAllPolls(getAllPollsRequest, userDTO));
				responseDTO.setMessage("All polls fetched successfully");
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		@PostMapping("/getAnalytics")
		public ResponseDTO<List<GetAnalyticsResponse>> getAnalytics(@RequestBody @Valid GetAnalyticsRequest getAnalyticsRequest,
				HttpServletResponse httpServletResponse) {

			logger.info("PollController - Inside getAllPolls method");

			ResponseDTO<List<GetAnalyticsResponse>> responseDTO = new ResponseDTO<List<GetAnalyticsResponse>>();
			int httpStatusCode;

			UserDTO userDTO = new UserDTO();

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(pollService.getAnalytics(getAnalyticsRequest, userDTO));
				responseDTO.setMessage("All polls details fetched successfully");
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		
		@PostMapping("/generateExcelForPoll")
		public ResponseDTO<ExcelForPollResponse> generateExcelForPoll(@RequestBody @Valid GetAnalyticsRequest getAnalyticsRequest,
				HttpServletResponse httpServletResponse) {

			logger.info("PollController - Inside getAllPolls method");

			ResponseDTO<ExcelForPollResponse> responseDTO = new ResponseDTO<ExcelForPollResponse>();
			int httpStatusCode;

			UserDTO userDTO = new UserDTO();

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(pollService.generateExcelForPoll(getAnalyticsRequest, userDTO));
				responseDTO.setMessage("Excel Generated Successfully");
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
