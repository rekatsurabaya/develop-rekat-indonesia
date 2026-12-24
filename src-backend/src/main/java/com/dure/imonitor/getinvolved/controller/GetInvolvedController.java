package com.dure.imonitor.getinvolved.controller;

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

import com.dure.imonitor.cases.dto.CaseSetForServiceDTO;
import com.dure.imonitor.community.pojo.ServiceFilters;
import com.dure.imonitor.community.pojo.ServiceInfoFilter;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.getinvolved.model.OptionsLabel;
import com.dure.imonitor.getinvolved.request.AddOptionLabelMapRequest;
import com.dure.imonitor.getinvolved.request.AddServiceDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.AddServiceQuestionRequest;
import com.dure.imonitor.getinvolved.request.AddServiceRequest;
import com.dure.imonitor.getinvolved.request.AddServiceSectionRequest;
import com.dure.imonitor.getinvolved.request.BulkAddServiceRequest;
import com.dure.imonitor.getinvolved.request.CloneMultipleServicesRequest;
import com.dure.imonitor.getinvolved.request.CloneServiceQuestionsRequest;
import com.dure.imonitor.getinvolved.request.CloneServiceToOtherCommunityRequest;
import com.dure.imonitor.getinvolved.request.CloneServiceToOtherLanguageRequest;
import com.dure.imonitor.getinvolved.request.DeleteServiceDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.DeleteServiceQuestionRequest;
import com.dure.imonitor.getinvolved.request.DeleteServiceRequest;
import com.dure.imonitor.getinvolved.request.EditServiceDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.EditServiceQuestionRequest;
import com.dure.imonitor.getinvolved.request.EditServiceRequest;
import com.dure.imonitor.getinvolved.request.GetAllQuestionsByServiceIdForDashboardRequest;
import com.dure.imonitor.getinvolved.request.GetDashboardOverviewStatsRequest;
import com.dure.imonitor.getinvolved.request.GetOptionLabelListRequest;
import com.dure.imonitor.getinvolved.request.GetQuestionsByIdForDashboardRequest;
import com.dure.imonitor.getinvolved.request.GetQuestionsByServiceIdForAllLanguageRequest;
import com.dure.imonitor.getinvolved.request.GetQuestionsByServiceRequest;
import com.dure.imonitor.getinvolved.request.GetQuestionsForAllServiceRequest;
import com.dure.imonitor.getinvolved.request.GetServiceByCommunityIdRequest;
import com.dure.imonitor.getinvolved.request.GetServiceByIdRequest;
import com.dure.imonitor.getinvolved.request.GetServiceEvidenceCaptureFlagsRequest;
import com.dure.imonitor.getinvolved.request.GetServiceFilterQuestion;
import com.dure.imonitor.getinvolved.request.GetServiceQuestionLinkingDetailsRequest;
import com.dure.imonitor.getinvolved.request.GetServiceQuestionsByIdRequest;
import com.dure.imonitor.getinvolved.request.GetServiceSectionListRequest;
import com.dure.imonitor.getinvolved.request.LinkServiceQuestionRequest;
import com.dure.imonitor.getinvolved.request.RearrangeServiceQuestionsRequest;
import com.dure.imonitor.getinvolved.request.RearrangeServicesRequest;
import com.dure.imonitor.getinvolved.request.SetConfiguarationForServiceRequest;
import com.dure.imonitor.getinvolved.request.UpdateCommonIdentifierRequest;
import com.dure.imonitor.getinvolved.response.DeleteMatserData;
import com.dure.imonitor.getinvolved.response.GetAllServiceByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetDashboardOverviewStatsResponse;
import com.dure.imonitor.getinvolved.response.GetQuestionsByIdForDashboardResponse;
import com.dure.imonitor.getinvolved.response.GetQuestionsByServiceIdForAllLanguageResponse;
import com.dure.imonitor.getinvolved.response.GetQuestionsByServiceResponse;
import com.dure.imonitor.getinvolved.response.GetServiceByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetServiceByIdResponse;
import com.dure.imonitor.getinvolved.response.GetServiceEvidenceCaptureFlagsResponse;
import com.dure.imonitor.getinvolved.response.GetServiceQuestionLinkingDetailsResponse;
import com.dure.imonitor.getinvolved.response.GetServiceQuestionsByIdResponse;
import com.dure.imonitor.getinvolved.response.GetServiceSectionListResponse;
import com.dure.imonitor.getinvolved.response.ThematicQuestionResponse;
import com.dure.imonitor.getinvolved.service.GetInvolvedService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1.0/getInvolved")
public class GetInvolvedController {

    private static final Logger logger = LogManager.getLogger(GetInvolvedController.class);

    //TODO: Need to uncomment once Token is Generated
	/*@Autowired
	private TokenManager tokenManager;*/

    @Autowired
    private GetInvolvedService getInvolvedService;

    @PostMapping("/addServicesAndQuestions")
    public ResponseDTO<String> addServicesAndQuestions(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody BulkAddServiceRequest bulkAddServiceRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside addServicesAndQuestions method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.addServicesInBulk(bulkAddServiceRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICES_AND_QUESTIONS_ADDED);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/addService")
    public ResponseDTO<String> addService(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid AddServiceRequest addServiceRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside addService method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.addService(addServiceRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICE_ADDED);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    @PostMapping("/addServiceQuestion")
    public ResponseDTO<String> addServiceQuestion(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid AddServiceQuestionRequest addServiceQuestionRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside addServiceQuestion method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.addServiceQuestion(addServiceQuestionRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICE_QUESTION_ADDED);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/addServiceDependentQuestion")
    public ResponseDTO<String> addServiceDependentQuestion(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid AddServiceDependentQuestionRequest addServiceDependentQuestionRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside addServiceDependentQuestion method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.addServiceDependentQuestion(addServiceDependentQuestionRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICE_DEPENDENT_QUESTION_ADDED);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/cloneServiceToOtherCommunity")
    public ResponseDTO<String> cloneServiceToOtherCommunity(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid CloneServiceToOtherCommunityRequest cloneServiceToOtherCommunityRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside cloneServiceToOtherCommunity method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.cloneServiceToOtherCommunity(cloneServiceToOtherCommunityRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICES_CLONED_TO_COMMUNITY);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/cloneServiceToOtherLanguage")
    public ResponseDTO<String> cloneServiceToOtherLanguage(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid CloneServiceToOtherLanguageRequest cloneServiceToOtherLanguageRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside cloneServiceToOtherLanguage method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.cloneServiceToOtherLanguage(cloneServiceToOtherLanguageRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICES_CLONED_TO_LANGUAGE);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/editService")
    public ResponseDTO<String> editService(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid EditServiceRequest editServiceRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside editService method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.editService(editServiceRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICE_UPDATED);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/editServiceQuestion")
    public ResponseDTO<String> editServiceQuestion(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid EditServiceQuestionRequest editServiceQuestionRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside editServiceQuestion method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.editServiceQuestion(editServiceQuestionRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICE_QUESTION_UPDATED);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/rearrangeServices")
    public ResponseDTO<String> rearrangeServices(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid RearrangeServicesRequest rearrangeServicesRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside rearrangeServices method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.rearrangeServices(rearrangeServicesRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICES_REARRANGED);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/rearrangeServiceQuestions")
    public ResponseDTO<String> rearrangeServiceQuestions(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid RearrangeServiceQuestionsRequest rearrangeServiceQuestionsRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside rearrangeServiceQuestions method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.rearrangeServiceQuestions(rearrangeServiceQuestionsRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICE_QUESTIONS_REARRANGED);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/getServiceByCommunityId")
    public ResponseDTO<List<GetServiceByCommunityIdResponse>> getServiceByCommunityId( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                         @RequestBody @Valid GetServiceByCommunityIdRequest getServiceByCommunityIdRequest,
                                                                                         HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside getServiceByCommunityId method");

        ResponseDTO<List<GetServiceByCommunityIdResponse>> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.getServiceByCommunityId(getServiceByCommunityIdRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_GET_SERVICE_BY_COMMUNITY_ID);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/getAllServiceByCommunityId")
    public ResponseDTO<List<GetAllServiceByCommunityIdResponse>> getAllServiceByCommunityId( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                         @RequestBody @Valid GetServiceByCommunityIdRequest getServiceByCommunityIdRequest,
                                                                                         HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside getAllServiceByCommunityId method");

        ResponseDTO<List<GetAllServiceByCommunityIdResponse>> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.getAllServiceByCommunityId(getServiceByCommunityIdRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_GET_SERVICE_BY_COMMUNITY_ID);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    @PostMapping("/getServiceById")
    public ResponseDTO<List<GetServiceByIdResponse>> getServiceById( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                         @RequestBody @Valid GetServiceByIdRequest getServiceByIdRequest,
                                                                                         HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside getServiceById method");

        ResponseDTO<List<GetServiceByIdResponse>> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.getServiceById(getServiceByIdRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_GET_SERVICE_BY_ID);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/getQuestionsByServiceId")
    public ResponseDTO<List<GetQuestionsByServiceResponse>> getQuestionsByServiceId( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                     @RequestBody @Valid GetQuestionsByServiceRequest getQuestionsByServiceRequest,
                                                                                     HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside getQuestionsByServiceId method");

        ResponseDTO<List<GetQuestionsByServiceResponse>> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.getQuestionsByServiceId(getQuestionsByServiceRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_GET_QUESTIONS_BY_SERVICE_ID);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/getQuestionsByServiceIdForDashboard")
    public ResponseDTO<List<GetQuestionsByServiceResponse>> getQuestionsByServiceIdForDashboard( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                     @RequestBody @Valid GetQuestionsByServiceRequest getQuestionsByServiceRequest,
                                                                                     HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside getQuestionsByServiceIdForDashboard method");

        ResponseDTO<List<GetQuestionsByServiceResponse>> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.getQuestionsByServiceIdForDashboard(getQuestionsByServiceRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_GET_QUESTIONS_BY_SERVICE_ID);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/getServiceQuestionsById")
    public ResponseDTO<List<GetServiceQuestionsByIdResponse>> getServiceQuestionsById( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                         @RequestBody @Valid GetServiceQuestionsByIdRequest getServiceQuestionsByIdRequest,
                                                                                         HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside getServiceQuestionsById method");

        ResponseDTO<List<GetServiceQuestionsByIdResponse>> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.getServiceQuestionsById(getServiceQuestionsByIdRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_GET_SERVICE_QUESTIONS_BY_ID);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    
    @PostMapping("/getQuestionByIdForDashboard")
    public ResponseDTO<List<GetQuestionsByIdForDashboardResponse>> getQuestionByIdForDashboard( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                         @RequestBody @Valid GetQuestionsByIdForDashboardRequest getQuestionsByIdForDashboardRequest,
                                                                                         HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside getQuestionByIdForDashboard method");

        ResponseDTO<List<GetQuestionsByIdForDashboardResponse>> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.getQuestionByIdForDashboard(getQuestionsByIdForDashboardRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_GET_SERVICE_QUESTIONS_BY_ID);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    
    @PostMapping("/deleteService")
    public ResponseDTO<String> deleteService(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid DeleteServiceRequest deleteServiceRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside deleteService method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.deleteService(deleteServiceRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICE_DELETED);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/deleteServiceQuestion")
    public ResponseDTO<String> deleteServiceQuestion(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid DeleteServiceQuestionRequest deleteServiceQuestionRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside deleteServiceQuestion method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.deleteServiceQuestion(deleteServiceQuestionRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICE_QUESTION_DELETED);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/deleteServiceDependentQuestion")
    public ResponseDTO<String> deleteServiceDependentQuestion(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid DeleteServiceDependentQuestionRequest deleteServiceDependentQuestionRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside deleteServiceDependentQuestion method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.deleteServiceDependentQuestion(deleteServiceDependentQuestionRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICE_DEPENDENT_QUESTION_DELETED);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/setConfiguarationForService")
    public ResponseDTO<String> setConfiguarationForService(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid SetConfiguarationForServiceRequest setConfiguarationForServiceRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside setConfiguarationForService method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.setConfiguarationForService(setConfiguarationForServiceRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICE_ADDED);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    //new
//    @PostMapping("/getDatabyTimeLine")
//    public ResponseDTO<List<CaseSetForServiceDTO>> getDataByTimeLine(@RequestBody @Valid SetConfiguarationForServiceRequest setConfiguarationForSetviceRequest, HttpServletResponse httpServletResponse){
//    	//ResponseDTO<String> responseDTO = new ResponseDTO<>();
//    	
//        ResponseDTO<List<CaseSetForServiceDTO>> responseDTO = new ResponseDTO<>();
//
//    	int httpStatusCode;
//    	
//    	UserDTO userDTO  = new  UserDTO();
//    	
//    	if(Objects.nonNull(userDTO)) {
//    		responseDTO.setData(getInvolvedService.getDataTimeLine(setConfiguarationForSetviceRequest , userDTO));
//    		responseDTO.setMessage(AppMessages.MSG_SERVICE_ADDED);
//    		httpStatusCode = HttpStatus.OK.value() ;		
//    		
//    	}
//    else {
//    	httpStatusCode = HttpStatus.UNAUTHORIZED.value();
//        responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
//    	
//    	
//    	}
//    	return responseDTO;
// 
//    }
    
    @PostMapping("/getCaseRisedDatabyTimeLine")
    public ResponseDTO<Boolean> getCaseRisedDataByTimeLine(
            @RequestBody @Valid SetConfiguarationForServiceRequest setConfiguarationForServiceRequest,
            HttpServletResponse httpServletResponse) {

        ResponseDTO<Boolean> responseDTO = new ResponseDTO<>();
        int httpStatusCode;

        UserDTO userDTO = new UserDTO(); 

        try {

            if (Objects.nonNull(userDTO)) {

                boolean result =  getInvolvedService
                        .getCaseRisedDatabyTimeLine(setConfiguarationForServiceRequest, userDTO);

                httpStatusCode = HttpStatus.OK.value();
                responseDTO.setData(result);
                responseDTO.setStatus(httpStatusCode);
                responseDTO.setMessage(AppMessages.MSG_SERVICE_ADDED);

            } else {

                httpStatusCode = HttpStatus.UNAUTHORIZED.value();
                responseDTO.setStatus(httpStatusCode);
                responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);

            }

        } catch (Exception e) {
            logger.error("Error in getDataByTimeLine: {}", e.getMessage());
            responseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            responseDTO.setMessage("Something went wrong: " + e.getMessage());
        }

        return responseDTO;
    }
    
    @PostMapping("/editServiceDependentQuestions")
    public ResponseDTO<String> editServiceDependentQuestions(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid EditServiceDependentQuestionRequest editServiceDependentQuestionRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("SurveyController - Inside editServiceDependentQuestions method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.editServiceDependentQuestions(editServiceDependentQuestionRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICE_DEPENDENT_QUESTION_UPDATE);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    @PostMapping("/cloneServiceQuestions")
    public ResponseDTO<String> cloneServiceQuestions(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid CloneServiceQuestionsRequest cloneServiceQuestionsRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside cloneServiceQuestions method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.cloneServiceQuestions(cloneServiceQuestionsRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICES_CLONED_TO_COMMUNITY);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    @PostMapping("/cloneMultipleServices")
    public ResponseDTO<String> cloneMultipleServices(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody CloneMultipleServicesRequest cloneMultipleServicesRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside cloneMultipleServices method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.cloneMultipleServices(cloneMultipleServicesRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_SERVICES_CLONED_TO_COMMUNITY);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    
    @PostMapping("/getQuestionsByServiceIdForAllLanguage")
    public ResponseDTO<GetQuestionsByServiceIdForAllLanguageResponse> getQuestionsByServiceIdForAllLanguage( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                     @RequestBody @Valid GetQuestionsByServiceIdForAllLanguageRequest getQuestionsByServiceIdForAllLanguageRequest,
                                                                                     HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside getQuestionsByServiceIdForDashboard method");

        ResponseDTO<GetQuestionsByServiceIdForAllLanguageResponse> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.getQuestionsByServiceIdForAllLanguage(getQuestionsByServiceIdForAllLanguageRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_GET_QUESTIONS_BY_SERVICE_ID);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
   
    @PostMapping("/archiveServices")
	public ResponseDTO<DeleteMatserData> archiveServices(@RequestBody DeleteMatserData deleteMatserData,
			HttpServletResponse httpServletResponse) {

		logger.info("GetInvolvedController - Inside deleteSurveys method");

		ResponseDTO<DeleteMatserData> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {
			if (deleteMatserData.getServiceIds().size() > 0)
				getInvolvedService.archiveServices(deleteMatserData.getServiceIds());
			responseDTO.setMessage(AppMessages.MSG_DELETE_SERVICE);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	} 
    
    @PostMapping("/linkServiceQuestion")
   	public ResponseDTO<String> linkQuestionToAnotherQuestion(@RequestBody List<LinkServiceQuestionRequest> linkServiceQuestionRequest,
   			HttpServletResponse httpServletResponse) {

   		logger.info("GetInvolvedController - Inside linkQuestionToAnotherQuestion method");

   		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
   		int httpStatusCode;

   		// TODO: Need to uncomment once Token is Generated
   		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

   		if (Objects.nonNull(userDTO)) {
   			responseDTO.setData(getInvolvedService.linkQuestionToAnotherQuestion(linkServiceQuestionRequest));
   			responseDTO.setMessage(DashboardMessages.LINK_SERVICE_QUESTIONS);
   			httpStatusCode = HttpStatus.OK.value();

   		} else {
   			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
   			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
   		}

   		httpServletResponse.setStatus(httpStatusCode);
   		responseDTO.setStatus(httpStatusCode);

   		return responseDTO;
   	} 
    
    @PostMapping("/getServiceQuestionLinkingDetails")
   	public ResponseDTO<GetServiceQuestionLinkingDetailsResponse> getServiceQuestionLinkingDetails(@RequestBody GetServiceQuestionLinkingDetailsRequest getServiceQuestionLinkingDetailsrequest,
   			HttpServletResponse httpServletResponse) {

   		logger.info("GetInvolvedController - Inside getServiceQuestionLinkingDetails method");

   		ResponseDTO<GetServiceQuestionLinkingDetailsResponse> responseDTO = new ResponseDTO<GetServiceQuestionLinkingDetailsResponse>();
   		int httpStatusCode;

   		// TODO: Need to uncomment once Token is Generated
   		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

   		if (Objects.nonNull(userDTO)) {
   			responseDTO.setData(getInvolvedService.getServiceQuestionLinkingDetails(getServiceQuestionLinkingDetailsrequest));
   			responseDTO.setMessage(DashboardMessages.LINK_SERVICE_QUESTIONS);
   			httpStatusCode = HttpStatus.OK.value();

   		} else {
   			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
   			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
   		}

   		httpServletResponse.setStatus(httpStatusCode);
   		responseDTO.setStatus(httpStatusCode);

   		return responseDTO;
   	} 
    
    @PostMapping("/addServiceSection")
	public ResponseDTO<String> addServiceSection(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddServiceSectionRequest addServiceSectionRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside addServiceSection method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO
					.setData(getInvolvedService.addServiceSection(addServiceSectionRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SERVICE_SECTION_ADDED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
    
    @PostMapping("/getServiceSectionsList")
	public ResponseDTO<GetServiceSectionListResponse> getServiceSectionsList(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid GetServiceSectionListRequest getServiceSectionListRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside addServiceSection method");

		ResponseDTO<GetServiceSectionListResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO
					.setData(getInvolvedService.getServiceSectionsList(getServiceSectionListRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SERVICE_SECTION_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
    
    @PostMapping("/getDashboardOverviewStats")
 	public ResponseDTO<GetDashboardOverviewStatsResponse> getDashboardOverviewStats(// @RequestHeader(value = "accessToken") String accessToken,
 			@RequestBody @Valid GetDashboardOverviewStatsRequest getDashboardOverviewStatsRequest,
 			HttpServletResponse httpServletResponse) {

 		logger.info("SurveyController - Inside getDashboardOverviewStats method");

 		ResponseDTO<GetDashboardOverviewStatsResponse> responseDTO = new ResponseDTO();
 		int httpStatusCode;

 		// TODO: Need to uncomment once Token is Generated
 		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

 		if (Objects.nonNull(userDTO)) {

 			responseDTO.setData(getInvolvedService.getDashboardOverviewStats(getDashboardOverviewStatsRequest, userDTO));
 			responseDTO.setMessage(AppMessages.MSG_SERVICE_SECTION_LIST);
 			httpStatusCode = HttpStatus.OK.value();

 		} else {
 			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
 			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
 		}

 		httpServletResponse.setStatus(httpStatusCode);
 		responseDTO.setStatus(httpStatusCode);

 		return responseDTO;
 	}
    
    @PostMapping("/getServiceEvidenceCaptureFlags")
	public ResponseDTO<GetServiceEvidenceCaptureFlagsResponse> getServiceEvidenceCaptureFlags(@RequestBody GetServiceEvidenceCaptureFlagsRequest getServiceEvidenceCaptureFlagsRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside getServiceEvidenceCaptureFlags method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetServiceEvidenceCaptureFlagsResponse> responseDTO = new ResponseDTO<GetServiceEvidenceCaptureFlagsResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(getInvolvedService.getServiceEvidenceCaptureFlags(getServiceEvidenceCaptureFlagsRequest, userDTO));
			responseDTO.setMessage("Evidence flags retrieved successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
    
    @PostMapping("/getQuestionsForAllService")
    public ResponseDTO<List<ServiceFilters>> getQuestionsForAllService( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                     @RequestBody @Valid GetQuestionsForAllServiceRequest getQuestionsForAllServiceRequest,
                                                                                     HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside getQuestionsForAllService method");

        ResponseDTO<List<ServiceFilters>> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.getQuestionsForAllService(getQuestionsForAllServiceRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_GET_QUESTIONS_BY_SERVICE_ID);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/addOptionLabelMap")
	public ResponseDTO<String> addOptionLabelMap(
			@RequestBody @Valid AddOptionLabelMapRequest addOptionLabelMapRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside addOptionLabelMap method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO
					.setData(getInvolvedService.addOptionLabelMap(addOptionLabelMapRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SERVICE_SECTION_ADDED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
    
    @PostMapping("/getOptionLabelList")
    public ResponseDTO<OptionsLabel> getOptionLabelList(@RequestBody GetOptionLabelListRequest getOptionLabelListRequest,
                                                                          HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside getOptionLabelList method");

        ResponseDTO<OptionsLabel> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.getOptionLabelList(getOptionLabelListRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_GET_QUESTIONS_BY_SERVICE_ID);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    
    @PostMapping("/getAllQuestionsByServiceIdForDashboard")
    public ResponseDTO<List<GetQuestionsByServiceResponse>> getAllQuestionsByServiceIdForDashboard( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                     @RequestBody @Valid GetAllQuestionsByServiceIdForDashboardRequest getAllQuestionsByServiceIdForDashboardRequest,
                                                                                     HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside getQuestionsByServiceIdForDashboard method");

        ResponseDTO<List<GetQuestionsByServiceResponse>> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.getAllQuestionsByServiceIdForDashboard(getAllQuestionsByServiceIdForDashboardRequest, userDTO));
            responseDTO.setMessage(AppMessages.MSG_GET_QUESTIONS_BY_SERVICE_ID);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PostMapping("/getServiceFilterQuestion")
    public ResponseDTO<ServiceInfoFilter> getServiceFilterQuestion( //@RequestHeader(value = "accessToken") String accessToken,
                                                                                     @RequestBody @Valid GetServiceFilterQuestion getServiceFilterQuestion,
                                                                                     HttpServletResponse httpServletResponse) {

        logger.info("GetInvolvedController - Inside getQuestionsByServiceIdForDashboard method");

        ResponseDTO<ServiceInfoFilter> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(getInvolvedService.getServiceFilterQuestion(getServiceFilterQuestion, userDTO));
            responseDTO.setMessage(AppMessages.MSG_GET_QUESTIONS_BY_SERVICE_ID);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    
    
    @PostMapping("/getThematicQuestionResponses")
    public ResponseDTO<List<ThematicQuestionResponse>> getThematicQuestionResponses(
            @RequestBody String communityId,
            HttpServletResponse httpServletResponse) {

        logger.info("getThematicQuestionResponses called for communityId={}", communityId);

        ResponseDTO<List<ThematicQuestionResponse>> responseDTO = new ResponseDTO<>();
        int httpStatusCode;

        UserDTO userDTO = new UserDTO();

        if (Objects.nonNull(userDTO)) {
            List<ThematicQuestionResponse> questions = getInvolvedService.getThematicQuestionResponses(communityId);
            responseDTO.setData(questions);
            responseDTO.setMessage(AppMessages.MSG_GET_QUESTIONS_BY_SERVICE_ID);
            httpStatusCode = HttpStatus.OK.value();
        } else {
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);
        return responseDTO;
    }

    
    
    @PostMapping("/updateCommonIdentifier")
    public ResponseDTO<String> updateCommonIdentifier(
            @RequestBody @Valid UpdateCommonIdentifierRequest updateCommonIdentifierRequest,
            HttpServletResponse httpServletResponse) {

        logger.info("SurveyController - Inside updateCommonIdentifier method");

        ResponseDTO<String> responseDTO = new ResponseDTO<>();
        int httpStatusCode;

        // TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

        if (Objects.nonNull(userDTO)) {

            responseDTO.setData(
            		getInvolvedService.updateCommonIdentifier(updateCommonIdentifierRequest, userDTO)
            );
            responseDTO.setMessage("Common Identifier Updated ");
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