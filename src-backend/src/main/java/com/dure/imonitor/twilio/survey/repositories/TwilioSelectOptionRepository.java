package com.dure.imonitor.twilio.survey.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.twilio.survey.models.TwilioSelectOption;

@Repository
public interface TwilioSelectOptionRepository extends MongoRepository<TwilioSelectOption, Long> {

	TwilioSelectOption findByFromNumberAndServiceTypeAndIsActiveIsTrue(String fromNumber, String serviceType);

	
}
