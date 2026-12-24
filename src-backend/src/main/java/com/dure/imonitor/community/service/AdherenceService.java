package com.dure.imonitor.community.service;

import java.util.List;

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
import com.dure.imonitor.user.dto.UserDTO;

public interface AdherenceService {

	String addMasterMedicine(AddMasterMedicineRequest addMasterMedicineReqest, UserDTO userDTO);

	String updateMasterMedicine(UpdateMasterMedicineRequest updateMasterMedicineRequest, UserDTO userDTO);

	List<MasterMedicineDTO> getMasterMedicineList(UserDTO userDTO);

	String addTreatmentConfiguration(AddTreatmentConfigurationRequest addTreatmentConfigurationRequest,
			UserDTO userDTO);

	String updateTreatmentConfiguration(UpdateTreatmentConfigurationRequest updateTreatmentConfigurationRequest,
			UserDTO userDTO);

	List<MasterTreatmentDTO> getTreatmentList(UserDTO userDTO);

	String addRegimen(AddRegimenRequest addRegimenRequest, UserDTO userDTO);

	String updateRegimen(UpdateRegimenRequest updateRegimenRequest, UserDTO userDTO);

	List<MasterRegimenDTO> getRegimenList(UserDTO userDTO);

	MasterMedicineDTO getMedicineById(GetMedicineByIdRequest getMedicineByIdRequest, UserDTO userDTO);

	MasterTreatmentDTO getMasterTreatmentById(GetMasterTreatmentByIdRequest getMasterTreatmentByIdRequest,
			UserDTO userDTO);

	MasterRegimenDTO getMasterRegimenById(GetMasterRegimenByIdRequest getMasterRegimenByIdRequest, UserDTO userDTO);

	String mapRegimenCommunity(MapRegimenCommunityRequest mapRegimenCommunityRequest, UserDTO userDTO);

	String removeRegimenMappingByCommunityId(
			UpdateRegimenMappingByCommunityRequest updateRegimenMappingByCommunityRequest, UserDTO userDTO);

	List<RegimenLinkingResponse> getRegimensByCommunityId(GetRegimensByCommunityIdRequest getRegimensByCommunityIdRequest,UserDTO userDTO);

	TreatmentPlanResponse getCurrentTreatmentPlan(GetTreatmentPlanRequest getTreatmentPlanRequest, UserDTO userDTO);

	List<ApplicantDailyJobDetailsResponse> getApplicantDailyTreatmentDetails(
			GetApplicantDailyTreatmentDetailsRequest getApplicantDailyTreatmentDetailsRequest, UserDTO userDTO);

	String saveNotificationResponse(List<SaveNotificationResponseRequest> saveNotificationResponseRequest, UserDTO userDTO);

	String saveAdherenceQuestionsResponse(
			List<SaveAdherenceQuestionsResponseRequest> saveAdherenceQuestionsResponseRequest, UserDTO userDTO);

	List<String> getUniqueSubTypes(GetUniqueSubTypesRequest getUniqueSubTypesRequest, UserDTO userDTO);

	List<GetUserAdherenceResponse> getUserAdherenceResponse(
			GetUserAdherenceResponseRequest getUserAdherenceResponseRequest, UserDTO userDTO);

	String markMissedDates(MarkMissedDatesRequest markMissedDatesRequest, UserDTO userDTO);

	String markTreatmentDate(List<MarkTreatmentDateRequest> markTreatmentDateRequest, UserDTO userDTO);

	EnrollUserForAdherenceResponse enrollUserForAdherence(EnrollUserForAdherenceRequest enrollUserForAdherenceRequest,
			UserDTO userDTO);

	GetUserListForCalendarResponse getUserListForCalendar(GetUserListForCalendarRequest getUserListForCalendarRequest,
			UserDTO userDTO);

	List<ChildUsersForAdherenceResponse> getChildUsersForAdherence(
			GetChildUserForAdherenceRequest getChildUserForAdherenceRequest, UserDTO userDTO);

	AdherenceResponseSubmission adherenceResponseSubmission(AdherenceResponseRequest adherenceResponseRequest,
			UserDTO userDTO);

	Boolean isTodayMedicineDay(IsTodayMedicineDayRequest isTodayMedicineDayRequest, UserDTO userDTO);


}