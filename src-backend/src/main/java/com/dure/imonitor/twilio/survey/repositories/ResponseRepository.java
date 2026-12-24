package com.dure.imonitor.twilio.survey.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.twilio.survey.models.Response;

@Repository
public interface ResponseRepository extends MongoRepository<Response, Long> {
    Response getBySessionSidAndQuestionId(String sessionSid, Long questionId);
}
