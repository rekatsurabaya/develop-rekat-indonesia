package com.dure.imonitor.getinvolved.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.cases.request.SurveyExcelGenerationRequest;
import com.dure.imonitor.getinvolved.dto.SurveySectionQuestionsDTO;
import com.dure.imonitor.getinvolved.model.MasterSurvey;
import com.dure.imonitor.getinvolved.model.MasterSurveyCategory;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;
import com.dure.imonitor.getinvolved.model.SurveySection;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.model.SurveyWeightageLegends;
import com.dure.imonitor.getinvolved.request.AddSectionAndSectionQuestionRequest;
import com.dure.imonitor.getinvolved.request.AddSurveyCategory;
import com.dure.imonitor.getinvolved.request.AddSurveyDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.AddSurveyRequest;
import com.dure.imonitor.getinvolved.request.AddSurveySectionQuestionRequest;
import com.dure.imonitor.getinvolved.request.AddSurveyWeightageLegendsRequest;
import com.dure.imonitor.getinvolved.request.BulkAddSurveyRequest;
import com.dure.imonitor.getinvolved.request.CheckSurveyBasedOnRegistration;
import com.dure.imonitor.getinvolved.request.CloneMultipleSurveyRequest;
import com.dure.imonitor.getinvolved.request.CloneSurveyQuestionsRequest;
import com.dure.imonitor.getinvolved.request.CloneSurveyToOtherCommunityRequest;
import com.dure.imonitor.getinvolved.request.CloneSurveyToOtherLanguageRequest;
import com.dure.imonitor.getinvolved.request.DeleteSurveyRequest;
import com.dure.imonitor.getinvolved.request.DeleteSurveySectionDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.DeleteSurveySectionQuestionRequest;
import com.dure.imonitor.getinvolved.request.DeleteSurveySectionRequest;
import com.dure.imonitor.getinvolved.request.EditSectionRequest;
import com.dure.imonitor.getinvolved.request.EditSurveyDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.EditSurveyRequest;
import com.dure.imonitor.getinvolved.request.EditSurveySectionQuestionRequest;
import com.dure.imonitor.getinvolved.request.GetMultipleSectionsWithQueResponseBySurveyIdRequest;
import com.dure.imonitor.getinvolved.request.GetOverallSurveyDataRequest;
import com.dure.imonitor.getinvolved.request.GetQuestionsBySurveyAndSectionIdForAllLanguageRequest;
import com.dure.imonitor.getinvolved.request.GetSampleSurveyExcelUNAIDSRequest;
import com.dure.imonitor.getinvolved.request.GetSectionByIdRequest;
import com.dure.imonitor.getinvolved.request.GetSectionBySurveyIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyByCommunityIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyByIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyEvidenceCaptureFlagsRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyQuestionByIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveySectionQuestionsByIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveySectionQuestionsBySectionIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyWeightageLegendsRequest;
import com.dure.imonitor.getinvolved.request.RearrangeSurveySectionQuestionsRequest;
import com.dure.imonitor.getinvolved.request.RearrangeSurveySectionsRequest;
import com.dure.imonitor.getinvolved.request.RearrangeSurveysRequest;
import com.dure.imonitor.getinvolved.request.SetConfiguarationForSurveyRequest;
import com.dure.imonitor.getinvolved.response.GetAllSurveyByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetMultipleSectionsWithQueResponseBySurveyIdResponse;
import com.dure.imonitor.getinvolved.response.GetOverallSurveyDataResponse;
import com.dure.imonitor.getinvolved.response.GetQuestionsBySurveyAndSectionIdForAllLanguageResponse;
import com.dure.imonitor.getinvolved.response.GetSectionByIdResponse;
import com.dure.imonitor.getinvolved.response.GetSectionBySurveyIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyByIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyEvidenceCaptureFlagsResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyQuestionByIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveySectionQuestionsByIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveySectionQuestionsBySectionIdResponse;
import com.dure.imonitor.getinvolved.response.SampleSurveyExcelResponse;
import com.dure.imonitor.getinvolved.response.SurveyBasedOnRegistrationResponse;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.validation.Valid;

public interface SurveyService {

	String addSurveysInBulk(BulkAddSurveyRequest bulkAddSurveyRequest, UserDTO userDTO);

	String addSurvey(AddSurveyRequest addSurveyRequest, UserDTO userDTO);

	String addSectionAndSectionQuestion(AddSectionAndSectionQuestionRequest addSectionAndSectionQuestionsRequest,
			UserDTO userDTO);

	String addSurveySectionQuestion(AddSurveySectionQuestionRequest addSurveySectionQuestionsRequest, UserDTO userDTO);

	String addSurveyDependentQuestions(AddSurveyDependentQuestionRequest addSurveyDependentQuestionRequest,
			UserDTO userDTO);

	String cloneSurveyToOtherCommunity(CloneSurveyToOtherCommunityRequest cloneSurveyToOtherCommunityRequest,
			UserDTO userDTO);

	String cloneSurveyToOtherLanguage(CloneSurveyToOtherLanguageRequest cloneSurveyToOtherLanguageRequest,
			UserDTO userDTO);

	String editSurvey(EditSurveyRequest editSurveyRequest, UserDTO userDTO);

	String editSection(EditSectionRequest editSectionRequest, UserDTO userDTO);

	String editSurveySectionQuestion(EditSurveySectionQuestionRequest editSurveySectionQuestionRequest,
			UserDTO userDTO);

	String rearrangeSurveys(RearrangeSurveysRequest rearrangeSurveysRequest, UserDTO userDTO);

	String rearrangeSurveySections(RearrangeSurveySectionsRequest rearrangeSurveySectionsRequest, UserDTO userDTO);

	String rearrangeSurveySectionQuestions(
			RearrangeSurveySectionQuestionsRequest rearrangeSurveySectionQuestionsRequest, UserDTO userDTO);

	List<GetSurveyByCommunityIdResponse> getSurveyByCommunityId(
			GetSurveyByCommunityIdRequest getSurveyByCommunityIdRequest, UserDTO userDTO);

	List<GetSurveyByIdResponse> getSurveyById(GetSurveyByIdRequest getSurveyByIdRequest, UserDTO userDTO);

	List<GetSectionBySurveyIdResponse> getSectionBySurveyId(GetSectionBySurveyIdRequest getSectionBySurveyIdRequest,
			UserDTO userDTO);

	List<GetSectionByIdResponse> getSectionById(GetSectionByIdRequest getSectionByIdRequest, UserDTO userDTO);

	List<GetSurveySectionQuestionsBySectionIdResponse> getSurveySectionQuestionsBySectionId(
			GetSurveySectionQuestionsBySectionIdRequest getSurveySectionQuestionsBySectionIdRequest, UserDTO userDTO);

	List<GetSurveySectionQuestionsByIdResponse> getSurveySectionQuestionsById(
			GetSurveySectionQuestionsByIdRequest getSurveySectionQuestionsByIdRequest, UserDTO userDTO);

	String deleteSurvey(DeleteSurveyRequest deleteSurveyRequest, UserDTO userDTO);

	String deleteSurveySection(DeleteSurveySectionRequest deleteSurveySectionRequest, UserDTO userDTO);

	String deleteSurveySectionQuestion(DeleteSurveySectionQuestionRequest deleteSurveySectionQuestionRequest,
			UserDTO userDTO);

	String deleteSurveySectionDependentQuestion(
			DeleteSurveySectionDependentQuestionRequest deleteSurveySectionDependentQuestionRequest, UserDTO userDTO);

	String editSurveyDependentQuestions(@Valid EditSurveyDependentQuestionRequest editSurveyDependentQuestionsRequest,
			UserDTO userDTO);

	List<GetSurveySectionQuestionsBySectionIdResponse> getSurveyQuestionsForDashboard(
			@Valid GetSurveySectionQuestionsBySectionIdRequest getSurveySectionQuestionsBySectionIdRequest,
			UserDTO userDTO);

	List<GetSurveyQuestionByIdResponse> getSurveyQuestionById(
			@Valid GetSurveyQuestionByIdRequest getSurveyQuestionByIdRequest, UserDTO userDTO);

	List<SurveyDependentQuestions> twilioSurveyQuesions();

	List<SurveySectionQuestions> getSurveySectionQuestionsByService(Long sectionId);

	String cloneSurveyQuestions(@Valid CloneSurveyQuestionsRequest cloneSurveyQuestionsRequest, UserDTO userDTO);

	String cloneMultipleSurvey(CloneMultipleSurveyRequest cloneMultipleSurveyRequest, UserDTO userDTO);

	// List<SurveySectionQuestions> getSurveySectionQuestionsBySurvey(Long
	// surveyId);

	GetQuestionsBySurveyAndSectionIdForAllLanguageResponse getQuestionsBySurveyAndSectionIdForAllLanguage(
			@Valid GetQuestionsBySurveyAndSectionIdForAllLanguageRequest getQuestionsBySurveyAndSectionIdForAllLanguageRequest,
			UserDTO userDTO);

	List<SurveyDependentQuestions> getDependentQuestionsBySurveySectionQuestionIdForDashboard(
			SurveySectionQuestionsDTO surveySectionQuestionsDTO);

	// List<SurveySectionQuestions> getSurveySectionQuestionsBySurvey(String
	// communityId, Long serviceId, Long surveyId);

	List<SurveySectionQuestions> getSurveySectionQuestionsBySurveySectionQuestionId(String communityId, Long sectionId,
			Long surveyId, Long surveySectionQuestionId);

	List<SurveySectionQuestions> getSurveySectionQuestionsBySurveySectionQuestionId(String communityId, Long sectionId,
			Long surveyId, Long surveySectionQuestionId, Long langaugeId);

	List<SurveySectionQuestions> getSurveySectionQuestionsBySurvey(Long surveyId);

	void archiveMasterSurveys(List<Long> surveysIds);

	List<GetMultipleSectionsWithQueResponseBySurveyIdResponse> getMultipleSectionsWithQueResponseBySurveyId(
			@Valid GetMultipleSectionsWithQueResponseBySurveyIdRequest getMultipleSectionsWithQueResponseBySurveyIdRequest,
			UserDTO userDTO);

	List<SurveySectionQuestions> getSurveySectionQuestionsBySurvey(String communityId, Long serviceId, Long surveyId,
			Long languageId);

	List<MasterSurvey> getSurveysByCommunityIdAndLanguage(String communityId, Long languageId);

	List<SurveySection> getSurveySectionBySurveyWithLang(String communityId, Long languageId, Long surveyId);

	String addSurveysAndQuestionsByJsonFile(MultipartFile file, String communityId, Long surveyId, UserDTO userDTO);

	String setConfiguarationForSurvey(@Valid SetConfiguarationForSurveyRequest setConfiguarationForSurveyRequest,
			UserDTO userDTO);

	GetSurveyEvidenceCaptureFlagsResponse getSurveyEvidenceCaptureFlags(
			GetSurveyEvidenceCaptureFlagsRequest getSurveyEvidenceCaptureFlagsRequest, UserDTO userDTO);

	String addSurveyWeightageLegends(@Valid AddSurveyWeightageLegendsRequest addSurveyWeightageLegendsRequest,
			UserDTO userDTO);

	List<SurveyWeightageLegends> getSurveyWeightageLegends(
			GetSurveyWeightageLegendsRequest getSurveyWeightageLegendsRequest, UserDTO userDTO);

	SampleSurveyExcelResponse getSampleSurveyExcel(UserDTO userDTO);

	SampleSurveyExcelResponse getSampleSurveyExcelUNAIDS(
			GetSampleSurveyExcelUNAIDSRequest getSampleSurveyExcelUNAIDSRequest, UserDTO userDTO);

	String addUpdateSurveyCategory(AddSurveyCategory addUpdateSurveyCategory);

	List<MasterSurveyCategory> getSurveyCategories(@Valid AddSurveyCategory getSurveyCategories);

	SurveyBasedOnRegistrationResponse checkSurveyBasedOnRegistration(CheckSurveyBasedOnRegistration userCheckForSurvey);

	byte[] downloadSurveyQuestionExcel(SurveyExcelGenerationRequest excelGenerationRequest);

	List<GetAllSurveyByCommunityIdResponse> getAllSurveyByCommunityId(
			GetSurveyByCommunityIdRequest getSurveyByCommunityIdRequest, UserDTO userDTO);

	public List<GetOverallSurveyDataResponse> getOverallSurveyData(
			GetOverallSurveyDataRequest getOverallSurveyDataRequest, UserDTO userDTO);

	String updateMultiSectionDependency(@Valid EditSurveySectionQuestionRequest editSurveySectionQuestionRequest,
			UserDTO userDTO);
}