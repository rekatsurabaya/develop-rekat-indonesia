package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.master.model.MasterCaseStatus;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class CaseStatusUtil {
    public static void prepareCaseStatusList(LinkedList<CaseStatus> caseStatusList, List<MasterCaseStatus> masterCaseStatusList, Map.Entry<String, JsonNode> subNodesValue) {
        if (subNodesValue.getKey().equalsIgnoreCase("Status")) {
            Boolean isCheckFlag = Boolean.TRUE;
            for (MasterCaseStatus status : masterCaseStatusList) {
                if (status.getStatus().equalsIgnoreCase(subNodesValue.getValue().asText().trim())) {
                    CaseStatus caseStatus = new CaseStatus();
                    caseStatus.setId(status.getId().intValue());
                    caseStatus.setStatus(status.getStatus());
                    caseStatus.setCreatedDate(new Date());
                    isCheckFlag = Boolean.FALSE;
                    caseStatusList.add(caseStatus);
                    break;
                }
            }
            if (isCheckFlag) {
                for (MasterCaseStatus status : masterCaseStatusList) {
                    if (status.getStatus().equalsIgnoreCase("Open")) {
                        CaseStatus caseStatus = new CaseStatus();
                        caseStatus.setId(status.getId().intValue());
                        caseStatus.setStatus(status.getStatus());
                        caseStatus.setCreatedDate(new Date());
                        caseStatusList.add(caseStatus);
                        break;
                    }
                }
            }
        }
    }
}
