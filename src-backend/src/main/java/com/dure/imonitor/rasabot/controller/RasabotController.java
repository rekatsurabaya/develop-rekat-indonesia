package com.dure.imonitor.rasabot.controller;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.rasabot.model.CmsTags;
import com.dure.imonitor.rasabot.request.AddCMSTagsRequest;
import com.dure.imonitor.rasabot.request.CaseFeedbackRequest;
import com.dure.imonitor.rasabot.request.ChangeBroadcastStatusRequest;
import com.dure.imonitor.rasabot.request.ChatAnalysisRequest;
import com.dure.imonitor.rasabot.request.DeactivateReminderRequest;
import com.dure.imonitor.rasabot.request.ExecuteBotDataJobRequest;
import com.dure.imonitor.rasabot.request.GetBubbleDashboardChartsDataRequest;
import com.dure.imonitor.rasabot.request.GetCMSTagsByContentIdRequest;
import com.dure.imonitor.rasabot.request.GetCMSTagsRequest;
import com.dure.imonitor.rasabot.request.GetCaseSurveyInfoRequest;
import com.dure.imonitor.rasabot.request.GetChitChatBotCountRequest;
import com.dure.imonitor.rasabot.request.GetChitChatBotDataRequest;
import com.dure.imonitor.rasabot.request.GetDashboardChartsDataRequest;
import com.dure.imonitor.rasabot.request.GetMonthDashboardChartDataRequest;
import com.dure.imonitor.rasabot.request.GetMontlyModuleWiseUsageDataRequest;
import com.dure.imonitor.rasabot.request.GetReminderRequest;
import com.dure.imonitor.rasabot.request.GetWeeklyDashboardChartDataRequest;
import com.dure.imonitor.rasabot.request.RasaUserListRequest;
import com.dure.imonitor.rasabot.request.UpdateCMSTagsRequest;
import com.dure.imonitor.rasabot.request.UserChatRequest;
import com.dure.imonitor.rasabot.response.ChatAnalysisResponse;
import com.dure.imonitor.rasabot.response.GetBubbleDashboardChartsDataResponse;
import com.dure.imonitor.rasabot.response.GetCMSTagsResponse;
import com.dure.imonitor.rasabot.response.GetCaseSurveyInfoResponse;
import com.dure.imonitor.rasabot.response.GetChitChatBotDataResponse;
import com.dure.imonitor.rasabot.response.GetMontlyModuleWiseUsageDataResponse;
import com.dure.imonitor.rasabot.response.GetReminderResponse;
import com.dure.imonitor.rasabot.response.GetWeeklyDashboardChartDataResponse;
import com.dure.imonitor.rasabot.response.GetWeeklyUserUsageResponse;
import com.dure.imonitor.rasabot.response.RasaUserChatResponse;
import com.dure.imonitor.rasabot.response.RasaUserListResponse;
import com.dure.imonitor.rasabot.response.UserChatResponse;
import com.dure.imonitor.rasabot.service.RasabotService;
import com.dure.imonitor.user.dto.UserDTO;
import com.mongodb.BasicDBObject;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import net.sf.json.JSONArray;


@RestController
@RequestMapping(value = { "/v1.0/rasabot" })
public class RasabotController {
	private static final Logger logger = LogManager.getLogger(RasabotController.class);
	
	@Autowired
	RasabotService rasabotService;
	
	@PostMapping("/getCaseSurveyInfo")
	public ResponseDTO<GetCaseSurveyInfoResponse> getCaseSurveyInfoResponse(
			@RequestBody @Valid GetCaseSurveyInfoRequest getCaseSurveyInfoRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("RasabotController - Inside getCaseSurveyInfo method");

		ResponseDTO<GetCaseSurveyInfoResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(rasabotService.getCaseSurveyInfo(getCaseSurveyInfoRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_GET_CASE_SURVEY_INFO_FOR_RASA);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/userChatDetails")
	public ResponseDTO<List<RasaUserChatResponse>> userChatDetails(@RequestBody  UserChatRequest userChatRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("RasabotController - Inside userChatDetails method");

		ResponseDTO<List<RasaUserChatResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(rasabotService.userChatDetails(userChatRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.USER_CHAT_DETAILS_RETRIEVED);
			httpStatusCode = HttpStatus.OK.value();
 
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/saveCaseFeedback")
	public ResponseDTO<String> saveCaseFeedback(@RequestBody  CaseFeedbackRequest caseFeedbackRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("RasabotController - Inside saveCaseFeedback method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(rasabotService.saveCaseFeedback(caseFeedbackRequest,userDTO));
			responseDTO.setMessage("Review Submitted Successfully");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/rasaUserList")
	public ResponseDTO<List<RasaUserListResponse>> rasaUserList(@RequestBody RasaUserListRequest rasaUserListRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("RasabotController - Inside rasaUserList method");

		ResponseDTO<List<RasaUserListResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(rasabotService.rasaUserList(rasaUserListRequest, userDTO));
			responseDTO.setMessage("User List retrieved successfully Successfully");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/ChangeBroadcastStatus")
	public ResponseDTO<String> ChangeBroadcastStatus(@RequestBody  ChangeBroadcastStatusRequest changeBroadcastStatusRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("RasabotController - Inside ChangeBroadcastStatus method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(rasabotService.ChangeBroadcastStatus(changeBroadcastStatusRequest,userDTO));
			responseDTO.setMessage("Status changed Successfully");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}


	@PostMapping("/chatAnalysis")
	public ResponseDTO<List<ChatAnalysisResponse>> chatAnalysis(@RequestBody ChatAnalysisRequest chatAnalysisRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("RasabotController - Inside chatAnalysis method");

		ResponseDTO<List<ChatAnalysisResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(rasabotService.chatAnalysis(chatAnalysisRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.CHAT_ANALYSIS_RETRIEVED_SUCCESSFULLY);
			httpStatusCode = HttpStatus.OK.value();
 
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/ReportGeneration")
	public ResponseDTO<UserChatResponse> reportGeneration(@RequestBody  UserChatRequest userChatRequest,HttpServletRequest request,
			HttpServletResponse httpServletResponse) {

		logger.info("RasabotController - Inside reportGeneration method");

		ResponseDTO<UserChatResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			String contextPath=request.getSession().getServletContext().getRealPath("/");
			responseDTO.setData(rasabotService.reportGeneration(userChatRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.REPORT_GENERATION_SUCCESS);
			httpStatusCode = HttpStatus.OK.value();
 
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getReminderList")
	public ResponseDTO<GetReminderResponse> getReminderList(
			@RequestBody  GetReminderRequest getReminderRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("RasabotController - Inside getReminderList method");

		ResponseDTO<GetReminderResponse> responseDTO = new ResponseDTO<GetReminderResponse>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(rasabotService.getReminderList(getReminderRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MISSED_REMINDER_NOTIFICATION);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/deactivateReminder")
	public ResponseDTO<String> deactivateReminder(
			@RequestBody  DeactivateReminderRequest deactivateReminderRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("RasabotController - Inside deactivateReminder method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(rasabotService.deactivateReminder(deactivateReminderRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.DEACTIVATE_REMINDER);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/addCMSTags")
    public ResponseDTO<String> addCMSTags(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid AddCMSTagsRequest addCMSTagsRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("RasabotController - Inside addCMSTags method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(rasabotService.addCMSTags(addCMSTagsRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.ADD_CMS_TAGS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/updateCMSTags")
    public ResponseDTO<String> updateCMSTags(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid UpdateCMSTagsRequest updateCMSTagsRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("RasabotController - Inside updateCMSTags method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(rasabotService.updateCMSTags(updateCMSTagsRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.UPDATE_CMS_TAGS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/getCMSTags")
    public ResponseDTO <GetCMSTagsResponse> getCMSTags(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid GetCMSTagsRequest getCMSTagsRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("RasabotController - Inside getCMSTags method");

        ResponseDTO<GetCMSTagsResponse> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(rasabotService.getCMSTags(getCMSTagsRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.GET_CMS_TAGS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/getAllCMSTagsByCommunityId")
    public ResponseDTO<List<CmsTags>> getAllCMSTagsByCommunityId(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid GetCMSTagsByContentIdRequest getCMSTagsByContentIdRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("RasabotController - Inside getAllCMSTagsByCommunityId method");

        ResponseDTO<List<CmsTags>> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(rasabotService.getAllCMSTagsByCommunityId(getCMSTagsByContentIdRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.GET_CMS_TAGS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/getDashboardChartsData")
    public ResponseDTO<JSONArray> getDashboardChartsData(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid GetDashboardChartsDataRequest getDashboardChartsDataRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("RasabotController - Inside getDashboardChartsData method");

        ResponseDTO<JSONArray> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(rasabotService.getDashboardChartsData(getDashboardChartsDataRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.GET_DASHBOARD_CHARTS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    
    @PostMapping("/getBubbleDashboardChartsData")
    public ResponseDTO<GetBubbleDashboardChartsDataResponse> getBubbleDashboardChartsData(//@RequestHeader(value = "accessToken") String accessToken,
    		  @RequestBody GetBubbleDashboardChartsDataRequest getBubbleDashboardChartsDataRequest ,HttpServletResponse httpServletResponse) {

        logger.info("RasabotController - Inside getBubbleDashboardChartsData method");

        ResponseDTO<GetBubbleDashboardChartsDataResponse> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(rasabotService.getBubbleDashboardChartsData(getBubbleDashboardChartsDataRequest,userDTO));
            responseDTO.setMessage(DashboardMessages.GET_DASHBOARD_CHARTS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    
    @PostMapping("/getWeeklyDashboardChartData")
    public ResponseDTO<GetWeeklyDashboardChartDataResponse> getWeeklyDashboardChartData(//@RequestHeader(value = "accessToken") String accessToken,
    		  @RequestBody GetWeeklyDashboardChartDataRequest getWeeklyDashboardChartDataRequest ,HttpServletResponse httpServletResponse) {

        logger.info("RasabotController - Inside getWeeklyDashboardChartData method");

        ResponseDTO<GetWeeklyDashboardChartDataResponse> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(rasabotService.getWeeklyDashboardChartData(getWeeklyDashboardChartDataRequest,userDTO));
            responseDTO.setMessage(DashboardMessages.GET_DASHBOARD_CHARTS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/executeBotDataJob")
	public ResponseDTO<String> executeBotDataJob(@RequestBody ExecuteBotDataJobRequest executeBotDataJobRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("RasabotController - Inside executeBotDataJob method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(rasabotService.executeBotDataJob(executeBotDataJobRequest, userDTO));
			responseDTO.setMessage("Job executed Successfully");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
    
    @PostMapping("/getWeeklyDashboardChartDataChannelWise")
    public ResponseDTO<GetWeeklyDashboardChartDataResponse> getWeeklyDashboardChartDataChannelWise(//@RequestHeader(value = "accessToken") String accessToken,
    		  @RequestBody GetWeeklyDashboardChartDataRequest getWeeklyDashboardChartDataRequest ,HttpServletResponse httpServletResponse) {

        logger.info("RasabotController - Inside getWeeklyDashboardChartData method");

        ResponseDTO<GetWeeklyDashboardChartDataResponse> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(rasabotService.getWeeklyDashboardChartDataChannelWise(getWeeklyDashboardChartDataRequest,userDTO));
            responseDTO.setMessage(DashboardMessages.GET_DASHBOARD_CHARTS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    
    @PostMapping("/synchWeeklyDashboardChartDataChannelWiseUsingFirebase")
    public ResponseDTO<GetWeeklyDashboardChartDataResponse> synchWeeklyDashboardChartDataChannelWiseUsingFirebase(//@RequestHeader(value = "accessToken") String accessToken,
    		  @RequestBody GetWeeklyDashboardChartDataRequest getWeeklyDashboardChartDataRequest ,HttpServletResponse httpServletResponse) {

        logger.info("RasabotController - Inside getWeeklyDashboardChartData method");

        ResponseDTO<GetWeeklyDashboardChartDataResponse> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(rasabotService.synchWeeklyDashboardChartDataChannelWiseUsingFirebase(getWeeklyDashboardChartDataRequest,userDTO));
            responseDTO.setMessage(DashboardMessages.GET_DASHBOARD_CHARTS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/getWeeklyUserUsageData")
    public ResponseDTO<GetWeeklyUserUsageResponse> getWeeklyUserUsageData(//@RequestHeader(value = "accessToken") String accessToken,
    		  @RequestBody GetWeeklyDashboardChartDataRequest getWeeklyDashboardChartDataRequest ,HttpServletResponse httpServletResponse) {

        logger.info("RasabotController - Inside getWeeklyDashboardChartData method");

        ResponseDTO<GetWeeklyUserUsageResponse> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(rasabotService.getWeeklyUserUsageData(getWeeklyDashboardChartDataRequest,userDTO));
            responseDTO.setMessage(DashboardMessages.GET_DASHBOARD_CHARTS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/getDayWiseUsersandReportedUser")
    public ResponseDTO<Map<String, List<Map<String, Integer>>>> getDayWiseUsersandReportedUser(//@RequestHeader(value = "accessToken") String accessToken,
    		  @RequestBody GetMonthDashboardChartDataRequest getMonthDashboardChartDataRequest ,HttpServletResponse httpServletResponse) {

        logger.info("RasabotController - Inside getDayWiseUsersandReportedUser method");

        ResponseDTO<Map<String, List<Map<String, Integer>>>> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(rasabotService.getDayWiseData(getMonthDashboardChartDataRequest,userDTO));
            responseDTO.setMessage(DashboardMessages.GET_DASHBOARD_CHARTS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    
    @PostMapping("/getChitChatBotData")
    public ResponseDTO<GetChitChatBotDataResponse> getChitChatBotData(//@RequestHeader(value = "accessToken") String accessToken,
    		  @RequestBody GetChitChatBotDataRequest getChitChatBotDataRequest ,HttpServletResponse httpServletResponse) {

        logger.info("RasabotController - Inside getDayWiseUsersandReportedUser method");

        ResponseDTO<GetChitChatBotDataResponse> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(rasabotService.getChitChatBotData(getChitChatBotDataRequest,userDTO));
            responseDTO.setMessage(DashboardMessages.GET_DASHBOARD_CHARTS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    @PostMapping("/getChannelwiseChatCount")
    public ResponseDTO<List<BasicDBObject>> getChannelWiseChatCount(@RequestBody GetChitChatBotCountRequest getChitChatBotcountRequest,HttpServletResponse httpServletResponse) {

        logger.info("RasabotController - Inside getChannelWiseCount method");

        ResponseDTO< List<BasicDBObject>> responseDTO = new ResponseDTO();

        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

        	responseDTO.setData(rasabotService.getChannelWiseChatCount(getChitChatBotcountRequest,userDTO));
        	responseDTO.setMessage(DashboardMessages.GET_DASHBOARD_CHARTS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }


    
    
 
    @PostMapping("/getChannelwiseCountbyMap")
    public Map<String, Integer> getChannelWiseCountbyMap() {
    	return rasabotService.getChannelwiseCountusingMap();
    	

    }
    
    
    @PostMapping("/getMontlyModuleWiseUsageData")
    public ResponseDTO<GetMontlyModuleWiseUsageDataResponse> getMontlyModuleWiseUsageData(//@RequestHeader(value = "accessToken") String accessToken,
    		  @RequestBody GetMontlyModuleWiseUsageDataRequest getMontlyModuleWiseUsageDataRequest ,HttpServletResponse httpServletResponse) {

        logger.info("RasabotController - Inside getMontlyModuleWiseUsageData method");

        ResponseDTO<GetMontlyModuleWiseUsageDataResponse> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(rasabotService.getMontlyModuleWiseUsageData(getMontlyModuleWiseUsageDataRequest,userDTO));
            responseDTO.setMessage(DashboardMessages.GET_DASHBOARD_CHARTS);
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