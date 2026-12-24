package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.constants.CaseSetConstants;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.master.model.MasterCountryCommunitywise;
import com.dure.imonitor.master.model.MasterDistrictCommunitywise;
import com.dure.imonitor.master.model.MasterProvinceCommunitywise;
import com.dure.imonitor.master.repos.MasterCountryCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterDistrictCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterProvinceCommunitywiseRepository;
import lombok.RequiredArgsConstructor;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class LocationBaseDataUtil {

    private final MasterCountryCommunitywiseRepository masterCountryCommunitywiseRepository;
    private final MasterProvinceCommunitywiseRepository masterProvinceCommunitywiseRepository;
    private final MasterDistrictCommunitywiseRepository masterDistrictCommunitywiseRepository;
    private final MongoTemplate mongoTemplate;
    private static final Logger logger = LogManager.getLogger(LocationBaseDataUtil.class);

    /**
     * Sets location-based data based on the provided geo-location filter data and community ID.
     *
     * @param geoLocationFilterData the JSON array containing geo-location filter data
     * @param communityId the ID of the community
     * @return a FilterCriteriaBasedOnLocations object containing the filtered location data, or null if the input data is null or empty
     * @throws BaseException if a base exception occurs during processing
     * @throws InternalServerException if an internal server exception occurs during processing
     */
    public FilterCriteriaBasedOnLocations setLocationBasedData(JSONArray geoLocationFilterData, String communityId) {
        if (geoLocationFilterData == null || geoLocationFilterData.isEmpty()) {
            return null;
        }

        FilterCriteriaBasedOnLocations filterCriteria = new FilterCriteriaBasedOnLocations();
        List<String> countryData = new ArrayList<>();
        List<String> provinceData = new ArrayList<>();
        List<String> districtData = new ArrayList<>();

        try {
            for (int i = 0; i < geoLocationFilterData.size(); i++) {
                JSONObject countryObject = geoLocationFilterData.getJSONObject(i);
                processCountryData(countryObject, communityId, countryData, provinceData, districtData);
            }

            filterCriteria.setCountry(countryData);
            filterCriteria.setProvince(provinceData);
            filterCriteria.setDistrict(districtData);
            return filterCriteria;

        } catch (BaseException e) {
            logger.error("BaseException: ", e);
            throw e;
        } catch (Exception e) {
            logger.error("InternalServerException: ", e);
            throw new InternalServerException();
        }
    }

    /**
     * Processes the country data from the given JSON object and updates the provided lists with country, province, and district data.
     *
     * @param countryObject the JSON object containing country data
     * @param communityId the ID of the community
     * @param countryData the list to be updated with country data
     * @param provinceData the list to be updated with province data
     * @param districtData the list to be updated with district data
     */
    private void processCountryData(JSONObject countryObject, String communityId, List<String> countryData, List<String> provinceData, List<String> districtData) {
        for (Object countryKey : countryObject.keySet()) {
            countryData.add(getCountryAliasOrDefault(communityId, (String) countryKey));
            JSONObject provinceObject = countryObject.getJSONObject((String) countryKey);
            processProvinceData(provinceObject, communityId, provinceData, districtData);
        }
    }

    /**
     * Processes the province data from the given JSON object and updates the provided lists with province and district data.
     *
     * @param provinceObject the JSON object containing province data
     * @param communityId the ID of the community
     * @param provinceData the list to be updated with province data
     * @param districtData the list to be updated with district data
     */
    private void processProvinceData(JSONObject provinceObject, String communityId, List<String> provinceData, List<String> districtData) {
        for (Object provinceKey : provinceObject.keySet()) {
            String provinceName = getProvinceAliasOrDefault(communityId, (String) provinceKey);
            provinceData.add(provinceName);
            JSONArray districtArray = provinceObject.getJSONArray((String) provinceKey);
            processDistrictData(districtArray, communityId, provinceName, districtData);
        }
    }

    /**
     * Processes the district data from the given JSON array and updates the provided list with district data.
     *
     * @param districtArray the JSON array containing district data
     * @param communityId the ID of the community
     * @param provinceName the name of the province
     * @param districtData the list to be updated with district data
     */
    private void processDistrictData(JSONArray districtArray, String communityId, String provinceName, List<String> districtData) {
        for (int k = 0; k < districtArray.size(); k++) {
            String districtKey = districtArray.getString(k);
            districtData.add(getDistrictAliasOrDefault(communityId, districtKey, provinceName));
        }
    }

    /**
     * Retrieves the alias name for a country based on the community ID and country name.
     * If no alias is found, returns the original country name.
     *
     * @param communityId the ID of the community
     * @param countryName the name of the country
     * @return the alias name of the country if available, otherwise the original country name
     */
    private String getCountryAliasOrDefault(String communityId, String countryName) {
        MasterCountryCommunitywise countryData = masterCountryCommunitywiseRepository.findByCommunityIdAndCountryname(communityId, countryName);
        if (countryData != null && countryData.getCountryaliasname() != null && !countryData.getCountryaliasname().isEmpty()) {
            return countryData.getCountryaliasname().getString(0);
        }
        return countryName;
    }

    /**
     * Retrieves the alias name for a province based on the community ID, province name, and province ID.
     * If no alias is found, returns the original province name.
     *
     * @param communityId the ID of the community
     * @param provinceName the name of the province
     * @return the alias name of the province if available, otherwise the original province name
     */
    private String getProvinceAliasOrDefault(String communityId, String provinceName) {
        MasterProvinceCommunitywise provinceData = masterProvinceCommunitywiseRepository.findByCommunityIdAndProvincename(communityId, provinceName);
        if (provinceData != null && provinceData.getProvincealiasname() != null && !provinceData.getProvincealiasname().isEmpty()) {
            return provinceData.getProvincealiasname().getString(0);
        }
        return provinceName;
    }

    /**
     * Retrieves the alias name for a district based on the community ID, district name, and province name.
     * If no alias is found, returns the original district name.
     *
     * @param communityId the ID of the community
     * @param districtName the name of the district
     * @param provinceName the name of the province
     * @return the alias name of the district if available, otherwise the original district name
     */
    private String getDistrictAliasOrDefault(String communityId, String districtName, String provinceName) {
        MasterDistrictCommunitywise districtData = masterDistrictCommunitywiseRepository.findByCommunityIdAndDistrictnameAndProvinceid(communityId, districtName, Long.valueOf(provinceName));
        if (districtData != null && districtData.getDistrictaliasname() != null && !districtData.getDistrictaliasname().isEmpty()) {
            return districtData.getDistrictaliasname().getString(0);
        }
        return districtName;
    }

    /**
     * Retrieves a map of location master data for the given community ID.
     * The map contains province alias names as keys and province names as values,
     * as well as district alias names as keys and district names as values.
     *
     * @param communityId the ID of the community
     * @return a map containing location master data, where the key is the alias name and the value is the actual name
     */
    public Map<String, String> getLocationMasterMap(String communityId) {
        Query locationQuery = new Query(Criteria.where(CaseSetConstants.COMMUNITY_ID).is(communityId))
        		.addCriteria(Criteria.where("isActive").is(true));
        List<MasterProvinceCommunitywise> masterProvince = mongoTemplate.find(locationQuery,
                MasterProvinceCommunitywise.class);
        Map<String, String> locationMasterMap = new HashMap<>();
        for (MasterProvinceCommunitywise province : masterProvince) {
            locationMasterMap.put(province.getProvincealiasname().toString(), province.getProvincename());
        }
        List<MasterDistrictCommunitywise> masterDistrict = mongoTemplate.find(locationQuery,
                MasterDistrictCommunitywise.class);
        for (MasterDistrictCommunitywise district : masterDistrict) {
            locationMasterMap.put(district.getDistrictaliasname().toString(), district.getDistrictname());
        }
        return locationMasterMap;
    }

}
