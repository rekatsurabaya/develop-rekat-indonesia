package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterProvince;

@Repository
public interface MasterProvinceRepository extends MongoRepository <MasterProvince,Long>{
	List<MasterProvince> findByCountryid(Long countryId);


	List<MasterProvince> findByIdIn(List<Long> provinceId);

	List<MasterProvince> findByProvinceidIn(List<Long> provinceId);


	List<MasterProvince> findByCountryidAndIsActive(Long countryId, boolean b);


	MasterProvince findByProvincealiasnameIn(String province);


	MasterProvince findByProvincename(String province);
}
