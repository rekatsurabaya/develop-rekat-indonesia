package com.dure.imonitor.cases.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.CaseStatusOrder;

@Repository
public interface CaseStatusOrderRepository extends MongoRepository<CaseStatusOrder, Long> {

	
}

