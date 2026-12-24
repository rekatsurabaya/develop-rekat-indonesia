package com.dure.imonitor.master.service;

import java.util.List;

import com.dure.imonitor.master.dto.MasterSourceDTO;
import com.dure.imonitor.master.dto.MasterSourceRequestDto;

public interface MasterSourceService {

    MasterSourceDTO addMasterSource(MasterSourceDTO masterSourceDTO);

    MasterSourceDTO updateMasterSource(MasterSourceDTO masterSourceDTO);

    String delete(String masterSourceId);

    List<MasterSourceDTO> getAllMasterSource();

    MasterSourceDTO getMasterSourceById(String masterSourceId);

    MasterSourceDTO getMasterSourceByName(String masterSource);

    List<MasterSourceDTO> getMasterSourceByCommunityIdAndName(MasterSourceRequestDto request);
}
