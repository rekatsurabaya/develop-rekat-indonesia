package com.dure.imonitor.master.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.dure.imonitor.master.dto.MasterSourceDTO;
import com.dure.imonitor.master.model.MasterSource;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MasterSourceMapper {
    @Mapping(target = "id", source = "masterSourceId")
    MasterSource toEntity(MasterSourceDTO masterSourceDTO);

    @Mapping(source = "id", target = "masterSourceId")
    MasterSourceDTO toDTO(MasterSource masterSource);

    List<MasterSource> toEntities(List<MasterSourceDTO> masterSourceDTOS);

    List<MasterSourceDTO> toDtoList(List<MasterSource> masterSource);
}
