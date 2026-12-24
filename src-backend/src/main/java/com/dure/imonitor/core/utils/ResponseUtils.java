package com.dure.imonitor.core.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.data.mongodb.core.MongoTemplate;

import com.dure.imonitor.cases.dto.AnalyticCaseSetServiceQuestionAnswersDTO;
import com.dure.imonitor.cases.dto.CaseSetSurveyDTO;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.QuestionResponseAnalysis;
import com.dure.imonitor.cases.request.GetCaseSetSurveyByUserIdRequest;
import com.dure.imonitor.cases.request.GetCaseSetSurveyDetailsRequest;
import com.dure.imonitor.cases.response.GetCaseSetSurveyByCommunityIdResponse;
import com.dure.imonitor.cases.response.GetCaseSetSurveyByUserIdResponse;
import com.dure.imonitor.cases.response.GetCaseSetSurveyDetailsResponse;
import com.dure.imonitor.cases.response.GetServiceAnalysisByCommunityIdResponse;
import com.dure.imonitor.cases.response.GetSurveyAnalysisByCommunityIdResponse;
import com.dure.imonitor.cms.model.ContentComments;
import com.dure.imonitor.cms.model.ContentLikes;
import com.dure.imonitor.cms.response.GetContentWiseCommentsResponse;
import com.dure.imonitor.cms.response.GetContentWiseLikesResponse;
import com.dure.imonitor.community.dto.CommunityDTO;
import com.dure.imonitor.community.dto.MasterLanguageDTO;
import com.dure.imonitor.community.dto.ProgramDTO;
import com.dure.imonitor.community.dto.TranslationsDTO;
import com.dure.imonitor.community.response.CommunityDetailsResponse;
import com.dure.imonitor.community.response.GetMasterLanguageListResponse;
import com.dure.imonitor.community.response.GetProgramDataByIdResponse;
import com.dure.imonitor.community.response.GetTranslationsByCommunityIdForRegisteredLanguagesResponse;
import com.dure.imonitor.getconnected.dto.ForumChatDTO;
import com.dure.imonitor.getconnected.dto.MasterAppPagesDTO;
import com.dure.imonitor.getconnected.dto.MasterAvatarDTO;
import com.dure.imonitor.getconnected.dto.MasterIconDTO;
import com.dure.imonitor.getconnected.response.GetAppPagesByCommunityIdResponse;
import com.dure.imonitor.getconnected.response.GetAvatarByCommunityIdResponse;
import com.dure.imonitor.getconnected.response.GetForumChatGroupByCommunityIdResponse;
import com.dure.imonitor.getconnected.response.GetIconByCommunityIdResponse;
import com.dure.imonitor.getconnected.response.GetUsersForForumChatByCommunityIdResponse;
import com.dure.imonitor.getinvolved.dto.MasterServiceDTO;
import com.dure.imonitor.getinvolved.dto.MasterSurveyDTO;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.getinvolved.model.SurveyScoreDetails;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.response.GetServiceByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyByCommunityIdResponse;
import com.dure.imonitor.master.dto.MasterCaseStatusDTO;
import com.dure.imonitor.master.dto.MasterCommunityTypeDTO;
import com.dure.imonitor.master.dto.MasterContentTypeDTO;
import com.dure.imonitor.master.dto.MasterViewTypeDTO;
import com.dure.imonitor.master.response.GetMasterCaseStatusList;
import com.dure.imonitor.master.response.GetMasterCommunityTypeList;
import com.dure.imonitor.master.response.GetMasterContentTypeList;
import com.dure.imonitor.master.response.GetMasterViewTypeList;
import com.dure.imonitor.nearme.dto.NearmeDTO;
import com.dure.imonitor.nearme.dto.NearmeTypeDTO;
import com.dure.imonitor.nearme.response.GetNearmeByCommunityIdResponse;
import com.dure.imonitor.nearme.response.GetNearmeByIdResponse;
import com.dure.imonitor.nearme.response.GetNearmeByNameResponse;
import com.dure.imonitor.nearme.response.GetTypesByCommunityIdResponse;
import com.dure.imonitor.nearme.response.SearchNearmeByCommunityIdResponse;
import com.dure.imonitor.nearme.response.SearchNearmeByNameResponse;
import com.dure.imonitor.social.dto.CalendarRemindersDTO;
import com.dure.imonitor.social.dto.VoicebotPhrasesDTO;
import com.dure.imonitor.social.response.GetCalendarReminderForRasaBotByApplicantIdResponse;
import com.dure.imonitor.social.response.GetPhrasesForVoiceBotResponse;
import com.dure.imonitor.user.dto.UserChatHistoryDTO;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.NotificationIndicator;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
import com.dure.imonitor.user.response.GetApplicantByCommunityIdResponse;
import com.dure.imonitor.user.response.GetChatHistoryUsingUserIdResponse;
import com.dure.imonitor.user.response.GetCommunityListForUserResponse;
import com.dure.imonitor.user.response.GetCountryListResponse;
import com.dure.imonitor.user.response.GetProvinceDistrictListResponse;
import com.dure.imonitor.user.response.GetRoleListResponse;
import com.dure.imonitor.user.response.GetUsersByCommunityIdResponse;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;




public class ResponseUtils {
	
static MongoTemplate mongoTemplate ;
	
	
	public static List<GetApplicantByCommunityIdResponse> getApplicantByCommunityIdResponse(List<UserDTO> userDTOList,List<UserRegistrationInfo> userRegistrationInfoList) {

		List<GetApplicantByCommunityIdResponse> getApplicantByCommunityIdResponseList = new LinkedList();

		for (UserDTO userDTO : userDTOList) {
			
				RegistrationInfoList regInfoDataList = getRegistrationInfoDataList(userDTO,userRegistrationInfoList);
				NotificationIndicator notificationIndicator = new NotificationIndicator();
				if(userDTO.getNotificationIndicator()!=null)
				{
					notificationIndicator = userDTO.getNotificationIndicator();
				}
				else
				{
					notificationIndicator.setCms(true);
					notificationIndicator.setAdmin(true);
					notificationIndicator.setDicussionBoard(true);
					notificationIndicator.setGroup(true);
					notificationIndicator.setPeer(true);
					
				}
				GetApplicantByCommunityIdResponse getApplicantByCommunityIdResponse = new GetApplicantByCommunityIdResponse(
						userDTO.getId(), userDTO.getUserName() != null ? userDTO.getUserName() : null,
						userDTO.getProfile() != null ? userDTO.getProfile().getNickName() : null,
						userDTO.getProfile() != null ? userDTO.getProfile().getAvtaar() : null, userDTO.getRoleId(),
						userDTO.getRoleType(), userDTO.getCommunityId(),
						userDTO.getDeviceDetails() != null ? userDTO.getDeviceDetails().getSerialNumber() : null,
						userDTO.getProfile() != null ? userDTO.getProfile().getPhoneNumber() : null,
						userDTO.getCommunicationDetails() != null ? userDTO.getCommunicationDetails().getFcmId() : null,
						userDTO.getProfile() != null ? userDTO.getProfile() : null, userDTO.getIsActive(),
						userDTO.getLocationFlag() != null ? userDTO.getLocationFlag() : Boolean.FALSE,
						userDTO.getUserLocationDetails() != null ? userDTO.getUserLocationDetails() : null,null,null,null,userDTO.getSocialChannelDetails(),userDTO.getCommunityRegionList(),
						userDTO.getRegionFlag(),userDTO.getSocialMediaFlag(),userDTO.getNearmeDetails() != null ? userDTO.getNearmeDetails() : null,userDTO.getHealthWorkerId() != null ? userDTO.getHealthWorkerId() : null,
						userDTO.getIsUserBlocked() != null ? userDTO.getIsUserBlocked() : Boolean.FALSE,
						regInfoDataList,userDTO.getIsUserApproved() != null ? userDTO.getIsUserApproved() : Boolean.FALSE ,
						userDTO.getIsUserDeclined() != null ? userDTO.getIsUserDeclined() : Boolean.FALSE,notificationIndicator
								
						);
				
				 
						
						getApplicantByCommunityIdResponseList.add(getApplicantByCommunityIdResponse);
			}
		return getApplicantByCommunityIdResponseList;
			
			
			
	}

	private static RegistrationInfoList getRegistrationInfoDataList(UserDTO userDTO,
			List<UserRegistrationInfo> userRegistrationInfoList) {
		RegistrationInfoList registrationInfoList = new RegistrationInfoList();
		try {
			boolean condition = userDTO != null && userDTO.getId() != null && userRegistrationInfoList != null;
			if(condition) {
				for(UserRegistrationInfo userRegInfo : userRegistrationInfoList) {
					boolean condition1 = userRegInfo != null && userRegInfo.getUserId() != null && userRegInfo.getUserId().equals(userDTO.getId()) && userRegInfo.getRegistrationInfoList()!= null;
					if(condition1) {
						registrationInfoList = userRegInfo.getRegistrationInfoList();
						return registrationInfoList;
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return registrationInfoList;
	}

	public static List<GetNearmeByCommunityIdResponse> getNearmeByCommunityIdResponse(List<NearmeDTO> nearmeDTOList,
			List<NearmeTypeDTO> nearmeTypeDTOList) {
		List<GetNearmeByCommunityIdResponse> getNearmeByCommunityIdResponseList = new LinkedList();
		JSONObject nearmeTypeData = new JSONObject();
		String barangay = null;
		String region = null;
		for (NearmeTypeDTO aNearmeTypeDTOList : nearmeTypeDTOList) {
			nearmeTypeData.put(aNearmeTypeDTOList.getType(), aNearmeTypeDTOList.getIconUrl());
		}
		for (NearmeDTO nearmeDTO : nearmeDTOList) {
			if(nearmeDTO.getExtensionData() != null && nearmeDTO.getExtensionData().size()>0) {
				for(int j=0;j<nearmeDTO.getExtensionData().size();j++) {
					if(nearmeDTO.getExtensionData().getJSONObject(j).containsKey("Barangay")) {
						barangay = nearmeDTO.getExtensionData().getJSONObject(j).getString("Barangay");
					}
					if(nearmeDTO.getExtensionData().getJSONObject(j).containsKey("Region")) {
						region = nearmeDTO.getExtensionData().getJSONObject(j).getString("Region");
					}
				}
				
			}
			/*if (nearmeTypeData.containsKey(nearmeDTO.getType())) {
				GetNearmeByCommunityIdResponse getNearmeByCommunityIdResponse = new GetNearmeByCommunityIdResponse(
						nearmeDTO.getId(), nearmeDTO.getCommunityId(), nearmeDTO.getName(), nearmeDTO.getDescription(),
						nearmeDTO.getCode(), nearmeDTO.getEmail(), nearmeDTO.getPhone(), nearmeDTO.getLatitude(),
						nearmeDTO.getLongitude(), nearmeDTO.getCountry(), nearmeDTO.getState(), nearmeDTO.getDistrict(),
						nearmeDTO.getCity(), nearmeDTO.getArea(), nearmeDTO.getPostalCode(), nearmeDTO.getType(),
						nearmeDTO.getSubtype(), nearmeDTO.getTags(), nearmeDTO.getScope(),
						nearmeDTO.getApplicantsCount(), nearmeDTO.getAvgRatings(), nearmeDTO.getAddress(),
						nearmeDTO.getAdditionalInfo(), nearmeDTO.getOtherRemarks(), nearmeDTO.getIsactive(),
						nearmeDTO.getLanguageId(), nearmeDTO.getLocation(), nearmeDTO.getCreatedDate(),
						nearmeDTO.getCreatedBy(), nearmeDTO.getLastModifiedDate(), nearmeDTO.getLastModifiedBy(),
						nearmeTypeData.getString(nearmeDTO.getType()),null,
						barangay != null ? barangay : null,region !=null ? region : null);
				getNearmeByCommunityIdResponseList.add(getNearmeByCommunityIdResponse);
			} else {
				GetNearmeByCommunityIdResponse getNearmeByCommunityIdResponse = new GetNearmeByCommunityIdResponse(
						nearmeDTO.getId(), nearmeDTO.getCommunityId(), nearmeDTO.getName(), nearmeDTO.getDescription(),
						nearmeDTO.getCode(), nearmeDTO.getEmail(), nearmeDTO.getPhone(), nearmeDTO.getLatitude(),
						nearmeDTO.getLongitude(), nearmeDTO.getCountry(), nearmeDTO.getState(), nearmeDTO.getDistrict(),
						nearmeDTO.getCity(), nearmeDTO.getArea(), nearmeDTO.getPostalCode(), nearmeDTO.getType(),
						nearmeDTO.getSubtype(), nearmeDTO.getTags(), nearmeDTO.getScope(),
						nearmeDTO.getApplicantsCount(), nearmeDTO.getAvgRatings(), nearmeDTO.getAddress(),
						nearmeDTO.getAdditionalInfo(), nearmeDTO.getOtherRemarks(), nearmeDTO.getIsactive(),
						nearmeDTO.getLanguageId(), nearmeDTO.getLocation(), nearmeDTO.getCreatedDate(),
						nearmeDTO.getCreatedBy(), nearmeDTO.getLastModifiedDate(), nearmeDTO.getLastModifiedBy(), null,
						null,barangay != null ? barangay : null,region !=null ? region : null);*/
			GetNearmeByCommunityIdResponse getNearmeByCommunityIdResponse = new GetNearmeByCommunityIdResponse(nearmeDTO.getId(), nearmeDTO.getCommunityId(), nearmeDTO.getName() ,
                    nearmeDTO.getDescription(), nearmeDTO.getEmail(), nearmeDTO.getPhone(),nearmeDTO.getLatitude(), nearmeDTO.getLongitude(), nearmeDTO.getCountry(), nearmeDTO.getState() ,
                    nearmeDTO.getDistrict(),nearmeDTO.getCity() != null ? nearmeDTO.getCity():null,nearmeDTO.getType() != null ? nearmeDTO.getType():null ,nearmeDTO.getScope(), nearmeDTO.getAvgRatings(), null !=barangay? barangay :null , null !=region?region:null,
                    		nearmeDTO.getCategory());
                    if (nearmeTypeData.containsKey(nearmeDTO.getType())) { 
                getNearmeByCommunityIdResponse.setType(nearmeTypeData.getString(nearmeDTO.getType()));
            }
                getNearmeByCommunityIdResponseList.add(getNearmeByCommunityIdResponse);
		}
		return getNearmeByCommunityIdResponseList;
	}

	public static List<SearchNearmeByCommunityIdResponse> searchNearmeByCommunityIdResponse(
			List<NearmeDTO> nearmeDTOList) {

		List<SearchNearmeByCommunityIdResponse> searchNearmeByCommunityIdResponseList = new LinkedList();

		for (NearmeDTO nearmeDTO : nearmeDTOList) {

			SearchNearmeByCommunityIdResponse searchNearmeByCommunityIdResponse = new SearchNearmeByCommunityIdResponse(
					nearmeDTO.getId(), nearmeDTO.getCommunityId(), nearmeDTO.getName(), nearmeDTO.getDescription(),
					nearmeDTO.getCode(), nearmeDTO.getEmail(), nearmeDTO.getPhone(), nearmeDTO.getLatitude(),
					nearmeDTO.getLongitude(), nearmeDTO.getCountry(), nearmeDTO.getState(), nearmeDTO.getDistrict(),
					nearmeDTO.getCity(), nearmeDTO.getArea(), nearmeDTO.getPostalCode(), nearmeDTO.getType(),
					nearmeDTO.getSubtype(), nearmeDTO.getTags(), nearmeDTO.getScope(), nearmeDTO.getApplicantsCount(),
					nearmeDTO.getAvgRatings(), nearmeDTO.getAddress(), nearmeDTO.getAdditionalInfo(),
					nearmeDTO.getOtherRemarks(), nearmeDTO.getIsactive(), nearmeDTO.getLanguageId(),
					nearmeDTO.getCreatedDate(), nearmeDTO.getCreatedBy(), nearmeDTO.getLastModifiedDate(),
					nearmeDTO.getLastModifiedBy(), nearmeDTO.getDistance());

			searchNearmeByCommunityIdResponseList.add(searchNearmeByCommunityIdResponse);
		}

		return searchNearmeByCommunityIdResponseList;
	}

	public static List<GetNearmeByIdResponse> getNearmeByIdResponse(List<NearmeDTO> nearmeDTOList) {

		List<GetNearmeByIdResponse> getNearmeByIdResponseList = new LinkedList();

		for (NearmeDTO nearmeDTO : nearmeDTOList) {
			
			GetNearmeByIdResponse getNearmeByIdResponse = new GetNearmeByIdResponse(nearmeDTO.getId(),
					nearmeDTO.getCommunityId(), nearmeDTO.getName(), nearmeDTO.getDescription(), nearmeDTO.getCode(),
					nearmeDTO.getEmail(), nearmeDTO.getPhone(), nearmeDTO.getLatitude(), nearmeDTO.getLongitude(),
					nearmeDTO.getCountry(), nearmeDTO.getState(), nearmeDTO.getDistrict(), nearmeDTO.getCity(),
					nearmeDTO.getArea(), nearmeDTO.getPostalCode(), nearmeDTO.getType(), nearmeDTO.getSubtype(),
					nearmeDTO.getTags(), nearmeDTO.getScope(), nearmeDTO.getApplicantsCount(),
					nearmeDTO.getAvgRatings(), nearmeDTO.getAddress(), nearmeDTO.getAdditionalInfo(),
					nearmeDTO.getOtherRemarks(), nearmeDTO.getIsactive(), nearmeDTO.getLanguageId(),
					nearmeDTO.getLocation(), nearmeDTO.getCreatedDate(), nearmeDTO.getCreatedBy(),
					nearmeDTO.getLastModifiedDate(), nearmeDTO.getLastModifiedBy());

			getNearmeByIdResponseList.add(getNearmeByIdResponse);
		}

		return getNearmeByIdResponseList;
	}

	public static List<GetSurveyByCommunityIdResponse> getSurveyByCommunityIdResponse(
			List<MasterSurveyDTO> masterSurveyDTOList) {

		List<GetSurveyByCommunityIdResponse> getSurveyByCommunityIdResponseList = new LinkedList();

		for (MasterSurveyDTO masterSurveyDTO : masterSurveyDTOList) {

			GetSurveyByCommunityIdResponse getServiceByCommunityIdResponse = new GetSurveyByCommunityIdResponse(
					masterSurveyDTO.getSurveyId(), masterSurveyDTO.getCommunityId(), masterSurveyDTO.getName(),
					masterSurveyDTO.getStatus(), masterSurveyDTO.getChannelType(), masterSurveyDTO.getLocation(),
					masterSurveyDTO.getDescription(), masterSurveyDTO.getIconUrl(), masterSurveyDTO.getSequenceId(),
					masterSurveyDTO.getIsSectionEnabled() != null ? masterSurveyDTO.getIsSectionEnabled()
							: Boolean.FALSE,
					masterSurveyDTO.getIsActive(),masterSurveyDTO.getIsAIspecific(),masterSurveyDTO.getSurveyScoreFlag(),masterSurveyDTO.getRoleType(),
					masterSurveyDTO.getRoleId(),masterSurveyDTO.getSpecialSurvey(),masterSurveyDTO.getMasterCategory(),masterSurveyDTO.getCategoryName()
					,masterSurveyDTO.getEnableSRVerification(),
					masterSurveyDTO.getCategoryNameList() , masterSurveyDTO.getIsVisibleforApp());
			getSurveyByCommunityIdResponseList.add(getServiceByCommunityIdResponse);
		}

		return getSurveyByCommunityIdResponseList;
	}

	public static List<GetMasterLanguageListResponse> getMasterLanguageList(List<MasterLanguageDTO> langList) {
		List<GetMasterLanguageListResponse> getMasterLanguageListResponseList = new LinkedList();

		for (MasterLanguageDTO masterLanguageDTO : langList) {

			GetMasterLanguageListResponse getMasterLanguageListResponse = new GetMasterLanguageListResponse(
					masterLanguageDTO.getId(), masterLanguageDTO.getName(), masterLanguageDTO.getLocale(),masterLanguageDTO.getIconUrl(),
					masterLanguageDTO.getIsactive());

			getMasterLanguageListResponseList.add(getMasterLanguageListResponse);
		}

		return getMasterLanguageListResponseList;
	}

	public static List<GetMasterContentTypeList> getMasterContentTypeList(List<MasterContentTypeDTO> contentList) {
		List<GetMasterContentTypeList> getMasterContentTypeList = new LinkedList();

		for (MasterContentTypeDTO masterContentTypeDTO : contentList) {

			GetMasterContentTypeList getMasterContentType = new GetMasterContentTypeList(masterContentTypeDTO.getId(),
					masterContentTypeDTO.getContentType(), masterContentTypeDTO.getContentId(),
					masterContentTypeDTO.getContentName(), masterContentTypeDTO.getIsactive());

			getMasterContentTypeList.add(getMasterContentType);
		}

		return getMasterContentTypeList;
	}

	public static List<GetMasterCaseStatusList> getMastercaseStatusList(List<MasterCaseStatusDTO> statusList) {
		List<GetMasterCaseStatusList> getMasterCaseStatusList = new LinkedList();

		for (MasterCaseStatusDTO masterCaseStatusDTO : statusList) {

			GetMasterCaseStatusList getMasterCaseStatus = new GetMasterCaseStatusList(masterCaseStatusDTO.getId(),
					masterCaseStatusDTO.getStatus(), masterCaseStatusDTO.getIsactive());

			getMasterCaseStatusList.add(getMasterCaseStatus);
		}

		return getMasterCaseStatusList;
	}

	public static List<GetCaseSetSurveyByCommunityIdResponse> getCaseSetSurveyByCommunityIdResponse(
			List<CaseSetSurveyDTO> caseSetSurveyDTOList) {

		List<GetCaseSetSurveyByCommunityIdResponse> getCaseSetSurveyByCommunityIdResponseList = new LinkedList();

		for (CaseSetSurveyDTO caseSetSurveyDTO : caseSetSurveyDTOList) {

			GetCaseSetSurveyByCommunityIdResponse getCaseSetSurveyByCommunityIdResponse = new GetCaseSetSurveyByCommunityIdResponse(
					caseSetSurveyDTO.getUserId(),
					caseSetSurveyDTO.getUserDetails() != null ? caseSetSurveyDTO.getUserDetails().getUserName() : null,
					caseSetSurveyDTO.getId(), caseSetSurveyDTO.getSurveyId(), caseSetSurveyDTO.getSectionId());

			getCaseSetSurveyByCommunityIdResponseList.add(getCaseSetSurveyByCommunityIdResponse);
		}

		return getCaseSetSurveyByCommunityIdResponseList;
	}

	public static List<GetCaseSetSurveyByUserIdResponse> getCaseSetSurveyByUserIdResponse(
			List<CaseSetSurveyDTO> caseSetSurveyDTOList,GetCaseSetSurveyByUserIdRequest getCaseSetSurveyByUserIdRequest,List<SurveyScoreDetails> surveyScoreDetails) {
		Boolean flag = Boolean.FALSE;
		List<GetCaseSetSurveyByUserIdResponse> getCaseSetSurveyByUserIdResponseList = new LinkedList();
		List<Long> caseSetSurveyIdList=new ArrayList<>();
		for(SurveyScoreDetails ssd:surveyScoreDetails) 
		{
			caseSetSurveyIdList.add(ssd.getCaseSetSurveyId());
			}
		
		for (CaseSetSurveyDTO caseSetSurveyDTO : caseSetSurveyDTOList) {
			
		
            if(flag) {
            	
            			
            	GetCaseSetSurveyByUserIdResponse getCaseSetSurveyByUserIdResponse = new GetCaseSetSurveyByUserIdResponse(
            			caseSetSurveyDTO.getUserDetails()!=null && caseSetSurveyDTO.getUserDetails().getUserName()!=null?caseSetSurveyDTO.getUserDetails().getUserName():null, caseSetSurveyDTO.getId(),
    					caseSetSurveyDTO.getSurveyId(), null, caseSetSurveyDTO.getCreatedDate(),caseSetSurveyDTO.getSectionIds(),caseSetSurveyDTO.getSurveyName()!=null?caseSetSurveyDTO.getSurveyName():null);
            	if(caseSetSurveyIdList.contains(caseSetSurveyDTO.getId())){
            		for(SurveyScoreDetails ssd:surveyScoreDetails) {
            			if(ssd.getCaseSetSurveyId().equals(caseSetSurveyDTO.getId()))
            		getCaseSetSurveyByUserIdResponse.setScoreDetails(ssd.getScoreDetails()!=null?ssd.getScoreDetails():null); 
            		}
            		}
            	
            	getCaseSetSurveyByUserIdResponse.setSurveyStatus(caseSetSurveyDTO.getSurveyStatus()!=null?caseSetSurveyDTO.getSurveyStatus():null);
            	getCaseSetSurveyByUserIdResponseList.add(getCaseSetSurveyByUserIdResponse);
            }
            else {
            	GetCaseSetSurveyByUserIdResponse getCaseSetSurveyByUserIdResponse = new GetCaseSetSurveyByUserIdResponse(
            			caseSetSurveyDTO.getUserDetails()!=null && caseSetSurveyDTO.getUserDetails().getUserName()!=null?caseSetSurveyDTO.getUserDetails().getUserName():null, caseSetSurveyDTO.getId(),
    					caseSetSurveyDTO.getSurveyId(), caseSetSurveyDTO.getSectionId(),caseSetSurveyDTO.getCreatedDate(),null,
    					caseSetSurveyDTO.getSectionRefId()!=null?Boolean.TRUE:Boolean.FALSE,caseSetSurveyDTO.getSurveyName()!=null?caseSetSurveyDTO.getSurveyName():null);
            	if(caseSetSurveyIdList.contains(caseSetSurveyDTO.getId())){
            		for(SurveyScoreDetails ssd:surveyScoreDetails) {
            			if(ssd.getCaseSetSurveyId().equals(caseSetSurveyDTO.getId()))
            		getCaseSetSurveyByUserIdResponse.setScoreDetails(ssd.getScoreDetails()!=null?ssd.getScoreDetails():null); 
            		}
            		}
            	getCaseSetSurveyByUserIdResponse.setSurveyStatus(caseSetSurveyDTO.getSurveyStatus()!=null?caseSetSurveyDTO.getSurveyStatus():null);
            	getCaseSetSurveyByUserIdResponseList.add(getCaseSetSurveyByUserIdResponse);
            }
		
		}

		return getCaseSetSurveyByUserIdResponseList;
	}

	public static GetCaseSetSurveyDetailsResponse getCaseSetSurveyDetailsResponse(CaseSetSurveyDTO caseSetSurveyDTO,GetCaseSetSurveyDetailsRequest getCaseSetSurveyDetailsRequest,
			LinkedList<String> sectionIdNameMap) {
		if(getCaseSetSurveyDetailsRequest.getMultipleSections()) {
			return new GetCaseSetSurveyDetailsResponse(caseSetSurveyDTO.getId(), caseSetSurveyDTO.getCommunityId(),
					caseSetSurveyDTO.getLanguageId(), caseSetSurveyDTO.getUserId(), caseSetSurveyDTO.getSurveyId(),
					null, caseSetSurveyDTO.getUserDetails(),
					null,
					((Objects.nonNull(caseSetSurveyDTO.getOfflineDate()))
							? CommonUtils.getDateString(caseSetSurveyDTO.getOfflineDate())
							: null),caseSetSurveyDTO.getSectionIds(),caseSetSurveyDTO.getQuestionResponses(), sectionIdNameMap,
					caseSetSurveyDTO.getSurveyPrimaryIds() != null ? caseSetSurveyDTO.getSurveyPrimaryIds() : null);
		}
		else {
			return new GetCaseSetSurveyDetailsResponse(caseSetSurveyDTO.getId(), caseSetSurveyDTO.getCommunityId(),
					caseSetSurveyDTO.getLanguageId(), caseSetSurveyDTO.getUserId(), caseSetSurveyDTO.getSurveyId(),
					caseSetSurveyDTO.getSectionId(), caseSetSurveyDTO.getUserDetails(),
					caseSetSurveyDTO.getQuestionResponse(),
					((Objects.nonNull(caseSetSurveyDTO.getOfflineDate()))
							? CommonUtils.getDateString(caseSetSurveyDTO.getOfflineDate())
							: null),null,null,sectionIdNameMap,null);
		}
		
	}

	public static List<GetRoleListResponse> getCommunitywiseRoleList(List<MasterCommunityRole> roleList) {

		List<GetRoleListResponse> result = new ArrayList<>(roleList.size());

		for (MasterCommunityRole role : roleList) {

			if (!Boolean.TRUE.equals(role.getIsactive())) {
				continue; 
			}

			result.add(new GetRoleListResponse(role.getId(), role.getCommunityId(), role.getRoleName(),
					role.getMasterRoleType(), role.getIsactive()));
		}

		return result;
	}

	public static List<GetContentWiseLikesResponse> getContentWiseLikeList(List<ContentLikes> contentLikeList) {

		List<GetContentWiseLikesResponse> getContentWiseLikesResponseList = new LinkedList();

		for (ContentLikes contentLikes : contentLikeList) {

			GetContentWiseLikesResponse getContentWiseLikesResponse = new GetContentWiseLikesResponse(
					contentLikes.getUserId(), contentLikes.getUserName(), contentLikes.getProfileLink());

			getContentWiseLikesResponseList.add(getContentWiseLikesResponse);
		}

		return getContentWiseLikesResponseList;
	}

	public static List<GetContentWiseCommentsResponse> getContentWiseCommentList(
			List<ContentComments> contentCommentsList) {
		List<GetContentWiseCommentsResponse> getcontentWiseCommentsResponseList = new LinkedList();

		for (ContentComments contentComments : contentCommentsList) {

			GetContentWiseCommentsResponse getContentWiseCommentResponse = new GetContentWiseCommentsResponse(
					contentComments.getUserId(), contentComments.getUserName(), contentComments.getProfileLink(),
					contentComments.getComment());

			getcontentWiseCommentsResponseList.add(getContentWiseCommentResponse);
		}

		return getcontentWiseCommentsResponseList;
	}

	public static List<GetMasterCommunityTypeList> getMasterCommunityTypeList(
			List<MasterCommunityTypeDTO> communityList) {
		List<GetMasterCommunityTypeList> getMasterCommunityTypeList = new LinkedList();

		for (MasterCommunityTypeDTO masterCommunityTypeDTO : communityList) {

			GetMasterCommunityTypeList getMasterCommunityType = new GetMasterCommunityTypeList(
					masterCommunityTypeDTO.getId(), masterCommunityTypeDTO.getCommunityType(),
					masterCommunityTypeDTO.getIsactive());

			getMasterCommunityTypeList.add(getMasterCommunityType);
		}

		return getMasterCommunityTypeList;
	}

	public static List<CommunityDetailsResponse> getCommunityDetailsResponse(List<CommunityDTO> communityDTOList) {
		List<CommunityDetailsResponse> communityDetailsList = new LinkedList();

		for (CommunityDTO communityDTO : communityDTOList) {

			CommunityDetailsResponse communityDetailsResponse = new CommunityDetailsResponse(communityDTO.getId(),
					communityDTO.getEmail(), communityDTO.getEmail(), communityDTO.getProject(),
					communityDTO.getCommunityType(), communityDTO.getSummary(),
					communityDTO.getCommunityLanguageLinking(), communityDTO.getDefaultMapView(),
					communityDTO.getHelpDeskNo(), communityDTO.getLogo(), communityDTO.getRegistrationMode(),
					communityDTO.getCommunityVersion(),
					communityDTO.getCommunityMobileUrl() != null ? communityDTO.getCommunityMobileUrl() : null,
					communityDTO.getCreatedDate(), communityDTO.getLastModifiedDate(),null,null,communityDTO.getLatitude(),communityDTO.getLongitude(),
					communityDTO.getTimezone() != null ? communityDTO.getTimezone() : null);

			communityDetailsList.add(communityDetailsResponse);
		}

		return communityDetailsList;
	}

	public static List<GetProvinceDistrictListResponse> getProvinceDistrictListResponse(List<UserDTO> userDTOList) {

		List<GetProvinceDistrictListResponse> getProvinceDistrictResponseList = new LinkedList();

		JSONObject provinceObject = new JSONObject();
		JSONArray provinceArray = new JSONArray();
		Set<String> districtNames = new HashSet<String>();
		Integer count = 0;
		Boolean flag = false;

		for (UserDTO userDTO : userDTOList) {
			if (userDTO.getLocationDetails() != null) {
				if (provinceObject.containsKey(userDTO.getLocationDetails().getProvince())) {
					if (flag == false)
						provinceArray.remove(provinceArray.lastIndexOf(provinceObject));
					flag = true;
					if (userDTO.getLocationDetails().getDistrict() != null)
						districtNames.add(userDTO.getLocationDetails().getDistrict());
					provinceObject.put(userDTO.getLocationDetails().getProvince(), districtNames);
				} else {
					if (!provinceObject.isEmpty() && flag == true)
						provinceArray.add(provinceObject);
					provinceObject = new JSONObject();
					districtNames = new HashSet<String>();
					if (userDTO.getLocationDetails().getDistrict() != null)
						districtNames.add(userDTO.getLocationDetails().getDistrict());
					if (userDTO.getLocationDetails().getProvince() != null) {
						provinceObject.put(userDTO.getLocationDetails().getProvince(), districtNames);
						provinceArray.add(provinceObject);
					}
					flag = false;
				}

			}
			count++;

			if (provinceObject != null && userDTOList.size() == count && provinceArray.isEmpty()) {
				provinceArray.add(provinceObject);
			}

		}
		GetProvinceDistrictListResponse getProvinceDistrictListResponse = new GetProvinceDistrictListResponse(
				provinceArray);

		getProvinceDistrictResponseList.add(getProvinceDistrictListResponse);
		return getProvinceDistrictResponseList;
	}

	public static List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityId(
			List<ServiceQuestions> masterServiceQuestions, List<AnalyticCaseSetServiceQuestionAnswersDTO> dtoList) {

		List<GetServiceAnalysisByCommunityIdResponse> responseList = new ArrayList<GetServiceAnalysisByCommunityIdResponse>();
		List<QuestionResponseAnalysis> questionResponseList = new ArrayList<QuestionResponseAnalysis>();

		for (AnalyticCaseSetServiceQuestionAnswersDTO analyticCaseSetServiceQuestionAnswersDTO : dtoList) {
			questionResponseList = new ArrayList<QuestionResponseAnalysis>();
			// Check if question is active
			for (QuestionResponseAnalysis questions : analyticCaseSetServiceQuestionAnswersDTO
					.getQuestionResponseAnalysis()) {
				if (masterServiceQuestions.stream()
						.anyMatch(item -> item.getQuestion()!=null && item.getQuestion().equals(questions.getQuestionName()))) {
					questionResponseList.add(questions);
				}
			}
			analyticCaseSetServiceQuestionAnswersDTO.setQuestionResponseAnalysis(questionResponseList);
			GetServiceAnalysisByCommunityIdResponse getServiceAnalysisByCommunityIdResponse = new GetServiceAnalysisByCommunityIdResponse(
					analyticCaseSetServiceQuestionAnswersDTO.getCaseId(),
					analyticCaseSetServiceQuestionAnswersDTO.getUserId(),
					analyticCaseSetServiceQuestionAnswersDTO.getCommunityId(),
					analyticCaseSetServiceQuestionAnswersDTO.getUserName(),
					analyticCaseSetServiceQuestionAnswersDTO.getNickName(),
					analyticCaseSetServiceQuestionAnswersDTO.getCreatedDate(),
					analyticCaseSetServiceQuestionAnswersDTO.getServiceId(),
					analyticCaseSetServiceQuestionAnswersDTO.getServiceName(),
					analyticCaseSetServiceQuestionAnswersDTO.getCaseStatus(),
					analyticCaseSetServiceQuestionAnswersDTO.getQuestionResponseAnalysis(),
					analyticCaseSetServiceQuestionAnswersDTO.getLanguageId(),
					analyticCaseSetServiceQuestionAnswersDTO.getChannelType(),
					analyticCaseSetServiceQuestionAnswersDTO.getCaseCategory(),
					analyticCaseSetServiceQuestionAnswersDTO.getLocationDetails(),
					analyticCaseSetServiceQuestionAnswersDTO.getCaseHistory(),
					analyticCaseSetServiceQuestionAnswersDTO.getCaseReport(),null,
					analyticCaseSetServiceQuestionAnswersDTO.getLastModifiedDate(),
					analyticCaseSetServiceQuestionAnswersDTO.getTownship(),null,
					analyticCaseSetServiceQuestionAnswersDTO.getCompleteCasesattus()!=null?analyticCaseSetServiceQuestionAnswersDTO.getCompleteCasesattus():null,
							analyticCaseSetServiceQuestionAnswersDTO.getHealthWorkerId()!=null?analyticCaseSetServiceQuestionAnswersDTO.getHealthWorkerId():null);
			
					
			responseList.add(getServiceAnalysisByCommunityIdResponse);
		}

		return responseList;
	}

	public static List<GetChatHistoryUsingUserIdResponse> getChatHistoryUsingUserIdResponse(
			List<UserChatHistoryDTO> userChatHistoryDTOList) {

		List<GetChatHistoryUsingUserIdResponse> getChatHistoryUsingUserIdResponseList = new LinkedList();

		for (UserChatHistoryDTO userChatHistoryDTO : userChatHistoryDTOList) {
			GetChatHistoryUsingUserIdResponse getChatHistoryUsingUserIdResponse = new GetChatHistoryUsingUserIdResponse(
					userChatHistoryDTO.getId(), userChatHistoryDTO.getCommunityId(),
					userChatHistoryDTO.getMsgSenderUserId(), userChatHistoryDTO.getMsgRecieverUserId(),
					userChatHistoryDTO.getNoOfMsgsSend(),userChatHistoryDTO.getType());
			getChatHistoryUsingUserIdResponseList.add(getChatHistoryUsingUserIdResponse);
		}

		return getChatHistoryUsingUserIdResponseList;
	}

	public static List<GetCountryListResponse> getCountryListResponse(List<UserDTO> userDTOList) {
		List<GetCountryListResponse> getCountryResponseList = new LinkedList();
		Set<String> countryNames = new HashSet<String>();

		for (UserDTO userDTO : userDTOList) {
			if (userDTO.getLocationDetails() != null && userDTO.getLocationDetails().getCountry() != null
					&& !countryNames.contains(userDTO.getLocationDetails().getCountry())) {
				countryNames.add(userDTO.getLocationDetails().getCountry());
			}
		}
		GetCountryListResponse getCountryListResponse = new GetCountryListResponse(countryNames);
		getCountryResponseList.add(getCountryListResponse);
		return getCountryResponseList;
	}

	 public static GetTranslationsByCommunityIdForRegisteredLanguagesResponse getTranslationListByCommunityId(
	            List<TranslationsDTO> translationsDTOList) {
	        GetTranslationsByCommunityIdForRegisteredLanguagesResponse getTranslationObjectMap = new GetTranslationsByCommunityIdForRegisteredLanguagesResponse();
	        Map<String, String> labelObject;
	        Multimap<String, List<String>> multimap = ArrayListMultimap.create();
	        JSONObject languageObject = new JSONObject();
	        JSONArray languageArray = new JSONArray();

	        // Extract and sort the languages numerically
	        List<Integer> languages = new ArrayList<>();
	        for (TranslationsDTO translationsDTO : translationsDTOList) {
	            languages.add(translationsDTO.getLanguageId());
	        }
	        Collections.sort(languages);

	        // Create the sorted languageArray
	        for (Integer language : languages) {
	            languageArray.add(language);
	        }

	        // Initialize label lists in multimap for all keys
	        for (TranslationsDTO translationsDTO : translationsDTOList) {
	            labelObject = translationsDTO.getLabel();
	            for (String key : labelObject.keySet()) {
	                if (!multimap.containsKey(key)) {
	                    List<String> valuesList = new ArrayList<>(Collections.nCopies(languages.size(), ""));
	                    multimap.put(key, valuesList);
	                }
	            }
	        }

	        // Populate the multimap with values in correct order
	        for (TranslationsDTO translationsDTO : translationsDTOList) {
	            int languageIndex = languages.indexOf(translationsDTO.getLanguageId());
	            labelObject = translationsDTO.getLabel();
	            for (Map.Entry<String, String> entry : labelObject.entrySet()) {
	                for (List<String> valuesList : multimap.get(entry.getKey())) {
	                    valuesList.set(languageIndex, entry.getValue());
	                }
	            }
	        }

	        languageObject.put("language", languageArray);
	        JSONObject responseObject = new JSONObject();
	        for (String field : multimap.keySet()) {
	            Collection<List<String>> listsCollection = multimap.get(field);
	            List<String> mergedList = new ArrayList<>();
	            for (List<String> list : listsCollection) {
	                mergedList.addAll(list);
	            }
	            responseObject.put(field, mergedList);
	        }
	        getTranslationObjectMap.setLanguageObject(languageObject);
	        getTranslationObjectMap.setLabelObject(responseObject);
	        return getTranslationObjectMap;
	    }
	

	


	public static List<GetTypesByCommunityIdResponse> getNearmeTypeResponse(List<NearmeTypeDTO> nearmeTypeDTOList) {

		List<GetTypesByCommunityIdResponse> getNearmeByCommunityIdResponseList = new LinkedList();

		for (NearmeTypeDTO nearmeTypeDTO : nearmeTypeDTOList) {

			GetTypesByCommunityIdResponse getNearmeByCommunityIdResponse = new GetTypesByCommunityIdResponse(
					nearmeTypeDTO.getId(), nearmeTypeDTO.getType(), nearmeTypeDTO.getLabel(),
					nearmeTypeDTO.getIconUrl(), nearmeTypeDTO.getIsActive(), nearmeTypeDTO.getIsExist());

			getNearmeByCommunityIdResponseList.add(getNearmeByCommunityIdResponse);
		}

		return getNearmeByCommunityIdResponseList;
	}

	public static List<GetForumChatGroupByCommunityIdResponse> getForumChatGroupByCommunityIdResponse(
			List<ForumChatDTO> forumChatDTOList) {

		List<GetForumChatGroupByCommunityIdResponse> getForumChatGroupByCommunityIdResponseList = new LinkedList();

		for (ForumChatDTO forumChatDTO : forumChatDTOList) {
			GetForumChatGroupByCommunityIdResponse getForumChatGroupByCommunityIdResponse = new GetForumChatGroupByCommunityIdResponse(
					forumChatDTO.getId(), forumChatDTO.getCommunityId(), forumChatDTO.getGroupName(),
					forumChatDTO.getLabel(), forumChatDTO.getIconUrl(),
					forumChatDTO.getIsModeratorRequired() != null ? forumChatDTO.getIsModeratorRequired()
							: Boolean.TRUE,
					forumChatDTO.getIsactive(),forumChatDTO.getModeratorRoleId() != null ? forumChatDTO.getModeratorRoleId() : null,
					forumChatDTO.getModeratorRoleType() != null ? forumChatDTO.getModeratorRoleType() : null,
					forumChatDTO.getModeratorName() != null ? forumChatDTO.getModeratorName() : null,
					forumChatDTO.getModeratorUserId() != null ? forumChatDTO.getModeratorUserId() : null,
					forumChatDTO.getIsForumOpen() != null ? forumChatDTO.getIsForumOpen() : Boolean.FALSE,
							forumChatDTO.getForumDescription()!= null ? forumChatDTO.getForumDescription() : null,forumChatDTO.getOrganisation()!= null ? forumChatDTO.getOrganisation() : null,forumChatDTO.getIsPinned()!=null?forumChatDTO.getIsPinned() :Boolean.FALSE ,
									forumChatDTO.getIsVoiceNoteEnabled()!=null?forumChatDTO.getIsVoiceNoteEnabled() :Boolean.FALSE ,forumChatDTO.getPollEnable());
			getForumChatGroupByCommunityIdResponseList.add(getForumChatGroupByCommunityIdResponse);
		}

		return getForumChatGroupByCommunityIdResponseList;
	}

	public static List<GetIconByCommunityIdResponse> getIconByCommunityIdResponse(
			List<MasterIconDTO> masterIconDTOList) {

		List<GetIconByCommunityIdResponse> getIconByCommunityIdResponseList = new LinkedList();

		for (MasterIconDTO masterIconDTO : masterIconDTOList) {
			GetIconByCommunityIdResponse getIconByCommunityIdResponse = new GetIconByCommunityIdResponse(
					masterIconDTO.getId(), masterIconDTO.getCommunityId(), masterIconDTO.getIconUrl(),
					masterIconDTO.getIconName());
			getIconByCommunityIdResponseList.add(getIconByCommunityIdResponse);
		}

		return getIconByCommunityIdResponseList;
	}

	public static List<GetAppPagesByCommunityIdResponse> getAppPagesByCommunityIdResponse(
			List<MasterAppPagesDTO> masterAppPagesDTOList) {

		List<GetAppPagesByCommunityIdResponse> getAppPagesByCommunityIdResponseList = new LinkedList();

		for (MasterAppPagesDTO masterAppPagesDTO : masterAppPagesDTOList) {
			GetAppPagesByCommunityIdResponse getAppPagesByCommunityIdResponse = new GetAppPagesByCommunityIdResponse(
					masterAppPagesDTO.getId(), masterAppPagesDTO.getCommunityId(), masterAppPagesDTO.getAppPageName(),
					masterAppPagesDTO.getIsactive());
			getAppPagesByCommunityIdResponseList.add(getAppPagesByCommunityIdResponse);
		}

		return getAppPagesByCommunityIdResponseList;
	}

	public static List<GetAvatarByCommunityIdResponse> getAvatarByCommunityIdResponse(
			List<MasterAvatarDTO> masterAvatarDTOList) {

		List<GetAvatarByCommunityIdResponse> getAvatarByCommunityIdResponseList = new LinkedList();

		for (MasterAvatarDTO masterAvatarDTO : masterAvatarDTOList) {
			GetAvatarByCommunityIdResponse getAvatarByCommunityIdResponse = new GetAvatarByCommunityIdResponse(
					masterAvatarDTO.getId(), masterAvatarDTO.getCommunityId(), masterAvatarDTO.getNameOfAvatar(),
					masterAvatarDTO.getUrlOfImage());
			getAvatarByCommunityIdResponseList.add(getAvatarByCommunityIdResponse);
		}

		return getAvatarByCommunityIdResponseList;
	}

	public static List<GetUsersForForumChatByCommunityIdResponse> getUsersForForumChatByCommunityIdResponse(
			List<UserDTO> userDTOList) {

		List<GetUsersForForumChatByCommunityIdResponse> getUsersForForumChatByCommunityIdResponseList = new LinkedList();

		for (UserDTO userDTO : userDTOList) {
			GetUsersForForumChatByCommunityIdResponse getUsersForForumChatByCommunityIdResponse = new GetUsersForForumChatByCommunityIdResponse(
					userDTO.getId(), userDTO.getUserName() != null ? userDTO.getUserName() : null,
					userDTO.getProfile() != null ? userDTO.getProfile().getNickName() : null,
					userDTO.getProfile() != null ? userDTO.getProfile().getAvtaar() : null, userDTO.getRoleType(),
					userDTO.getCommunityId(),
					userDTO.getDeviceDetails() != null ? userDTO.getDeviceDetails().getSerialNumber() : null,
					userDTO.getCommunicationDetails() != null ? userDTO.getCommunicationDetails().getFcmId() : null);
			getUsersForForumChatByCommunityIdResponseList.add(getUsersForForumChatByCommunityIdResponse);
		}

		return getUsersForForumChatByCommunityIdResponseList;
	}

	public static List<GetProgramDataByIdResponse> getProgramByCommunityIdResponse(List<ProgramDTO> programDTOList) {

		List<GetProgramDataByIdResponse> getProgramDataByIdResponseList = new LinkedList();

		for (ProgramDTO programDTO : programDTOList) {
			GetProgramDataByIdResponse getProgramDataByIdResponse = new GetProgramDataByIdResponse(programDTO.getId(),
					programDTO.getProgramName(), programDTO.getIsactive(), programDTO.getCommunityList());
			getProgramDataByIdResponseList.add(getProgramDataByIdResponse);
		}

		return getProgramDataByIdResponseList;
	}

	public static List<GetCommunityListForUserResponse> getCommunityListForUser(
			List<CommunityDTO> communityListForUser) {

		List<GetCommunityListForUserResponse> getCommunityListForUserResponseList = new LinkedList();

		for (CommunityDTO communityDTO : communityListForUser) {
			GetCommunityListForUserResponse getCommunityListForUserResponse = new GetCommunityListForUserResponse(
					communityDTO.getId(), communityDTO.getName(), communityDTO.getEmail(), communityDTO.getProject(),
					communityDTO.getCommunityType(), communityDTO.getSummary(),
					communityDTO.getCommunityLanguageLinking(), communityDTO.getDefaultMapView(),
					communityDTO.getHelpDeskNo(), communityDTO.getLogo(), communityDTO.getRegistrationMode(),
					communityDTO.getCommunityVersion(), communityDTO.getCreatedDate(),
					communityDTO.getLastModifiedDate());
			getCommunityListForUserResponseList.add(getCommunityListForUserResponse);
		}

		return getCommunityListForUserResponseList;
	}

	public static List<GetMasterViewTypeList> getViewTypeList(List<MasterViewTypeDTO> masterViewTypeDTOList) {

		List<GetMasterViewTypeList> getViewTypeList = new LinkedList();

		for (MasterViewTypeDTO masterViewTypeDTO : masterViewTypeDTOList) {

			GetMasterViewTypeList getMasterViewTypeList = new GetMasterViewTypeList(masterViewTypeDTO.getId(),
					masterViewTypeDTO.getViewType(), masterViewTypeDTO.getIsactive());

			getViewTypeList.add(getMasterViewTypeList);
		}

		return getViewTypeList;
	}

	public static List<GetPhrasesForVoiceBotResponse> getPhrasesForVoiceBotResponse(
			List<VoicebotPhrasesDTO> voicebotPhrasesList) {
		List<GetPhrasesForVoiceBotResponse> getPhrasesForVoiceBotResponseList = new LinkedList();

		for (VoicebotPhrasesDTO voicebotPhrasesDTO : voicebotPhrasesList) {
			GetPhrasesForVoiceBotResponse getPhrasesForVoiceBotResponse = new GetPhrasesForVoiceBotResponse(
					voicebotPhrasesDTO.getId(), voicebotPhrasesDTO.getCommunityId(),
					voicebotPhrasesDTO.getComponentId(), voicebotPhrasesDTO.getComponentName(),
					voicebotPhrasesDTO.getPhrases(), voicebotPhrasesDTO.getFreeText(),
					voicebotPhrasesDTO.getTalkBackBasedOnQuestions(), voicebotPhrasesDTO.getLanguageId());
			getPhrasesForVoiceBotResponseList.add(getPhrasesForVoiceBotResponse);
		}

		return getPhrasesForVoiceBotResponseList;
	}

	public static List<GetUsersByCommunityIdResponse> getUsersByCommunityIdRequest(List<UserDTO> userDTOList, Map<Long, Boolean> roleIDDistrictMap) {
		List<GetUsersByCommunityIdResponse> getUserByCommunityIdResponseList = new LinkedList();
		
		for (UserDTO userDTO : userDTOList) {
			GetUsersByCommunityIdResponse getUsersByCommunityIdResponse = new GetUsersByCommunityIdResponse(
					userDTO.getId(), userDTO.getUserName() != null ? userDTO.getUserName() : null,
					userDTO.getProfile() != null ? userDTO.getProfile().getNickName() : null,
					userDTO.getProfile() != null ? userDTO.getProfile().getAvtaar() : null, userDTO.getRoleId(),
					userDTO.getRoleType(), userDTO.getCommunityId(),
					userDTO.getDeviceDetails() != null ? userDTO.getDeviceDetails().getSerialNumber() : null,
					userDTO.getCommunicationDetails() != null ? userDTO.getCommunicationDetails().getFcmId() : null,
					userDTO.getIsActive(), userDTO.getCountOfMsgs() != null ? userDTO.getCountOfMsgs() : 0,
				    userDTO.getIsUserBlocked() != null ? userDTO.getIsUserBlocked():Boolean.FALSE
				    		,(null != roleIDDistrictMap && !roleIDDistrictMap.isEmpty()) ? roleIDDistrictMap.get(userDTO.getRoleId()): null);

			getUserByCommunityIdResponseList.add(getUsersByCommunityIdResponse);
		}

		return getUserByCommunityIdResponseList;
	}

	public static List<GetCalendarReminderForRasaBotByApplicantIdResponse> getCalendarReminderForRasaBotByApplicantIdResponse(
			List<CalendarRemindersDTO> listOfCalendarReminderForRasaBotDTO) {

		List<GetCalendarReminderForRasaBotByApplicantIdResponse> getCalendarReminderForRasaBotByApplicantIdList = new LinkedList();

		for (CalendarRemindersDTO calendarReminderForRasaBotDTO : listOfCalendarReminderForRasaBotDTO) {

			GetCalendarReminderForRasaBotByApplicantIdResponse getCalendarReminderForRasaBotByApplicantIdResponse = new GetCalendarReminderForRasaBotByApplicantIdResponse(
					calendarReminderForRasaBotDTO.getId(), calendarReminderForRasaBotDTO.getCommunityId(),
					calendarReminderForRasaBotDTO.getUserId(),
					calendarReminderForRasaBotDTO.getTitle() != null ? calendarReminderForRasaBotDTO.getTitle() : null,
					calendarReminderForRasaBotDTO.getStartDate() != null ? calendarReminderForRasaBotDTO.getStartDate()
							: null,
					calendarReminderForRasaBotDTO.getEndDate() != null ? calendarReminderForRasaBotDTO.getEndDate()
							: null,
					calendarReminderForRasaBotDTO.getUnit() != null ? calendarReminderForRasaBotDTO.getUnit() : null,
					calendarReminderForRasaBotDTO.getDescription() != null
							? calendarReminderForRasaBotDTO.getDescription()
							: null,
					calendarReminderForRasaBotDTO.getQuery() != null ? calendarReminderForRasaBotDTO.getQuery() : null,
					calendarReminderForRasaBotDTO.getTimeDuration() != null
							? calendarReminderForRasaBotDTO.getTimeDuration()
							: null,
					calendarReminderForRasaBotDTO.getCronExpression() != null
							? calendarReminderForRasaBotDTO.getCronExpression()
							: null);

			getCalendarReminderForRasaBotByApplicantIdList.add(getCalendarReminderForRasaBotByApplicantIdResponse);
		}

		return getCalendarReminderForRasaBotByApplicantIdList;
	}

	public static List<GetSurveyAnalysisByCommunityIdResponse> getSurveyAnalysisByCommunityId(
			List<SurveySectionQuestions> surveyQuestions,List<SurveyScoreDetails> surveyScoreList, List<CaseSetSurveyDTO> dtoList) {
		List<GetSurveyAnalysisByCommunityIdResponse> responseList = new ArrayList<GetSurveyAnalysisByCommunityIdResponse>();
		for (CaseSetSurveyDTO caseSetSurveyQuestionAnswersDTO : dtoList) {
			
			List<QuestionResponse> questionResponses = new ArrayList<QuestionResponse>();
			// @TODO Need to discuss on how to show url for text answers
			if(caseSetSurveyQuestionAnswersDTO.getQuestionResponses() != null && caseSetSurveyQuestionAnswersDTO.getQuestionResponses().size()>0) {
				caseSetSurveyQuestionAnswersDTO.setQuestionResponses(caseSetSurveyQuestionAnswersDTO.getQuestionResponses());
			}
			else {
				if (caseSetSurveyQuestionAnswersDTO.getQuestionResponse() != null) {
				for (QuestionResponse questionResponse : caseSetSurveyQuestionAnswersDTO.getQuestionResponse()) {
					
					if (surveyQuestions.stream()
							.anyMatch(item -> item.getSurveySectionQuestionId().equals(questionResponse.getId()))) {
						boolean condition = ((questionResponse.getQuestion() != null && questionResponse.getQuestion().contains("https"))
										|| (caseSetSurveyQuestionAnswersDTO.getChannelType() != null && ("WHATSAPP"
												.contains(caseSetSurveyQuestionAnswersDTO.getChannelType().toUpperCase())
												|| "IVR".contains(caseSetSurveyQuestionAnswersDTO.getChannelType().toUpperCase())
												|| "USSD".contains(
														caseSetSurveyQuestionAnswersDTO.getChannelType().toUpperCase())))) && questionResponse.getDescription() != null;
						if (condition)
							questionResponse.setQuestion(questionResponse.getDescription());
						if (questionResponse.getResponse() != null && questionResponse.getResponse().getValue() != null
								&& questionResponse.getResponse().getValue().toString()
										.contains("https://api.twilio.com")) {
							JSONArray array = new JSONArray();
							array.add("Voice response uploaded");
							questionResponse.setQuestion(questionResponse.getDescription());
							questionResponse.getResponse().setValue(array);
						}
						questionResponses.add(questionResponse);
					}
				}
				caseSetSurveyQuestionAnswersDTO.setQuestionResponse(questionResponses);
			}
			}
			
			GetSurveyAnalysisByCommunityIdResponse getSurveyAnalysisByCommunityIdResponse = new GetSurveyAnalysisByCommunityIdResponse();
			getSurveyAnalysisByCommunityIdResponse.setCaseId(caseSetSurveyQuestionAnswersDTO.getId());
			getSurveyAnalysisByCommunityIdResponse.setUserId(caseSetSurveyQuestionAnswersDTO.getUserId());	
			getSurveyAnalysisByCommunityIdResponse.setCommunityId(caseSetSurveyQuestionAnswersDTO.getCommunityId());
			if (caseSetSurveyQuestionAnswersDTO.getUserDetails() != null) {
			getSurveyAnalysisByCommunityIdResponse.setUserName(
					caseSetSurveyQuestionAnswersDTO.getUserDetails().getUserName() != null
			? caseSetSurveyQuestionAnswersDTO.getUserDetails().getUserName()
			: "");
			}
			getSurveyAnalysisByCommunityIdResponse.setSectionId(caseSetSurveyQuestionAnswersDTO.getSectionId()!=null?caseSetSurveyQuestionAnswersDTO.getSectionId():null);
			getSurveyAnalysisByCommunityIdResponse.setCreatedDate(caseSetSurveyQuestionAnswersDTO.getCreatedDate());	
			getSurveyAnalysisByCommunityIdResponse.setSurveyId(caseSetSurveyQuestionAnswersDTO.getSurveyId() != null ? caseSetSurveyQuestionAnswersDTO.getSurveyId() : null);
			getSurveyAnalysisByCommunityIdResponse.setSurveyName(caseSetSurveyQuestionAnswersDTO.getSurveyName() != null
								? caseSetSurveyQuestionAnswersDTO.getSurveyName(): "");
			getSurveyAnalysisByCommunityIdResponse.setHealthWorkerId(
							caseSetSurveyQuestionAnswersDTO != null ? caseSetSurveyQuestionAnswersDTO.getHealthWorkerId() : null);
			getSurveyAnalysisByCommunityIdResponse.setHealthWorkerUserName(
					caseSetSurveyQuestionAnswersDTO != null ? caseSetSurveyQuestionAnswersDTO.getHealthWorkerUserName() : null);
				
			
											if(surveyScoreList!=null && surveyScoreList.size()>0) {
												for(SurveyScoreDetails ssd:surveyScoreList) {
													if(ssd.getUserId().equals(caseSetSurveyQuestionAnswersDTO.getUserId())) {
														for(Map.Entry<String,Integer> entry:ssd.getScoreDetails().entrySet()){
														getSurveyAnalysisByCommunityIdResponse.setSurveyScore(entry.getValue());				
														}}
												}
											}
											
											
							getSurveyAnalysisByCommunityIdResponse.setQuestionResponseAnalysis(caseSetSurveyQuestionAnswersDTO.getQuestionResponse() != null
									? caseSetSurveyQuestionAnswersDTO.getQuestionResponse()
											: null);	
							getSurveyAnalysisByCommunityIdResponse.setLanguageId(caseSetSurveyQuestionAnswersDTO.getLanguageId()); 
							getSurveyAnalysisByCommunityIdResponse.setChannelType(caseSetSurveyQuestionAnswersDTO.getChannelType());
							getSurveyAnalysisByCommunityIdResponse.setSectionIds(caseSetSurveyQuestionAnswersDTO.getSectionIds() != null ? caseSetSurveyQuestionAnswersDTO.getSectionIds() : null);
									getSurveyAnalysisByCommunityIdResponse.setQuestionResponses(caseSetSurveyQuestionAnswersDTO.getQuestionResponses() != null ? caseSetSurveyQuestionAnswersDTO.getQuestionResponses() : null);
									getSurveyAnalysisByCommunityIdResponse.setSectionRefid(caseSetSurveyQuestionAnswersDTO.getSectionRefId());
									responseList.add(getSurveyAnalysisByCommunityIdResponse);
		}
		return responseList;
	}
	
	public static List<SearchNearmeByNameResponse> searchNearmeByNameResponse(
			List<NearmeDTO> nearmeDTOList) {

		List<SearchNearmeByNameResponse> searchNearmeByNameResponseList = new LinkedList();

		for (NearmeDTO nearmeDTO : nearmeDTOList) {

			SearchNearmeByNameResponse searchNearmeByNameResponse = new SearchNearmeByNameResponse(
					nearmeDTO.getId(), nearmeDTO.getCommunityId(), nearmeDTO.getName(), nearmeDTO.getDescription(),
					nearmeDTO.getCode(), nearmeDTO.getEmail(), nearmeDTO.getPhone(), nearmeDTO.getLatitude(),
					nearmeDTO.getLongitude(), nearmeDTO.getCountry(), nearmeDTO.getState(), nearmeDTO.getDistrict(),
					nearmeDTO.getCity(), nearmeDTO.getArea(), nearmeDTO.getPostalCode(), nearmeDTO.getType(),
					nearmeDTO.getSubtype(), nearmeDTO.getTags(), nearmeDTO.getScope(), nearmeDTO.getApplicantsCount(),
					nearmeDTO.getAvgRatings(), nearmeDTO.getAddress(), nearmeDTO.getAdditionalInfo(),
					nearmeDTO.getOtherRemarks(), nearmeDTO.getIsactive(), nearmeDTO.getLanguageId(),
					nearmeDTO.getCreatedDate(), nearmeDTO.getCreatedBy(), nearmeDTO.getLastModifiedDate(),
					nearmeDTO.getLastModifiedBy(), nearmeDTO.getDistance());

			searchNearmeByNameResponseList.add(searchNearmeByNameResponse);
		}

		return searchNearmeByNameResponseList;
	}

	public static List<GetNearmeByNameResponse> getNearmeByNameResponse(List<NearmeDTO> nearmeList) {
		List<GetNearmeByNameResponse> getNearmeByNameResponseList = new LinkedList();
		String barangay = null;
		String region = null;
		
		for (NearmeDTO nearmeDTO : nearmeList) {
			if(nearmeDTO.getExtensionData() != null && nearmeDTO.getExtensionData().size()>0) {
				for(int j=0;j<nearmeDTO.getExtensionData().size();j++) {
					if(nearmeDTO.getExtensionData().getJSONObject(j).containsKey("Barangay")) {
						barangay = nearmeDTO.getExtensionData().getJSONObject(j).getString("Barangay");
					}
					if(nearmeDTO.getExtensionData().getJSONObject(j).containsKey("Region")) {
						region = nearmeDTO.getExtensionData().getJSONObject(j).getString("Region");
					}
				}
				
			}
			GetNearmeByNameResponse getNearmeByNameResponse = new GetNearmeByNameResponse(
						nearmeDTO.getId(), nearmeDTO.getCommunityId(), nearmeDTO.getName(), nearmeDTO.getDescription(),
						nearmeDTO.getCode(), nearmeDTO.getEmail(), nearmeDTO.getPhone(), nearmeDTO.getLatitude(),
						nearmeDTO.getLongitude(), nearmeDTO.getCountry(), nearmeDTO.getState(), nearmeDTO.getDistrict(),
						nearmeDTO.getCity(), nearmeDTO.getArea(), nearmeDTO.getPostalCode(), nearmeDTO.getType(),
						nearmeDTO.getSubtype(), nearmeDTO.getTags(), nearmeDTO.getScope(),
						nearmeDTO.getApplicantsCount(), nearmeDTO.getAvgRatings(), nearmeDTO.getAddress(),
						nearmeDTO.getAdditionalInfo(), nearmeDTO.getOtherRemarks(), nearmeDTO.getIsactive(),
						nearmeDTO.getLanguageId(),nearmeDTO.getLocation() != null ? nearmeDTO.getLocation() : null , nearmeDTO.getCreatedDate(),
						nearmeDTO.getCreatedBy(), nearmeDTO.getLastModifiedDate(), nearmeDTO.getLastModifiedBy(),
						barangay != null ? barangay : null,region !=null ? region : null);
			
			getNearmeByNameResponseList.add(getNearmeByNameResponse);
			
		}
		return getNearmeByNameResponseList;
	}

	public static List<GetServiceByCommunityIdResponse> getServiceByCommunityIdResponse(
			List<MasterServiceDTO> masterServiceDTOList) {

		List<GetServiceByCommunityIdResponse> responseList = new LinkedList<>();

		for (MasterServiceDTO dto : masterServiceDTOList) {

			GetServiceByCommunityIdResponse response = new GetServiceByCommunityIdResponse(dto.getServiceId(),
					dto.getCommunityId(), dto.getName(), dto.getStatus(), dto.getChannelType(), dto.getLocation(),
					dto.getDescription(), dto.getIconUrl(), dto.getSequenceId(), dto.getIsActive(),

					Boolean.FALSE, null, null,

					dto.getIsTransferEnabled(), 0L, 0L, Boolean.FALSE, dto.getIsSectionEnabled(), dto.getIsAIspecific(),
					dto.getServiceInfo(), dto.getCommunityService(), dto.getAudioURL(), dto.getVisibleOnApp(),
					dto.getIsPopUpEnable(),

					null, null, null);

			responseList.add(response);
		}

		return responseList;
	}


	
}