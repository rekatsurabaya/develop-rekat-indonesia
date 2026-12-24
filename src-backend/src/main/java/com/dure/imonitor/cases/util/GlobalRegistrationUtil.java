package com.dure.imonitor.cases.util;

import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class GlobalRegistrationUtil {
    public List<RegistrationInfoFilter> getFilterRegistrationList(GlobalFilters globalFiltersAssignedForRole,
                                                                   List<RegistrationInfoFilter> selectedRegistrationInfoFilter) {
        List<RegistrationInfoFilter> mainRegistrationInfoList = new ArrayList<>();
        Set<String> globalFiltersAssignedForRoleQuestionIdsData = new HashSet<>();
        Set<String> selectedRegistrationInfoFilterForRoleQuestionIdsData = new HashSet<>();
        Set<Long> globalFiltersAssignedForRoleQuestionIds = new HashSet<>();
        Set<Long> selectedRegistrationInfoFilterForRoleQuestionIds = new HashSet<>();
        try {
            if (globalFiltersAssignedForRole != null && globalFiltersAssignedForRole.getRegistrationInfoFilter() != null && selectedRegistrationInfoFilter != null) {

                prepareGlobalFiltersAssignedForRoleQuestionIds(globalFiltersAssignedForRole, selectedRegistrationInfoFilter, globalFiltersAssignedForRoleQuestionIdsData, selectedRegistrationInfoFilterForRoleQuestionIdsData, globalFiltersAssignedForRoleQuestionIds, selectedRegistrationInfoFilterForRoleQuestionIds);

                if (globalFiltersAssignedForRoleQuestionIds.containsAll(selectedRegistrationInfoFilterForRoleQuestionIds)) {
                    Set<String> getCommonData = getCommonDataSet(globalFiltersAssignedForRoleQuestionIdsData, selectedRegistrationInfoFilterForRoleQuestionIdsData);
                    Set<String> getUnCommonData = getUnCommonDataSet(globalFiltersAssignedForRoleQuestionIdsData, selectedRegistrationInfoFilterForRoleQuestionIdsData);
                    for (String commonElement : getCommonData) {
                        RegistrationInfoFilter registrationInfoFilterData = new RegistrationInfoFilter();
                        String[] elementArray = commonElement.split("@#%");
                        registrationInfoFilterData.setQuestionId(Integer.valueOf(String.valueOf(elementArray[0])));
                        registrationInfoFilterData.setOption(String.valueOf(elementArray[1]));
                        mainRegistrationInfoList.add(registrationInfoFilterData);
                    }
                    prepareMainRegistrationList(mainRegistrationInfoList, selectedRegistrationInfoFilterForRoleQuestionIdsData, selectedRegistrationInfoFilterForRoleQuestionIds, getUnCommonData);
                } else {
                    Set<String> getCommonData = getCommonDataSet(globalFiltersAssignedForRoleQuestionIdsData, selectedRegistrationInfoFilterForRoleQuestionIdsData);
                    Set<String> getUnCommonData = getUnCommonDataSet(globalFiltersAssignedForRoleQuestionIdsData, selectedRegistrationInfoFilterForRoleQuestionIdsData);
                    for (String commonElement : getCommonData) {
                        RegistrationInfoFilter registrationInfoFilterData = new RegistrationInfoFilter();
                        String[] elementArray = commonElement.split("@#%");
                        registrationInfoFilterData.setQuestionId(Integer.valueOf(String.valueOf(elementArray[0])));
                        registrationInfoFilterData.setOption(String.valueOf(elementArray[1]));
                        mainRegistrationInfoList.add(registrationInfoFilterData);
                    }
                    for (String unCommonElement : getUnCommonData) {
                        RegistrationInfoFilter registrationInfoFilterData = new RegistrationInfoFilter();
                        String[] elementArray = unCommonElement.split("@#%");
                        registrationInfoFilterData.setQuestionId(Integer.valueOf(String.valueOf(elementArray[0])));
                        registrationInfoFilterData.setOption(String.valueOf(elementArray[1]));
                        mainRegistrationInfoList.add(registrationInfoFilterData);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mainRegistrationInfoList;
    }

    private void prepareMainRegistrationList(List<RegistrationInfoFilter> mainRegistrationInfoList, Set<String> selectedRegistrationInfoFilterForRoleQuestionIdsData, Set<Long> selectedRegistrationInfoFilterForRoleQuestionIds, Set<String> getUnCommonData) {
        for (String unCommonElement : getUnCommonData) {
            RegistrationInfoFilter registrationInfoFilterData = new RegistrationInfoFilter();
            String[] elementArray = unCommonElement.split("@#%");
            boolean flagDataContains = checkData(selectedRegistrationInfoFilterForRoleQuestionIds, Integer.valueOf(String.valueOf(elementArray[0])));
            if (!flagDataContains) {
                registrationInfoFilterData.setQuestionId(Integer.valueOf(String.valueOf(elementArray[0])));
                registrationInfoFilterData.setOption(String.valueOf(elementArray[1]));
                mainRegistrationInfoList.add(registrationInfoFilterData);
            }
            if (selectedRegistrationInfoFilterForRoleQuestionIdsData.contains(unCommonElement)) {
                registrationInfoFilterData.setQuestionId(Integer.valueOf(String.valueOf(elementArray[0])));
                registrationInfoFilterData.setOption(String.valueOf(elementArray[1]));
                mainRegistrationInfoList.add(registrationInfoFilterData);
            }

        }
    }

    private static void prepareGlobalFiltersAssignedForRoleQuestionIds(GlobalFilters globalFiltersAssignedForRole, List<RegistrationInfoFilter> selectedRegistrationInfoFilter, Set<String> globalFiltersAssignedForRoleQuestionIdsData, Set<String> selectedRegistrationInfoFilterForRoleQuestionIdsData, Set<Long> globalFiltersAssignedForRoleQuestionIds, Set<Long> selectedRegistrationInfoFilterForRoleQuestionIds) {
        for (RegistrationInfoFilter registrationData : globalFiltersAssignedForRole.getRegistrationInfoFilter()) {
            globalFiltersAssignedForRoleQuestionIds.add(Long.valueOf(Integer.valueOf(registrationData.getQuestionId())));
            globalFiltersAssignedForRoleQuestionIdsData.add(String.valueOf(Integer.valueOf(registrationData.getQuestionId()) + "@#%" + registrationData.getOption()));
        }
        for (RegistrationInfoFilter selectedRegistrationInfoFilterData : selectedRegistrationInfoFilter) {
            selectedRegistrationInfoFilterForRoleQuestionIds.add(Long.valueOf(Integer.valueOf(selectedRegistrationInfoFilterData.getQuestionId())));
            selectedRegistrationInfoFilterForRoleQuestionIdsData.add(String.valueOf(Integer.valueOf(selectedRegistrationInfoFilterData.getQuestionId()) + "@#%" + selectedRegistrationInfoFilterData.getOption()));
        }
    }

    private Set<String> getCommonDataSet(Set<String> globalFiltersAssignedForRoleQuestionIdsData,
                                         Set<String> selectedRegistrationInfoFilterForRoleQuestionIdsData) {
        Set<String> commonDataSet = new HashSet<>();
        try {

            for (String el : globalFiltersAssignedForRoleQuestionIdsData) {
                if (selectedRegistrationInfoFilterForRoleQuestionIdsData.contains(el)) {
                    commonDataSet.add(el);
                }
            }
            for (String el : selectedRegistrationInfoFilterForRoleQuestionIdsData) {
                if (globalFiltersAssignedForRoleQuestionIdsData.contains(el)) {
                    commonDataSet.add(el);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return commonDataSet;

    }

    private Set<String> getUnCommonDataSet(Set<String> globalFiltersAssignedForRoleQuestionIdsData,
                                           Set<String> selectedRegistrationInfoFilterForRoleQuestionIdsData) {
        Set<String> unCommonDataSet = new HashSet<>();
        try {
            for (String el : globalFiltersAssignedForRoleQuestionIdsData) {
                if (!selectedRegistrationInfoFilterForRoleQuestionIdsData.contains(el)) {
                    unCommonDataSet.add(el);
                }
            }
            for (String el : selectedRegistrationInfoFilterForRoleQuestionIdsData) {
                if (!globalFiltersAssignedForRoleQuestionIdsData.contains(el)) {
                    unCommonDataSet.add(el);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return unCommonDataSet;
    }

    private Boolean checkData(Set<Long> selectedRegistrationInfoFilterForRoleQuestionIds, Integer questionId) {
        Boolean flag = Boolean.FALSE;
        try {
            for (Long selectedQuestionId : selectedRegistrationInfoFilterForRoleQuestionIds) {
                if (Long.valueOf(String.valueOf(questionId)).equals(selectedQuestionId)) {
                    flag = Boolean.TRUE;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return flag;
    }
}
