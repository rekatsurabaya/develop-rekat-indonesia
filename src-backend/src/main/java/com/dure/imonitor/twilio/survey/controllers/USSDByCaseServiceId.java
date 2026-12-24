package com.dure.imonitor.twilio.survey.controllers;

import java.util.Date;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;
import com.dure.imonitor.twilio.survey.models.USSDRequestResponse;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.request.AddApplicantRequest;
import com.dure.imonitor.user.response.AddApplicantResponse;
import com.dure.imonitor.user.service.impl.UserServiceImpl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
public class USSDByCaseServiceId {
	private static final Logger logger = LogManager.getLogger(USSDByCaseServiceId.class);
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private UserRegistrationInfoRepository userRegistrationInfoRepository;
	
	@Autowired
	private MasterBotController masterBotController;
	
	@Autowired
	private UserServiceImpl userServiceImpl;
	
	@Value("${ussd.community:null}")
	private String ussdCommunityId;
	
	@Value("${ussd.community.serviceId:null}")
	private String ussdCommunityServiceId;
	
	@PostMapping(path = "/v1.0/survey/ussdByCaseServiceId", consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
	public String call(HttpServletRequest req, HttpServletResponse res, USSDRequestResponse ussdRequest)
			throws Exception {
		logger.info("Request ----->>>>>>>>>" +ussdRequest);
		logger.info("ussdByCaseServiceId call");
		String serviceCode = ussdRequest.getServiceCode();
		ussdRequest.setPhoneNumber("USSD"+"_"+ussdRequest.getPhoneNumber());
		String phoneNumber = ussdRequest.getPhoneNumber();
		ussdRequest.setLanguageId(1L);
		ussdRequest.setCommunityId(ussdCommunityId);
		ussdRequest.setServiceId(ussdCommunityServiceId != null ? Long.valueOf(ussdCommunityServiceId) : null);
		String text = "";
		if(ussdRequest.getText().contains("*")) {
			text = String.valueOf(ussdRequest.getText().charAt(ussdRequest.getText().length()-1));
		}else {
			text = ussdRequest.getText();	
		}
		ussdRequest.setSurveyFrom(serviceCode);
		StringBuilder response = new StringBuilder("");
		boolean bodyFlag = false;
		if(text != null && !text.isEmpty()) {

			User user = userRepository.findByCommunityIdAndSocialUIDAndIsActiveTrue(ussdRequest.getCommunityId(),
					phoneNumber);
			if(user != null) {
				UserRegistrationInfo userRegistrationInfo  =  userRegistrationInfoRepository.findBySocialUIDAndCommunityId(phoneNumber,
						ussdRequest.getCommunityId());
				if(userRegistrationInfo != null && ("INCOMPLETE".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()) || "INCOMPLETED".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()))) {
					
					// write logic for remaining onboard questions or all onboard questions
					
					TwilioRequestResponse twilioRequestResponse = new TwilioRequestResponse();
					twilioRequestResponse.setCommunityId(ussdRequest.getCommunityId());
					twilioRequestResponse.setFrom(phoneNumber);
					twilioRequestResponse.setLanguage(ussdRequest.getLanguageId());
					twilioRequestResponse.setChannel("USSD");
					if(text != null && !text.isEmpty()) {
						twilioRequestResponse.setBody(text);
						bodyFlag = true;
					}else if(text != null && text.isEmpty()){
						twilioRequestResponse.setBody(null);
						bodyFlag = false;
					}
					
					ResponseDTO<TwilioRequestResponse> responseData = masterBotController.takeARegistrationQuestions(req, res, twilioRequestResponse);
					
					if(!responseData.getData().getBody().contains("Thank")) {
						if(bodyFlag) 
							response.append("CON "+responseData.getData().getBody());
						else
							response.append("CON "+"Welcome..! Please submit your basic details \n"+ responseData.getData().getBody());
					}else {
						twilioRequestResponse.setServiceId(ussdRequest.getServiceId());
						
						twilioRequestResponse.setBody(null);
						bodyFlag = false;
						
						ResponseDTO<TwilioRequestResponse> responseServiceData = masterBotController.takeAService(req, res, twilioRequestResponse);
						
						if(!responseServiceData.getData().getBody().contains("Thank")) {
							if(bodyFlag)
								response.append("CON "+responseServiceData.getData().getBody());
							else
								response.append("CON "+"Thank you for submitting your details. You can raise case by submitting below data : "+ responseServiceData.getData().getBody());
						}else {
							response.append("END Thank you for your responses. Our team will get in touch with you shortly.");
						}
					}
				}else if(userRegistrationInfo != null && ("COMPLETE".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()) || "COMPLETED".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()))) {
					
					// write logic for case service questions
					
					TwilioRequestResponse twilioRequestResponse = new TwilioRequestResponse();
					twilioRequestResponse.setCommunityId(ussdRequest.getCommunityId());
					twilioRequestResponse.setFrom(phoneNumber);
					twilioRequestResponse.setLanguage(ussdRequest.getLanguageId());
					twilioRequestResponse.setChannel("USSD");
					if(text != null && !text.isEmpty()) {
						twilioRequestResponse.setBody(text);
						bodyFlag = true;
					}else if(text != null && text.isEmpty()){
						twilioRequestResponse.setBody(null);
						bodyFlag = false;
					}
					
					twilioRequestResponse.setServiceId(ussdRequest.getServiceId());
					ResponseDTO<TwilioRequestResponse> responseServiceData = masterBotController.takeAService(req, res, twilioRequestResponse);
					
					if(!responseServiceData.getData().getBody().contains("Thank")) {
						if(bodyFlag) {
							response.append("CON "+ responseServiceData.getData().getBody());
						}else {
							response.append("CON "+"Thank you for submitting your details. You can raise case by submitting below data : "+ responseServiceData.getData().getBody());
						}
						
					}else {
						response.append("END Thank you for your responses. Our team will get in touch with you shortly.");
					}
				}
			}else {

				UserRegistrationInfo userRegistrationInfo  =  userRegistrationInfoRepository.findBySocialUIDAndCommunityId(phoneNumber,
						ussdRequest.getCommunityId());
				if(userRegistrationInfo != null && ("INCOMPLETE".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()) || "INCOMPLETED".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()))) {
					
					// write logic for remaining onboard questions or all onboard questions
					
					TwilioRequestResponse twilioRequestResponse = new TwilioRequestResponse();
					twilioRequestResponse.setCommunityId(ussdRequest.getCommunityId());
					twilioRequestResponse.setFrom(phoneNumber);
					twilioRequestResponse.setLanguage(ussdRequest.getLanguageId());
					twilioRequestResponse.setChannel("USSD");
					if(text != null && !text.isEmpty()) {
						twilioRequestResponse.setBody(text);
						bodyFlag = true;
					}else if(text != null && text.isEmpty()){
						twilioRequestResponse.setBody(null);
						bodyFlag = false;
					}
					
					ResponseDTO<TwilioRequestResponse> responseData = masterBotController.takeARegistrationQuestions(req, res, twilioRequestResponse);
					
					if(!responseData.getData().getBody().contains("Thank")) {
						if(bodyFlag)
							response.append("CON "+responseData.getData().getBody());
						else
							response.append("CON "+"Welcome..! Please submit your basic details \n"+ responseData.getData().getBody());
					}else {
						twilioRequestResponse.setServiceId(ussdRequest.getServiceId());
						bodyFlag = true;
						ResponseDTO<TwilioRequestResponse> responseServiceData = masterBotController.takeAService(req, res, twilioRequestResponse);
						
						if(!responseServiceData.getData().getBody().contains("Thank")) {
							if(bodyFlag) {
								response.append("CON "+ responseServiceData.getData().getBody());
							}else {
								response.append("CON "+"Thank you for submitting your details. You can raise case by submitting below data : "+ responseServiceData.getData().getBody());
							}
						}else {
							response.append("END Thank you for your responses. Our team will get in touch with you shortly.");
						}
					}
				}else if(userRegistrationInfo != null && ("COMPLETE".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()) || "COMPLETED".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()))) {
					
					// write logic for case service questions
					
					TwilioRequestResponse twilioRequestResponse = new TwilioRequestResponse();
					twilioRequestResponse.setCommunityId(ussdRequest.getCommunityId());
					twilioRequestResponse.setFrom(phoneNumber);
					twilioRequestResponse.setLanguage(ussdRequest.getLanguageId());
					twilioRequestResponse.setChannel("USSD");
					if(text != null && !text.isEmpty()) {
						twilioRequestResponse.setBody(text);
						bodyFlag = true;
					}else if(text != null && text.isEmpty()){
						twilioRequestResponse.setBody(null);
						bodyFlag = false;
					}
					
					twilioRequestResponse.setServiceId(ussdRequest.getServiceId());
					ResponseDTO<TwilioRequestResponse> responseServiceData = masterBotController.takeAService(req, res, twilioRequestResponse);
					
					if(!responseServiceData.getData().getBody().contains("Thank")) {
						if(bodyFlag)
							response.append("CON "+responseServiceData.getData().getBody());
						else 
							response.append("CON "+"Thank you for submitting your details. You can raise case by submitting below data : "+ responseServiceData.getData().getBody());
					}else {
						response.append("END Thank you for your responses. Our team will get in touch with you shortly.");
					}
				}else {

					// write logic for remaining onboard questions or all onboard questions
					
					TwilioRequestResponse twilioRequestResponse = new TwilioRequestResponse();
					twilioRequestResponse.setCommunityId(ussdRequest.getCommunityId());
					twilioRequestResponse.setFrom(phoneNumber);
					twilioRequestResponse.setLanguage(ussdRequest.getLanguageId());
					twilioRequestResponse.setChannel("USSD");
					if(text != null && !text.isEmpty()) {
						twilioRequestResponse.setBody(text);
						bodyFlag = true;
					}else if(text != null && text.isEmpty()){
						twilioRequestResponse.setBody(null);
						bodyFlag = false;
					}
					
					ResponseDTO<TwilioRequestResponse> responseData = masterBotController.takeARegistrationQuestions(req, res, twilioRequestResponse);
					
					if(!responseData.getData().getBody().contains("Thank")) {
						if(bodyFlag)
							response.append("CON "+responseData.getData().getBody());
						else
							response.append("CON "+"Welcome..! Please submit your basic details \n"+ responseData.getData().getBody());
					}else {
						twilioRequestResponse.setServiceId(ussdRequest.getServiceId());
						bodyFlag = true;
						ResponseDTO<TwilioRequestResponse> responseServiceData = masterBotController.takeAService(req, res, twilioRequestResponse);
						
						if(!responseServiceData.getData().getBody().contains("Thank")) {
							if(bodyFlag)
								response.append("CON "+responseServiceData.getData().getBody());
							else
								response.append("CON "+"Thank you for submitting your details. You can raise case by submitting below data : "+ responseServiceData.getData().getBody());
						}else {
							response.append("END Thank you for your responses. Our team will get in touch with you shortly.");
						}
					}
				}
			}
			
		
		}else {
			User user = userRepository.findByCommunityIdAndSocialUIDAndIsActiveTrue(ussdRequest.getCommunityId(),
					phoneNumber);
			if(user != null) {
				UserRegistrationInfo userRegistrationInfo  =  userRegistrationInfoRepository.findBySocialUIDAndCommunityId(phoneNumber,
						ussdRequest.getCommunityId());
				if(userRegistrationInfo != null && ("INCOMPLETE".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()) || "INCOMPLETED".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()))) {
					
					// write logic for remaining onboard questions or all onboard questions
					
					TwilioRequestResponse twilioRequestResponse = new TwilioRequestResponse();
					twilioRequestResponse.setCommunityId(ussdRequest.getCommunityId());
					twilioRequestResponse.setFrom(phoneNumber);
					twilioRequestResponse.setLanguage(ussdRequest.getLanguageId());
					twilioRequestResponse.setChannel("USSD");
					if(text != null && !text.isEmpty()) {
						twilioRequestResponse.setBody(text);
						bodyFlag = true;
					}else if(text != null && text.isEmpty()){
						twilioRequestResponse.setBody(null);
						bodyFlag = false;
					}
					
					ResponseDTO<TwilioRequestResponse> responseData = masterBotController.takeARegistrationQuestions(req, res, twilioRequestResponse);
					
					if(!responseData.getData().getBody().contains("Thank")) {
						if(bodyFlag)
							response.append("CON "+responseData.getData().getBody());
						else
							response.append("CON "+"Welcome..! Please submit your basic details \n"+ responseData.getData().getBody());
					}else {
						twilioRequestResponse.setServiceId(ussdRequest.getServiceId());
						bodyFlag = true;
						ResponseDTO<TwilioRequestResponse> responseServiceData = masterBotController.takeAService(req, res, twilioRequestResponse);
						
						if(!responseServiceData.getData().getBody().contains("Thank")) {
							if(bodyFlag)
								response.append("CON "+responseServiceData.getData().getBody());
							else
								response.append("CON "+"Thank you for submitting your details. You can raise case by submitting below data : "+ responseServiceData.getData().getBody());
						}else {
							response.append("END Thank you for your responses. Our team will get in touch with you shortly.");
						}
					}
				}else if(userRegistrationInfo != null && ("COMPLETE".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()) || "COMPLETED".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()))) {
					
					// write logic for case service questions
					
					TwilioRequestResponse twilioRequestResponse = new TwilioRequestResponse();
					twilioRequestResponse.setCommunityId(ussdRequest.getCommunityId());
					twilioRequestResponse.setFrom(phoneNumber);
					twilioRequestResponse.setLanguage(ussdRequest.getLanguageId());
					twilioRequestResponse.setChannel("USSD");
					if(text != null && !text.isEmpty()) {
						twilioRequestResponse.setBody(text);
						bodyFlag = true;
					}else if(text != null && text.isEmpty()){
						twilioRequestResponse.setBody(null);
						bodyFlag = false;
					}
					
					twilioRequestResponse.setServiceId(ussdRequest.getServiceId());
					ResponseDTO<TwilioRequestResponse> responseServiceData = masterBotController.takeAService(req, res, twilioRequestResponse);
					
					if(!responseServiceData.getData().getBody().contains("Thank")) {
						if(bodyFlag)
							response.append("CON "+responseServiceData.getData().getBody());
						else
							response.append("CON "+"Thank you for submitting your details. You can raise case by submitting below data : "+ responseServiceData.getData().getBody());
					}else {
						response.append("END Thank you for your responses. Our team will get in touch with you shortly.");
					}
				}
			}else {
				// create User
				AddApplicantRequest addApplicantRequest = new AddApplicantRequest();
				AddApplicantResponse addApplicantResponse = saveApplicant(addApplicantRequest,ussdRequest, new UserDTO());
				
				if(addApplicantResponse.getUserId() != null) {
					UserRegistrationInfo userRegistrationInfo  =  userRegistrationInfoRepository.findBySocialUIDAndCommunityId(phoneNumber,
							ussdRequest.getCommunityId());
					if(userRegistrationInfo != null && ("INCOMPLETE".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()) || "INCOMPLETED".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()))) {
						
						// write logic for remaining onboard questions or all onboard questions
						
						TwilioRequestResponse twilioRequestResponse = new TwilioRequestResponse();
						twilioRequestResponse.setCommunityId(ussdRequest.getCommunityId());
						twilioRequestResponse.setFrom(phoneNumber);
						twilioRequestResponse.setLanguage(ussdRequest.getLanguageId());
						twilioRequestResponse.setChannel("USSD");
						if(text != null && !text.isEmpty()) {
							twilioRequestResponse.setBody(text);
							bodyFlag = true;
						}else if(text != null && text.isEmpty()){
							twilioRequestResponse.setBody(null);
							bodyFlag = false;
						}
						
						ResponseDTO<TwilioRequestResponse> responseData = masterBotController.takeARegistrationQuestions(req, res, twilioRequestResponse);
						
						if(!responseData.getData().getBody().contains("Thank")) {
							if(bodyFlag)
								response.append("CON "+responseData.getData().getBody());
							else
								response.append("CON "+"Welcome..! Please submit your basic details \n"+ responseData.getData().getBody());
						}else {
							twilioRequestResponse.setServiceId(ussdRequest.getServiceId());
							bodyFlag = true;
							ResponseDTO<TwilioRequestResponse> responseServiceData = masterBotController.takeAService(req, res, twilioRequestResponse);
							
							if(!responseServiceData.getData().getBody().contains("Thank")) {
								if(bodyFlag)
									response.append("CON "+responseServiceData.getData().getBody());
								else
									response.append("CON "+"Thank you for submitting your details. You can raise case by submitting below data : "+ responseServiceData.getData().getBody());
							}else {
								response.append("END Thank you for your responses. Our team will get in touch with you shortly.");
							}
						}
					}else if(userRegistrationInfo != null && ("COMPLETE".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()) || "COMPLETED".equalsIgnoreCase(userRegistrationInfo.getUserRegistrationStatus()))) {
						
						// write logic for case service questions
						
						TwilioRequestResponse twilioRequestResponse = new TwilioRequestResponse();
						twilioRequestResponse.setCommunityId(ussdRequest.getCommunityId());
						twilioRequestResponse.setFrom(phoneNumber);
						twilioRequestResponse.setLanguage(ussdRequest.getLanguageId());
						twilioRequestResponse.setChannel("USSD");
						if(text != null && !text.isEmpty()) {
							twilioRequestResponse.setBody(text);
							bodyFlag = true;
						}else if(text != null && text.isEmpty()){
							twilioRequestResponse.setBody(null);
							bodyFlag = false;
						}
						
						twilioRequestResponse.setServiceId(ussdRequest.getServiceId());
						ResponseDTO<TwilioRequestResponse> responseServiceData = masterBotController.takeAService(req, res, twilioRequestResponse);
						
						if(!responseServiceData.getData().getBody().contains("Thank")) {
							if(bodyFlag)
								response.append("CON "+responseServiceData.getData().getBody());
							else
								response.append("CON "+"Thank you for submitting your details. You can raise case by submitting below data : "+ responseServiceData.getData().getBody());
						}else {
							response.append("END Thank you for your responses. Our team will get in touch with you shortly.");
						}
					}else {
						// write logic for remaining onboard questions or all onboard questions
						
						TwilioRequestResponse twilioRequestResponse = new TwilioRequestResponse();
						twilioRequestResponse.setCommunityId(ussdRequest.getCommunityId());
						twilioRequestResponse.setFrom(phoneNumber);
						twilioRequestResponse.setLanguage(ussdRequest.getLanguageId());
						twilioRequestResponse.setChannel("USSD");
						if(text != null && !text.isEmpty()) {
							twilioRequestResponse.setBody(text);
							bodyFlag = true;
						}else if(text != null && text.isEmpty()){
							twilioRequestResponse.setBody(null);
							bodyFlag = false;
						}
						
						ResponseDTO<TwilioRequestResponse> responseData = masterBotController.takeARegistrationQuestions(req, res, twilioRequestResponse);
						
						if(!responseData.getData().getBody().contains("Thank")) {
							if(bodyFlag)
								response.append("CON "+responseData.getData().getBody());
							else
								response.append("CON "+"Welcome..! Please submit your basic details \n"+ responseData.getData().getBody());
						}else {
							twilioRequestResponse.setServiceId(ussdRequest.getServiceId());
							bodyFlag = true;
							ResponseDTO<TwilioRequestResponse> responseServiceData = masterBotController.takeAService(req, res, twilioRequestResponse);
							
							if(!responseServiceData.getData().getBody().contains("Thank")) {
								if(bodyFlag)
									response.append("CON "+responseServiceData.getData().getBody());
								else
									response.append("CON "+"Thank you for submitting your details. You can raise case by submitting below data : "+ responseServiceData.getData().getBody());
							}else {
								response.append("END Thank you for your responses. Our team will get in touch with you shortly.");
							}
						}
					}
				}
				
			}
			
		}
		return response.toString();
	}
	
	private AddApplicantResponse saveApplicant(AddApplicantRequest addApplicantRequest,USSDRequestResponse ussdRequestResponse, UserDTO userDTO) {
		try {
			Profile profile = new Profile();
			DeviceDetails deviceDetails = new DeviceDetails();
			CommunicationDetails communicationDetails = new CommunicationDetails();
			//String hashSocialUID = masterBotAsyncImpl.getHashSocialUID(verifyUserRequest.getSocialChannel()+"_"+verifyUserRequest.getMobileNumber());
			profile.setNickName(ussdRequestResponse.getPhoneNumber());
			deviceDetails.setSerialNumber(ussdRequestResponse.getPhoneNumber());
			communicationDetails.setChannel("USSD");
			communicationDetails.setSocialUID(ussdRequestResponse.getPhoneNumber());
			
			//addApplicantRequest.setUserType("GuestUser");
			
			addApplicantRequest.setCommunityId(ussdRequestResponse.getCommunityId());
			addApplicantRequest.setProfile(profile);
			addApplicantRequest.setDeviceDetails(deviceDetails);
			addApplicantRequest.setCommunicationDetails(communicationDetails);
			addApplicantRequest.setSocialUID(communicationDetails.getSocialUID());
			addApplicantRequest.setServiceType("USSD");
			addApplicantRequest.setPreferredLanguageId(ussdRequestResponse.getLanguageId() != null ? ussdRequestResponse.getLanguageId() : 1L );
			addApplicantRequest.setReqCreatedDate(new Date());
			addApplicantRequest.setReqLastModifiedDate(new Date());
			
			return userServiceImpl.addApplicant(addApplicantRequest, userDTO);
			
		 }catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		
	}
	
}
