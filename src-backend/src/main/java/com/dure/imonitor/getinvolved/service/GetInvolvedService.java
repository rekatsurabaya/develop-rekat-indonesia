package com.dure.imonitor.getinvolved.service;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.cases.dto.CaseSetForServiceDTO;
import com.dure.imonitor.community.pojo.ServiceFilters;
import com.dure.imonitor.community.pojo.ServiceInfoFilter;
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
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.validation.Valid;

public interface GetInvolvedService {

	String addServicesInBulk(BulkAddServiceRequest bulkAddServiceRequest, UserDTO userDTO);

	String addService(AddServiceRequest addServiceRequest, UserDTO userDTO);

	String addServiceQuestion(AddServiceQuestionRequest addServiceQuestionRequest, UserDTO userDTO);

	String addServiceDependentQuestion(AddServiceDependentQuestionRequest addServiceDependentQuestionRequest,
			UserDTO userDTO);

	String cloneServiceToOtherCommunity(CloneServiceToOtherCommunityRequest cloneServiceToOtherCommunityRequest,
			UserDTO userDTO);

	String cloneServiceToOtherLanguage(CloneServiceToOtherLanguageRequest cloneServiceToOtherLanguageRequest,
			UserDTO userDTO);

	String editService(EditServiceRequest editServiceRequest, UserDTO userDTO);

	String editServiceQuestion(EditServiceQuestionRequest editServiceQuestionRequest, UserDTO userDTO);

	String rearrangeServices(RearrangeServicesRequest rearrangeServicesRequest, UserDTO userDTO);

	String rearrangeServiceQuestions(RearrangeServiceQuestionsRequest rearrangeServiceQuestionsRequest,
			UserDTO userDTO);

	List<GetServiceByCommunityIdResponse> getServiceByCommunityId(
			GetServiceByCommunityIdRequest getServiceByCommunityIdRequest, UserDTO userDTO);

	List<GetServiceByIdResponse> getServiceById(GetServiceByIdRequest getServiceByIdRequest, UserDTO userDTO);

	List<GetQuestionsByServiceResponse> getQuestionsByServiceId(
			GetQuestionsByServiceRequest getQuestionsByServiceRequest, UserDTO userDTO);

	List<GetServiceQuestionsByIdResponse> getServiceQuestionsById(
			GetServiceQuestionsByIdRequest getServiceQuestionsByIdRequest, UserDTO userDTO);

	String deleteService(DeleteServiceRequest deleteServiceRequest, UserDTO userDTO);

	String deleteServiceQuestion(DeleteServiceQuestionRequest deleteServiceQuestionRequest, UserDTO userDTO);

	String deleteServiceDependentQuestion(DeleteServiceDependentQuestionRequest deleteServiceDependentQuestionRequest,
			UserDTO userDTO);

	String setConfiguarationForService(@Valid SetConfiguarationForServiceRequest setConfiguarationForServiceRequest,
			UserDTO userDTO);

	List<GetQuestionsByServiceResponse> getQuestionsByServiceIdForDashboard(
			@Valid GetQuestionsByServiceRequest getQuestionsByServiceRequest, UserDTO userDTO);

	List<GetQuestionsByIdForDashboardResponse> getQuestionByIdForDashboard(
			@Valid GetQuestionsByIdForDashboardRequest getQuestionsByIdForDashboardRequest, UserDTO userDTO);

	String editServiceDependentQuestions(@Valid EditServiceDependentQuestionRequest editServiceDependentQuestionRequest,
			UserDTO userDTO);

	String cloneServiceQuestions(@Valid CloneServiceQuestionsRequest cloneServiceQuestionsRequest, UserDTO userDTO);

	String cloneMultipleServices(CloneMultipleServicesRequest cloneMultipleServicesRequest, UserDTO userDTO);

	GetQuestionsByServiceIdForAllLanguageResponse getQuestionsByServiceIdForAllLanguage(
			@Valid GetQuestionsByServiceIdForAllLanguageRequest getQuestionsByServiceIdForAllLanguageRequest,
			UserDTO userDTO);

	void archiveServices(List<Long> serviceIds);

	String linkQuestionToAnotherQuestion(List<LinkServiceQuestionRequest> linkServiceQuestionRequest);

	GetServiceQuestionLinkingDetailsResponse getServiceQuestionLinkingDetails(
			GetServiceQuestionLinkingDetailsRequest getServiceQuestionLinkingDetailsrequest);

	String addServiceSection(@Valid AddServiceSectionRequest addServiceSectionRequest, UserDTO userDTO);

	GetServiceSectionListResponse getServiceSectionsList(
			@Valid GetServiceSectionListRequest getServiceSectionListRequest, UserDTO userDTO);
	
	GetDashboardOverviewStatsResponse getDashboardOverviewStats(@Valid GetDashboardOverviewStatsRequest getDashboardOverviewStatsRequest, UserDTO userDTO);

	GetServiceEvidenceCaptureFlagsResponse getServiceEvidenceCaptureFlags(
			GetServiceEvidenceCaptureFlagsRequest getServiceEvidenceCaptureFlagsRequest, UserDTO userDTO);

	List<ServiceFilters> getQuestionsForAllService(
			@Valid GetQuestionsForAllServiceRequest getQuestionsForAllServiceRequest, UserDTO userDTO);

	String addOptionLabelMap(@Valid AddOptionLabelMapRequest addOptionLabelMapRequest, UserDTO userDTO);

	OptionsLabel getOptionLabelList(GetOptionLabelListRequest getOptionLabelListRequest, UserDTO userDTO);

	List<GetQuestionsByServiceResponse> getAllQuestionsByServiceIdForDashboard(
			@Valid GetAllQuestionsByServiceIdForDashboardRequest getAllQuestionsByServiceIdForDashboardRequest,
			UserDTO userDTO);
	
	List<GetAllServiceByCommunityIdResponse> getAllServiceByCommunityId(
			GetServiceByCommunityIdRequest getServiceByCommunityIdRequest, UserDTO userDTO);

	ServiceInfoFilter getServiceFilterQuestion(
			@Valid GetServiceFilterQuestion getAllQuestionsByServiceIdForDashboardRequest, UserDTO userDTO);

	List<ThematicQuestionResponse> getThematicQuestionResponses(String communityId);

	String updateCommonIdentifier(@Valid UpdateCommonIdentifierRequest updateCommonIdentifierRequest, UserDTO userDTO);

	//new

	boolean getCaseRisedDatabyTimeLine(
			@Valid SetConfiguarationForServiceRequest setConfiguarationForServiceRequest, UserDTO userDTO);
	

}
