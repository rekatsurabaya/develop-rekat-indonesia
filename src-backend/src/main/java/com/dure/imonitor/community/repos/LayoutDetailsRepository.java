package com.dure.imonitor.community.repos;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.community.model.LayoutDetails;

public interface LayoutDetailsRepository extends MongoRepository <LayoutDetails,Long> {

}
