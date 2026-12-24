package com.dure.imonitor.twilio.survey.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.dure.imonitor.twilio.survey.models.Question;
import com.dure.imonitor.twilio.survey.repositories.QuestionRepository;

@Service
public class QuestionService {
    private QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public Question save(Question question) {
        questionRepository.save(question);
        return question;
    }

    public void delete(Long id) {
        questionRepository.deleteById(id);
    }

    public void deleteAll() {
        questionRepository.deleteAll();
    }

    public Long count() {
        return questionRepository.count();
    }

    public List<Question> findAll() {
        return questionRepository.findAll();
    }

    public Question find(Long id) {
        return questionRepository.findById(id).get();
    }

   
}
