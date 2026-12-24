package com.dure.imonitor.community.repos;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.community.model.CloneHistory;

public interface CloneHistoryRepository  extends MongoRepository <CloneHistory,String>  {

}

