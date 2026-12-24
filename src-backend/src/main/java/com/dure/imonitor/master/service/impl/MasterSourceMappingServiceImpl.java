package com.dure.imonitor.master.service.impl;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dure.imonitor.master.dto.MasterSourceMappingDTO;
import com.dure.imonitor.master.mapper.MasterSourceMappingMapper;
import com.dure.imonitor.master.model.MasterSourceMapping;
import com.dure.imonitor.master.repos.MasterSourceMappingRepository;
import com.dure.imonitor.master.service.MasterSourceMappingService;

import net.sf.json.JSONObject;

@Service
public class MasterSourceMappingServiceImpl implements MasterSourceMappingService {
    private static final Logger logger = LogManager.getLogger(MasterSourceMappingServiceImpl.class);
    @Autowired
    private MasterSourceMappingRepository masterSourceMappingRepository;
    @Autowired
    private MasterSourceMappingMapper masterSourceMappingMapper;

    @Override
    public MasterSourceMappingDTO addMasterSourceMapping(MasterSourceMappingDTO masterSourceMappingDTO) {
        logger.info("MasterSourceMappingServiceImpl - Inside addMasterSourceMapping method");
        MasterSourceMapping masterSourceMapping = masterSourceMappingRepository.findByCommunityIdAndType(masterSourceMappingDTO.getCommunityId(), masterSourceMappingDTO.getType());
        if(masterSourceMapping == null) {
            MasterSourceMapping requestData = masterSourceMappingMapper.toEntity(masterSourceMappingDTO);
            MasterSourceMapping dbData = masterSourceMappingRepository.save(requestData);
            return masterSourceMappingMapper.toDTO(dbData);
        } else {
            return update(masterSourceMappingDTO, masterSourceMapping);
        }
    }

    public MasterSourceMappingDTO update(MasterSourceMappingDTO request, MasterSourceMapping masterSourceMapping) {
        logger.info("MasterSourceMappingServiceImpl - Inside update method");
        if("survey".equalsIgnoreCase(masterSourceMapping.getType())) {
            List<JSONObject> surveyList = masterSourceMapping.getSurvey();
            surveyList.addAll(request.getSurvey());
            masterSourceMapping.setSurvey(surveyList);
        } else if("service".equalsIgnoreCase(masterSourceMapping.getType())) {
            List<JSONObject> serviceList = masterSourceMapping.getService();
            serviceList.addAll(request.getService());
            masterSourceMapping.setService(serviceList);
        } else if("cms".equalsIgnoreCase(masterSourceMapping.getType())) {
            List<JSONObject> cmsList = masterSourceMapping.getCms();
            cmsList.addAll(request.getCms());
            masterSourceMapping.setCms(cmsList);
        }
        MasterSourceMapping dbMasterSourceMapping = masterSourceMappingRepository.save(masterSourceMapping);
        return masterSourceMappingMapper.toDTO(dbMasterSourceMapping);
    }


    @Override
    public MasterSourceMappingDTO getMasterSourceMappingByCommunityAndType(String communityId, String type) {
        logger.info("MasterSourceMappingServiceImpl - Inside getMasterSourceMappingByCommunityAndType method");
        MasterSourceMapping masterSourceMapping = masterSourceMappingRepository.findByCommunityIdAndType(communityId, type);
        return masterSourceMappingMapper.toDTO(masterSourceMapping);
    }
}
