package com.dure.imonitor.twilio.survey.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.twilio.survey.models.Question;
import com.dure.imonitor.twilio.survey.models.Survey;
import com.dure.imonitor.twilio.survey.models.TwilioBotSelectOption;
import com.dure.imonitor.twilio.survey.models.TwilioSelectOption;
import com.dure.imonitor.twilio.survey.repositories.SurveyRepository;
import com.dure.imonitor.twilio.survey.repositories.TwilioBotSelectOptionRepository;
import com.dure.imonitor.twilio.survey.repositories.TwilioSelectOptionRepository;

@Service
public class TwilioSurveyService {
	@Autowired
	TwilioBotSelectOptionRepository botOptionRepository;

    private SurveyRepository surveyRepository;
    @Autowired
    TwilioSelectOptionRepository selectOptionRepository;
    public TwilioSurveyService(SurveyRepository surveyRepository) {
        this.surveyRepository = surveyRepository;
    }

    public Survey create(Survey survey) {
        surveyRepository.save(survey);
        return survey;
    }

    public void delete(Long id) {
        surveyRepository.deleteById(id);
    }

    public void deleteAll() {
        surveyRepository.deleteAll();
    }

    public Long count() {
        return surveyRepository.count();
    }

    public List<Survey> findAll() {
        return surveyRepository.findAll();
    }

    public Survey findByFromNumber(String fromNumber, String serviceType, String surveyFrom) {
    	List<Survey> surveyList = surveyRepository.findByFromNumberAndServiceTypeAndSurveyFrom(fromNumber,serviceType,surveyFrom);
        return (surveyList!=null & surveyList.size()>0)? surveyList.get(0):null;
    }
    
    public Survey find(Long id) {
        return surveyRepository.findById(id).get();
    }

    public Survey findLast() {
        List<Survey> surveys = surveyRepository.findAll();
        return surveys.isEmpty() ? null : surveys.get(0);
    }

    public List<Question> findSurveyQuestions(Survey survey) {
        return survey.getQuestions();
    }
    
    public TwilioSelectOption createSelectedOption(TwilioSelectOption selectOption) {
    	return selectOptionRepository.save(selectOption);
    }

	public TwilioSelectOption findSelectedOption(String from, String serviceType) {
		 return selectOptionRepository.findByFromNumberAndServiceTypeAndIsActiveIsTrue(from, serviceType);
	}

	public TwilioBotSelectOption findBotByFromNumber(String fromNumber) {
		return botOptionRepository.findByFromNumber(fromNumber);
	}

	public void saveBotConfig(TwilioBotSelectOption botConfig) {
		if(botConfig.getId()==null)
			botConfig.setId(SequenceGenerator.generateSequence(TwilioBotSelectOption.SEQUENCE_NAME));
		botOptionRepository.save(botConfig);
	}
}
