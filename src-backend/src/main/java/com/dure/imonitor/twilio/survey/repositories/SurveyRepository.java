package com.dure.imonitor.twilio.survey.repositories;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.twilio.survey.models.Survey;

@Repository
public interface SurveyRepository extends MongoRepository<Survey, Long> {

	List<Survey> findByFromNumberAndServiceTypeAndSurveyFrom(String fromNumber, String serviceType, String surveyFrom);
}
