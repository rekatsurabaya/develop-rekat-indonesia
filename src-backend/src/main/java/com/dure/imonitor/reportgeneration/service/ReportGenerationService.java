package com.dure.imonitor.reportgeneration.service;

import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.reportgeneration.request.DownloadExcelReportForCasesRequest;
import com.dure.imonitor.reportgeneration.request.DownloadResolutionProtocolExcelRequest;
import com.dure.imonitor.reportgeneration.response.DownloadExcelReportForCasesResponse;
import com.dure.imonitor.reportgeneration.response.DownloadResolutionProtocolExcelResponse;
import com.dure.imonitor.reportgeneration.response.UploadResolutionProtocolExcelResponse;
import com.dure.imonitor.user.dto.UserDTO;

public interface ReportGenerationService {
	DownloadExcelReportForCasesResponse downloadExcelReportForCasesWithComments(
			DownloadExcelReportForCasesRequest downloadExcelReportForCasesRequest, UserDTO userDTO);

	DownloadExcelReportForCasesResponse downloadExcelReportForCasesWithoutComments(
			DownloadExcelReportForCasesRequest downloadExcelReportForCasesRequest, UserDTO userDTO);

	UploadResolutionProtocolExcelResponse uploadResolutionProtocolExcel(
			MultipartFile file,String communityId, UserDTO userDTO);

	DownloadResolutionProtocolExcelResponse downloadResolutionProtocolExcel(
			DownloadResolutionProtocolExcelRequest downloadResolutionProtocolExcelRequest, UserDTO userDTO);

	DownloadResolutionProtocolExcelResponse excelForUserSurvey(DownloadExcelReportForCasesRequest downloadSurveyExcel);

	String generateExcelForUserSurveyManual();
}
