package com.dure.imonitor.master.controller;

import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.master.dto.MasterSourceDTO;
import com.dure.imonitor.master.dto.MasterSourceRequestDto;
import com.dure.imonitor.master.service.MasterSourceService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/v1.0/master-source")
public class MasterSourceController {
    @Autowired
    private MasterSourceService masterSourceService;

    private static final Logger logger = LogManager.getLogger(MasterSourceController.class);


    @PostMapping
    public ResponseDTO<MasterSourceDTO> addMasterSource(@RequestBody MasterSourceDTO masterSourceDTO, HttpServletResponse httpServletResponse) {

        logger.info("MasterSourceController - Inside addMasterSource method");

        UserDTO userDTO = new UserDTO();

        ResponseDTO<MasterSourceDTO> responseDTO = new ResponseDTO<MasterSourceDTO>();

        int httpStatusCode;
        if (Objects.nonNull(userDTO)) {
            responseDTO.setData(masterSourceService.addMasterSource(masterSourceDTO));
            responseDTO.setMessage(DashboardMessages.MASTER_SOURCE_DATA_SAVE);
            httpStatusCode = HttpStatus.OK.value();
        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    @PutMapping
    public ResponseDTO<MasterSourceDTO> updateMasterSource(@RequestBody MasterSourceDTO masterSourceDTO, HttpServletResponse httpServletResponse) {

        logger.info("MasterSourceController - Inside updateMasterSource method");

        UserDTO userDTO = new UserDTO();

        ResponseDTO<MasterSourceDTO> responseDTO = new ResponseDTO<MasterSourceDTO>();

        int httpStatusCode;
        if (Objects.nonNull(userDTO)) {
            responseDTO.setData(masterSourceService.updateMasterSource(masterSourceDTO));
            responseDTO.setMessage(DashboardMessages.MASTER_SOURCE_DATA_UPDATE);
            httpStatusCode = HttpStatus.OK.value();
        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    @DeleteMapping("/{masterSourceId}")
    public ResponseDTO<String> deleteMasterSource(@PathVariable String masterSourceId, HttpServletResponse httpServletResponse) {

        logger.info("MasterSourceController - Inside deleteMasterSource method");

        UserDTO userDTO = new UserDTO();

        ResponseDTO<String> responseDTO = new ResponseDTO<String>();

        int httpStatusCode;
        if (Objects.nonNull(userDTO)) {
            responseDTO.setData(masterSourceService.delete(masterSourceId));
            responseDTO.setMessage(DashboardMessages.MASTER_SOURCE_DATA_REMOVE);
            httpStatusCode = HttpStatus.OK.value();
        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    @GetMapping
    public ResponseDTO<List<MasterSourceDTO>> getAllMasterSource(HttpServletResponse httpServletResponse) {

        logger.info("MasterSourceController - Inside getAllMasterSource method");

        UserDTO userDTO = new UserDTO();

        ResponseDTO<List<MasterSourceDTO>> responseDTO = new ResponseDTO<List<MasterSourceDTO>>();

        int httpStatusCode;
        if (Objects.nonNull(userDTO)) {
            responseDTO.setData(masterSourceService.getAllMasterSource());
            responseDTO.setMessage(DashboardMessages.MASTER_SOURCE_DATA_FETCH);
            httpStatusCode = HttpStatus.OK.value();
        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    @GetMapping("/{masterSourceId}")
    public ResponseDTO<MasterSourceDTO> getMasterSourceById(@PathVariable String masterSourceId, HttpServletResponse httpServletResponse) {

        logger.info("MasterSourceController - Inside getMasterSourceById method");

        UserDTO userDTO = new UserDTO();

        ResponseDTO<MasterSourceDTO> responseDTO = new ResponseDTO<MasterSourceDTO>();

        int httpStatusCode;
        if (Objects.nonNull(userDTO)) {
            responseDTO.setData(masterSourceService.getMasterSourceById(masterSourceId));
            responseDTO.setMessage(DashboardMessages.MASTER_SOURCE_DATA_FETCH);
            httpStatusCode = HttpStatus.OK.value();
        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    @GetMapping("/name/{masterSourceName}")
    public ResponseDTO<MasterSourceDTO> getMasterSourceByName(@PathVariable String masterSourceName, HttpServletResponse httpServletResponse) {

        logger.info("MasterSourceController - Inside getMasterSourceByName method");

        UserDTO userDTO = new UserDTO();

        ResponseDTO<MasterSourceDTO> responseDTO = new ResponseDTO<MasterSourceDTO>();

        int httpStatusCode;
        if (Objects.nonNull(userDTO)) {
            responseDTO.setData(masterSourceService.getMasterSourceByName(masterSourceName));
            responseDTO.setMessage(DashboardMessages.MASTER_SOURCE_DATA_FETCH);
            httpStatusCode = HttpStatus.OK.value();
        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    @GetMapping("/name")
    public ResponseDTO<List<MasterSourceDTO>> getMasterSourceByCommunityIdAndName(@RequestBody MasterSourceRequestDto request, HttpServletResponse httpServletResponse) {

        logger.info("MasterSourceController - Inside getMasterSourceByCommunityIdAndName method");

        UserDTO userDTO = new UserDTO();

        ResponseDTO<List<MasterSourceDTO>> responseDTO = new ResponseDTO<List<MasterSourceDTO>>();

        int httpStatusCode;
        if (Objects.nonNull(userDTO)) {
            responseDTO.setData(masterSourceService.getMasterSourceByCommunityIdAndName(request));
            responseDTO.setMessage(DashboardMessages.MASTER_SOURCE_DATA_FETCH);
            httpStatusCode = HttpStatus.OK.value();
        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }
}
