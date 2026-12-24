package com.dure.imonitor.redis.utils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dure.imonitor.community.dto.CacheDTO;
import com.dure.imonitor.community.service.CommunityService;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.MongoDBUtils;
import com.dure.imonitor.redis.repos.RedisRepository;
import com.dure.imonitor.redis.service.RedisService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class RedisKeyUtils {

    @Autowired
    private RedisService<String> redisService;

    @Autowired
    private MongoDBUtils mongoDBUtils;

    @Autowired
    private CommunityService communityService;
    
    @Autowired
    RedisRepository redisRepository;

    private static final Logger logger = LogManager.getLogger(RedisKeyUtils.class);


    public static String INDICATOR_QUESTION_MAPPING_KEY = "IndicatorQuestionMapping:";
    public static String MASTER_COUNTRY_COMMUNITY_WISE_DATA_KEY = "MasterCountryCommunity:";
    public static String MASTER_PROVINCE_COMMUNITY_WISE_DATA_KEY = "MasterProvinceCommunity:";
    public static String CUMULATIVE_AND_MONTH_WISE_DATA_KEY = "CumulativeAndMonth:";
    public static String SERVICE_INDICATOR_WISE_LINE_CHART_KEY = "ServiceIndicatorWiseLineChart:";
    public static String INDICATOR_WISE_DATA_KEY = "IndicatorWiseData:";
    public static String INDICATOR_WISE_DEMO_GRAPHICS_KEY = "IndicatorWiseDemographics:";
    public static String INDICATORS_DISTRICT_WISE_KEY = "IndicatorsDistrictWise:";
    public static String FACILITY_WISE_COUNTER_KEY = "FacilityWiseCounter:";
    public static String SOCIAL_INDICATOR_KEY = "SocialIndicator:";
    public static String USER_LOCATION_BY_SERVICE_INDICATORS_KEY = "UserLocationByServiceIndicators:";
    public static String TRANSLATIONS_KEY = "Translation:";
    public static String ROLE_DETAILS_KEY = "RoleDetails:";
    public static String NEAR_ME_WISE_CASES_COUNT_FOR_INDICATORS_KEY = "NearMeWiseCasesCountForIndicators:";
    public static String COMMUNITY_KEY = "Community:";
    public static String COMMUNITY_SOCIAL_API_KEY = "MobileCommunitySocialApi:";
    public static String COMMUNITY_CHANNEL_CONFIGURATION_KEY = "MobileCommunityChannelConfiguration:";
    public static String TRIGGER_WORDS_FOR_VOICE_BOT_KEY = "MobileTriggerWordsForVoiceBot:";
    public static String MASTER_SURVEY_KEY = "MobileMasterSurvey:";
    public static String SECTION_BY_SURVEY_ID_KEY = "MobileSectionBySurveyId:";
    public static String USER_KEY = "MobileUser:";
    public static String CONTENT_HIERARCHY_KEY = "MobileContentHierarchy:";
    public static String GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY = "MobileGetInvolvedServiceByCommunityId:";
    public static String SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY = "MobileSurveySectionQuestionsBySectionId:";
    public static String MOBILE_KEY = "Mobile";
    public static String NEARME_CASE_COUNT_WISE_DATA_KEY = "getFacilityLineListData:";
    public static String GLOBAL_FILTERS = "getGlobalFiltersForCommunity";



    public static String extractValue(String redisKey) {
        int index = redisKey.indexOf(":") + 1;
        return redisKey.substring(index);
    }

    public static String createRedisKey(String value, Object key) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return value + objectMapper.writeValueAsString(key);
    }

    public <T> T getDataFromRedis(String key, Class<T> targetClass) {
        logger.info("Calling getDataFromRedis to get the Data from Redis");
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            String response = redisService.get(key);
            if (!StringUtils.isEmpty(response)) {
                T t = objectMapper.readValue(response, targetClass);
                if (Objects.nonNull(t)) {
                    return t;
                }
            }
            return null;
        } catch (Exception e) {
            logger.error("Error while retrieving data from Redis: " + e.getMessage(), e);
            return null;
        }
    }

    public <T> List<T> getListOfDataFromRedis(String key, Class<T> targetClass) {
        logger.info("Calling getListOfDataFromRedis to get the Data from Redis");
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            String response = redisService.get(key);
            if (!StringUtils.isEmpty(response)) {
                List<T> t = objectMapper.readValue(response, objectMapper.getTypeFactory().constructCollectionType(List.class, targetClass));
                if (Objects.nonNull(t)) {
                    return t;
                }
            }
            return null;
        } catch (Exception e) {
            logger.error("Error while retrieving data from Redis: " + e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    public String objectToString(Object value) throws JsonProcessingException {
        try {
            if (Objects.nonNull(value)) {
                ObjectMapper objectMapper = new ObjectMapper();
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                return objectMapper.writeValueAsString(value);
            }
            return "";
        } catch (Exception e) {
            logger.error("Error while converting object to string: " + e.getMessage(), e);
            return "";
        }
    }

    public void save(String key, String data) {
        logger.info("Calling save to save the data in Redis");
        if (!StringUtils.isEmpty(key) && !StringUtils.isEmpty(data)) {
            redisService.add(key, data);
        }
    }

    public void delete(String value, String communityId) {
        logger.info("Calling delete to delete the Data from Redis having " + communityId + " Community");
        redisService.deleteByCommunityIdAndValue(communityId, value);
        if (StringUtils.isEmpty(communityId)){
            redisService.delete(value);
        }
    }

    public void delete(String value) {
        logger.info("Calling delete to delete the Data from Redis having " + value + " key");
        if (!StringUtils.isEmpty(value)){
            redisService.delete(value);
        }
    }

    public List<String> getKeyByValue(String value) {
        logger.info("Calling getKeyByValue to get the keys");
        return redisService.getKeyByValue(value);
    }


    public void saveDataInRedis(boolean isFromCache, String cacheProvider, String redisKey, Object data) throws JsonProcessingException {
        logger.info("Calling RedisKeyUtils - Inside saveDataInRedis method");
        if (isFromCache && Constants.REDIS.equalsIgnoreCase(cacheProvider)) {
            // Saving data in Redis
            String cacheData = objectToString(data);
            if (!StringUtils.isEmpty(cacheData)) {
                save(redisKey, cacheData);
                logger.info("Saved data to redis");
            }
        }
    }

    public <T> T getDataFromRedis(boolean isFromCache, String cacheProvider, String key, Class<T> targetClass) {
        logger.info("Calling getDataFromRedis to get the Data from Redis");
        try {
            if (isFromCache && Constants.REDIS.equalsIgnoreCase(cacheProvider)) {
                ObjectMapper objectMapper = new ObjectMapper();
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                String response = redisService.get(key);
                if (!StringUtils.isEmpty(response)) {
                    T t = objectMapper.readValue(response, targetClass);
                    if (Objects.nonNull(t)) {
                        return t;
                    }
                }
            }
            return null;
        } catch (Exception e) {
            logger.error("Error while retrieving data from Redis: " + e.getMessage(), e);
            return null;
        }
    }

    public <T> List<T> getListOfDataFromRedis(boolean isFromCache, String cacheProvider, String key, Class<T> targetClass) {
        logger.info("Calling getListOfDataFromRedis to get the Data from Redis");
        try {
            if (isFromCache && Constants.REDIS.equalsIgnoreCase(cacheProvider)) {
                ObjectMapper objectMapper = new ObjectMapper();
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                String response = redisService.get(key);
                if (!StringUtils.isEmpty(response)) {
                    List<T> t = objectMapper.readValue(response, objectMapper.getTypeFactory().constructCollectionType(List.class, targetClass));
                    if (Objects.nonNull(t)) {
                        return t;
                    }
                }
            }
            return null;
        } catch (Exception e) {
            logger.error("Error while retrieving data from Redis: " + e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    public void deleteDataFromRedis(CacheDTO cacheDTO, String value) {
        if (cacheDTO.isFromCache() && Constants.REDIS.equalsIgnoreCase(cacheDTO.getCacheProvider())) {
            delete(value, cacheDTO.getCommunityId());
        }
    }

    public void deleteDataFromCache(String communityID, String redisKeyIdentifier, String mongoKeyIdentifier){

        //logger.info("Calling deleteDataFromCache method to remove the data from Redis or MongoDB");
        CacheDTO cacheDTO = communityService.cacheValidate(communityID);
        if (cacheDTO.isFromCache() && Constants.REDIS.equalsIgnoreCase(cacheDTO.getCacheProvider())) {
        	logger.info("Calling deleteDataFromCache method to remove the data from Redis ");
            delete(redisKeyIdentifier, cacheDTO.getCommunityId());
        }
       // else if (cacheDTO.isFromCache() && Constants.MONGODB.equalsIgnoreCase(cacheDTO.getCacheProvider()) && !StringUtils.isEmpty(mongoKeyIdentifier)) {
        else {
        	logger.info("Calling deleteDataFromCache method to remove the data from MongoDB ");
            mongoDBUtils.delete(cacheDTO.getCommunityId(),mongoKeyIdentifier);
           
        }
    }
        public void deleteByCommunity(String communityId) {
    	       logger.info("Calling deleteByCommunity to get the keys");
    	        redisService.deleteByCommunityId(communityId);
    	    }
        
        public void deleteMasterLocByCommunityId(String communityId) {
        		if (!StringUtils.isEmpty(communityId)) {
        	            redisRepository.deleteMasterLocByCommunityId(communityId);
        	        }
        	}
}
