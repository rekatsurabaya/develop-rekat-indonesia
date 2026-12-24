package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.constants.CaseSetConstants;
import com.dure.imonitor.cases.pojo.FormQuestionForFilter;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.request.RegistrationQuestionFilterRequest;
import com.dure.imonitor.cms.model.ContentData;
import com.dure.imonitor.cms.pojo.FormQuestions;
import com.dure.imonitor.cms.repos.ContentDataRepository;
import com.dure.imonitor.getinvolved.request.GetQuestionsByServiceRequest;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.response.*;
import com.dure.imonitor.getinvolved.service.GetInvolvedService;
import com.dure.imonitor.getinvolved.service.RegistrationService;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class QuestionProcessingUtil {
    private final GetInvolvedService getInvolvedService;
    private final RegistrationService registrationService;

    /**
     * Processes the questions for each service in the given list and returns the updated count.
     *
     * @param rowhead the row in the Excel sheet where the questions will be added
     * @param count the initial count of questions
     * @param userDTO the user data transfer object containing user information
     * @param column a map to store the column names and their corresponding indices
     * @param columnName a list to store the names of the columns
     * @param getQuestionsByServiceRequest the request object containing the service ID and other parameters
     * @param serviceLists the list of services for which the questions need to be processed
     * @return the updated count of questions after processing all services
     */
    public int processQuestionsAndGetCount(Row rowhead, int count, UserDTO userDTO, Map<String, Long> column, List<String> columnName, GetQuestionsByServiceRequest getQuestionsByServiceRequest, List<GetServiceByCommunityIdResponse> serviceLists) {
        for (GetServiceByCommunityIdResponse services : serviceLists) {
            Long serviceIdforques = services.getId();
            getQuestionsByServiceRequest.setServiceId(serviceIdforques);
            
            
            //new aboli
            // Log to confirm selectedOption is present
            System.out.println("=== selectedOption being passed => "
                + getQuestionsByServiceRequest.getSelectedOption());

            List<GetQuestionsByServiceResponse> serviceQuestionsResponseList = getInvolvedService
                    .getQuestionsByServiceId(getQuestionsByServiceRequest, userDTO);
            
            

            Set<Long> serviceQuesIds = new HashSet<>();

            for (GetQuestionsByServiceResponse questionResponse : serviceQuestionsResponseList) {
                count = getCount(rowhead, count, column, columnName, serviceQuesIds, questionResponse);
            }
        }
        return count;
    }

    /**
     * Processes the questions for a given service and updates the count.
     *
     * @param rowhead the row in the Excel sheet where the questions will be added
     * @param count the initial count of questions
     * @param column a map to store the column names and their corresponding indices
     * @param columnName a list to store the names of the columns
     * @param serviceQuesIds a set to store the IDs of the service questions
     * @param questionResponse the response object containing the questions for the service
     * @return the updated count of questions after processing the service
     */
    private int getCount(Row rowhead, int count, Map<String, Long> column, List<String> columnName, Set<Long> serviceQuesIds, GetQuestionsByServiceResponse questionResponse) {
        for (ServiceQuestionnaireResponse serviceQuestionnaireResponse : questionResponse
                .getQuestionnaire()) {
            serviceQuesIds.add(serviceQuestionnaireResponse.getId());
            if (serviceQuestionnaireResponse.getIsActive() != null
                    && serviceQuestionnaireResponse.getIsActive()) {
                String serviceparentQuestionName = serviceQuestionnaireResponse.getQuestion();
                if (serviceparentQuestionName == null) {
                    continue;
                }
                serviceparentQuestionName = serviceparentQuestionName.trim();
                count++;
                columnName.add(String.valueOf(serviceQuestionnaireResponse.getId()) + "_"
                        + serviceparentQuestionName);
                column.put(serviceQuestionnaireResponse.getId() + "_" + serviceparentQuestionName,
                        (long) count);
                rowhead.createCell(count).setCellValue(serviceparentQuestionName);

                // Process dependent questions
                count = processDependentQuestionsforServiceQues(
                        serviceQuestionnaireResponse.getDependentQuestionsList(), column, columnName,
                        rowhead, count);

                // Process sub-dependent questions
               // count = processSubDependentQuestions(rowhead, count, columnName, serviceQuestionnaireResponse,column);
            }
        }
        return count;
    }

    /**
     * Processes sub-dependent questions for a given service questionnaire response and updates the count.
     *
     * @param rowhead the row in the Excel sheet where the questions will be added
     * @param count the initial count of questions
     * @param columnName a list to store the names of the columns
     * @param serviceQuestionnaireResponse the response object containing the service questionnaire
     * @param column 
     * @return the updated count of questions after processing the sub-dependent questions
     */
    private int processSubDependentQuestions(Row rowhead, int count, List<String> columnName, ServiceQuestionnaireResponse serviceQuestionnaireResponse, Map<String, Long> column) {
        List<DependentQuestionsResponse> subDependentQuestions = serviceQuestionnaireResponse
                .getDependentQuestionsList();
        if (subDependentQuestions != null && !subDependentQuestions.isEmpty()) {
            for (DependentQuestionsResponse subdependentQuestion : subDependentQuestions) {
                if (subdependentQuestion != null && subdependentQuestion.getIsActive()) {
                    String serviceSubdependentQuestionName = subdependentQuestion.getQuestion()
                            .trim();
                    List<DependentQuestionsResponse> dependentQuestionsList = subdependentQuestion
                            .getDependentQuestionsList();
                    column.put(serviceQuestionnaireResponse.getId() + "_" + serviceSubdependentQuestionName,
                            (long) count);
                    count = processDependentQuestionsforServiceQues(
                    		dependentQuestionsList, column, columnName,
                            rowhead, count);
                    //count = getDependentQuestionsCount(rowhead, count, columnName, serviceSubdependentQuestionName, dependentQuestionsList);
                }
            }
        }
        return count;
    }

    /**
     * Updates the count of questions and adds the sub-dependent question to the column if it does not already exist.
     *
     * @param rowhead the row in the Excel sheet where the questions will be added
     * @param count the initial count of questions
     * @param columnName a list to store the names of the columns
     * @param serviceSubdependentQuestionName the name of the sub-dependent question
     * @param dependentQuestionsList the list of dependent questions
     * @return the updated count of questions after processing the dependent questions
     */
    private static int getDependentQuestionsCount(Row rowhead, int count, List<String> columnName, String serviceSubdependentQuestionName, List<DependentQuestionsResponse> dependentQuestionsList) {
        if (dependentQuestionsList != null && !dependentQuestionsList.isEmpty()) {
            DependentQuestionsResponse dependentQuestiondata = dependentQuestionsList
                    .get(0);

            if (dependentQuestiondata != null) {
                long id = dependentQuestiondata.getQuestionId();
                String columnKey = String.valueOf(id) + "_"
                        + serviceSubdependentQuestionName;

                // Check if the columnKey already exists in columnName
                if (!columnName.contains(columnKey)) {
                    count++;
                    columnName.add(columnKey);
                    rowhead.createCell(count)
                            .setCellValue(serviceSubdependentQuestionName);
                }
            }
        }
        return count;
    }

    /**
     * Processes the dependent questions for a given service questionnaire and updates the count.
     *
     * @param dependentQuestionsList the list of dependent questions to be processed
     * @param column a map to store the column names and their corresponding indices
     * @param columnName a list to store the names of the columns
     * @param rowhead the row in the Excel sheet where the questions will be added
     * @param count the initial count of questions
     * @param subCountyProcessed a set to store the names of processed sub-counties
     * @return the updated count of questions after processing the dependent questions
     */
    private int processDependentQuestionsforServiceQues(List<DependentQuestionsResponse> dependentQuestionsList,
                                                        Map<String, Long> column, List<String> columnName, Row rowhead, int count) {
        if (dependentQuestionsList == null) {
            return count;
        }

        for (DependentQuestionsResponse dependentQuestion : dependentQuestionsList) {
            count = processSingleDependentQuestion(dependentQuestion, column, columnName, rowhead, count);
        }

        return count;
    }

    /**
     * Processes a single dependent question and updates the count.
     *
     * @param dependentQuestion the dependent question to be processed
     * @param column a map to store the column names and their corresponding indices
     * @param columnName a list to store the names of the columns
     * @param rowhead the row in the Excel sheet where the questions will be added
     * @param count the initial count of questions
     * @param subCountyProcessed a set to store the names of processed sub-counties
     * @return the updated count of questions after processing the dependent question
     */
    private int processSingleDependentQuestion(DependentQuestionsResponse dependentQuestion, Map<String, Long> column,
                                               List<String> columnName, Row rowhead, int count) {
        if (dependentQuestion.getIsActive() == null || !dependentQuestion.getIsActive()) {
            return count;
        }

        List<String> excelIdentifiers = Arrays.asList("excelissue", "excelwhere");
        
        String servicedependentQuestionName = dependentQuestion.getQuestion();
        if (servicedependentQuestionName == null) {
            return count;
        }
        if(dependentQuestion.getCommonIdentifier()!=null && (CaseSetConstants.SUB_COUNTY_NAME_SERVICE.equalsIgnoreCase(dependentQuestion.getCommonIdentifier())||
        		CaseSetConstants.FACILITY_SERVICE.equalsIgnoreCase(dependentQuestion.getCommonIdentifier())))
        {
        	 servicedependentQuestionName = dependentQuestion.getCommonIdentifier().trim();
        }

        servicedependentQuestionName = servicedependentQuestionName.trim();

            count = addColumnAndCell(dependentQuestion, column, columnName, rowhead, count, servicedependentQuestionName);
        

        return count;
    }

    /**
     * Adds a column and cell for the given dependent question and updates the count.
     *
     * @param dependentQuestion the dependent question to be processed
     * @param column a map to store the column names and their corresponding indices
     * @param columnName a list to store the names of the columns
     * @param rowhead the row in the Excel sheet where the questions will be added
     * @param count the initial count of questions
     * @param servicedependentQuestionName the name of the dependent question
     * @param subCountyProcessed a set to store the names of processed sub-counties
     * @return the updated count of questions after processing the dependent questions
     */
//    private int addColumnAndCell(DependentQuestionsResponse dependentQuestion, Map<String, Long> column,
//                                 List<String> columnName, Row rowhead, int count, String servicedependentQuestionName,
//                                 Set<String> subCountyProcessed) {
//        count++;
//        columnName.add(String.valueOf(dependentQuestion.getQuestionId()) + "_" + servicedependentQuestionName);
//        column.put(dependentQuestion.getQuestionId() + "_" + servicedependentQuestionName, (long) count);
//        rowhead.createCell(count).setCellValue(servicedependentQuestionName);
//
//        if (CaseSetConstants.SUB_COUNTY_NAME.equalsIgnoreCase(servicedependentQuestionName)) {
//            subCountyProcessed.add(servicedependentQuestionName);
//        }
//
//        return processDependentQuestionsforServiceQues(dependentQuestion.getDependentQuestionsList(), column, columnName, rowhead, count, subCountyProcessed);
//    }
    
	private int addColumnAndCell(DependentQuestionsResponse dependentQuestion, Map<String, Long> column,
			List<String> columnName, Row rowhead, int count, String servicedependentQuestionName) {

// Check if a column with same question name already exists
		Optional<String> existingColumnOpt = columnName.stream()
				.filter(name -> name.endsWith("_" + servicedependentQuestionName)).findFirst();

		if (existingColumnOpt.isPresent() && (CaseSetConstants.SUB_COUNTY_NAME_SERVICE.equalsIgnoreCase(dependentQuestion.getCommonIdentifier())||
        		CaseSetConstants.FACILITY_SERVICE.equalsIgnoreCase(dependentQuestion.getCommonIdentifier()))) {
// Column already exists -> append the new questionId
			String existingColumnName = existingColumnOpt.get();

// Split and update ID part
			String[] parts = existingColumnName.split("_");
			String questionName = parts[parts.length - 1];
			String[] ids = Arrays.copyOfRange(parts, 0, parts.length - 1);

// Append new ID if not already present
			List<String> idList = new ArrayList<>(Arrays.asList(ids));
			if (!idList.contains(String.valueOf(dependentQuestion.getId()))) {
				idList.add(String.valueOf(dependentQuestion.getId()));
			}

// Create merged name like 1_2_3_SubCounty
			String mergedColumnName = String.join("_", idList) + "_" + questionName;

// Update columnName list and map
			int existingIndex = columnName.indexOf(existingColumnName);
			if (existingIndex >= 0) {
				columnName.set(existingIndex, mergedColumnName);
			}

			Long columnIndex = column.remove(existingColumnName);
			column.put(mergedColumnName, columnIndex);

			//logger.info("Merged column: {} -> {}", existingColumnName, mergedColumnName);
			return processDependentQuestionsforServiceQues(dependentQuestion.getDependentQuestionsList(), column,
					columnName, rowhead, count);
		}

// If no existing column found, create new
		count++;
		String newColumnName = dependentQuestion.getId() + "_" + servicedependentQuestionName;
		columnName.add(newColumnName);
		column.put(newColumnName, (long) count);
		rowhead.createCell(count).setCellValue(servicedependentQuestionName);
		return processDependentQuestionsforServiceQues(dependentQuestion.getDependentQuestionsList(), column,
				columnName, rowhead, count);
	}

    /**
     * Processes the parent and dependent questions and updates the count.
     *
     * @param rowhead the row in the Excel sheet where the questions will be added
     * @param count the initial count of questions
     * @param column a map to store the column names and their corresponding indices
     * @param columnName a list to store the names of the columns
     * @param questionsList the list of registration questions to be processed
     * @param facilityQuestionIds 
     * @param districtQuestionIds 
     */
    public void processParentAndDependentQuestions(Row rowhead, int count, Map<String, Long> column, List<String> columnName, List<GetRegistrationQuestionsResponse> questionsList) {
        
    	for (GetRegistrationQuestionsResponse question : questionsList) {
            RegistrationQuestionResponse parentQuestion = question.getQuestionList().get(0);
            if (parentQuestion.getIsActive() != null
                    && parentQuestion.getIsActive()) {
                String parentQuestionName = parentQuestion.getName();
                if (parentQuestionName == null) {
                    continue;
                }
                if (!parentQuestion.getType().equalsIgnoreCase("Image")) {
                    count++;
                    columnName.add(parentQuestionName);
                    column.put(parentQuestionName, (long) count);
                    rowhead.createCell(count).setCellValue(parentQuestionName);
                }

                // Process dependent questions of this parent question
                for (RegistrationDependentQuestionsResponse dependentQuestion : parentQuestion
                        .getDependentQuestionsList()) {
                    count = processDependentQuestionsforRegistrationQues(dependentQuestion, 1, column, columnName,
                            rowhead, count);
                }
            }
        }
    }

    /**
     * Processes the dependent questions for a registration questionnaire and updates the count.
     *
     * @param dependentQuestion the dependent question to be processed
     * @param depth the depth level of the dependent question in the hierarchy
     * @param column a map to store the column names and their corresponding indices
     * @param columnName a list to store the names of the columns
     * @param rowhead the row in the Excel sheet where the questions will be added
     * @param count the initial count of questions
     * @param facilityQuestionIds 
     * @param districtQuestionIds 
     * @return the updated count of questions after processing the dependent questions
     */
    public int processDependentQuestionsforRegistrationQues(RegistrationDependentQuestionsResponse dependentQuestion,
                                                            int depth, Map<String, Long> column, List<String> columnName, Row rowhead, int count) {
        if (dependentQuestion.getIsActive() != null && dependentQuestion.getIsActive()) {
            String dependentQuestionName = dependentQuestion.getName().trim();

            // Process only if its not "SUB-COUNTY NAME" or if it is, and not been processed yet for the current parent question
            if(CaseSetConstants.District.equalsIgnoreCase(dependentQuestion.getCommonIdentifier())&&  !column.containsKey(dependentQuestion.getCommonIdentifier()))
            {
            	count++;
                columnName.add(dependentQuestion.getCommonIdentifier());
                column.put(dependentQuestion.getCommonIdentifier(), (long) count);
                rowhead.createCell(count).setCellValue(dependentQuestion.getCommonIdentifier());
                }
            if(CaseSetConstants.Facility.equalsIgnoreCase(dependentQuestion.getCommonIdentifier())&&  !column.containsKey(dependentQuestion.getCommonIdentifier()))
            {
            	count++;
                columnName.add(dependentQuestion.getCommonIdentifier());
                column.put(dependentQuestion.getCommonIdentifier(), (long) count);
                rowhead.createCell(count).setCellValue(dependentQuestion.getCommonIdentifier());
            }
            if(!CaseSetConstants.Facility.equalsIgnoreCase(dependentQuestion.getCommonIdentifier())&&
            		!CaseSetConstants.District.equalsIgnoreCase(dependentQuestion.getCommonIdentifier())) {
                count++;
                columnName.add(dependentQuestionName);
                column.put(dependentQuestionName, (long) count);
                rowhead.createCell(count).setCellValue(dependentQuestionName);
            }
            // Process dependent questions of this dependent question
            for (RegistrationDependentQuestionsResponse subDependentQuestion : dependentQuestion.getDependentQuestionsList()) {
                count = processDependentQuestionsforRegistrationQues(subDependentQuestion, depth + 1, column, columnName, rowhead, count);
            }
        }
        return count;
    }

    /**
     * Generates a list of form questions for filtering if the content is present.
     *
     * @param registrationQuestionFilterRequest the request containing the community ID, language ID, and content ID
     * @param formQuestionForFilterList the list to store the form questions for filtering
     * @param contentDataRepository the repository to fetch content data
     * @param userRegistrationInfoRepository the repository to fetch user registration information
     */
    public static void generateQuestionFilterListIfContentPresent(RegistrationQuestionFilterRequest registrationQuestionFilterRequest,
                                                                  List<FormQuestionForFilter> formQuestionForFilterList,
                                                                  ContentDataRepository contentDataRepository,
                                                                  UserRegistrationInfoRepository userRegistrationInfoRepository) {
        ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentId(
                registrationQuestionFilterRequest.getCommunityId(),
                registrationQuestionFilterRequest.getLanguageId(),
                registrationQuestionFilterRequest.getContentId());

        if (contentData == null || contentData.getContentList() == null
                || contentData.getContentList().isEmpty()
                || contentData.getContentList().get(0).getQuestionList() == null) {
            return;
        }

        for (FormQuestions fm : contentData.getContentList().get(0).getQuestionList()) {
            FormQuestionForFilter formQuestionForFilter = createFormQuestionForFilter(fm, registrationQuestionFilterRequest, userRegistrationInfoRepository);
            formQuestionForFilterList.add(formQuestionForFilter);
        }
    }

    private static FormQuestionForFilter createFormQuestionForFilter(FormQuestions fm, RegistrationQuestionFilterRequest registrationQuestionFilterRequest, UserRegistrationInfoRepository userRegistrationInfoRepository) {
        if (!fm.getQuestionType().equalsIgnoreCase("text")) {
            return new FormQuestionForFilter(fm.getQuestionId(), fm.getQuestionName(), fm.getName(), fm.getQuestionType(), fm.getOptionMap(), null);
        } else {
            Set<Object> responseObjList = getResponseObjList(fm, registrationQuestionFilterRequest, userRegistrationInfoRepository);
            return new FormQuestionForFilter(fm.getQuestionId(), fm.getQuestionName(), fm.getName(), fm.getQuestionType(), fm.getOptionMap(), responseObjList);
        }
    }

    private static Set<Object> getResponseObjList(FormQuestions fm, RegistrationQuestionFilterRequest registrationQuestionFilterRequest, UserRegistrationInfoRepository userRegistrationInfoRepository) {
        List<UserRegistrationInfo> userRegistrationInfoList = userRegistrationInfoRepository
                .findByCommunityIdAndRegistrationInfoList_RegistrationInfo_QuestionId(
                        registrationQuestionFilterRequest.getCommunityId(), fm.getQuestionId());
        Set<Object> responseObjList = new HashSet<>();
        for (UserRegistrationInfo userRegistrationInfo : userRegistrationInfoList) {
            for (RegistrationInfo registrationInfo : userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo()) {
                if (fm.getQuestionId().equals(registrationInfo.getQuestionId())) {
                    responseObjList.addAll(registrationInfo.getResponse());
                }
            }
        }
        return responseObjList;
    }

    /**
     * Generates a list of form questions for filtering if the content is absent.
     *
     * @param registrationQuestionFilterRequest the request containing the community ID and language ID
     * @param formQuestionForFilterList the list to store the form questions for filtering
     * @param userRegistrationInfoRepository the repository to fetch user registration information
     */
    public void generateQuestionFilterLisIfContentAbsent(RegistrationQuestionFilterRequest registrationQuestionFilterRequest,
                                                         List<FormQuestionForFilter> formQuestionForFilterList,
                                                         UserRegistrationInfoRepository userRegistrationInfoRepository) {
//        GetRegistrationQuestionsRequest getRegistrationQuestionsRequest = new GetRegistrationQuestionsRequest(
//                registrationQuestionFilterRequest.getCommunityId(),
//                Long.valueOf(registrationQuestionFilterRequest.getLanguageId()));
//
//        List<GetRegistrationQuestionsAppResponse> getregistrationQuestionResponseList = registrationService
//                .getRegistrationQuestions(getRegistrationQuestionsRequest, null);
//
//        if (getregistrationQuestionResponseList != null && !getregistrationQuestionResponseList.isEmpty()) {
//            getregistrationQuestionResponseList.forEach(registrationAppResponse ->
//                    registrationAppResponse.getQuestionList().forEach(registrationQuestion ->
//                            processRegistrationQuestion(registrationQuestion, registrationQuestionFilterRequest, formQuestionForFilterList, userRegistrationInfoRepository)
//                    )
//            );
//        }
    	 GetRegistrationQuestionsRequest getRegistrationQuestionsRequest =
    	            new GetRegistrationQuestionsRequest(
    	                    registrationQuestionFilterRequest.getCommunityId(),
    	                    Long.valueOf(registrationQuestionFilterRequest.getLanguageId()));
    	 
    	    List<GetRegistrationQuestionsAppResponse> getregistrationQuestionResponseList =
    	            registrationService.getRegistrationQuestions(getRegistrationQuestionsRequest, null);
    	 
    	    if (getregistrationQuestionResponseList == null || getregistrationQuestionResponseList.isEmpty()) {
    	        return;
    	    }
    	    
    	    List<RegistrationQuestionAppResponse> textQuestions =
    	            getregistrationQuestionResponseList.stream()
    	                    .flatMap(r -> r.getQuestionList().stream())
    	                    .filter(q -> "text".equalsIgnoreCase(q.getType()))
    	                    .collect(Collectors.toList());
    	 
    	    if (textQuestions.isEmpty()) {
    	        return;
    	    }
    	    
    	    List<Integer> questionIds = textQuestions.stream()
    	            .map(q -> q.getQuestionId().intValue())
    	            .collect(Collectors.toList());
    	 
    	    List<UserRegistrationInfo> allUserRegistrationInfos =
    	            userRegistrationInfoRepository
    	                    .findByCommunityIdAndRegistrationInfoList_RegistrationInfo_QuestionIdIn(
    	                            registrationQuestionFilterRequest.getCommunityId(),
    	                            questionIds);
    	    
    	    
    	    Map<Integer, Set<Object>> responsesByQuestionId = new HashMap<>();
    	    
    	    for (UserRegistrationInfo uri : allUserRegistrationInfos) {
    	        if (uri.getRegistrationInfoList() == null) continue;
    	        for (RegistrationInfo info : uri.getRegistrationInfoList().getRegistrationInfo()) {
    	            // only collect questionIds we actually need
    	            if (questionIds.contains(info.getQuestionId())) {
    	                responsesByQuestionId
    	                        .computeIfAbsent(info.getQuestionId(), k -> new HashSet<>())
    	                        .addAll(info.getResponse());
    	            }
    	        }
    	    }
    	    
    	 // ── Step 5: build response list — pure in-memory, zero DB calls ──
    	    for (RegistrationQuestionAppResponse question : textQuestions) {
    	        int qId = question.getQuestionId().intValue();
    	        Set<Object> responses = responsesByQuestionId.getOrDefault(qId, Collections.emptySet());
    	 
    	        formQuestionForFilterList.add(new FormQuestionForFilter(
    	                qId,
    	                question.getQuestion(),
    	                question.getName(),
    	                question.getType(),
    	                question.getOptionMap(),
    	                responses));
    	    }
    	
    }

//    private void processRegistrationQuestion(RegistrationQuestionAppResponse registrationQuestion,
//                                             RegistrationQuestionFilterRequest registrationQuestionFilterRequest,
//                                             List<FormQuestionForFilter> formQuestionForFilterList,
//                                             UserRegistrationInfoRepository userRegistrationInfoRepository) {
//        if (registrationQuestion.getType() != null && registrationQuestion.getType().equalsIgnoreCase("text")) {
//            Set<Object> responseObjList = new HashSet<>();
//            List<UserRegistrationInfo> userRegistrationInfoList = userRegistrationInfoRepository
//                    .findByCommunityIdAndRegistrationInfoList_RegistrationInfo_QuestionId(
//                            registrationQuestionFilterRequest.getCommunityId(),
//                            registrationQuestion.getQuestionId().intValue());
//
//            userRegistrationInfoList.forEach(userRegistrationInfo ->
//                    userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo().forEach(registrationInfo -> {
//                        if (registrationQuestion.getQuestionId().intValue() == registrationInfo.getQuestionId()) {
//                            responseObjList.addAll(registrationInfo.getResponse());
//                        }
//                    })
//            );
//
//            FormQuestionForFilter formQuestionForFilter = new FormQuestionForFilter(
//                    registrationQuestion.getQuestionId().intValue(),
//                    registrationQuestion.getQuestion(), registrationQuestion.getName(),
//                    registrationQuestion.getType(), registrationQuestion.getOptionMap(),
//                    responseObjList);
//
//            formQuestionForFilterList.add(formQuestionForFilter);
//        }
//    }

    public QuestionResponse prepareDepQuestionList(List<QuestionResponse> questionResponseList, QuestionResponse quesResp, List<QuestionResponse> depQuesList, List<GetQuestionsByServiceResponse> serviceListLikeDashbaord) {
        for (GetQuestionsByServiceResponse serviceList : serviceListLikeDashbaord) {

            for (ServiceQuestionnaireResponse service : serviceList.getQuestionnaire()) {

                if (Boolean.TRUE.equals(service.getIsActive())) {
                    quesResp = new QuestionResponse();
                    quesResp.setId(service.getId());
                    quesResp.setQuestion(service.getQuestion());
                    quesResp.setDescription(service.getDescription());
                    quesResp.setType(service.getType());
                    quesResp.setTitle(service.getTitle());
                    quesResp.setOptionMap(service.getOptionMap());
                    quesResp.setSelectedOption(null);
                    generateDepQuesList(depQuesList, service);
                    quesResp.setDependentQuestionResponse(depQuesList);
                    questionResponseList.add(quesResp);
                }
            }
        }
        return quesResp;
    }

    private void generateDepQuesList(List<QuestionResponse> depQuesList, ServiceQuestionnaireResponse service) {
        QuestionResponse depQuesResp;
        if (service.getDependentQuestionsList() != null && !service.getDependentQuestionsList().isEmpty()) {
            for (DependentQuestionsResponse depQues : service.getDependentQuestionsList()) {
                if (Boolean.TRUE.equals(depQues.getIsActive())) {
                    depQuesResp = new QuestionResponse();
                    serviceDepQuesCreation(depQuesResp, depQues);
                    depQuesList.add(depQuesResp);
                }
            }

        }
    }

    public void serviceDepQuesCreation(QuestionResponse depQuesResp,
                                       DependentQuestionsResponse depQues) {
        depQuesResp.setId(depQues.getId());
        depQuesResp.setQuestion(depQues.getQuestion());
        depQuesResp.setType(depQues.getType());
        depQuesResp.setTitle(depQues.getTitle());
        depQuesResp.setOptionMap(depQues.getOptionMap());
        depQuesResp.setSelectedOption(depQues.getSelectedOption() != null ? depQues.getSelectedOption() : null);
        depQuesResp.setIsMandatory(depQues.getIsMandatory());


        if (depQues.getDependentQuestionsList() != null
                && !depQues.getDependentQuestionsList().isEmpty()
        && Boolean.TRUE.equals(depQues.getIsActive())) {
                List<QuestionResponse> depInsidedepQuesList = new ArrayList<>();
                for (DependentQuestionsResponse depInsideDep : depQues.getDependentQuestionsList()) {
                    QuestionResponse depInsideDeQuesp = new QuestionResponse();
                    List<QuestionResponse> tempdepInsidedepQuesList = new ArrayList<>();
                    serviceDepQuesCreation(depInsideDeQuesp, depInsideDep);
                    tempdepInsidedepQuesList.add(depInsideDeQuesp);
                    depInsidedepQuesList.addAll(tempdepInsidedepQuesList);
                    depQuesResp.setDependentQuestionResponse(depInsidedepQuesList);
                }
        }
    }
}