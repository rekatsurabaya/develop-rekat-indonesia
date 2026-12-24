package com.dure.imonitor.cms.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cms.pojo.ContentType;

@Repository
public interface CommunityContentTypeRepository extends MongoRepository <ContentType,Long> {



}
