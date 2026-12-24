package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterViewType;

@Repository
public interface MasterViewTypeRepository extends MongoRepository <MasterViewType,Long> {

	List<MasterViewType> findByIsactive(boolean b);


}
