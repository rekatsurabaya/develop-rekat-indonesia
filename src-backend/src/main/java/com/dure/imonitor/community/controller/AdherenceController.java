package com.dure.imonitor.community.controller;

import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.community.dto.MasterMedicineDTO;
import com.dure.imonitor.community.dto.MasterRegimenDTO;
import com.dure.imonitor.community.model.MasterTreatmentDTO;
import com.dure.imonitor.community.request.AddMasterMedicineRequest;
import com.dure.imonitor.community.request.AddRegimenRequest;
import com.dure.imonitor.community.request.AddTreatmentConfigurationRequest;
import com.dure.imonitor.community.request.AdherenceResponseRequest;
import com.dure.imonitor.community.request.EnrollUserForAdherenceRequest;
import com.dure.imonitor.community.request.GetApplicantDailyTreatmentDetailsRequest;
import com.dure.imonitor.community.request.GetChildUserForAdherenceRequest;
import com.dure.imonitor.community.request.GetMasterRegimenByIdRequest;
import com.dure.imonitor.community.request.GetMasterTreatmentByIdRequest;
import com.dure.imonitor.community.request.GetMedicineByIdRequest;
import com.dure.imonitor.community.request.GetRegimensByCommunityIdRequest;
import com.dure.imonitor.community.request.GetTreatmentPlanRequest;
import com.dure.imonitor.community.request.GetUniqueSubTypesRequest;
import com.dure.imonitor.community.request.GetUserAdherenceResponseRequest;
import com.dure.imonitor.community.request.GetUserListForCalendarRequest;
import com.dure.imonitor.community.request.IsTodayMedicineDayRequest;
import com.dure.imonitor.community.request.MapRegimenCommunityRequest;
import com.dure.imonitor.community.request.MarkMissedDatesRequest;
import com.dure.imonitor.community.request.MarkTreatmentDateRequest;
import com.dure.imonitor.community.request.SaveAdherenceQuestionsResponseRequest;
import com.dure.imonitor.community.request.SaveNotificationResponseRequest;
import com.dure.imonitor.community.request.UpdateMasterMedicineRequest;
import com.dure.imonitor.community.request.UpdateRegimenMappingByCommunityRequest;
import com.dure.imonitor.community.request.UpdateRegimenRequest;
import com.dure.imonitor.community.request.UpdateTreatmentConfigurationRequest;
import com.dure.imonitor.community.response.AdherenceResponseSubmission;
import com.dure.imonitor.community.response.ApplicantDailyJobDetailsResponse;
import com.dure.imonitor.community.response.ChildUsersForAdherenceResponse;
import com.dure.imonitor.community.response.EnrollUserForAdherenceResponse;
import com.dure.imonitor.community.response.GetUserAdherenceResponse;
import com.dure.imonitor.community.response.GetUserListForCalendarResponse;
import com.dure.imonitor.community.response.RegimenLinkingResponse;
import com.dure.imonitor.community.response.TreatmentPlanResponse;
import com.dure.imonitor.community.service.AdherenceService;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;


@RestController
@RequestMapping("/v1.0/treatment/")
public class AdherenceController {

	private static final Logger logger = LogManager.getLogger(AdherenceController.class);

	@Autowired
	AdherenceService adherenceService;
	
	@PostMapping("/addMasterMedicine")
	public ResponseDTO<String> addMasterMedicine(@RequestBody AddMasterMedicineRequest addMasterMedicineReqest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside addMasterMedicine method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.addMasterMedicine(addMasterMedicineReqest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_MEDICINE_ADDITION);
			httpStatusCode = HttpStatus.OK.value();
		
		} else {
		
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);

		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	@PutMapping("/updateMasterMedicine")
	public ResponseDTO<String> updateMasterMedicine(@RequestBody UpdateMasterMedicineRequest updateMasterMedicineRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside updateMasterMedicine method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.updateMasterMedicine(updateMasterMedicineRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_MEDICINE_UPDATE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterMedicineList")
	public ResponseDTO<List<MasterMedicineDTO>> getMasterMedicineList(
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside getMasterMedicineList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<MasterMedicineDTO>> responseDTO = new ResponseDTO<List<MasterMedicineDTO>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.getMasterMedicineList(userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_MEDICINE_RETRIEVAL);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMedicineById")
	public ResponseDTO<MasterMedicineDTO> getMedicineById(@RequestBody GetMedicineByIdRequest getMedicineByIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside getMedicineById method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<MasterMedicineDTO> responseDTO = new ResponseDTO<MasterMedicineDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.getMedicineById(getMedicineByIdRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_MEDICINE_RETRIEVAL);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	
	@PostMapping("/addTreatmentConfiguration")
	public ResponseDTO<String> addTreatmentConfiguration(@RequestBody AddTreatmentConfigurationRequest addTreatmentConfigurationRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside addTreatmentConfiguration method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.addTreatmentConfiguration(addTreatmentConfigurationRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_TREATMENT_CONFIGURATION_ADDITION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	@PutMapping("/updateTreatmentConfiguration")
	public ResponseDTO<String> updateTreatmentConfiguration(@RequestBody UpdateTreatmentConfigurationRequest updateTreatmentConfigurationRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside updateTreatmentConfiguration method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.updateTreatmentConfiguration(updateTreatmentConfigurationRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_TREATMENT_CONFIGURATION_UPDATE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getTreatmentList")
	public ResponseDTO<List<MasterTreatmentDTO>> getTreatmentList(
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside getTreatmentList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<MasterTreatmentDTO>> responseDTO = new ResponseDTO<List<MasterTreatmentDTO>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.getTreatmentList(userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_TREATEMENT_RETRIEVAL);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}


	@PostMapping("/getMasterTreatmentById")
	public ResponseDTO<MasterTreatmentDTO> getMasterTreatmentById(@RequestBody GetMasterTreatmentByIdRequest getMasterTreatmentByIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside getMasterTreatmentById method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<MasterTreatmentDTO> responseDTO = new ResponseDTO<MasterTreatmentDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.getMasterTreatmentById(getMasterTreatmentByIdRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_TREATEMENT_RETRIEVAL);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/addRegimen")
	public ResponseDTO<String> addRegimen(@RequestBody AddRegimenRequest addRegimenRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside addRegimen method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.addRegimen(addRegimenRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MASTER_REGIMEN_ADDITION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	@PutMapping("/updateRegimen")
	public ResponseDTO<String> updateRegimen(@RequestBody UpdateRegimenRequest updateRegimenRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside updateRegimen method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.updateRegimen(updateRegimenRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MASTER_REGIMEN_UPDATE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getRegimenList")
	public ResponseDTO<List<MasterRegimenDTO>> getRegimenList(
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside getRegimenList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<MasterRegimenDTO>> responseDTO = new ResponseDTO<List<MasterRegimenDTO>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.getRegimenList(userDTO));
			responseDTO.setMessage(DashboardMessages.MASTER_REGIMEN_RETRIEVAL);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterRegimenById")
	public ResponseDTO<MasterRegimenDTO> getMasterRegimenById(@RequestBody GetMasterRegimenByIdRequest getMasterRegimenByIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside getMasterRegimenById method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<MasterRegimenDTO> responseDTO = new ResponseDTO<MasterRegimenDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.getMasterRegimenById(getMasterRegimenByIdRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MASTER_REGIMEN_RETRIEVAL);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}



	@PostMapping("/mapRegimenCommunity")
	public ResponseDTO<String> mapRegimenCommunity(@RequestBody MapRegimenCommunityRequest mapRegimenCommunityRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside mapRegimenCommunity method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.mapRegimenCommunity(mapRegimenCommunityRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.COMMUNITY_REGIMEN_MAPPING);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	@PutMapping("/removeRegimenMappingByCommunityId")
	public ResponseDTO<String> removeRegimenMappingByCommunityId(@RequestBody UpdateRegimenMappingByCommunityRequest updateRegimenMappingByCommunityRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside removeRegimenMappingByCommunityId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.removeRegimenMappingByCommunityId(updateRegimenMappingByCommunityRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.REGIMEN_MAPPING_REMOVED);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getRegimensByCommunityId")
	public ResponseDTO<List<RegimenLinkingResponse>> getRegimensByCommunityId(@RequestBody GetRegimensByCommunityIdRequest getRegimensByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside getRegimensByCommunityId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<RegimenLinkingResponse>> responseDTO = new ResponseDTO<List<RegimenLinkingResponse>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.getRegimensByCommunityId(getRegimensByCommunityIdRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MASTER_REGIMEN_RETRIEVAL);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getCurrentTreatmentPlan")
	public ResponseDTO<TreatmentPlanResponse> getCurrentTreatmentPlan(@RequestBody GetTreatmentPlanRequest getTreatmentPlanRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside getCurrentTreatmentPlan method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<TreatmentPlanResponse> responseDTO = new ResponseDTO<TreatmentPlanResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.getCurrentTreatmentPlan(getTreatmentPlanRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.TREATMENT_PLAN_RETRIEVE_SUCCESSFULLY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	@PostMapping("/getApplicantDailyTreatmentDetails")
	public ResponseDTO<List<ApplicantDailyJobDetailsResponse>> getApplicantDailyTreatmentDetails(@RequestBody GetApplicantDailyTreatmentDetailsRequest getApplicantDailyTreatmentDetailsRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside getApplicantDailyTreatmentDetails method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<ApplicantDailyJobDetailsResponse>> responseDTO = new ResponseDTO<List<ApplicantDailyJobDetailsResponse>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.getApplicantDailyTreatmentDetails(getApplicantDailyTreatmentDetailsRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.TREATEMENT_DAILY_DETAILS_RETRIEVED_SUCCESSFULLY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/saveAdherenceQuestionsResponse")
	public ResponseDTO<String> saveAdherenceQuestionsResponse(@RequestBody List<SaveAdherenceQuestionsResponseRequest> saveAdherenceQuestionsResponseRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside saveAdherenceQuestionsResponse method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.saveAdherenceQuestionsResponse(saveAdherenceQuestionsResponseRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.TREATMENT_RESPONSE_SAVE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	
	@PostMapping("/saveNotificationResponse")
	public ResponseDTO<String> saveNotificationResponse(@RequestBody List<SaveNotificationResponseRequest> saveNotificationResponseRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside saveNotificationResponse method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.saveNotificationResponse(saveNotificationResponseRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.TREATMENT_RESPONSE_SAVE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/markMissedDates")
	public ResponseDTO<String> markMissedDates(@RequestBody MarkMissedDatesRequest markMissedDatesRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside markMissedDates method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.markMissedDates(markMissedDatesRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.TREATMENT_RESPONSE_SAVE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/markTreatmentDate")
	public ResponseDTO<String> markTreatmentDate(@RequestBody List<MarkTreatmentDateRequest> markTreatmentDateRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside markTreatmentDate method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(adherenceService.markTreatmentDate(markTreatmentDateRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.TREATMENT_RESPONSE_SAVE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	

	
	@PostMapping("/getUniqueSubTypes")
	public ResponseDTO<List<String>> getUniqueSubTypes(@RequestBody GetUniqueSubTypesRequest getUniqueSubTypesRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside getUniqueSubTypes method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<String>> responseDTO = new ResponseDTO<List<String>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(adherenceService.getUniqueSubTypes(getUniqueSubTypesRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.UNIQUE_SUBTYPE_RETRIEVAL);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getUserAdherenceResponse")
	public ResponseDTO<List<GetUserAdherenceResponse>> getUserAdherenceResponse(@RequestBody GetUserAdherenceResponseRequest getUserAdherenceResponseRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside getUserAdherenceResponse method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<GetUserAdherenceResponse>> responseDTO = new ResponseDTO<List<GetUserAdherenceResponse>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(adherenceService.getUserAdherenceResponse(getUserAdherenceResponseRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.TREATMENT_RESPONSE_SAVE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	@PostMapping("/enrollUserForAdherence")
	public ResponseDTO<EnrollUserForAdherenceResponse> enrollUserForAdherence(@RequestBody EnrollUserForAdherenceRequest enrollUserForAdherenceRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside enrollUserForAdherence method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<EnrollUserForAdherenceResponse> responseDTO = new ResponseDTO<EnrollUserForAdherenceResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(adherenceService.enrollUserForAdherence(enrollUserForAdherenceRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.ENROLLMENT_SUCCESS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getUserListForCalendar")
	public ResponseDTO<GetUserListForCalendarResponse> getUserListForCalendar(@RequestBody GetUserListForCalendarRequest getUserListForCalendarRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside getUserListForCalendar method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<GetUserListForCalendarResponse> responseDTO = new ResponseDTO<GetUserListForCalendarResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(adherenceService.getUserListForCalendar(getUserListForCalendarRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.TREATMENT_USERlIST_RETRIEVAL);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getChildUsersForAdherence")
	public ResponseDTO<List<ChildUsersForAdherenceResponse>> getChildUsersForAdherence(@RequestBody GetChildUserForAdherenceRequest getChildUserForAdherenceRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside getChildUsersForAdherence method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<ChildUsersForAdherenceResponse>> responseDTO = new ResponseDTO<List<ChildUsersForAdherenceResponse>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(adherenceService.getChildUsersForAdherence(getChildUserForAdherenceRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.CHILD_USERLIST_RETRIEVED_SUCCESSFULLY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/adherenceResponseSubmission")
	public ResponseDTO<AdherenceResponseSubmission> adherenceResponseSubmission(@RequestBody AdherenceResponseRequest adherenceResponseRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside adherenceResponseSubmission method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<AdherenceResponseSubmission> responseDTO = new ResponseDTO<AdherenceResponseSubmission>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(adherenceService.adherenceResponseSubmission(adherenceResponseRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.ADHERENCE_RESPONSE_SUBMISSION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	

	@PostMapping("/isTodayMedicineDay")
	public ResponseDTO<Boolean> isTodayMedicineDay(@RequestBody IsTodayMedicineDayRequest isTodayMedicineDayRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("AdherenceController - Inside isTodayMedicineDay method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<Boolean> responseDTO = new ResponseDTO<Boolean>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(adherenceService.isTodayMedicineDay(isTodayMedicineDayRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.TODAY_MEDICINE_DAY_OR_NOT);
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