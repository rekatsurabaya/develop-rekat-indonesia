package com.dure.imonitor.community.repos;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.community.model.MasterDataSet;

public interface MasterDataSetRepository  extends MongoRepository<MasterDataSet, Integer>{

	MasterDataSet findBydefaultDataType(String string);

}
