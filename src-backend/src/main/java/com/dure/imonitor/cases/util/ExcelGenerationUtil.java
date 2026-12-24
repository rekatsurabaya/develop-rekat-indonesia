package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.constants.CellStyleConstants;
import com.dure.imonitor.cases.dto.PerformServiceAnalysisDTO;
import com.dure.imonitor.cases.response.GetServiceAnalysisByCommunityIdResponse;
import com.dure.imonitor.core.config.PermissionConfig;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.getinvolved.response.GetServiceByCommunityIdResponse;
import com.dure.imonitor.getinvolved.service.GetInvolvedService;
import com.dure.imonitor.getinvolved.service.RegistrationService;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.response.GetApplicantByFilterResponse;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ExcelGenerationUtil {
    private static final Logger logger = LogManager.getLogger(ExcelGenerationUtil.class);

    private final TranslationUtil translationUtil;
    private final LocationBaseDataUtil locationBaseDataUtil;
    private final GetInvolvedService getInvolvedService;
    private final QuestionProcessingUtil questionProcessingUtil;
    private final RegistrationService registrationService;
    private final UserRepository userRepository;
    private final CellStyleUtil cellStyleUtil;
    private final MongoTemplate mongoTemplate;
    private final MasterServiceRepository masterServiceRepository;
    @Value("${dure.survey.analytics.excel.path}")
    private String surveyAnalyticsExcelPath;
    private static final String[] DEVICE_DETAIL_HEADERS = {
            "Device Version",
            "Cordova Version",
            "Device Model",
            "Device Manufacturer",
            "Device Serial Number",
            "Device UUID",
            "Device Platform"
    };
    public String analyticsExcelGeneration(Map<Long, GetApplicantByFilterResponse> userApplication,
                                            List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdResponseList,
                                            String communityId, Long languageId, Boolean scheduledFlag, Long roleId,Set<Long> thematicQuestionIds,String selectedOption, Map<Long, String> healthWorkerDetails) {
    	
    	//set<Long>qid and selectedoption
        try {
            Map<String, String> translations = translationUtil.getTranslations(communityId, languageId);
//            StringBuilder fileNameBuilder = new StringBuilder();
//            fileNameBuilder.append("/service-").append(communityId).append("-").append(languageId);
//
//            if (roleId != null) {
//                fileNameBuilder.append("-").append(roleId);
//            }
//
//            if (selectedOption != null && !selectedOption.isEmpty()) {
//                fileNameBuilder.append("-").append(selectedOption.replaceAll("\\s+", "_"));
//            }
//
//            fileNameBuilder.append(".xlsx");
//
//            String fileName = fileNameBuilder.toString();
            
            StringBuilder fileNameBuilder= new StringBuilder();
            fileNameBuilder.append("/service-")
            .append(communityId)
            .append("-")
            .append(languageId);
            if (roleId != null) {
                fileNameBuilder.append("-").append(roleId);
            }

            if (selectedOption != null && !selectedOption.isEmpty()) {
                fileNameBuilder.append("-").append(selectedOption.replaceAll("\\s+", "_"));
            }
            
            fileNameBuilder.append("-")
            .append(System.currentTimeMillis())
            .append("-")
            .append(UUID.randomUUID());

            fileNameBuilder.append(".xlsx");

            String fileName = fileNameBuilder.toString();


            SXSSFWorkbook workbook = new SXSSFWorkbook();
            Sheet sheet = workbook.createSheet("ServiceyAnalysis");
            SXSSFSheet sxssfSheet = (SXSSFSheet) sheet;
            sxssfSheet.setRandomAccessWindowSize(50); //100
            Row rowhead = sheet.createRow(0);
            CellStyle cellStyle = CellStyleUtil.getCellStyle(translations, workbook, rowhead,communityId);

            int count = setCount(communityId, translations, rowhead);

            translationUtil.sortServiceAnalysis(getServiceAnalysisByCommunityIdResponseList);
            UserDTO userDTO = new UserDTO();
            Map<String, String> locationMasterMap = locationBaseDataUtil.getLocationMasterMap(communityId);
            HashMap<String, Long> column = new HashMap<>();
            LinkedList<String> columnName = new LinkedList<>();

            // Load services directly from master_service (dashboard-style) so Excel headers
            // are not lost when mobile getServiceByCommunityId cache / visibleOnApp returns empty.
            List<GetServiceByCommunityIdResponse> serviceLists = masterServiceRepository
                    .findByCommunityIdAndLanguageIdOrderBySequenceIdAsc(communityId, languageId)
                    .stream()
                    .filter(service -> !"archived".equalsIgnoreCase(service.getManagingStatus()))
                    .filter(service -> !Boolean.TRUE.equals(service.getCommunityService()))
                    .map(this::toServiceExcelHeaderResponse)
                    .collect(Collectors.toList());

            // Service Q/dep headers are built per service sheet in CellStyleUtil.
            // Keep only fixed headers on the template sheet here.
            GetRegistrationQuestionsRequest registrationQuestionsRequest = new GetRegistrationQuestionsRequest();
            registrationQuestionsRequest.setCommunityId(communityId);
            registrationQuestionsRequest.setLanguageId(languageId);

            List<GetRegistrationQuestionsResponse> questionsList = registrationService
                    .getRegistrationQuestionsForDashboard(registrationQuestionsRequest, userDTO);
            Map<Long, DeviceDetails> deviceDetailsByUserId =
                    fetchDeviceDetailsByUserIds(getServiceAnalysisByCommunityIdResponseList, communityId);
            PerformServiceAnalysisDTO performServiceAnalysisDTO = PerformServiceAnalysisDTO.builder()
                    .userApplication(userApplication)
                    .serviceAnalysisByCommunityIdResponseList(getServiceAnalysisByCommunityIdResponseList)
                    .communityId(communityId)
                    .languageId(languageId)
                    .selectedOption(selectedOption)
                    .fixedHeaderCount(count)
                    .serviceLists(serviceLists)
                    .registrationQuestions(questionsList)
                    .translations(translations)
                    .workbook(workbook)
                    .sheet(sheet)
                    .sxssfSheet(sxssfSheet)
                    .cellStyle(cellStyle)
                    .locationMasterMap(locationMasterMap)
                    .column(column)
                    .columnName(columnName)
                    .deviceDetailsByUserId(deviceDetailsByUserId)
                    .deviceDetailsStartColumn((int) rowhead.getLastCellNum())
                    .build();
//            cellStyleUtil.performServiceAnalysis(performServiceAnalysisDTO);
//            if (!scheduledFlag) {
//                File directory = new File(surveyAnalyticsExcelPath);
//                if (!directory.exists())
//                    directory.mkdir();
//
//                FileOutputStream fileOut = new FileOutputStream(surveyAnalyticsExcelPath.concat(fileName));
//                workbook.write(fileOut);
//                fileOut.close();
//                workbook.dispose();
//                workbook.close();
//                new PermissionConfig(surveyAnalyticsExcelPath.concat(fileName));
//                return surveyAnalyticsExcelPath.concat(fileName);
//            } else {
//                File directory = new File(surveyAnalyticsExcelPath);
//                if (!directory.exists())
//                    directory.mkdir();
//                FileOutputStream fileOut = new FileOutputStream(surveyAnalyticsExcelPath.concat(fileName));
//                workbook.write(fileOut);
//                fileOut.close();
//                workbook.dispose();
//                workbook.close();
//                new PermissionConfig(surveyAnalyticsExcelPath.concat(fileName));
//                return surveyAnalyticsExcelPath.concat(fileName);
//            }
         // AFTER — replace with this:
            cellStyleUtil.performServiceAnalysis(performServiceAnalysisDTO);

            File directory = new File(surveyAnalyticsExcelPath);
            if (!directory.exists())
                directory.mkdir();

            String fullPath = surveyAnalyticsExcelPath.concat(fileName);
            File file = new File(fullPath);
            if (file.exists()) {
                boolean deleted = file.delete();
                if (!deleted) {
                    throw new RuntimeException("Unable to delete existing file: " + fullPath);
                }
            }
            try (FileOutputStream fileOut = new FileOutputStream(fullPath)) {
                workbook.write(fileOut);
                fileOut.flush(); //ensures complete write
            } finally {
                workbook.dispose(); // clears temp files (SXSSF)
                workbook.close();
            }
            new PermissionConfig(fullPath);
            return fullPath;
            // AFTER ends here
        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }

    }

    private GetServiceByCommunityIdResponse toServiceExcelHeaderResponse(MasterService masterService) {
        GetServiceByCommunityIdResponse response = new GetServiceByCommunityIdResponse();
        response.setId(masterService.getServiceId());
        response.setCommunityId(masterService.getCommunityId());
        response.setName(masterService.getName());
        response.setIsActive(masterService.getIsActive());
        response.setSequenceId(masterService.getSequenceId());
        response.setCommunityService(masterService.getCommunityService());
        return response;
    }

    private void addDeviceDetailsHeaders(Row rowhead, Map<String, String> translations, int startColumn) {
        for (int i = 0; i < DEVICE_DETAIL_HEADERS.length; i++) {
            String header = DEVICE_DETAIL_HEADERS[i];
            rowhead.createCell(startColumn + i)
                    .setCellValue(translations.getOrDefault(header, header));
        }
    }

    private Map<Long, DeviceDetails> fetchDeviceDetailsByUserIds(
            List<GetServiceAnalysisByCommunityIdResponse> serviceAnalysisList, String communityId) {
        Set<Long> userIds = serviceAnalysisList.stream()
                .map(GetServiceAnalysisByCommunityIdResponse::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Query userQuery = new Query(Criteria.where("_id").in(userIds).and("communityId").is(communityId));
        userQuery.fields().include("deviceDetails");
        List<User> users = mongoTemplate.find(userQuery, User.class);
        Map<Long, DeviceDetails> deviceDetailsByUserId = new HashMap<>();
        for (User user : users) {
            deviceDetailsByUserId.put(user.getId(), user.getDeviceDetails());
        }
        return deviceDetailsByUserId;
    }

    private static int setCount(String communityId, Map<String, String> translations, Row rowhead) {
        int count;
        if (communityId.equalsIgnoreCase("46a21c34d7461fd0e8c5041e48e3eb07")) {
            rowhead.createCell(20)
                    .setCellValue(translations.containsKey(CellStyleConstants.TYPE_OF_PATIENT)
                            ? translations.get(CellStyleConstants.TYPE_OF_PATIENT)
                            : CellStyleConstants.TYPE_OF_PATIENT);
        
            count = 20;
        }
        
        else if(communityId.equalsIgnoreCase("6b35af9c8d47f9beebc5d0535dc09cd5")) {
        	count = 6;
        }
        
        else {
            count = 19;
        }
        return count;
    }
}
