package com.dure.imonitor.social.controller;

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

import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.social.repos.ChatBotRepository;
import com.dure.imonitor.social.request.AddCalendarReminderForRasaBotRequest;
import com.dure.imonitor.social.request.GetCalendarReminderForRasaBotByApplicantIdRequest;
import com.dure.imonitor.social.response.GetCalendarReminderForRasaBotByApplicantIdResponse;
import com.dure.imonitor.social.response.GetChildDataForContentForBotResponse;
import com.dure.imonitor.social.response.GetCommunityListForBotResponse;
import com.dure.imonitor.social.response.GetComponentDetailsForBotResponse;
import com.dure.imonitor.social.response.GetContentDataUsingComponentForBotResponse;
import com.dure.imonitor.social.response.GetExtensionDataForContentForBotResponse;
import com.dure.imonitor.social.response.GetLanguageListUsingCommunityForBotResponse;
import com.dure.imonitor.social.response.GetQuestionListUsingSurveySectionNameResponse;
import com.dure.imonitor.social.response.GetRegistrationOnboardingQuestionResponse;
import com.dure.imonitor.social.response.GetRegistrationOnboardingSingleQuestionResponse;
import com.dure.imonitor.social.response.GetSectionListUsingSurveyNameResponse;
import com.dure.imonitor.social.response.GetServiceListUsingCommunityidResponse;
import com.dure.imonitor.social.response.GetServiceSingleQuestionResponse;
import com.dure.imonitor.social.response.GetSurveyListUsingCommunityidResponse;
import com.dure.imonitor.social.response.GetSurveySingleQuestionResponse;
import com.dure.imonitor.social.service.ChatbotService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;


@RestController
@RequestMapping(value = { "/v1.0/channel/" })
public class ChatbotMessengerController {

	private static final Logger logger = LogManager.getLogger(ChatbotMessengerController.class);

	@Autowired
	ChatBotRepository chatbotRepo;

	@Autowired
	ChatbotService chatbotService;

	// To save the messenger user & their respective reports
	@PostMapping("/surveySubmission")
	public ResponseDTO<String> surveySubmission(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody final String requestParameters, HttpServletResponse httpServletResponse) {
		{

			logger.info("ChatbotMessengerController - Inside surveySubmissionUsingMessanger method");
			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<String> responseDTO = new ResponseDTO<String>();

			int httpStatusCode;

			if (requestParameters != null && !requestParameters.isEmpty()) {
				logger.info("Input parameters :" + requestParameters);
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(chatbotService.surveySubmission(requestParameters, userDTO));
					responseDTO.setMessage(AppMessages.MSG_ADDED_CASESET_SURVEY);
					httpStatusCode = HttpStatus.OK.value();
				} else {

					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}
			} else {
				logger.info("empty input parameters");
				responseDTO.setData("Failure");
				responseDTO.setMessage("Failure");
				httpStatusCode = HttpStatus.OK.value();
				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);
			}
			return responseDTO;

		}

	}
	
	@PostMapping("/getCommunityListForBot")
	public ResponseDTO<String> getCommunityListForBot(
			@RequestBody final String requestParameters, HttpServletResponse httpServletResponse) {

		logger.info("ChatbotMessengerController - Inside getCommunityListForBot method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();
		if (requestParameters != null && !requestParameters.isEmpty()) {
			logger.info("Input parameters :" + requestParameters);

		if (Objects.nonNull(userDTO)) {

			GetCommunityListForBotResponse responseString  = chatbotService.getCommunityListForBot(requestParameters,userDTO);
			responseDTO.setData(null);
			responseDTO.setMessage(responseString.getGetCommunityList());
			responseDTO.setSuggested_replies(responseString.getCountOfCommunities());
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		}
		else {
			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}
		return responseDTO;

	}
	
	
	@PostMapping("/getLanguageListUsingCommunityForBot")
	public ResponseDTO<String> getLanguageListUsingCommunityForBot(
			@RequestBody final String requestParameters, HttpServletResponse httpServletResponse) {

		logger.info("ChatbotMessengerController - Inside getLanguageListUsingCommunityForBot method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();
		if (requestParameters != null && !requestParameters.isEmpty()) {
			logger.info("Input parameters :" + requestParameters);

		if (Objects.nonNull(userDTO)) {

			GetLanguageListUsingCommunityForBotResponse responseString  = chatbotService.getLanguageListUsingCommunityForBot(requestParameters,userDTO);
			responseDTO.setData(null);
			responseDTO.setMessage(null);
			responseDTO.setSuggested_replies(responseString.getLanguageList());
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		}
		else {
			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}
		return responseDTO;

	}
	
	
	@PostMapping("/getSurveyListUsingCommunityidForBot")
	public ResponseDTO<String> getSurveyListUsingCommunityid(
			@RequestBody final String requestParameters, HttpServletResponse httpServletResponse) {

		logger.info("ChatbotMessengerController - Inside getSurveyListUsingCommunityidForBot method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();
		if (requestParameters != null && !requestParameters.isEmpty()) {
			logger.info("Input parameters :" + requestParameters);

		if (Objects.nonNull(userDTO)) {

			GetSurveyListUsingCommunityidResponse getSurveyListUsingCommunityid  = chatbotService.getSurveyListUsingCommunityidForBot(requestParameters,userDTO);
			responseDTO.setData(null);
			responseDTO.setMessage(getSurveyListUsingCommunityid.getResponseString());
			responseDTO.setSuggested_replies(getSurveyListUsingCommunityid.getSurveyNames());
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		}
		else {
			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}
		return responseDTO;

	}
	
	
	
	@PostMapping("/getSectionListUsingSurveyNameForBot")
	public ResponseDTO<String> getSectionListUsingSurveyName(
			@RequestBody final String requestParameters, HttpServletResponse httpServletResponse) {

		logger.info("ChatbotMessengerController - Inside getSectionListUsingSurveyName method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();
		if (requestParameters != null && !requestParameters.isEmpty()) {
			logger.info("Input parameters :" + requestParameters);

		if (Objects.nonNull(userDTO)) {

			GetSectionListUsingSurveyNameResponse getSectionListUsingSurveyName  = chatbotService.getSectionListUsingSurveyName(requestParameters,userDTO);
			responseDTO.setData(null);
			responseDTO.setMessage(getSectionListUsingSurveyName.getResponseString());
			responseDTO.setSuggested_replies(getSectionListUsingSurveyName.getSectionNames());
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		}
		else {
			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}
		return responseDTO;

	}
	
	@PostMapping("/getQuestionListUsingSurveySectionName")
	public ResponseDTO<String> getQuestionListUsingSurveySectionName(
			@RequestBody final String requestParameters, HttpServletResponse httpServletResponse) {
	
		logger.info("ChatbotMessengerController - Inside getQuestionListUsingSurveySectionName method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();
		if (requestParameters != null && !requestParameters.isEmpty()) {
			logger.info("Input parameters :" + requestParameters);

		if (Objects.nonNull(userDTO)) {


			GetCommunityListForBotResponse responseString  = chatbotService.getCommunityListForBot(requestParameters,userDTO);
			
			responseDTO.setData(null);
			if(responseString.getGetCommunityList().contains("\r\n"))
				responseDTO.setMessage(responseString.getGetCommunityList().replace("\r\n", " "));
			else
				responseDTO.setMessage(responseString.getGetCommunityList().replace("\n", " "));
			

			GetQuestionListUsingSurveySectionNameResponse getQuestionListUsingSurveySectionNameResponse  = chatbotService.getQuestionListUsingSurveySectionName(requestParameters,userDTO);
			responseDTO.setData(null);
			responseDTO.setMessage(getQuestionListUsingSurveySectionNameResponse.getResponseString());
			responseDTO.setSuggested_replies(getQuestionListUsingSurveySectionNameResponse.getQuestionNames());

			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		}
		else {
			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}
		return responseDTO;

	}
	
	@PostMapping("/submitResponse")
	public String submitResponse(
			@RequestBody final String requestParameters, HttpServletResponse httpServletResponse) {

		logger.info("ChatbotMessengerController - Inside submitResponse method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		if (requestParameters != null && !requestParameters.isEmpty()) {
			logger.info("Input parameters :" + requestParameters);
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(chatbotService.submitResponse(requestParameters, userDTO));
				responseDTO.setMessage(AppMessages.MSG_ADDED_CASESET_SURVEY);
				httpStatusCode = HttpStatus.OK.value();
			} else {

				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}
		} else {
			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}
		return responseDTO.getData();		// getdata only

	}
	
	@PostMapping("/getSurveySingleQuestion")
	public ResponseDTO<String> getSurveySingleQuestion(
			@RequestBody final String requestParameters, HttpServletResponse httpServletResponse) {

		logger.info("ChatbotMessengerController - Inside getSurveySingleQuestion method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		if (requestParameters != null && !requestParameters.isEmpty()) {
			logger.info("Input parameters :" + requestParameters);
			if (Objects.nonNull(userDTO)) {
				GetSurveySingleQuestionResponse getSurveySingleQuestionResponse = chatbotService
						.getSurveySingleQuestion(requestParameters, userDTO);
				responseDTO.setData(null);
				responseDTO.setMessage(getSurveySingleQuestionResponse.getResponseString());
				responseDTO.setSuggested_replies(getSurveySingleQuestionResponse.getSuggestedReplies());
				httpStatusCode = HttpStatus.OK.value();
			} else {

				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}
		} else {
			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}
		return responseDTO; // getdata only

	}
	

	@PostMapping("/getComponentDetailsForBot")
	public ResponseDTO<String> getComponentDetailsForBot(
			@RequestBody final String requestParameters, HttpServletResponse httpServletResponse) {

		logger.info("ChatbotMessengerController - Inside getComponentDetailsForBot method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;
    
    if (requestParameters != null && !requestParameters.isEmpty()) {
			logger.info("Input parameters :" + requestParameters);
			if (Objects.nonNull(userDTO)) {
				GetComponentDetailsForBotResponse getComponentDetailsForBotResponse = chatbotService
						.getComponentDetailsForBot(requestParameters, userDTO);

				responseDTO.setMessage("""
						Hi! I am iMonitor NextGen, your virtual assistant.
						I am here to help you provide the following information. Also, you can report issues or take a survey.
						
						Please tell me how can I help you?\
						""");
				responseDTO.setSuggested_replies(getComponentDetailsForBotResponse.getSuggestedReplies());
				httpStatusCode = HttpStatus.OK.value();
			} else {

				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}
		} else {
			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}
		return responseDTO; // getdata only

	}
  
  @PostMapping("/getContentDataUsingComponentForBot")
	public ResponseDTO<String> getContentDataUsingComponentForBot(
			@RequestBody final String requestParameters, HttpServletResponse httpServletResponse) {

		logger.info("ChatbotMessengerController - Inside getContentDataUsingComponentForBot method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		if (requestParameters != null && !requestParameters.isEmpty()) {
			logger.info("Input parameters :" + requestParameters);
			if (Objects.nonNull(userDTO)) {
				GetContentDataUsingComponentForBotResponse getContentDataUsingComponentForBotResponse = chatbotService
						.getContentDataUsingComponentForBot(requestParameters, userDTO);

				responseDTO.setMessage(getContentDataUsingComponentForBotResponse.getResponseString());
				responseDTO.setSuggested_replies(getContentDataUsingComponentForBotResponse.getSuggestedReplies());
				httpStatusCode = HttpStatus.OK.value();
			} else {

				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}
		} else {
			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}
		return responseDTO; // getdata only

	}
  
 @PostMapping("/getExtensionDataForContentForBot")
	public ResponseDTO<String> getExtensionDataForContentForBot(
			@RequestBody final String requestParameters, HttpServletResponse httpServletResponse) {

		logger.info("ChatbotMessengerController - Inside getExtensionDataForContentForBot method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		if (requestParameters != null && !requestParameters.isEmpty()) {
			logger.info("Input parameters :" + requestParameters);
			if (Objects.nonNull(userDTO)) {
				GetExtensionDataForContentForBotResponse getExtensionDataForContentForBot = chatbotService
						.getExtensionDataForContentForBot(requestParameters, userDTO);

				responseDTO.setMessage(getExtensionDataForContentForBot.getResponseString());
				responseDTO.setSuggested_replies(getExtensionDataForContentForBot.getSuggestedReplies());
				httpStatusCode = HttpStatus.OK.value();
			} else {

				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}
		} else {
			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}
		return responseDTO; // getdata only

	}
	
	@PostMapping("/getChildDataForContentForBot")
	public ResponseDTO<String> getChildDataForContentForBot(
			@RequestBody final String requestParameters, HttpServletResponse httpServletResponse) {

		logger.info("ChatbotMessengerController - Inside getChildDataForContentForBot method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		if (requestParameters != null && !requestParameters.isEmpty()) {
			logger.info("Input parameters :" + requestParameters);
			if (Objects.nonNull(userDTO)) {
				GetChildDataForContentForBotResponse getChildDataForContentForBotResponse = chatbotService
						.getChildDataForContentForBot(requestParameters, userDTO);
				responseDTO.setData(null);
				responseDTO.setMessage(getChildDataForContentForBotResponse.getResponseString());
				responseDTO.setSuggested_replies(getChildDataForContentForBotResponse.getReplies());
				httpStatusCode = HttpStatus.OK.value();
			} else {

				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}
		} else {
			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}
		return responseDTO; // getdata only

	} 
  
  @PostMapping("/getServiceListUsingCommunityidForBot")
	public ResponseDTO<String> getServiceListUsingCommunityid(
			@RequestBody final String requestParameters, HttpServletResponse httpServletResponse) {

		logger.info("ChatbotMessengerController - Inside getServiceListUsingCommunityidForBot method");


		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;


		UserDTO userDTO = new UserDTO();
		if (requestParameters != null && !requestParameters.isEmpty()) {
			logger.info("Input parameters :" + requestParameters);

		if (Objects.nonNull(userDTO)) {

			GetServiceListUsingCommunityidResponse getServiceListUsingCommunityid  = chatbotService.getServiceListUsingCommunityidForBot(requestParameters,userDTO); 
			responseDTO.setData(null);
			responseDTO.setMessage(getServiceListUsingCommunityid.getResponseString());
			responseDTO.setSuggested_replies(getServiceListUsingCommunityid.getSurveyNames());
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		}
		else {

			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}

		return responseDTO; // getdata only

	}
	
	
	
	@PostMapping("/getServiceSingleQuestion")
	public ResponseDTO<String> getServiceSingleQuestion(
			@RequestBody final String requestParameters, HttpServletResponse httpServletResponse) {

		logger.info("ChatbotMessengerController - Inside getSurveySingleQuestion method");
    // TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		if (requestParameters != null && !requestParameters.isEmpty()) {
			logger.info("Input parameters :" + requestParameters);
			if (Objects.nonNull(userDTO)) {

				GetServiceSingleQuestionResponse getServiceSingleQuestionResponse = chatbotService
						.getServiceSingleQuestion(requestParameters, userDTO);

				responseDTO.setMessage(getServiceSingleQuestionResponse.getResponseString());
				responseDTO.setSuggested_replies(getServiceSingleQuestionResponse.getSuggestedReplies());
        httpStatusCode = HttpStatus.OK.value();
			} else {
        httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}
		} else {
			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}
		return responseDTO; // getdata only
  }
	
	
	@PostMapping("/getRegistrationQuestions")
    public ResponseDTO<String> getRegistrationQuestions( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                     @RequestBody String requestParameters,
                                                                                     HttpServletResponse httpServletResponse) {

        logger.info("ChatbotMessengerController - Inside getRegistrationQuestions method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        
		if (requestParameters != null && !requestParameters.isEmpty()) {
			logger.info("Input parameters :" + requestParameters);
			if (Objects.nonNull(userDTO)) {
			GetRegistrationOnboardingQuestionResponse getRegistrationOnboardingQuestionResponse = chatbotService.getRegistrationQuestions(requestParameters, userDTO);
			responseDTO.setMessage(getRegistrationOnboardingQuestionResponse.getMessage());
			responseDTO.setSuggested_replies(getRegistrationOnboardingQuestionResponse.getSuggestion_replies());
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }
		}else {
			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
	
	
	@PostMapping("/getRegistrationSingleQuestion")
	public ResponseDTO<String> getRegistrationSingleQuestion(
			@RequestBody final String requestParameters, HttpServletResponse httpServletResponse) {

		logger.info("ChatbotMessengerController - Inside getRegistrationSingleQuestion method");
    // TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		if (requestParameters != null && !requestParameters.isEmpty()) {
			logger.info("Input parameters :" + requestParameters);
			if (Objects.nonNull(userDTO)) {

				GetRegistrationOnboardingSingleQuestionResponse getRegistrationOnboardingSingleQuestionResponse = chatbotService
						.getRegistrationOnboardingSingleQuestion(requestParameters, userDTO);

				responseDTO.setMessage(getRegistrationOnboardingSingleQuestionResponse.getResponseString());
				responseDTO.setSuggested_replies(getRegistrationOnboardingSingleQuestionResponse.getSuggestedReplies());
        httpStatusCode = HttpStatus.OK.value();
			} else {
        httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}
		} else {
			logger.info("empty input parameters");
			responseDTO.setData("Failure");
			responseDTO.setMessage("Failure");
			httpStatusCode = HttpStatus.OK.value();
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
		}
		return responseDTO; // getdata only
  }
	
	
	
   // rasa bot Integration 
	
	
	@PostMapping("/addCalendarReminderForRasaBot")
	public ResponseDTO<String> addCalendarReminderForRasaBot(// @RequestHeader(value = "accessToken") String
																// accessToken,
			@RequestBody List<AddCalendarReminderForRasaBotRequest> addCalendarReminderForRasaBotRequest,
			HttpServletResponse httpServletResponse) {
		

			logger.info("ChatbotMessengerController - Inside addCalendarReminderForRasaBot method");
			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<String> responseDTO = new ResponseDTO<String>();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(chatbotService.addCalendarReminderForRasaBot(addCalendarReminderForRasaBotRequest, userDTO));
				responseDTO.setMessage(DashboardMessages.MSG_CALENDER_REMINDER_ADD_FOR_BOT);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;

		}
	
	
	 @PostMapping("/getCalendarReminderForRasaBotByApplicantId")
		public ResponseDTO<List<GetCalendarReminderForRasaBotByApplicantIdResponse>> getCalendarReminderForRasaBotByApplicantId( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody GetCalendarReminderForRasaBotByApplicantIdRequest getCalendarReminderForRasaBotByApplicantIdRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("GetConnectedController - Inside getCalendarReminderForRasaBotByApplicantId method");

			ResponseDTO<List<GetCalendarReminderForRasaBotByApplicantIdResponse>> responseDTO = new ResponseDTO<List<GetCalendarReminderForRasaBotByApplicantIdResponse>>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(chatbotService.getCalendarReminderForRasaBotByApplicantId(getCalendarReminderForRasaBotByApplicantIdRequest, userDTO));
				responseDTO.setMessage(DashboardMessages.MSG_CALENDER_REMINDER_GET_FOR_BOT);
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