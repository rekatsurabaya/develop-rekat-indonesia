package com.dure.imonitor.reportgeneration.service.impl;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TimeZone;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.community.model.AutomatedRemainder;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.repos.AutomatedRemainderRepository;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.core.config.FileToByteArray;
import com.dure.imonitor.core.config.PermissionConfig;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.reportgeneration.request.DownloadExcelReportForCasesRequest;
import com.dure.imonitor.reportgeneration.request.DownloadResolutionProtocolExcelRequest;
import com.dure.imonitor.reportgeneration.response.DownloadExcelReportForCasesResponse;
import com.dure.imonitor.reportgeneration.response.DownloadResolutionProtocolExcelResponse;
import com.dure.imonitor.reportgeneration.response.UploadResolutionProtocolExcelResponse;
import com.dure.imonitor.reportgeneration.service.ReportGenerationService;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.repos.UserRepository;


@Service
public class ReportGenerationServiceImpl implements ReportGenerationService{
	
	private static final Logger logger = LogManager.getLogger(ReportGenerationService.class);

	@Value("${dure.case.comments.excel.path}")
	private String commentsExcelPath;
	
	@Value("${dure.case.without.comments.excel.path}")
	private String withoutCommentsExcelPath;
	
	@Value("${dure.resolution.protocol.upload.excel.path}")
	private String resolutionProtocolUploadExelPath;
	
	@Autowired
	CommunityRepository communityRepository;
	
	@Autowired
	UserRepository userRepository;
	
	@Autowired
	CaseSetServiceRepository caseSetServiceRepository;
	
	@Autowired
	private FileToByteArray fileToByteArray;
	
	@Autowired
	private AutomatedRemainderRepository automatedRemainderRepository;
	@Autowired
	CaseSetSurveyRepository caseSetSurveyRepository;
	
	@Autowired
	MongoTemplate mongoTemplate;
	
	@Value("${dure.user.survey.excel.path:null}")
	private String surveyExcelPath;
	
	
	@Value("${dure.isScheduled:true}")
	private boolean isScheduled;
	
	
	@Override
	public DownloadExcelReportForCasesResponse downloadExcelReportForCasesWithComments(
			DownloadExcelReportForCasesRequest downloadExcelReportForCasesRequest, UserDTO userDTO) {
		logger.info("ReportGenerationServiceImpl - Inside downloadExcelReportForCases method");
		try {
			Long l1 = System.currentTimeMillis();
			
			List<CaseSetForService> caseSetForService = caseSetServiceRepository.findByCommunityIdAndIsActiveTrue(downloadExcelReportForCasesRequest.getCommunityId());
			
			List<CaseSetForService> caseSetForServiceForOpenCases = caseSetServiceRepository.findByCommunityIdAndCaseStatus_StatusAndIsActiveTrueOrderById(downloadExcelReportForCasesRequest.getCommunityId(),"Open");
			
			List<CaseSetForService> caseSetForServiceForResolvedCases = caseSetServiceRepository.findByCommunityIdAndCaseStatus_StatusAndIsActiveTrueOrderById(downloadExcelReportForCasesRequest.getCommunityId(),"Resolved");
			
			List<User> userList = userRepository.findByCommunityIdAndRoleTypeOrderById(downloadExcelReportForCasesRequest.getCommunityId(),Constants.APPLICANT_ROLE);
			
			Community community = communityRepository.findById(downloadExcelReportForCasesRequest.getCommunityId()).get();
			
			if(Objects.nonNull(caseSetForService) && Objects.nonNull(community))
			{
				Integer countOfFixedCases = 0;
		        Integer countOfOpenCases = 0;
		        Integer countOfResolvedCases = 0;
		        Integer countOfUnresolvedCases = 0;
		        Integer countOfRejectedCases = 0;
		        
		        File file = new File("");
		        
		        SimpleDateFormat ft = new SimpleDateFormat ("yyyy-MM-dd HH:mm:ss aa");
		        
        		ft.setTimeZone(TimeZone.getTimeZone("GMT"));
		        
		        String outputExcelFilePath = commentsExcelPath.concat(File.separator).concat("case_")+l1+".xlsx";
				
				XSSFWorkbook workbook = new XSSFWorkbook();
				 
				XSSFSheet communityProfileSheet = workbook.createSheet("Community Profile"); 
				
				XSSFSheet openCasesSheet = workbook.createSheet("Open Cases"); 
				
				XSSFSheet resolvedCasesSheet = workbook.createSheet("Resolved Cases"); 
				
				XSSFSheet applicantSheet = workbook.createSheet("Applicant List");
				
				
				Object[] communityName = {"Community Name",community.getName()};
				Object[] communityEmail = {"Registered Community Email",community.getEmail()};
		        
		        Map<String, Object[]> communityProfileData = new LinkedHashMap<String, Object[]>(); 
		        
		        communityProfileData.put("1", communityName);
		        communityProfileData.put("2", communityEmail);
		        
		        Object[] summaryByStatus = {"Summary By Status"};
		        
		        communityProfileData.put("3", summaryByStatus);
		        
		        for (CaseSetForService aCaseSetForService : caseSetForService) {
		        	if("Validated".equalsIgnoreCase(aCaseSetForService.getCaseStatus().getStatus()))
		        		countOfFixedCases++;
		        	if("Open".equalsIgnoreCase(aCaseSetForService.getCaseStatus().getStatus()))
		        		countOfOpenCases++;
		        	if("Resolved".equalsIgnoreCase(aCaseSetForService.getCaseStatus().getStatus()))
		        		countOfResolvedCases++;
		        	if("Declined".equalsIgnoreCase(aCaseSetForService.getCaseStatus().getStatus()))
		        		countOfRejectedCases++;
		        	if("Unable to resolve".equalsIgnoreCase(aCaseSetForService.getCaseStatus().getStatus()))
		        		countOfUnresolvedCases++;
		        }
		        
		        Object[] numberOfFixedCases = {"Validated",countOfFixedCases};
			    Object[] numberOfOpenCases = {"Open",countOfOpenCases};
				Object[] numberOfResolvedCases = {"Resolved",countOfResolvedCases};
				Object[] numberOfRejectedCases = {"Declined",countOfRejectedCases};
				Object[] numberOfUnresolvedCases = {"Unable to resolve",countOfUnresolvedCases};
		        
				communityProfileData.put("4", numberOfFixedCases);
				communityProfileData.put("5", numberOfOpenCases);
				communityProfileData.put("6", numberOfResolvedCases);
				communityProfileData.put("7", numberOfRejectedCases);
				communityProfileData.put("8", numberOfUnresolvedCases);
		        
		        Set<String> keyset = communityProfileData.keySet(); 
		        int rownum = 0;
		        communityProfileSheet.setDefaultColumnWidth(25);
		        for (String key : keyset) { 
		            Row row = communityProfileSheet.createRow(rownum++); 
		            Object[] objArr = communityProfileData.get(key); 
		            int cellnum = 0; 
		            for (Object obj : objArr) { 
		                org.apache.poi.ss.usermodel.Cell cell =  row.createCell(cellnum++);
		                if (obj instanceof String string) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(string); 
		                else if (obj instanceof Integer integer) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(integer);
		               }
		            if(rownum==1 || rownum==3)
		            	communityProfileSheet.createRow(rownum++);
		        }
		           
		        // Open Cases Sheet
		        
		        Object[]  columnNames= {"Sr.No","Case ID","Community Preference Name","Community Preference Type","Status","Raised On","Raised At","Raised By","Ageing","Callback Y/N","Callback Number","Posted By","Comments"};
				
		        Map<String, Object[]> openCasesData = new LinkedHashMap<String, Object[]>(); 
		        openCasesData.put("1", columnNames);
		        String address= "";
		        Integer countOpenCases = 2;
		        
		        for(int i=0;i<caseSetForServiceForOpenCases.size();i++)
		        {
		        	Object	getData[] = {i+1,
		        			String.valueOf(caseSetForServiceForOpenCases.get(i).getId()),
		        			community.getName(),community.getCommunityType(),
		        			"Open",
		        			caseSetForServiceForOpenCases.get(i).getCreatedDate() != null ? ft.format(caseSetForServiceForOpenCases.get(i).getCreatedDate()) : "",
		        			caseSetForServiceForOpenCases.get(i).getUserDetails().getLocation() != null ? (caseSetForServiceForOpenCases.get(i).getUserDetails().getLocation().getCoordinates() != null && caseSetForServiceForOpenCases.get(i).getUserDetails().getLocation().getCoordinates().size()>0 ? (caseSetForServiceForOpenCases.get(i).getUserDetails().getLocation().getCoordinates().get(0) != null ? (userRepository.findById(caseSetForServiceForOpenCases.get(i).getUserId()).get().getLocationDetails() != null ? userRepository.findById(caseSetForServiceForOpenCases.get(i).getUserId()).get().getLocationDetails().getFormattedAddress() : ""):"") :""):"", 
		        			caseSetForServiceForOpenCases.get(i).getUserId() != null ? userRepository.findById(caseSetForServiceForOpenCases.get(i).getUserId()).get().getUserName() : "",
		        			caseSetForServiceForOpenCases.get(i).getCreatedDate() != null ? ageCalculate(ft.format(caseSetForServiceForOpenCases.get(i).getCreatedDate())) : "",
		        			"Y","","Administator",
		        			(caseSetForServiceForOpenCases.get(i).getCaseStatus() != null && caseSetForServiceForOpenCases.get(i).getCaseStatus().getCaseStatusResponse() !=null) ? caseSetForServiceForOpenCases.get(i).getCaseStatus().getCaseStatusResponse().getComments() : ""};
		        	openCasesData.put(countOpenCases.toString(),(Object[]) getData);
			        countOpenCases++;	
		        }
		        
		        Set<String> keysetOpenCases = openCasesData.keySet(); 
		        int rownumOpenCases = 0; 
		        openCasesSheet.setDefaultColumnWidth(15);
		        for (String key : keysetOpenCases) { 
		            Row row = openCasesSheet.createRow(rownumOpenCases++); 
		            Object[] objArr = openCasesData.get(key); 
		            int cellnum = 0; 
		            for (Object obj : objArr) { 
		                org.apache.poi.ss.usermodel.Cell cell =  row.createCell(cellnum++); 
		                if (obj instanceof String string) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(string); 
		                else if (obj instanceof Integer integer) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(integer); 
		                else if (obj instanceof Long long1) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(long1); 
		             } 
		        }
		        
		     // Resolved Cases Sheet 
		        
		        Object[]  columnNamesForResolveCase= {"Sr.No","Case ID","Community Preference Name","Community Preference Type","Status","Raised On","Raised At","Raised By","Ageing","Callback Y/N","Callback Number","Posted By","Comments"};
				
		        Map<String, Object[]> resolveCasesData = new LinkedHashMap<String, Object[]>(); 
		        resolveCasesData.put("1", columnNamesForResolveCase);
		        
		        Integer countResolveCases = 2;
		        
		        for(int i=0;i<caseSetForServiceForResolvedCases.size();i++)
		        {
		        	
		        	Object	getData[] = {i+1,
		        			String.valueOf(caseSetForServiceForResolvedCases.get(i).getId()),
		        			community.getName(),community.getCommunityType(),
		        			"Resolved",
		        			caseSetForServiceForResolvedCases.get(i).getCreatedDate() != null ? ft.format(caseSetForServiceForResolvedCases.get(i).getCreatedDate()) : "",
		        			caseSetForServiceForResolvedCases.get(i).getUserDetails().getLocation() != null ? (caseSetForServiceForResolvedCases.get(i).getUserDetails().getLocation().getCoordinates() != null && caseSetForServiceForResolvedCases.get(i).getUserDetails().getLocation().getCoordinates().size()>0 ? (caseSetForServiceForResolvedCases.get(i).getUserDetails().getLocation().getCoordinates().get(0) != null ? (userRepository.findById(caseSetForServiceForResolvedCases.get(i).getUserId()).get().getLocationDetails() != null ? userRepository.findById(caseSetForServiceForResolvedCases.get(i).getUserId()).get().getLocationDetails().getFormattedAddress() : ""):"") :""):"",
		        			caseSetForServiceForResolvedCases.get(i).getUserId() != null ? userRepository.findById(caseSetForServiceForResolvedCases.get(i).getUserId()).get().getUserName() : "",
		        			caseSetForServiceForResolvedCases.get(i).getCreatedDate() != null ? ageCalculate(ft.format(caseSetForServiceForResolvedCases.get(i).getCreatedDate())) : "",
		        		    "Y","","Administator",
		        		    (caseSetForServiceForResolvedCases.get(i).getCaseStatus() != null && caseSetForServiceForResolvedCases.get(i).getCaseStatus().getCaseStatusResponse() !=null)  ? caseSetForServiceForResolvedCases.get(i).getCaseStatus().getCaseStatusResponse().getComments() : ""};
		        	resolveCasesData.put(countResolveCases.toString(),(Object[]) getData);
		        	countResolveCases++;	
		        }
		        
		        
		        Set<String> keysetResolvedCases = resolveCasesData.keySet(); 
		        int rownumResolvedCases = 0;
		        resolvedCasesSheet.setDefaultColumnWidth(15);
		        for (String key : keysetResolvedCases) { 
		            Row row = resolvedCasesSheet.createRow(rownumResolvedCases++); 
		            Object[] objArr = resolveCasesData.get(key); 
		            int cellnum = 0; 
		            for (Object obj : objArr) { 
		                org.apache.poi.ss.usermodel.Cell cell =  row.createCell(cellnum++); 
		                if (obj instanceof String string) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(string); 
		                else if (obj instanceof Integer integer) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(integer);
		                else if (obj instanceof Long long1) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(long1); 
		             } 
		        }
		        
		     // Applicant List Sheet 
		        
		        Object[]  columnNamesForApplicantNames= {"Sr.No","Applicant ID","Name","Email","Phone","Country","State","District","Created On"};
				
		        Map<String, Object[]> applicantData = new LinkedHashMap<String, Object[]>(); 
		        applicantData.put("1", columnNamesForApplicantNames);
		        
		        Integer countApplicantData = 2;
		        
		        for(int i=0;i<userList.size();i++)
		        {
		        		Object	getData[] = {i+1,userList.get(i).getId(),userList.get(i).getUserName(),"",
		        				userList.get(i).getProfile() !=null ? userList.get(i).getProfile().getPhoneNumber() : "",
		        				userList.get(i).getLocationDetails() != null ? userList.get(i).getLocationDetails().getCountry() : "",
		        				userList.get(i).getLocationDetails() != null ? userList.get(i).getLocationDetails().getProvince() : "",
		        				userList.get(i).getLocationDetails() != null ? userList.get(i).getLocationDetails().getDistrict() : "",
		        				userList.get(i).getCreatedDate() != null ? ft.format(userList.get(i).getCreatedDate()) : ""};
		        		applicantData.put(countApplicantData.toString(),(Object[]) getData);
		        		countApplicantData++;	
		        }
		        
		        
		        Set<String> keysetApplicantCases = applicantData.keySet(); 
		        int rownumApplicantData = 0;
		        applicantSheet.setDefaultColumnWidth(15);
		        for (String key : keysetApplicantCases) { 
		            Row row = applicantSheet.createRow(rownumApplicantData++); 
		            Object[] objArr = applicantData.get(key); 
		            int cellnum = 0; 
		            for (Object obj : objArr) { 
		                org.apache.poi.ss.usermodel.Cell cell =  row.createCell(cellnum++); 
		                if (obj instanceof String string) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(string); 
		                else if (obj instanceof Integer integer) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(integer); 
		                else if (obj instanceof Long long1) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(long1);
		             } 
		        }
		        
		        try (FileOutputStream out = new FileOutputStream(outputExcelFilePath)) { 
		            workbook.write(out); 
		            file = new File(outputExcelFilePath);
					file.getParentFile().mkdir();
					logger.info(file);
		            new PermissionConfig(file.getPath());
		        } 
		        catch (Exception e) { 
		            e.printStackTrace(); 
		        } 
		        
		        DownloadExcelReportForCasesResponse downloadExcelReportForCasesResponse = new DownloadExcelReportForCasesResponse();
				downloadExcelReportForCasesResponse.setPath(outputExcelFilePath);
				downloadExcelReportForCasesResponse.setFileData(outputExcelFilePath != null ? fileToByteArray.encoder(outputExcelFilePath) : null);
				return downloadExcelReportForCasesResponse;
            }
        	
        	throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public DownloadExcelReportForCasesResponse downloadExcelReportForCasesWithoutComments(
			DownloadExcelReportForCasesRequest downloadExcelReportForCasesRequest, UserDTO userDTO) {
		logger.info("ReportGenerationServiceImpl - Inside downloadExcelReportForCases method");
		try {
			byte[] fileData = new byte[100];
			
			Long l1 = System.currentTimeMillis();
			
			List<CaseSetForService> caseSetForService = caseSetServiceRepository.findByCommunityIdAndIsActiveTrue(downloadExcelReportForCasesRequest.getCommunityId());
			
			List<CaseSetForService> caseSetForServiceForOpenCases = caseSetServiceRepository.findByCommunityIdAndCaseStatus_StatusAndIsActiveTrueOrderById(downloadExcelReportForCasesRequest.getCommunityId(),"Open");
			
			List<CaseSetForService> caseSetForServiceForResolvedCases = caseSetServiceRepository.findByCommunityIdAndCaseStatus_StatusAndIsActiveTrueOrderById(downloadExcelReportForCasesRequest.getCommunityId(),"Resolved");
			
			List<User> userList = userRepository.findByCommunityIdAndRoleTypeOrderById(downloadExcelReportForCasesRequest.getCommunityId(),Constants.APPLICANT_ROLE);
			
			Community community = communityRepository.findById(downloadExcelReportForCasesRequest.getCommunityId()).get();
			
			if(Objects.nonNull(caseSetForService) && Objects.nonNull(community))
			{
				Integer countOfFixedCases = 0;
		        Integer countOfOpenCases = 0;
		        Integer countOfResolvedCases = 0;
		        Integer countOfUnresolvedCases = 0;
		        Integer countOfRejectedCases = 0;
		        
		        File file = new File("");
		        
		        SimpleDateFormat ft = new SimpleDateFormat ("yyyy-MM-dd HH:mm:ss aa");
		        
        		ft.setTimeZone(TimeZone.getTimeZone("GMT"));
		        
		        String outputExcelFilePath = withoutCommentsExcelPath.concat(File.separator).concat("case_")+l1+".xlsx";
				
				XSSFWorkbook workbook = new XSSFWorkbook();
				 
				XSSFSheet communityProfileSheet = workbook.createSheet("Community Profile"); 
				
				XSSFSheet openCasesSheet = workbook.createSheet("Open Cases"); 
				
				XSSFSheet resolvedCasesSheet = workbook.createSheet("Resolved Cases"); 
				
				XSSFSheet applicantSheet = workbook.createSheet("Applicant List"); 
				
				Object[] communityName = {"Community Name",community.getName()};
				Object[] communityEmail = {"Registered Community Email",community.getEmail()};
		        
		        Map<String, Object[]> communityProfileData = new LinkedHashMap<String, Object[]>(); 
		        
		        communityProfileData.put("1", communityName);
		        communityProfileData.put("2", communityEmail);
		        
		        Object[] summaryByStatus = {"Summary By Status"};
		        
		        communityProfileData.put("3", summaryByStatus);
		        
		        for (CaseSetForService aCaseSetForService : caseSetForService) {
		        	if("Validated".equalsIgnoreCase(aCaseSetForService.getCaseStatus().getStatus()))
		        		countOfFixedCases++;
		        	if("Open".equalsIgnoreCase(aCaseSetForService.getCaseStatus().getStatus()))
		        		countOfOpenCases++;
		        	if("Resolved".equalsIgnoreCase(aCaseSetForService.getCaseStatus().getStatus()))
		        		countOfResolvedCases++;
		        	if("Declined".equalsIgnoreCase(aCaseSetForService.getCaseStatus().getStatus()))
		        		countOfRejectedCases++;
		        	if("Unable to resolve".equalsIgnoreCase(aCaseSetForService.getCaseStatus().getStatus()))
		        		countOfUnresolvedCases++;
		        }
		        
		        Object[] numberOfFixedCases = {"Validated",countOfFixedCases};
			    Object[] numberOfOpenCases = {"Open",countOfOpenCases};
				Object[] numberOfResolvedCases = {"Resolved",countOfResolvedCases};
				Object[] numberOfRejectedCases = {"Declined",countOfRejectedCases};
				Object[] numberOfUnresolvedCases = {"Unable to resolve",countOfUnresolvedCases};
		        
				communityProfileData.put("4", numberOfFixedCases);
				communityProfileData.put("5", numberOfOpenCases);
				communityProfileData.put("6", numberOfResolvedCases);
				communityProfileData.put("7", numberOfRejectedCases);
				communityProfileData.put("8", numberOfUnresolvedCases);
		        
		        Set<String> keyset = communityProfileData.keySet(); 
		        int rownum = 0;
		        communityProfileSheet.setDefaultColumnWidth(25);
		        for (String key : keyset) { 
		            Row row = communityProfileSheet.createRow(rownum++); 
		            Object[] objArr = communityProfileData.get(key); 
		            int cellnum = 0; 
		            for (Object obj : objArr) { 
		                org.apache.poi.ss.usermodel.Cell cell =  row.createCell(cellnum++); 
		                if (obj instanceof String string) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(string); 
		                else if (obj instanceof Integer integer) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(integer);
		              }
		            if(rownum==1 || rownum==3)
		            	communityProfileSheet.createRow(rownum++);
		        }
		        
		       // Open Cases Sheet
		        
		        Object[]  columnNames= {"Sr.No","Case ID","Community Preference Name","Community Preference Type","Status","Raised On","Raised At","Raised By","Ageing","Callback Y/N","Callback Number","Posted By"};
				
		        Map<String, Object[]> openCasesData = new LinkedHashMap<String, Object[]>(); 
		        openCasesData.put("1", columnNames);
		        
		        Integer countOpenCases = 2;
		        
		        for(int i=0;i<caseSetForServiceForOpenCases.size();i++)
		        {
		        	Object	getData[] = {i+1,
		        			String.valueOf(caseSetForServiceForOpenCases.get(i).getId()),
		        			community.getName(),
		        			community.getCommunityType(),
		        			"Open",
		        			caseSetForServiceForOpenCases.get(i).getCreatedDate() != null ? ft.format(caseSetForServiceForOpenCases.get(i).getCreatedDate()) : "",
		        			caseSetForServiceForOpenCases.get(i).getUserDetails().getLocation() != null ? (caseSetForServiceForOpenCases.get(i).getUserDetails().getLocation().getCoordinates() != null && caseSetForServiceForOpenCases.get(i).getUserDetails().getLocation().getCoordinates().size()>0 ? (caseSetForServiceForOpenCases.get(i).getUserDetails().getLocation().getCoordinates().get(0) != null ? (userRepository.findById(caseSetForServiceForOpenCases.get(i).getUserId()).get().getLocationDetails() != null ? userRepository.findById(caseSetForServiceForOpenCases.get(i).getUserId()).get().getLocationDetails().getFormattedAddress() : ""):"") :""):"",
		    		        caseSetForServiceForOpenCases.get(i).getUserId() != null ? userRepository.findById(caseSetForServiceForOpenCases.get(i).getUserId()).get().getUserName() : "",
		    		        caseSetForServiceForOpenCases.get(i).getCreatedDate() != null ? ageCalculate(ft.format(caseSetForServiceForOpenCases.get(i).getCreatedDate()) ) : "",
		    		        "Y","","Administator"};
		        			
		        	openCasesData.put(countOpenCases.toString(),(Object[]) getData);
			        countOpenCases++;	
		        }
		        
		        Set<String> keysetOpenCases = openCasesData.keySet(); 
		        int rownumOpenCases = 0;
		        openCasesSheet.setDefaultColumnWidth(15);
		        for (String key : keysetOpenCases) { 
		            Row row = openCasesSheet.createRow(rownumOpenCases++); 
		            Object[] objArr = openCasesData.get(key); 
		            int cellnum = 0; 
		            for (Object obj : objArr) { 
		                org.apache.poi.ss.usermodel.Cell cell =  row.createCell(cellnum++); 
		                if (obj instanceof String string) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(string); 
		                else if (obj instanceof Integer integer) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(integer); 
		                else if (obj instanceof Long long1) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(long1); 
		             } 
		        }
		        
		     // Resolved Cases Sheet 
		        
		        Object[]  columnNamesForResolveCase= {"Sr.No","Case ID","Community Preference Name","Community Preference Type","Status","Raised On","Raised At","Raised By","Ageing","Callback Y/N","Callback Number","Posted By"};
				
		        Map<String, Object[]> resolveCasesData = new LinkedHashMap<String, Object[]>(); 
		        resolveCasesData.put("1", columnNamesForResolveCase);
		        
		        Integer countResolveCases = 2;
		        
		        for(int i=0;i<caseSetForServiceForResolvedCases.size();i++)
		        {
		        	
		        	Object	getData[] = {i+1,
		        			String.valueOf(caseSetForServiceForResolvedCases.get(i).getId()),
		        			community.getName(),
		        			community.getCommunityType(),
		        			"Resolved",
		        			caseSetForServiceForResolvedCases.get(i).getCreatedDate() != null ? ft.format(caseSetForServiceForResolvedCases.get(i).getCreatedDate()) : "",
		        			caseSetForServiceForResolvedCases.get(i).getUserDetails().getLocation() != null ? (caseSetForServiceForResolvedCases.get(i).getUserDetails().getLocation().getCoordinates() != null && caseSetForServiceForResolvedCases.get(i).getUserDetails().getLocation().getCoordinates().size()>0 ? (caseSetForServiceForResolvedCases.get(i).getUserDetails().getLocation().getCoordinates().get(0) != null ? (userRepository.findById(caseSetForServiceForResolvedCases.get(i).getUserId()).get().getLocationDetails() != null ? userRepository.findById(caseSetForServiceForResolvedCases.get(i).getUserId()).get().getLocationDetails().getFormattedAddress() : ""):"") :""):"",
		        			caseSetForServiceForResolvedCases.get(i).getUserId() != null ? userRepository.findById(caseSetForServiceForResolvedCases.get(i).getUserId()).get().getUserName() : "",
		        			caseSetForServiceForResolvedCases.get(i).getCreatedDate() != null ? ageCalculate(ft.format(caseSetForServiceForResolvedCases.get(i).getCreatedDate()) ) : "",
		    		        "Y","","Administator"};
		        	resolveCasesData.put(countResolveCases.toString(),(Object[]) getData);
		        	countResolveCases++;	
		        }
		        
		        Set<String> keysetResolvedCases = resolveCasesData.keySet(); 
		        int rownumResolvedCases = 0;
		        resolvedCasesSheet.setDefaultColumnWidth(15);
		        for (String key : keysetResolvedCases) { 
		            Row row = resolvedCasesSheet.createRow(rownumResolvedCases++); 
		            Object[] objArr = resolveCasesData.get(key); 
		            int cellnum = 0; 
		            for (Object obj : objArr) { 
		                org.apache.poi.ss.usermodel.Cell cell =  row.createCell(cellnum++); 
		                if (obj instanceof String string) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(string); 
		                else if (obj instanceof Integer integer) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(integer); 
		                else if (obj instanceof Long long1) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(long1); 
		             } 
		        }
		        
		     // Applicant List Sheet 
		        
		        Object[]  columnNamesForApplicantNames= {"Sr.No","Applicant ID","Name","Email","Phone","Country","State","District","Created On"};
				
		        Map<String, Object[]> applicantData = new LinkedHashMap<String, Object[]>(); 
		        applicantData.put("1", columnNamesForApplicantNames);
		        
		        Integer countApplicantData = 2;
		        
		        for(int i=0;i<userList.size();i++)
		        {
		        		Object	getData[] = {i+1,userList.get(i).getId(),userList.get(i).getUserName(),"",
		        				userList.get(i).getProfile() !=null ? userList.get(i).getProfile().getPhoneNumber() : "",
		        				userList.get(i).getLocationDetails() != null ? userList.get(i).getLocationDetails().getCountry() : "",
		        				userList.get(i).getLocationDetails() != null ? userList.get(i).getLocationDetails().getProvince() : "",
		        				userList.get(i).getLocationDetails() != null ? userList.get(i).getLocationDetails().getDistrict() : "",
		        				userList.get(i).getCreatedDate() !=null ? userList.get(i).getCreatedDate():""};
		        		applicantData.put(countApplicantData.toString(),(Object[]) getData);
		        		countApplicantData++;	
		        }
		        
		        
		        Set<String> keysetApplicantCases = applicantData.keySet(); 
		        int rownumApplicantData = 0;
		        applicantSheet.setDefaultColumnWidth(15);
		        for (String key : keysetApplicantCases) { 
		            Row row = applicantSheet.createRow(rownumApplicantData++); 
		            Object[] objArr = applicantData.get(key); 
		            int cellnum = 0; 
		            for (Object obj : objArr) { 
		                org.apache.poi.ss.usermodel.Cell cell =  row.createCell(cellnum++); 
		                if (obj instanceof String string) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(string); 
		                else if (obj instanceof Integer integer) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(integer); 
		                else if (obj instanceof Long long1) 
		                    ((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(long1);
		             } 
		        }
		        
		        try (FileOutputStream out = new FileOutputStream(outputExcelFilePath)) { 
		            workbook.write(out); 
		            file = new File(outputExcelFilePath);
					file.getParentFile().mkdir();
					logger.info(file); 
		            new PermissionConfig(file.getPath());
		        } 
		        catch (Exception e) { 
		            e.printStackTrace(); 
		        } 
		        
		        DownloadExcelReportForCasesResponse downloadExcelReportForCasesResponse = new DownloadExcelReportForCasesResponse();
				downloadExcelReportForCasesResponse.setPath(outputExcelFilePath);
				downloadExcelReportForCasesResponse.setFileData(outputExcelFilePath != null ? fileToByteArray.encoder(outputExcelFilePath) : null);
				return downloadExcelReportForCasesResponse;
            }
        	
        	throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	public Long ageCalculate(String createdDate)
	{
		Long noOfDaysBetween = 0L;
		try {
			  SimpleDateFormat dt = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss"); 
			  Date date = dt.parse(createdDate); 
			  SimpleDateFormat dt1 = new SimpleDateFormat("yyyy-MM-dd");
			  LocalDate dateBefore = LocalDate.parse(dt1.format(date));
		  	  Date date1 = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
		  	  LocalDate dateAfter = LocalDate.parse(dt1.format(date1));
		  	  noOfDaysBetween = ChronoUnit.DAYS.between(dateBefore, dateAfter);
		  	  
		  } catch (Exception e) {
			e.printStackTrace();
			noOfDaysBetween = 0L;
		}
		return noOfDaysBetween;
	}

	@Override
	public UploadResolutionProtocolExcelResponse uploadResolutionProtocolExcel(MultipartFile file, String communityId,
			UserDTO userDTO) {
		logger.info("ReportGenerationServiceImpl - Inside uploadExcel method");
		UploadResolutionProtocolExcelResponse uploadExcelResponse = new UploadResolutionProtocolExcelResponse();
		try {

			Community community = communityRepository.findById(communityId).get();

			String fileUploadPath = resolutionProtocolUploadExelPath+community.getId();

			File fileCommunityIdWise = new File(fileUploadPath);
			
			if (!fileCommunityIdWise.exists()) {
				boolean condition = (file.getOriginalFilename().contains("xlsx") || file.getOriginalFilename().contains("xls")) && fileCommunityIdWise.mkdirs();
				if (condition) {
					File saveFileToDestination = new File(fileCommunityIdWise.getAbsolutePath()+File.separator+file.getOriginalFilename());
					if(saveFileToDestination.mkdirs())
					{
						if(saveFileToDestination.list().length > 0)
						{
							saveFileToDestination.delete();
						}
						file.transferTo(saveFileToDestination);
						uploadExcelResponse.setPath(fileCommunityIdWise.getAbsolutePath()+File.separator+file.getOriginalFilename());
						logger.info(saveFileToDestination.getPath());
						new PermissionConfig(saveFileToDestination.getPath());
					}
					
				}
			}
			else {
				if (file.getOriginalFilename().contains("xlsx") || file.getOriginalFilename().contains("xls")) {
					File saveFileToDestination = new File(fileCommunityIdWise.getAbsolutePath() +File.separator+ file.getOriginalFilename());
					File destinationFiles [] = fileCommunityIdWise.listFiles();
					for(File destinationFile  : destinationFiles)
					{
						if (!destinationFile.isDirectory()) {
								destinationFile.delete();
							if (saveFileToDestination.mkdirs()) {
								file.transferTo(saveFileToDestination);
								uploadExcelResponse.setPath(fileCommunityIdWise.getAbsolutePath() +File.separator+ file.getOriginalFilename());
								logger.info(saveFileToDestination.getPath());
								new PermissionConfig(saveFileToDestination.getPath());
								return uploadExcelResponse;
							}

						}
					}
					
				}
			}
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		return uploadExcelResponse;
	}

	@Override
	public DownloadResolutionProtocolExcelResponse downloadResolutionProtocolExcel(
			DownloadResolutionProtocolExcelRequest downloadResolutionProtocolExcelRequest, UserDTO userDTO) {
		logger.info("ReportGenerationServiceImpl - Inside downloadResolutionProtocolExcel method");
		DownloadResolutionProtocolExcelResponse downloadExcelResponse = new DownloadResolutionProtocolExcelResponse();
		try {
			if(downloadResolutionProtocolExcelRequest.getCommunityId() != null) {
				Community community = communityRepository.findById(downloadResolutionProtocolExcelRequest.getCommunityId()).get();
				
				if(community.getName() != null)
				{
					File communityFileUploadPath = new File(resolutionProtocolUploadExelPath);
					
					String fileNames[] = communityFileUploadPath.list();
					
					for(String communityId : fileNames)
					{
						if(communityId.equalsIgnoreCase(downloadResolutionProtocolExcelRequest.getCommunityId()))
						{
							File communityExelFileUploadPath = new File(resolutionProtocolUploadExelPath+communityId);
							
							String fileUpload[] = communityExelFileUploadPath.list();
							{
								for(String filename : fileUpload) {
									downloadExcelResponse.setPath(communityExelFileUploadPath.getAbsolutePath()+File.separator+filename);
									//setting 755 permissions to download file
									logger.info(downloadExcelResponse.getPath());
									
									new PermissionConfig(downloadExcelResponse.getPath());
									
									downloadExcelResponse.setFileData(downloadExcelResponse.getPath() != null ? fileToByteArray.encoder(downloadExcelResponse.getPath()) : null);
									
									return downloadExcelResponse;
								}
							}
						}
					}
				}

				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}
			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	
	
	@Scheduled(cron = "0 0 0 * * *")
	public void excelForUserSurvey() {
		if(isScheduled)
		{
			logger.error("excelForUserSurvey Started for Time Started {} ", System.currentTimeMillis());
		Long l1 = System.currentTimeMillis();
		List<String> uniqueExtensionHeaders = new LinkedList<String>();
		Object[] objColumnNamesArray = {};
		Object[] objExistingColumnArray = {};
		List<String> extensionValues = new ArrayList<String>();
		ArrayList<Object> extensionHeaders = new ArrayList<Object>();
		ArrayList<Object> extensionDataValues = new ArrayList<Object>();
		List<User> usersList = new ArrayList<>();
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		try {

			List<AutomatedRemainder> automatedRemainderList = automatedRemainderRepository.findByIsActiveTrue();
			if (automatedRemainderList.size() > 0) {
				
				 // Create a new sheet<
				Map<String,Map<String,String>> languageSurveyWiseOptionMap = new HashMap<>();
				Set<Long> languageIds = new LinkedHashSet<>();
				for (AutomatedRemainder anAutomatedRemainderList : automatedRemainderList) {
					Query query = new Query(Criteria.where("communityId").is(anAutomatedRemainderList.getCommunityId()))
							.addCriteria(Criteria.where("sectionId").is(anAutomatedRemainderList.getRemainderQuestionnaire().getSectionId()))
							.addCriteria(Criteria.where("surveyId").is(anAutomatedRemainderList.getRemainderQuestionnaire().getSurveyId()));
					query.fields().include("languageId").include("optionMap");
					List<SurveySectionQuestions> surveySectionquestion = mongoTemplate.find(query,SurveySectionQuestions.class);
					
					
					for(SurveySectionQuestions question:surveySectionquestion)
					{
						languageIds.add(question.getLanguageId());
						languageSurveyWiseOptionMap.put(anAutomatedRemainderList.getRemainderQuestionnaire().getSurveyId().toString() +"_"+anAutomatedRemainderList.getRemainderQuestionnaire().getSectionId().toString()+"_"+question.getLanguageId().toString(),question.getOptionMap());
					}
				}
				for(Long language:languageIds)
				{
				SXSSFWorkbook workbook = new SXSSFWorkbook();
				for (AutomatedRemainder anAutomatedRemainderList : automatedRemainderList) {
					
					
					
					SXSSFSheet sheet = workbook.createSheet(anAutomatedRemainderList.getRemainderDescription());
					
					Date quarterStartDate = CommonUtils.getStartDateForLastGivenMonth(90,new Date());
					
					int i =1;
					
					for (LocalDate date = convertToLocalDateViaInstant(quarterStartDate); (date.isBefore(convertToLocalDateViaInstant(new Date()))
							|| date.isEqual(convertToLocalDateViaInstant(new Date()))); date = date.plusDays(1)) {
						uniqueExtensionHeaders.add(date.toString());
						i++;
					}
					
					Iterator value = uniqueExtensionHeaders.iterator();

					if (uniqueExtensionHeaders.size() > 0) {
						objExistingColumnArray = new Object[] { "User Id" };
						extensionHeaders = new ArrayList<Object>(Arrays.asList(objExistingColumnArray));
						while (value.hasNext())
							extensionHeaders.add(String.valueOf(value.next()));

						objColumnNamesArray = extensionHeaders.toArray();
					} else {
						objColumnNamesArray = new Object[] { "User Id" };
					}
					
					Map<String, Object[]> data = new LinkedHashMap<String, Object[]>();

					data.put("1", objColumnNamesArray);
					
					Integer count = 2;
					//automatedRemainderList.get(j).getCommunityId(), automatedRemainderList.get(j).getRemainderQuestionnaire().getSurveyId()
					usersList = userRepository.findByCommunityIdAndRoleTypeInAndIsActiveTrue(anAutomatedRemainderList.getCommunityId(),Constants.APPLICANT_GUESTUSER_TYPE);
					
					for (User anUsersList : usersList) {
						if (anUsersList.getId() != null) {
							extensionValues = new ArrayList<String>();
							for (String uniqueExtensionHeader : uniqueExtensionHeaders) {
								List<CaseSetSurvey> caseSetSurveyData = caseSetSurveyRepository.findByCommunityIdAndSurveyIdAndUserIdAndIsActiveTrueAndCreatedDateBetween(anAutomatedRemainderList.getCommunityId(), anAutomatedRemainderList.getRemainderQuestionnaire().getSurveyId(), anUsersList.getId(),format.parse(uniqueExtensionHeader+" "+"00:00:00"),format.parse(uniqueExtensionHeader+" "+"23:59:59"));
								if(caseSetSurveyData!=null && caseSetSurveyData.size()>0)
								{
								String response = "";
								for(CaseSetSurvey caseSetSurvey : caseSetSurveyData) {
									
									for(QuestionResponse questionResponse : caseSetSurvey.getQuestionResponse()) {
										response += languageSurveyWiseOptionMap.get(anAutomatedRemainderList.getRemainderQuestionnaire().getSurveyId().toString() +"_"+anAutomatedRemainderList.getRemainderQuestionnaire().getSectionId().toString()+"_"+language.toString()).get(questionResponse.getResponse().getValue().getString(0))+ " ," ;
										
									}
								}
								extensionValues.add(response.substring(0, response.length() - 1));
								}
								else {
									extensionValues.add("N/A");
								}
							}
							
							Object getData[] = new Object[] {};

							if (extensionValues != null && extensionValues.size() > 0) {
								getData = new Object[] { anUsersList.getId() };
								extensionDataValues = new ArrayList<Object>(Arrays.asList(getData));
								for (String extensionValue : extensionValues) {
									extensionDataValues.add(extensionValue);
								}
								getData = extensionDataValues.toArray();
							} else {
								getData = new Object[] { anUsersList.getId()  };
							}

							data.put(count.toString(), (Object[]) getData);
							count++;
						} else {
							Object getData[] = {};
							data.put(count.toString(), (Object[]) getData);
							count++;
						}

					}
				Set<String> keyset = data.keySet();
				int rownum = 0;
				for (String key : keyset) {
					Row row = sheet.createRow(rownum++);
					Object[] objArr = data.get(key);
					int cellnum = 0;
					for (Object obj : objArr) {
						org.apache.poi.ss.usermodel.Cell cell = row.createCell(cellnum++);
						if (obj instanceof String string)
							((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(string);
						else if (obj instanceof Integer integer)
							((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(integer);
						else if (obj instanceof Long long1)
							((org.apache.poi.ss.usermodel.Cell) cell).setCellValue(long1);
					}
					}
				}
			
				try {
					
					File file = new File(surveyExcelPath);
					File directory = new File(surveyExcelPath);
					if (!directory.exists())
						directory.mkdir();
					FileOutputStream fileOut = new FileOutputStream(surveyExcelPath.concat("UserRemainderData_"+"languageId_"+ language  + ".xlsx"));
					workbook.write(fileOut);
					fileOut.close();
					workbook.dispose();
					workbook.close();
				} catch (Exception e) {
					e.printStackTrace();
				}
				}
				
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		logger.error("excelForUserSurvey Ended for Time Started {} ", System.currentTimeMillis());
	}
	}
	
	
	public LocalDate convertToLocalDateViaInstant(Date dateToConvert) {
		return dateToConvert.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
	}
	
	@Override
	public DownloadResolutionProtocolExcelResponse excelForUserSurvey(DownloadExcelReportForCasesRequest downloadSurveyExcel) {

		logger.info("ReportGenerationServiceImpl - Inside excelForUserSurvey method");
		DownloadResolutionProtocolExcelResponse downloadResolutionProtocolExcelResponse = new DownloadResolutionProtocolExcelResponse();

		try {
			
			//UserRemainderData_languageId_1
			String fileName = "UserRemainderData_languageId_" + downloadSurveyExcel.getLanguageId() + ".xlsx";
			String filePath = surveyExcelPath.concat(fileName);
			new PermissionConfig(filePath);
			downloadResolutionProtocolExcelResponse.setPath(filePath);
			downloadResolutionProtocolExcelResponse.setFileData(filePath != null ? fileToByteArray.encoder(filePath) : null);
			
			return downloadResolutionProtocolExcelResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String generateExcelForUserSurveyManual() {
		try {
			excelForUserSurvey();
			return "Excel Generated Manually";
		}
		catch(Exception ex)
		{
			logger.error("Excpetion {} ",ex);
			return "Failed Excel generation";
		}
	}
}
