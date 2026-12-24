import React, { useState, useEffect, useRef, useCallback } from "react";
import { Container, Row, Col, Button } from "react-bootstrap";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { TabContent, TabPane, Nav, NavItem, NavLink } from "reactstrap";
import { TreeSelect } from "antd";
import Indicator from "../../components/dashboard/Indicator";
import API from "../../services";
import * as URL from "../../services/urls";
import {
  lineConfig,
  drilldownConfig,
} from "../../components/highcharts/chartconfig";
import Dashboardmap from "./Dashboardmap";
import {
  Card,
  CardBody,
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
} from "reactstrap";
import ChartComponent from "../../components/highcharts/ChartComponent";
import DrilldownChartComponentwithRegistration from "../../components/highcharts/DrilldownChartComponentwithRegistration";
import Loader from "../../components/loaders/loader";
import FacilityMap from "../Smartsetup/Nearme/FacilityMap";
import { final_config } from "../../services/firebase";
import { reportPdfUrl } from "../../config/runtime";
import moment from "moment";
import { showAlert } from "../../components/core/errorhandling";
import html2canvas from "html2canvas";
import { jsPDF } from "jspdf";
import {
  computeLocationFilters,
  filterRegWithDep,
  filterServiceDataMap,
} from "./../../helper";
import ComputServiceTab from "../Dashboardoverview/DashboardComputeServiceTab";
import { Cascader } from "antd";
import { logError } from "../../helper/auth";
import * as htmlToImage from "html-to-image";

const trendOptions = [
  { name: "7 Days", value: 7 },
  { name: "30 Days", value: 30 },
  { name: "90 Days", value: 90 },
  { name: "1 Year", value: 365 },
];

const Programdashboard = ({
  UUID,
  languageId,
  communityName,
  globalFilters,
  languageList,
  roleName,
  roleId,
}) => {
  const [t] = useTranslation();
  const [activeTab, setactiveTab] = useState("adminmap"); //facilitmap  adminmap
  const [dashboardKey, setDashboardKey] = useState(0);
  const [facilityKey, setFacilityKey] = useState(0);
  const [loading, setLoading] = useState(true);
  const [totalOnboarded, setTotalOnboarded] = useState(0);
  const [totalRegistered, setTotalRegistered] = useState(0);
  const [totalReportedCases, setTotalReportedCases] = useState(0);
  const [totalReportedCasesPercentage, settotalReportedCasesPercentage] =
    useState(0);
  const [activeMembers, setactiveMembers] = useState(0);
  const [serviceData, setServiceData] = useState([]);
  const [surveyApplicantData, setsurveyApplicantData] = useState([]);

  //Map
  const [markerData, setMarkerData] = useState([]);
  const [drillGraphData, setDrillGraphData] = useState(null);
  const hCHart = useRef();
  const DBURL = `${final_config.databaseURL}/${UUID}/user_usage.json`;
  const newDBURL = `${final_config.databaseURL}/${UUID}/sturctured_data.json`;
  const [firebaseData, setfirebaseData] = useState(null);
  const [hitsData, sethitsData] = useState(null);
  const [submodulehitsData, setsubmodulehitsData] = useState(null);
  const [indicatorList, setindicatorList] = useState([
    {
      value: "T1",
      label: "Barriers to TB Services",
      index: 0,
    },
    {
      value: "T2",
      label: "Barriers to TB Support Services",
      index: 1,
    },
    {
      value: "T3",
      label: "Human Rights Violations",
      index: 2,
    },
    {
      value: "T4",
      label: "TB Stigma",
      index: 3,
    },
  ]);
  const [indicatorChange, setindicatorChange] = useState({
    value: "T1",
    label: "Barriers to TB Services",
    index: 0,
  });
  const [dataloading, setDataloading] = useState(true);
  const callback = useCallback((selectedData) => {
    setDrillGraphData(selectedData);
    loadData(selectedData);
  }, []);
  const [isExpanded, setIsExpanded] = useState("12 mb-4");
  const [RegServiceData, setRegServiceData] = useState([]);
  const [activeTabMap, setActiveTabMap] = useState([1, true]);
  const [serviceId, setServiceId] = useState("");
  const [questionId, setQuestionId] = useState("");
  const [defaultVals, setdefaultVals] = useState([]);
  const [trendPeriod, setTrendPeriod] = useState(trendOptions[3].value);
  const [trendData, setTrendData] = useState({});
  const [trendDataCurr, setTrendDataCurr] = useState({});
  const [changeDetector, setchangeDetector] = useState(true);
  const [aServiceOptions, setaServiceOptions] = useState([]);
  const [serviceOptions, setserviceOptions] = useState([]);
  const [allLangFilter, setAllLangFilter] = useState([]);
  const [dayWiseData, setDayWiseData] = useState({});
  const [SelectedMonth, setSelectedMonth] = useState({
    value: "09",
    label: "Sep",
  });
  const [months, setMonths] = useState([
    { value: "01", label: "Jan" },
    { value: "02", label: "Feb" },
    { value: "03", label: "Mar" },
    { value: "04", label: "Apr" },
    { value: "05", label: "May" },
    { value: "06", label: "Jun" },
    { value: "07", label: "Jul" },
    { value: "08", label: "Aug" },
    { value: "09", label: "Sep" },
    { value: "10", label: "Oct" },
    { value: "11", label: "Nov" },
    { value: "12", label: "Dec" },
  ]);

  const [value, setValue] = useState([]);
  const [listOfServices, setListOfServices] = useState([]);
  const [caselist, setCaseList] = useState([]);
  const [activeTabBarrier, setactiveTabBarrier] = useState("");
  const [questionBank, setquestionBank] = useState(null);

  const [allLangServiceData, setAllLangServiceData] = useState([]);
  const [aLocationOptions, setaLocationOptions] = useState([]);
  const [filterModal, setfilterModal] = useState(false);
  const [locationVal, setlocationVal] = useState([]);
  const [TABS, setTabs] = useState(["Locations"]);

  const toggleModal = () => {
    setfilterModal((prev) => !prev);
  };

  useEffect(() => {
    setLoading(true);
    let oServiceListRequest = { communityId: UUID, languageId: languageId },
      oCaseListRequest = {
        communityId: UUID,
        languageId: languageId,
        roleId: roleId,
        isDefaultFilters: true,
      },
      oServiceList = API.post(URL.getServiceByCommunityId, oServiceListRequest);
    let oCaseList = API.post(
      URL.getServiceAnalysisByCommunityIdWithGlobalFilters,
      oCaseListRequest
    );

    let dstbService = ["Barriers to TB Health Services"];

    Promise.all([oServiceList, oCaseList])
      .then(([resservicelist, caselist]) => {
        let oServ = resservicelist.data.data,
          aCaselist = Array.isArray(caselist.data.data)
            ? caselist.data.data
            : [],
          aServ = Array.isArray(oServ) ? oServ : [];

        let serviceList = [];
        // if (roleName === "DS-TB") {
        aServ.forEach((element) => {
          if (dstbService.indexOf(element.name) != -1) {
            serviceList.push(element);
          }
        });

        let sActive = serviceList[0] ? serviceList[0].name : "";
        let nId = serviceList[0] ? serviceList[0].id : "";
        setListOfServices(serviceList);
        setactiveTabBarrier(sActive);
        loadQuestions(nId);

        // } else if (roleName === "MDR-TB") {
        //   aServ.forEach(element => {
        //     if (dstbService.indexOf(element.name) === -1) {
        //       serviceList.push(element);
        //     }
        //   });

        //   let sActive = serviceList[0] ? serviceList[0].name : "";
        //   let nId = serviceList[0] ? serviceList[0].id : "";
        //   setListOfServices(serviceList);
        //   setactiveTab(sActive);
        //   loadQuestions(nId);

        // } else {
        // let sActive = aServ[0] ? aServ[0].name : "";
        // let nId = aServ[0] ? aServ[0].id : "";
        // setListOfServices(aServ);
        // setactiveTabBarrier(sActive);
        // loadQuestions(nId);
        // }
        aCaselist = aCaselist.filter(
          ({ caseStatus }) => caseStatus !== "Declined"
        );
        setCaseList(aCaselist);
      })
      .catch((err) => {
        setLoading(false);
      });
  }, [UUID]);

  useEffect(() => {
    if (value && value.length > 0) {
      let arry = [];
      value.forEach((element, i) => {
        // Changed the variable from aServiceOptions to allLangServiceData
        allLangServiceData.map((serviceobj, idx) => {
          let assignSelectedValue = (p_arr) => {
            p_arr.map((x) => {
              if (x.value === element) {
                arry.push([x]);
              } else if (x.children && x.children.length > 0) {
                assignSelectedValue(x.children);
              }
            });
          };

          if (serviceobj.value == element) {
            arry.push([serviceobj]);
          } else if (serviceobj.children && serviceobj.children.length > 0) {
            assignSelectedValue(serviceobj.children);
          }
        });
      });
      getValue(arry);
      setserviceOptions(arry);
      if (arry.length === 0) {
        setActiveTabMap([0, true]);
        setServiceId("");
        setQuestionId("");
      }
    } else {
      setserviceOptions([]);
    }
  }, [value]);

  const loadQuestions = (p_id) => {
    setLoading(true);
    let oServiceChildRequest = {
      communityId: UUID,
      languageId: 1,
      serviceId: p_id,
    };
    let oServiceChild = API.post(
      URL.getQuestionsByServiceId,
      oServiceChildRequest
    );
    Promise.all([oServiceChild])
      .then(([resservicechild]) => {
        let servicechildResponse = resservicechild.data.data,
          oTemp = questionBank;
        if (!oTemp) {
          oTemp = {};
        }
        oTemp[p_id] = servicechildResponse;
        setquestionBank(oTemp);
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        showAlert();
      });
  };

  const onChange = (newValue, oldvalue, object) => {
    setValue(newValue);
    // setserviceOptions(newValue);
    // if (newValue.length === 0) {
    //   setActiveTabMap([0, true]);
    //   setServiceId("");
    //   setQuestionId("");
    // }
  };

  useEffect(() => {
    // loadDayWiseData();
  }, [SelectedMonth]);

  const filter = (inputValue, path) =>
    path.some(
      (option) =>
        option.label.toLowerCase().indexOf(inputValue.toLowerCase()) > -1
    );

  const loadDayWiseData = () => {
    setDayWiseData({});
    let currentYear = new Date().getFullYear();
    let oRequest = {
      communityId: UUID,
      month: SelectedMonth.value,
      reportedUser: false,
      roleType: ["Applicant", "GuestUser", "Admin"],
      year: currentYear,
    };

    let oDayWiseData = API.post(URL.getDayWiseUsersandReportedUser, oRequest);
    Promise.all([oDayWiseData])
      .then(([dayWiseData]) => {
        let oData = dayWiseData.data.data;
        setDayWiseData(oData);
      })
      .catch((e) => {
        console.log(e);
        showAlert();
      });
  };

  useEffect(() => {
    getAllLangFilter();
  }, [serviceId, questionId, defaultVals]);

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

  useEffect(() => {
    let oRequestNew = {
        communityId: UUID,
        languageId: languageId,
      },
      aDefault = [],
      oServiceSum = API.post(URL.getServiceByCommunityId, oRequestNew),
      oFilters = API.post(URL.getQuestionsForAllService, oRequestNew);

    Promise.all([oServiceSum, oFilters])
      .then(([{ data }, odata]) => {
        data.data.map((el, idx) => {
          if (idx == 0) {
            aDefault[0] = el.id;
          }
          let oRequest = {
            communityId: UUID,
            languageId: languageId,
            serviceId: el.id,
          };
          API.post(URL.getQuestionsByServiceIdForDashboard, oRequest).then(
            (res) => {
              el.questionnaire = [];
              if (res.data.data) {
                res.data.data.map((ell, id) => {
                  if (idx == 0 && id == 0) {
                    setDashboardKey((prev) => prev + 1);
                    aDefault[1] = ell.questionnaire[0].id;
                  }
                  el.questionnaire.push(ell.questionnaire[0]);
                  setdefaultVals(aDefault);
                });
              }
            }
          );
        });
        setindicatorList(data.data);
        let serviceFilters = odata.data.data ? odata.data.data : [],
          aServiceQs = (serviceFilters || []).map((e) => {
            let aList = e.serviceQuestions.length > 0 ? e.serviceQuestions : [];
            if (e.serviceQuestions.length > 0) {
              let oTemp = {
                serviceId: e.serviceQuestions[0].serviceId,
                name: e.serviceQuestions[0].serviceName
                  ? e.serviceQuestions[0].serviceName
                  : "",
                questionnaire: [],
              };
              aList.forEach((e) => {
                oTemp.questionnaire.push(e.questionnaire[0]);
              });
              return oTemp;
            }
          });
        // console.log("aServiceQs",aServiceQs)
        let records = aServiceQs.filter((x) => x !== undefined);
        let aServ = [];
        records.forEach((e) => {
          let { name, serviceId, questionnaire } = e,
            oOption = {
              title: name,
              value: serviceId,
              //label: name,
              children: [],
            };
          // console.log("oOption abcd",oOption, questionnaire)
          computeServiceDD(
            oOption.children,
            questionnaire,
            serviceId,
            true,
            serviceId
          );
          // below Code to remove level 1 duplicates
          try {
            let tempArr = [],
              combineArr = [];
            let duplicate = false;
            let combineInnerArr = [];
            let innerDuplicate = false;
            if (oOption.children && oOption.children.length > 0) {
              // console.log("oOption oOption", oOption.children)
              oOption.children.forEach((level) => {
                // console.log("oOption level", level)
                if (level.label.trim() === name.trim()) {
                  duplicate = true;
                  tempArr = [...tempArr, level.children];
                  // console.log("oOption tempArr",tempArr)
                } else {
                  return;
                }

                // below Code to remove level 2 duplicates
                try {
                  level.children &&
                    level.children.forEach((child) => {
                      let checkName = child.label;
                      let tempInnerArr = [];
                      // console.log("oOption inner level", child, checkName)
                      child.children &&
                        child.children.forEach((level2) => {
                          // console.log("oOption inner level2", level2)
                          if (
                            level2.label.trim() === checkName.trim() ||
                            child.children.length === 1
                          ) {
                            innerDuplicate = true;
                            tempInnerArr = [...tempInnerArr, level2.children];
                            // console.log("oOption tempInnerArr",tempInnerArr)
                          } else {
                            return;
                          }
                        });
                      if (innerDuplicate) {
                        combineInnerArr = [
                          ...child.children,
                          ...tempInnerArr[0],
                        ];
                        combineInnerArr.shift();
                        child.children = [...combineInnerArr];
                      }
                    });
                } catch (error) {
                  const errorObj = {
                    component: "Programdashboard",
                    method: "oFilters",
                    error: error,
                  };
                  logError(errorObj);
                }
                // removed level 2 duplicates
              });
              // console.log("oOption tempArr",tempArr,oOption.children, tempArr[0])
              if (duplicate) {
                combineArr = [...oOption.children, ...tempArr[0]];
                combineArr.shift();
                oOption.children = [...combineArr];
              }
            }

            aServ.push(oOption);
          } catch (error) {
            const errorObj = {
              component: "Programdashboard",
              method: "oServiceSum",
              error: error,
            };
            logError(errorObj);
          }
          // removed level 1 duplicates
        });

        setaServiceOptions(aServ);
      })
      .catch((e) => {
        setLoading(false);
      });
  }, [UUID, languageId]);

  const onChangeMethod = (newValue) => {
    setValue(newValue);
  };

  useEffect(() => {
    setLoading(true);
    let oRequest = {
        communityId: UUID,
        languageId: languageId,
        roleId: roleId,
        isDefaultFilters: true,
      },
      oFireBaseData = API.get(DBURL),
      newOFireBaseData = API.get(newDBURL);

    if (roleName === "DS-TB" || roleName === "MDR-TB") {
      oRequest.roleType = roleName;
    }
    loadData();
    if (globalFilters) {
      let {
          dateFilter,
          registrationInfoFilter,
          locationFilters,
          serviceFilters,
          nearmeFilters,
          caseStatusFilter,
        } = globalFilters,
        oTempFilters = {},
        sToDate = moment(dateFilter ? dateFilter.toDate : "", "YYYY-MM-DD")
          // .add(1, "days")
          .format("YYYY-MM-DD");

      let masterdataofselectedlang = allLangFilter.find(
        (ol, i) => ol?.languageId == languageId
      );

      let otherLanguages = allLangFilter.filter(
        (ol, i) => ol?.languageId !== languageId
      );

      if (dateFilter) {
        oTempFilters.dateFilter = {
          from: dateFilter.from + "T00:00:00",
          to: sToDate + "T23:59:59",
        };
      }
      if (registrationInfoFilter) {
        let formattedregisrationarr = filterRegWithDep(registrationInfoFilter);

        // console.log('registrationInfoFilter>>', registrationInfoFilter, formattedregisrationarr, otherLanguages)
        let regotherlang = [];
        formattedregisrationarr.forEach((regoption) => {
          let {
            toplevelparentid,
            leveloneQuestionId,
            option,
            optionIndex,
            questionId,
          } = regoption;

          otherLanguages.forEach((element) => {
            if (element !== null) {
              let { registrationQuestionsFilters } = element;

              let filteredglobalreg = (registrationQuestionsFilters || []).map(
                (e) => {
                  return e.questionList[0];
                }
              );

              let levelonequesobj = filteredglobalreg.find(
                (qtn) => qtn.questionId == toplevelparentid
              );
              if (levelonequesobj) {
                const checkdeplist = (depquesobj) => {
                  depquesobj.forEach((dep) => {
                    if (dep.subQuestionId == leveloneQuestionId) {
                      let optionsel = dep.optionMap[optionIndex];
                      regotherlang.push({
                        ...regoption,
                        option: optionsel,
                      });
                    } else if (
                      dep.dependentQuestionsList &&
                      dep.dependentQuestionsList.length
                    ) {
                      checkdeplist(dep.dependentQuestionsList);
                    }
                  });
                };

                if (
                  !levelonequesobj.subQuestionId &&
                  leveloneQuestionId == levelonequesobj.questionId
                ) {
                  let optionselp = levelonequesobj.optionMap[optionIndex];
                  regotherlang.push({
                    ...regoption,
                    option: optionselp,
                  });
                } else if (
                  questionId !== levelonequesobj.subQuestionId &&
                  levelonequesobj.dependentQuestionsList &&
                  levelonequesobj.dependentQuestionsList.length
                ) {
                  checkdeplist(levelonequesobj.dependentQuestionsList);
                }
              }
            }
          });
        });

        // console.log('regotherlang>>>11', regotherlang)

        let alllangregcombinearr = [
          ...formattedregisrationarr,
          ...regotherlang,
        ];
        oTempFilters.registrationInfoFilter = alllangregcombinearr;

        // console.log('registrationInfoFilter>>>3434', alllangregcombinearr)
      }

      if (locationFilters && locationFilters.length) {
        oTempFilters.locationFilters = computeLocationFilters(locationFilters);
      }

      if (serviceFilters) {
        let service1 = [...serviceFilters];
        // console.log('programoverviewmapfilter>>>serv11qq', service1, languageId, masterdataofselectedlang, allLangFilter)
        // return
        // oTempFilters.serviceFilters
        let formattedservicearr = filterServiceDataMap(serviceFilters);

        let selectedServiceArr = [...formattedservicearr];

        // console.log('programoverviewmapfilter>>>serv22qq', selectedServiceArr, allLangFilter)

        let serviceotherlang = [];
        selectedServiceArr.forEach((serv) => {
          let {
            leveloneQuestionId,
            levelzeroServiceid,
            option,
            optionIndex,
            parentid,
            questionId,
            serviceId,
          } = serv;
          otherLanguages.forEach((element) => {
            if (element !== null) {
              let { serviceFilters } = element;
              serviceFilters.forEach((ele) => {
                let { serviceQuestions } = ele;
                let servobjid = serviceQuestions.find(
                  (s) => s.serviceId == levelzeroServiceid
                );
                // let servid = servobjid.serviceId
                if (servobjid) {
                  serviceQuestions.forEach((sq) => {
                    let { questionnaire } = sq;
                    let levelonequesobj = questionnaire.find(
                      (qtn) => qtn.id == leveloneQuestionId
                    );
                    // let levelonequesid = levelonequesobj.id

                    if (levelonequesobj) {
                      const checkdeplist = (depquesobj) => {
                        depquesobj.forEach((dep) => {
                          if (dep.subQuestionId == questionId) {
                            let optionsel = dep.optionMap[optionIndex];

                            let duplicatefound = serviceotherlang.find(
                              (o) =>
                                o.option == option &&
                                o.leveloneQuestionId == leveloneQuestionId &&
                                o.levelzeroServiceid == levelzeroServiceid
                            );
                            if (!duplicatefound) {
                              serviceotherlang.push({
                                ...serv,
                                option: optionsel,
                              });
                            }
                          } else if (
                            dep.dependentQuestionsList &&
                            dep.dependentQuestionsList.length
                          ) {
                            checkdeplist(dep.dependentQuestionsList);
                          }
                        });
                      };
                      if (
                        questionId !== levelonequesobj.subQuestionId &&
                        levelonequesobj.dependentQuestionsList &&
                        levelonequesobj.dependentQuestionsList.length
                      ) {
                        checkdeplist(levelonequesobj.dependentQuestionsList);
                      }
                    }
                  });
                }
              });
            }
          });
        });

        // console.log('serviceotherlang>>>11qq', serviceotherlang)
        let alllangcombinearr = [...selectedServiceArr, ...serviceotherlang];
        // console.log('serviceotherlang>>>22qq', alllangcombinearr)

        let formattedArr = alllangcombinearr.map((o) => {
          return {
            option: o.option,
            questionId: o.leveloneQuestionId,
            serviceId: o.levelzeroServiceid,
          };
        });

        // console.log('serviceotherlang>>>33qq', formattedArr)
        oTempFilters.serviceFilters = formattedArr;
        // this.setState({
        //   loading: false,
        // });
        // return
      }

      // if (serviceFilters) {
      //   oTempFilters.serviceFilters = filterServiceData(serviceFilters);
      // }
      if (nearmeFilters && nearmeFilters.length) {
        oTempFilters.nearmeFilters = nearmeFilters.map((e) => e[0]);
      }
      if (caseStatusFilter && caseStatusFilter.length) {
        oTempFilters.caseStatusFilter = caseStatusFilter.map((e) => e[0]);
      }
      oRequest.globalFilters = oTempFilters;

      if (oRequest.hasOwnProperty("globalFilters")) {
        oRequest["isDefaultFilters"] = false;
      }
    }

    // return
    let oOverviewRequest = API.post(
      URL.getOverviewContentWithGlobalFilters,
      oRequest
    );
    Promise.all([oOverviewRequest])
      .then(([overviewInfo]) => {
        let oOverView = overviewInfo.data.data ? overviewInfo.data.data : {};
        /* counts */
        setTotalOnboarded(oOverView.numberOfApplicantAndGuestUsers);
        setTotalRegistered(oOverView.numberOfApplicants);
        setTotalReportedCases(oOverView.numberOfUsersWhoRaiseCase);
        settotalReportedCasesPercentage(
          (
            (oOverView.numberOfUsersWhoRaiseCase /
              oOverView.numberOfApplicantAndGuestUsers) *
            100
          ).toFixed(1)
        );
        setsurveyApplicantData(oOverView.responseList || []);
        setLoading(false);
      })

      .catch((e) => {
        console.log(e);
        setLoading(false);
      });

    Promise.all([oFireBaseData, newOFireBaseData])
      .then(([firebasedata, newOFireBaseDataRes]) => {
        let oData = firebasedata.data ? firebasedata.data : null,
          nUsersCount = oData ? Object.keys(oData).length : 0;
        setfirebaseData(oData);

        let activeMemberData = newOFireBaseDataRes.data
          ? newOFireBaseDataRes.data
          : null;
        // setactiveMembers(nUsersCount);
        setactiveMembers(
          activeMemberData &&
            activeMemberData.user_usage &&
            activeMemberData.user_usage.last30DaysActiveMembers
        );
      })
      .catch((e) => {
        console.log(e);
        // setLoading(false);
      });
  }, [UUID, languageId, DBURL, newDBURL, globalFilters]);

  useEffect(() => {
    if (firebaseData) {
      let oData = {},
        oSubModule = {};
      for (let i in firebaseData) {
        for (let j in firebaseData[i]) {
          oData[firebaseData[i][j].module] =
            (oData[firebaseData[i][j].module] || 0) + 1;

          if (firebaseData[i][j].submodule) {
            oSubModule[firebaseData[i][j].submodule] =
              (oSubModule[firebaseData[i][j].submodule] || 0) + 1;
          }
        }
      }
      sethitsData(oData);
      setsubmodulehitsData(oSubModule);
    }
  }, [firebaseData]);

  useEffect(() => {
    let oTrendRequest = {
      communityId: UUID,
      languageId: 1,
      givenDays: trendPeriod,
    };

    API.post(URL.trendGraphUrl, oTrendRequest).then(({ data }) => {
      let aTrendData = data.data || {};
      setTrendData(aTrendData);
      setTrendDataCurr(aTrendData);
    });

    let oConfigFilter = {
      communityId: UUID,
    };

    API.post(URL.getDashboardChartsData, oConfigFilter).then((res) => {
      setRegServiceData(res?.data?.data);
    });
  }, []);

  const getAllLangFilter = () => {
    var allLangFilter = [];
    var allLangServiceData = [];
    for (let i = 0; i < languageList.length; i++) {
      let oRequest = {
        communityId: UUID,
        languageId: languageList[i].languageId,
      };
      API.post(URL.getGlobalFiltersForCommunity, oRequest).then(({ data }) => {
        allLangFilter.push(data.data);
        // Code for adding all lang question to service
        let { serviceFilters, locationFilters, registrationQuestionsFilters } =
            data.data ? data.data : {},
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
            .filter((e) => e);

        let aServ = [];
        aServiceQs.forEach((e) => {
          let { name, serviceId, questionnaire } = e,
            oOption = {
              value: serviceId,
              label: name,
              children: [],
            };
          computeServiceDD(oOption.children, questionnaire, serviceId, true);
          aServ.push(oOption);
        });
        allLangServiceData = [...allLangServiceData, ...aServ];
        setAllLangServiceData(allLangServiceData);

        let aLocOptions = [];
        (locationFilters || []).forEach((e) => {
          computeLocationOptions(aLocOptions, e);
        });
        setaLocationOptions(aLocOptions);
      });
    }
    setAllLangFilter(allLangFilter);
  };

  const computeLocationOptions = (p_data, p_loc) => {
    if (Array.isArray(p_loc)) {
      p_loc.forEach((e) => {
        p_data.push({ value: e, label: e });
      });
    } else {
      for (let i in p_loc) {
        let oTemp = { value: i, label: i, children: [] };
        computeLocationOptions(oTemp.children, p_loc[i]);
        p_data.push(oTemp);
      }
    }
  };

  const computeServiceSummary = () => {
    let dstbService = [
      "Clinical assessment DSTB",
      "TB drugs DSTB",
      "Household contact screening DSTB",
      "Testing and investigations at the laboratory",
      "Transmission prevention DSTB",
      "Patient education/ counseling support  DSTB",
      "Behaviors and opportunities DSTB",
    ];

    if (serviceData.length) {
      let serviceListBasedonRole = [];
      if (roleName === "DS-TB") {
        serviceData.forEach((element) => {
          if (dstbService.indexOf(element.serviceName) !== -1) {
            serviceListBasedonRole.push(element);
          }
        });
      } else if (roleName === "MDR-TB") {
        serviceData.forEach((element) => {
          if (dstbService.indexOf(element.serviceName) === -1) {
            serviceListBasedonRole.push(element);
          }
        });
      } else {
        serviceData.forEach((element) => {
          serviceListBasedonRole.push(element);
        });
      }
      let oData = {},
        nTotal = 0,
        aLables = [],
        oColumns = [],
        aDrillDown = [],
        oDrilldowndata = {};
      serviceListBasedonRole.forEach(
        ({ count, serviceName, serviceId, serviceQuestionList }) => {
          oDrilldowndata[serviceName] = oDrilldowndata[serviceName] || [];
          let oDrill = { name: serviceName, id: serviceName, data: [] };
          (serviceQuestionList || []).forEach(
            ({ name, count, id, serviceDependentQuestionList }) => {
              if (
                serviceDependentQuestionList &&
                serviceDependentQuestionList.length > 0
              ) {
                aDrillDown.push({
                  id: serviceName,
                  name: t(serviceName),
                  data: (serviceDependentQuestionList || [])
                    .map((e) => {
                      return e.count ? [e.name, e.count] : [];
                    })
                    .filter((e) => e.length > 0),
                });
              }
            }
          );
          nTotal += count;
          oData[serviceName] = count;
          aLables.push(t(serviceName));
        }
      );

      for (let y in oData) {
        let nCount = parseInt(oData[y]),
          nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
        if (nPer != 0) {
          oColumns.push({
            name: t(y),
            count: nCount,
            y: nPer * 1,
            percent: nPer,
            drilldown: y,
            color: "#326D72",
            dataLabels: {
              color: "#ffffff",
              textOutline: "none",
            },
          });
        }
      }

      let oChartConf = drilldownConfig(
        t("People Reporting TB Challenges"),
        [{ name: t("Services"), data: oColumns }],
        aDrillDown
      );

      return oChartConf;
    }
    return null;
  };

  const toggleServiceChart = (p_isPercent) => {
    if (!hCHart.current) {
      return;
    }
    let aData = hCHart.current.chart.series[0].options.data,
      sName = hCHart.current.chart.series[0].options.name;
    if (sName !== t("Services")) {
      return;
    }
    if (p_isPercent) {
      aData = aData.map((e) => {
        return { ...e, y: e.percent * 1 };
      });
      hCHart.current.chart.update({
        tooltip: {
          formatter: function () {
            return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><b>%</b><br/>`;
          },
          shared: true,
        },
      });
      hCHart.current.chart.series[0].setData(aData);
    } else {
      aData = aData.map((e) => {
        return { ...e, y: e.count * 1 };
      });

      hCHart.current.chart.update({
        tooltip: {
          formatter: function () {
            return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><br/>`;
          },
          shared: true,
        },
      });
      hCHart.current.chart.series[0].setData(aData);
    }
  };

  const loadData = (p_data) => {
    setDataloading(true);
    if (p_data !== undefined) {
      setLoading(true);
    }
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
      roleId: roleId,
      isDefaultFilters: true,
    };

    if (globalFilters || p_data) {
      let {
          dateFilter,
          registrationInfoFilter,
          serviceFilters,
          nearmeFilters,
          caseStatusFilter,
          locationFilters,
        } = globalFilters || {},
        oTempFilters = {},
        sToDate = moment(dateFilter ? dateFilter.toDate : "", "YYYY-MM-DD")
          // .add(1, "days")
          .format("YYYY-MM-DD");
      if (p_data) {
        registrationInfoFilter = p_data;
      }
      let masterdataofselectedlang = allLangFilter.find(
        (ol, i) => ol?.languageId == languageId
      );

      let otherLanguages = allLangFilter.filter(
        (ol, i) => ol?.languageId !== languageId
      );

      if (dateFilter) {
        oTempFilters.dateFilter = {
          from: dateFilter.from + "T00:00:00",
          to: sToDate + "T23:59:59",
        };
      }
      if (registrationInfoFilter) {
        let formattedregisrationarr = filterRegWithDep(registrationInfoFilter);

        // console.log('registrationInfoFilter>>', registrationInfoFilter, formattedregisrationarr, otherLanguages)
        let regotherlang = [];
        formattedregisrationarr.forEach((regoption) => {
          let {
            toplevelparentid,
            leveloneQuestionId,
            option,
            optionIndex,
            questionId,
          } = regoption;

          otherLanguages.forEach((element) => {
            if (element !== null) {
              let { registrationQuestionsFilters } = element;

              let filteredglobalreg = (registrationQuestionsFilters || []).map(
                (e) => {
                  return e.questionList[0];
                }
              );

              let levelonequesobj = filteredglobalreg.find(
                (qtn) => qtn.questionId == toplevelparentid
              );
              if (levelonequesobj) {
                const checkdeplist = (depquesobj) => {
                  depquesobj.forEach((dep) => {
                    if (dep.subQuestionId == leveloneQuestionId) {
                      let optionsel = dep.optionMap[optionIndex];
                      regotherlang.push({
                        ...regoption,
                        option: optionsel,
                      });
                    } else if (
                      dep.dependentQuestionsList &&
                      dep.dependentQuestionsList.length
                    ) {
                      checkdeplist(dep.dependentQuestionsList);
                    }
                  });
                };

                if (
                  !levelonequesobj.subQuestionId &&
                  leveloneQuestionId == levelonequesobj.questionId
                ) {
                  let optionselp = levelonequesobj.optionMap[optionIndex];
                  regotherlang.push({
                    ...regoption,
                    option: optionselp,
                  });
                } else if (
                  questionId !== levelonequesobj.subQuestionId &&
                  levelonequesobj.dependentQuestionsList &&
                  levelonequesobj.dependentQuestionsList.length
                ) {
                  checkdeplist(levelonequesobj.dependentQuestionsList);
                }
              }
            }
          });
        });

        // console.log('regotherlang>>>11', regotherlang)

        let alllangregcombinearr = [
          ...formattedregisrationarr,
          ...regotherlang,
        ];
        oTempFilters.registrationInfoFilter = alllangregcombinearr;

        // console.log('registrationInfoFilter>>>3434', alllangregcombinearr)
      }
      if (serviceFilters) {
        let service1 = [...serviceFilters];
        // console.log('programoverviewmapfilter>>>serv11', service1, languageId, masterdataofselectedlang, allLangFilter)
        // return
        // oTempFilters.serviceFilters
        let formattedservicearr = filterServiceDataMap(serviceFilters);

        let selectedServiceArr = [...formattedservicearr];

        // console.log('programoverviewmapfilter>>>serv22', selectedServiceArr, allLangFilter)

        let serviceotherlang = [];
        selectedServiceArr.forEach((serv) => {
          let {
            leveloneQuestionId,
            levelzeroServiceid,
            option,
            optionIndex,
            parentid,
            questionId,
            serviceId,
          } = serv;
          otherLanguages.forEach((element) => {
            if (element !== null) {
              let { serviceFilters } = element;
              serviceFilters.forEach((ele) => {
                let { serviceQuestions } = ele;
                let servobjid = serviceQuestions.find(
                  (s) => s.serviceId == levelzeroServiceid
                );
                // let servid = servobjid.serviceId
                if (servobjid) {
                  serviceQuestions.forEach((sq) => {
                    let { questionnaire } = sq;
                    let levelonequesobj = questionnaire.find(
                      (qtn) => qtn.id == leveloneQuestionId
                    );
                    // let levelonequesid = levelonequesobj.id

                    if (levelonequesobj) {
                      const checkdeplist = (depquesobj) => {
                        depquesobj.forEach((dep) => {
                          if (dep.subQuestionId == questionId) {
                            let optionsel = dep.optionMap[optionIndex];

                            let duplicatefound = serviceotherlang.find(
                              (o) =>
                                o.option == option &&
                                o.leveloneQuestionId == leveloneQuestionId &&
                                o.levelzeroServiceid == levelzeroServiceid
                            );
                            if (!duplicatefound) {
                              serviceotherlang.push({
                                ...serv,
                                option: optionsel,
                              });
                            }
                          } else if (
                            dep.dependentQuestionsList &&
                            dep.dependentQuestionsList.length
                          ) {
                            checkdeplist(dep.dependentQuestionsList);
                          }
                        });
                      };
                      if (
                        questionId !== levelonequesobj.subQuestionId &&
                        levelonequesobj.dependentQuestionsList &&
                        levelonequesobj.dependentQuestionsList.length
                      ) {
                        checkdeplist(levelonequesobj.dependentQuestionsList);
                      }
                    }
                  });
                }
              });
            }
          });
        });

        // console.log('serviceotherlang>>>11', serviceotherlang)
        let alllangcombinearr = [...selectedServiceArr, ...serviceotherlang];
        // console.log('serviceotherlang>>>22', alllangcombinearr)

        let formattedArr = alllangcombinearr.map((o) => {
          return {
            option: o.option,
            questionId: o.leveloneQuestionId,
            serviceId: o.levelzeroServiceid,
          };
        });

        // console.log('serviceotherlang>>>33', formattedArr)
        oTempFilters.serviceFilters = formattedArr;
        // this.setState({
        //   loading: false,
        // });
        // return
      }
      // if (serviceFilters) {
      //   oTempFilters.serviceFilters = filterServiceData(serviceFilters);
      // }
      if (nearmeFilters && nearmeFilters.length) {
        oTempFilters.nearmeFilters = nearmeFilters.map((e) => e[0]);
      }
      if (caseStatusFilter && caseStatusFilter.length) {
        oTempFilters.caseStatusFilter = caseStatusFilter.map((e) => e[0]);
      }
      if (locationFilters && locationFilters.length) {
        oTempFilters.locationFilters = computeLocationFilters(locationFilters);
      }
      oRequest.globalFilters = oTempFilters;
      if (oRequest.hasOwnProperty("globalFilters")) {
        oRequest["isDefaultFilters"] = false;
      }
    }
    // console.log(oRequest, "getCasesInfoByUserRegistrationWithGlobalFilters");
    let ogetCasesInfoByUserRegistration = API.post(
      URL.getCasesInfoByUserRegistrationWithGlobalFilters,
      oRequest
    );
    ogetCasesInfoByUserRegistration.then(
      (ogetCasesInfoByUserRegistrationData) => {
        let CasesInfoByUserRegistrationData =
          ogetCasesInfoByUserRegistrationData.data.data &&
          ogetCasesInfoByUserRegistrationData.data.data.caseServiceDetailsList
            ? ogetCasesInfoByUserRegistrationData.data.data
                .caseServiceDetailsList
            : {};

        if (CasesInfoByUserRegistrationData) {
          setServiceData(CasesInfoByUserRegistrationData);
        }
        setDataloading(false);
        setLoading(false);
      }
    );
  };

  const toggleWidth = () => {
    if (isExpanded === "6") {
      setIsExpanded("12 mb-4");
    } else {
      setIsExpanded("12 mb-4");
    }
  };

  const toggleTabs = (type) => {
    setactiveTab(type);

    if (type === "adminmap") {
      setDashboardKey((prev) => prev + 1);
    } else {
      setFacilityKey((prev) => prev + 1);
    }
  };

  const customStyles = {
    option: (provided, state) => ({
      ...provided,
      zIndex: "99999",
    }),
  };

  const colourStyles = {
    option: (styles, { data, isDisabled, isFocused, isSelected }) => {
      return {
        ...styles,

        zIndex: "999",
      };
    },
  };

  const computeMonthlyTrendChart = () => {
    let aLine = [],
      aColors = [
        "#326D72",
        "#90ed7d",
        "#f7a35c",
        "#8085e9",
        "#f15c80",
        "#e4d354",
        "#2b908f",
        "#f45b5b",
        "#91e8e1",
      ];

    if (trendDataCurr.count) {
      let monthArray = Object.keys(trendDataCurr.count);
      monthArray.forEach((element) => {
        let val = element.split("_");
        let lngId = parseInt(val[1]);
        if (lngId === languageId && val[2] !== "") {
          let data = [];
          let arrayValue = trendDataCurr["count"][element][0];
          let months = Object.keys(arrayValue);
          months.forEach((element) => {
            data.push(arrayValue[element]);
          });
          aLine.push({
            name: val[2],
            data: data,
            y: data,
            color: aColors[aLine.length],
            // percent: ,
          });
        }
      });
      let oChartConf = lineConfig(
        aLine,
        [
          "Jan",
          "Feb",
          "Mar",
          "Apr",
          "May",
          "Jun",
          "Jul",
          "Aug",
          "Sep",
          "Oct",
          "Nov",
          "Dec",
        ],
        t("MONTHLY PEOPLE REPORTING TB CHALLENGES")
      );
      oChartConf.xAxis.visible = true;
      return oChartConf;
    }
  };

  const clearFIlter = () => {
    setlocationVal([]);
    toggleModal();
  };

  const LocationModal = () => {};

  const downloadPDF = () => {
    const date = moment(new Date()).format("MMMM YYYY");
    const input = document.getElementById("pdfSection");
    const divHeight = input.clientHeight;
    const divWidth = input.clientWidth;
    const ratio = divHeight / divWidth;

    html2canvas(input, { allowTaint: true, useCORS: true }).then(
      async (canvas) => {
        //const imgData = canvas.toDataURL("image/jpeg");
        const imgData = await htmlToImage.toJpeg(input, {
          backgroundColor: "#FFFFFF",
          quality: 3,
        });
        const pdfDOC = new jsPDF("1", "mm", "a0");
        const width = pdfDOC.internal.pageSize.getWidth();
        let height = pdfDOC.internal.pageSize.getHeight();
        height = ratio * width;

        pdfDOC.setLineWidth(0);
        pdfDOC.setDrawColor(0);
        pdfDOC.setFillColor(0, 128, 128);
        pdfDOC.rect(38, 5, 780, 25, "FD");
        pdfDOC.setFont("sans-serif", "oblique", "normal");
        pdfDOC.setFontSize(40);
        pdfDOC.setTextColor(255, 255, 255);
        pdfDOC.text(
          80,
          20,
          "Overview Report                                                                                                 |  " +
            date
        );
        pdfDOC.addImage(imgData, "JPEG", 15, 40, width - 20, height - 10);
        pdfDOC.save("overview.pdf");
      }
    );
  };

  const getValue = (p_val) => {
    let aFinal = [];
    p_val.forEach((arr) => {
      //let aVal = arr.map(({ value }) => value);
      aFinal.push(arr);
    });
    return aFinal;
  };

  const computeRegvsIssDayWise = () => {
    let xAxis = Object.keys(dayWiseData);
    let oCats = {
      NoOfOnboardedUsers: 0,
      NoOfApplicant: 0,
      app: 0,
      //bot: 0,
      facebook: 0,
      telegram: 0,
      whatsapp: 0,
    };

    let xaxis = xAxis;
    let aSeries = [],
      aColors = [
        "#326D72",
        "#90ed7d",
        "#f7a35c",
        "#8085e9",
        "#f15c80",
        "#e4d354",
        "#2b908f",
        "#f45b5b",
        "#91e8e1",
      ];

    for (let k in oCats) {
      let oTemp = {
        name: t(k),
        data: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
        color: aColors[aSeries.length],
      };
      let l = 0;
      for (let i in xaxis) {
        if (k == "NoOfOnboardedUsers") {
          oTemp.data[l] = dayWiseData[xaxis[i]][0].NoOfOnboardedUsers;
          l = l + 1;
        } else if (k == "NoOfApplicant") {
          oTemp.data[l] = dayWiseData[xaxis[i]][1].NoOfApplicant;
          l = l + 1;
        } else if (k == "app") {
          oTemp.data[l] = dayWiseData[xaxis[i]][2].app;
          l = l + 1;
        } else if (k == "facebook") {
          oTemp.data[l] = dayWiseData[xaxis[i]][2].facebook;
          l = l + 1;
        } else if (k == "telegram") {
          oTemp.data[l] = dayWiseData[xaxis[i]][2].telegram;
          l = l + 1;
        } else if (k == "whatsapp") {
          oTemp.data[l] = dayWiseData[xaxis[i]][2].whatsapp;
          l = l + 1;
        }
      }
      aSeries.push(oTemp);
    }
    let oChartConf = lineConfig(
      aSeries,
      xaxis,
      t("Day Wise Registration Vs Issue Reported")
    );
    return oChartConf;
  };

  const computeRegvsIss = () => {
    let checkCurrentYear;
    if (RegServiceData) {
      if (Object.keys(RegServiceData[0]).length > 0) {
        checkCurrentYear = Object.keys(
          RegServiceData[0]?.monthYearWiseregistrationvsregistration
        );
      } else {
        checkCurrentYear = [];
      }
    }

    let oCats = {
      Registration: 0,
      Reported: 0,
    };
    let xaxis = checkCurrentYear;
    let aSeries = [],
      aColors = [
        "#326D72",
        "#90ed7d",
        "#f7a35c",
        "#8085e9",
        "#f15c80",
        "#e4d354",
        "#2b908f",
        "#f45b5b",
        "#91e8e1",
      ];
    for (let k in oCats) {
      let oTemp = {
        name: t(k),
        data: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
        color: aColors[aSeries.length],
      };
      let l = 0;
      for (let i in xaxis) {
        if (
          k == "Registration" &&
          RegServiceData[0].monthYearWiseregistrationvsregistration
        ) {
          oTemp.data[l] =
            RegServiceData[0].monthYearWiseregistrationvsregistration[
              xaxis[i]
            ][0].registrationCount;
          l = l + 1;
        } else if (RegServiceData[0].monthYearWiseregistrationvsregistration) {
          oTemp.data[l] =
            RegServiceData[0].monthYearWiseregistrationvsregistration[
              xaxis[i]
            ][0].reportedCount;
          l = l + 1;
        }
      }
      aSeries.push(oTemp);
    }

    let oChartConf = lineConfig(
      aSeries,
      xaxis,
      t("Registration Vs Issue Reported")
    );
    return oChartConf;
  };

  const yearSelect = (y) => {
    setSelectedMonth(y);
  };

  const handleTabchange = (p_name, p_id) => {
    // setactiveTab(p_name);
    if (questionBank && !questionBank[p_id]) {
      loadQuestions(p_id);
    }
  };

  const computeNavLinks = () => {
    // console.log(listOfServices, "listOfServices");
    return listOfServices.map(({ name, id }) => {
      return (
        <NavItem key={id}>
          <NavLink
            onClick={() => handleTabchange(name, id)}
            className={`${activeTabBarrier === name ? "active" : ""}`}
          >
            {name == "Barriers to TB Health Services"
              ? t("CLM INDICATORS")
              : t(name)}
          </NavLink>
        </NavItem>
      );
    });
  };

  const computeTabPane = () => {
    return listOfServices.map(({ name, id }) => {
      return (
        <TabPane tabId={name} key={`tabpane-${id}`}>
          <Row>
            <Col>
              {activeTabBarrier === name && questionBank && questionBank[id] ? (
                <ComputServiceTab
                  questionData={questionBank[id]}
                  caselist={caselist.filter(
                    ({ serviceId }) => id === serviceId
                  )}
                  tabname={t(name)}
                />
              ) : null}
            </Col>
          </Row>
        </TabPane>
      );
    });
  };

  const renderDownloadPDFButton = () => {
    if (locationVal && locationVal.length) {
      if (
        locationVal.length &&
        locationVal[0] &&
        locationVal[1] &&
        locationVal[2]
      ) {
        return (
          <a
            href={reportPdfUrl("oneImpactmozambiquedistrict.pdf")}
            target="_blank"
            download
            className="btn btn-primary"
          >
            Click to download
          </a>
        );
      } else if (locationVal.length && locationVal[0] && locationVal[1]) {
        return (
          <a
            href={reportPdfUrl("oneImpactmozambiqueprovincial.pdf")}
            target="_blank"
            download
            className="btn btn-primary"
          >
            Click to download
          </a>
        );
      } else if (locationVal.length && locationVal[0] && locationVal[1]) {
        return (
          <a
            href={reportPdfUrl("oneImpactmozambiquenational.pdf")}
            target="_blank"
            download
            className="btn btn-primary"
          >
            Click to download
          </a>
        );
      }
    }

    return (
      <a
        href={reportPdfUrl("oneImpactmozambiquenational.pdf")}
        target="_blank"
        download
        className="btn btn-primary"
      >
        Click to download
      </a>
    );
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Modal
        isOpen={filterModal}
        toggle={toggleModal}
        size="lg"
        centered={false}
      >
        <ModalHeader toggle={toggleModal}>
          {t("Location Filter")}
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
            <Col md="4">
              <Nav tabs vertical>
                {TABS.map((e, index) => {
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
              <Row>
                <Col>
                  {aLocationOptions.length > 0 && (
                    <Cascader
                      style={{ width: "100%" }}
                      options={aLocationOptions}
                      onChange={(e, op) => {
                        // console.log('onchangeloc>>', e, op)
                        setlocationVal(e);
                      }}
                      // multiple
                      changeOnSelect
                      maxTagCount="responsive"
                      value={locationVal}
                      placeholder={t("Please Select")}
                      dropdownMenuColumnStyle={{
                        maxWidth: "250px",
                      }}
                      showSearch={{
                        filter,
                      }}
                      // displayRender={(label, selectedOptions) => console.log('disp>>', label, selectedOptions)}
                      onSearch={(value) => console.log(value)}
                    />
                  )}
                </Col>
              </Row>
            </Col>
          </Row>
        </ModalBody>
        <ModalFooter>
          <Button variant="danger" onClick={(e) => clearFIlter()}>
            {t("Clear Filter")}
          </Button>
          {/* {console.log('locationVal>>', locationVal)} */}
          {UUID === "74414f75fe4717e3ff858bbdfa0bb5fc" &&
            renderDownloadPDFButton()}

          {/* {UUID === "0341d6fe0c71de07c04f770d5f50de91" && (
            <a
              href={reportPdfUrl("mozambiquesnapshot.pdf")}
              target="_blank"
              download
              className="btn btn-primary"
            >
              Click to download
            </a>
          )} */}

          {/* <Button variant="primary" onClick={(e) => downloadPDF()}>
            {t("Download")}
          </Button> */}
        </ModalFooter>
      </Modal>
      <Row
        // className="text-right mt-2 mr-3"
        className="justify-content-md-end text-right mt-2 mr-3 "
      >
        {/* {(
          //UUID === "0341d6fe0c71de07c04f770d5f50de91" ||
          UUID === "74414f75fe4717e3ff858bbdfa0bb5fc"
        ) && (
          <Col lg="3">
            <Button variant="primary" onClick={(e) => toggleModal()}>
              {t("Download Location Snapshot")}
            </Button>
          </Col>
        )} */}
        <Col lg="2">
          <Button
            variant="primary"
            onClick={(e) => downloadPDF()}
            className="download-btn"
          >
            {t("Download")}
          </Button>
        </Col>
      </Row>
      <Container className="my-4" style={{ color: "black" }} id="pdfSection">
        <Row>
          <Col sm="12" md="3">
            <Indicator
              value={totalOnboarded}
              text="Total Onboarded"
              tooltip={t(
                "Total number of people who have downloaded the Application"
              )}
            />
          </Col>
          <Col sm="12" md="3">
            <Indicator
              value={totalRegistered}
              text="Total Registered"
              tooltip={t(
                "Total Number of People who have  filled in at least one of the registration fields"
              )}
            />
          </Col>
          <Col sm="12" md="3">
            <Indicator
              value={totalReportedCases}
              text="PEOPLE REPORTED BARRIERS"
              tooltip={t(
                "Total number of unique users who accessed the 'Get Involved' module and reported an issue or grievance"
              )}
            />
          </Col>
          <Col sm="12" md="3">
            <Indicator
              value={activeMembers}
              text="Active Members"
              tooltip={t(
                "Total number of unique users who are actively accessing different modules"
              )}
            />
          </Col>
        </Row>
        <Row>
          <Col
            className="overviewCharts mapAnimate program-dashbaord-map"
            sm={isExpanded}
          >
            <TabContent activeTab={activeTab} className="bg-transparent">
              {activeTab === "adminmap" && (
                <TabPane tabId="adminmap">
                  {isExpanded === "12 mb-4" ? (
                    <div className="mapFilterContainer">
                      <Nav
                        tabs
                        className="col-sm-4"
                        // style={{
                        //   width: "280px",
                        //   position: "absolute",
                        //   top: "35px",
                        //   left: "270px",
                        //   zIndex: "10",
                        // }}
                      >
                        <NavItem>
                          <NavLink
                            onClick={() => toggleTabs("adminmap")}
                            className={`${
                              activeTab === "adminmap" ? "active" : ""
                            }`}
                          >
                            {t("Administrative Map")}
                          </NavLink>
                        </NavItem>
                        <NavItem>
                          <NavLink
                            onClick={() => toggleTabs("facilitmap")}
                            className={`${
                              activeTab === "facilitmap" ? "active" : ""
                            }`}
                          >
                            {t("Facility Map")}
                          </NavLink>
                        </NavItem>
                      </Nav>
                      <div
                        className="col-sm-6"
                        // style={{
                        //   position: "absolute",
                        //   top: "35px",
                        //   right: "80px",
                        //   zIndex: "999",
                        // }}
                      >
                        {aServiceOptions.length > 0 && (
                          <TreeSelect
                            dropdownStyle={{ overflow: "auto" }}
                            style={{ width: "100%" }}
                            allowClear
                            placeholder={t("All")}
                            treeCheckable={true}
                            showCheckedStrategy={TreeSelect.SHOW_PARENT}
                            onChange={onChangeMethod}
                            value={value}
                            maxTagCount={20}
                            treeData={aServiceOptions}
                          ></TreeSelect>
                        )}
                      </div>
                    </div>
                  ) : (
                    ""
                  )}

                  <Card
                    className="text-white border-0 text-center bg-darkblue mb-0"
                    style={{ zIndex: 1 }}
                  >
                    <CardBody className="pb-0 p-2">
                      <div className="font-weight-bold text-uppercase text-warning text-truncate">
                        <Dashboardmap
                          key={dashboardKey}
                          markers={markerData}
                          serviceId={serviceId}
                          questionId={questionId}
                          updateKey={dashboardKey}
                          indicatorChange={indicatorChange}
                          toggleWidth={toggleWidth}
                          serviceOptions={serviceOptions}
                          allLangFilter={allLangFilter}
                        />
                      </div>
                    </CardBody>
                  </Card>
                </TabPane>
              )}
              {activeTab === "facilitmap" && (
                <TabPane tabId="facilitmap">
                  {isExpanded === "12 mb-4" || true ? (
                    <div className="mapFilterContainer">
                      {
                        <Nav
                          tabs
                          fill
                          className="col-sm-4"
                          // style={{
                          //   width: "280px",
                          //   position: "absolute",
                          //   top: "35px",
                          //   left: "270px",
                          //   zIndex: "10",
                          // }}
                        >
                          <NavItem>
                            <NavLink
                              onClick={() => toggleTabs("adminmap")}
                              className={`${
                                activeTab === "adminmap" ? "active" : ""
                              }`}
                            >
                              {t("Administrative Map")}
                            </NavLink>
                          </NavItem>
                          <NavItem>
                            <NavLink
                              onClick={() => toggleTabs("facilitmap")}
                              className={`${
                                activeTab === "facilitmap" ? "active" : ""
                              }`}
                            >
                              {t("Facility Map")}
                            </NavLink>
                          </NavItem>
                        </Nav>
                      }

                      <div
                        id="map-filter-treeselect"
                        className="col-sm-6"
                        // style={{
                        //   position: "absolute",
                        //   top: "35px",
                        //   right: "80px",
                        //   zIndex: "1",
                        // }}
                      >
                        {/* {console.log('aServiceOptions>>map:::', aServiceOptions, JSON.stringify(aServiceOptions))} */}
                        {aServiceOptions.length > 0 && (
                          <div className="map-filter-dropdown">
                            <TreeSelect
                              dropdownStyle={{
                                overflow: "auto",
                                // backgroundColor: "#ffffffc2"
                              }}
                              popupClassName="tree-dropdown-custom-css"
                              allowClear
                              placeholder={t("All")}
                              treeCheckable={true}
                              showCheckedStrategy={TreeSelect.SHOW_PARENT}
                              style={{ width: "100%" }}
                              onChange={onChangeMethod}
                              value={value}
                              maxTagCount={20}
                              treeData={aServiceOptions}
                            ></TreeSelect>
                          </div>
                        )}
                      </div>
                    </div>
                  ) : (
                    ""
                  )}
                  <Card
                    className="text-white border-0 text-center bg-darkblue mb-0"
                    style={{ zIndex: 1 }}
                  >
                    <CardBody className="pb-0 p-2">
                      <div className="loadingblackdiv">
                        <div className="loadingblackdivspinner"></div>
                      </div>

                      {((serviceId && questionId) || true) && (
                        <FacilityMap
                          key={facilityKey}
                          serviceId={serviceId}
                          questionId={questionId}
                          toggleWidth={toggleWidth}
                          serviceOptions={serviceOptions}
                          changeDetector={changeDetector}
                          allLangFilter={allLangFilter}
                          aServiceOptions={aServiceOptions}
                        />
                      )}
                    </CardBody>
                  </Card>
                </TabPane>
              )}
            </TabContent>
          </Col>
        </Row>
        <Row>
          <Col sm="12" md="12" className="overviewCharts">
            {caselist.length > 0 ? (
              <>
                <Nav tabs fill className="mb-3">
                  {computeNavLinks()}
                </Nav>
                <TabContent activeTab={activeTabBarrier}>
                  {computeTabPane()}
                </TabContent>
              </>
            ) : null}
          </Col>
        </Row>
        <Row className="mt-4 overviewCharts">
          {RegServiceData && RegServiceData.length != 0 && (
            <Col sm="12" md="6">
              <ChartComponent
                options={computeRegvsIss()}
                className="h-400"
                showBtns={false}
                hideDropdown={true}
              />
            </Col>
          )}
          <Col sm="12" md="6" className="overviewCharts">
            <DrilldownChartComponentwithRegistration
              options={computeServiceSummary()}
              className="h-400 overflow-hidden"
              refrs={hCHart}
              showBtns={true}
              toggleChartValues={toggleServiceChart}
              parentCallback={callback}
              showLoading={dataloading}
              // moduleTrendData={computeMonthlyTrendChart()}
              moduleTrendData={false}
              hideDropdown={true}
              tooltip={t(
                "Number of unique users who raised an issue in each of the category of the services as per  the profile of the users registered"
              )}
            />
          </Col>
        </Row>
        {/* Commenting charts for Day Wise Registration Vs Issue Reported */}
        {/* <Row>
          {dayWiseData && Object.keys(dayWiseData).length != 0 && (
            <Col sm="12" md="6">
              <ChartComponent
                options={computeRegvsIssDayWise()}
                className="h-400 overflow-hidden"
                showBtns={true}
                hideDropdown={true}
                yearList={months}
                yearSelect={yearSelect}
                SelectedMonth={SelectedMonth.label}
              />
            </Col>
          )}
        </Row> */}
      </Container>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang, globalFilters }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
    communityName: communityData,
    globalFilters: globalFilters,
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
    roleName: communityData.roleName ? communityData.roleName : "",
    roleId: communityData.roleId ? communityData.roleId : "",
  };
};

export default connect(mapStateToProps, null)(Programdashboard);
