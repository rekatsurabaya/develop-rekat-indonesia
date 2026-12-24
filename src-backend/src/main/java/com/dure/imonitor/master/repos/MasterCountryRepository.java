package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterCountry;

@Repository
public interface MasterCountryRepository extends MongoRepository <MasterCountry,Long> {

	@Override
	List<MasterCountry> findAll();

	List<MasterCountry> findByCountryid(Long countryid);

	List<MasterCountry> findByIsActive(boolean b);

	MasterCountry findByCountryaliasnameIn(String country);

	MasterCountry findByCountryname(String country);


	//List<MasterCountry> findByIdAndIsactiveTrue(Long countryId);

}
