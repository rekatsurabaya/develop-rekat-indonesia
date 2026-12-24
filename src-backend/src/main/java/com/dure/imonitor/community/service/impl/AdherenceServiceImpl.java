package com.dure.imonitor.community.service.impl;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.dure.imonitor.community.dto.MasterMedicineDTO;
import com.dure.imonitor.community.dto.MasterRegimenDTO;
import com.dure.imonitor.community.model.ApplicantDailyJobDetails;
import com.dure.imonitor.community.model.ApplicantJobEntry;
import com.dure.imonitor.community.model.CommunityCategoryQuestionResponse;
import com.dure.imonitor.community.model.CommunityRegimenLinking;
import com.dure.imonitor.community.model.MasterMedicine;
import com.dure.imonitor.community.model.MasterRegimen;
import com.dure.imonitor.community.model.MasterTreatment;
import com.dure.imonitor.community.model.MasterTreatmentDTO;
import com.dure.imonitor.community.model.TreatmentLinking;
import com.dure.imonitor.community.pojo.MedicineDetails;
import com.dure.imonitor.community.repos.ApplicantDailyJobDetailsRepository;
import com.dure.imonitor.community.repos.ApplicantJobEntryRepository;
import com.dure.imonitor.community.repos.CommunityCategoryQuestionResponseRepository;
import com.dure.imonitor.community.repos.CommunityRegimenLinkingRepository;
import com.dure.imonitor.community.repos.MasterMedicineRepository;
import com.dure.imonitor.community.repos.MasterRegimenRepository;
import com.dure.imonitor.community.repos.MasterTreatmentRepository;
import com.dure.imonitor.community.request.AddMasterMedicineRequest;
import com.dure.imonitor.community.request.AddRegimenRequest;
import com.dure.imonitor.community.request.AddTreatmentConfigurationRequest;
import com.dure.imonitor.community.request.AdherenceResponseRequest;
import com.dure.imonitor.community.request.EnrollUserForAdherenceRequest;
import com.dure.imonitor.community.request.EnrollUserQuestionRequest;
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
import com.dure.imonitor.community.request.MedicineTakenDetails;
import com.dure.imonitor.community.request.RegimenLinking;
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
import com.dure.imonitor.community.response.TreatmentLinkingResponse;
import com.dure.imonitor.community.response.TreatmentPlanDetails;
import com.dure.imonitor.community.response.TreatmentPlanResponse;
import com.dure.imonitor.community.response.UserDetailsForCalendar;
import com.dure.imonitor.community.service.AdherenceService;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.CommunityCategoryQuestions;
import com.dure.imonitor.getinvolved.repos.CommunityCategoryQuestionsRepository;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.model.UserRelationLinking;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
import com.dure.imonitor.user.repos.MasterCommunityRoleRepository;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.repos.UserRelationLinkingRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.service.UserService;

import net.sf.json.JSONArray;

@Service
public class AdherenceServiceImpl implements AdherenceService{

	private static final Logger logger = LogManager.getLogger(AdherenceServiceImpl.class);

	@Autowired
	MasterMedicineRepository masterMedicineRepository;
	
	@Autowired
	MasterTreatmentRepository masterTreatmentRepository;
	
	@Autowired
	MasterRegimenRepository masterRegimenRepository;
	
	@Autowired
	CommunityRegimenLinkingRepository communityRegimenLinkingRepository;
	
	@Autowired
	CommunityCategoryQuestionsRepository communityQuestionsRepository;
	
	@Autowired
	private ModelMapper modelMapper;
	
	@Autowired
	private ApplicantJobEntryRepository applicantJobEntryRepository;
	
	@Autowired
	private ApplicantDailyJobDetailsRepository applicantDailyJobDetailsRepository;
	
	@Autowired
	private CommunityCategoryQuestionResponseRepository communityCategoryQuestionResponseRepository;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private UserRegistrationInfoRepository userRegistrationInfoRepository;
	

	@Autowired
	private MasterCommunityRoleRepository communityRoleRepository;

	
	@Autowired
	private UserRelationLinkingRepository userRelationLinkingRepository;

	@Autowired
	@Lazy
	private UserService userService;
	
	@Override
	public String addMasterMedicine(AddMasterMedicineRequest addMasterMedicineReqest, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside addMasterMedicine method");
		try {
			
			if(addMasterMedicineReqest.getMedicineName() != null) {
				
				MasterMedicine masterMedicine = new MasterMedicine(SequenceGenerator.generateSequence(MasterMedicine.SEQUENCE_NAME),
						addMasterMedicineReqest.getMedicineName(),addMasterMedicineReqest.getTechnicalName() != null ? addMasterMedicineReqest.getTechnicalName() : addMasterMedicineReqest.getTechnicalName(),
								addMasterMedicineReqest.getCompanyName() != null ? addMasterMedicineReqest.getCompanyName() : null,
										addMasterMedicineReqest.getMedicineType(),addMasterMedicineReqest.getUnit(),addMasterMedicineReqest.getQuantity());
				
				masterMedicineRepository.save(masterMedicine);
				
				return DashboardMessages.MSG_DASHBOARD_MASTER_MEDICINE_ADDITION;
			}
			throw new Exception(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String updateMasterMedicine(UpdateMasterMedicineRequest updateMasterMedicineRequest, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside updateMasterMedicine method");
		try {
			if(updateMasterMedicineRequest.getMedicineId() != null) {
			
				if(masterMedicineRepository.existsById(updateMasterMedicineRequest.getMedicineId())) {
					
					MasterMedicine masterMedicine = masterMedicineRepository.findById(updateMasterMedicineRequest.getMedicineId()).get();
					
					if(updateMasterMedicineRequest.getMedicineName() != null && !updateMasterMedicineRequest.getMedicineName().isEmpty())
						masterMedicine.setMedicineName(updateMasterMedicineRequest.getMedicineName());
					
					
					if(updateMasterMedicineRequest.getTechnicalName() != null && !updateMasterMedicineRequest.getTechnicalName().isEmpty())
						masterMedicine.setTechnicalName(updateMasterMedicineRequest.getTechnicalName());
					
					if(updateMasterMedicineRequest.getCompanyName() != null && !updateMasterMedicineRequest.getCompanyName().isEmpty())
						masterMedicine.setCompanyName(updateMasterMedicineRequest.getCompanyName());
					
					if(updateMasterMedicineRequest.getMedicineType() != null && !updateMasterMedicineRequest.getMedicineType().isEmpty())
						masterMedicine.setMedicineType(updateMasterMedicineRequest.getMedicineType());
					
					if(updateMasterMedicineRequest.getUnit() != null && !updateMasterMedicineRequest.getUnit().isEmpty())
						masterMedicine.setUnit(updateMasterMedicineRequest.getUnit());
			
					if(updateMasterMedicineRequest.getQuantity() != null)
						masterMedicine.setQuantity(updateMasterMedicineRequest.getQuantity());
					
					if(updateMasterMedicineRequest.getIsactive() != null)
						masterMedicine.setIsactive(updateMasterMedicineRequest.getIsactive());
			
					masterMedicineRepository.save(masterMedicine);

					return DashboardMessages.MSG_DASHBOARD_MASTER_MEDICINE_UPDATE;
				}
					
				throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
			}
			throw new Exception(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<MasterMedicineDTO> getMasterMedicineList(UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside getMasterMedicineList method");
		try {

			List<MasterMedicine> medicineList = masterMedicineRepository.findByIsactive(Boolean.TRUE);
			
			List<MasterMedicineDTO> masterMedicineDTOList = new ArrayList<MasterMedicineDTO>();		
			for(MasterMedicine masterMedicine : medicineList) {
				MasterMedicineDTO masterMedicineDTO = new MasterMedicineDTO(masterMedicine.getId(),
						masterMedicine.getMedicineName(),masterMedicine.getTechnicalName(),masterMedicine.getCompanyName(),
						masterMedicine.getMedicineType(),masterMedicine.getUnit(),masterMedicine.getQuantity(),masterMedicine.getIsactive());
				
				masterMedicineDTOList.add(masterMedicineDTO);
				
			}
			return masterMedicineDTOList;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addTreatmentConfiguration(AddTreatmentConfigurationRequest addTreatmentConfigurationRequest,
			UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside addTreatmentConfiguration method");

		try {

			if (addTreatmentConfigurationRequest.getTreatmentName() != null && addTreatmentConfigurationRequest.getConfigurationList() != null && 
					addTreatmentConfigurationRequest.getConfigurationList().size() > 0) {
				MasterTreatment masterTreatment = new MasterTreatment(
						SequenceGenerator.generateSequence(MasterTreatment.SEQUENCE_NAME),
						addTreatmentConfigurationRequest.getTreatmentName(),
						addTreatmentConfigurationRequest.getDisease() != null ? addTreatmentConfigurationRequest.getDisease() : null,
								addTreatmentConfigurationRequest.getTreatmentPlan() != null ? addTreatmentConfigurationRequest.getTreatmentPlan() : addTreatmentConfigurationRequest.getTreatmentPlan(),
								addTreatmentConfigurationRequest.getNumberOfDays() != null ? addTreatmentConfigurationRequest.getNumberOfDays() : null,
						addTreatmentConfigurationRequest.getConfigurationList(),
						addTreatmentConfigurationRequest.getCronExpression() != null ? addTreatmentConfigurationRequest.getCronExpression() : null,
								Boolean.FALSE, Boolean.TRUE);

				masterTreatmentRepository.save(masterTreatment);

				return DashboardMessages.MSG_DASHBOARD_MASTER_TREATMENT_CONFIGURATION_ADDITION;
			}
			throw new Exception(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String updateTreatmentConfiguration(UpdateTreatmentConfigurationRequest updateTreatmentConfigurationRequest,
			UserDTO userDTO) {
		logger.info("AdherenceServiceImpl - Inside updateTreatmentConfiguration method");
		
		try {

			if (masterTreatmentRepository.existsById(updateTreatmentConfigurationRequest.getTreatmentId())) {
				
				MasterTreatment masterTreatment = masterTreatmentRepository.findById(updateTreatmentConfigurationRequest.getTreatmentId()).get();
				
				if(updateTreatmentConfigurationRequest.getTreatmentName() != null && !masterTreatment.getTreatmentName().isEmpty())
					masterTreatment.setTreatmentName(updateTreatmentConfigurationRequest.getTreatmentName());
				if(updateTreatmentConfigurationRequest.getNumberOfDays() != null)
					masterTreatment.setNumberOfDays(updateTreatmentConfigurationRequest.getNumberOfDays());
				if(updateTreatmentConfigurationRequest.getDisease() != null && !updateTreatmentConfigurationRequest.getDisease().isEmpty())
					masterTreatment.setDisease(updateTreatmentConfigurationRequest.getDisease());
				if(updateTreatmentConfigurationRequest.getCronExpression() != null && !updateTreatmentConfigurationRequest.getCronExpression().isEmpty())
					masterTreatment.setCronExpression(updateTreatmentConfigurationRequest.getCronExpression());
				if(updateTreatmentConfigurationRequest.getConfigurationList() != null && updateTreatmentConfigurationRequest.getConfigurationList().size() > 0)
					masterTreatment.setConfigurationList(updateTreatmentConfigurationRequest.getConfigurationList());
				if(updateTreatmentConfigurationRequest.getIsactive() != null)
					masterTreatment.setIsactive(updateTreatmentConfigurationRequest.getIsactive());
				if(updateTreatmentConfigurationRequest.getTreatmentPlan() != null)
					masterTreatment.setTreatmentPlan(updateTreatmentConfigurationRequest.getTreatmentPlan());
				
				masterTreatmentRepository.save(masterTreatment);
				
				return DashboardMessages.MSG_DASHBOARD_MASTER_TREATMENT_CONFIGURATION_ADDITION;
			}
			throw new Exception(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<MasterTreatmentDTO> getTreatmentList(UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside getTreatmentList method");
		try {

			List<MasterTreatment> treatmentList = masterTreatmentRepository.findByIsactive(Boolean.TRUE);
			
			List<MasterTreatmentDTO> treatmentDTOList = new ArrayList<MasterTreatmentDTO>();		
		
			for(MasterTreatment masterTreatment : treatmentList) {
				
				MasterTreatmentDTO masterTreatmentDTO = new MasterTreatmentDTO(
						masterTreatment.getId(),masterTreatment.getTreatmentName(),
						masterTreatment.getDisease(),masterTreatment.getTreatmentPlan() != null ? masterTreatment.getTreatmentPlan() : Constants.DEFAULT_TREATMENT_PLAN,
								masterTreatment.getNumberOfDays(),
						masterTreatment.getConfigurationList(),masterTreatment.getCronExpression(),masterTreatment.getIsactive());
				
				treatmentDTOList.add(masterTreatmentDTO);
				
			}
			return treatmentDTOList;
			
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addRegimen(AddRegimenRequest addRegimenRequest, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside addRegimen method");

		try {

			if (addRegimenRequest.getRegimenName() != null && addRegimenRequest.getTreatmentList() != null && addRegimenRequest.getTreatmentList().size() > 0) {
				MasterRegimen masterRegimen = new MasterRegimen(SequenceGenerator.generateSequence(MasterRegimen.SEQUENCE_NAME),
						addRegimenRequest.getRegimenName(),addRegimenRequest.getTreatmentList(),Boolean.TRUE);

				masterRegimenRepository.save(masterRegimen);

				return DashboardMessages.MASTER_REGIMEN_ADDITION;
			}
			throw new Exception(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String updateRegimen(UpdateRegimenRequest updateRegimenRequest, UserDTO userDTO) {
		try {

			if (masterRegimenRepository.existsById(updateRegimenRequest.getRegimenId())) {
				
				MasterRegimen masterRegimen = masterRegimenRepository.findById(updateRegimenRequest.getRegimenId()).get();
				
				if(updateRegimenRequest.getRegimenName() != null && !updateRegimenRequest.getRegimenName().isEmpty())
					masterRegimen.setRegimenName(updateRegimenRequest.getRegimenName());
				
				if(updateRegimenRequest.getTreatmentList() != null && updateRegimenRequest.getTreatmentList().size() > 0)
					masterRegimen.setTreatmentList(updateRegimenRequest.getTreatmentList());
				
				if(updateRegimenRequest.getIsactive() != null)
					masterRegimen.setIsactive(updateRegimenRequest.getIsactive());
					
				masterRegimenRepository.save(masterRegimen);
				
				return DashboardMessages.MASTER_REGIMEN_UPDATE;
			}
			throw new Exception(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<MasterRegimenDTO> getRegimenList(UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside getTreatmentList method");
		try {

			List<MasterRegimen> RegimenList = masterRegimenRepository.findByIsactive(Boolean.TRUE);
			
			List<MasterRegimenDTO> RegimenDTOList = new ArrayList<MasterRegimenDTO>();		

			if(RegimenList != null && RegimenList.size() > 0) {
			for(MasterRegimen masterRegimen : RegimenList) {
				
				MasterRegimenDTO masterRegimenDTO = new MasterRegimenDTO(
						masterRegimen.getId(),masterRegimen.getRegimenName(),masterRegimen.getTreatmentList(),masterRegimen.getIsactive());
				
				RegimenDTOList.add(masterRegimenDTO);
				}
			}
			return RegimenDTOList;
			
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public MasterMedicineDTO getMedicineById(GetMedicineByIdRequest getMedicineByIdRequest, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside getMedicineById method");
		try {

			if (masterMedicineRepository.existsById(getMedicineByIdRequest.getMedicineId())) {
				MasterMedicine masterMedicine = masterMedicineRepository
						.findById(getMedicineByIdRequest.getMedicineId()).get();

				return modelMapper.map(masterMedicine, MasterMedicineDTO.class);
			}
			throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public MasterTreatmentDTO getMasterTreatmentById(GetMasterTreatmentByIdRequest getMasterTreatmentByIdRequest,
			UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside getMasterTreatmentById method");
		try {

			if(masterTreatmentRepository.existsById(getMasterTreatmentByIdRequest.getTreatmentId())) {
			MasterTreatment masterTreatment = masterTreatmentRepository.findById(getMasterTreatmentByIdRequest.getTreatmentId()).get();
			
			return modelMapper.map(masterTreatment, MasterTreatmentDTO.class);
			}
			throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public MasterRegimenDTO getMasterRegimenById(GetMasterRegimenByIdRequest getMasterRegimenByIdRequest,
			UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside getMasterRegimenById method");
		try {

			if(masterRegimenRepository.existsById(getMasterRegimenByIdRequest.getRegimenId())) {
			MasterRegimen masterRegimen = masterRegimenRepository.findById(getMasterRegimenByIdRequest.getRegimenId()).get();
			
			return modelMapper.map(masterRegimen, MasterRegimenDTO.class);
			}
			throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String mapRegimenCommunity(MapRegimenCommunityRequest mapRegimenCommunityRequest, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside mapRegimenCommunity method");

		try {
			
			List<CommunityRegimenLinking> communityRegimenLinkingList = new ArrayList<CommunityRegimenLinking>();
			
			for(RegimenLinking RegimenLinking : mapRegimenCommunityRequest.getRegimenLinkingList()) {
			
			if(!communityRegimenLinkingRepository.existsByCommunityIdAndRegimenId(mapRegimenCommunityRequest.getCommunityId(),
					RegimenLinking.getRegimenId())) {
			
				CommunityRegimenLinking communityRegimenLinking = new CommunityRegimenLinking(SequenceGenerator.generateSequence(CommunityRegimenLinking.SEQUENCE_NAME),
						mapRegimenCommunityRequest.getCommunityId(),
						RegimenLinking.getRegimenId(),RegimenLinking.getRegimenName(),
						mapRegimenCommunityRequest.getIsactive(),Boolean.FALSE);
				
				communityRegimenLinkingList.add(communityRegimenLinking);
				}
			}
			communityRegimenLinkingRepository.saveAll(communityRegimenLinkingList);

			return DashboardMessages.COMMUNITY_REGIMEN_MAPPING;
			
			} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String removeRegimenMappingByCommunityId(
			UpdateRegimenMappingByCommunityRequest updateRegimenMappingByCommunityRequest, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside removeRegimenMappingByCommunityId method");

		try {
			
			CommunityRegimenLinking communityRegimenLinking = new CommunityRegimenLinking();
			
			if(communityRegimenLinkingRepository.existsByCommunityIdAndRegimenId(updateRegimenMappingByCommunityRequest.getCommunityId(),
					updateRegimenMappingByCommunityRequest.getRegimenId())) {
			
				communityRegimenLinking = communityRegimenLinkingRepository.findByCommunityIdAndRegimenId(updateRegimenMappingByCommunityRequest.getCommunityId(),
					updateRegimenMappingByCommunityRequest.getRegimenId());
			
				communityRegimenLinkingRepository.delete(communityRegimenLinking);
			
				return DashboardMessages.REGIMEN_MAPPING_REMOVED;
			}
			throw new Exception(ErrorMessages.DATA_NOT_FOUND);
			
			} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<RegimenLinkingResponse> getRegimensByCommunityId(
			GetRegimensByCommunityIdRequest getRegimensByCommunityIdRequest, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside getRegimensByCommunityId method");

		try {

			if (communityRegimenLinkingRepository
					.existsByCommunityId(getRegimensByCommunityIdRequest.getCommunityId())) {

				List<CommunityRegimenLinking> communityRegimenLinkingList = communityRegimenLinkingRepository
						.findByCommunityId(getRegimensByCommunityIdRequest.getCommunityId());

				List<RegimenLinkingResponse> RegimenLinkingList = new ArrayList<RegimenLinkingResponse>();


				for (CommunityRegimenLinking communityRegimenLinking : communityRegimenLinkingList) {

					MasterRegimen masterRegimen = masterRegimenRepository.findById(communityRegimenLinking.getRegimenId()).get();
					
					List<TreatmentLinkingResponse> treatmentLinkingList = new ArrayList<TreatmentLinkingResponse>();

          for(TreatmentLinking treatmentLinking : masterRegimen.getTreatmentList()) {
						
						MasterTreatment masterTreatment = masterTreatmentRepository.findById(treatmentLinking.getTreamentId()).get();
						
						TreatmentLinkingResponse treatmentLinkingResponse = new TreatmentLinkingResponse(
								masterTreatment.getId(),masterTreatment.getTreatmentName(),
								masterTreatment.getDisease(),masterTreatment.getNumberOfDays(),
								masterTreatment.getConfigurationList());

						treatmentLinkingList.add(treatmentLinkingResponse);
					}
					
					RegimenLinkingResponse regimenLinkingResponse = new RegimenLinkingResponse(
							communityRegimenLinking.getId(),communityRegimenLinking.getRegimenId(),communityRegimenLinking.getRegimenName(),
							treatmentLinkingList);	

					RegimenLinkingList.add(regimenLinkingResponse);
				}

				return RegimenLinkingList;
			}
			throw new Exception(ErrorMessages.DATA_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	
	@Override
	public TreatmentPlanResponse getCurrentTreatmentPlan(GetTreatmentPlanRequest getTreatmentPlanRequest,
			UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside addMasterMedicine method");
		try {
			
			ApplicantJobEntry applicantJobEntry = new ApplicantJobEntry();

			User user = new User();
			
			if(getTreatmentPlanRequest.getSocialUID() != null && (getTreatmentPlanRequest.getUserId() == null
					|| (getTreatmentPlanRequest.getUserId() != null && getTreatmentPlanRequest.getUserId().intValue() == 0))) {
				user = userRepository.findByCommunityIdAndSocialUIDAndIsActiveTrue(getTreatmentPlanRequest.getCommunityId(), getTreatmentPlanRequest.getSocialUID());
				getTreatmentPlanRequest.setUserId(user.getId());	
			}
			 if(getTreatmentPlanRequest.getSocialUID() != null && getTreatmentPlanRequest.getUserId() != null && 
					applicantJobEntryRepository.existsByCommunityIdAndSocialUIDAndUserIdAndIsactiveTrue(getTreatmentPlanRequest.getCommunityId(),
							getTreatmentPlanRequest.getSocialUID(),getTreatmentPlanRequest.getUserId())){
				
				applicantJobEntry = applicantJobEntryRepository.findByCommunityIdAndSocialUIDAndUserIdAndIsactiveTrue(
						getTreatmentPlanRequest.getCommunityId(), getTreatmentPlanRequest.getSocialUID(),getTreatmentPlanRequest.getUserId());
				
			}else if(getTreatmentPlanRequest.getSocialUID() == null && getTreatmentPlanRequest.getUserId() != null && applicantJobEntryRepository.existsByCommunityIdAndUserIdAndIsactiveTrue(
					getTreatmentPlanRequest.getCommunityId(), getTreatmentPlanRequest.getUserId()))
				applicantJobEntry = applicantJobEntryRepository.findByCommunityIdAndUserIdAndIsactiveTrue(
						getTreatmentPlanRequest.getCommunityId(), getTreatmentPlanRequest.getUserId());

				if(applicantJobEntry.getAdherenceJobId() != null) {
					
					
				user = userRepository.findByIdAndCommunityIdAndIsActiveTrue(getTreatmentPlanRequest.getUserId(), getTreatmentPlanRequest.getCommunityId());	
					
				TreatmentPlanResponse treatmentPlanResponse = new TreatmentPlanResponse();
				
				MasterRegimen masterRegimen = masterRegimenRepository.findById(applicantJobEntry.getRegimenId()).get();
				
				treatmentPlanResponse.setAdherenceId(applicantJobEntry.getAdherenceJobId());
				
				treatmentPlanResponse.setRegimenId(masterRegimen.getId());
				
				treatmentPlanResponse.setRegimenName(masterRegimen.getRegimenName());
				
				List<TreatmentPlanDetails> treatmentDetailList = new ArrayList<TreatmentPlanDetails>();
				for(TreatmentLinking treatmentLinking : masterRegimen.getTreatmentList()) {
					
					TreatmentPlanDetails treatmentPlanDetails = new TreatmentPlanDetails();
					
					treatmentPlanDetails.setTreatmentId(treatmentLinking.getTreamentId());
					treatmentPlanDetails.setTreatmentName(treatmentPlanDetails.getTreatmentName());
					
					MasterTreatment masterTreatment = masterTreatmentRepository.findById(treatmentPlanDetails.getTreatmentId()).get();
					treatmentPlanDetails.setDisease(masterTreatment.getDisease());
					treatmentPlanDetails.setMedicineList(masterTreatment.getConfigurationList());
					treatmentPlanDetails.setNumberOfDays(masterTreatment.getNumberOfDays());
					
					treatmentDetailList.add(treatmentPlanDetails);
					
				}
				
				treatmentPlanResponse.setTreatmentDetailList(treatmentDetailList);
				
				treatmentPlanResponse.setStartDate(applicantJobEntry.getStartDate());
				treatmentPlanResponse.setEndDate(applicantJobEntry.getEndDate());
				
				
				if(user != null && user.getId() != null)
					treatmentPlanResponse.setUserEnrolledDate(user.getCreatedDate());
				
				return treatmentPlanResponse;
			}
			throw new Exception(ErrorMessages.TREATMENT_PLAN_NOT_FOUND);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<ApplicantDailyJobDetailsResponse> getApplicantDailyTreatmentDetails(
			GetApplicantDailyTreatmentDetailsRequest getApplicantDailyTreatmentDetailsRequest, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside getApplicantDailyTreatmentDetails method");
		try {
			
			List<ApplicantDailyJobDetails> applicantDailyJobDetailsList = new ArrayList<ApplicantDailyJobDetails>();

			
			if(getApplicantDailyTreatmentDetailsRequest.getSocialUID() != null && applicantDailyJobDetailsRepository.existsByAdherenceJobIdAndSocialUIDAndIsactiveTrue(getApplicantDailyTreatmentDetailsRequest.getAdherenceJobId(),getApplicantDailyTreatmentDetailsRequest.getSocialUID())) {
			
			if(getApplicantDailyTreatmentDetailsRequest.getCurrentDate() != null)
				applicantDailyJobDetailsList = applicantDailyJobDetailsRepository.findByAdherenceJobIdAndSocialUIDAndExecutionDateAndIsactiveTrue(getApplicantDailyTreatmentDetailsRequest.getAdherenceJobId(),getApplicantDailyTreatmentDetailsRequest.getSocialUID(),getApplicantDailyTreatmentDetailsRequest.getCurrentDate());
			else
			     applicantDailyJobDetailsList = applicantDailyJobDetailsRepository.findByAdherenceJobIdAndSocialUIDAndIsactiveTrue(getApplicantDailyTreatmentDetailsRequest.getAdherenceJobId(),getApplicantDailyTreatmentDetailsRequest.getSocialUID());
			
			}else if(getApplicantDailyTreatmentDetailsRequest.getUserId() != null && applicantDailyJobDetailsRepository.existsByAdherenceJobIdAndUserIdAndIsactiveTrue(getApplicantDailyTreatmentDetailsRequest.getAdherenceJobId(),getApplicantDailyTreatmentDetailsRequest.getUserId())) {

				if(getApplicantDailyTreatmentDetailsRequest.getCurrentDate() != null)
					applicantDailyJobDetailsList = applicantDailyJobDetailsRepository.findByAdherenceJobIdAndUserIdAndExecutionDateAndIsactiveTrue(getApplicantDailyTreatmentDetailsRequest.getAdherenceJobId(),getApplicantDailyTreatmentDetailsRequest.getUserId(),getApplicantDailyTreatmentDetailsRequest.getCurrentDate());
				else
				     applicantDailyJobDetailsList = applicantDailyJobDetailsRepository.findByAdherenceJobIdAndUserIdAndIsactiveTrue(getApplicantDailyTreatmentDetailsRequest.getAdherenceJobId(),getApplicantDailyTreatmentDetailsRequest.getUserId());
					
				
			}	
			
			List<ApplicantDailyJobDetailsResponse> applicantDailyJobList = new ArrayList<ApplicantDailyJobDetailsResponse>();
			for(ApplicantDailyJobDetails applicantDailyJobDetails : applicantDailyJobDetailsList) {
			
				
				ApplicantDailyJobDetailsResponse applicantDailyDetails = new ApplicantDailyJobDetailsResponse(
						applicantDailyJobDetails.getId(),applicantDailyJobDetails.getUserId(),
						applicantDailyJobDetails.getAdherenceJobId(),applicantDailyJobDetails.getTreatmentName(),
						applicantDailyJobDetails.getMedicineDetails(),applicantDailyJobDetails.getComments(),
						applicantDailyJobDetails.getTimeDuration(),applicantDailyJobDetails.getExecutionDate());
				
				
				applicantDailyJobList.add(applicantDailyDetails);
}
			
				return applicantDailyJobList;
		
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String saveNotificationResponse(List<SaveNotificationResponseRequest> saveNotificationResponseRequestList,
			UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside saveNotificationResponse method");
		try {
			
			List<ApplicantDailyJobDetails> applicantJobDetailsList = new ArrayList<ApplicantDailyJobDetails>();
			
			for(SaveNotificationResponseRequest saveNotificationResponseRequest : saveNotificationResponseRequestList) {
			
				if (saveNotificationResponseRequest.getDailyJobId() != null) {

					ApplicantDailyJobDetails applicantDailyJobDetails = new ApplicantDailyJobDetails();

					if (applicantDailyJobDetailsRepository
							.existsById(saveNotificationResponseRequest.getDailyJobId())) {

						applicantDailyJobDetails = applicantDailyJobDetailsRepository
								.findById(saveNotificationResponseRequest.getDailyJobId()).get();

						List<MedicineDetails> updatedList = new ArrayList<MedicineDetails>();
						for (MedicineDetails medicineDetails : applicantDailyJobDetails.getMedicineDetails()) {

							if (saveNotificationResponseRequest.getMedicineTakenDetails()
									.containsKey(medicineDetails.getMedicineId())) {
								MedicineTakenDetails medicineTakenDetails = saveNotificationResponseRequest
										.getMedicineTakenDetails().get(medicineDetails.getMedicineId());

								if (medicineTakenDetails.getOptionId() != null)
									medicineDetails.setOptionId(medicineTakenDetails.getOptionId());

								if (medicineTakenDetails.getOptionValue() != null)
									medicineDetails.setOptionValue(medicineTakenDetails.getOptionValue());

								if (medicineTakenDetails.getComment() != null)
									medicineDetails.setComment(medicineTakenDetails.getComment());
							}
							updatedList.add(medicineDetails);

						}

						applicantDailyJobDetails.setMedicineDetails(updatedList);

						if (saveNotificationResponseRequest.getComment() != null)
							applicantDailyJobDetails.setComments(saveNotificationResponseRequest.getComment());

						applicantDailyJobDetails.setIsTriggered(Boolean.TRUE);
						applicantDailyJobDetails.setIsExecuted(Boolean.TRUE);

					}
					applicantJobDetailsList.add(applicantDailyJobDetails);

				} else if(saveNotificationResponseRequest.getAdherenceJobId() != null && saveNotificationResponseRequest.getDate() != null) {

					List<ApplicantDailyJobDetails> applicantList = applicantDailyJobDetailsRepository
							.findByAdherenceJobIdAndExecutionDateAndIsactiveTrue(
									saveNotificationResponseRequest.getAdherenceJobId(),
									saveNotificationResponseRequest.getDate());

					for (ApplicantDailyJobDetails applicantDailyDetails : applicantList) {

						List<MedicineDetails> updatedList = new ArrayList<MedicineDetails>();
						for (MedicineDetails medicineDetails : applicantDailyDetails.getMedicineDetails()) {

							if (saveNotificationResponseRequest.getMedicineTakenDetails()
									.containsKey(medicineDetails.getMedicineId())) {
								MedicineTakenDetails medicineTakenDetails = saveNotificationResponseRequest
										.getMedicineTakenDetails().get(medicineDetails.getMedicineId());

								if (medicineTakenDetails.getOptionId() != null)
									medicineDetails.setOptionId(medicineTakenDetails.getOptionId());

								if (medicineTakenDetails.getOptionValue() != null)
									medicineDetails.setOptionValue(medicineTakenDetails.getOptionValue());

								if (medicineTakenDetails.getComment() != null)
									medicineDetails.setComment(medicineTakenDetails.getComment());
							}
							updatedList.add(medicineDetails);

						}

						applicantDailyDetails.setMedicineDetails(updatedList);

						if (saveNotificationResponseRequest.getComment() != null)
							applicantDailyDetails.setComments(saveNotificationResponseRequest.getComment());

						applicantDailyDetails.setIsTriggered(Boolean.TRUE);
						applicantDailyDetails.setIsExecuted(Boolean.TRUE);
						
						applicantJobDetailsList.add(applicantDailyDetails);
					}
				}
			}

			applicantDailyJobDetailsRepository.saveAll(applicantJobDetailsList);

			return DashboardMessages.TREATMENT_RESPONSE_SAVE;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String saveAdherenceQuestionsResponse(
			List<SaveAdherenceQuestionsResponseRequest> saveAdherenceQuestionsResponseRequestList, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside saveAdherenceQuestionsResponse method");

		try {
			List<CommunityCategoryQuestionResponse> responseList = new ArrayList<CommunityCategoryQuestionResponse>();

			for (SaveAdherenceQuestionsResponseRequest saveAdherenceQuestionResponseRequest : saveAdherenceQuestionsResponseRequestList) {

				CommunityCategoryQuestionResponse communityCatgeoryQuestionResponse = new CommunityCategoryQuestionResponse();
				if (!communityCategoryQuestionResponseRepository
						.existsByUserIdAndAdherenceJobIdAndQuestionIdAndLanguageId(
								saveAdherenceQuestionResponseRequest.getAdherenceJobId(),
								saveAdherenceQuestionResponseRequest.getUserId(),
								saveAdherenceQuestionResponseRequest.getQuestionId(),
								saveAdherenceQuestionResponseRequest.getLanguageId())) {

					communityCatgeoryQuestionResponse = new CommunityCategoryQuestionResponse(
							SequenceGenerator.generateSequence(CommunityCategoryQuestionResponse.SEQUENCE_NAME),
							saveAdherenceQuestionResponseRequest.getUserId(),
							saveAdherenceQuestionResponseRequest.getAdherenceJobId(),
							saveAdherenceQuestionResponseRequest.getQuestionCategory() != null ? saveAdherenceQuestionResponseRequest.getQuestionCategory() : null,
									saveAdherenceQuestionResponseRequest.getSubType() != null ? saveAdherenceQuestionResponseRequest.getSubType() : null,
							saveAdherenceQuestionResponseRequest.getQuestionId(),
							saveAdherenceQuestionResponseRequest.getQuestionName(),
							saveAdherenceQuestionResponseRequest.getOptionMap(),
							saveAdherenceQuestionResponseRequest.getResponse(),
							saveAdherenceQuestionResponseRequest.getLanguageId(),
							saveAdherenceQuestionResponseRequest.getComments() != null
									? saveAdherenceQuestionResponseRequest.getComments()
									: null);

				} else {

					communityCatgeoryQuestionResponse = communityCategoryQuestionResponseRepository
							.findByUserIdAndAdherenceJobIdAndQuestionIdAndLanguageId(
									saveAdherenceQuestionResponseRequest.getAdherenceJobId(),
									saveAdherenceQuestionResponseRequest.getUserId(),
									saveAdherenceQuestionResponseRequest.getQuestionId(),
									saveAdherenceQuestionResponseRequest.getLanguageId());

					communityCatgeoryQuestionResponse.setResponse(saveAdherenceQuestionResponseRequest.getResponse());
					if (saveAdherenceQuestionResponseRequest.getComments() != null)
						communityCatgeoryQuestionResponse
								.setComments(saveAdherenceQuestionResponseRequest.getComments());
				}

				responseList.add(communityCatgeoryQuestionResponse);

			}
			communityCategoryQuestionResponseRepository.saveAll(responseList);
			return DashboardMessages.TREATMENT_RESPONSE_SAVE;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<String> getUniqueSubTypes(GetUniqueSubTypesRequest getUniqueSubTypesRequest, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside getUniqueSubTypes method");

		try {
			
			List<CommunityCategoryQuestions> questionsList = communityQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(getUniqueSubTypesRequest.getCommunityId(), 1l);
			
			List<String> subTypeList = new ArrayList<String>();
			
			for(CommunityCategoryQuestions communityCategoryQuestions : questionsList) {
				
				if(!subTypeList.contains(communityCategoryQuestions.getSubType()))
					subTypeList.add(communityCategoryQuestions.getSubType());
					
			}
			
			return subTypeList;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetUserAdherenceResponse> getUserAdherenceResponse(
			GetUserAdherenceResponseRequest getUserAdherenceResponseRequest, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside getUserAdherenceResponse method");

		try {
			
			List<GetUserAdherenceResponse> getUserAdherenceResponseList = new ArrayList<GetUserAdherenceResponse>();
			
			if(communityCategoryQuestionResponseRepository.existsByUserIdAndAdherenceJobId(getUserAdherenceResponseRequest.getAdherenceJobId(), 
					getUserAdherenceResponseRequest.getUserId())) {
				
				List<CommunityCategoryQuestionResponse> responseList = new ArrayList<CommunityCategoryQuestionResponse>();
				if(getUserAdherenceResponseRequest.getCategory() != null && getUserAdherenceResponseRequest.getSubType() != null)
					responseList = communityCategoryQuestionResponseRepository.findByUserIdAndAdherenceJobIdAndLanguageIdAndQuestionCategoryAndSubType(
							getUserAdherenceResponseRequest.getAdherenceJobId(),getUserAdherenceResponseRequest.getUserId(),
							getUserAdherenceResponseRequest.getLanguageId() != null ? getUserAdherenceResponseRequest.getLanguageId() : 1l,
									getUserAdherenceResponseRequest.getCategory(),getUserAdherenceResponseRequest.getSubType());
				else if(getUserAdherenceResponseRequest.getCategory() != null)
					responseList = communityCategoryQuestionResponseRepository.findByUserIdAndAdherenceJobIdAndLanguageIdAndQuestionCategory(
							getUserAdherenceResponseRequest.getAdherenceJobId(),getUserAdherenceResponseRequest.getUserId(),
							getUserAdherenceResponseRequest.getLanguageId() != null ? getUserAdherenceResponseRequest.getLanguageId() : 1l,
									getUserAdherenceResponseRequest.getCategory());
				else
				responseList = communityCategoryQuestionResponseRepository.findByUserIdAndAdherenceJobIdAndLanguageId(
						getUserAdherenceResponseRequest.getAdherenceJobId(),getUserAdherenceResponseRequest.getUserId(),getUserAdherenceResponseRequest.getLanguageId() != null ? getUserAdherenceResponseRequest.getLanguageId() : 1l);
				
				for(CommunityCategoryQuestionResponse questionResponse : responseList) {
					
					List<Object> responses = new ArrayList<Object>();
					
					if(questionResponse.getResponse() != null && questionResponse.getResponse().size() > 0) {
						
						for(Object obj : questionResponse.getResponse()) {
							
							if(obj instanceof Integer && questionResponse.getOptionMap().containsKey(Integer.valueOf(obj.toString()))) {
								responses.add(questionResponse.getOptionMap().get(Integer.valueOf(obj.toString())));
							}else
								responses.add(obj);
						}
						
					}
					
					GetUserAdherenceResponse getUserAdherenceResponse = new GetUserAdherenceResponse(
							questionResponse.getQuestionId(), questionResponse.getQuestionName(), responses, questionResponse.getComments());
					
					getUserAdherenceResponseList.add(getUserAdherenceResponse);
				
				}
				
			}
			return getUserAdherenceResponseList;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String markMissedDates(MarkMissedDatesRequest markMissedDatesRequest, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside markMissedDates method");
		try {
			
			List<String> inBetweenDays = new ArrayList<String>();
			List<ApplicantDailyJobDetails> applicantJobDetailsList = new ArrayList<ApplicantDailyJobDetails>();
			
			if(!markMissedDatesRequest.getStartDate().equalsIgnoreCase(markMissedDatesRequest.getEndDate())) {
			Date startDate = getDate(markMissedDatesRequest.getStartDate());
			Date endDate = getDate(markMissedDatesRequest.getEndDate());
					
			inBetweenDays = getDaysBetweenDates(startDate, endDate);
			}
			
			inBetweenDays.add(markMissedDatesRequest.getEndDate());
			
			if(markMissedDatesRequest.getSocialUID() != null)
				applicantJobDetailsList = applicantDailyJobDetailsRepository.findByAdherenceJobIdAndSocialUIDAndExecutionDateInAndIsactiveTrue(markMissedDatesRequest.getAdherenceJobId(),
					markMissedDatesRequest.getSocialUID(),inBetweenDays);
			else if (markMissedDatesRequest.getUserId() != null)
				applicantJobDetailsList = applicantDailyJobDetailsRepository.findByAdherenceJobIdAndUserIdAndExecutionDateInAndIsactiveTrue(markMissedDatesRequest.getAdherenceJobId(),
					markMissedDatesRequest.getUserId(),inBetweenDays);
			
			List<ApplicantDailyJobDetails> submitList = new ArrayList<ApplicantDailyJobDetails>(); 
			for(ApplicantDailyJobDetails applicantDailyJobDetails : applicantJobDetailsList) {
			
			List<MedicineDetails> updatedMedicineDetailsList = new ArrayList<MedicineDetails>();
				
			for(MedicineDetails medicineDetails : applicantDailyJobDetails.getMedicineDetails()) {

					if(markMissedDatesRequest.getOptionId() != null)
						medicineDetails.setOptionId(markMissedDatesRequest.getOptionId());
					
					if(markMissedDatesRequest.getOptionValue() != null)
						medicineDetails.setOptionValue(markMissedDatesRequest.getOptionValue());
					
					if(markMissedDatesRequest.getMedicineSpecificComment() != null)
						medicineDetails.setComment(markMissedDatesRequest.getMedicineSpecificComment() );
				
					updatedMedicineDetailsList.add(medicineDetails);
				}

				applicantDailyJobDetails.setMedicineDetails(updatedMedicineDetailsList);

				if(markMissedDatesRequest.getComment() != null)
					applicantDailyJobDetails.setComments(markMissedDatesRequest.getComment());
				
				applicantDailyJobDetails.setIsTriggered(Boolean.TRUE);
				
				if(markMissedDatesRequest.getOptionValue() != null && !"no".equalsIgnoreCase(markMissedDatesRequest.getOptionValue()))
				applicantDailyJobDetails.setIsExecuted(Boolean.TRUE);
				submitList.add(applicantDailyJobDetails);
				
			}
			
			applicantDailyJobDetailsRepository.saveAll(submitList);

			return DashboardMessages.TREATMENT_RESPONSE_SAVE;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	@Override
	public String markTreatmentDate(List<MarkTreatmentDateRequest> markTreatmentDateRequestList, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside markTreatmentDate method");
	
		try {

			List<ApplicantDailyJobDetails> submitList = new ArrayList<ApplicantDailyJobDetails>();

			for (MarkTreatmentDateRequest markTreatmentDate : markTreatmentDateRequestList) {

				List<ApplicantDailyJobDetails> applicantList = new ArrayList<ApplicantDailyJobDetails>();

				if (markTreatmentDate.getDate() != null && markTreatmentDate.getDailyJobId() == null) {
					
					if(markTreatmentDate.getSocialUID() != null)
					applicantList = applicantDailyJobDetailsRepository
							.findBySocialUIDAndAdherenceJobIdAndExecutionDateAndIsactiveTrue(markTreatmentDate.getSocialUID(),
									markTreatmentDate.getAdherenceJobId(), markTreatmentDate.getDate());
					else if(markTreatmentDate.getUserId() != null)
						applicantList = applicantDailyJobDetailsRepository
						.findByUserIdAndAdherenceJobIdAndExecutionDateAndIsactiveTrue(markTreatmentDate.getUserId(),
								markTreatmentDate.getAdherenceJobId(), markTreatmentDate.getDate());
					
				} else {
					ApplicantDailyJobDetails applicantDailyJobDetails =  applicantDailyJobDetailsRepository
							.findById(markTreatmentDate.getDailyJobId()).get();
					applicantList.add(applicantDailyJobDetails);
				}
				for (ApplicantDailyJobDetails applicantDailyJobDetails : applicantList) {

					List<MedicineDetails> updatedMedicineDetailsList = new ArrayList<MedicineDetails>();
					for (MedicineDetails medicineDetails : applicantDailyJobDetails.getMedicineDetails()) {

						if (markTreatmentDate.getOptionId() != null)
							medicineDetails.setOptionId(markTreatmentDate.getOptionId());

						if (markTreatmentDate.getOptionValue() != null)
							medicineDetails.setOptionValue(markTreatmentDate.getOptionValue());

						if (markTreatmentDate.getComment() != null)
							medicineDetails.setComment(markTreatmentDate.getComment());

						updatedMedicineDetailsList.add(medicineDetails);
					}

					applicantDailyJobDetails.setMedicineDetails(updatedMedicineDetailsList);

					applicantDailyJobDetails.setComments(markTreatmentDate.getComment());
					
					applicantDailyJobDetails.setIsTriggered(Boolean.TRUE);
					
					if(markTreatmentDate.getOptionValue() != null && !"no".equalsIgnoreCase(markTreatmentDate.getOptionValue()))
						applicantDailyJobDetails.setIsExecuted(Boolean.TRUE);
					
					submitList.add(applicantDailyJobDetails);

				}
			}
			applicantDailyJobDetailsRepository.saveAll(submitList);

			return DashboardMessages.TREATMENT_RESPONSE_SAVE;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}


	@Override
	public EnrollUserForAdherenceResponse enrollUserForAdherence(
			EnrollUserForAdherenceRequest enrollUserForAdherenceRequest, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside enrollUserForAdherence method");

		try {
			
			User user = checkIfUserExists(enrollUserForAdherenceRequest);

			if(user != null) {

				UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository.findByUserIdAndCommunityId(user.getId(), user.getCommunityId());

				
				if(userRegistrationInfo != null) {
					
					if(userRegistrationInfo.getRegistrationInfoList() != null) {
						
						userRegistrationInfo.getRegistrationInfoList().setRegistrationInfo(enrollUserForAdherenceRequest.getQuestionList());
					}else {
						RegistrationInfoList registrationInfoList = new RegistrationInfoList(enrollUserForAdherenceRequest.getLanguageId(),
								enrollUserForAdherenceRequest.getQuestionList());
						userRegistrationInfo.setRegistrationInfoList(registrationInfoList);
					}
					
				}else {
					RegistrationInfoList registrationInfoList = new RegistrationInfoList(enrollUserForAdherenceRequest.getLanguageId(),
							enrollUserForAdherenceRequest.getQuestionList());
				    userRegistrationInfo = new UserRegistrationInfo(SequenceGenerator.generateSequence(UserRegistrationInfo.SEQUENCE_NAME),
							user.getId(),
							null,null,enrollUserForAdherenceRequest.getCommunityId(),registrationInfoList,null,Boolean.TRUE);

				}
				
				if(enrollUserForAdherenceRequest.getSocialUID() != null)
					userRegistrationInfo.setSocialUID(enrollUserForAdherenceRequest.getSocialUID());
				
				userRegistrationInfoRepository.save(userRegistrationInfo);
				
				return new EnrollUserForAdherenceResponse(user.getId(),user.getCommunityId(),enrollUserForAdherenceRequest.getSocialUID());
			}
			throw new InternalServerException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

			// check if user exists or not
			
			// get userid and find if registrationinfo available or not by that user
			
			// if available then update the registrationinfo based on languageid 
			
			// if not available then create the registrationinfo and then update
			
			// i will need to provide support to socialUID in all the intitated apis for that user
			
			// in return ill be providing the userId and success message
			
			/*for(EnrollUserQuestionRequest enrollUserQuestionRequest : enrollUserForAdherenceRequest.getQuestionList()) {
				questionResponseMap.put(enrollUserQuestionRequest.getQuestionId(), enrollUserQuestionRequest);
			}*/

				
/*						for(RegistrationInfo registrationInfo : userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo()) {
								
								EnrollUserQuestionRequest enrollUserRequest = questionResponseMap.get(registrationInfo.getQuestionId());

								if(!enrollUserRequest.getIsDependent() && questionResponseMap.containsKey(registrationInfo.getQuestionId())) {
									
									JSONArray response = enrollUserRequest.getResponse();
									registrationInfo.setResponse(response);
									
								}else 
								updateAnyLevelQuestion(questionResponseMap, registrationInfo.getDependentQuestionsList());
								
							}
						
							userRegistrationInfoRepository.save(userRegistrationInfo);

			Map<Integer,RegistrationInfo> questionResponseMap = new HashMap<Integer,RegistrationInfo>();
			
			for(RegistrationInfo enrollUserQuestionRequest : enrollUserForAdherenceRequest.getQuestionList()) {
				questionResponseMap.put(enrollUserQuestionRequest.getQuestionId(), enrollUserQuestionRequest);
			}

			UserRegistrationInfo userRegistrationInfo = null;
			
			User user = checkIfUserExists(enrollUserForAdherenceRequest);
			

			if(enrollUserForAdherenceRequest.getUserId() != null && userRegistrationInfoRepository.existsByUserId(enrollUserForAdherenceRequest.getUserId())) 
				 userRegistrationInfo = userRegistrationInfoRepository.findByUserIdAndRegistrationInfoList_LanguageId(
						enrollUserForAdherenceRequest.getUserId(),enrollUserForAdherenceRequest.getLanguageId());
			
			if(enrollUserForAdherenceRequest.getSocialUID() != null && userRegistrationInfoRepository.existsBySocialUIDAndCommunityId(enrollUserForAdherenceRequest.getSocialUID(),
					enrollUserForAdherenceRequest.getCommunityId()))
			     userRegistrationInfo = userRegistrationInfoRepository.findBySocialUIDAndCommunityIdAndRegistrationInfoList_LanguageId(
								enrollUserForAdherenceRequest.getUserId(),enrollUserForAdherenceRequest.getLanguageId());
			
				List<RegistrationInfo> updatedRegistrationInfoList = new ArrayList<RegistrationInfo>();
			
				if(userRegistrationInfo != null ) {
				if(userRegistrationInfo.getRegistrationInfoList() != null) {		
				if(userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo() != null) {
					
					List<RegistrationInfo> reigstrationInfoList =  userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo();
				
					if(reigstrationInfoList != null && reigstrationInfoList.size() > 0) {
						
						for(RegistrationInfo registrationInfo : reigstrationInfoList) {
							
							if(questionResponseMap.containsKey(registrationInfo.getQuestionId())) {
								
								JSONArray response = questionResponseMap.get(registrationInfo.getQuestionId()).getResponse();
								
								List<RegistrationInfo> dependentList = questionResponseMap.get(registrationInfo.getQuestionId()).getDependentQuestionsList();
								
								registrationInfo.setResponse(response);
								registrationInfo.setDependentQuestionsList(dependentList);
								
							}
								
							updatedRegistrationInfoList.add(registrationInfo);	
							
						}
						userRegistrationInfo.getRegistrationInfoList().setRegistrationInfo(updatedRegistrationInfoList);

					}else
						userRegistrationInfo.getRegistrationInfoList().setRegistrationInfo(enrollUserForAdherenceRequest.getQuestionList());
				}
				
				}else {
					
					RegistrationInfoList registrationInfoList = new RegistrationInfoList(enrollUserForAdherenceRequest.getLanguageId(),
							enrollUserForAdherenceRequest.getQuestionList());
					userRegistrationInfo.setRegistrationInfoList(registrationInfoList);
				}
				}else {
				

					RegistrationInfoList registrationInfoList = new RegistrationInfoList(enrollUserForAdherenceRequest.getLanguageId(),
							enrollUserForAdherenceRequest.getQuestionList());
				    userRegistrationInfo = new UserRegistrationInfo(SequenceGenerator.generateSequence(UserRegistrationInfo.SEQUENCE_NAME),
							enrollUserForAdherenceRequest.getUserId(),
							null,null,enrollUserForAdherenceRequest.getCommunityId(),registrationInfoList,null);

				}				
				
				userRegistrationInfoRepository.save(userRegistrationInfo);
*/				
		
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	@Override
	public GetUserListForCalendarResponse getUserListForCalendar(
			GetUserListForCalendarRequest getUserListForCalendarRequest, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside getUserListForCalendar method");
		try {

			  Pageable paging = PageRequest.of(getUserListForCalendarRequest.getPage(), getUserListForCalendarRequest.getSize());
		      
		      Page<ApplicantJobEntry> applicantJobEntryList = applicantJobEntryRepository.findByCommunityIdAndIsactiveTrue(getUserListForCalendarRequest.getCommunityId(),paging);
			
		      List<UserDetailsForCalendar> calendarDetailsList = new ArrayList<UserDetailsForCalendar>();
			
		      for(ApplicantJobEntry applicantJobEntry : applicantJobEntryList) {
				
				
		    	  UserDetailsForCalendar userDetailsForCalendar = new UserDetailsForCalendar(
						applicantJobEntry.getAdherenceJobId(),applicantJobEntry.getCommunityId(),applicantJobEntry.getUserId(),
						applicantJobEntry.getSocialUID(),applicantJobEntry.getChannel(),applicantJobEntry.getRegimenId(),
						applicantJobEntry.getStartDate(),applicantJobEntry.getEndDate());
				
				calendarDetailsList.add(userDetailsForCalendar);
			}
			
			return new GetUserListForCalendarResponse(calendarDetailsList,applicantJobEntryList.getNumber(),applicantJobEntryList.getTotalElements(),
					applicantJobEntryList.getTotalPages());
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}


	@Override
	public List<ChildUsersForAdherenceResponse> getChildUsersForAdherence(
			GetChildUserForAdherenceRequest getChildUserForAdherenceRequest, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside getChildUsersForAdherence method");
		try {
			
		List<ChildUsersForAdherenceResponse> userResponseList = new ArrayList<ChildUsersForAdherenceResponse>();
		
		List<UserRelationLinking> userRelationLinkingList = new ArrayList<UserRelationLinking>();
			
		if(getChildUserForAdherenceRequest.getUserId() != null) {
		if(userRelationLinkingRepository.existsByParentUserId(getChildUserForAdherenceRequest.getUserId())) {
			 userRelationLinkingList = userRelationLinkingRepository.findByParentUserIdAndIsActiveTrue(getChildUserForAdherenceRequest.getUserId());
		}
		}else if(getChildUserForAdherenceRequest.getSocialUID() != null) {
			if(userRelationLinkingRepository.existsByParentSocialUID(getChildUserForAdherenceRequest.getSocialUID())) {
				 userRelationLinkingList = userRelationLinkingRepository.findByParentSocialUIDAndIsActiveTrue(getChildUserForAdherenceRequest.getSocialUID());
			}	
		}

		for(UserRelationLinking userRelationLinking : userRelationLinkingList) {
			
			
			User user = userRepository.findById(userRelationLinking.getChildUserId()).get();
			
			ChildUsersForAdherenceResponse childUsersForAdherenceResponse = new ChildUsersForAdherenceResponse(
					user.getId(),
					user.getSocialUID() != null ? user.getSocialUID() : null,
							user.getUserName() != null ? user.getUserName() : null,userRelationLinking.getRelation(),
									user.getProfile() != null ? user.getProfile() : null,user.getCreatedDate()
					);
			userResponseList.add(childUsersForAdherenceResponse);
			
		}
		
		return userResponseList;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	

	@Override
	public AdherenceResponseSubmission adherenceResponseSubmission(AdherenceResponseRequest adherenceResponseRequest,
			UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside enrollUserForAdherence method");
		try {

			User user = new User();
			
			if(adherenceResponseRequest.getChildUserId() != null)
				user = userRepository.findByIdAndCommunityId(adherenceResponseRequest.getChildUserId(), adherenceResponseRequest.getCommunityId());
			else if(!adherenceResponseRequest.getIsSelfEnrollment() && adherenceResponseRequest.getChildUserId() == null)
				user = enrollChildUser(adherenceResponseRequest);
			else if(adherenceResponseRequest.getUserId() != null)
				user = userRepository.findByIdAndCommunityId(adherenceResponseRequest.getUserId(), adherenceResponseRequest.getCommunityId());
			
			if(user.getId() != null) {
				
				UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository.findByUserIdAndCommunityId(user.getId(), adherenceResponseRequest.getCommunityId());
				
				if(userRegistrationInfo != null) {
					
					if(userRegistrationInfo.getRegistrationInfoList() != null && userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo() != null) {
						
						List<RegistrationInfo> registrationInfoList = userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo();
						
						List<RegistrationInfo> updatedRegistrationInfoList = new ArrayList<RegistrationInfo>();
						for(RegistrationInfo registrationInfo : registrationInfoList) {
							
							if(registrationInfo.getQuestionCategory() != null && registrationInfo.getQuestionCategory().equalsIgnoreCase(Constants.DEFAULT_QUESTION_CATEGORY))
								updatedRegistrationInfoList.add(registrationInfo);
						}
						
						updatedRegistrationInfoList.addAll(adherenceResponseRequest.getQuestionList());
						
						userRegistrationInfo.getRegistrationInfoList().setRegistrationInfo(updatedRegistrationInfoList);
						
					}else {
						RegistrationInfoList registrationInfoList = new RegistrationInfoList(adherenceResponseRequest.getLanguageId(),
								adherenceResponseRequest.getQuestionList());
						userRegistrationInfo.setRegistrationInfoList(registrationInfoList);
					}
					
				}else {
					RegistrationInfoList registrationInfoList = new RegistrationInfoList(adherenceResponseRequest.getLanguageId(),
							adherenceResponseRequest.getQuestionList());
				    userRegistrationInfo = new UserRegistrationInfo(SequenceGenerator.generateSequence(UserRegistrationInfo.SEQUENCE_NAME),
				    		user.getId(),
							null,null,adherenceResponseRequest.getCommunityId(),registrationInfoList,null,Boolean.TRUE);

				}
				
				userRegistrationInfoRepository.save(userRegistrationInfo);
				
				return new AdherenceResponseSubmission(adherenceResponseRequest.getCommunityId(),user.getId());
			}
			throw new InternalServerException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	@Override
	public Boolean isTodayMedicineDay(IsTodayMedicineDayRequest isTodayMedicineDayRequest, UserDTO userDTO) {

		logger.info("AdherenceServiceImpl - Inside isTodayMedicineDay method");
		try {

			Boolean isTodayMedicineDay = Boolean.FALSE;
			
			if(applicantDailyJobDetailsRepository.existsByAdherenceJobIdAndExecutionDateAndIsactiveTrue(isTodayMedicineDayRequest.getAdherenceJobId(), isTodayMedicineDayRequest.getCurrentDate()))
				isTodayMedicineDay = Boolean.TRUE;
			
			return isTodayMedicineDay;
		
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	
	private User enrollChildUser(AdherenceResponseRequest adherenceResponseRequest) {
		
	 	MasterCommunityRole masterCommunityRole = getApplicantRole(adherenceResponseRequest.getCommunityId());

		
		User childUser = new User(SequenceGenerator.generateSequence(User.SEQUENCE_NAME),
			null,Constants.APPLICANT_ROLE,
			adherenceResponseRequest.getCommunityId(), null,
			masterCommunityRole.getId(), masterCommunityRole.getMasterRoleType().getRoleType(),
			null, null,
		null,
		adherenceResponseRequest.getLanguageId() != null
					? adherenceResponseRequest.getLanguageId()
					: Constants.DEFAULT_LANGUAGE_ID,
			null,null,null,
			"admin",false);

	 return userService.save(childUser);
}

	private MasterCommunityRole getApplicantRole(String communityId) {
		
		List<MasterCommunityRole> roleList = communityRoleRepository
				.findByCommunityIdAndMasterRoleType_RoleType(communityId,
						Constants.APPLICANT_ROLE);

		MasterCommunityRole masterCommunityRole = roleList.get(0);
		return masterCommunityRole;
	}
	
	@SuppressWarnings("unused")
	private void updateAnyLevelQuestion(Map<Integer, EnrollUserQuestionRequest> questionResponseMap,
			List<RegistrationInfo> dependentQuestionList) {
		
			
			for(RegistrationInfo registrationInfo : dependentQuestionList) {
				
						if(questionResponseMap.containsKey(registrationInfo.getQuestionId())) {
							
							JSONArray response = questionResponseMap.get(registrationInfo.getQuestionId()).getResponse();

							registrationInfo.setResponse(response);
						
						  break;
						}else if(registrationInfo.getDependentQuestionsList() != null) {
							updateAnyLevelQuestion(questionResponseMap,registrationInfo.getDependentQuestionsList());
						}
					
			}
	
	}

	private User checkIfUserExists(EnrollUserForAdherenceRequest enrollUserForAdherenceRequest) {
		
		User user = null;

		if(enrollUserForAdherenceRequest.getChildUserId() != null) {
			user = userRepository.findById(enrollUserForAdherenceRequest.getChildUserId()).get();
		}else if(enrollUserForAdherenceRequest.getUserId() != null) {
			user = userRepository.findById(enrollUserForAdherenceRequest.getUserId()).get();
		}else if(enrollUserForAdherenceRequest.getUserId() == null 
			 && enrollUserForAdherenceRequest.getSocialUID() != null) {

			if(!userRepository.existsByCommunityIdAndSocialUIDAndIsActiveTrue(enrollUserForAdherenceRequest.getCommunityId(),
					enrollUserForAdherenceRequest.getSocialUID())) {
				
				MasterCommunityRole masterCommunityRole = getApplicantRole(enrollUserForAdherenceRequest.getCommunityId());
			
				 user = new User(SequenceGenerator.generateSequence(User.SEQUENCE_NAME),
						null,Constants.APPLICANT_ROLE,
						enrollUserForAdherenceRequest.getCommunityId(), null,
						masterCommunityRole.getId(), masterCommunityRole.getMasterRoleType().getRoleType(),
						null, enrollUserForAdherenceRequest.getDeviceDetails() != null ? enrollUserForAdherenceRequest.getDeviceDetails() : null,
					null,
					enrollUserForAdherenceRequest.getLanguageId() != null
								? enrollUserForAdherenceRequest.getLanguageId()
								: Constants.DEFAULT_LANGUAGE_ID,
						null,null,null,
						"admin",false);
				
				 if(enrollUserForAdherenceRequest.getSocialUID() != null)
					 user.setSocialUID(enrollUserForAdherenceRequest.getSocialUID());
				 
				 if(enrollUserForAdherenceRequest.getChannel() != null)
					 user.setServiceType(enrollUserForAdherenceRequest.getChannel());
				 
				 user = userService.save(user);
			
				 if (!enrollUserForAdherenceRequest.getIsSelfEnrollment()
						&& enrollUserForAdherenceRequest.getRelation() != null
						&& !enrollUserForAdherenceRequest.getRelation().isEmpty()) {

						user = createChildUser(enrollUserForAdherenceRequest, user.getId(), enrollUserForAdherenceRequest.getSocialUID(), masterCommunityRole);
				}
			
			}else if(userRepository.existsByCommunityIdAndSocialUIDAndIsActiveTrue(enrollUserForAdherenceRequest.getCommunityId(),enrollUserForAdherenceRequest.getSocialUID())){ 
				 	user = userRepository.findByCommunityIdAndSocialUIDAndIsActiveTrue(enrollUserForAdherenceRequest.getCommunityId(),enrollUserForAdherenceRequest.getSocialUID());
				
					if(!enrollUserForAdherenceRequest.getIsSelfEnrollment() && enrollUserForAdherenceRequest.getRelation() != null && !enrollUserForAdherenceRequest.getRelation().isEmpty()) {

					 	MasterCommunityRole masterCommunityRole = getApplicantRole(enrollUserForAdherenceRequest.getCommunityId());

						user = createChildUser(enrollUserForAdherenceRequest, user.getId(), enrollUserForAdherenceRequest.getSocialUID(), masterCommunityRole);
					}
				}
			}

			return user;
	}

	private User createChildUser(EnrollUserForAdherenceRequest enrollUserForAdherenceRequest, Long parentUserId,
			String parentSocialUID, MasterCommunityRole masterCommunityRole) {
			 
		 User childUser = new User(SequenceGenerator.generateSequence(User.SEQUENCE_NAME),
						null,Constants.APPLICANT_ROLE,
						enrollUserForAdherenceRequest.getCommunityId(), null,
						masterCommunityRole.getId(), masterCommunityRole.getMasterRoleType().getRoleType(),
						null, enrollUserForAdherenceRequest.getDeviceDetails() != null ? enrollUserForAdherenceRequest.getDeviceDetails() : null,
					null,
					enrollUserForAdherenceRequest.getLanguageId() != null
								? enrollUserForAdherenceRequest.getLanguageId()
								: Constants.DEFAULT_LANGUAGE_ID,
						null,null,null,
						"admin",false);

				 childUser = userService.save(childUser);
				 
				 UserRelationLinking userRelationLinking = new UserRelationLinking(
						 SequenceGenerator.generateSequence(UserRelationLinking.SEQUENCE_NAME),
						 enrollUserForAdherenceRequest.getCommunityId(), 
						 parentUserId, parentSocialUID, childUser.getId(), null, enrollUserForAdherenceRequest.getRelation(),Boolean.TRUE);
				 
				 userRelationLinkingRepository.save(userRelationLinking);


		return childUser;

	}
	
	public List<String> getDaysBetweenDates(Date startdate, Date enddate)
	{
	    List<String> dates = new ArrayList<String>();
	    Calendar calendar = new GregorianCalendar();
	    calendar.setTime(startdate);
	 
	    while (calendar.getTime().before(enddate))
	    {
 			String result =  new SimpleDateFormat("dd/MM/yyyy").format(calendar.getTime());
	        dates.add(result);
	        calendar.add(Calendar.DATE, 1);
	    }
	    return dates;
	}
    public Date getDate(String dateString) throws ParseException{
    	
    	SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
    	return format.parse(dateString);
    }




}