package com.dure.imonitor.master.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.springframework.stereotype.Component;

import com.dure.imonitor.master.dto.MasterSourceMappingDTO;
import com.dure.imonitor.master.model.MasterSourceMapping;

@Mapper(componentModel = "spring")
public interface MasterSourceMappingMapper {
    MasterSourceMapping toEntity(MasterSourceMappingDTO request);

    MasterSourceMappingDTO toDTO(MasterSourceMapping masterSource);

    List<MasterSourceMapping> toEntities(List<MasterSourceMappingDTO> request);

    List<MasterSourceMappingDTO> toDTOList(List<MasterSourceMapping> masterSource);
}
