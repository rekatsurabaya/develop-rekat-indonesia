package com.dure.imonitor.nearme.repos;

import java.util.List;
import java.util.Set;

import org.apache.poi.ss.usermodel.Cell;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.nearme.model.Nearme;
import com.dure.imonitor.nearme.request.GetNearmeByLiteralRequest;

import jakarta.validation.Valid;

@Repository
public interface NearmeRepository extends MongoRepository<Nearme, Integer> {

	public List<Nearme> findByCommunityIdAndIsactive(String communityId,Integer isactive);
	
	public Nearme findById (Long id);
	
	public List<Nearme> findByTagsAndCommunityId(Object tags,String communityId);
	
	public List<Nearme> findByCommunityId(String communityId);
	
	public List<Nearme> findByCommunityIdAndId (String communityId,Long id);

	public List<Nearme> findByCommunityIdAndLanguageIdAndIsactive(String communityId, Integer languageId, Integer isactive);
	
	public boolean existsByCommunityId(String communityId);

	public boolean existsByCommunityIdAndLanguageId(String communityId, Integer languageId);

	public List<Nearme> findByCommunityIdAndCountryAndIsactiveAndTypeIn(String communityId, String countryName,Integer isactive,
			List<String> types);

	public List<Nearme> findByCommunityIdAndCountryAndStateAndIsactiveAndTypeIn(String communityId, String countryName,
			String stateName, Integer isactive, List<String> types);

	public List<Nearme> findByCommunityIdAndCountryAndStateAndDistrictAndIsactiveAndTypeIn(String communityId,
			String countryName, String stateName, String districtName, Integer isactive, List<String> types);

	public List<Nearme> findByCommunityIdAndCountryAndStateAndDistrictAndCityAndIsactiveAndTypeIn(String communityId,
			String countryName, String stateName, String districtName, String cityName, Integer isactive, List<String> types);

	public List<Nearme> findByCommunityIdAndIsactiveAndTypeIn(String communityId, Integer isactive, List<String> types);

	public List<Nearme> findByCommunityIdAndCountryAndStateInAndDistrictInAndCityInAndIsactiveAndTypeIn(
			String communityId, String countryName, List<String> stateName, List<String> districtName,
			List<String> cityName, Integer isactive, List<String> types);

	public List<Nearme> findByCommunityIdAndCountryAndStateInAndDistrictInAndIsactiveAndTypeIn(String communityId,
			String countryName, List<String> stateName, List<String> districtName, Integer isactive, List<String> types);

	public List<Nearme> findByCommunityIdAndCountryAndStateInAndIsactiveAndTypeIn(String communityId,
			String countryName, List<String> stateName, Integer isactive, List<String> types);

	public List<Nearme> findByCommunityIdAndCountryInAndIsactiveAndTypeIn(String communityId, String countryName, Integer isactive,
			List<String> types);

	public List<Nearme> findByCommunityIdAndIsactiveOrderByCountryAsc(String communityId, Integer isactive);

	public List<Nearme> findByCommunityIdAndLanguageIdAndStateAndIsactive(String communityId, Integer languageId,
			String state,Integer isactive);

	public List<Nearme> findByCommunityIdAndLanguageIdAndStateAndCodeAndIsactive(String communityId, Integer languageId,
			String state, String township, Integer isactive);

	public List<Nearme> findByCommunityIdAndLanguageIdAndIsactiveOrderByStateAsc(String communityId, Integer languageId,
			Integer isactive);

	public List<Nearme> findByCommunityIdAndLanguageIdAndStateAndIsactiveOrderByStateAsc(String communityId,
			Integer languageId, String state, Integer isactive);

	public List<Nearme> findByCommunityIdAndLanguageIdAndStateAndCodeAndIsactiveOrderByStateAsc(String communityId,
			Integer languageId, String state, String township,Integer isactive);

	public List<Nearme> findByCommunityIdAndLanguageIdAndIsactiveAndCountryAndStateAndDistrictAndCity(
			String communityId, Integer languageId, Integer isactive,String country,String state,String district,String city);
	
	public List<Nearme> findByCommunityIdAndLanguageIdAndIsactiveAndCountryAndStateAndDistrict(
			String communityId, Integer languageId, Integer isactive,String country,String state,String district);
	
	public List<Nearme> findByCommunityIdAndLanguageIdAndIsactiveAndCountryAndState(
			String communityId, Integer languageId, Integer isactive,String country,String state);
	
	public List<Nearme> findByCommunityIdAndLanguageIdAndIsactiveAndCountry(
			String communityId, Integer languageId, Integer isactive,String country);
	
	public List<Nearme> findByNameAndCommunityIdAndLanguageIdAndIsactive(String name,String communityId, Integer languageId, Integer isactive);

	public List<Nearme> findByCommunityIdAndLanguageIdAndNameRegexAndAndIsactive(String communityId,
			Integer languageId, String facilityName, Integer isActive);

	public List<Nearme> findByCommunityIdAndLanguageIdAndAndNameRegexAndIsactiveAndCountryAndStateAndDistrict(
			String communityId, Integer languageId, String facilityName, Integer isActive, String country, String state, String district);

	public List<Nearme> findByCommunityIdAndLanguageIdAndAndNameRegexAndIsactiveAndCountryAndState(
			String communityId, Integer languageId, String facilityName, Integer isActive, String country, String state);

	public List<Nearme> findByCommunityIdAndLanguageIdAndAndNameRegexAndIsactiveAndCountry(
			String communityId, Integer languageId, String facilityName, Integer isActive, String country);

	public boolean existsById(Long id);
	
	public List<Nearme> findByCommunityIdAndIsactiveAndType(String communityId, Integer isactive, String type);

	public List<Nearme> findByCommunityIdAndIsactiveAndCountryAndStateAndDistrictAndCity(String communityId, int i,
			String country, String state, String district, String city);

	public List<Nearme> findByCommunityIdAndIsactiveAndCountryAndStateAndDistrict(String communityId, int i,
			String country, String state, String district);

	public List<Nearme> findByCommunityIdAndIsactiveAndCountryAndState(String communityId, int i, String country,
			String state);

	public List<Nearme> findByCommunityIdAndIsactiveAndCountry(String communityId, int i, String country);

	public List<Nearme> findByCommunityIdAndIsactive(@Valid GetNearmeByLiteralRequest getNearmeByLiteralRequest,
			int isactive);

	public List<Nearme> findByIdIn(List<Long> nearmeIds);

	public List<Nearme> findByCommunityIdAndIsactive(String communityId, int i, Pageable pageable);

	public List<Nearme> findByCommunityIdAndIdIn(String communityId, Set<Long> nearmeIds);

	

	

	public List<Nearme> findByCommunityIdAndStateAndDistrictAndType(String communityId, String state, String district,
			String cohortName);

	public Long countByCommunityIdAndTypeAndStateAndDistrict(String communityId, String cohortName, String state,
			String district);

	public List<Nearme> findByCommunityIdAndStateAndDistrictAndTypeAndIsactive(
			String communityId, String cohortName, String state, String district,int i);

	public Nearme findByCommunityIdAndName(String communityId, String nearmeName);

	public List<Nearme> findByCommunityIdAndStateAndDistrictAndLanguageIdAndIsactive(String communityId, String string,
			String string2, int parseInt, int i);

	public List<Nearme> findAllById(Set<Long> nearmeIds);
;
}
