package com.dure.imonitor.master.controller;

import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.master.dto.MasterSourceMappingDTO;
import com.dure.imonitor.master.service.MasterSourceMappingService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/v1.0/master-source-mapping")
public class MasterSourceMappingController {
    @Autowired
    private MasterSourceMappingService masterSourceMappingService;

    private static final Logger logger = LogManager.getLogger(MasterSourceMappingController.class);

    @PostMapping
    public ResponseDTO<MasterSourceMappingDTO> addMasterMapping(@RequestBody MasterSourceMappingDTO masterSourceMappingDTO, HttpServletResponse httpServletResponse) {

        logger.info("MasterSourceMappingController - Inside addMasterMapping method");

        UserDTO userDTO = new UserDTO();

        ResponseDTO<MasterSourceMappingDTO> responseDTO = new ResponseDTO<MasterSourceMappingDTO>();

        int httpStatusCode;
        if (Objects.nonNull(userDTO)) {
            responseDTO.setData(masterSourceMappingService.addMasterSourceMapping(masterSourceMappingDTO));
            responseDTO.setMessage("Master Source Mapping Data saved successfully");
            httpStatusCode = HttpStatus.OK.value();
        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

    @GetMapping("/community/type")
    public ResponseDTO<MasterSourceMappingDTO> getMasterSourceMappingByCommunityAndType(@RequestParam String communityId, @RequestParam String type, HttpServletResponse httpServletResponse) {

        logger.info("MasterSourceMappingController - Inside addMasterMapping method");

        UserDTO userDTO = new UserDTO();

        ResponseDTO<MasterSourceMappingDTO> responseDTO = new ResponseDTO<MasterSourceMappingDTO>();

        int httpStatusCode;
        if (Objects.nonNull(userDTO)) {
            responseDTO.setData(masterSourceMappingService.getMasterSourceMappingByCommunityAndType(communityId, type));
            responseDTO.setMessage("Master Source Mapping Data saved successfully");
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