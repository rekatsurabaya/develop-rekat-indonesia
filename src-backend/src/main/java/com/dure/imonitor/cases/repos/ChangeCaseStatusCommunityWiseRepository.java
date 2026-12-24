package com.dure.imonitor.cases.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.ChangeCaseStatusCommunityWise;


@Repository
public interface ChangeCaseStatusCommunityWiseRepository extends MongoRepository<ChangeCaseStatusCommunityWise, String>{

}
