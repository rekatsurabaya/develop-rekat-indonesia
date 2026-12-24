import * as actionType from "./actionTypes";

export const setUserDetail = (data) => ({
  type: actionType.SET_USER_DETAIL,
  payload: data,
});

export const setLanguageList = (data) => ({
  type: actionType.SET_LANGUAGE_LIST,
  payload: data,
});

export const changeUUID = (p_uuid) => {
  return {
    type: actionType.CHANGE_UUID,
    payload: p_uuid,
  };
};

export const reloadPage = (p_val) => {
  return {
    type: actionType.RELOAD_PAGE,
    payload: p_val,
  };
};

export const setSelectedNearme = (p_val) => {
  return {
    type: actionType.SET_SELECTED_NEARME,
    payload: p_val,
  };
};

export const resetSelectedNearme = () => {
  return {
    type: actionType.RESET_SELECTED_NEARME,
  };
};

export const setLanguageSelected = (p_val) => {
  return {
    type: actionType.SELECTED_LANGUAGE,
    payload: p_val,
  };
};

export const setupdateTourguide = (p_val) => {
  return {
    type: actionType.TOUR_GUIDE,
    payload: p_val,
  };
};

export const cloningAvailable = (p_val) => {
  return {
    type: actionType.CLONING_FLAG,
    payload: p_val,
  };
};

export const setupdateNavbar = (p_val) => {
  return {
    type: actionType.Feedback_Mod,
    payload: p_val,
  };
};

export const setFilterFlag = (p_val) => {
  return {
    type: actionType.SETFILTER_FLAG,
    payload: p_val,
  };
};

export const setFilterData = (p_val) => {
  return {
    type: actionType.SETFILTER_DATA,
    payload: p_val,
  };
};

export const setDownloadFunction = (p_val) => {
  return {
    type: actionType.SETDOWNLOAD_PDF,
    payload: p_val,
  };
};

export const setResetDownloadFunction = (p_val) => {
  return {
    type: actionType.RESETDOWNLOAD_PDF,
    payload: p_val,
  };
};

export const setResetFilterFunction = (p_val) => {
  return {
    type: actionType.RESETFILTER_PDF,
    payload: p_val,
  };
};

export const setActiveCLLTabFunction = (p_val) => {
  return {
    type: actionType.ACTIVE_CLL_TAB,
    payload: p_val,
  };
};

export const setRaisedCaseLocation = (p_val) => {
  return {
    type: actionType.SET_CASE_LOCATION,
    payload: p_val,
  };
};

export const setSelectedService = (p_val) => {
  return {
    type: actionType.SET_SELECTED_SERVICE,
    payload: p_val,
  };
};

export const setDemoGrpahicsData = (p_val) => {
  return {
    type: actionType.SET_DEMOGRAPHICSDATA,
    payload: p_val,
  };
};

export const setCummulativeFilter = (p_val) => {
  return {
    type: actionType.SET_CUMLATIVE_FILTER,
    payload: p_val,
  };
};

export const setImageURL = (p_val) => {
  return {
    type: actionType.SET_URLS,
    payload: p_val,
  };
};

export const setStoreImageURL = (p_val) => {
  return {
    type: actionType.SET_URLS,
    payload: p_val,
  };
};

export const setApplySurveyFilter = (p_val) => {
  return {
    type: actionType.APPLY_SURVEY_FILTER,
    payload: p_val,
  };
};

export const setResetSurveyFilter = (p_val) => {
  return {
    type: actionType.RESET_SURVEY_FILTER,
    payload: p_val,
  };
};

export const setDownlaodClmPdf = (p_val) => {
  return {
    type: actionType.SET_DOWNLOAD_CLM_PDF,
    payload: p_val,
  };
};

export const setCheckAllChartLoaded = (p_val) => {
  return {
    type: actionType.SET_CHECK_ALL_CHART_LOAD,
    payload: p_val,
  };
};

export const setSurveyMedia = (p_val) => {
  return {
    type: actionType.SET_SURVEY_MEDIA,
    payload: p_val,
  };
};

export const setInboxDrawer = (p_val) => {
  return {
    type: actionType.SET_INBOX_DRAWER,
    payload: p_val,
  };
};

export const setServiceIndicatorList = (p_val) => {
  return {
    type: actionType.SET_SERVICE_INDICATOR,
    payload: p_val,
  };
};
