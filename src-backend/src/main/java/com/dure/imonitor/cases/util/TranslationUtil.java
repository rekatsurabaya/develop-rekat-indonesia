package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.request.GetCaseDetailsForServiceRequest;
import com.dure.imonitor.cases.response.GetServiceAnalysisByCommunityIdResponse;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.getinvolved.repos.ServiceDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.ServiceQuestionsRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class TranslationUtil {
    Logger logger = LoggerFactory.getLogger(TranslationUtil.class);

    private final MongoTemplate mongoTemplate;
    private final MasterServiceRepository masterServiceRepository;
    private final ServiceQuestionsRepository serviceQuestionsRepository;
    private final ServiceDependentQuestionsRepository serviceDependentQuestionsRepository;

    /**
     * Retrieves the translations for the given community ID and language ID.
     *
     * @param communityId the ID of the community
     * @param languageId the ID of the language
     * @return a map containing the translations, where the key is the label and the value is the translation
     */
    public Map<String, String> getTranslations(String communityId, Long languageId) {
        Query query1 = new Query(Criteria.where("communityId").is(communityId))
                .addCriteria(Criteria.where("languageId").is(languageId))
                .addCriteria(Criteria.where("labelType").is("Dashboard"))
                .addCriteria(Criteria.where("isactive").is(true));
        query1.fields().include("label");
        Map<String, String> translations = new HashMap<>();
        try {
            translations = Optional.ofNullable(mongoTemplate.findOne(query1, Translations.class))
                    .map(Translations::getLabel)
                    .orElse(new HashMap<>());
        } catch (Exception e) {
            logger.info("Translation Not found");
        }
        return translations;
    }

    /**
     * Sorts the given list of GetServiceAnalysisByCommunityIdResponse objects by their created date in descending order.
     * If the created date is null for both objects being compared, they are considered equal.
     * If the created date is null for one object, it is considered greater than the other.
     *
     * @param getServiceAnalysisByCommunityIdResponseList the list of GetServiceAnalysisByCommunityIdResponse objects to be sorted
     */
    public static void sortServiceAnalysis(List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdResponseList) {
        Collections.sort(getServiceAnalysisByCommunityIdResponseList, (data1, data2) -> {
            if (data1.getCreatedDate() == null && data2.getCreatedDate() == null) {
                return 0;
            } else if (data1.getCreatedDate() == null) {
                return 1;
            } else if (data2.getCreatedDate() == null) {
                return -1;
            }
            return data2.getCreatedDate().compareTo(data1.getCreatedDate());
        });
    }

    /**
     * Translates the case set to the selected language.
     *
     * @param getCaseDetailsForServiceRequest the request containing the selected language and other details
     * @param caseSet the case set to be translated
     * @param serviceQuestionList the list of service questions
     * @param serviceDependentQuestionList the list of service dependent questions
     * @return the translated case set
     */
    public CaseSetForService translateToSelectedLanguage(
            GetCaseDetailsForServiceRequest getCaseDetailsForServiceRequest, CaseSetForService caseSet, List<ServiceQuestions> serviceQuestionList, List<ServiceDependentQuestions> serviceDependentQuestionList) {

        MasterService masterService = masterServiceRepository.findByCommunityIdAndServiceIdAndLanguageId(
                caseSet.getCommunityId(), caseSet.getServiceId(),
                getCaseDetailsForServiceRequest.getSelectedLanguage() != null
                        ? getCaseDetailsForServiceRequest.getSelectedLanguage()
                        : 1);

        if (masterService != null) {
            caseSet.setServiceName(masterService.getName());
        }

        if (Boolean.TRUE.equals(getCaseDetailsForServiceRequest.getParentQuestionResponseFlag())) {
            List<ServiceQuestions> serviceQuestionsList = new ArrayList<>();

            serviceQuestionsList = prepareServiceQuestionList(getCaseDetailsForServiceRequest, caseSet, serviceQuestionList, serviceQuestionsList);

            Map<Long, Object> questionMap = prepareQuestionMap(serviceQuestionList, serviceQuestionsList);
            for (QuestionResponse questionResponse : caseSet.getQuestionResponse()) {
                prepareQuestionResponse(getCaseDetailsForServiceRequest, serviceDependentQuestionList, questionMap, questionResponse);
            }
        }
        return caseSet;
    }

    private void prepareQuestionResponse(GetCaseDetailsForServiceRequest getCaseDetailsForServiceRequest, List<ServiceDependentQuestions> serviceDependentQuestionList, Map<Long, Object> questionMap, QuestionResponse questionResponse) {
        if (questionMap.containsKey(questionResponse.getId())) {
            ServiceQuestions serviceQuestion = (ServiceQuestions) questionMap.get(questionResponse.getId());
            prepareInitialQuestionResponse(questionResponse, serviceQuestion);

            if (Boolean.TRUE.equals(getCaseDetailsForServiceRequest.getDependentQuestionResponseFlag())) {
                if (questionResponse.getDependentQuestionResponse() != null
                        && !questionResponse.getDependentQuestionResponse().isEmpty()) {

                    List<ServiceDependentQuestions> serviceDependentQuestionsList = new ArrayList<>();
                    serviceDependentQuestionsList = getServiceDependentQuestionsList(getCaseDetailsForServiceRequest, serviceDependentQuestionList, questionResponse, serviceDependentQuestionsList);
                    Map<Long, Object> dependantQuestionResponseMap = getLongObjectMap(serviceDependentQuestionList, serviceDependentQuestionsList);

                    prepareChildQuestionResponse(questionResponse, dependantQuestionResponseMap);
                }
            } else if (!Boolean.TRUE.equals(getCaseDetailsForServiceRequest.getDependentQuestionResponseFlag())) {
                questionResponse.setDependentQuestionResponse(null);
            }
        }
    }

    private void prepareChildQuestionResponse(QuestionResponse questionResponse, Map<Long, Object> dependantQuestionResponseMap) {
        for (QuestionResponse childQuestionResponse : questionResponse.getDependentQuestionResponse()) {
            if (serviceDependentQuestionsRepository.findById(childQuestionResponse.getId()).isPresent()) {
                ServiceDependentQuestions serviceDepQues = serviceDependentQuestionsRepository.findById(childQuestionResponse.getId()).orElse(new ServiceDependentQuestions());
                Long responseId = serviceDepQues.getSubQuestionId();

                prepareDependentQuestionResponse(dependantQuestionResponseMap, childQuestionResponse, responseId);
            }

        }
    }

    private void prepareDependentQuestionResponse(Map<Long, Object> dependantQuestionResponseMap, QuestionResponse childQuestionResponse, Long responseId) {
        if (dependantQuestionResponseMap.containsKey(responseId)) {

            ServiceDependentQuestions serviceDependentQuestions = (ServiceDependentQuestions) dependantQuestionResponseMap
                    .get(responseId);
            childQuestionResponse.setOptionMap(serviceDependentQuestions.getOptionMap() != null
                    ? serviceDependentQuestions.getOptionMap()
                    : childQuestionResponse.getOptionMap());
            childQuestionResponse.setQuestion(serviceDependentQuestions.getQuestion());
            childQuestionResponse.setTitle(
                    serviceDependentQuestions.getTitle() != null ? serviceDependentQuestions.getTitle()
                            : "");
            childQuestionResponse.setType(serviceDependentQuestions.getType());

            List<QuestionResponse> childDependentResponse = new ArrayList<>();
            if (childQuestionResponse.getDependentQuestionResponse() != null && !childQuestionResponse.getDependentQuestionResponse().isEmpty()) {
                prepareChildDependentResponse(dependantQuestionResponseMap, childQuestionResponse, childDependentResponse);
            }
            childQuestionResponse.setDependentQuestionResponse(childDependentResponse);
        }
    }

    private void prepareChildDependentResponse(Map<Long, Object> dependantQuestionResponseMap, QuestionResponse childQuestionResponse, List<QuestionResponse> childDependentResponse) {
        for (QuestionResponse childDepqQuestionResponse : childQuestionResponse.getDependentQuestionResponse()) {
            if (serviceDependentQuestionsRepository.findById(childDepqQuestionResponse.getId()).isPresent()) {
                Optional<ServiceDependentQuestions> optionalServiceChildDepQues = serviceDependentQuestionsRepository.findById(childDepqQuestionResponse.getId());
                ServiceDependentQuestions serviceChildDepQues = new ServiceDependentQuestions();
                if (optionalServiceChildDepQues.isPresent()) {
                    serviceChildDepQues = optionalServiceChildDepQues.get();
                }
                Long childDepqResponseId = serviceChildDepQues.getSubQuestionId();
                generateChildDepqQuestionResponse(dependantQuestionResponseMap, childDepqQuestionResponse, childDepqResponseId);
            }
            childDependentResponse.add(childDepqQuestionResponse);
        }
    }

    private void generateChildDepqQuestionResponse(Map<Long, Object> dependantQuestionResponseMap, QuestionResponse childDepqQuestionResponse, Long childDepqResponseId) {
        if (dependantQuestionResponseMap.containsKey(childDepqResponseId)) {
            ServiceDependentQuestions serviceChildDependentQuestions = (ServiceDependentQuestions) dependantQuestionResponseMap
                    .get(childDepqResponseId);
            childDepqQuestionResponse.setOptionMap(serviceChildDependentQuestions.getOptionMap() != null
                    ? serviceChildDependentQuestions.getOptionMap()
                    : childDepqQuestionResponse.getOptionMap());
            childDepqQuestionResponse.setQuestion(serviceChildDependentQuestions.getQuestion());
            childDepqQuestionResponse.setTitle(
                    serviceChildDependentQuestions.getTitle() != null ? serviceChildDependentQuestions.getTitle()
                            : "");
            childDepqQuestionResponse.setType(serviceChildDependentQuestions.getType());
            List<QuestionResponse> secondLevelChildDependentResponse = new ArrayList<>();
            generateSeconLevelChildDependentResponse(dependantQuestionResponseMap, childDepqQuestionResponse, secondLevelChildDependentResponse);
            childDepqQuestionResponse.setDependentQuestionResponse(secondLevelChildDependentResponse);
        }
    }

    private void generateSeconLevelChildDependentResponse(Map<Long, Object> dependantQuestionResponseMap, QuestionResponse childDepqQuestionResponse, List<QuestionResponse> secondLevelChildDependentResponse) {
        if (childDepqQuestionResponse.getDependentQuestionResponse() != null && !childDepqQuestionResponse.getDependentQuestionResponse().isEmpty()) {
            for (QuestionResponse secondChildDepqQuestionResponse : childDepqQuestionResponse.getDependentQuestionResponse()) {
                if (serviceDependentQuestionsRepository.findById(secondChildDepqQuestionResponse.getId()).isPresent()) {
                    Optional<ServiceDependentQuestions> optionalServiceSecondChildDepQues = serviceDependentQuestionsRepository.findById(secondChildDepqQuestionResponse.getId());
                    ServiceDependentQuestions serviceSecondChildDepQues = optionalServiceSecondChildDepQues.orElse(new ServiceDependentQuestions());
                    Long serviceSecondChildDepqResponseId = serviceSecondChildDepQues.getSubQuestionId();
                    serviceSecondChildDependentQuestions(dependantQuestionResponseMap, secondChildDepqQuestionResponse, serviceSecondChildDepqResponseId);
                }
                secondLevelChildDependentResponse.add(secondChildDepqQuestionResponse);
            }
        }
    }

    private static void serviceSecondChildDependentQuestions(Map<Long, Object> dependantQuestionResponseMap, QuestionResponse secondChildDepqQuestionResponse, Long serviceSecondChildDepqResponseId) {
        if (dependantQuestionResponseMap.containsKey(serviceSecondChildDepqResponseId)) {
            ServiceDependentQuestions serviceSecondChildDependentQuestions = (ServiceDependentQuestions) dependantQuestionResponseMap
                    .get(serviceSecondChildDepqResponseId);
            secondChildDepqQuestionResponse.setOptionMap(serviceSecondChildDependentQuestions.getOptionMap() != null
                    ? serviceSecondChildDependentQuestions.getOptionMap()
                    : secondChildDepqQuestionResponse.getOptionMap());
            secondChildDepqQuestionResponse.setQuestion(serviceSecondChildDependentQuestions.getQuestion());
            secondChildDepqQuestionResponse.setTitle(
                    serviceSecondChildDependentQuestions.getTitle() != null ? serviceSecondChildDependentQuestions.getTitle()
                            : "");
            secondChildDepqQuestionResponse.setType(serviceSecondChildDependentQuestions.getType());
        }
    }

    private static Map<Long, Object> getLongObjectMap(List<ServiceDependentQuestions> serviceDependentQuestionList, List<ServiceDependentQuestions> serviceDependentQuestionsList) {
        Map<Long, Object> dependantQuestionResponseMap = new HashMap<>();
        Map<Long, String> subQuestionSelectedOptionMap = new HashMap<>();
        Map<String, Long> reverseSubQuestionSelectedOptionMap = new HashMap<>();

        for (ServiceDependentQuestions serviceDependentQuestions : !serviceDependentQuestionList.isEmpty() ? serviceDependentQuestionList : serviceDependentQuestionsList) {

            dependantQuestionResponseMap.put(serviceDependentQuestions.getSubQuestionId(), serviceDependentQuestions);

            subQuestionSelectedOptionMap.put(serviceDependentQuestions.getId(),
                    serviceDependentQuestions.getQuestionId() + "-"
                            + serviceDependentQuestions.getSelectedOption() + "-"
                            + serviceDependentQuestions.getLanguageId());

            reverseSubQuestionSelectedOptionMap.put(serviceDependentQuestions.getQuestionId() + "-"
                    + serviceDependentQuestions.getSelectedOption() + "-"
                    + serviceDependentQuestions.getLanguageId(), serviceDependentQuestions.getId());
        }
        return dependantQuestionResponseMap;
    }

    private List<ServiceDependentQuestions> getServiceDependentQuestionsList(GetCaseDetailsForServiceRequest getCaseDetailsForServiceRequest, List<ServiceDependentQuestions> serviceDependentQuestionList, QuestionResponse questionResponse, List<ServiceDependentQuestions> serviceDependentQuestionsList) {
        if (serviceDependentQuestionList.isEmpty()) {

            serviceDependentQuestionsList = serviceDependentQuestionsRepository
                    .findByQuestionIdAndLanguageId(questionResponse.getId(), getCaseDetailsForServiceRequest.getSelectedLanguage() != null
                            ? getCaseDetailsForServiceRequest.getSelectedLanguage()
                            : 1);
        }
        return serviceDependentQuestionsList;
    }

    private static void prepareInitialQuestionResponse(QuestionResponse questionResponse, ServiceQuestions serviceQuestion) {
        questionResponse.setOptionMap(serviceQuestion.getOptionMap() != null ? serviceQuestion.getOptionMap()
                : questionResponse.getOptionMap());
        questionResponse
                .setDescription(serviceQuestion.getDescription() != null ? serviceQuestion.getDescription()
                        : questionResponse.getDescription());
        questionResponse.setQuestion(serviceQuestion.getQuestion());
        questionResponse.setTitle(serviceQuestion.getTitle() != null ? serviceQuestion.getTitle() : "");
        questionResponse.setType(serviceQuestion.getType());
        questionResponse.setDependentQuestionFlag(questionResponse.getDependentQuestionResponse() != null
                && !questionResponse.getDependentQuestionResponse().isEmpty() ? Boolean.TRUE : Boolean.FALSE);
    }

    private static Map<Long, Object> prepareQuestionMap(List<ServiceQuestions> serviceQuestionList, List<ServiceQuestions> serviceQuestionsList) {
        Map<Long, Object> questionMap = new HashMap<>();
        for (ServiceQuestions serviceQuestion : serviceQuestionList.isEmpty() ? serviceQuestionsList : serviceQuestionList) {
            questionMap.put(serviceQuestion.getServiceQuestionId(), serviceQuestion);
        }
        return questionMap;
    }

    private List<ServiceQuestions> prepareServiceQuestionList(GetCaseDetailsForServiceRequest getCaseDetailsForServiceRequest, CaseSetForService caseSet, List<ServiceQuestions> serviceQuestionList, List<ServiceQuestions> serviceQuestionsList) {
        if (serviceQuestionList.isEmpty()) {

            serviceQuestionsList = serviceQuestionsRepository.findByServiceIdAndLanguageIdOrderByServiceQuestionIdAsc(
                    caseSet.getServiceId(), getCaseDetailsForServiceRequest.getSelectedLanguage()
                            != null ? getCaseDetailsForServiceRequest.getSelectedLanguage() : 1);
        }
        return serviceQuestionsList;
    }
}
