package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterCity;

@Repository
public interface MasterCityRepository extends MongoRepository <MasterCity,Long>{

	List<MasterCity> findByCountryIdAndStateIdAndIsactiveTrue(Long countryId, Long provinceId);

	List<MasterCity> findByCountryIdAndStateIdInAndIsactiveTrue(Long countryId, List<Long> provinceId);

	List<MasterCity> findByIdInAndIsactiveTrue(List<Long> cityId);

}
