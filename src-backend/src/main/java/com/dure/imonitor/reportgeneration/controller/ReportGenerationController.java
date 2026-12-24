package com.dure.imonitor.reportgeneration.controller;

import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.reportgeneration.request.DownloadExcelReportForCasesRequest;
import com.dure.imonitor.reportgeneration.request.DownloadResolutionProtocolExcelRequest;
import com.dure.imonitor.reportgeneration.response.DownloadExcelReportForCasesResponse;
import com.dure.imonitor.reportgeneration.response.DownloadResolutionProtocolExcelResponse;
import com.dure.imonitor.reportgeneration.response.UploadResolutionProtocolExcelResponse;
import com.dure.imonitor.reportgeneration.service.ReportGenerationService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/v1.0/reportGeneration")
public class ReportGenerationController {
	
	private static final Logger logger = LogManager.getLogger(ReportGenerationController.class);
	
	@Autowired
	ReportGenerationService reportGenerationService;
	
	@PostMapping("/downloadExcelReportForCasesWithComments")
	public ResponseDTO<DownloadExcelReportForCasesResponse> downloadExcelReportForCasesWithComments(
			@RequestBody DownloadExcelReportForCasesRequest downloadExcelReportForCasesRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ReportGenerationController - Inside downloadExcelReportForCasesWithComments method");

		UserDTO userDTO = new UserDTO();

		ResponseDTO<DownloadExcelReportForCasesResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(reportGenerationService.downloadExcelReportForCasesWithComments(downloadExcelReportForCasesRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_REPORTS_DOWNLOAD);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/downloadExcelReportForCasesWithoutComments")
	public ResponseDTO<DownloadExcelReportForCasesResponse> downloadExcelReportForCasesWithoutComments(
			@RequestBody DownloadExcelReportForCasesRequest downloadExcelReportForCasesRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ReportGenerationController - Inside downloadExcelReportForCasesWithoutComments method");

		UserDTO userDTO = new UserDTO();

		ResponseDTO<DownloadExcelReportForCasesResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(reportGenerationService.downloadExcelReportForCasesWithoutComments(downloadExcelReportForCasesRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_REPORTS_DOWNLOAD);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	
	@PostMapping(value="/uploadResolutionProtocolExcel", consumes = {"multipart/form-data"})
	public ResponseDTO<UploadResolutionProtocolExcelResponse> uploadResolutionProtocolExcel(
																	@RequestParam MultipartFile file,
																	@RequestParam String communityId,
																	HttpServletResponse httpServletResponse) throws Exception {

		logger.info("ReportGenerationController - Inside uploadResolutionProtocolExcel method");

		UserDTO userDTO = new UserDTO();

		ResponseDTO<UploadResolutionProtocolExcelResponse> responseDTO = new ResponseDTO<UploadResolutionProtocolExcelResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(reportGenerationService.uploadResolutionProtocolExcel(file,communityId, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_FILE_UPLOAD);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/downloadResolutionProtocolExcel")
	public ResponseDTO<DownloadResolutionProtocolExcelResponse> downloadResolutionProtocolExcelResponse(
			@RequestBody DownloadResolutionProtocolExcelRequest downloadResolutionProtocolExcelRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ReportGenerationController - Inside downloadExcelReportForCasesWithoutComments method");

		UserDTO userDTO = new UserDTO();

		ResponseDTO<DownloadResolutionProtocolExcelResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(reportGenerationService.downloadResolutionProtocolExcel(downloadResolutionProtocolExcelRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_RETRIEVE_FILE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	
	// Excel generate
	@PostMapping("/excelForUserSurvey")
	public ResponseDTO<DownloadResolutionProtocolExcelResponse> excelForUserSurvey(@RequestBody DownloadExcelReportForCasesRequest downloadSurveyExcel,
			HttpServletResponse httpServletResponse) {

		logger.info("ReportGenerationController - Inside excelForUserSurvey method");

		UserDTO userDTO = new UserDTO();

		ResponseDTO<DownloadResolutionProtocolExcelResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(reportGenerationService.excelForUserSurvey(downloadSurveyExcel));
			responseDTO.setMessage(DashboardMessages.MSG_RETRIEVE_FILE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@GetMapping("/manualSurveyExcelGeneration")
	public ResponseDTO<String> generateExcelForUserSurveyManual(HttpServletResponse httpServletResponse) {

		logger.info("ReportGenerationController - Inside generateExcelForUserSurveyManual method");

		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(reportGenerationService.generateExcelForUserSurveyManual());
			responseDTO.setMessage(DashboardMessages.MSG_RETRIEVE_FILE);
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




	
	
	
	
	


