package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.community.model.MasterTreatment;

public interface MasterTreatmentRepository extends MongoRepository<MasterTreatment,Long>{

	List<MasterTreatment> findByIsactive(Boolean true1);

}
