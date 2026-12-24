import React, { useState, useEffect } from "react";
import {
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  TabContent,
  TabPane,
  Nav,
  NavItem,
  NavLink,
} from "reactstrap";
import Select from "react-select";
import { Row, Col, Button, Form } from "react-bootstrap";
import { useTranslation } from "react-i18next";
import { Cascader } from "antd";
import { connect, useSelector } from "react-redux";
import API from "../../services";
import * as URL from "../../services/urls";
import { setApplySurveyFilter, setFilterData } from "../../actions";
import { DataSourceAdvanceFilter } from "./DataSourceAdvanceFilter";
import { globalFilterUtils } from "./globalFiltersUtils";

import { useLocation } from "react-router-dom";
import { useDispatch } from "react-redux";
import moment from "moment";
import { logError } from "../../helper/auth";
import { DashboardOverviewPageUtils } from "../../views/Dashboard/Utils/DashboardOverviewPageUtils";
import _ from "underscore";

// var _ = require("underscore");

var TABS = [
  "Date Range",
  "Registration",
  "Location",
  "Facility",
  "Service",
  "Survey",
  "Case Status",
  "Model",
  "User Category",
];
const CaseOrder = [
  "Open",
  "Validated",
  "Declined",
  "Resolved",
  // "Confirmed",
  // "NotConfirmed",
  "Unable to resolve",
  // "Deactivate",
];

const GlobalFIlter = ({
  UUID,
  languageId,
  isOpen,
  toggleModal,
  setFilterData,
  hideClearButton = false,
  globalFilters,
  languageList,
  roleId,
  filterApplied,
  setDateFilter,
}) => {
  const [t] = useTranslation();
  const [tabList, settabList] = useState([]);
  const [activeTab, setactiveTab] = useState(
    setDateFilter ? "Date Range" : "Registration"
  );
  const [aRegOptions, setaRegOptions] = useState([]);
  const [aServiceOptions, setaServiceOptions] = useState([]);
  const [aSurveyOptions, setaSurveyOptions] = useState([]);
  const [aFacilityOptions, setaFacilityOptions] = useState([]);
  const [aLocationOptions, setaLocationOptions] = useState([]);
  const [aCaseStatusOptions, setaCaseStatusOptions] = useState([]);

  /*  */
  const [registrationOptions, setregistrationOptions] = useState([]);
  const [serviceOptions, setserviceOptions] = useState([]);
  const [surveyOptions, setsurveyOptions] = useState([]);
  const [selectedregistrationOptions, setselectedregistrationOptions] =
    useState([]);
  const [selectedserviceOptions, setselectedserviceOptions] = useState([]);
  const [selectedsurveyOptions, setselectedsurveyOptions] = useState([]);
  const [fromDate, setfromDate] = useState("");
  const [toDate, settoDate] = useState("");
  const [facilityVal, setfacilityVal] = useState([]);
  const [locationVal, setlocationVal] = useState([]);
  const [caseStatusVal, setcaseStatusVal] = useState([]);
  const [selectedDataSource, setSelectedDataSource] = useState([]);
  const [assistedModel, setAssistedModel] = useState([]);
  const [assistedModelFlag, setAssistedModelFlag] = useState();
  const [userCategoryModel, setUserCategoryModel] = useState([]);
  const [userCategoryModelFlag, setUserCategoryModelFlag] = useState();
  const location = useLocation();
  /*  */
  const [selectedGlobalFilterLoc, setselectedGlobalFilterLoc] = useState(null);
  const dispatch = useDispatch();
  const resetGlobalFilter = useSelector((state) => state.resetFilterReducer);

  useEffect(() => {
    if (isOpen) {
      let selectedfilterreg = localStorage.getItem("selectedfilterreg");
      let facilityData = localStorage.getItem("facilityItem");

      if (facilityData) {
        setfacilityVal(facilityData);
      }

      if (selectedfilterreg) {
        setselectedregistrationOptions(JSON.parse(selectedfilterreg));
      }
      let selectedfilterservice = localStorage.getItem("selectedfilterservice");
      if (selectedfilterservice) {
        setselectedserviceOptions(JSON.parse(selectedfilterservice));
      }
      let selectedfilterregsurvey = localStorage.getItem(
        "selectedfilterregsurvey"
      );
      if (selectedfilterregsurvey) {
        setselectedsurveyOptions(JSON.parse(selectedfilterregsurvey));
      }
    } else {
      if (selectedregistrationOptions.length) {
        localStorage.setItem(
          "selectedfilterreg",
          JSON.stringify(selectedregistrationOptions)
        );
      } else if (selectedserviceOptions.length) {
        localStorage.setItem(
          "selectedfilterservice",
          JSON.stringify(selectedserviceOptions)
        );
      } else if (selectedsurveyOptions.length) {
        localStorage.setItem(
          "selectedfilterregsurvey",
          JSON.stringify(selectedsurveyOptions)
        );
      }
    }
  }, [isOpen]);

  useEffect(() => {
    return () => {
      if (selectedregistrationOptions && selectedregistrationOptions.length) {
        localStorage.removeItem("selectedfilterreg");
        //localStorage.setItem("selectedfilterreg");
      } else if (selectedserviceOptions && selectedserviceOptions.length) {
        localStorage.removeItem("selectedfilterservice");
        //localStorage.setItem("selectedfilterservice");
      } else if (selectedsurveyOptions && selectedsurveyOptions.length) {
        localStorage.removeItem("selectedfilterregsurvey");
        //localStorage.setItem("selectedfilterservice");
      }
    };
  }, []);

  useEffect(() => {
    if (tabList && tabList.length) {
      setactiveTab(tabList[1]);
    }
  }, [tabList]);

  useEffect(() => {
    if (resetGlobalFilter) {
      refreshComp();
      filterApplied(false);

      setFilterData(null);
    }
  }, [resetGlobalFilter]);

  useEffect(() => {
    let globalfilteractivemenu = [
      setDateFilter ? "Date Range" : "Registration",
    ];
    let oRequest = {
        communityId: UUID,
        languageId: languageId,
      },
      globalFiltersForCommunity =
        DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getGlobalFiltersForCommunity
        )
          ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
              URL.getGlobalFiltersForCommunity
            )
          : API.post(URL.getGlobalFiltersForCommunity, oRequest),
      oReqRoleDetails = {
        communityId: UUID,
        roleId: roleId,
      },
      oReqLocationMasterList = {
        communityId: UUID,
        countryIds: [],
        levelId: 1,
      },
      getRoleDetails = DashboardOverviewPageUtils.getApiResponseInLocalStorage(
        URL.getRoleDetails
      )
        ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
            URL.getRoleDetails
          )
        : API.post(URL.getRoleDetails, oReqRoleDetails),
      getMasterLocationByCommunityId =
        DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getMasterLocationDataUsingCommunityId
        )
          ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
              URL.getMasterLocationDataUsingCommunityId
            )
          : API.post(
              URL.getMasterLocationDataUsingCommunityId,
              oReqLocationMasterList
            );
    Promise.all([
      globalFiltersForCommunity,
      getRoleDetails,
      getMasterLocationByCommunityId,
    ])
      .then(
        async ([
          globalfiltersforcommunity,
          roledetails,
          masterlocationbycommunityid,
        ]) => {
          const filterForCache = {
            isDefaultFilters: true,
          };
          !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
            URL.getGlobalFiltersForCommunity
          ) &&
            DashboardOverviewPageUtils.setApiResponseInLocalStorage(
              URL.getGlobalFiltersForCommunity,
              globalfiltersforcommunity,
              filterForCache
            );

          !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
            URL.getRoleDetails
          ) &&
            DashboardOverviewPageUtils.setApiResponseInLocalStorage(
              URL.getRoleDetails,
              roledetails,
              filterForCache
            );

          !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
            URL.getMasterLocationDataUsingCommunityId
          ) &&
            DashboardOverviewPageUtils.setApiResponseInLocalStorage(
              URL.getMasterLocationDataUsingCommunityId,
              masterlocationbycommunityid,
              filterForCache
            );

          let data = globalfiltersforcommunity.data;
          let selectedglobalfilterreg =
            roledetails.data.data.roleSpecificFilters;

          let masterLocationByCommunityId = {};
          if (
            masterlocationbycommunityid &&
            masterlocationbycommunityid.data &&
            masterlocationbycommunityid.data.data
          ) {
            if (masterlocationbycommunityid.data.data[0]) {
              masterLocationByCommunityId =
                masterlocationbycommunityid.data.data[0];
              Object.keys(masterLocationByCommunityId).forEach((o) => {
                if (
                  o.includes("World") ||
                  o.includes("WORLD") ||
                  o.includes("world")
                ) {
                  delete masterLocationByCommunityId[o];
                }
              });
            }
          }

          let {
              registrationQuestionsFilters,
              serviceFilters,
              surveyFilters,
              nearmeFilters,
              locationFilters,
            } = data.data ? data.data : {},
            aOptions = [],
            aRegQuestions = (registrationQuestionsFilters || []).map((e) => {
              return e.questionList[0];
            }),
            aServiceQs = (serviceFilters || [])
              .map((e) => {
                let aList = e.serviceQuestions,
                  oTemp = null;
                if (e.serviceQuestions[0]) {
                  oTemp = {
                    serviceId: e.serviceQuestions[0].serviceId,
                    name: e.serviceQuestions[0].serviceName
                      ? e.serviceQuestions[0].serviceName
                      : "",
                    questionnaire: [],
                  };
                  aList.forEach((e) => {
                    oTemp.questionnaire.push(e.questionnaire[0]);
                  });
                }
                return oTemp;
              })
              .filter((e) => e),
            aSurveyQs = (surveyFilters || [])
              .map((e) => {
                let aList = e.surveyQuestions,
                  oTemp = null;
                if (e.surveyQuestions[0]) {
                  oTemp = {
                    surveyId: e.surveyQuestions[0].surveyId,
                    name: e.surveyQuestions[0].surveyName
                      ? e.surveyQuestions[0].surveyName
                      : "",
                    questionnaire: [],
                  };
                  aList.forEach((e) => {
                    oTemp.questionnaire.push(e.questionnaire[0]);
                  });
                }
                return oTemp;
              })
              .filter((e) => e);

          // let updateregdata;
          // if (selectedglobalfilterreg) {
          //   updateregdata = await filterRegQuesOption(
          //     aRegQuestions,
          //     selectedglobalfilterreg
          //   );
          // }
          if (
            selectedglobalfilterreg &&
            selectedglobalfilterreg.registrationInfoFilter.length > 0 &&
            selectedglobalfilterreg.registrationInfoFilter
          ) {
            let updateregdata = await filterRegQuesOption1(
              aRegQuestions,
              selectedglobalfilterreg
            );
            computeRegistrationDDForRolebase(aOptions, updateregdata);
            // settabList([...tabList, 'Registration'])
            globalfilteractivemenu.push(
              setDateFilter ? "Date Range" : "Registration"
            );
            setaRegOptions(aOptions);
          } else {
            computeRegistrationDD(aOptions, aRegQuestions);
            // settabList([...tabList, 'Registration'])
            globalfilteractivemenu.push(
              setDateFilter ? "Date Range" : "Registration"
            );
            setaRegOptions(aOptions);
          }
          /*  */
          let aServ = [];
          aServiceQs.forEach((e) => {
            let { name, serviceId, questionnaire } = e,
              oOption = {
                value: serviceId,
                label: name,
                children: [],
              };
            computeServiceDD(
              oOption.children,
              questionnaire,
              serviceId,
              true,
              serviceId
            );
            aServ.push(oOption);
          });
          // if (
          //   selectedglobalfilterreg &&
          //   selectedglobalfilterreg.serviceFilters &&
          //   selectedglobalfilterreg.serviceFilters.length
          // ) {
          globalfilteractivemenu.push("Service");
          setaServiceOptions(aServ);
          // settabList([...tabList, "Service"]);
          // }
          /*  */

          let aSurvey = [];
          aSurveyQs.forEach((e) => {
            let { name, surveyId, questionnaire } = e,
              oOption = {
                value: surveyId,
                label: name,
                children: [],
              };
            computeServiceDD(
              oOption.children,
              questionnaire,
              surveyId,
              true,
              surveyId
            );
            aSurvey.push(oOption);
          });

          globalfilteractivemenu.push("Survey");
          setaSurveyOptions(aSurvey);

          globalfilteractivemenu.push("Facility");
          //setaFacilityOptions(aFacilities || []); this line gives error "ReferenceError: Cannot access 'aFacilities' before initialization"
          sessionStorage.setItem(
            "masterLocationByCommunityId",
            JSON.stringify(masterLocationByCommunityId)
          );
          let masterlocobj = masterLocationByCommunityId;
          let aLocOptions = [];
          let updatedlocobj = {};
          globalfilteractivemenu.push("Location");
          if (
            selectedglobalfilterreg &&
            selectedglobalfilterreg.geoLocationFilter &&
            selectedglobalfilterreg.geoLocationFilter.length
          ) {
            (selectedglobalfilterreg.geoLocationFilter || []).forEach((e) => {
              checklocationwithmasterlocation(updatedlocobj, e, masterlocobj);
              computeLocationOptions(aLocOptions, updatedlocobj);
            });
            setaLocationOptions(aLocOptions);
            setselectedGlobalFilterLoc(
              selectedglobalfilterreg.geoLocationFilter
            );
          } else {
            locationFilters = [masterLocationByCommunityId];
            (locationFilters || []).forEach((e) => {
              computeLocationOptions(aLocOptions, e);
            });
            setaLocationOptions(aLocOptions);
          }

          let aFacilities = nearmeFilters.map(({ id, name }) => {
            return {
              label: name,
              value: id,
            };
          });
          setaFacilityOptions(aFacilities);

          setaCaseStatusOptions(
            CaseOrder.map((e) => {
              return {
                value: e,
                label: e,
              };
            })
          );

          settabList(globalfilteractivemenu);
        }
      )
      .catch((err) => {});
  }, [UUID, languageId]);

  const filterRegQuesOption = (aregquestions, selectedglobalfilterreg) => {
    return new Promise(async (resolve, reject) => {
      let { registrationInfoFilter } = selectedglobalfilterreg;
      let temparr = [];
      temparr = await aregquestions
        .filter((p) => {
          let { questionId } = p;
          let found = registrationInfoFilter.find(
            (o) => o.questionId == questionId
          );
          if (found) {
            return p;
          }
        })
        .map((res) => {
          let quesfound = false;
          let newoption = {};
          let { questionId, optionMap } = res;
          if (optionMap && Object.keys(optionMap).length) {
            for (let k in optionMap) {
              let found = registrationInfoFilter.find(
                (o) => o.questionId == questionId && optionMap[k] == o.option
              );
              if (found) {
                newoption[k] = optionMap[k];
                quesfound = true;
              }
            }
          }
          if (quesfound == true) {
            return {
              ...res,
              optionMap: newoption,
            };
          }
        });
      resolve(temparr);
    });
  };

  const filterRegQuesOption1 = (aregquestions, selectedglobalfilterreg) => {
    return new Promise(async (resolve, reject) => {
      let { registrationInfoFilter } = selectedglobalfilterreg;
      let temparr = [];

      const recurfunc = (aregques, parentobj, p_arr) => {
        const getfilteredoptionmap = (quesobj) => {
          let { subQuestionId, questionId, optionMap } = quesobj;
          let quesfound = false;
          let newoption = {};

          let filteredquestion = registrationInfoFilter.filter((o) => {
            if (
              subQuestionId &&
              o.additionalParam &&
              o.additionalParam.dependentquestionid &&
              o.additionalParam.dependentquestionid == subQuestionId
            ) {
              return o;
            } else if (
              questionId &&
              o.additionalParam &&
              o.additionalParam.dependentquestionid &&
              o.additionalParam.dependentquestionid == questionId
            ) {
              return o;
            }
          });

          if (optionMap && Object.keys(optionMap).length) {
            for (let k in optionMap) {
              let found = filteredquestion.find(
                (o) => optionMap[k] == o.option
              );
              if (found) {
                newoption[k] = optionMap[k];
                quesfound = true;
              }
            }
          }
          if (quesfound == true) {
            return newoption;
          } else {
            return optionMap;
          }
        };

        aregques.forEach((aregq) => {
          let { questionId, optionMap, subQuestionId, dependentQuestionsList } =
            aregq;
          let aoption = {};
          let filteredquestion = [];

          // let filteredregquesrole =

          if (
            registrationInfoFilter.find(
              (o) => o.questionId && o.questionId == questionId
            )
          ) {
            const checkDep = (regdep, b_arr) => {
              regdep.map((depregobj) => {
                let { questionId, subQuestionId, dependentQuestionsList } =
                  depregobj;
                let quesoobj = {};
                if (
                  registrationInfoFilter.find(
                    (o) =>
                      o.additionalParam &&
                      o.additionalParam.dependentquestionid &&
                      o.additionalParam.dependentquestionid == subQuestionId
                  )
                ) {
                  quesoobj = {
                    ...depregobj,
                    optionMap: getfilteredoptionmap(depregobj),
                  };
                }
                if (dependentQuestionsList && dependentQuestionsList.length) {
                  if (quesoobj && Object.keys(quesoobj).length) {
                    b_arr.push({
                      ...quesoobj,
                      dependentQuestionsList: checkDep(
                        dependentQuestionsList,
                        []
                      ),
                    });
                  } else {
                    quesoobj = {
                      ...depregobj,
                    };
                    if (quesoobj.optionMap) {
                      delete quesoobj.optionMap;
                    }
                    b_arr.push({
                      ...quesoobj,
                      dependentQuestionsList: checkDep(
                        dependentQuestionsList,
                        []
                      ),
                    });
                  }
                } else {
                  if (quesoobj && Object.keys(quesoobj).length) {
                    b_arr.push({
                      ...quesoobj,
                    });
                  } else {
                    quesoobj = {
                      ...depregobj,
                    };
                    if (quesoobj.optionMap) {
                      delete quesoobj.optionMap;
                    }
                    b_arr.push({
                      ...quesoobj,
                    });
                  }
                }
              });
              return b_arr;
            };

            if (
              registrationInfoFilter.find(
                (o) =>
                  o.additionalParam &&
                  o.additionalParam.dependentquestionid &&
                  o.additionalParam.dependentquestionid == questionId
              )
            ) {
              p_arr.push({
                ...aregq,
                optionMap: getfilteredoptionmap(aregq),
                dependentQuestionsList: checkDep(dependentQuestionsList, []),
              });
            } else if (
              dependentQuestionsList &&
              dependentQuestionsList.length
            ) {
              let obj = {
                ...aregq,
              };
              delete obj.optionMap;
              p_arr.push({
                ...obj,
                dependentQuestionsList: checkDep(dependentQuestionsList, []),
              });
            }
          }
        });
      };

      recurfunc(aregquestions, null, temparr);
      resolve(temparr);
    });
  };

  const checklocationwithmasterlocation = (
    updatedlocobj,
    geolocationfilter,
    masterlocobj
  ) => {
    if (Array.isArray(geolocationfilter)) {
      updatedlocobj.push(...geolocationfilter);
    } else {
      for (let g in geolocationfilter) {
        for (const mn in masterlocobj) {
          let m = mn.split("@#")[0];
          if (g == m) {
            if (Object.keys(geolocationfilter[g]).length == 0) {
              updatedlocobj[mn] = masterlocobj[g];
            } else if (Object.keys(geolocationfilter[g]).length > 0) {
              updatedlocobj[mn] = {};
              if (Array.isArray(geolocationfilter[g])) {
                updatedlocobj[mn] = [];
              }
              checklocationwithmasterlocation(
                updatedlocobj[mn],
                geolocationfilter[g],
                masterlocobj[mn]
              );
            }
          }
        }
      }
    }
  };

  const computeLocationOptions = (p_data, p_loc) => {
    if (Array.isArray(p_loc)) {
      p_loc.forEach((e) => {
        if (e.includes("@#")) {
          p_data.push({ value: e.split("@#")[2], label: e.split("@#")[0] });
        } else {
          p_data.push({ value: e, label: e });
        }
      });
    } else {
      for (let i in p_loc) {
        let oTemp = {
          value: i.split("@#")[2],
          label: i.split("@#")[0],
          children: [],
        };
        computeLocationOptions(oTemp.children, p_loc[i]);
        p_data.push(oTemp);
      }
    }
  };

  const computeRegistrationDDForRolebase = (p_aOptions, p_aQues) => {
    p_aQues.forEach((e) => {
      let {
          dependentQuestionsList,
          question,
          name,
          questionId,
          id,
          optionMap,
          subQuestionId,
        } = e,
        oOption = {
          label: question,
          value: subQuestionId ? `${questionId}~${subQuestionId}` : questionId,
          type: "q",
          leveloneparentid: subQuestionId ? subQuestionId : questionId,
          toplevelparentid: questionId,
        };
      if (optionMap && Object.keys(optionMap).length) {
        oOption.children = [];
        for (let k in optionMap) {
          oOption.children.push({
            value: subQuestionId
              ? `${questionId}~${subQuestionId}~${optionMap[k]}`
              : `${questionId}~${optionMap[k]}`,
            label: optionMap[k],
            type: "o",
            parentid: subQuestionId ? subQuestionId : questionId,
            leveloneparentid: subQuestionId ? subQuestionId : questionId,
            toplevelparentid: questionId,
            optionIndex: k,
          });
          // oOption.children.push({
          //   value: optionMap[k],
          //   label: optionMap[k],
          //   type: "o",
          // });
        }
      }
      if (dependentQuestionsList && dependentQuestionsList.length > 0) {
        if (!oOption.children) {
          oOption.children = [];
        }
        computeRegistrationDDForRolebase(
          oOption.children,
          dependentQuestionsList
        );
      }
      p_aOptions.push(oOption);
    });
  };

  const computeRegistrationDD = (p_aOptions, p_aQues) => {
    p_aQues.forEach((e) => {
      let {
          dependentQuestionsList,
          question,
          name,
          questionId,
          id,
          optionMap,
          subQuestionId,
        } = e,
        oOption = {
          label: question,
          value: subQuestionId ? `${questionId}~${subQuestionId}` : questionId,
          type: "q",
          leveloneparentid: subQuestionId ? subQuestionId : questionId,
          toplevelparentid: questionId,
        };
      if (optionMap && Object.keys(optionMap).length) {
        oOption.children = [];
        for (let k in optionMap) {
          oOption.children.push({
            value: subQuestionId
              ? `${questionId}~${subQuestionId}~${optionMap[k]}`
              : `${questionId}~${optionMap[k]}`,
            label: optionMap[k],
            type: "o",
            parentid: subQuestionId ? subQuestionId : questionId,
            leveloneparentid: subQuestionId ? subQuestionId : questionId,
            toplevelparentid: questionId,
            optionIndex: k,
          });
          // oOption.children.push({
          //   value: optionMap[k],
          //   label: optionMap[k],
          //   type: "o",
          // });
        }
      }
      if (dependentQuestionsList && dependentQuestionsList.length > 0) {
        if (!oOption.children) {
          oOption.children = [];
        }
        computeRegistrationDD(oOption.children, dependentQuestionsList);
      }
      p_aOptions.push(oOption);
    });
  };

  /* const computeServiceDD = (p_aOptions, p_aQues) => {
    p_aQues.forEach((e) => {
      let {
          dependentQuestionsList,
          question,
          title,
          id,
          optionMap,
          subQuestionId,
        } = e,
        oOption = {
          label: question,
          value: subQuestionId ? `${id}~${subQuestionId}` : id,
          type: "q",
        };
      if (optionMap && Object.keys(optionMap).length) {
        oOption.children = [];
        for (let k in optionMap) {
          oOption.children.push({
            value: subQuestionId ? `${id}~${subQuestionId}~${k}` : `${id}~${k}`,
            label: optionMap[k],
            type: "o",
          });
        }
      }
      if (dependentQuestionsList && dependentQuestionsList.length > 0) {
        if (!oOption.children) {
          oOption.children = [];
        }
        computeServiceDD(oOption.children, dependentQuestionsList);
      }
      p_aOptions.push(oOption);
    });
  }; */

  const computeServiceDD = (
    p_aOptions,
    p_aQues,
    serviceId = 0,
    singleLevel = false,
    firstlevelquestionidarg
  ) => {
    p_aQues.forEach((e, idx) => {
      let {
        dependentQuestionsList,
        question,
        title,
        id,
        optionMap,
        subQuestionId,
        questionId,
        type,
      } = e;
      let firstlevelquestionid = singleLevel ? id : firstlevelquestionidarg;
      // let val = id;
      if (
        type !== "nearme" &&
        type !== "facility" &&
        type !== "number" &&
        type !== "date" &&
        type !== "text"
      ) {
        let oOption = {
          serviceId: serviceId,
          firstlevelquestionid: singleLevel
            ? id
            : `${firstlevelquestionid}~${id}`,
          label: question,
          // value: subQuestionId ? `${id}~${subQuestionId}` : id,
          // value: subQuestionId ? `${id}~${subQuestionId}` : id,
          value: subQuestionId ? `${questionId}~${subQuestionId}` : id,
          type: "q",
          depquesindex: idx,
        };
        if (optionMap && Object.keys(optionMap).length) {
          oOption.children = [];
          for (let k in optionMap) {
            let oTempOption = {
                serviceId: serviceId,
                firstlevelquestionid: singleLevel
                  ? id
                  : `${firstlevelquestionid}~${id}`,
                value: subQuestionId
                  ? `${questionId}~${subQuestionId}~${k}`
                  : `${id}~${k}`,
                label: optionMap[k],
                type: "o",
              },
              aDeps = [];
            if (dependentQuestionsList && dependentQuestionsList.length > 0) {
              aDeps = dependentQuestionsList.filter(
                ({ selectedOption }) => (selectedOption || []).indexOf(k) > -1
              );
              if (aDeps.length > 0) {
                oTempOption.children = [];
                computeServiceDD(
                  oTempOption.children,
                  aDeps,
                  serviceId,
                  false,
                  firstlevelquestionid
                );
              }
            }
            oOption.children.push(oTempOption);
          }
        }
        p_aOptions.push(oOption);
      }
    });
  };

  const onCHange = (e, selectedOption, p_type) => {
    if (p_type === "registration") {
      setregistrationOptions(selectedOption);
      setselectedregistrationOptions(e);
    } else if (p_type === "service") {
      setserviceOptions(selectedOption);
      setselectedserviceOptions(e);
    } else if (p_type === "survey") {
      setsurveyOptions(selectedOption);
      setselectedsurveyOptions(e);
    }
  };

  const filterLocationWithGlobalLocation = (
    updatedlocobj,
    geolocationfilter,
    parentname
  ) => {
    if (Array.isArray(geolocationfilter)) {
      let parentarr = [...updatedlocobj];
      updatedlocobj = [];
      geolocationfilter.forEach((e) => {
        updatedlocobj.push([...parentarr, e]);
      });
      return updatedlocobj;
    } else {
      for (let g in geolocationfilter) {
        if (g == parentname) {
          updatedlocobj = [...updatedlocobj, g];
          return filterLocationWithGlobalLocation(
            updatedlocobj,
            geolocationfilter[g],
            g
          );
        } else if (
          geolocationfilter[g] &&
          Object.keys(geolocationfilter[g]).length > 0
        ) {
          updatedlocobj = [...updatedlocobj, g];
          return filterLocationWithGlobalLocation(
            updatedlocobj,
            geolocationfilter[g],
            g
          );
        }
      }
    }
  };

  const applyFIlter = (e) => {
    filterApplied(true);
    dispatch(setApplySurveyFilter("filterApplied"));

    let globalFilterMasterCheck = [];
    let globalmasterchildren = [...locationVal];
    if (locationVal && locationVal.length) {
      locationVal.forEach((e) => {
        if (e.length == 1) {
          e.forEach((x, i) => {
            let temparr11 = [];
            (selectedGlobalFilterLoc || []).forEach((e) => {
              let splitname = x;
              if (x.includes(",")) {
                splitname = x.split(",");
              }

              if (Array.isArray(splitname)) {
                splitname.forEach((sn) => {
                  if (e[sn]) {
                    temparr11 = filterLocationWithGlobalLocation(
                      temparr11,
                      { [sn]: e[sn] },
                      sn
                    );
                  }
                });
              } else {
                temparr11 = filterLocationWithGlobalLocation(
                  temparr11,
                  { [x]: e[x] },
                  x
                );
              }
              globalFilterMasterCheck = [
                ...globalFilterMasterCheck,
                ...temparr11,
              ];
            });
          });
        }
      });

      if (globalFilterMasterCheck && globalFilterMasterCheck.length) {
        globalmasterchildren = [...globalFilterMasterCheck];
      }
      let temparr = [];
      globalmasterchildren.map((e) => {
        if (e.length == 1) {
          e.map((ee) => {
            if (ee.includes(",")) {
              ee.split(",").map((county) => {
                let temparr1 = [];
                temparr1.push(county);
                temparr.push(temparr1);
              });
            } else {
              temparr.push([ee]);
            }
          });
        } else if (e.length == 2) {
          let countyarr = e[0].split(","),
            provincearr = e[1].split(",");
          countyarr.map((county) => {
            provincearr.map((prov) => {
              let temparr1 = [];
              temparr1.push(county);
              temparr1.push(prov);
              temparr.push(temparr1);
            });
          });
        } else if (e.length == 3) {
          let countyarr = e[0].split(","),
            provincearr = e[1].split(","),
            distarr = e[2].split(",");
          countyarr.map((county) => {
            provincearr.map((prov) => {
              distarr.map((dist) => {
                let temparr1 = [];
                temparr1.push(county);
                temparr1.push(prov);
                temparr1.push(dist);
                temparr.push(temparr1);
              });
            });
          });
        }
      });
      globalmasterchildren = temparr;
    }

    let oGlobalFilters = {};
    if (fromDate && toDate) {
      oGlobalFilters.dateFilter = {
        from: fromDate,
        toDate: toDate,
      };
    }
    if (registrationOptions) {
      oGlobalFilters.registrationInfoFilter =
        registrationOptions.length > 0 ? registrationOptions : null;
      if (oGlobalFilters.registrationInfoFilter == null) {
        delete oGlobalFilters.registrationInfoFilter;
      }
    }

    if (serviceOptions) {
      oGlobalFilters.serviceFilters =
        serviceOptions.length > 0 ? serviceOptions : null;
      if (oGlobalFilters.serviceFilters == null) {
        delete oGlobalFilters.serviceFilters;
      }
    }

    if (surveyOptions) {
      oGlobalFilters.surveyFilters =
        surveyOptions.length > 0 ? surveyOptions : null;
      if (oGlobalFilters.surveyFilters == null) {
        delete oGlobalFilters.surveyFilters;
      }
    }
    if (facilityVal) {
      oGlobalFilters.nearmeFilters =
        facilityVal.length > 0 ? facilityVal : null;
      if (oGlobalFilters.nearmeFilters == null) {
        delete oGlobalFilters.nearmeFilters;
      }
    }
    if (locationVal) {
      oGlobalFilters.locationFilters =
        globalmasterchildren.length > 0 ? globalmasterchildren : null;
      if (oGlobalFilters.locationFilters == null) {
        delete oGlobalFilters.locationFilters;
      }
    }
    if (caseStatusVal) {
      oGlobalFilters.caseStatusFilter =
        caseStatusVal.length > 0 ? caseStatusVal : null;
      if (oGlobalFilters.caseStatusFilter == null) {
        delete oGlobalFilters.caseStatusFilter;
      }
    }

    if (selectedDataSource) {
      const dataSource =
        globalFilterUtils.transformDataForRedux(selectedDataSource);
      oGlobalFilters.dataSourceFilter = dataSource;
      if (oGlobalFilters.dataSourceFilter == null) {
        delete oGlobalFilters.caseStatusFilter;
      }
    }

    // if(oGlobalFilters.registrationInfoFilter && oGlobalFilters.registrationInfoFilter.length == 0)
    // {
    //   oGlobalFilters = null;
    //   clearFIlter();
    // }
    if (
      Object.keys(oGlobalFilters) &&
      Object.keys(oGlobalFilters).length == 0
    ) {
      // oGlobalFilters = null;
      clearFIlter();
      toggleModal();
    }
    if (assistedModelFlag != undefined) {
      oGlobalFilters.assistedModelFlag = assistedModelFlag;
    }

    if (userCategoryModelFlag != undefined) {
      oGlobalFilters.userCategoryModelFlag = userCategoryModelFlag;
    }

    if (Object.keys(oGlobalFilters).length > 0) {
      setFilterData(oGlobalFilters);
    }
    toggleModal();
  };

  const getValue = (p_val) => {
    let aFinal = [];
    p_val.forEach((arr) => {
      let aVal = null;
      if (arr && arr.length) {
        let parentarr = arr.filter((o) => !o.parentid);
        let childarr = arr.filter((o) => o.parentid);

        if (parentarr.length && !childarr.length) {
          aVal = [[parentarr[0].value]];
        } else if (parentarr[0] && parentarr[0].children) {
          if (parentarr[0].children.length == childarr.length) {
            aVal = [[parentarr[0].value]];
          } else {
            aVal = childarr.map((e, i) => {
              if (typeof e.value === "string" && e.value.includes("~")) {
                let valsplit = e.value.toString().split("~");
                if (valsplit.length == 2) {
                  return [e.parentid, e.value];
                } else if (valsplit.length > 2) {
                  let treeval = [];
                  aRegOptions.forEach((r) => {
                    if (r.toplevelparentid == e.toplevelparentid) {
                      treeval.push(r.value);

                      let traversechild = (tcarr, pobj) => {
                        tcarr.forEach((cobj) => {
                          if (cobj.leveloneparentid == e.leveloneparentid) {
                            if (cobj.type == "o") {
                              treeval.push(pobj.value);
                            }
                            treeval.push(cobj.value);
                          }
                          if (cobj.children && cobj.children.length) {
                            traversechild(cobj.children, cobj);
                          }
                        });
                      };
                      if (r.children && r.children.length) {
                        traversechild(r.children, r);
                      }
                    }
                  });

                  return [...treeval, e.value];
                }
              }
              return [e.value];
            });
          }
        }
      }

      if (aVal) aFinal.push(...aVal);
    });
    return aFinal;
  };

  useEffect(() => {
    if (globalFilters === null) {
      refreshComp();
      filterApplied(false);
    }
  }, [globalFilters]);

  const clearFIlter = () => {
    filterApplied(false);

    setFilterData(null);
    setAssistedModel([]);
    setAssistedModelFlag();
    setUserCategoryModel([]);
    setUserCategoryModelFlag();
    refreshComp();
    toggleModal();
  };

  const refreshComp = () => {
    try {
      localStorage.removeItem("selectedfilterreg");
      localStorage.removeItem("selectedfilterservice");
    } catch {
      const errorObj = {
        component: "GlobalFIlter",
        method: "refreshComp",
        error:
          "selectedfilterreg or selectedfilterservice label is not present in local storage",
      };
      logError(errorObj);
    }
    localStorage.removeItem("facilityItem");
    setselectedserviceOptions([]);
    setselectedregistrationOptions([]);
    setregistrationOptions([]);
    setserviceOptions([]);
    setselectedserviceOptions([]);
    setsurveyOptions([]);
    setselectedsurveyOptions([]);
    setfromDate("");
    settoDate("");
    onCHange("");
    setfacilityVal([]);
    setlocationVal([]);
    setcaseStatusVal([]);
  };

  const onChangeLocation = (e, op) => {
    setlocationVal(e);
  };

  const filter = (inputValue, path) =>
    path.some(
      (option) =>
        option.label.toLowerCase().indexOf(inputValue.toLowerCase()) > -1
    );

  let momentDate = moment().subtract(90, "days").calendar();

  const handleAssistedModel = (e) => {
    setAssistedModel(e);
    if (e.value === "Self-reporting") {
      setAssistedModelFlag(false);
    } else if (e.value === "Assisted-model") {
      setAssistedModelFlag(true);
    }
  };

  const handleUserCategoryModel = (e) => {
    setUserCategoryModel(e);
    if (e.value === "Index") {
      setUserCategoryModelFlag(true);
    } else if (e.value === "HHC") {
      setUserCategoryModelFlag(false);
    }
  };

  return (
    <Modal
      isOpen={isOpen}
      toggle={toggleModal}
      size="lg"
      centered={false}
      className="globalfiltermodal"
    >
      <ModalHeader toggle={toggleModal}>
        {t("Advanced Filters")}
        <Button
          variant="primary"
          className="userDetailBtn"
          onClick={() => toggleModal(false)}
        >
          <i className=" fa fa-window-close color-white "></i>
        </Button>
      </ModalHeader>
      <ModalBody>
        <Row>
          <Col md="4" key={Math.random()}>
            <Nav tabs vertical>
              {TABS &&
                TABS.length &&
                TABS.map((e, index) => {
                  return (
                    <NavItem>
                      <NavLink
                        onClick={() => setactiveTab(e)}
                        // disabled={index > 1 ? true : false}
                        className={`${activeTab === e ? "active" : ""}`}
                      >
                        {t(e)}
                      </NavLink>
                    </NavItem>
                  );
                })}
            </Nav>
          </Col>
          <Col md="8">
            <TabContent activeTab={activeTab} className="bg-transparent">
              {setDateFilter && (
                <TabPane tabId="Date Range">
                  <div className="dateInputWrapper">
                    <Form.Group>
                      <Form.Label>{t("From Date")}</Form.Label>
                      <Form.Control
                        type="date"
                        name="fromdate"
                        value={fromDate}
                        max={new Date().toISOString().split("T")[0]}
                        onChange={({ target }) => {
                          setfromDate(target.value);
                        }}
                      />
                    </Form.Group>
                    <Form.Group>
                      <Form.Label>{t("To Date")}</Form.Label>
                      <Form.Control
                        type="date"
                        name="todate"
                        value={toDate}
                        min={moment(fromDate).format("YYYY-MM-DD")}
                        max={new Date().toISOString().split("T")[0]}
                        onChange={({ target }) => {
                          settoDate(target.value);
                        }}
                        disabled={!fromDate}
                      />
                    </Form.Group>
                  </div>
                </TabPane>
              )}
              <TabPane tabId="Registration">
                <Row>
                  <Col>
                    {aRegOptions.length > 0 && (
                      <Cascader
                        style={{ width: "100%" }}
                        options={aRegOptions}
                        onChange={(e, op) => onCHange(e, op, "registration")}
                        multiple
                        maxTagCount="responsive"
                        value={selectedregistrationOptions}
                        placeholder={t("Please Select")}
                        dropdownMenuColumnStyle={{
                          maxWidth: "250px",
                        }}
                      />
                    )}
                  </Col>
                </Row>
              </TabPane>
              {/* <TabPane tabId="Service">
                <Row>
                  <Col key={Math.random()}>
                    {aServiceOptions.length > 0 && (
                      <Cascader
                        style={{ width: "100%" }}
                        options={aServiceOptions}
                        onChange={(e, op) => onCHange(e, op, "service")}
                        multiple
                        maxTagCount="responsive"
                        defaultValue={selectedserviceOptions}
                        placeholder={t("Please Select")}
                        dropdownMenuColumnStyle={{
                          maxWidth: "250px",
                        }}
                      />
                    )}
                  </Col>
                </Row>
              </TabPane> */}
              <TabPane tabId="Facility">
                {/* <Row className="my-2">
                  <Col>
                    <UncontrolledAlert color="light" fade={true}>
                      {t(
                        "Please note Number of Onboarded and Registered are not applicable for this filter"
                      )}
                    </UncontrolledAlert>
                  </Col>
                </Row> */}
                <Row>
                  <Col>
                    {aFacilityOptions.length > 0 && (
                      <Cascader
                        style={{ width: "100%" }}
                        options={aFacilityOptions}
                        onChange={(e, op) => {
                          setfacilityVal(e);
                        }}
                        multiple
                        maxTagCount="responsive"
                        value={facilityVal}
                        // defaultValue={serviceOptions}
                        placeholder={t("Please Select")}
                        dropdownMenuColumnStyle={{
                          maxWidth: "250px",
                        }}
                      />
                    )}
                  </Col>
                </Row>
              </TabPane>
              {/* <TabPane tabId="Location">
                <Row>
                  <Col>
                    {aLocationOptions.length > 0 && (
                      <Cascader
                        style={{ width: "100%" }}
                        options={aLocationOptions}
                        onChange={(e, op) => onChangeLocation(e, op)}
                        multiple
                        maxTagCount="responsive"
                        value={locationVal}
                        placeholder={t("Please Select")}
                        dropdownMenuColumnStyle={{
                          maxWidth: "250px",
                        }}
                        showSearch={{
                          filter,
                        }}
                        onSearch={(value) => console.log(value)}
                      />
                    )}
                  </Col>
                </Row>
              </TabPane> */}
              {/* <TabPane tabId="Survey">
                <Row>
                  <Col>
                    {aSurveyOptions.length > 0 && (
                      <Cascader
                        style={{ width: "100%" }}
                        options={aSurveyOptions}
                        onChange={(e, op) => onCHange(e, op, "survey")}
                        multiple
                        maxTagCount="responsive"
                        defaultValue={selectedsurveyOptions}
                        placeholder={t("Please Select")}
                        dropdownMenuColumnStyle={{
                          maxWidth: "250px",
                        }}
                      />
                    )}
                  </Col>
                </Row>
              </TabPane> */}
              <TabPane tabId="Case Status">
                <Row>
                  <Col>
                    {aCaseStatusOptions.length > 0 && (
                      <Cascader
                        style={{ width: "100%" }}
                        options={aCaseStatusOptions}
                        onChange={(e, op) => setcaseStatusVal(e)}
                        multiple
                        maxTagCount="responsive"
                        value={caseStatusVal}
                        placeholder={t("Please Select")}
                        dropdownMenuColumnStyle={{
                          maxWidth: "250px",
                        }}
                      />
                    )}
                  </Col>
                </Row>
              </TabPane>
              <TabPane tabId="Data Source">
                <DataSourceAdvanceFilter
                  setSelectedDataSource={setSelectedDataSource}
                  selectedDataSource={selectedDataSource}
                />
              </TabPane>
              <TabPane tabId="Model">
                <div className="dateInputWrapper">
                  <Form.Group>
                    <Form.Label>{t("Please select an option")}</Form.Label>
                    <Select
                      name="assistedModelFlag"
                      value={assistedModel}
                      onChange={(e) => handleAssistedModel(e)}
                      options={[
                        { label: "Self-reporting", value: "Self-reporting" },
                        { label: "Assisted-model", value: "Assisted-model" },
                      ]}
                      closeMenuOnSelect={true}
                    />
                  </Form.Group>
                </div>
              </TabPane>

              <TabPane tabId="User Category">
                <div className="dateInputWrapper">
                  <Form.Group>
                    <Form.Label>{t("Please select an option")}</Form.Label>
                    <Select
                      name="userCategoryFlag"
                      value={userCategoryModel}
                      onChange={(e) => handleUserCategoryModel(e)}
                      options={[
                        { label: "Index", value: "Index" },
                        { label: "HHC", value: "HHC" },
                      ]}
                      closeMenuOnSelect={true}
                    />
                  </Form.Group>
                </div>
              </TabPane>
            </TabContent>
          </Col>
        </Row>
      </ModalBody>
      <ModalFooter>
        <Button
          variant="danger"
          className={hideClearButton ? "hide" : ""}
          onClick={(e) => {
            clearFIlter(e);
          }}
        >
          {t("Clear Filter")}
        </Button>
        <Button type="button" variant="primary" onClick={(e) => applyFIlter(e)}>
          {t("Apply Filter")}
        </Button>
      </ModalFooter>
    </Modal>
  );
};

const mapStateToProps = ({ communityData, globalFilters, selectedLang }) => {
  if (
    window.location.pathname.includes("/demographicprofile") ||
    window.location.pathname.includes("/surveyindicators")
  ) {
    TABS = ["Date Range", "Registration", "Model"];
  } else if (window.location.pathname.includes("/responsedashboard")) {
    TABS = [
      "Date Range",
      "Registration",
      "Facility",
      "Case Status",
      "Data Source",
      "Model",
    ];
  } else if (
    window.location.pathname.includes("/casestatistics") ||
    window.location.pathname.includes("/userstatistics") ||
    window.location.pathname.includes("/attentancereport") ||
    window.location.pathname.includes("/reportstatistics")
  ) {
    TABS = ["Date Range"];
  } else if (window.location.pathname.includes("/clmdashboard")) {
    TABS = ["Registration", "Facility", "Case Status", "Data Source", "Model"];
  } else {
    TABS = [
      // "Date Range",
      "Registration",
      // "Location",
      "Facility",
      // "Service",
      // "Survey",
      "Case Status",
      "Data Source",
    ];
  }
  return {
    UUID: communityData.communityId,
    globalFilters: globalFilters,
    languageId: selectedLang ? selectedLang.languageId : 1,
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
    roleId: communityData.roleId ? communityData.roleId : "",
  };
};
export default connect(mapStateToProps, { setFilterData })(GlobalFIlter);
