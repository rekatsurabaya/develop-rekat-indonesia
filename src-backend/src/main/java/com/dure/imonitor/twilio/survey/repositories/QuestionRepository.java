package com.dure.imonitor.twilio.survey.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.twilio.survey.models.Question;

@Repository
public interface QuestionRepository extends MongoRepository<Question, Long> {
}
