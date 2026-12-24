package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterDistrict;
@Repository
public interface MasterDistrictRepo extends MongoRepository<MasterDistrict, Long> {
	List<MasterDistrict> findByCountryidAndProvinceid(Long countryid,Long provinceid);

	List<MasterDistrict> findByCountryidAndProvinceidAndIsActive(Long countryId, Long provinceid, boolean b);

	MasterDistrict findByDistrictaliasnameIn(String district);

	MasterDistrict findByDistrictname(String district);	
	
	

}
