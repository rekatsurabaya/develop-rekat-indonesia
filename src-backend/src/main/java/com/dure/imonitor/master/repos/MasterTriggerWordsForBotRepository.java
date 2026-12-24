package com.dure.imonitor.master.repos;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.master.model.MasterTriggerWordsForBot;

public interface MasterTriggerWordsForBotRepository extends MongoRepository <MasterTriggerWordsForBot,Integer> {

	MasterTriggerWordsForBot findByIsActive(Boolean true1);

	MasterTriggerWordsForBot findByLanguageIdAndIsActive(Long languageId, Boolean true1);


}
