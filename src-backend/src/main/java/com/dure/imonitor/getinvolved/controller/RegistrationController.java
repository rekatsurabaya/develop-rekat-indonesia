package com.dure.imonitor.getinvolved.controller;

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
import com.dure.imonitor.getinvolved.request.AddCommunityQuestionsRequest;
import com.dure.imonitor.getinvolved.request.AddRegistrationDependentQuestionsRequest;
import com.dure.imonitor.getinvolved.request.AddRegistrationQuestionRequest;
import com.dure.imonitor.getinvolved.request.CloneMultipleRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.request.CloneRegistrationQuestionRequest;
import com.dure.imonitor.getinvolved.request.EditCommunityQuestionByCategoryRequest;
import com.dure.imonitor.getinvolved.request.EditRegistrationDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.EditRegistrationQuestionRequest;
import com.dure.imonitor.getinvolved.request.GetCommunityCategoryQuestionByIdRequest;
import com.dure.imonitor.getinvolved.request.GetCommunityQuestionRequest;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsByQuestionIdRequest;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsForAllLanguageRequest;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.request.InactiveRegistrationDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.InactiveRegistrationQuestionRequest;
import com.dure.imonitor.getinvolved.request.RearrangeRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.response.CommunityCategoryQuestionsResponse;
import com.dure.imonitor.getinvolved.response.DeleteMatserData;
import com.dure.imonitor.getinvolved.response.GetCommunityCategoryQuestionByIdList;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsAppResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsByIdResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsByQuestionIdResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsForAllLanguageResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.getinvolved.service.RegistrationService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1.0/registration")
public class RegistrationController {

    private static final Logger logger = LogManager.getLogger(GetInvolvedController.class);


    @Autowired
    private RegistrationService registrationService;
    
    @PostMapping("/addRegistrationQuestion")
    public ResponseDTO<String> addRegistrationQuestion(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody  AddRegistrationQuestionRequest addRegistrationQuestionRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("RegistrationController - Inside addRegistrationQuestion method");

        ResponseDTO<String> responseDTO = new ResponseDTO<String>();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(registrationService.addRegistrationQuestion(addRegistrationQuestionRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_REGISTRATION_QUESTION_ADDITION);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

	@PostMapping("/addRegistrationDependentQuestions")
    public ResponseDTO<String> addRegistrationDependentQuestions(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid AddRegistrationDependentQuestionsRequest addRegistrationDependentQuestionsRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("RegistrationController - Inside addRegistrationDependentQuestions method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(registrationService.addRegistrationDependentQuestions(addRegistrationDependentQuestionsRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_REGISTRATION_DEPENDENT_QUESTION_ADDITION);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
	
	@PostMapping("/rearrangeRegistrationQuestions")
    public ResponseDTO<String> rearrangeRegistrationQuestions(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid RearrangeRegistrationQuestionsRequest rearrangeRegistrationQuestionsRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("RegistrationController - Inside rearrangeRegistrationQuestions method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(registrationService.rearrangeRegistrationQuestions(rearrangeRegistrationQuestionsRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_REGISTRATION_REARRAGE_QUESTIONS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
	@PostMapping("/inactiveRegistrationQuestion")
    public ResponseDTO<String> inactiveRegistrationQuestion(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid InactiveRegistrationQuestionRequest inactiveRegitrationQuestionRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("RegistrationController - Inside inactiveRegistrationQuestion method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(registrationService.inactiveRegistrationQuestion(inactiveRegitrationQuestionRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_REGISTRATION_QUESTION_UPDATE);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
	@PostMapping("/inactiveRegistrationDependentQuestion")
    public ResponseDTO<String> inactiveRegistrationDependentQuestion(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid InactiveRegistrationDependentQuestionRequest inactiveRegistrationDependentQuestionRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("RegistrationController - Inside inactiveRegistrationDependentQuestion method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(registrationService.inactiveRegistrationDependentQuestion(inactiveRegistrationDependentQuestionRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_REGISTRATION_DEPENDENT_QUESTION_INACTIVE);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
	
	@PostMapping("/getRegistrationQuestions")
    public ResponseDTO<List<GetRegistrationQuestionsAppResponse>> getRegistrationQuestions( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                     @RequestBody @Valid GetRegistrationQuestionsRequest getRegistrationQuestionsRequest,
                                                                                     HttpServletResponse httpServletResponse) {

        logger.info("RegistrationController - Inside getRegistrationQuestions method");

        ResponseDTO<List<GetRegistrationQuestionsAppResponse>> responseDTO = new ResponseDTO<List<GetRegistrationQuestionsAppResponse>>();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {
            responseDTO.setData(registrationService.getRegistrationQuestions(getRegistrationQuestionsRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_GET_REGISTRATION_QUESTIONS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
	
	
	@PostMapping("/getRegistrationQuestionsForDashboard")
    public ResponseDTO<List<GetRegistrationQuestionsResponse>> getRegistrationQuestionsForDashboard( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                     @RequestBody @Valid GetRegistrationQuestionsRequest getRegistrationQuestionsRequest,
                                                                                     HttpServletResponse httpServletResponse) {

        logger.info("RegistrationController - Inside getRegistrationQuestionsForDashboard method");

        ResponseDTO<List<GetRegistrationQuestionsResponse>> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {
            responseDTO.setData(registrationService.getRegistrationQuestionsForDashboard(getRegistrationQuestionsRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_GET_REGISTRATION_QUESTIONS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
	  
	@PostMapping("/getRegistrationQuestionsByQuestionId")
    public ResponseDTO<List<GetRegistrationQuestionsByQuestionIdResponse>> getRegistrationQuestionsByQuestionId( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                     @RequestBody @Valid GetRegistrationQuestionsByQuestionIdRequest getRegistrationQuestionsByQuestionIdRequest,
                                                                                     HttpServletResponse httpServletResponse) {

        logger.info("RegistrationController - Inside getRegistrationQuestionsByQuestionId method");

        ResponseDTO<List<GetRegistrationQuestionsByQuestionIdResponse>> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(registrationService.getRegistrationQuestionsByQuestionId(getRegistrationQuestionsByQuestionIdRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_GET_REGISTRATION_QUESTIONS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

	
	@PostMapping("/getRegistrationQuestionsById")
    public ResponseDTO<List<GetRegistrationQuestionsByIdResponse>> getRegistrationQuestionsById( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                     @RequestBody @Valid GetRegistrationQuestionsByQuestionIdRequest getRegistrationQuestionsByQuestionIdRequest,
                                                                                     HttpServletResponse httpServletResponse) {

        logger.info("RegistrationController - Inside getRegistrationQuestionsById method");

        ResponseDTO<List<GetRegistrationQuestionsByIdResponse>> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(registrationService.getRegistrationQuestionsById(getRegistrationQuestionsByQuestionIdRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_GET_REGISTRATION_QUESTIONS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

	
	@PostMapping("/editRegistrationQuestions")
    public ResponseDTO<String> editRegistrationQuestions(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid EditRegistrationQuestionRequest editRegistrationQuestionRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("RegistrationController - Inside editRegistrationQuestions method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(registrationService.editRegistrationQuestions(editRegistrationQuestionRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_REGISTRATION_QUESTION_UPDATE);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

	
	
	@PostMapping("/editRegistrationDependentQuestions")
    public ResponseDTO<String> editRegistrationDependentQuestions(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid EditRegistrationDependentQuestionRequest editRegistrationDependentQuestionRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("RegistrationController - Inside editRegistrationDependentQuestions method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(registrationService.editRegistrationDependentQuestions(editRegistrationDependentQuestionRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_REGISTRATION_QUESTION_UPDATE);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);        
        return responseDTO;
    }
	
	@PostMapping("/cloneRegistrationQuestions")
    public ResponseDTO<String> cloneRegistrationQuestions(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid CloneRegistrationQuestionRequest cloneRegistrationQuestionRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("RegistrationController - Inside cloneRegistrationQuestion method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(registrationService.cloneRegistrationQuestions(cloneRegistrationQuestionRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.CLONE_REGISTRATION_QUESTIONS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);        
        return responseDTO;
    }
	
	
	// Calender Remainder Question Registration
	
	 @PostMapping("/addCommunityQuestionsBasedOnCategory")
	    public ResponseDTO<String> addCommunityQuestionsBasedOnCategory(//@RequestHeader(value = "accessToken") String accessToken,
	                                             @RequestBody  AddCommunityQuestionsRequest addCommunityQuestionsRequest,
	                                             HttpServletResponse httpServletResponse) {

	        logger.info("RegistrationController - Inside addCommunityQuestionsBasedOnCategory method");

	        ResponseDTO<String> responseDTO = new ResponseDTO<String>();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(registrationService.addCommunityQuestionsBasedOnCategory(addCommunityQuestionsRequest, userDTO));
	            responseDTO.setMessage(DashboardMessages.COMMUNITY_QUESTION_ADDITION);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	 
	 
	 @PostMapping("/editCommunityQuestionByCategory")
	    public ResponseDTO<String> editCommunityQuestionByCategory(//@RequestHeader(value = "accessToken") String accessToken,
	                                             @RequestBody @Valid EditCommunityQuestionByCategoryRequest editCommunityQuestionByCategoryRequest,
	                                             HttpServletResponse httpServletResponse) {

	        logger.info("RegistrationController - Inside editCommunityQuestionByCategory method");

	        ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(registrationService.editCommunityQuestionByCategory(editCommunityQuestionByCategoryRequest, userDTO));
	            responseDTO.setMessage(DashboardMessages.COMMUNITY_QUESTION_UPDATE);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	 
	 
	 @PostMapping("/getCommunityCategoryQuestions")
	    public ResponseDTO<CommunityCategoryQuestionsResponse> getCommunityCategoryQuestions( //@RequestHeader(value = "accessToken") String accessToken,
	                                                                                     @RequestBody @Valid GetCommunityQuestionRequest getCommunityQuestionRequest,
	                                                                                     HttpServletResponse httpServletResponse) {

	        logger.info("RegistrationController - Inside getCommunityCategoryQuestions method");

	        ResponseDTO<CommunityCategoryQuestionsResponse> responseDTO = new ResponseDTO<CommunityCategoryQuestionsResponse>();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {
	            responseDTO.setData(registrationService.getCommunityCategoryQuestions(getCommunityQuestionRequest, userDTO));
	            responseDTO.setMessage(DashboardMessages.COMMUNITY_QUESTION_RETRIEVEAL);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	 
		 
	 
	 @PostMapping("/getCommunityCategoryQuestionsById")
	    public ResponseDTO<List<GetCommunityCategoryQuestionByIdList>> getCommunityCategoryQuestionsById( //@RequestHeader(value = "accessToken") String accessToken,
	                                                                                     @RequestBody @Valid GetCommunityCategoryQuestionByIdRequest getCommunityCategoryQuestionByIdRequest,
	                                                                                     HttpServletResponse httpServletResponse) {

	        logger.info("RegistrationController - Inside getCommunityCategoryQuestionsById method");

	        ResponseDTO<List<GetCommunityCategoryQuestionByIdList>> responseDTO = new ResponseDTO<List<GetCommunityCategoryQuestionByIdList>>();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(registrationService.getCommunityCategoryQuestionsById(getCommunityCategoryQuestionByIdRequest, userDTO));
	            responseDTO.setMessage(DashboardMessages.COMMUNITY_QUESTION_RETRIEVEAL);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }

	@PostMapping("/cloneMultipleRegistrationQuestions")
    public ResponseDTO<String> cloneMultipleRegistrationQuestions(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid CloneMultipleRegistrationQuestionsRequest cloneMultipleRegistrationQuestionsRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("RegistrationController - Inside cloneMultipleRegistrationQuestions method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(registrationService.cloneMultipleRegistrationQuestions(cloneMultipleRegistrationQuestionsRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.CLONE_REGISTRATION_QUESTIONS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);        
        return responseDTO;
    }
	
	@PostMapping("/getRegistrationQuestionsForAllLanguage")
    public ResponseDTO<GetRegistrationQuestionsForAllLanguageResponse> getRegistrationQuestionsForAllLanguage( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                     @RequestBody @Valid GetRegistrationQuestionsForAllLanguageRequest getRegistrationQuestionsForAllLanguageRequest,
                                                                                     HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside getRegistrationQuestionsForAllLanguage method");

        ResponseDTO<GetRegistrationQuestionsForAllLanguageResponse> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(registrationService.getRegistrationQuestionsForAllLanguage(getRegistrationQuestionsForAllLanguageRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_GET_REGISTRATION_QUESTIONS);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

	@PostMapping("/archiveRegistrationQuestions")
	public ResponseDTO<DeleteMatserData> deleteSurveys(@RequestBody DeleteMatserData deleteMatserData,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside archiveSurveys method");

		ResponseDTO<DeleteMatserData> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {
			if (deleteMatserData.getRegistrationQtnIds().size() > 0)
				registrationService.archiveRegistrationQuestions(deleteMatserData.getRegistrationQtnIds());
			responseDTO.setMessage(AppMessages.MSG_DELETE_REGQT);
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