package com.dure.imonitor.twilio.survey.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.twilio.survey.models.TwilioBotSelectOption;

@Repository
public interface TwilioBotSelectOptionRepository extends MongoRepository<TwilioBotSelectOption, Long> {

	TwilioBotSelectOption findByFromNumber(String fromNumber);

	

	
}
