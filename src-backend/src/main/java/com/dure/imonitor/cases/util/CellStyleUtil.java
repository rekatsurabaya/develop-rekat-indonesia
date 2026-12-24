package com.dure.imonitor.cases.util;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TimeZone;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.dure.imonitor.cases.constants.CellStyleConstants;
import com.dure.imonitor.cases.dto.PerformServiceAnalysisDTO;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponseAnalysis;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.response.GetServiceAnalysisByCommunityIdResponse;
import com.dure.imonitor.getinvolved.request.GetQuestionsByServiceRequest;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.getinvolved.response.GetServiceByCommunityIdResponse;
import com.dure.imonitor.nearme.model.Nearme;
import com.dure.imonitor.nearme.repos.NearmeRepository;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.response.GetApplicantByFilterResponse;

import lombok.RequiredArgsConstructor;
import net.sf.json.JSONArray;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;

@Component
@RequiredArgsConstructor
public class CellStyleUtil {
    Logger logger = LoggerFactory.getLogger(CellStyleUtil.class);
    private static final String[] DEVICE_DETAIL_HEADERS = {
            "Device Version",
            "Cordova Version",
            "Device Model",
            "Device Manufacturer",
            "Device Serial Number",
            "Device UUID",
            "Device Platform"
    };
    private final CaseSetServiceRepository caseSetServiceRepository;
    private final NearmeRepository nearmeRepository;
    private final QuestionProcessingUtil questionProcessingUtil;

    /**
     * Creates and returns a cell style for the given workbook and row, setting the cell values based on the provided translations.
     *
     * @param translations a map containing the translations for the cell values
     * @param workbook the workbook to which the cell style will be applied
     * @param rowhead the row where the cell values will be set
     * @param communityId 
     * @return the created cell style
     */
	public static CellStyle getCellStyle(Map<String, String> translations, SXSSFWorkbook workbook, Row rowhead,
			String communityId) {
		CellStyle cellStyle = workbook.createCellStyle();
		CreationHelper createHelper = workbook.getCreationHelper();
		cellStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd-MMM-yy"));
		String[] cellKeys=new String[] {};

		if (communityId.equalsIgnoreCase("6b35af9c8d47f9beebc5d0535dc09cd5")) {
			cellKeys =new String[] { CellStyleConstants.ISSUE_ID, CellStyleConstants.USER_ID,
					CellStyleConstants.REPORTED_DATE, CellStyleConstants.ISSUE_NAME, CellStyleConstants.CHANNEL_TYPE,
					CellStyleConstants.ONBOARDING_DATE, CellStyleConstants.CASE_STATUS,

			};

		} else {

			cellKeys =new String[] { CellStyleConstants.ISSUE_ID, CellStyleConstants.USER_ID,
					CellStyleConstants.HEALTH_WORKER_ID, CellStyleConstants.HEALTH_WORKER_USER_NAME,
					CellStyleConstants.REPORTED_DATE, CellStyleConstants.VALIDATION_DATE,
					CellStyleConstants.CASE_CLOSURE_DATE, CellStyleConstants.ISSUE_NAME,
					CellStyleConstants.CHANNEL_TYPE, CellStyleConstants.ADDRESS,
					CellStyleConstants.CASE_RAISED_PROVINCE, CellStyleConstants.CASE_RAISED_DISTRICT,
					CellStyleConstants.GPS_REGISTRATION_PROVINCE, CellStyleConstants.GPS_REGISTRATION_DISTRICT,
					CellStyleConstants.ONBOARDING_DATE, CellStyleConstants.CASE_STATUS,
					CellStyleConstants.CASE_COMMENTS, CellStyleConstants.FACILITY_NAME, CellStyleConstants.VALIDATED_BY,
					CellStyleConstants.RESOLVED_BY };
		}

		for (int i = 0; i < cellKeys.length; i++) {
			String key = cellKeys[i];
			rowhead.createCell(i).setCellValue(translations.getOrDefault(key, key));
		}

		return cellStyle;
	}

//	public void performServiceAnalysis(PerformServiceAnalysisDTO performServiceAnalysisDTO) throws IOException {
//		int serviceAnalysisColumnSize = performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().size();
//		SimpleDateFormat utcDateTimeFormatter = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss");
//		utcDateTimeFormatter.setTimeZone(TimeZone.getTimeZone("UTC"));
//		String communityId = performServiceAnalysisDTO.getCommunityId();
//
//		for (int i = 0; i < serviceAnalysisColumnSize; i++) {
//
//			if (performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i).getUserId() != null) {
//
//				if (communityId.equalsIgnoreCase("6b35af9c8d47f9beebc5d0535dc09cd5")) {
//					Row rows = performServiceAnalysisDTO.getSheet().createRow(i + 1);
//					rows.createCell(0).setCellValue(
//							performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i).getCaseId());
//
//					rows.createCell(1).setCellValue(
//							performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i).getUserId());
//
//					// Reported Date
//					String createdDateUtc = performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
//							.get(i).getCreatedDate() != null
//									? utcDateTimeFormatter.format(performServiceAnalysisDTO
//											.getServiceAnalysisByCommunityIdResponseList().get(i).getCreatedDate())
//									: "";
//
//					Cell cell = rows.createCell(2);
//					cell.setCellStyle(performServiceAnalysisDTO.getCellStyle());
//					cell.setCellValue(createdDateUtc);
//
//					// Issue name
//					rows.createCell(3).setCellValue(performServiceAnalysisDTO
//							.getServiceAnalysisByCommunityIdResponseList().get(i).getServiceName());
//
//					// Channel Type
//					rows.createCell(4)
//							.setCellValue(performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i)
//									.getChannelType() != null
//											? performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
//													.get(i).getChannelType()
//											: "Mobile App");
//
//					// Onboarding Date and case status
//					createCell15To20(performServiceAnalysisDTO, i, rows);
//					if (performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i)
//							.getQuestionResponseAnalysis() != null)
//						questionResponseAnalysis(performServiceAnalysisDTO, i, rows);
//					if (i % 100 == 0) {
//						performServiceAnalysisDTO.getSxssfSheet().flushRows();
//					}
//
//				} else {
//
//					Row rows = performServiceAnalysisDTO.getSheet().createRow(i + 1);
//					rows.createCell(0).setCellValue(
//							performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i).getCaseId());
//
//					rows.createCell(1).setCellValue(
//							performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i).getUserId());
//
//					String createdDateUtc = performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
//							.get(i).getCreatedDate() != null
//									? utcDateTimeFormatter.format(performServiceAnalysisDTO
//											.getServiceAnalysisByCommunityIdResponseList().get(i).getCreatedDate())
//									: "";
//
//					Cell cell = rows.createCell(4);
//					cell.setCellStyle(performServiceAnalysisDTO.getCellStyle());
//					cell.setCellValue(createdDateUtc);
//
//					Cell cell3 = rows.createCell(5);
//					cell3.setCellStyle(performServiceAnalysisDTO.getCellStyle());
//
//					Cell cell4 = rows.createCell(6);
//					cell4.setCellStyle(performServiceAnalysisDTO.getCellStyle());
//
//					setCell3And4(performServiceAnalysisDTO, i, cell3, cell4);
//
//					createCell15To20(performServiceAnalysisDTO, i, rows);
//
//					CaseSetForService caseSetForService = caseSetServiceRepository.findById(
//							performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i).getCaseId())
//							.get();
//					setCellValue17(performServiceAnalysisDTO, rows, caseSetForService);
//					rows.createCell(7).setCellValue(performServiceAnalysisDTO
//							.getServiceAnalysisByCommunityIdResponseList().get(i).getServiceName());
//					rows.createCell(8)
//							.setCellValue(performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i)
//									.getChannelType() != null
//											? performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
//													.get(i).getChannelType()
//											: "Mobile App");
//
//					setCellValue2(performServiceAnalysisDTO, i, rows);
//
//					rows.createCell(3)
//							.setCellValue((performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
//									.get(i).getHealthWorkerUsername() != null)
//											? performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
//													.get(i).getHealthWorkerUsername()
//											: null);
//
//					setCellValue9(performServiceAnalysisDTO, i, rows);
//
//					if (performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i)
//							.getQuestionResponseAnalysis() != null)
//						questionResponseAnalysis(performServiceAnalysisDTO, i, rows);
//					if (i % 100 == 0) {
//						performServiceAnalysisDTO.getSxssfSheet().flushRows();
//					}
//				}
//			}
//		}
//	}
	
	// ADD this new overloaded method signature — pass pre-loaded maps instead of hitting DB per row
	public void performServiceAnalysis(PerformServiceAnalysisDTO performServiceAnalysisDTO,
	                                    Map<Long, CaseSetForService> caseSetMap,
	                                    Map<Long, String> nearmeNameMap) throws IOException {
	    int serviceAnalysisColumnSize = performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().size();
	    SimpleDateFormat utcDateTimeFormatter = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss");
	    utcDateTimeFormatter.setTimeZone(TimeZone.getTimeZone("UTC"));
	    String communityId = performServiceAnalysisDTO.getCommunityId();
	    int rowNum = 1; // track actual written rows separately from list index

	    for (int i = 0; i < serviceAnalysisColumnSize; i++) {
	        GetServiceAnalysisByCommunityIdResponse resp =
	            performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i);

	        if (resp.getUserId() == null) continue; // skip nulls, don't count them

	        if (communityId.equalsIgnoreCase("6b35af9c8d47f9beebc5d0535dc09cd5")) {
	            Row rows = performServiceAnalysisDTO.getSheet().createRow(rowNum++);
	            rows.createCell(0).setCellValue(resp.getCaseId());
	            rows.createCell(1).setCellValue(resp.getUserId());

	            String createdDateUtc = resp.getCreatedDate() != null
	                    ? utcDateTimeFormatter.format(resp.getCreatedDate()) : "";
	            Cell cell = rows.createCell(2);
	            cell.setCellStyle(performServiceAnalysisDTO.getCellStyle());
	            cell.setCellValue(createdDateUtc);

	            rows.createCell(3).setCellValue(resp.getServiceName());
	            rows.createCell(4).setCellValue(resp.getChannelType() != null ? resp.getChannelType() : "Mobile App");

	            createCell15To20(performServiceAnalysisDTO, i, rows);
	            if (resp.getQuestionResponseAnalysis() != null)
	                questionResponseAnalysis(performServiceAnalysisDTO, i, rows);
	            populateDeviceDetailsCells(rows, resp, performServiceAnalysisDTO);

	        } else {
	            Row rows = performServiceAnalysisDTO.getSheet().createRow(rowNum++);
	            rows.createCell(0).setCellValue(resp.getCaseId());
	            rows.createCell(1).setCellValue(resp.getUserId());

	            String createdDateUtc = resp.getCreatedDate() != null
	                    ? utcDateTimeFormatter.format(resp.getCreatedDate()) : "";
	            Cell cell = rows.createCell(4);
	            cell.setCellStyle(performServiceAnalysisDTO.getCellStyle());
	            cell.setCellValue(createdDateUtc);

	            Cell cell3 = rows.createCell(5);
	            cell3.setCellStyle(performServiceAnalysisDTO.getCellStyle());
	            Cell cell4 = rows.createCell(6);
	            cell4.setCellStyle(performServiceAnalysisDTO.getCellStyle());

	            setCell3And4(performServiceAnalysisDTO, i, cell3, cell4);
	            createCell15To20(performServiceAnalysisDTO, i, rows);

	            // ✅ USE PRE-LOADED MAP — no DB call per row
	            CaseSetForService caseSetForService = caseSetMap.get(resp.getCaseId());
	            if (caseSetForService != null) {
	            setCellValue17WithMaps(performServiceAnalysisDTO, rows, caseSetForService, nearmeNameMap);
	            }
	            rows.createCell(7).setCellValue(resp.getServiceName());
	            rows.createCell(8).setCellValue(resp.getChannelType() != null ? resp.getChannelType() : "Mobile App");

	            setCellValue2(performServiceAnalysisDTO, i, rows);
	            rows.createCell(3).setCellValue(resp.getHealthWorkerUsername());
	            setCellValue9(performServiceAnalysisDTO, i, rows);

	            if (resp.getQuestionResponseAnalysis() != null)
	                questionResponseAnalysis(performServiceAnalysisDTO, i, rows);
	            populateDeviceDetailsCells(rows, resp, performServiceAnalysisDTO);
	        }

	        // ✅ FLUSH OUTSIDE the userId null check, every 50 rows
	        if (rowNum % 200 == 0) {
	            performServiceAnalysisDTO.getSxssfSheet().flushRows();
	        }
	    }
	}

	// ✅ NEW: uses pre-loaded nearme map instead of DB call
	private void setCellValue17WithMaps(PerformServiceAnalysisDTO performServiceAnalysisDTO, Row rows,
	                                     CaseSetForService caseSetForService, Map<Long, String> nearmeNameMap) {
	    if (caseSetForService == null) return;
	    createCell10To13(performServiceAnalysisDTO, rows, caseSetForService);

	    Long nearmeId = caseSetForService.getNearmeCaseIdDetails() != null
	            ? caseSetForService.getNearmeCaseIdDetails().getId() : null;
	    String nearmeName = nearmeId != null ? nearmeNameMap.getOrDefault(nearmeId, "") : "";
	    rows.createCell(17).setCellValue(nearmeName);
	}

	// Keep the old method for backward compatibility if needed
	public void performServiceAnalysis(PerformServiceAnalysisDTO performServiceAnalysisDTO) throws IOException {
	    // collect all caseIds and nearme ids up front
	    List<GetServiceAnalysisByCommunityIdResponse> list =
	        performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList();

	    Set<Long> caseIds = list.stream()
	        .filter(r -> r.getUserId() != null)
	        .map(GetServiceAnalysisByCommunityIdResponse::getCaseId)
	        .collect(Collectors.toSet());

	    Map<Long, CaseSetForService> caseSetMap = new HashMap<>();
	    if (!caseIds.isEmpty()) {
	        caseSetServiceRepository.findAllById(caseIds)
	            .forEach(c -> caseSetMap.put(c.getId(), c));
	    }

	    // collect nearme ids from loaded cases
	    Set<Long> nearmeIds = caseSetMap.values().stream()
	    	    .filter(c -> c.getNearmeCaseIdDetails() != null)
	    	    .map(c -> c.getNearmeCaseIdDetails().getId()) // ✅ convert here
	    	    .collect(Collectors.toSet());

	    Map<Long, String> nearmeNameMap = new HashMap<>();
	    if (!nearmeIds.isEmpty()) {
	        nearmeRepository.findAllById(nearmeIds)
	            .forEach(n -> nearmeNameMap.put(n.getId(), n.getName() != null ? n.getName() : ""));
	    }

	    // Survey-style: one sheet per Issue Name / service within the same workbook
	    writeServiceAnalysisByServiceSheets(performServiceAnalysisDTO, caseSetMap, nearmeNameMap);
	}

	private void writeServiceAnalysisByServiceSheets(PerformServiceAnalysisDTO performServiceAnalysisDTO,
			Map<Long, CaseSetForService> caseSetMap, Map<Long, String> nearmeNameMap) throws IOException {
		List<GetServiceAnalysisByCommunityIdResponse> fullList =
				performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList();
		if (fullList == null || fullList.isEmpty()) {
			rebuildSheetHeadersForService(performServiceAnalysisDTO, null, null);
			performServiceAnalysis(performServiceAnalysisDTO, caseSetMap, nearmeNameMap);
			return;
		}

		Sheet templateSheet = performServiceAnalysisDTO.getSheet();
		SXSSFWorkbook workbook = performServiceAnalysisDTO.getWorkbook();

		Map<String, List<GetServiceAnalysisByCommunityIdResponse>> rowsByService = new LinkedHashMap<>();
		for (GetServiceAnalysisByCommunityIdResponse row : fullList) {
			if (row == null || row.getUserId() == null) {
				continue;
			}
			String groupKey = buildServiceGroupKey(row);
			rowsByService.computeIfAbsent(groupKey, k -> new ArrayList<>()).add(row);
		}

		if (rowsByService.isEmpty()) {
			rebuildSheetHeadersForService(performServiceAnalysisDTO, null, null);
			performServiceAnalysis(performServiceAnalysisDTO, caseSetMap, nearmeNameMap);
			return;
		}

		Set<String> usedSheetNames = new HashSet<>();
		boolean firstSheet = true;
		for (Map.Entry<String, List<GetServiceAnalysisByCommunityIdResponse>> entry : rowsByService.entrySet()) {
			GetServiceAnalysisByCommunityIdResponse sample = entry.getValue().get(0);
			String sheetName = sanitizeServiceSheetName(sample.getServiceId(), sample.getServiceName(), usedSheetNames);

			Sheet targetSheet;
			SXSSFSheet targetSxssfSheet;
			if (firstSheet) {
				workbook.setSheetName(workbook.getSheetIndex(templateSheet), sheetName);
				targetSheet = templateSheet;
				targetSxssfSheet = performServiceAnalysisDTO.getSxssfSheet();
				firstSheet = false;
			} else {
				targetSheet = workbook.createSheet(sheetName);
				targetSxssfSheet = (SXSSFSheet) targetSheet;
				targetSxssfSheet.setRandomAccessWindowSize(50);
			}

			performServiceAnalysisDTO.setSheet(targetSheet);
			performServiceAnalysisDTO.setSxssfSheet(targetSxssfSheet);
			performServiceAnalysisDTO.setServiceAnalysisByCommunityIdResponseList(entry.getValue());
			rebuildSheetHeadersForService(performServiceAnalysisDTO, sample.getServiceId(), sample.getServiceName());
			performServiceAnalysis(performServiceAnalysisDTO, caseSetMap, nearmeNameMap);
		}
	}

	/**
	 * Per service sheet: fixed + that service's Q/deps only + same registration + device.
	 */
	private void rebuildSheetHeadersForService(PerformServiceAnalysisDTO performServiceAnalysisDTO, Long serviceId,
			String serviceName) {
		Sheet sheet = performServiceAnalysisDTO.getSheet();
		SXSSFWorkbook workbook = performServiceAnalysisDTO.getWorkbook();
		Map<String, String> translations = performServiceAnalysisDTO.getTranslations() != null
				? performServiceAnalysisDTO.getTranslations()
				: new HashMap<>();
		String communityId = performServiceAnalysisDTO.getCommunityId();

		Row rowhead = sheet.getRow(0);
		if (rowhead == null) {
			rowhead = sheet.createRow(0);
		} else {
			short last = rowhead.getLastCellNum();
			if (last > 0) {
				for (int i = 0; i < last; i++) {
					Cell cell = rowhead.getCell(i);
					if (cell != null) {
						rowhead.removeCell(cell);
					}
				}
			}
		}

		CellStyle cellStyle = getCellStyle(translations, workbook, rowhead, communityId);
		performServiceAnalysisDTO.setCellStyle(cellStyle);

		int count = performServiceAnalysisDTO.getFixedHeaderCount() != null
				? performServiceAnalysisDTO.getFixedHeaderCount()
				: Math.max(0, rowhead.getLastCellNum() - 1);

		HashMap<String, Long> column = new HashMap<>();
		LinkedList<String> columnName = new LinkedList<>();

		List<GetServiceByCommunityIdResponse> oneServiceList = resolveSingleServiceList(
				performServiceAnalysisDTO.getServiceLists(), serviceId, serviceName);
		if (!oneServiceList.isEmpty()) {
			GetQuestionsByServiceRequest getQuestionsByServiceRequest = new GetQuestionsByServiceRequest();
			getQuestionsByServiceRequest.setCommunityId(communityId);
			getQuestionsByServiceRequest.setLanguageId(
					performServiceAnalysisDTO.getLanguageId() != null ? performServiceAnalysisDTO.getLanguageId() : 1L);
			getQuestionsByServiceRequest.setThematicQuestionIds(null);
			getQuestionsByServiceRequest.setSelectedOption(performServiceAnalysisDTO.getSelectedOption());
			count = questionProcessingUtil.processQuestionsAndGetCount(rowhead, count, new UserDTO(), column,
					columnName, getQuestionsByServiceRequest, oneServiceList);
		}

		List<GetRegistrationQuestionsResponse> registrationQuestions = performServiceAnalysisDTO
				.getRegistrationQuestions();
		if (registrationQuestions != null && !registrationQuestions.isEmpty()) {
			questionProcessingUtil.processParentAndDependentQuestions(rowhead, count, column, columnName,
					registrationQuestions);
		}

		int deviceDetailsStartColumn = rowhead.getLastCellNum();
		addDeviceDetailsHeaders(rowhead, translations, deviceDetailsStartColumn);

		performServiceAnalysisDTO.setColumn(column);
		performServiceAnalysisDTO.setColumnName(columnName);
		performServiceAnalysisDTO.setDeviceDetailsStartColumn(deviceDetailsStartColumn);
	}

	private static List<GetServiceByCommunityIdResponse> resolveSingleServiceList(
			List<GetServiceByCommunityIdResponse> serviceLists, Long serviceId, String serviceName) {
		if (serviceLists == null || serviceLists.isEmpty()) {
			return new ArrayList<>();
		}
		if (serviceId != null) {
			return serviceLists.stream().filter(s -> serviceId.equals(s.getId())).collect(Collectors.toList());
		}
		if (serviceName != null && !serviceName.isBlank()) {
			String trimmed = serviceName.trim();
			return serviceLists.stream()
					.filter(s -> s.getName() != null && trimmed.equalsIgnoreCase(s.getName().trim()))
					.collect(Collectors.toList());
		}
		return new ArrayList<>();
	}

	private static void addDeviceDetailsHeaders(Row rowhead, Map<String, String> translations, int startColumn) {
		for (int i = 0; i < DEVICE_DETAIL_HEADERS.length; i++) {
			String header = DEVICE_DETAIL_HEADERS[i];
			rowhead.createCell(startColumn + i).setCellValue(translations.getOrDefault(header, header));
		}
	}

	private static String buildServiceGroupKey(GetServiceAnalysisByCommunityIdResponse row) {
		if (row.getServiceId() != null) {
			return "id:" + row.getServiceId();
		}
		String name = row.getServiceName();
		return "name:" + (name == null || name.isBlank() ? "Unknown" : name.trim());
	}

	private static String sanitizeServiceSheetName(Long serviceId, String serviceName, Set<String> usedSheetNames) {
		String rawName = (serviceId != null ? serviceId + "_" : "")
				+ (serviceName != null && !serviceName.isBlank() ? serviceName : "Unknown");
		String cleaned = rawName
				.replace(":", " ")
				.replace("/", " ")
				.replace("\\", " ")
				.replace("*", " ")
				.replace("?", " ")
				.replace("[", " ")
				.replace("]", " ")
				.trim();
		if (cleaned.isEmpty()) {
			cleaned = "Service";
		}
		if (cleaned.length() > 31) {
			cleaned = cleaned.substring(0, 31);
		}
		String candidate = cleaned;
		int suffix = 1;
		while (usedSheetNames.contains(candidate)) {
			String suffixText = "_" + suffix++;
			int maxBase = Math.max(1, 31 - suffixText.length());
			candidate = cleaned.substring(0, Math.min(cleaned.length(), maxBase)) + suffixText;
		}
		usedSheetNames.add(candidate);
		return candidate;
	}
	//new end

	private void populateDeviceDetailsCells(Row rows, GetServiceAnalysisByCommunityIdResponse resp,
			PerformServiceAnalysisDTO performServiceAnalysisDTO) {
		Integer startColumn = performServiceAnalysisDTO.getDeviceDetailsStartColumn();
		if (startColumn == null || startColumn < 0) {
			return;
		}
		DeviceDetails deviceDetails = null;
		if (resp.getUserId() != null && performServiceAnalysisDTO.getDeviceDetailsByUserId() != null) {
			deviceDetails = performServiceAnalysisDTO.getDeviceDetailsByUserId().get(resp.getUserId());
		}
		rows.createCell(startColumn).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getVersion() : null));
		rows.createCell(startColumn + 1).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getCordova() : null));
		rows.createCell(startColumn + 2).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getModel() : null));
		rows.createCell(startColumn + 3).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getManufacturer() : null));
		rows.createCell(startColumn + 4).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getSerialNumber() : null));
		rows.createCell(startColumn + 5).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getUuid() : null));
		rows.createCell(startColumn + 6).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getPlatform() : null));
	}

	private String safeDeviceField(String value) {
		return value != null ? value : "";
	}

    private static void setCellValue9(PerformServiceAnalysisDTO performServiceAnalysisDTO, int i, Row rows) {
        if (performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i).getLocationDetails() != null
                && performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i).getLocationDetails()
                .getAddress() != null) {
            rows.createCell(9).setCellValue(
                    performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i).getLocationDetails().getAddress());
        }
    }

    private static void setCellValue2(PerformServiceAnalysisDTO performServiceAnalysisDTO, int i, Row rows) {
        if (performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i) != null) {
            Long healthWorkerId = performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i).getHealthWorkerId();

            if (healthWorkerId != null && healthWorkerId != 0) {
                rows.createCell(2).setCellValue(healthWorkerId);
            } else {
                rows.createCell(2).setCellValue((String) null);
            }
        }
    }

//    private void setCellValue17(PerformServiceAnalysisDTO performServiceAnalysisDTO, Row rows, CaseSetForService caseSetForService) {
//        if (caseSetForService != null) {
//
//            String province = "";
//            String district = "";
//            createCell10To13(performServiceAnalysisDTO, rows, caseSetForService);
//            Nearme nearme;
//
//            if (caseSetForService.getNearmeCaseIdDetails() != null) {
//                nearme = nearmeRepository.findById(caseSetForService.getNearmeCaseIdDetails().getId());
//            } else {
//                nearme = null;
//            }
//
//            rows.createCell(17).setCellValue(
//                    (nearme != null && nearme.getName() != null) ? nearme.getName() : "");
//
//
//        }
//    }

    private void questionResponseAnalysis(PerformServiceAnalysisDTO performServiceAnalysisDTO, int i, Row rows) {
        for (QuestionResponseAnalysis qr : performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i)
                .getQuestionResponseAnalysis()) {
            if (qr.getQuestionName() != null)
                serviceQuesMapping(performServiceAnalysisDTO.getColumn()
                        , performServiceAnalysisDTO.getColumnName()
                        , rows, qr); // in this method the answer to
            // service ques gets mapped to
            // corresponding column
            if (qr.getDependentQuestionResponse() != null
                    && qr.getDependentQuestionResponse().size() > 0) {
                serviceDepQues(performServiceAnalysisDTO.getColumn(),
                        performServiceAnalysisDTO.getColumnName()
                        , rows, qr.getDependentQuestionResponse(), i);
            }
        }
        if (performServiceAnalysisDTO.getUserApplication()
                .containsKey((performServiceAnalysisDTO
                        .getServiceAnalysisByCommunityIdResponseList()
                        .get(i).getUserId()))) {
            GetApplicantByFilterResponse regDetails = performServiceAnalysisDTO
                    .getUserApplication().get((performServiceAnalysisDTO
                            .getServiceAnalysisByCommunityIdResponseList()
                            .get(i).getUserId()));
            if (regDetails.getRegistrationInfoList() != null && regDetails.getRegistrationInfoList().getQuestionAnswerList() != null) {
                regestrationInfoMapping(performServiceAnalysisDTO.getColumn()
                        , performServiceAnalysisDTO.getColumnName()
                        , rows, regDetails
                        , performServiceAnalysisDTO.getCellStyle(), performServiceAnalysisDTO);

            }
        }
    }

    private static void createCell10To13(PerformServiceAnalysisDTO performServiceAnalysisDTO, Row rows, CaseSetForService caseSetForService) {
        String province;
        String district;
        if (caseSetForService.getLocationDetails() != null
                && Objects.nonNull(caseSetForService.getLocationDetails())) {
            setProvinceAndDistrict(performServiceAnalysisDTO, caseSetForService);
            setCellValue12And13(rows, caseSetForService);

            rows.createCell(10)
                    .setCellValue(caseSetForService.getLocationDetails().getProvince() != null
                            ? caseSetForService.getLocationDetails().getProvince()
                            : "");

            rows.createCell(11)
                    .setCellValue(caseSetForService.getLocationDetails().getDistrict() != null
                            ? caseSetForService.getLocationDetails().getDistrict()
                            : "");

        }
    }

    private static void setCellValue12And13(Row rows, CaseSetForService caseSetForService) {
        if (caseSetForService.getUserRegLocationDetails() != null) {
            rows.createCell(12)
                    .setCellValue(caseSetForService.getUserRegLocationDetails().getProvince() != null
                            ? caseSetForService.getUserRegLocationDetails().getProvince()
                            : "");

            rows.createCell(13)
                    .setCellValue(caseSetForService.getUserRegLocationDetails().getDistrict() != null
                            ? caseSetForService.getUserRegLocationDetails().getDistrict()
                            : "");
        }
    }

    private static void setProvinceAndDistrict(PerformServiceAnalysisDTO performServiceAnalysisDTO, CaseSetForService caseSetForService) {
        String province;
        String district;
        for (String location : performServiceAnalysisDTO.getLocationMasterMap()
                .keySet()) {
            if (caseSetForService.getLocationDetails().getProvince() != null
                    && location.contains(caseSetForService.getLocationDetails().getProvince())) {
                province = performServiceAnalysisDTO.getLocationMasterMap()
                        .get(location);

            }
            if (caseSetForService.getLocationDetails().getDistrict() != null
                    && location.contains(caseSetForService.getLocationDetails().getDistrict())) {
                district = performServiceAnalysisDTO
                        .getLocationMasterMap().get(location);
            }
        }
    }

	private static void createCell15To20(PerformServiceAnalysisDTO performServiceAnalysisDTO, int i, Row rows) {
		if (performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i).getCaseStatus() != null
				&& !performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i).getCaseStatus()
						.isEmpty()) {
			String communityId = performServiceAnalysisDTO.getCommunityId();
			Cell cell;

			if (communityId.equalsIgnoreCase("6b35af9c8d47f9beebc5d0535dc09cd5")) {
				cell = rows.createCell(6);
				String statusKey = performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i)
						.getCompleteCaseStatus().getStatus();

				String translatedStatus = performServiceAnalysisDTO.getTranslations().getOrDefault(statusKey,
						statusKey);
				cell.setCellValue(translatedStatus);

			} else {
				cell = rows.createCell(15);

//                  .setCellValue(performServiceAnalysisDTO.getTranslations()
//                          .containsKey(performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
//                          .get(i).getCompleteCaseStatus().getStatus())
//                          ? performServiceAnalysisDTO.getTranslations()
//                          .get(performServiceAnalysisDTO
//                                  .getServiceAnalysisByCommunityIdResponseList().get(i)
//                          .getCompleteCaseStatus().getStatus())
//                          : performServiceAnalysisDTO
//                          .getServiceAnalysisByCommunityIdResponseList().get(i)
//                          .getCompleteCaseStatus().getStatus());
				String statusKey = performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i)
						.getCompleteCaseStatus().getStatus();

				String translatedStatus = performServiceAnalysisDTO.getTranslations().getOrDefault(statusKey,
						statusKey);
				cell.setCellValue(translatedStatus);

				if (performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i)
						.getCompleteCaseStatus().getCaseStatusResponse() != null
						&& performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i)
								.getCompleteCaseStatus().getCaseStatusResponse().getComments() != null) {
					rows.createCell(16)
							.setCellValue(performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i)
									.getCompleteCaseStatus().getCaseStatusResponse().getComments());
				}
			}

			createCell18And19(performServiceAnalysisDTO, i, rows);

			createCell20(performServiceAnalysisDTO, i, rows);

		}
	}

    private static void createCell20(PerformServiceAnalysisDTO performServiceAnalysisDTO, int i, Row rows) {
        if (performServiceAnalysisDTO.getCommunityId().equalsIgnoreCase("46a21c34d7461fd0e8c5041e48e3eb07")) {
            if (performServiceAnalysisDTO.getUserApplication()
                    .get(performServiceAnalysisDTO
                            .getServiceAnalysisByCommunityIdResponseList()
                            .get(i).getUserId()) != null) {
                if (performServiceAnalysisDTO.getUserApplication()
                        .get(performServiceAnalysisDTO
                                .getServiceAnalysisByCommunityIdResponseList()
                                .get(i).getUserId()).isIndexUser()) {
                    rows.createCell(20).setCellValue("Index User");
                } else if (null != performServiceAnalysisDTO.getUserApplication()
                        .get(performServiceAnalysisDTO
                                .getServiceAnalysisByCommunityIdResponseList()
                                .get(i).getUserId()).getIndexUserId()) {
                    rows.createCell(20).setCellValue("Household contact");
                } else {
                    rows.createCell(20).setCellValue("");
                }
            } else {
                rows.createCell(20).setCellValue("");
            }

        }
    }

    private static void createCell18And19(PerformServiceAnalysisDTO performServiceAnalysisDTO, int i, Row rows) {
        if (performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
                .get(i).getCompleteCaseStatus().getStatus()
                .equalsIgnoreCase(CellStyleConstants.VALIDATED)) {
            rows.createCell(18)
                    .setCellValue(performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
                            .get(i)
                    .getCompleteCaseStatus().getCaseResponderEmail());
        } else {
            rows.createCell(18).setCellValue("");
        }

        if (performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i).getCompleteCaseStatus().getStatus()
                .equalsIgnoreCase("Resolved")) {
            rows.createCell(19).setCellValue(performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i)
                    .getCompleteCaseStatus().getCaseResponderEmail());
        } else {
            rows.createCell(19).setCellValue("");
        }
    }

    private static void setCell3And4(PerformServiceAnalysisDTO performServiceAnalysisDTO, int i, Cell cell3, Cell cell4) {
        if (performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList().get(i)
                .getCaseHistory() != null
                && !performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
                .get(i).getCaseHistory().isEmpty()) {
            for (CaseStatus caseStatus : performServiceAnalysisDTO
                    .getServiceAnalysisByCommunityIdResponseList().get(i)
                    .getCaseHistory()) {
                if (caseStatus.getStatus().equalsIgnoreCase(CellStyleConstants.RESOLVED)) {
                    cell4.setCellValue(caseStatus.getCreatedDate());
                }
                if (caseStatus.getStatus().equalsIgnoreCase(CellStyleConstants.VALIDATED)) {
                    cell3.setCellValue(caseStatus.getCreatedDate());
                }

            }
        }

        if (performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
                .get(i).getCompleteCaseStatus() != null
                && performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
                .get(i).getCompleteCaseStatus()
                .getStatus() != null
                && performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
                .get(i).getCompleteCaseStatus().getStatus()
                .equalsIgnoreCase("Resolved")) {
            cell4.setCellValue(performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
                    .get(i).getCompleteCaseStatus()
                    .getCreatedDate());
        } else if (performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
                .get(i).getCompleteCaseStatus() != null
                && performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
                .get(i).getCompleteCaseStatus()
                .getStatus() != null
                && performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
                .get(i).getCompleteCaseStatus().getStatus()
                .equalsIgnoreCase(CellStyleConstants.VALIDATED)) {
            cell3.setCellValue(performServiceAnalysisDTO.getServiceAnalysisByCommunityIdResponseList()
                    .get(i).getCompleteCaseStatus()
                    .getCreatedDate());
        }
    }

    private void regestrationInfoMapping(HashMap<String, Long> column, LinkedList<String> columnName, Row rows,
                                         GetApplicantByFilterResponse regDetails, CellStyle cellStyle,PerformServiceAnalysisDTO performServiceAnalysisDTO) {
    	String communityId=performServiceAnalysisDTO.getCommunityId();
    	
    	Cell cell;
    	if(communityId.equalsIgnoreCase("6b35af9c8d47f9beebc5d0535dc09cd5")) {
    		cell = rows.createCell(5);
    	}
    	else {
            cell = rows.createCell(14); // onboarding date column number needs to be set here

    	}
       
        cell.setCellStyle(cellStyle);
        cell.setCellValue(regDetails.getOnboardingDate());
        List<JSONObject> regQuestionAnswerList = regDetails.getRegistrationInfoList().getQuestionAnswerList();
        for (JSONObject regQuesAnswers : regQuestionAnswerList) {
            try {
                if (regQuesAnswers.get("name") != null && regQuesAnswers.get("responseList") != null) {
                    setCellValues(column, columnName, rows, regQuesAnswers);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private static void setCellValues(HashMap<String, Long> column, LinkedList<String> columnName, Row rows, JSONObject regQuesAnswers) {
        for (String columns : columnName) {
        	if (regQuesAnswers.get("commonIdentifier")!=null && columns.equalsIgnoreCase(regQuesAnswers.get("commonIdentifier").toString())) {
                JSONArray jsonArray = regQuesAnswers.getJSONArray("responseList");
                if (!jsonArray.isEmpty()) {
                    rows.createCell(Integer.valueOf(Long.toString(column.get(columns))))
                            .setCellValue(jsonArray.toString().replace("[", "").replace("]", "").replace("\"", ""));
                }
                break;
            }
            if (columns.equalsIgnoreCase(regQuesAnswers.get("name").toString())) {
                JSONArray jsonArray = regQuesAnswers.getJSONArray("responseList");
                if (!jsonArray.isEmpty()) {
                    rows.createCell(Integer.valueOf(Long.toString(column.get(columns))))
                            .setCellValue(jsonArray.toString().replace("[", "").replace("]", "").replace("\"", ""));
                }
                break;
            }
        }
    }

    private void serviceDepQues(HashMap<String, Long> column, LinkedList<String> columnName, Row rows,
                                List<QuestionResponseAnalysis> qr, int i) {
        for (QuestionResponseAnalysis quesRespo : qr) {
            serviceDepQuesMapping(column, columnName, rows, quesRespo); // Pass 'i' here
            if (quesRespo.getDependentQuestionResponse() != null
                    && !quesRespo.getDependentQuestionResponse().isEmpty()) {
                serviceDepQues(column, columnName, rows, quesRespo.getDependentQuestionResponse(), i);
            }
        }
    }

//    private void serviceQuesMapping(HashMap<String, Long> column, LinkedList<String> columnName, Row rows,
//                                    QuestionResponseAnalysis qr) {
//        for (String columnNam : columnName) {
//            if (qr.getQuestionName() != null && columnNam.split("_")[0].
//                    equalsIgnoreCase(String.valueOf(qr.getQuestionId())) &&
//                    qr.getResponse() != null && !qr.getResponse().isEmpty()) {
//                    String[] response = new String[qr.getResponse().size()];
//                    for (int m = 0; m < qr.getResponse().size(); m++) {
//                        response[m] = qr.getResponse().get(m);
//                    }
//                    String resp = String.join(",", response);
//                    rows.createCell(Integer.valueOf(Long.toString(column.get(columnNam)))).setCellValue(resp);
//                    break;
//            }
//        }
//
//    }
    
    
	private void serviceQuesMapping(HashMap<String, Long> column, LinkedList<String> columnName, Row rows,
			QuestionResponseAnalysis qr) {

		if (qr.getQuestionId() == null || qr.getResponse() == null || qr.getResponse().isEmpty()) {
			return;
		}

		for (String colName : columnName) {
			String[] parts = colName.split("_");
			if (parts.length < 2)
				continue;

// Last part is question name, the rest are question IDs
			String[] idParts = Arrays.copyOfRange(parts, 0, parts.length - 1);

// Convert numeric IDs
			List<Long> ids = Arrays.stream(idParts).filter(p -> p.matches("\\d+")).map(Long::valueOf)
					.collect(Collectors.toList());

// Check if current questionId exists among these IDs
			if (ids.contains(qr.getQuestionId())) {
				String resp = String.join(",", qr.getResponse());
				Long columnIndex = column.get(colName);

				if (columnIndex != null) {
					rows.createCell(columnIndex.intValue()).setCellValue(resp);
				} else {
					logger.error("Column not found for: {}", colName);
				}

				break; // found matching column, stop further checks
			}
		}
	}

//    private void serviceDepQuesMapping(HashMap<String, Long> column, LinkedList<String> columnName, Row rows,
//                                       QuestionResponseAnalysis qr, Long mainQuestionId) {
//        for (String columnNam : columnName) {
//            if (qr.getQuestionName() != null
//                    && columnNam.equalsIgnoreCase(String.valueOf(mainQuestionId) + "_" + qr.getQuestionName().trim())
//            && qr.getResponse() != null && !qr.getResponse().isEmpty()) {
//                    String[] response = new String[qr.getResponse().size()];
//                    for (int m = 0; m < qr.getResponse().size(); m++) {
//                        response[m] = qr.getResponse().get(m);
//                    }
//                    String resp = String.join(",", response);
//
//                    Long columnIndex = column.get(columnNam);
//                    if (columnIndex != null) {
//                        rows.createCell(columnIndex.intValue()).setCellValue(resp);
//                    } else {
//                        // Handle the case where the column name is not found in the map
//                       logger.error("Column name not found in map: {}", columnNam);
//                    }
//                    break;
//            }
//        }
//    }
    
	private void serviceDepQuesMapping(HashMap<String, Long> column, LinkedList<String> columnName, Row rows,
			QuestionResponseAnalysis qr) {
		if (qr.getQuestionName() == null || qr.getResponse() == null || qr.getResponse().isEmpty()) {
			return;
		}

		for (String colName : columnName) {
// Example column name format: "1_2_3_4_5_County"
			String[] parts = colName.split("_");
			if (parts.length < 2)
				continue;

// Extract question IDs and question name from column name
			String[] questionIdParts = Arrays.copyOfRange(parts, 0, parts.length - 1);

// Convert to Long list for easier matching
			List<Long> questionIds = Arrays.stream(questionIdParts).filter(id -> id.matches("\\d+")).map(Long::valueOf)
					.collect(Collectors.toList());

// Check if current questionId belongs to this column & names match
			if (questionIds.contains(qr.getQuestionId())) {

				String resp = String.join(",", qr.getResponse());
				Long columnIndex = column.get(colName);

				if (columnIndex != null) {
					rows.createCell(columnIndex.intValue()).setCellValue(resp);
				} else {
					logger.error("Column name not found in map: {}", colName);
				}
				break;
			}
		}
	}

}
