package com.dure.imonitor.master.repos;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.master.model.MasterRoleType;

public interface MasterRoleTypeRepository extends MongoRepository <MasterRoleType,Integer>{

	MasterRoleType findByRoleType(String roleType);

	boolean existsByRoleType(String roleType);

}
