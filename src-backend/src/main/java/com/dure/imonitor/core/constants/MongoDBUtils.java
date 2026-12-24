package com.dure.imonitor.core.constants;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.community.dto.CacheDTO;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.repos.CommunityCacheDataRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Service
public class MongoDBUtils {
    @Autowired
    private CommunityCacheDataRepository communityCacheDataRepository;

    @Autowired
    private PDFAsyncServiceImpl asyncServiceImpl;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public static String CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID = "clearGetSurveySectionQuestionsBySectionId";

    public static String CLEAR_GET_SECTION_BY_SURVEY_ID = "clearGetSectionBySurveyId";

    public static String CLEAR_GET_CONTENT_HIERARCHY = "clearGetContentHierarchy";

    public static String CLEAR_GET_SOCIAL_INDICATOR = "clearGetSocialIndicator";

    private static final Logger logger = LogManager.getLogger(MongoDBUtils.class);
    
	  
	@Value("${spring.data.mongodb.authentication-database}")
	String dbIdentifier;

	@Value("${server.name}")
	String serverName;

    public MongoDBUtils() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public <T> List<T> getListOfDataFromMongoDBCache(String jsonString, String keyIdentifier, String cacheProvider, boolean isFromCache, Class<T> targetClass) throws JsonProcessingException {
        try {
            if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString, keyIdentifier) && Constants.MONGODB.equalsIgnoreCase(cacheProvider) && isFromCache) {
                logger.error("Calling MongoDBUtils - Inside getDataFromCache method");
                CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(jsonString, keyIdentifier);
                if (Objects.nonNull(communityCacheData.getResponseData())) {
                    String response = objectMapper.writeValueAsString(communityCacheData.getResponseData());
                    if (!StringUtils.isEmpty(response)) {
                        List<T> t = objectMapper.readValue(response, objectMapper.getTypeFactory().constructCollectionType(List.class, targetClass));
                        if (Objects.nonNull(t)) {
                            return t;
                        }
                    }
                }
            }
            return null;
        } catch (Exception e) {
            logger.error("Error while retrieving data from Redis: " + e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    public <T> T getDataFromMongoDBCache(String jsonString, String keyIdentifier, String cacheProvider, boolean isFromCache, Class<T> targetClass) throws JsonProcessingException {
        try {
            if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString, keyIdentifier) && Constants.MONGODB.equalsIgnoreCase(cacheProvider) && isFromCache) {
                logger.error("Calling MongoDBUtils - Inside getDataFromCache method");
                CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(jsonString, keyIdentifier);
                if (Objects.nonNull(communityCacheData.getResponseData())) {
                    String response = objectMapper.writeValueAsString(communityCacheData.getResponseData());
                    if (!StringUtils.isEmpty(response)) {
                        T t = objectMapper.readValue(response, targetClass);
                        if (Objects.nonNull(t)) {
                            return t;
                        }
                    }
                }
            }
            return null;
        } catch (Exception e) {
            logger.error("Error while retrieving data from Redis: " + e.getMessage(), e);
            return null;
        }
    }

    public void save(String key, String keyIdentifier, String cacheProvider, boolean isFromCache, Object response) {
        logger.error("Calling MongoDBUtils - Inside save method");
        if (isFromCache && Constants.MONGODB.equalsIgnoreCase(cacheProvider)) {
            asyncServiceImpl.saveDataInCommunityCachingData(key, response, keyIdentifier);
        }
    }

    public <T> List<T> update(String keyIdentifier, Class<T> targetClass) throws JsonProcessingException {
        Query query = new Query(Criteria.where("keyIdentifier").is(keyIdentifier));
        List<CommunityCacheData> cachedData = mongoTemplate.find(query, CommunityCacheData.class);
        List<T> data = new LinkedList<>();
        for (CommunityCacheData requestKeys : cachedData) {
            try {
                if (!StringUtils.isEmpty(requestKeys.getKey())) {
                    T t = objectMapper.readValue(requestKeys.getKey(), targetClass);
                    data.add(t);
                }
            } catch (JsonProcessingException e) {
                logger.error("Error while retrieving data from Redis: " + e.getMessage(), e);
            }
        }
        mongoTemplate.remove(query, CommunityCacheData.class);
        return data;
    }

    public <T> List<T> updateByCommunityID(String keyIdentifier, Class<T> targetClass, boolean hardReset, String community) throws JsonProcessingException {
        if (hardReset) {
            Query query = new Query(Criteria.where("keyIdentifier").is(keyIdentifier));
            query.addCriteria(Criteria.where("key").regex(community));
            mongoTemplate.remove(query, CommunityCacheData.class);
            return null;
        } else {
            Query query = new Query(Criteria.where("keyIdentifier").is(keyIdentifier));
            query.addCriteria(Criteria.where("key").regex(community));
            List<CommunityCacheData> cachedData = mongoTemplate.find(query, CommunityCacheData.class);
            List<T> data = new LinkedList<>();
            for (CommunityCacheData requestKeys : cachedData) {
                try {
                    if (!StringUtils.isEmpty(requestKeys.getKey())) {
                        T t = objectMapper.readValue(requestKeys.getKey(), targetClass);
                        data.add(t);
                    }
                } catch (JsonProcessingException e) {
                    logger.error("Error while retrieving data from Redis: " + e.getMessage(), e);
                }
            }
            mongoTemplate.remove(query, CommunityCacheData.class);
            return data;
        }
    }

    public void delete(String community, String keyIdentifier) {
        logger.info("Calling MongoDBUtils - Inside the delete to remove the data from data");
        try {
            Query query = new Query(Criteria.where("keyIdentifier").is(keyIdentifier));
            query.addCriteria(Criteria.where("key").regex(community));
            mongoTemplate.remove(query, CommunityCacheData.class);
        } catch (Exception e) {
            logger.error("Error while remove data from Cache: " + e.getMessage(), e);
        }
    }

    public void removeDataFromCache(CacheDTO cacheDTO, String keyIdentifier) {
        if (cacheDTO.isFromCache() && Constants.MONGODB.equalsIgnoreCase(cacheDTO.getCacheProvider())) {
            delete(cacheDTO.getCommunityId(), keyIdentifier);
        }
    }
}