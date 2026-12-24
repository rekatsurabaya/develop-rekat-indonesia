package com.dure.imonitor.nearme.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.nearme.dto.NearmeDTO;
import com.dure.imonitor.nearme.dto.NearmeRatingDTO;
import com.dure.imonitor.nearme.model.BookmarkedResource;
import com.dure.imonitor.nearme.model.Nearme;
import com.dure.imonitor.nearme.model.Province_GeoJson;
import com.dure.imonitor.nearme.model.Resources;
import com.dure.imonitor.nearme.pojo.NearmeWiseIndicatorWithKeyObservations;
import com.dure.imonitor.nearme.request.AddContactDetailsUsingCommunityIdRequest;
import com.dure.imonitor.nearme.request.AddNearmeRatingRequest;
import com.dure.imonitor.nearme.request.AddNearmeRequest;
import com.dure.imonitor.nearme.request.AddNearmeTypeRequest;
import com.dure.imonitor.nearme.request.AddResourceButtonRequest;
import com.dure.imonitor.nearme.request.AddUpdateResourcesDataRequest;
import com.dure.imonitor.nearme.request.CloneNearmeDataForMultipleCommunityIdRequest;
import com.dure.imonitor.nearme.request.CloneNearmeDataUsingCommunityId;
import com.dure.imonitor.nearme.request.CommunityNearmeConfiguartionRequest;
import com.dure.imonitor.nearme.request.DeleteNearmeByCommunityIdRequest;
import com.dure.imonitor.nearme.request.DeleteResourceButtonRequest;
import com.dure.imonitor.nearme.request.DownloadExcelRequest;
import com.dure.imonitor.nearme.request.DownloadFileRequest;
import com.dure.imonitor.nearme.request.FacilityExcelGenerationRequest;
import com.dure.imonitor.nearme.request.GetCohortDetailsNearmeWiseRequest;
import com.dure.imonitor.nearme.request.GetCommunityNearmeFlagRequest;
import com.dure.imonitor.nearme.request.GetCountOfServiceByNearmeIdRequest;
import com.dure.imonitor.nearme.request.GetCountOfServiceByNearmeIdWithGlobalFiltersRequest;
import com.dure.imonitor.nearme.request.GetFacilityStatsRequest;
import com.dure.imonitor.nearme.request.GetNearmeByCommunityIdRequest;
import com.dure.imonitor.nearme.request.GetNearmeByIdRequest;
import com.dure.imonitor.nearme.request.GetNearmeByLiteralRequest;
import com.dure.imonitor.nearme.request.GetNearmeByNameRequest;
import com.dure.imonitor.nearme.request.GetNearmeFilterDataByCommunityIdRequest;
import com.dure.imonitor.nearme.request.GetNearmeForCloneByCommunityIdRequest;
import com.dure.imonitor.nearme.request.GetNearmeListByIndicatorRequest;
import com.dure.imonitor.nearme.request.GetNearmeListByServiceQuestionIdRequest;
import com.dure.imonitor.nearme.request.GetNearmeListByServiceQuestionIdWithGlobalFiltersRequest;
import com.dure.imonitor.nearme.request.GetNearmeLocationFilterForCloneByCommunityIdRequest;
import com.dure.imonitor.nearme.request.GetNearmeWiseCasesCountRequest;
import com.dure.imonitor.nearme.request.GetNearmeWiseCasesCountWithGlobalFiltersRequest;
import com.dure.imonitor.nearme.request.GetNearmeWiseIndicatorCasesCountRequest;
import com.dure.imonitor.nearme.request.GetRegionListForNearmeByCommunityIdRequest;
import com.dure.imonitor.nearme.request.GetReportDataUNAIDSRequest;
import com.dure.imonitor.nearme.request.GetResourceDataRequest;
import com.dure.imonitor.nearme.request.GetStateListForNearmeByCommunityIdRequest;
import com.dure.imonitor.nearme.request.GetTypesByCommunityIdRequest;
import com.dure.imonitor.nearme.request.GetUploadDetailsRequest;
import com.dure.imonitor.nearme.request.GetUserLocationByServiceQuestionIdRequest;
import com.dure.imonitor.nearme.request.ReorderResourceButtonRequest;
import com.dure.imonitor.nearme.request.SearchNearmeByCommunityIdRequest;
import com.dure.imonitor.nearme.request.SearchNearmeByNameRequest;
import com.dure.imonitor.nearme.request.SearchNearmeRequest;
import com.dure.imonitor.nearme.request.SwapResourceSequenceRequest;
import com.dure.imonitor.nearme.request.ToggleResourceButtonRequest;
import com.dure.imonitor.nearme.request.UpdateContactDetailsUsingCommunityIdRequest;
import com.dure.imonitor.nearme.request.UpdateNearmeRequest;
import com.dure.imonitor.nearme.request.UpdateNearmeTypeRequest;
import com.dure.imonitor.nearme.request.UpdateResourceButtonRequest;
import com.dure.imonitor.nearme.request.WeatherRequest;
import com.dure.imonitor.nearme.response.CommunityNearmeFlagResponse;
import com.dure.imonitor.nearme.response.CountOfServiceByNearmeIdResponse;
import com.dure.imonitor.nearme.response.DownloadExcelResponse;
import com.dure.imonitor.nearme.response.DownloadFileResponse;
import com.dure.imonitor.nearme.response.FacilityExcelGenerationResponse;
import com.dure.imonitor.nearme.response.GetFacilityStatsResponse;
import com.dure.imonitor.nearme.response.GetNearmeByCommunityIdResponse;
import com.dure.imonitor.nearme.response.GetNearmeByIdResponse;
import com.dure.imonitor.nearme.response.GetNearmeByNameResponse;
import com.dure.imonitor.nearme.response.GetNearmeExtensionDataResponse;
import com.dure.imonitor.nearme.response.GetNearmeFilterDataByCommunityIdResponse;
import com.dure.imonitor.nearme.response.GetNearmeForCloneByCommunityIdResponse;
import com.dure.imonitor.nearme.response.GetNearmeListByServiceQuestionIdResponse;
import com.dure.imonitor.nearme.response.GetNearmeLocationFilterForCloneByCommunityIdResponse;
import com.dure.imonitor.nearme.response.GetNearmeWiseCasesCountResponse;
import com.dure.imonitor.nearme.response.GetReportDataUNAIDSResponse;
import com.dure.imonitor.nearme.response.GetStateListForNearmeByCommunityIdResponse;
import com.dure.imonitor.nearme.response.GetTypesByCommunityIdResponse;
import com.dure.imonitor.nearme.response.GetUserLocationByServiceQuestionIdResponse;
import com.dure.imonitor.nearme.response.ResourceResponse;
import com.dure.imonitor.nearme.response.SearchNearmeByCommunityIdResponse;
import com.dure.imonitor.nearme.response.SearchNearmeByNameResponse;
import com.dure.imonitor.nearme.response.SearchNearmeResponse;
import com.dure.imonitor.nearme.response.UploadFileResponse;
import com.dure.imonitor.nearme.response.WeatherResponse;
import com.dure.imonitor.user.dto.UserDTO;
import com.mongodb.BasicDBObject;

import jakarta.validation.Valid;


public interface NearMeService {
	NearmeDTO addNearme(AddNearmeRequest addNearmeRequest, UserDTO userDTO);
	
	NearmeDTO updateNearme(UpdateNearmeRequest updateNearmeRequestList, UserDTO userDTO);
	
	List<GetNearmeByCommunityIdResponse> getNearmeByCommunityId(GetNearmeByCommunityIdRequest getNearmeByCommunityIdRequest,UserDTO userDTO);
	
	NearmeRatingDTO addNearmeRating(AddNearmeRatingRequest addNearmeRatingRequest, UserDTO userDTO);
	
	List<SearchNearmeByCommunityIdResponse> searchNearmeByCommunityId(SearchNearmeByCommunityIdRequest searchNearmeByCommunityIdRequest , UserDTO userDTO);
	
	List<GetTypesByCommunityIdResponse> getTypesByCommunityId(GetTypesByCommunityIdRequest getTypesByCommunityIdRequest, UserDTO userDTO);
	
	List<GetNearmeByIdResponse> getNearmeById(GetNearmeByIdRequest getNearmeByIdRequest,UserDTO userDTO);
	
	String uploadExcel(String communityId,Integer languageId,MultipartFile nearmeFile, UserDTO userDTO);
	
	DownloadExcelResponse downloadExcel(DownloadExcelRequest downloadExcelRequest,UserDTO userDTO);

	String addNearmeType(AddNearmeTypeRequest addNearmeTypeRequest, UserDTO userDTO);

	String updateNearmeType(UpdateNearmeTypeRequest updateNearmeTypeRequest, UserDTO userDTO);

	String cloneNearmeDataUsingCommunityId(
			@Valid CloneNearmeDataUsingCommunityId cloneNearmeDataUsingCommunityId, UserDTO userDTO);

	GetNearmeForCloneByCommunityIdResponse getNearmeForCloneByCommunityId(
			@Valid GetNearmeForCloneByCommunityIdRequest getNearmeByCommunityIdRequest, UserDTO userDTO);

	GetNearmeLocationFilterForCloneByCommunityIdResponse getNearmeLocationFilterForCloneByCommunityId(
			@Valid GetNearmeLocationFilterForCloneByCommunityIdRequest getNearmeLocationFilterForCloneByCommunityIdRequest,
			UserDTO userDTO);

	String cloneNearmeDataForMultipleCommunityId(
			@Valid CloneNearmeDataForMultipleCommunityIdRequest cloneNearmeDataForMultipleCommunityIdRequest,
			UserDTO userDTO);

	GetNearmeFilterDataByCommunityIdResponse getNearmeFilterDataByCommunityId(
			@Valid GetNearmeFilterDataByCommunityIdRequest getNearmeFilterDataByCommunityIdRequest, UserDTO userDTO);

	GetStateListForNearmeByCommunityIdResponse getStateListForNearmeByCommunityId(
			@Valid GetStateListForNearmeByCommunityIdRequest getStateListForNearmeByCommunityIdRequest,
			UserDTO userDTO);

	String updateContactDetailsUsingCommunityId(
			UpdateContactDetailsUsingCommunityIdRequest updateContactDetailsUsingCommunityIdRequest,
			UserDTO userDTO);

	String addContactDetailsUsingCommunityId(
			AddContactDetailsUsingCommunityIdRequest addContactDetailsUsingCommunityIdRequest, UserDTO userDTO);

	GetNearmeExtensionDataResponse getNearmeExtensionData(UserDTO userDTO);
	
	List<SearchNearmeByNameResponse> searchNearmeByName(SearchNearmeByNameRequest searchNearmeByNameRequest , UserDTO userDTO);

	List<GetNearmeByNameResponse> getNearmeByName(@Valid GetNearmeByNameRequest getNearmeByNameRequest,
			UserDTO userDTO);

	CommunityNearmeFlagResponse getCommunityNearmeFlag(
			@Valid GetCommunityNearmeFlagRequest getCommunityNearmeFlagRequest, UserDTO userDTO);

	String communityNearmeConfiguartion(@Valid CommunityNearmeConfiguartionRequest communityNearmeFlagRequest,
			UserDTO userDTO);

	CountOfServiceByNearmeIdResponse getCountOfServiceByNearmeId(
			@Valid GetCountOfServiceByNearmeIdRequest getCountOfServiceByNearmeIdRequest, UserDTO userDTO);

	String deleteNearmeByCommunityId(@Valid DeleteNearmeByCommunityIdRequest deleteNearmeByCommunityIdRequest,
			UserDTO userDTO);

	GetNearmeListByServiceQuestionIdResponse getNearmeListByServiceQuestionId(
			@Valid GetNearmeListByServiceQuestionIdRequest getNearmeListByServiceQuestionIdRequest, UserDTO userDTO);
	
	List<GetNearmeWiseCasesCountResponse> getNearmeWiseCasesCount(@Valid GetNearmeWiseCasesCountRequest getNearmeWiseCasesCountRequest , UserDTO userDTO);
	
	GetFacilityStatsResponse getNearmeFacilityStats(@Valid GetFacilityStatsRequest getFacilityStatsRequest , UserDTO userDTO);
	
	FacilityExcelGenerationResponse facilityExcelGeneraltion(FacilityExcelGenerationRequest facilityExcelGenerationRequest , UserDTO userDTO);

	List<String> getRegionListForNearmeByCommunityId(
			@Valid GetRegionListForNearmeByCommunityIdRequest getRegionListForNearmeByCommunityIdRequest,
			UserDTO userDTO);

	List<Nearme> getNearmeByLiteral(@Valid GetNearmeByLiteralRequest getNearmeByLiteralRequest, UserDTO userDTO);

	UploadFileResponse uploadFile(String communityId, String country, String district, MultipartFile file,
			UserDTO userDTO);

	DownloadFileResponse downloadFile(DownloadFileRequest downloadFileRequest, UserDTO userDTO);

	List<Province_GeoJson> getUploadDetails(GetUploadDetailsRequest getUploadDetailsRequest, UserDTO userDTO);

	GetNearmeListByServiceQuestionIdResponse getNearmeListByServiceQuestionIdWithGlobalFilters(
			@Valid GetNearmeListByServiceQuestionIdWithGlobalFiltersRequest getNearmeListByServiceQuestionIdWithGlobalFiltersRequest,
			UserDTO userDTO);

	List<GetNearmeWiseCasesCountResponse> getNearmeWiseCasesCountWithGlobalFilters(
			@Valid GetNearmeWiseCasesCountWithGlobalFiltersRequest getNearmeWiseCasesCountWithGlobalFiltersRequest,
			UserDTO userDTO);

	GetUserLocationByServiceQuestionIdResponse getUserLocationByServiceQuestionId(
			@Valid GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest,
			UserDTO userDTO);

	CountOfServiceByNearmeIdResponse getCountOfServiceByNearmeIdWithGlobalFilters(
			@Valid GetCountOfServiceByNearmeIdWithGlobalFiltersRequest getCountOfServiceByNearmeIdWithGlobalFiltersRequest,
			UserDTO userDTO);

	GetUserLocationByServiceQuestionIdResponse getUserLocationByServiceQuestionIdWithGlobalFilters(
			@Valid GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest,
			UserDTO userDTO);

	List<NearmeWiseIndicatorWithKeyObservations> getCohortDetailsNearmeWise(
			@Valid GetCohortDetailsNearmeWiseRequest getCohortDetailsNearmeWiseRequest, UserDTO userDTO);

	GetReportDataUNAIDSResponse getReportDataUNAIDS(@Valid GetReportDataUNAIDSRequest getReportDataUNAIDSRequest,
			UserDTO userDTO);

	List<BasicDBObject> getDistrictLineList(
			@Valid GetUserLocationByServiceQuestionIdRequest getDistrictLineListRequest,
			UserDTO userDTO);

	GetNearmeListByServiceQuestionIdResponse getNearmeListByIndicator(
			@Valid GetNearmeListByIndicatorRequest getNearmeListByIndicatorRequest, UserDTO userDTO);

	List<GetNearmeWiseCasesCountResponse> getNearmeWiseCasesCountforIndicators(
			@Valid GetNearmeWiseIndicatorCasesCountRequest getNearmeWiseCasesCountRequest, UserDTO userDTO);

	FacilityExcelGenerationResponse districtExcelGeneraltion(
			FacilityExcelGenerationRequest facilityExcelGenerationRequest, UserDTO userDTO);

	String removeFacilityLineListDataFromCache();

	List<SearchNearmeResponse> searchNearme(@Valid SearchNearmeRequest searchNearmeRequest,
			UserDTO userDTO);

	List<String> getRegionList(@Valid SearchNearmeRequest searchNearmeRequest, UserDTO userDTO);

	WeatherResponse getWeatgetWeatherDetails(@Valid WeatherRequest weatherRequest);

	List<String> addUpdateResourcesData(
			@Valid AddUpdateResourcesDataRequest addUpdateResourcesDataRequest,
			UserDTO userDTO);

	List<ResourceResponse> getResourceData(@Valid GetResourceDataRequest getResourceDataRequest, UserDTO userDTO);

	List<Resources> getBookmarkedResources(Long userId);

	void unbookmarkResource(Long userId, Long resourceId);

	BookmarkedResource bookmarkResource(Long userId, Long resourceId);

	List<String> swapResourceSequence(@Valid SwapResourceSequenceRequest swapResourceSequenceRequest, UserDTO userDTO);
	
	
	
	    String addResourceButton(AddResourceButtonRequest request, UserDTO userDTO);

	
	    String updateResourceButton(UpdateResourceButtonRequest request, UserDTO userDTO);


	    String deleteResourceButton(DeleteResourceButtonRequest request, UserDTO userDTO);


	    String reorderResourceButtons(ReorderResourceButtonRequest request, UserDTO userDTO);

	
	    String toggleResourceButton(ToggleResourceButtonRequest request, UserDTO userDTO);

}
