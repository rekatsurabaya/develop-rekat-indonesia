package com.dure.imonitor.getinvolved.service;

import java.util.List;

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
import com.dure.imonitor.getinvolved.response.GetCommunityCategoryQuestionByIdList;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsAppResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsByIdResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsByQuestionIdResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsForAllLanguageResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.validation.Valid;

public interface RegistrationService {

	String addRegistrationQuestion(AddRegistrationQuestionRequest addRegistrationQuestionRequest, UserDTO userDTO);

	String addRegistrationDependentQuestions(
			@Valid AddRegistrationDependentQuestionsRequest addRegistrationDependentQuestionsRequest, UserDTO userDTO);

	String rearrangeRegistrationQuestions(
			@Valid RearrangeRegistrationQuestionsRequest rearrangeRegistrationQuestionsRequest, UserDTO userDTO);

	String inactiveRegistrationQuestion(@Valid InactiveRegistrationQuestionRequest inactiveRegitrationQuestionRequest,
			UserDTO userDTO);

	String inactiveRegistrationDependentQuestion(
			@Valid InactiveRegistrationDependentQuestionRequest inactiveRegistrationDependentQuestionRequest,
			UserDTO userDTO);

	List<GetRegistrationQuestionsAppResponse> getRegistrationQuestions(
			@Valid GetRegistrationQuestionsRequest getRegistrationQuestionsRequest, UserDTO userDTO);

	List<GetRegistrationQuestionsByQuestionIdResponse> getRegistrationQuestionsByQuestionId(
			@Valid GetRegistrationQuestionsByQuestionIdRequest getRegistrationQuestionsByQuestionIdRequest,
			UserDTO userDTO);

	String editRegistrationQuestions(@Valid EditRegistrationQuestionRequest editRegistrationQuestionRequest,
			UserDTO userDTO);

	String editRegistrationDependentQuestions(
			@Valid EditRegistrationDependentQuestionRequest editRegistrationDependentQuestionRequest, UserDTO userDTO);

	List<GetRegistrationQuestionsResponse> getRegistrationQuestionsForDashboard(
			@Valid GetRegistrationQuestionsRequest getRegistrationQuestionsRequest, UserDTO userDTO);

	List<GetRegistrationQuestionsByIdResponse> getRegistrationQuestionsById(
			@Valid GetRegistrationQuestionsByQuestionIdRequest getRegistrationQuestionsByQuestionIdRequest,
			UserDTO userDTO);

	String cloneRegistrationQuestions(@Valid CloneRegistrationQuestionRequest cloneRegistrationQuestionRequest,
			UserDTO userDTO);

	String addCommunityQuestionsBasedOnCategory(AddCommunityQuestionsRequest addCommunityQuestionsRequest,
			UserDTO userDTO);

	String editCommunityQuestionByCategory(
			@Valid EditCommunityQuestionByCategoryRequest editCommunityQuestionByCategoryRequest, UserDTO userDTO);

	CommunityCategoryQuestionsResponse getCommunityCategoryQuestions(
			@Valid GetCommunityQuestionRequest getCommunityQuestionRequest, UserDTO userDTO);

	String cloneMultipleRegistrationQuestions(
			@Valid CloneMultipleRegistrationQuestionsRequest cloneMultipleRegistrationQuestionsRequest,

			UserDTO userDTO);

	List<GetCommunityCategoryQuestionByIdList> getCommunityCategoryQuestionsById(
			@Valid GetCommunityCategoryQuestionByIdRequest getCommunityCategoryQuestionByIdRequest, UserDTO userDTO);

	GetRegistrationQuestionsForAllLanguageResponse getRegistrationQuestionsForAllLanguage(
			@Valid GetRegistrationQuestionsForAllLanguageRequest getRegistrationQuestionsForAllLanguageRequest,
			UserDTO userDTO);

	void archiveRegistrationQuestions(List<Long> questionIds);
}
