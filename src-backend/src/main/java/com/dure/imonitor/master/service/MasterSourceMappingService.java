package com.dure.imonitor.master.service;

import com.dure.imonitor.master.dto.MasterSourceMappingDTO;

public interface MasterSourceMappingService {
    MasterSourceMappingDTO addMasterSourceMapping(MasterSourceMappingDTO masterSourceMappingDTO);

    MasterSourceMappingDTO getMasterSourceMappingByCommunityAndType(String communityId, String type);
}
