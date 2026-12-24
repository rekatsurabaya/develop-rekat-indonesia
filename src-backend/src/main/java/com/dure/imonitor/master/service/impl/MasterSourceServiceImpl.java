package com.dure.imonitor.master.service.impl;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.master.dto.MasterSourceDTO;
import com.dure.imonitor.master.dto.MasterSourceRequestDto;
import com.dure.imonitor.master.mapper.MasterSourceMapper;
import com.dure.imonitor.master.model.MasterSource;
import com.dure.imonitor.master.repos.MasterSourceRepository;
import com.dure.imonitor.master.service.MasterSourceService;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class MasterSourceServiceImpl implements MasterSourceService {

    @Autowired
    private MasterSourceRepository masterSourceRepository;

    @Autowired
    private MasterSourceMapper masterSourceMapper;

    private static final Logger logger = LogManager.getLogger(MasterSourceServiceImpl.class);

    @Override
    public MasterSourceDTO addMasterSource(MasterSourceDTO masterSourceDTO) {
        logger.info("MasterSourceServiceImpl - Inside addMasterSource method");
        MasterSource response = masterSourceMapper.toEntity(masterSourceDTO);
        MasterSource dbData = masterSourceRepository.save(response);
        masterSourceDTO.setMasterSourceId(dbData.getId());
        return masterSourceDTO;
    }

    @Override
    public MasterSourceDTO updateMasterSource(MasterSourceDTO masterSourceDTO) {
        logger.info("MasterSourceServiceImpl - Inside updateMasterSource method");
        return addMasterSource(masterSourceDTO);
    }

    @Override
    public String delete(String masterSourceId) {
        logger.info("MasterSourceServiceImpl - Inside delete method");
        masterSourceRepository.deleteById(masterSourceId);
        return "Master Source has been deleted for id: " + masterSourceId;
    }

    @Override
    public List<MasterSourceDTO> getAllMasterSource() {
        logger.info("MasterSourceServiceImpl - Inside getAllMasterSource method");
        List<MasterSource> masterSourceList = masterSourceRepository.findAll();
        if (CollectionUtils.isEmpty(masterSourceList)) {
            throw new NotFoundException("Data Not found");
        }
        return masterSourceMapper.toDtoList(masterSourceList);
    }

    @Override
    public MasterSourceDTO getMasterSourceById(String masterSourceId) {
        logger.info("MasterSourceServiceImpl - Inside getMasterSourceById method");
        Optional<MasterSource> masterSource = masterSourceRepository.findById(masterSourceId);
        if (masterSource.isPresent()) {
            return masterSourceMapper.toDTO(masterSource.get());
        }
        throw new NotFoundException("Data Not found for " + masterSourceId + " id");
    }

    @Override
    public MasterSourceDTO getMasterSourceByName(String masterSource) {
        logger.info("MasterSourceServiceImpl - Inside getMasterSourceByName method");
        MasterSource dbMasterSource = masterSourceRepository.findByMasterSource(masterSource);
        if (Objects.isNull(dbMasterSource)) {
            return null;
        }
        return masterSourceMapper.toDTO(dbMasterSource);
    }

    @Override
    public List<MasterSourceDTO> getMasterSourceByCommunityIdAndName(MasterSourceRequestDto request) {
        logger.info("MasterSourceServiceImpl - Inside getMasterSourceByCommunityIdAndName method");
        validateMasterSourceRequest(request);
        List<MasterSource> masterSource = masterSourceRepository.findByCommunityIdAndMasterSourceAndIsActiveTrue(request.getCommunityId(), request.getName());
        if (CollectionUtils.isEmpty(masterSource)) {
            throw new NotFoundException("Data Not found for " + request.getName() + " master source and " + request.getCommunityId() + " Community");
        }
        return masterSourceMapper.toDtoList(masterSource);
    }

    public void validateMasterSourceRequest(MasterSourceRequestDto request) {
        logger.info("MasterSourceServiceImpl - Inside ValidateMasterSourceRequest method");
        if (StringUtils.isEmpty(request.getCommunityId()) && StringUtils.isEmpty(request.getName())) {
            throw new NotFoundException("CommunityId and name should not be null or empty");
        }
        if (StringUtils.isEmpty(request.getCommunityId())) {
            throw new NotFoundException("CommunityId should not be null or empty");
        }
        if (StringUtils.isEmpty(request.getName())) {
            throw new NotFoundException("Name should not be null or empty");
        }
    }
}
