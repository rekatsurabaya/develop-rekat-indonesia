package com.dure.imonitor.social.service;


import java.util.List;

import com.dure.imonitor.social.request.AddCalendarReminderForRasaBotRequest;
import com.dure.imonitor.social.request.AddPhrasesForVoiceBotRequest;
import com.dure.imonitor.social.request.AddTriggerWordsForVoiceBotRequest;
import com.dure.imonitor.social.request.GetCalendarReminderForRasaBotByApplicantIdRequest;
import com.dure.imonitor.social.request.GetCommunityListUsingTemplateRequest;
import com.dure.imonitor.social.request.GetPhrasesForVoiceBotRequest;
import com.dure.imonitor.social.request.GetTriggerWordsForVoiceBotRequest;
import com.dure.imonitor.social.request.RemainderNotificationUsingWhatsappRequest;
import com.dure.imonitor.social.request.UpdatePhrasesForVoiceBotRequest;
import com.dure.imonitor.social.request.UpdateTriggerWordsForVoiceBotRequest;
import com.dure.imonitor.social.response.GetCalendarReminderForRasaBotByApplicantIdResponse;
import com.dure.imonitor.social.response.GetChildDataForContentForBotResponse;
import com.dure.imonitor.social.response.GetCommunityListForBotResponse;
import com.dure.imonitor.social.response.GetCommunityListUsingTemplateResponse;
import com.dure.imonitor.social.response.GetComponentDetailsForBotResponse;
import com.dure.imonitor.social.response.GetContentDataUsingComponentForBotResponse;
import com.dure.imonitor.social.response.GetExtensionDataForContentForBotResponse;
import com.dure.imonitor.social.response.GetLanguageListUsingCommunityForBotResponse;
import com.dure.imonitor.social.response.GetPhrasesForVoiceBotResponse;
import com.dure.imonitor.social.response.GetQuestionListUsingSurveySectionNameResponse;
import com.dure.imonitor.social.response.GetRegistrationOnboardingQuestionResponse;
import com.dure.imonitor.social.response.GetRegistrationOnboardingSingleQuestionResponse;
import com.dure.imonitor.social.response.GetSectionListUsingSurveyNameResponse;
import com.dure.imonitor.social.response.GetServiceListUsingCommunityidResponse;
import com.dure.imonitor.social.response.GetServiceSingleQuestionResponse;
import com.dure.imonitor.social.response.GetSurveyListUsingCommunityidResponse;
import com.dure.imonitor.social.response.GetSurveySingleQuestionResponse;
import com.dure.imonitor.social.response.GetTriggerWordsForVoiceBotResponse;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.validation.Valid;


public interface ChatbotService {

	String surveyWhatsapp(String requestParameter, UserDTO userDTO);

	String surveySubmission(String requestParameters, UserDTO userDTO);
	
	List<GetPhrasesForVoiceBotResponse> getPhrasesForVoiceBot(GetPhrasesForVoiceBotRequest getPhrasesForVoiceBotRequest, UserDTO userDTO);
	
	String addPhrasesForVoiceBot(@Valid AddPhrasesForVoiceBotRequest addPhrasesForVoiceBotRequest, UserDTO userDTO);

	String updatePhrasesForVoiceBot(@Valid UpdatePhrasesForVoiceBotRequest updatePhrasesForVoiceBotRequest,
			UserDTO userDTO);

	GetTriggerWordsForVoiceBotResponse getTriggerWordsForVoiceBot(
			@Valid GetTriggerWordsForVoiceBotRequest getTriggerWordsForVoiceBotRequest, UserDTO userDTO);

	String addUpdateTriggerWordsForVoiceBot(@Valid AddTriggerWordsForVoiceBotRequest addTriggerWordsForVoiceBotRequest,
 			UserDTO userDTO);

	String updateTriggerWordsforVoiceBot(
			@Valid UpdateTriggerWordsForVoiceBotRequest updateTriggerWordsForVoiceBotRequest, UserDTO userDTO);

	GetCommunityListForBotResponse getCommunityListForBot(String requestParameters,UserDTO userDTO);

	GetCommunityListUsingTemplateResponse getCommunityListUsingTemplate(
			@Valid GetCommunityListUsingTemplateRequest getCommunityListUsingTemplateRequest, UserDTO userDTO);

	GetSurveyListUsingCommunityidResponse getSurveyListUsingCommunityidForBot(String requestParameters,UserDTO userDTO);

	GetSectionListUsingSurveyNameResponse getSectionListUsingSurveyName(String requestParameters, UserDTO userDTO);

	GetQuestionListUsingSurveySectionNameResponse getQuestionListUsingSurveySectionName(String requestParameters,
			UserDTO userDTO);

	String remainderNotificationUsingWhatsapp(
			RemainderNotificationUsingWhatsappRequest remainderNotificationUsingWhatsappRequest, UserDTO userDTO);

	String submitResponse(String string, UserDTO userDTO);

	GetSurveySingleQuestionResponse getSurveySingleQuestion(String requestParameters, UserDTO userDTO);


	GetComponentDetailsForBotResponse getComponentDetailsForBot(String requestParameters, UserDTO userDTO);

	GetContentDataUsingComponentForBotResponse getContentDataUsingComponentForBot(String requestParameters, UserDTO userDTO);

	GetExtensionDataForContentForBotResponse getExtensionDataForContentForBot(String requestParameters, UserDTO userDTO);

	GetChildDataForContentForBotResponse getChildDataForContentForBot(String requestParameters, UserDTO userDTO);

	GetLanguageListUsingCommunityForBotResponse getLanguageListUsingCommunityForBot(String requestParameters, UserDTO userDTO);

	GetServiceSingleQuestionResponse getServiceSingleQuestion(String requestParameters, UserDTO userDTO);

	GetServiceListUsingCommunityidResponse getServiceListUsingCommunityidForBot(String requestParameters,
			UserDTO userDTO);

	GetRegistrationOnboardingQuestionResponse getRegistrationQuestions(String requestParameters, UserDTO userDTO);

	GetRegistrationOnboardingSingleQuestionResponse getRegistrationOnboardingSingleQuestion(String requestParameters,
			UserDTO userDTO);

	String addCalendarReminderForRasaBot(List<AddCalendarReminderForRasaBotRequest> addCalendarReminderForRasaBotRequest,
			UserDTO userDTO);

	List<GetCalendarReminderForRasaBotByApplicantIdResponse> getCalendarReminderForRasaBotByApplicantId(
			GetCalendarReminderForRasaBotByApplicantIdRequest getCalendarReminderForRasaBotByApplicantIdRequest,
			UserDTO userDTO);

	


}
