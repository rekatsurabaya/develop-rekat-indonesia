package com.dure.imonitor.cases.service.impl;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dure.imonitor.cases.dto.LinkCommunityCaseStatusDTO;
import com.dure.imonitor.cases.dto.WorkflowCommunityCaseStatusDTO;
import com.dure.imonitor.cases.model.LinkCommunityCaseStatus;
import com.dure.imonitor.cases.model.WorkflowCommunityCaseStatus;
import com.dure.imonitor.cases.pojo.CaseStatusDetails;
import com.dure.imonitor.cases.repos.LinkCommunityCaseStatusRepostiory;
import com.dure.imonitor.cases.repos.WorkflowCommunityCaseStatusRepostiory;
import com.dure.imonitor.cases.request.AddWorkflowCommunityCaseStatusRequest;
import com.dure.imonitor.cases.request.GetCaseStatusForCommunityRequest;
import com.dure.imonitor.cases.request.GetWorkflowCommunityCaseStatusRequest;
import com.dure.imonitor.cases.request.LinkCaseStatusToCommunityRequest;
import com.dure.imonitor.cases.response.GetCaseStatusForCommunityResponse;
import com.dure.imonitor.cases.response.GetWorkflowCommunityCaseStatusResponse;
import com.dure.imonitor.cases.service.CaseStatusService;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.user.dto.UserDTO;

@Service
public class CaseStatusServiceImpl implements CaseStatusService {

	private static final Logger logger = LogManager.getLogger(CaseStatusServiceImpl.class);

	@Autowired
	LinkCommunityCaseStatusRepostiory linkCommunityCaseStatusRepostiory;
	
	@Autowired
	WorkflowCommunityCaseStatusRepostiory workflowCommunityCaseStatusRepostiory;

	@Override
	public String linkCaseStatusToCommunity(LinkCaseStatusToCommunityRequest linkCaseStatusToCommunityRequest,
			UserDTO userDTO) {

		logger.info("CaseStatusServiceImpl - Inside linkCaseStatusToCommunity method");
		try {

			for(CaseStatusDetails caseStatusDetails : linkCaseStatusToCommunityRequest.getCaseStatusDetailsList()) {
			
				if (!linkCommunityCaseStatusRepostiory.existsByCommunityIdAndCaseStatusId(
						linkCaseStatusToCommunityRequest.getCommunityId(),
						caseStatusDetails.getId())) {
	
					LinkCommunityCaseStatus caseStatusCommunity = new LinkCommunityCaseStatus(
							SequenceGenerator.generateSequence(LinkCommunityCaseStatus.SEQUENCE_NAME),
							linkCaseStatusToCommunityRequest.getCommunityId(),
							caseStatusDetails.getId(),
							caseStatusDetails.getStatus());
					caseStatusCommunity.setCreatedDate(CommonUtils.getCurrentDate());
					linkCommunityCaseStatusRepostiory.save(caseStatusCommunity);
				} 
			}

			return AppMessages.MSG_CASE_STATUS_LINKED_TO_COMMUNITY;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	@Override
	public String addWorkflowCommunityCaseStatus(AddWorkflowCommunityCaseStatusRequest
			addWorkflowCommunityCaseStatusRequest, UserDTO userDTO) {
		
		logger.info("CaseStatusServiceImpl - Inside addWorkflowCommunityCaseStatus method");
		try {

				if (!workflowCommunityCaseStatusRepostiory.existsByCommunityIdAndCaseStatusId(
						addWorkflowCommunityCaseStatusRequest.getCommunityId(),
						addWorkflowCommunityCaseStatusRequest.getCaseStatusId())) {
	
					WorkflowCommunityCaseStatus workflowCommunityCaseStatus = new WorkflowCommunityCaseStatus(
							SequenceGenerator.generateSequence(WorkflowCommunityCaseStatus.SEQUENCE_NAME),
							addWorkflowCommunityCaseStatusRequest.getCommunityId(),
							addWorkflowCommunityCaseStatusRequest.getCaseStatusId(),
							addWorkflowCommunityCaseStatusRequest.getCaseStatus(), 
							addWorkflowCommunityCaseStatusRequest.getCaseStatusDetailsList());
					workflowCommunityCaseStatus.setCreatedDate(CommonUtils.getCurrentDate());
					workflowCommunityCaseStatusRepostiory.save(workflowCommunityCaseStatus);
				}else
					throw new NotFoundException(ErrorMessages.WORKFLOW_COMMUNITY_CASESTATUS_DUPLICATE);

			return AppMessages.MSG_WORKFLOW_COMMUNITY_CASESTATUS_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetCaseStatusForCommunityResponse> getCaseStatusForCommunity(
			GetCaseStatusForCommunityRequest getCaseStatusForCommunityRequest, UserDTO userDTO) {

		logger.info("CaseStatusServiceImpl - Inside getCaseStatusForCommunity method");

		try {

			List<LinkCommunityCaseStatus> linkCommunityCaseStatusList = linkCommunityCaseStatusRepostiory
					.findByCommunityId(getCaseStatusForCommunityRequest.getCommunityId());

			if (Objects.nonNull(linkCommunityCaseStatusList) && linkCommunityCaseStatusList.size() > 0)
				return getCaseStatusForCommunityResponse(linkCommunityCaseStatusList.stream()
						.map(LinkCommunityCaseStatus::getLinkCommunityCaseStatusDTO).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.NO_CASESTATUS_LINK_FOUND_TO_COMMUNITY);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	private List<GetCaseStatusForCommunityResponse> getCaseStatusForCommunityResponse(
			List<LinkCommunityCaseStatusDTO> linkCommunityCaseStatusDTOList) {

		List<GetCaseStatusForCommunityResponse> getCaseStatusForCommunityResponseList = new LinkedList();

		for (LinkCommunityCaseStatusDTO linkCommunityCaseStatusDTO : linkCommunityCaseStatusDTOList) {

			GetCaseStatusForCommunityResponse getCaseStatusForCommunityResponse = new GetCaseStatusForCommunityResponse(
					linkCommunityCaseStatusDTO.getCaseStatusId(), linkCommunityCaseStatusDTO.getCaseStatus());
			getCaseStatusForCommunityResponseList.add(getCaseStatusForCommunityResponse);
		}

		return getCaseStatusForCommunityResponseList;
	}

	@Override
	public GetWorkflowCommunityCaseStatusResponse getWorkflowCommunityCaseStatus(
			GetWorkflowCommunityCaseStatusRequest getWorkflowCommunityCaseStatusRequest, UserDTO userDTO) {
		
		logger.info("CaseStatusServiceImpl - Inside getWorkflowCommunityCaseStatus method");

		try {
			WorkflowCommunityCaseStatus workflowCommunityCaseStatus = workflowCommunityCaseStatusRepostiory
					.findByCommunityIdAndCaseStatusId(getWorkflowCommunityCaseStatusRequest.getCommunityId(),
							getWorkflowCommunityCaseStatusRequest.getCaseStatusId());

			if (Objects.nonNull(workflowCommunityCaseStatus))
				return getWorkflowCommunityCaseStatus(workflowCommunityCaseStatus.getWorkflowCommunityCaseStatusDTO());

			throw new NotFoundException(ErrorMessages.WORKFLOW_COMMUNITY_CASESTATUS_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	private GetWorkflowCommunityCaseStatusResponse getWorkflowCommunityCaseStatus(WorkflowCommunityCaseStatusDTO workflowCommunityCaseStatusDTO) {
		
		return new GetWorkflowCommunityCaseStatusResponse(workflowCommunityCaseStatusDTO.getCaseStatusId(),
				workflowCommunityCaseStatusDTO.getCaseStatus(),
				workflowCommunityCaseStatusDTO.getCaseStatusList());
	}

}
