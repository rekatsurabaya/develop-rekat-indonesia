package com.dure.imonitor.social.repos;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.social.request.ChatbotConfiguration;


public interface ChatBotRepository extends MongoRepository<ChatbotConfiguration, Long> {

}
