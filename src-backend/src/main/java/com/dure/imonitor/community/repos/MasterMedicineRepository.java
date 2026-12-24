package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.community.model.MasterMedicine;

public interface MasterMedicineRepository extends MongoRepository<MasterMedicine,Long>{

	List<MasterMedicine> findByIsactive(Boolean true1);

}
