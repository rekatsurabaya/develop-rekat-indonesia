package com.dure.imonitor.nearme.controller;

import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.core.config.DownloadInputStreamResource;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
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
import com.dure.imonitor.nearme.service.NearMeService;
import com.dure.imonitor.user.dto.UserDTO;
import com.mongodb.BasicDBObject;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/v1.0/nearme")
public class NearMeController {

    private static final Logger logger = LogManager.getLogger(NearMeController.class);
    
    @Autowired
  	private NearMeService nearmeService;
    
    
    
    @Autowired
    private DownloadInputStreamResource downloadInputStreamResource;

  	@PostMapping("/addNearme")
  	public ResponseDTO<NearmeDTO> addNearme(
  										 @RequestBody @Valid AddNearmeRequest addNearmeRequest,
  										 HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside addNearme method");

  		ResponseDTO<NearmeDTO> responseDTO = new ResponseDTO<NearmeDTO>();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO();

  		if(Objects.nonNull(userDTO)) {
  			responseDTO.setData(nearmeService.addNearme(addNearmeRequest,userDTO));
  			responseDTO.setMessage(AppMessages.MSG_ADD_NEARME);
  			httpStatusCode = HttpStatus.OK.value();
  			} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}
  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
  	
  	@PutMapping("/updateNearme")
  	public ResponseDTO<NearmeDTO> updateNearme(
  										 @RequestBody @Valid UpdateNearmeRequest updateNearmeRequestList,
  										 HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside addNearme method");

  		ResponseDTO<NearmeDTO> responseDTO = new ResponseDTO<NearmeDTO>();
  		int httpStatusCode;

  			
  		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

  		if(Objects.nonNull(userDTO)) {
  			responseDTO.setData(nearmeService.updateNearme(updateNearmeRequestList,userDTO));
  			responseDTO.setMessage(AppMessages.MSG_UPDATE_NEARME);
  			httpStatusCode = HttpStatus.OK.value();
  			} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}
  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}

  	@PostMapping("/getNearmeByCommunityId")
  	public ResponseDTO<List<GetNearmeByCommunityIdResponse>> getNearmeByCommunityId( @RequestBody @Valid GetNearmeByCommunityIdRequest getNearmeByCommunityIdRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getNearmeByCommunityIdRequest method");

  		ResponseDTO<List<GetNearmeByCommunityIdResponse>> responseDTO = new ResponseDTO <List<GetNearmeByCommunityIdResponse>> ();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.getNearmeByCommunityId(getNearmeByCommunityIdRequest, userDTO));
  			responseDTO.setMessage(AppMessages.MSG_GET_NEARME_BY_COMMUNITY_ID);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
  	
  	@PostMapping("/addNearmeRating")
  	public ResponseDTO<NearmeRatingDTO> addNearmeRating(
  										 @RequestBody @Valid AddNearmeRatingRequest addNearmeRatingRequest,
  										 HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside addNearmeRating method");

  		ResponseDTO<NearmeRatingDTO> responseDTO = new ResponseDTO<NearmeRatingDTO>();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO();

  		if(Objects.nonNull(userDTO)) {
  			responseDTO.setData(nearmeService.addNearmeRating(addNearmeRatingRequest,userDTO));
  			responseDTO.setMessage(AppMessages.MSG_ADD_NEARMERATING);
  			httpStatusCode = HttpStatus.OK.value();
  			} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}
  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
  	
  	@PostMapping("/searchNearmeByCommunityId")
  	public ResponseDTO<List<SearchNearmeByCommunityIdResponse>> searchNearmeByCommunityId(@RequestBody @Valid SearchNearmeByCommunityIdRequest searchNearmeByCommunityIdRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside searchNearmeByCommunityIdRequest method");

  		ResponseDTO<List<SearchNearmeByCommunityIdResponse>> responseDTO = new ResponseDTO <List<SearchNearmeByCommunityIdResponse>> ();
  		int httpStatusCode;

  		
  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.searchNearmeByCommunityId(searchNearmeByCommunityIdRequest, userDTO));
  			responseDTO.setMessage(AppMessages.MSG_GET_NEARME_BY_COMMUNITY_ID);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
  	
  	@PostMapping("/getTypesByCommunityId")
  	public ResponseDTO<List<GetTypesByCommunityIdResponse>> getTypesByCommunityId(
  																						   @RequestBody @Valid GetTypesByCommunityIdRequest getTypesByCommunityIdRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getTypesByCommunityIdRequest method");

  		ResponseDTO<List<GetTypesByCommunityIdResponse>> responseDTO = new ResponseDTO <List<GetTypesByCommunityIdResponse>> ();
  		int httpStatusCode;

  		
  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.getTypesByCommunityId(getTypesByCommunityIdRequest, userDTO));
  			responseDTO.setMessage(AppMessages.MSG_GET_NEARME_TYPE);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
  	
  	
  	@PostMapping("/getNearmeById")
  	public ResponseDTO<List<GetNearmeByIdResponse>> getNearmeById(
  																						   @RequestBody @Valid GetNearmeByIdRequest getNearmeByIdRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getNearmeByIdRequest method");

  		ResponseDTO<List<GetNearmeByIdResponse>> responseDTO = new ResponseDTO <List<GetNearmeByIdResponse>> ();
  		int httpStatusCode;

  		
  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.getNearmeById(getNearmeByIdRequest, userDTO));
  			responseDTO.setMessage(AppMessages.MSG_GET_NEARME_BY_COMMUNITY_ID);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
  	
	
  	@PostMapping(value="/uploadExcel", consumes = {"multipart/form-data"})
	public ResponseDTO<String> uploadExcel(
																	@RequestParam("nearmeFile") MultipartFile file,
																	@RequestParam String communityId,
																	@RequestParam("langaugeId") Integer languageId,
																	HttpServletResponse httpServletResponse) throws Exception {
		logger.info("NearmeController - Inside Upload Excel method");

		ResponseDTO<String> responseDTO = new ResponseDTO<>();
		int httpStatusCode;

		
		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(nearmeService.uploadExcel(communityId,languageId, file, userDTO));
			responseDTO.setMessage(AppMessages.MSG_NEARME_EXCEL_UPLOAD);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	/*@PostMapping("/downloadExcel")
	public ResponseEntity<InputStreamResource> downloadExcel(@RequestBody @Valid DownloadExcelRequest downloadExcelRequest,
																	HttpServletResponse httpServletResponse) throws Exception {
		logger.info("NearmeController - Inside Download Excel method");
		UserDTO userDTO = new UserDTO(); 
		DownloadExcelResponse downloadExcelResponse = nearmeService.downloadExcel(downloadExcelRequest,userDTO);
		String fileName = downloadExcelResponse.getResponseObject().getString("success");
		return downloadInputStreamResource.downloadFile(fileName, FilenameUtils.getExtension(fileName));
	   	 	
	}*/
  	
  	@PostMapping("/downloadExcel")
	public ResponseDTO<DownloadExcelResponse> downloadExcel(@RequestBody @Valid DownloadExcelRequest downloadExcelRequest,
																	HttpServletResponse httpServletResponse) throws Exception {
		logger.info("NearmeController - Inside Download Excel method");

		ResponseDTO<DownloadExcelResponse> responseDTO = new ResponseDTO<DownloadExcelResponse>();
		int httpStatusCode;

		
		UserDTO userDTO = new UserDTO(); 

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(nearmeService.downloadExcel(downloadExcelRequest,userDTO));
			responseDTO.setMessage(AppMessages.MSG_NEARME_EXCEL_DOWNLOAD);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		return responseDTO;
	}
  	
  	
	
	@PostMapping("/addNearmeType")
    public ResponseDTO<String> addNearmeType(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid AddNearmeTypeRequest addNearmeTypeRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("NearmeController - Inside addNearmeType method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(nearmeService.addNearmeType(addNearmeTypeRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.ADD_NEARMETYPE);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    @PutMapping("/updateNearmeType")
    public ResponseDTO<String> updateNearmeType(//@RequestHeader(value = "accessToken") String accessToken,
                                             @RequestBody @Valid UpdateNearmeTypeRequest updateNearmeTypeRequest,
                                             HttpServletResponse httpServletResponse) {

        logger.info("NearmeController - Inside updateNearmeType method");

        ResponseDTO<String> responseDTO = new ResponseDTO();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(nearmeService.updateNearmeType(updateNearmeTypeRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.UPDATE_NEARMETYPE);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    
    @PostMapping("/cloneNearmeDataUsingCommunityId")
  	public ResponseDTO<String> cloneNearmeDataUsingCommunityId(
  																						   @RequestBody @Valid CloneNearmeDataUsingCommunityId cloneNearmeDataUsingCommunityId,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside cloneNearmeDataUsingCommunityId method");

  		ResponseDTO<String> responseDTO = new ResponseDTO <String> ();
  		int httpStatusCode;

  		
  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.cloneNearmeDataUsingCommunityId(cloneNearmeDataUsingCommunityId, userDTO));
  			responseDTO.setMessage(DashboardMessages.MSG_CLONE_GLOBAL_DATA);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    
    @PostMapping("/getNearmeForCloneByCommunityId")
  	public ResponseDTO<GetNearmeForCloneByCommunityIdResponse> getNearmeForCloneByCommunityId( @RequestBody @Valid GetNearmeForCloneByCommunityIdRequest getNearmeByCommunityIdRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getNearmeForCloneByCommunityId method");

  		ResponseDTO<GetNearmeForCloneByCommunityIdResponse> responseDTO = new ResponseDTO <GetNearmeForCloneByCommunityIdResponse> ();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.getNearmeForCloneByCommunityId(getNearmeByCommunityIdRequest, userDTO));
  			responseDTO.setMessage(AppMessages.MSG_GET_NEARME_FOR_CLONE__BY_COMMUNITY_ID);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    
    @PostMapping("/getNearmeLocationFilterForCloneByCommunityId")
  	public ResponseDTO<GetNearmeLocationFilterForCloneByCommunityIdResponse> getNearmeLocationFilterForCloneByCommunityId( @RequestBody @Valid GetNearmeLocationFilterForCloneByCommunityIdRequest getNearmeLocationFilterForCloneByCommunityIdRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getNearmeForCloneByCommunityId method");

  		ResponseDTO<GetNearmeLocationFilterForCloneByCommunityIdResponse> responseDTO = new ResponseDTO <GetNearmeLocationFilterForCloneByCommunityIdResponse> ();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.getNearmeLocationFilterForCloneByCommunityId(getNearmeLocationFilterForCloneByCommunityIdRequest, userDTO));
  			responseDTO.setMessage(AppMessages.MSG_GET_NEARME_LOCATION_LIST_FOR_CLONE__BY_COMMUNITY_ID);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    
    @PostMapping("/cloneNearmeDataForMultipleCommunityId")
  	public ResponseDTO<String> cloneNearmeDataForMultipleCommunityId(
  																						   @RequestBody @Valid CloneNearmeDataForMultipleCommunityIdRequest cloneNearmeDataForMultipleCommunityIdRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside cloneNearmeDataUsingCommunityId method");

  		ResponseDTO<String> responseDTO = new ResponseDTO <String> ();
  		int httpStatusCode;

  		
  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.cloneNearmeDataForMultipleCommunityId(cloneNearmeDataForMultipleCommunityIdRequest, userDTO));
  			responseDTO.setMessage(DashboardMessages.MSG_CLONE_GLOBAL_DATA);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    
    @PostMapping("/getNearmeFilterDataByCommunityId")
  	public ResponseDTO<GetNearmeFilterDataByCommunityIdResponse> getNearmeByCommunityId( @RequestBody @Valid GetNearmeFilterDataByCommunityIdRequest getNearmeFilterDataByCommunityIdRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getNearmeFilterDataByCommunityId method");

  		ResponseDTO<GetNearmeFilterDataByCommunityIdResponse> responseDTO = new ResponseDTO <GetNearmeFilterDataByCommunityIdResponse> ();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.getNearmeFilterDataByCommunityId(getNearmeFilterDataByCommunityIdRequest, userDTO));
  			responseDTO.setMessage(AppMessages.MSG_GET_NEARME_BY_COMMUNITY_ID);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    @PostMapping("/getStateListForNearmeByCommunityId")
  	public ResponseDTO<GetStateListForNearmeByCommunityIdResponse> getStateListForNearmeByCommunityId( @RequestBody @Valid GetStateListForNearmeByCommunityIdRequest getStateListForNearmeByCommunityIdRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getStateListForNearmeByCommunityId method");

  		ResponseDTO<GetStateListForNearmeByCommunityIdResponse> responseDTO = new ResponseDTO <GetStateListForNearmeByCommunityIdResponse> ();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.getStateListForNearmeByCommunityId(getStateListForNearmeByCommunityIdRequest, userDTO));
  			responseDTO.setMessage(AppMessages.MSG_GET_NEARME_BY_COMMUNITY_ID);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    
    @PostMapping("/updateContactDetailsUsingCommunityId")
  	public ResponseDTO<String> updateContactDetailsUsingCommunityId( @RequestBody @Valid UpdateContactDetailsUsingCommunityIdRequest updateContactDetailsUsingCommunityIdRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside updateContactDetailsUsingCommunityId method");

  		ResponseDTO<String> responseDTO = new ResponseDTO ();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.updateContactDetailsUsingCommunityId(updateContactDetailsUsingCommunityIdRequest, userDTO));
  			responseDTO.setMessage(DashboardMessages.UPDATE_NEARME);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    
    @PostMapping("/addContactDetailsUsingCommunityId")
  	public ResponseDTO<String> addContactDetailsUsingCommunityId( @RequestBody @Valid AddContactDetailsUsingCommunityIdRequest addContactDetailsUsingCommunityIdRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside updateContactDetailsUsingCommunityId method");

  		ResponseDTO<String> responseDTO = new ResponseDTO ();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.addContactDetailsUsingCommunityId(addContactDetailsUsingCommunityIdRequest, userDTO));
  			responseDTO.setMessage(AppMessages.MSG_ADD_NEARME);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    
    @PostMapping("/getNearmeExtensionData")
  	public ResponseDTO<GetNearmeExtensionDataResponse> getNearmeExtensionData(HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getTypesByCommunityIdRequest method");

  		ResponseDTO<GetNearmeExtensionDataResponse> responseDTO = new ResponseDTO <GetNearmeExtensionDataResponse> ();
  		int httpStatusCode;

  		
  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.getNearmeExtensionData(userDTO));
  			responseDTO.setMessage(DashboardMessages.MSG_GET_NEARME_EXTENSION_DATA);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    @PostMapping("/searchNearmeByName")
  	public ResponseDTO<List<SearchNearmeByNameResponse>> searchNearmeByName(@RequestBody @Valid SearchNearmeByNameRequest searchNearmeByNameRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside searchNearmeByName method");

  		ResponseDTO<List<SearchNearmeByNameResponse>> responseDTO = new ResponseDTO <List<SearchNearmeByNameResponse>> ();
  		int httpStatusCode;

  		
  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.searchNearmeByName(searchNearmeByNameRequest, userDTO));
  			responseDTO.setMessage(AppMessages.MSG_GET_NEARME_BY_COMMUNITY_ID);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    
    @PostMapping("/getNearmeByName")
  	public ResponseDTO<List<GetNearmeByNameResponse>> getNearmeByName( @RequestBody @Valid GetNearmeByNameRequest getNearmeByNameRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getNearmeByNameRequest method");

  		ResponseDTO<List<GetNearmeByNameResponse>> responseDTO = new ResponseDTO <List<GetNearmeByNameResponse>> ();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.getNearmeByName(getNearmeByNameRequest, userDTO));
  			responseDTO.setMessage(AppMessages.MSG_GET_NEARME_BY_NAME);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    @PostMapping("/communityNearmeConfiguartion")
  	public ResponseDTO<String>communityNearmeConfiguartion(
  										 @RequestBody @Valid CommunityNearmeConfiguartionRequest communityNearmeFlagRequest,
  										 HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside communityNearmeConfiguartion method");

  		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO();

  		if(Objects.nonNull(userDTO)) {
  			responseDTO.setData(nearmeService.communityNearmeConfiguartion(communityNearmeFlagRequest,userDTO));
  			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_FLAG);
  			httpStatusCode = HttpStatus.OK.value();
  			} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}
  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    @PostMapping("/getCommunityNearmeConfiguration")
  	public ResponseDTO<CommunityNearmeFlagResponse> getCommunityNearmeConfiguration(
  										 @RequestBody @Valid GetCommunityNearmeFlagRequest getCommunityNearmeFlagRequest,
  										 HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getCommunityNearmeFlag method");

  		ResponseDTO<CommunityNearmeFlagResponse> responseDTO = new ResponseDTO<CommunityNearmeFlagResponse>();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO();

  		if(Objects.nonNull(userDTO)) {
  			responseDTO.setData(nearmeService.getCommunityNearmeFlag(getCommunityNearmeFlagRequest,userDTO));
  			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_FLAG);
  			httpStatusCode = HttpStatus.OK.value();
  			} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}
  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    
    @PostMapping("/getCountOfServiceByNearmeId")
  	public ResponseDTO<CountOfServiceByNearmeIdResponse> getCountOfServiceByNearmeId(
  										 @RequestBody @Valid GetCountOfServiceByNearmeIdRequest getCountOfServiceByNearmeIdRequest,
  										 HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getCountOfServiceByNearmeId method");

  		ResponseDTO<CountOfServiceByNearmeIdResponse> responseDTO = new ResponseDTO<CountOfServiceByNearmeIdResponse>();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO();

  		if(Objects.nonNull(userDTO)) {
  			responseDTO.setData(nearmeService.getCountOfServiceByNearmeId(getCountOfServiceByNearmeIdRequest,userDTO));
  			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
  			httpStatusCode = HttpStatus.OK.value();
  			} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}
  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    
    @PostMapping("/deleteNearmeByCommunityId")
  	public ResponseDTO<String> deleteNearmeByCommunityId(
  										 @RequestBody @Valid DeleteNearmeByCommunityIdRequest deleteNearmeByCommunityIdRequest,
  										 HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside deleteNearmeByCommunityId method");

  		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO();

  		if(Objects.nonNull(userDTO)) {
  			responseDTO.setData(nearmeService.deleteNearmeByCommunityId(deleteNearmeByCommunityIdRequest,userDTO));
  			responseDTO.setMessage("Nearme Deleted For CommunityId");
  			httpStatusCode = HttpStatus.OK.value();
  			} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}
  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    
    @PostMapping("/getNearmeListByServiceQuestionId")
  	public ResponseDTO<GetNearmeListByServiceQuestionIdResponse> getNearmeListByServiceQuestionId(
  										 @RequestBody @Valid GetNearmeListByServiceQuestionIdRequest getNearmeListByServiceQuestionIdRequest,
  										 HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getNearmeListByServiceQuestionId method");

  		ResponseDTO<GetNearmeListByServiceQuestionIdResponse> responseDTO = new ResponseDTO<GetNearmeListByServiceQuestionIdResponse>();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO();

  		if(Objects.nonNull(userDTO)) {
  			responseDTO.setData(nearmeService.getNearmeListByServiceQuestionId(getNearmeListByServiceQuestionIdRequest,userDTO));
  			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
  			httpStatusCode = HttpStatus.OK.value();
  			} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}
  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    
    @PostMapping("/getNearmeWiseCasesCount")
  	public ResponseDTO<List<GetNearmeWiseCasesCountResponse>> getNearmeWiseCasesCount(
  										 @RequestBody @Valid GetNearmeWiseCasesCountRequest getNearmeWiseCasesCountRequest,
  										 HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getNearmeWiseCasesCount method");

  		ResponseDTO<List<GetNearmeWiseCasesCountResponse>> responseDTO = new ResponseDTO<List<GetNearmeWiseCasesCountResponse>>();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO();

  		if(Objects.nonNull(userDTO)) {
  			responseDTO.setData(nearmeService.getNearmeWiseCasesCount(getNearmeWiseCasesCountRequest,userDTO));
  			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
  			httpStatusCode = HttpStatus.OK.value();
  			} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}
  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    @PostMapping("/getNearmeFacilityStats")
  	public ResponseDTO<GetFacilityStatsResponse> getNearmeFacilityStats(
  										 @RequestBody @Valid GetFacilityStatsRequest getFacilityStatsRequest,
  										 HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getNearmeFacilityStats method");

  		ResponseDTO<GetFacilityStatsResponse> responseDTO = new ResponseDTO<GetFacilityStatsResponse>();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO();

  		if(Objects.nonNull(userDTO)) {
  			responseDTO.setData(nearmeService.getNearmeFacilityStats(getFacilityStatsRequest,userDTO));
  			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
  			httpStatusCode = HttpStatus.OK.value();
  			} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}
  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    @PostMapping("/FacilityLineListExcelGeneration")
	public ResponseDTO<FacilityExcelGenerationResponse> facilityExcelGeneraltion(@RequestBody FacilityExcelGenerationRequest facilityExcelGenerationRequest,HttpServletRequest request,
			HttpServletResponse httpServletResponse) {

		logger.info("RasabotController - Inside facilityExcelGeneraltion method");

		ResponseDTO<FacilityExcelGenerationResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			String contextPath=request.getSession().getServletContext().getRealPath("/");
			responseDTO.setData(nearmeService.facilityExcelGeneraltion(facilityExcelGenerationRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.REPORT_GENERATION_SUCCESS);
			httpStatusCode = HttpStatus.OK.value();
 
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
    
    @PostMapping("/getRegionListForNearmeByCommunityId")
  	public ResponseDTO<List<String>> getRegionListForNearmeByCommunityId( @RequestBody @Valid GetRegionListForNearmeByCommunityIdRequest getRegionListForNearmeByCommunityIdRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getStateListForNearmeByCommunityId method");

  		ResponseDTO<List<String>> responseDTO = new ResponseDTO <List<String>> ();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.getRegionListForNearmeByCommunityId(getRegionListForNearmeByCommunityIdRequest, userDTO));
  			responseDTO.setMessage(AppMessages.MSG_GET_NEARME_BY_COMMUNITY_ID);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    @PostMapping("/addUpdateResourcesData")
  	public ResponseDTO<List<String>> addUpdateResourcesData( @RequestBody @Valid AddUpdateResourcesDataRequest addUpdateResourcesDataRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getStateListForNearmeByCommunityId method");

  		ResponseDTO<List<String>> responseDTO = new ResponseDTO <List<String>> ();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.addUpdateResourcesData(addUpdateResourcesDataRequest, userDTO));
  			responseDTO.setMessage(AppMessages.MSG_GET_NEARME_BY_COMMUNITY_ID);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    @PostMapping("/getResourceData")
    public ResponseDTO<List<ResourceResponse>> getResourceData(@RequestBody @Valid GetResourceDataRequest getResourceDataRequest, HttpServletResponse httpServletResponse ){
    	logger.info("NearmeController - Inside getResourceData method");
    	ResponseDTO<List<ResourceResponse>> responseDTO = new ResponseDTO <List<ResourceResponse>> ();
  		int httpStatusCode;
  		UserDTO userDTO = new UserDTO();
  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.getResourceData(getResourceDataRequest, userDTO));
  			responseDTO.setMessage(AppMessages.MSG_GET_NEARME_BY_COMMUNITY_ID);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);
  		
  		return responseDTO;
    }
    
    
//    @PostMapping("bookmark/{userId}/{resourceId}")
//    public ResponseEntity<BookmarkedResource> bookmarkResource(
//            @PathVariable Long userId,
//            @PathVariable Long resourceId) {
//        return ResponseEntity.ok(nearmeService.bookmarkResource(userId, resourceId));
//    }
//
//    // Unbookmark resource
//    @DeleteMapping("unBookmark/{userId}/{resourceId}")
//    public ResponseEntity<String> unbookmarkResource(
//            @PathVariable Long userId,
//            @PathVariable Long resourceId) {
//    	nearmeService.unbookmarkResource(userId, resourceId);
//        return ResponseEntity.ok("Resource unbookmarked successfully");
//    }
//
//    // Get bookmarked resources
//    @GetMapping("getBookmark/{userId}")
//    public ResponseEntity<List<Resources>> getBookmarkedResources(@PathVariable Long userId) {
//        return ResponseEntity.ok(nearmeService.getBookmarkedResources(userId));
//    }
    
    
    @PostMapping("/bookmarkResource")
    public ResponseDTO<BookmarkedResource> bookmarkResource(
            @RequestBody @Valid GetResourceDataRequest request,
            HttpServletResponse httpServletResponse) {

        ResponseDTO<BookmarkedResource> responseDTO = new ResponseDTO<>();
        int httpStatusCode;

        try {
            BookmarkedResource bookmarked = nearmeService.bookmarkResource(request.getUserId(), request.getResourceId());
            responseDTO.setData(bookmarked);
            responseDTO.setMessage("Resource bookmarked successfully");
            httpStatusCode = HttpStatus.OK.value();
        } catch (Exception e) {
            responseDTO.setMessage("Failed to bookmark resource: " + e.getMessage());
            httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    @PostMapping("/unbookmarkResource")
    public ResponseDTO<String> unbookmarkResource(
            @RequestBody @Valid GetResourceDataRequest request,
            HttpServletResponse httpServletResponse) {

        ResponseDTO<String> responseDTO = new ResponseDTO<>();
        int httpStatusCode;

        try {
            nearmeService.unbookmarkResource(request.getUserId(), request.getResourceId());
            responseDTO.setData("Resource unbookmarked successfully");
            responseDTO.setMessage("Success");
            httpStatusCode = HttpStatus.OK.value();
        } catch (Exception e) {
            responseDTO.setMessage("Failed to unbookmark resource: " + e.getMessage());
            httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    @PostMapping("/getBookmarkedResources")
    public ResponseDTO<List<Resources>> getBookmarkedResources(
            @RequestBody @Valid GetResourceDataRequest request,
            HttpServletResponse httpServletResponse) {

        ResponseDTO<List<Resources>> responseDTO = new ResponseDTO<>();
        int httpStatusCode;

        try {
            List<Resources> bookmarks = nearmeService.getBookmarkedResources(request.getUserId());
            responseDTO.setData(bookmarks);
            responseDTO.setMessage("Bookmarked resources fetched successfully");
            httpStatusCode = HttpStatus.OK.value();
        } catch (Exception e) {
            responseDTO.setMessage("Failed to fetch bookmarks: " + e.getMessage());
            httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
    
    
    @PostMapping("/swapResourceSequence")
    public ResponseDTO<List<String>> swapResourceSequence(
            @RequestBody @Valid SwapResourceSequenceRequest swapResourceSequenceRequest,
            HttpServletResponse httpServletResponse) {

        logger.info("NearmeController - Inside swapResourceSequence method");

        ResponseDTO<List<String>> responseDTO = new ResponseDTO<>();
        int httpStatusCode;

        UserDTO userDTO = new UserDTO();

        if (Objects.nonNull(userDTO)) {

            responseDTO.setData(
                    nearmeService.swapResourceSequence(swapResourceSequenceRequest, userDTO)
            );
            responseDTO.setMessage("Resource sequence swapped successfully");
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    
    @PostMapping("/getNearmeByLiteral")
  	public ResponseDTO<List<Nearme>> getNearmeByLiteral( @RequestBody @Valid GetNearmeByLiteralRequest getNearmeByLiteralRequest,
  																						   HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getStateListForNearmeByCommunityId method");

  		ResponseDTO<List<Nearme>> responseDTO = new ResponseDTO <List<Nearme>> ();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO(); 

  		if(Objects.nonNull(userDTO)) {

  			responseDTO.setData(nearmeService.getNearmeByLiteral(getNearmeByLiteralRequest, userDTO));
  			responseDTO.setMessage(AppMessages.MSG_GET_NEARME_BY_COMMUNITY_ID);
  			httpStatusCode = HttpStatus.OK.value();

  		} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}

  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
    
    @PostMapping(value="/uploadFile", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.MULTIPART_FORM_DATA_VALUE } )
    public ResponseDTO<UploadFileResponse>uploadFile(//UploadFileRequest uploadFileRequest,
   			@RequestParam String communityId,
   			@RequestParam String country,
			@RequestParam String district,
			@RequestParam("geojsonfile") MultipartFile file,HttpServletResponse httpServletResponse)throws Exception{
 		 
 		logger.info("NearmeController - Inside Upload File method");
 		ResponseDTO<UploadFileResponse> responseDTO=new ResponseDTO<UploadFileResponse>();
 		
 		int httpStatusCode;

		
		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			
			responseDTO.setData(nearmeService.uploadFile(communityId, country,district,file,userDTO));
			responseDTO.setMessage("geoJson file uploaded successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	} 
 	 
 	 @PostMapping("downloadFile")
 	 public ResponseDTO<DownloadFileResponse>downloadFile(@RequestBody DownloadFileRequest downloadFileRequest,HttpServletResponse httpServletResponse)throws Exception
 	 {
 		logger.info("NearmeController - Inside Donwload File method");
 		ResponseDTO<DownloadFileResponse> responseDTO=new ResponseDTO<DownloadFileResponse>();
 		
        int httpStatusCode;

		
		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(nearmeService.downloadFile(downloadFileRequest,userDTO));
			responseDTO.setMessage("geojson file retrieved successfully ");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
 		 
 		  
 		 
 	 }
 	 
 	 @PostMapping("/getUploadDetails")
 	 public ResponseDTO<List<Province_GeoJson>> getUploadDetails(@RequestBody GetUploadDetailsRequest getUploadDetailsRequest,
 			 HttpServletResponse httpServletResponse) throws Exception {
 		 
 		logger.info("NearmeController - Inside GetList method");
 		
 		
 		ResponseDTO<List<Province_GeoJson>> responseDTO = new ResponseDTO<List<Province_GeoJson>>();
		int httpStatusCode;

		
		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(nearmeService.getUploadDetails(getUploadDetailsRequest, userDTO));
			responseDTO.setMessage("geojson file upload details retrieved successfully");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;

 	 }
 	 
     @PostMapping("/getNearmeListByServiceQuestionIdWithGlobalFilters")
   	public ResponseDTO<GetNearmeListByServiceQuestionIdResponse> getNearmeListByServiceQuestionIdWithGlobalFilters(
   										 @RequestBody @Valid GetNearmeListByServiceQuestionIdWithGlobalFiltersRequest getNearmeListByServiceQuestionIdWithGlobalFiltersRequest,
   										 HttpServletResponse httpServletResponse) {

   		logger.info("NearmeController - Inside getNearmeListByServiceQuestionIdWithGlobalFilters method");

   		ResponseDTO<GetNearmeListByServiceQuestionIdResponse> responseDTO = new ResponseDTO<GetNearmeListByServiceQuestionIdResponse>();
   		int httpStatusCode;

   		UserDTO userDTO = new UserDTO();

   		if(Objects.nonNull(userDTO)) {
   			responseDTO.setData(nearmeService.getNearmeListByServiceQuestionIdWithGlobalFilters(getNearmeListByServiceQuestionIdWithGlobalFiltersRequest,userDTO));
   			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
   			httpStatusCode = HttpStatus.OK.value();
   			} else {
   			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
   			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
   		}
   		httpServletResponse.setStatus(httpStatusCode);
   		responseDTO.setStatus(httpStatusCode);

   		return responseDTO;
   	}
     
     @PostMapping("/getNearmeWiseCasesCountWithGlobalFilters")
   	public ResponseDTO<List<GetNearmeWiseCasesCountResponse>> getNearmeWiseCasesCountWithGlobalFilters(
   										 @RequestBody @Valid GetNearmeWiseCasesCountWithGlobalFiltersRequest getNearmeWiseCasesCountWithGlobalFiltersRequest,
   										 HttpServletResponse httpServletResponse) {
    	 	
    	
   		logger.info("NearmeController - Inside getNearmeWiseCasesCountWithGlobalFilters method");

   		ResponseDTO<List<GetNearmeWiseCasesCountResponse>> responseDTO = new ResponseDTO<List<GetNearmeWiseCasesCountResponse>>();
   		int httpStatusCode;

   		UserDTO userDTO = new UserDTO();

   		if(Objects.nonNull(userDTO)) {
   			responseDTO.setData(nearmeService.getNearmeWiseCasesCountWithGlobalFilters(getNearmeWiseCasesCountWithGlobalFiltersRequest,userDTO));
   			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
   			httpStatusCode = HttpStatus.OK.value();
   			} else {
   			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
   			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
   		}
   		httpServletResponse.setStatus(httpStatusCode);
   		responseDTO.setStatus(httpStatusCode);
   		
		
   		return responseDTO;
   	}
     
     @PostMapping("/getUserLocationByServiceQuestionId")
    	public ResponseDTO<GetUserLocationByServiceQuestionIdResponse> getUserLocationByServiceQuestionId(
    										 @RequestBody @Valid GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest,
    										 HttpServletResponse httpServletResponse) {

    		logger.info("NearmeController - Inside getUserLocationByServiceQuestionId method");

    		ResponseDTO<GetUserLocationByServiceQuestionIdResponse> responseDTO = new ResponseDTO<GetUserLocationByServiceQuestionIdResponse>();
    		int httpStatusCode;

    		UserDTO userDTO = new UserDTO();

    		if(Objects.nonNull(userDTO)) {
    			responseDTO.setData(nearmeService.getUserLocationByServiceQuestionId(getUserLocationByServiceQuestionIdRequest,userDTO));
    			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
    			httpStatusCode = HttpStatus.OK.value();
    			} else {
    			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
    			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
    		}
    		httpServletResponse.setStatus(httpStatusCode);
    		responseDTO.setStatus(httpStatusCode);

    		return responseDTO;
    	}
     
     @PostMapping("/getCountOfServiceByNearmeIdWithGlobalFilters")
   	public ResponseDTO<CountOfServiceByNearmeIdResponse> getCountOfServiceByNearmeIdWithGlobalFilters(
   										 @RequestBody @Valid GetCountOfServiceByNearmeIdWithGlobalFiltersRequest getCountOfServiceByNearmeIdWithGlobalFiltersRequest,
   										 HttpServletResponse httpServletResponse) {

   		logger.info("NearmeController - Inside getCountOfServiceByNearmeId method");

   		ResponseDTO<CountOfServiceByNearmeIdResponse> responseDTO = new ResponseDTO<CountOfServiceByNearmeIdResponse>();
   		int httpStatusCode;

   		UserDTO userDTO = new UserDTO();

   		if(Objects.nonNull(userDTO)) {
   			responseDTO.setData(nearmeService.getCountOfServiceByNearmeIdWithGlobalFilters(getCountOfServiceByNearmeIdWithGlobalFiltersRequest,userDTO));
   			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
   			httpStatusCode = HttpStatus.OK.value();
   			} else {
   			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
   			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
   		}
   		httpServletResponse.setStatus(httpStatusCode);
   		responseDTO.setStatus(httpStatusCode);

   		return responseDTO;
   	}
     
     @PostMapping("/getUserLocationByServiceQuestionIdWithGlobalFilters")
 	public ResponseDTO<GetUserLocationByServiceQuestionIdResponse> getUserLocationByServiceQuestionIdWithGlobalFilters(
 										 @RequestBody @Valid GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest,
 										 HttpServletResponse httpServletResponse) {

 		logger.info("NearmeController - Inside getUserLocationByServiceQuestionId method");

 		ResponseDTO<GetUserLocationByServiceQuestionIdResponse> responseDTO = new ResponseDTO<GetUserLocationByServiceQuestionIdResponse>();
 		int httpStatusCode;

 		UserDTO userDTO = new UserDTO();

 		if(Objects.nonNull(userDTO)) {
 			responseDTO.setData(nearmeService.getUserLocationByServiceQuestionIdWithGlobalFilters(getUserLocationByServiceQuestionIdRequest,userDTO));
 			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
 			httpStatusCode = HttpStatus.OK.value();
 			} else {
 			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
 			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
 		}
 		httpServletResponse.setStatus(httpStatusCode);
 		responseDTO.setStatus(httpStatusCode);

 		return responseDTO;
 	}
     
     
     @PostMapping("/getCohortDetailsNearmeWise")
  	public ResponseDTO<List<NearmeWiseIndicatorWithKeyObservations>> getCohortDetailsNearmeWise(
  										 @RequestBody @Valid GetCohortDetailsNearmeWiseRequest getCohortDetailsNearmeWiseRequest,
  										 HttpServletResponse httpServletResponse) {

  		logger.info("NearmeController - Inside getCohortDetailsNearmeWise method");

  		ResponseDTO<List<NearmeWiseIndicatorWithKeyObservations>> responseDTO = new ResponseDTO<List<NearmeWiseIndicatorWithKeyObservations>>();
  		int httpStatusCode;

  		UserDTO userDTO = new UserDTO();

  		if(Objects.nonNull(userDTO)) {
  			responseDTO.setData(nearmeService.getCohortDetailsNearmeWise(getCohortDetailsNearmeWiseRequest,userDTO));
  			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
  			httpStatusCode = HttpStatus.OK.value();
  			} else {
  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
  		}
  		httpServletResponse.setStatus(httpStatusCode);
  		responseDTO.setStatus(httpStatusCode);

  		return responseDTO;
  	}
     
   
     @PostMapping("/getReportDataUNAIDS")
   	public ResponseDTO<GetReportDataUNAIDSResponse> getReportDataUNAIDS(
   										 @RequestBody @Valid GetReportDataUNAIDSRequest getReportDataUNAIDSRequest,
   										 HttpServletResponse httpServletResponse) {

   		logger.info("NearmeController - Inside getReportDataUNAIDSRequest method");

   		ResponseDTO<GetReportDataUNAIDSResponse> responseDTO = new ResponseDTO<GetReportDataUNAIDSResponse>();
   		int httpStatusCode;

   		UserDTO userDTO = new UserDTO();

   		if(Objects.nonNull(userDTO)) {
   			responseDTO.setData(nearmeService.getReportDataUNAIDS(getReportDataUNAIDSRequest,userDTO));
   			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
   			httpStatusCode = HttpStatus.OK.value();
   			} else {
   			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
   			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
   		}
   		httpServletResponse.setStatus(httpStatusCode);
   		responseDTO.setStatus(httpStatusCode);

   		return responseDTO;
   	}
     
     @PostMapping("/getDistrictLineList")
 	public ResponseDTO<List<BasicDBObject>> getDistrictLineList(
 										 @RequestBody @Valid GetUserLocationByServiceQuestionIdRequest getDistrictLineListRequest,
 										 HttpServletResponse httpServletResponse) {

 		logger.info("NearmeController - Inside getUserLocationByServiceQuestionId method");

 		ResponseDTO<List<BasicDBObject>> responseDTO = new ResponseDTO<List<BasicDBObject>>();
 		int httpStatusCode;

 		UserDTO userDTO = new UserDTO();

 		if(Objects.nonNull(userDTO)) {
 			responseDTO.setData(nearmeService.getDistrictLineList(getDistrictLineListRequest,userDTO));
 			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
 			httpStatusCode = HttpStatus.OK.value();
 			} else {
 			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
 			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
 		}
 		httpServletResponse.setStatus(httpStatusCode);
 		responseDTO.setStatus(httpStatusCode);

 		return responseDTO;
 	}
     
     
     @PostMapping("/getNearmeListByIndicator")
   	public ResponseDTO<GetNearmeListByServiceQuestionIdResponse> getNearmeListByIndicator(
   										 @RequestBody @Valid GetNearmeListByIndicatorRequest getNearmeListByIndicatorRequest,
   										 HttpServletResponse httpServletResponse) {

   		logger.info("NearmeController - Inside getNearmeListByIndicator method");

   		ResponseDTO<GetNearmeListByServiceQuestionIdResponse> responseDTO = new ResponseDTO<GetNearmeListByServiceQuestionIdResponse>();
   		int httpStatusCode;

   		UserDTO userDTO = new UserDTO();

   		if(Objects.nonNull(userDTO)) {
   			responseDTO.setData(nearmeService.getNearmeListByIndicator(getNearmeListByIndicatorRequest,userDTO));
   			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
   			httpStatusCode = HttpStatus.OK.value();
   			} else {
   			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
   			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
   		}
   		httpServletResponse.setStatus(httpStatusCode);
   		responseDTO.setStatus(httpStatusCode);

   		return responseDTO;
   	}
     
     @PostMapping("/getNearmeWiseCasesCountforIndicators")
    	public ResponseDTO<List<GetNearmeWiseCasesCountResponse>> getNearmeWiseCasesCountforIndicators(
    										 @RequestBody @Valid GetNearmeWiseIndicatorCasesCountRequest getNearmeWiseCasesCountWithGlobalFiltersRequest,
    										 HttpServletResponse httpServletResponse) {
     	 	
     	
    		logger.info("NearmeController - Inside getNearmeWiseCasesCountforIndicators method");

    		ResponseDTO<List<GetNearmeWiseCasesCountResponse>> responseDTO = new ResponseDTO<List<GetNearmeWiseCasesCountResponse>>();
    		int httpStatusCode;

    		UserDTO userDTO = new UserDTO();

    		if(Objects.nonNull(userDTO)) {
    			responseDTO.setData(nearmeService.getNearmeWiseCasesCountforIndicators(getNearmeWiseCasesCountWithGlobalFiltersRequest,userDTO));
    			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
    			httpStatusCode = HttpStatus.OK.value();
    			} else {
    			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
    			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
    		}
    		httpServletResponse.setStatus(httpStatusCode);
    		responseDTO.setStatus(httpStatusCode);
    		
 		
    		return responseDTO;
    	}
     
     
     @PostMapping("/DistrictLineListExcelGeneration")
 	public ResponseDTO<FacilityExcelGenerationResponse> districtExcelGeneraltion(@RequestBody FacilityExcelGenerationRequest facilityExcelGenerationRequest,HttpServletRequest request,
 			HttpServletResponse httpServletResponse) {

 		logger.info("NearmeController - Inside districtExcelGeneraltion method");

 		ResponseDTO<FacilityExcelGenerationResponse> responseDTO = new ResponseDTO();
 		int httpStatusCode;

 		UserDTO userDTO = new UserDTO();

 		if (Objects.nonNull(userDTO)) {

 			String contextPath=request.getSession().getServletContext().getRealPath("/");
 			responseDTO.setData(nearmeService.districtExcelGeneraltion(facilityExcelGenerationRequest, userDTO));
 			responseDTO.setMessage(DashboardMessages.REPORT_GENERATION_SUCCESS);
 			httpStatusCode = HttpStatus.OK.value();
  
 		} else {
 			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
 			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
 		}

 		httpServletResponse.setStatus(httpStatusCode);
 		responseDTO.setStatus(httpStatusCode);

 		return responseDTO;
 	}

	@PostMapping("/searchNearme")
	public ResponseDTO<List<SearchNearmeResponse>> searchNearme(
			@RequestBody @Valid SearchNearmeRequest searchNearmeRequest, HttpServletResponse httpServletResponse) {

		logger.info("NearmeController - Inside searchNearme method");

		ResponseDTO<List<SearchNearmeResponse>> responseDTO = new ResponseDTO<List<SearchNearmeResponse>>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(nearmeService.searchNearme(searchNearmeRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_NEARME_BY_NAME);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	

	@PostMapping("/getRegionList")
	public ResponseDTO<List<String>> getRegionList(@RequestBody @Valid SearchNearmeRequest searchNearmeRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("NearmeController - Inside searchNearme method");

		ResponseDTO<List<String>> responseDTO = new ResponseDTO<List<String>>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(nearmeService.getRegionList(searchNearmeRequest, userDTO));
			responseDTO.setMessage("Region List fetched");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	

	
	@PostMapping("/getWeatherDetails")
	public ResponseDTO<WeatherResponse> getWeatgetWeatherDetails(@RequestBody @Valid WeatherRequest weatherRequest,
	                                               HttpServletResponse httpServletResponse) {

	    logger.info("WeatherController - Inside getWeather method");

	    ResponseDTO<WeatherResponse> responseDTO = new ResponseDTO<>();
	    int httpStatusCode;

	    try {
	        WeatherResponse weatherData = nearmeService.getWeatgetWeatherDetails(weatherRequest);
	        responseDTO.setData(weatherData);
	        responseDTO.setMessage("Weather data fetched successfully");
	        httpStatusCode = HttpStatus.OK.value();
	    } catch (Exception e) {
	        logger.error("Error fetching weather data", e);
	        responseDTO.setMessage("Failed to fetch weather data");
	        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
	    }

	    httpServletResponse.setStatus(httpStatusCode);
	    responseDTO.setStatus(httpStatusCode);

	    return responseDTO;
	}



    // ─────────────────────────────────────────────────────────────────────────
    // ADD BUTTON
    // BRD: Admin can add unlimited buttons, select type, configure label & action
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/addResourceButton")
    public ResponseDTO<String> addResourceButton(
            @RequestBody AddResourceButtonRequest request,
            HttpServletResponse httpServletResponse) {

        logger.info("NearMeController - addResourceButton resourceId: {}", request.getResourceId());

        UserDTO userDTO = new UserDTO();
        ResponseDTO<String> responseDTO = new ResponseDTO<String>();
        int httpStatusCode;

        try {
            if (Objects.nonNull(userDTO)) {
                responseDTO.setData(nearmeService.addResourceButton(request, userDTO));
                responseDTO.setMessage("Button added successfully");
                httpStatusCode = HttpStatus.OK.value();
            } else {
                httpStatusCode = HttpStatus.UNAUTHORIZED.value();
                responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
            }
        } catch (IllegalArgumentException e) {
            logger.error("Validation error - addResourceButton: {}", e.getMessage());
            httpStatusCode = HttpStatus.BAD_REQUEST.value();
            responseDTO.setMessage(e.getMessage());
        } catch (RuntimeException e) {
            logger.error("Not found - addResourceButton: {}", e.getMessage());
            httpStatusCode = HttpStatus.NOT_FOUND.value();
            responseDTO.setMessage(e.getMessage());
        } catch (Exception e) {
            logger.error("Error - addResourceButton: {}", e.getMessage(), e);
            httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
            responseDTO.setMessage("Failed to add button: " + e.getMessage());
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);
        return responseDTO;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UPDATE BUTTON
    // BRD: Admin can edit existing buttons (label, type, destination, etc.)
    // ─────────────────────────────────────────────────────────────────────────

    @PutMapping("/updateResourceButton")
    public ResponseDTO<String> updateResourceButton(
            @RequestBody UpdateResourceButtonRequest request,
            HttpServletResponse httpServletResponse) {

        logger.info("NearMeController - updateResourceButton buttonId: {}", request.getButtonId());

        UserDTO userDTO = new UserDTO();
        ResponseDTO<String> responseDTO = new ResponseDTO<String>();
        int httpStatusCode;

        try {
            if (Objects.nonNull(userDTO)) {
                responseDTO.setData(nearmeService.updateResourceButton(request, userDTO));
                responseDTO.setMessage("Button updated successfully");
                httpStatusCode = HttpStatus.OK.value();
            } else {
                httpStatusCode = HttpStatus.UNAUTHORIZED.value();
                responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
            }
        } catch (IllegalArgumentException e) {
            logger.error("Validation error - updateResourceButton: {}", e.getMessage());
            httpStatusCode = HttpStatus.BAD_REQUEST.value();
            responseDTO.setMessage(e.getMessage());
        } catch (RuntimeException e) {
            logger.error("Not found - updateResourceButton: {}", e.getMessage());
            httpStatusCode = HttpStatus.NOT_FOUND.value();
            responseDTO.setMessage(e.getMessage());
        } catch (Exception e) {
            logger.error("Error - updateResourceButton: {}", e.getMessage(), e);
            httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
            responseDTO.setMessage("Failed to update button: " + e.getMessage());
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);
        return responseDTO;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE BUTTON
    // BRD: Admin can delete buttons
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/deleteResourceButton")
    public ResponseDTO<String> deleteResourceButton(
            @RequestBody DeleteResourceButtonRequest request,
            HttpServletResponse httpServletResponse) {

        logger.info("NearMeController - deleteResourceButton buttonId: {}", request.getButtonId());

        UserDTO userDTO = new UserDTO();
        ResponseDTO<String> responseDTO = new ResponseDTO<String>();
        int httpStatusCode;

        try {
            if (Objects.nonNull(userDTO)) {
                responseDTO.setData(nearmeService.deleteResourceButton(request, userDTO));
                responseDTO.setMessage("Button deleted successfully");
                httpStatusCode = HttpStatus.OK.value();
            } else {
                httpStatusCode = HttpStatus.UNAUTHORIZED.value();
                responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
            }
        } catch (IllegalArgumentException e) {
            logger.error("Validation error - deleteResourceButton: {}", e.getMessage());
            httpStatusCode = HttpStatus.BAD_REQUEST.value();
            responseDTO.setMessage(e.getMessage());
        } catch (RuntimeException e) {
            logger.error("Not found - deleteResourceButton: {}", e.getMessage());
            httpStatusCode = HttpStatus.NOT_FOUND.value();
            responseDTO.setMessage(e.getMessage());
        } catch (Exception e) {
            logger.error("Error - deleteResourceButton: {}", e.getMessage(), e);
            httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
            responseDTO.setMessage("Failed to delete button: " + e.getMessage());
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);
        return responseDTO;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // REORDER BUTTONS
    // BRD: Admin can reorder buttons (sort order / drag)
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/reorderResourceButtons")
    public ResponseDTO<String> reorderResourceButtons(
            @RequestBody ReorderResourceButtonRequest request,
            HttpServletResponse httpServletResponse) {

        logger.info("NearMeController - reorderResourceButtons resourceId: {}", request.getResourceId());

        UserDTO userDTO = new UserDTO();
        ResponseDTO<String> responseDTO = new ResponseDTO<String>();
        int httpStatusCode;

        try {
            if (Objects.nonNull(userDTO)) {
                responseDTO.setData(nearmeService.reorderResourceButtons(request, userDTO));
                responseDTO.setMessage("Buttons reordered successfully");
                httpStatusCode = HttpStatus.OK.value();
            } else {
                httpStatusCode = HttpStatus.UNAUTHORIZED.value();
                responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
            }
        } catch (IllegalArgumentException e) {
            logger.error("Validation error - reorderResourceButtons: {}", e.getMessage());
            httpStatusCode = HttpStatus.BAD_REQUEST.value();
            responseDTO.setMessage(e.getMessage());
        } catch (RuntimeException e) {
            logger.error("Not found - reorderResourceButtons: {}", e.getMessage());
            httpStatusCode = HttpStatus.NOT_FOUND.value();
            responseDTO.setMessage(e.getMessage());
        } catch (Exception e) {
            logger.error("Error - reorderResourceButtons: {}", e.getMessage(), e);
            httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
            responseDTO.setMessage("Failed to reorder buttons: " + e.getMessage());
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);
        return responseDTO;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TOGGLE BUTTON STATUS
    // BRD: Admin can enable/disable buttons. Inactive = hidden from frontend.
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/toggleResourceButton")
    public ResponseDTO<String> toggleResourceButton(
            @RequestBody ToggleResourceButtonRequest request,
            HttpServletResponse httpServletResponse) {

        logger.info("NearMeController - toggleResourceButton buttonId: {} isActive: {}",
                request.getButtonId(), request.getIsActive());

        UserDTO userDTO = new UserDTO();
        ResponseDTO<String> responseDTO = new ResponseDTO<String>();
        int httpStatusCode;

        try {
            if (Objects.nonNull(userDTO)) {
                responseDTO.setData(nearmeService.toggleResourceButton(request, userDTO));
                responseDTO.setMessage("Button status updated successfully");
                httpStatusCode = HttpStatus.OK.value();
            } else {
                httpStatusCode = HttpStatus.UNAUTHORIZED.value();
                responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
            }
        } catch (IllegalArgumentException e) {
            logger.error("Validation error - toggleResourceButton: {}", e.getMessage());
            httpStatusCode = HttpStatus.BAD_REQUEST.value();
            responseDTO.setMessage(e.getMessage());
        } catch (RuntimeException e) {
            logger.error("Not found - toggleResourceButton: {}", e.getMessage());
            httpStatusCode = HttpStatus.NOT_FOUND.value();
            responseDTO.setMessage(e.getMessage());
        } catch (Exception e) {
            logger.error("Error - toggleResourceButton: {}", e.getMessage(), e);
            httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
            responseDTO.setMessage("Failed to toggle button: " + e.getMessage());
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);
        return responseDTO;
    }


}
