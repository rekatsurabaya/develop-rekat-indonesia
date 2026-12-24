package com.dure.imonitor.twilio.survey.controllers;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.service.CaseSetService;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.master.service.MasterDataService;
import com.dure.imonitor.twilio.survey.models.USSDRequestResponse;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import net.sf.json.JSONArray;

@RestController
public class USSDByServiceId {

	@Autowired
	private CaseSetService caseSetService;
	@Autowired
	private UserService userService;
	@Autowired
	private MasterDataService masterDataService;

	/**
	 * Calls endpoint; Welcomes a user and redirects to the question controller if
	 * there is a survey to be answered. Otherwise it plays a message and hang up
	 * the call if there is no survey available.
	 */
	@PostMapping(path = "/v1.0/survey/ussdByServiceId", consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
	public String call(HttpServletRequest req, HttpServletResponse res, USSDRequestResponse ussdRequest)
			throws Exception {

		String serviceCode = ussdRequest.getServiceCode();
		String phoneNumber = ussdRequest.getPhoneNumber();
		String text = ussdRequest.getText();
		ussdRequest.setSurveyFrom(serviceCode);
		StringBuilder response = new StringBuilder("");
		Optional<CaseSetForService> lastServiceOptional = caseSetService.getCaseSetServiceByFromNumber(phoneNumber, serviceCode, "USSD");
		CaseSetForService 	lastService = lastServiceOptional.isPresent()?lastServiceOptional.get():null;
		if (text.isEmpty()) {
			// This is the first request. Note how we start the response with CON

			if (lastService == null) {
				lastService = insertSurveyIntoDbTest(ussdRequest,
						lastService != null ? lastService : (CaseSetForService) new CaseSetForService());
			}

			response.append("CON " + lastService.getQuestionResponse().get(lastService.getQuestionIndex()).getQuestion());
			lastService.setQuestionIndex(1);
			caseSetService.create(lastService);

		} else {
			// Business logic for first level response

			if (1 == lastService.getQuestionIndex()) {
				QuestionResponse question = lastService.getQuestionResponse().get(0);
				String[] splitted = question.getDescription().split("-");

				List<ServiceQuestions> serviceQuestions = masterDataService.getServiceQuestionsByCommunityAndServiceId(
						lastService.getCommunityId(), Long.parseLong(splitted[Integer.parseInt(text) - 1]),
						lastService.getLanguageId());
				AtomicLong ordinal = new AtomicLong(0);
				String serviceStr = null;
				String questionIdsStr = null;
				for (ServiceQuestions serviceQuestion : serviceQuestions) {
					Map<String, String> optionMap = serviceQuestion.getOptionMap();
					serviceStr = serviceQuestion.getQuestion();
					questionIdsStr = serviceQuestion.getServiceQuestionId().toString();
					for (Map.Entry<String, String> entry : optionMap.entrySet()) {
						ordinal.set(ordinal.incrementAndGet());
						serviceStr = serviceStr + " \n" + ordinal.get() + ". " + entry.getValue();
						questionIdsStr = questionIdsStr + "-" + entry.getKey();
					}
				}
				question = new QuestionResponse();
				question.setDescription(questionIdsStr);
				question.setQuestion(serviceStr);
				question.setTitle(serviceStr);
				question.setType("number");
				if (serviceStr != null)
					lastService.getQuestionResponse().add(question);
			}
			if (2 == lastService.getQuestionIndex()) {
				QuestionResponse question = lastService.getQuestionResponse().get(lastService.getQuestionIndex() - 1);
				String[] splitted = question.getDescription().split("-");
				JSONArray array = new JSONArray();
				array.add(splitted[Integer.parseInt(StringUtils.substringAfterLast(text, "*"))]);
				AtomicLong ordinal = new AtomicLong(0);
				List<ServiceDependentQuestions> serviceDependentQuestions = masterDataService
						.getByQuestionIdAndLanguageIdAndSelectedOption(Long.parseLong(splitted[0]),
								lastService.getLanguageId(), array);
				String serviceStr = null;
				String questionIdsStr = null;
				for (ServiceDependentQuestions serviceQuestion : serviceDependentQuestions) {
					Map<String, String> optionMap = serviceQuestion.getOptionMap();
					serviceStr = serviceQuestion.getQuestion();
					questionIdsStr = serviceQuestion.getQuestionId().toString();
					for (Map.Entry<String, String> entry : optionMap.entrySet()) {
						ordinal.set(ordinal.incrementAndGet());
						serviceStr = serviceStr + " \n" + ordinal.get() + ". " + entry.getValue();
						questionIdsStr = questionIdsStr + "-" + entry.getKey();
					}
				}
				question = new QuestionResponse();
				question.setDescription(questionIdsStr);
				question.setQuestion(serviceStr);
				question.setTitle(serviceStr);
				question.setType("number");
				if (serviceStr != null)
					lastService.getQuestionResponse().add(question);
			}
			getUSSDResponse(response, lastService, text);

		}

		return response.toString();
	}

	private void getUSSDResponse(StringBuilder response, CaseSetForService service, String text) {
		JSONArray array = new JSONArray();
		String lines[] = service.getQuestionResponse().get(service.getQuestionIndex() - 1).getQuestion().split("\\r?\\n");
		Arrays.stream(lines).forEach(e -> {
			if (e.contains(text.contains("*") ? StringUtils.substringAfterLast(text, "*") : text + ". "))
				array.add(e);
		});

		service.getQuestionResponse().get(service.getQuestionIndex() - 1)
				.setResponse(new com.dure.imonitor.cases.pojo.Response(array));

		if (service.getQuestionResponse().size() <= service.getQuestionIndex()) {
			caseSetService.create(service);
			response.append("END Thank you for your responses. Our team will get in touch with you shortly.");
		} else {
			response.append("CON " + service.getQuestionResponse().get(service.getQuestionIndex()).getQuestion());
			service.setQuestionIndex(service.getQuestionIndex() + 1);
			caseSetService.create(service);
		}
	}

	private CaseSetForService insertSurveyIntoDbTest(USSDRequestResponse ussdRequest, CaseSetForService service) {
		service.setCommunityId(ussdRequest.getCommunityId() != null ? ussdRequest.getCommunityId() : "");
		service.setServiceId(
				ussdRequest.getSectionId() != null ? Long.valueOf(ussdRequest.getSectionId()) : Long.valueOf(0));

		service.setFromNumber(ussdRequest.getPhoneNumber());
		service.setLanguageId(Long.valueOf(1));
		service.setStartTime(LocalDateTime.now().toString());

		String serviceStr = "Are you facing any of the below challenges? Press the below numbers to report an issue:"
				+ " \n";
		String serviceIdsStr = null;
		List<MasterService> masterServices = masterDataService
				.getMasterServiceListByCommunityId(ussdRequest.getCommunityId(), ussdRequest.getLanguageId());
		List<QuestionResponse> questions = new ArrayList<QuestionResponse>();
		AtomicLong ordinal = new AtomicLong(0);

		for (MasterService masterService : masterServices) {
			ordinal.set(ordinal.incrementAndGet());
			serviceStr = serviceStr != null ? serviceStr + " \n" + ordinal.get() + ". " + masterService.getName()
					: ordinal.get() + ". " + masterService.getName();
			serviceIdsStr = serviceIdsStr != null ? serviceIdsStr + "-" + masterService.getServiceId()
					: masterService.getServiceId().toString();
		}
		QuestionResponse response = new QuestionResponse();
		response.setDescription(serviceIdsStr);
		response.setQuestion(serviceStr);
		response.setTitle(serviceStr);
		response.setType("number");
		questions.add(response);
		User user = userService.getUserByPhoneNumber(service.getCommunityId(),ussdRequest.getPhoneNumber());
		service.setUserId(user != null ? user.getId() : Long.valueOf(ussdRequest.getPhoneNumber()));
		// survey.setQuestionIndex(0);
		service.setQuestionResponse(questions);
		service.setServiceFrom(ussdRequest.getSurveyFrom());
		service.setServiceType("USSD");
		service.setId(SequenceGenerator.generateSequence(CaseSetSurvey.SEQUENCE_NAME));
		return caseSetService.create(service);
	}

}
