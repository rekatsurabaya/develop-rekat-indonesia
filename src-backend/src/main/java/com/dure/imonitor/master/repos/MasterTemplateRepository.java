package com.dure.imonitor.master.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterTemplate;

@Repository
public interface MasterTemplateRepository  extends MongoRepository <MasterTemplate,Long> {

}
