package com.dure.imonitor.twilio.survey.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.dure.imonitor.twilio.survey.models.Question;
import com.dure.imonitor.twilio.survey.models.Response;
import com.dure.imonitor.twilio.survey.repositories.ResponseRepository;

@Service
public class ResponseService {
    private ResponseRepository responseRepository;

    public ResponseService(ResponseRepository responseRepository) {
        this.responseRepository = responseRepository;
    }

    public void save(Response response) {
        responseRepository.save(response);
    }

    public void delete(Long id) {
        responseRepository.deleteById(id);
    }

    public void deleteAll() {
        responseRepository.deleteAll();
    }

    public Long count() {
        return responseRepository.count();
    }

    public List<Response> findAll() {
        return responseRepository.findAll();
    }

    public Response find(Long id) {
        return responseRepository.findById(id).get();
    }

    public Response getBySessionSidAndQuestion(String sessionSid, Question question) {
        return responseRepository.getBySessionSidAndQuestionId(sessionSid, question.getId());
    }
}
