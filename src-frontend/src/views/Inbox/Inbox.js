import React, { useState, useEffect } from "react";
import { connect, useDispatch, useSelector } from "react-redux";
import { ButtonGroup, Button, Container } from "react-bootstrap";
import Select, { StylesConfig } from "react-select";
import { Trans, useTranslation } from "react-i18next";
import {
  Row,
  Col,
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
} from "reactstrap";
import moment from "moment";
import Loader from "../../components/loaders/loader";
import API from "../../services";
import * as URL from "../../services/urls";
import Inboxtab from "./Inboxtab";
import { reloadPage, setFilterData } from "../../actions";
import FilterDropdown from "./FilterDropdown";
import Userchat from "./Userchat";
import { showAlert } from "../../components/core/errorhandling";
import { useLocation } from "react-router-dom";
import {
  computeLocationFilters,
  filterRegWithDep,
  filterServiceDataMap,
} from "./../../helper";
import GLobalFilter from "../../components/header/globalFIlter";
import { RoleManagementUtils } from "../User/Rolemanagement/RoleManagementUtils";
import { logError } from "../../helper/auth";
import swal from "sweetalert";
import InboxtabMobile from "./InboxtabMobile";

let firstLoad = true;
let selectedValueForDD = 50;

const Inbox = ({
  UUID,
  reloadPage,
  appState,
  languageId,
  componentId,
  globalFilters,
  roleName,
  roleId,
  levelBased,
  languageList,
  pageFilterFlag,
  enableEscalation,
}) => {
  const [t] = useTranslation();
  const location = useLocation();
  const [loading, setLoading] = useState(true);
  const [tabData, setTabdata] = useState(null);

  const [modal, setmodal] = useState(false);
  const [dropDownValue, setdropDownValue] = useState({
    value: "Filter Based On",
    label: t("Filter Based On"),
  });
  const [searchInput, setSearchInput] = useState();
  const [serviceTypes, setServiceTypes] = useState([]);
  const [selectedTypes, setSelectedTypes] = useState([]);
  const [currentCases, setCurrentCases] = useState(null);
  const [bShowServiceFilter, setbShowServiceFilter] = useState(false);

  const [locationData, setlocationData] = useState(null);
  const [locationLevelId, setlocationLevelId] = useState(4);
  const [showFilters, setshowFilters] = useState(false);

  const [countryOptions, setcountryOptions] = useState([]);
  const [country, setcountry] = useState(null);
  const [countryDD, setcountryDD] = useState(false);

  const [provinceOptions, setprovinceOptions] = useState([]);
  const [province, setprovince] = useState(null);
  const [provinceDD, setprovinceDD] = useState(false);

  const [districtOptions, setdistrictOptions] = useState([]);
  const [district, setdistrict] = useState(null);
  const [districtDD, setdistrictDD] = useState(false);

  const [facilityOptions, setfacilityOptions] = useState([]);
  const [facility, setfacility] = useState(null);
  const [facilityDD, setfacilityDD] = useState(false);

  const [tbNumberOptions, settbNumberOptions] = useState([]);
  const [tbNumber, settbNumber] = useState(null);
  const [tbNumberDD, settbNumberDD] = useState(false);
  const [chatModal, setchatModal] = useState(false);

  const [questionData, setquestionData] = useState([]);
  const [questionDropdwnOptions, setquestionDropdwnOptions] = useState([]);
  const [questionNumber, setquestionNumber] = useState([]);

  const [questionDataInfo, setquestionDataInfo] = useState([]);

  const [selectedType, setSelectedType] = useState({
    value: false,
    label: "Service",
  });
  const [selectedServiceDropValue, setSelectedServiceDropValue] = useState({
    value: "",
    label: t("Service Search"),
  });
  const [selectTypeOption, setselectTypeOption] = useState([
    { value: false, label: "Service" },
    { value: true, label: "Community Service" },
  ]);
  const [parameter, setParameter] = useState(null);
  const [activeServiceList, setActiveServiceList] = useState([]);
  const [getAllServices, setGetAllServices] = useState({});
  const [getAllServiceOptions, setGetAllServiceOptions] = useState([]);
  const [selectedSearchDropValue, setSelectedSearchDropValue] = useState({
    id: null,
    value: "",
    label: t("Search"),
  });
  const [caseCounts, setCaseCounts] = useState(null);

  const [allLangFilter, setAllLangFilter] = useState([]);
  const [filterModal, setfilterModal] = useState(false);
  const [filterAppliedFlag, setfilterAppliedFlag] = useState(false);
  const [dropDownFlag, setdropDownFlag] = useState(false);
  const [openFilterModal, setOpenFilterModal] = useState(false);
  const [isOpen, setIsOpen] = useState(false);
  const [roleWiseFilter, setRoleWiseFilter] = useState(undefined);

  const dispatch = useDispatch();
  const hideDrawer = useSelector((state) => state.hideInboxDrawer);

  const computeOptions = (p_optionMap, p_id, p_name, p_questionName) => {
    let i,
      aTemp = [];
    for (i in p_optionMap) {
      let oTemp = { text: i, label: p_optionMap[i], questionId: p_id };
      if (p_name && p_questionName) {
        oTemp.name = p_name;
        oTemp.questionName = p_questionName;
      }
      aTemp.push(oTemp);
    }
    return aTemp;
  };

  const toggleModal = () => {
    setfilterModal((prev) => !prev);
  };

  const filterApplied = (flag) => {
    // console.log(flag,"flag")
    setfilterAppliedFlag(flag);
  };

  useEffect(() => {
    // This API call requires only for ATM kenya
    if (UUID === "fee5c0c217af285485abb2e583cb806c") {
      let oRequest = {
        communityId: UUID,
        languageId,
      };
      API.post(URL.getServiceFilterQuestion, oRequest)
        .then(({ data }) => {
          setGetAllServices(data.data);
          const optionList = Object.keys(data?.data?.optionMap)?.map(
            (optionKey) => {
              return {
                label: data.data.optionMap[optionKey],
                value: optionKey,
              };
            }
          );
          setGetAllServiceOptions(optionList);
        })
        .catch((error) => {
          const errorObj = {
            component: "Inbox.js",
            method: "useEffect",
            error,
          };
          logError(errorObj);
        });
    }

    dispatch(setFilterData(null));
    return () => {
      dispatch(setFilterData(null));
    };
  }, []);

  useEffect(() => {
    let oConfigFilter = {
        communityId: UUID,
        componentId: componentId,
        languageId: languageId,
      },
      oServiceReq = {
        communityId: UUID,
        languageId: languageId,
      },
      oConfig = API.post(URL.getConfiguredPageDetails, oConfigFilter),
      oServiceByComId = API.post(URL.getServiceByCommunityId, oServiceReq),
      oDropDownFlag = API.post(URL.showDropdownFlag, oServiceReq);

    Promise.all([oConfig, oServiceByComId, oDropDownFlag])
      .then(([config, list, dropdown]) => {
        let oRequest = {
            communityId: UUID,
            languageId: languageId,
            contentId: 73,
          },
          oLocationFilterReq = {
            communityId: UUID,
            levelId: 4,
          },
          oLocationFilterAns = {
            communityId: UUID,
            languageId: languageId,
            contentId: 0,
          };
        /*  */
        setdropDownFlag(dropdown.data.data.showDropdownFlag);
        let { filterCriteria } = config.data.data ? config.data.data : {},
          { serviceIdList } = filterCriteria ? filterCriteria : {},
          { locationCriteria } = filterCriteria ? filterCriteria : {},
          { questionList } = filterCriteria ? filterCriteria : {},
          aServiceData = list.data.data ? list.data.data : [],
          aOptions = [],
          nLevelId =
            locationCriteria && locationCriteria[0]
              ? locationCriteria[0].levelId
              : 4;
        oLocationFilterReq.levelId = nLevelId;
        questionList = questionList ? questionList : [];
        setlocationLevelId(nLevelId);
        // setshowFilters(!!config.data.data);
        aServiceData.forEach(({ name, id }) => {
          if (Array.isArray(serviceIdList) && serviceIdList.length > 0) {
            if (serviceIdList.indexOf(id) > -1) {
              aOptions.push({
                value: name,
                label: name,
              });
            }
          } else {
            aOptions.push({
              value: name,
              label: name,
            });
          }
        });
        setSelectedTypes(Array.isArray(aOptions) ? aOptions : []);
        setServiceTypes(aOptions);
        /* setbShowServiceFilter(
          Array.isArray(serviceIdList) && serviceIdList.length > 0
        ); */
        /*  */
        // let oStaticCont = API.post(URL.registrationQuestionFilterList,oRequest),
        let oStaticCont = API.post(
            URL.getRegistrationQuestionsForDashboard,
            oRequest
          ),
          oLocationFilter = API.post(
            URL.getFilerByLocationForCommunityId,
            oLocationFilterReq
          ),
          oTextAnswer = API.post(
            URL.registrationQuestionFilterList,
            oLocationFilterAns
          );
        Promise.all([oStaticCont, oLocationFilter, oTextAnswer])
          .then(([{ data }, locations, answ]) => {
            let oData = data.data ? data.data : {},
              { formQuestionForFilterList } = oData,
              aLocation = locations.data ? locations.data.data || [] : [],
              oProvince = {};
            let drpdwnarray = [];
            let drpdwnarraydata = [];
            let answerdata = answ.data
              ? answ.data.data.formQuestionForFilterList
              : [];
            oData.map((data, index) => {
              data.questionList.map((data1, index1) => {
                questionList.map((i, v) => {
                  if (data1.questionId == i) {
                    drpdwnarray.push({
                      value: data1.questionId,
                      label: data1.question,
                    });
                    drpdwnarraydata.push(data1);
                  }
                });
              });
            });
            answerdata.filter((i, v) => {
              drpdwnarraydata.map((a, b) => {
                if (i.questionId == a.questionId && a.type == "text") {
                  return (a.optionMap = Object.assign({}, i.response)); // {0:"a", 1:"b", 2:"c"}
                }
              });
            });
            setquestionDropdwnOptions(drpdwnarray);
            setquestionData(drpdwnarraydata);
            if (formQuestionForFilterList) {
              formQuestionForFilterList.questionList[0].forEach((e) => {
                let {
                  questionId,
                  optionMap,
                  name,
                  questionName,
                  questionType,
                  response,
                } = e;
                if (questionType === "text") {
                  optionMap = {};
                  response.forEach((e, i) => {
                    optionMap[i] = e;
                  });
                }
                let oMap = computeOptions(
                  optionMap,
                  questionId,
                  name,
                  questionName
                );
                if (oMap.length > 0 && questionList.indexOf(questionId) > -1) {
                  if (name === "facility") {
                    oMap.unshift({
                      text: null,
                      label: "All Facilities",
                      questionId: questionId,
                    });
                    setfacilityOptions(oMap);
                  }
                  if (name === "tbnumber") {
                    oMap.unshift({
                      text: null,
                      label: "Select TB Number",
                      questionId: questionId,
                    });
                    settbNumberOptions(oMap);
                  }
                }
              });
            }
            aLocation.forEach((e) => {
              for (let p in e) {
                oProvince[p] = e[p];
              }
            });
            setlocationData(oProvince);
            let oPro = computeOptions(Object.keys(oProvince));
            if (nLevelId === 2) {
              setcountryOptions(oPro);
            } else {
              setprovinceOptions(oPro);
            }
          })
          .catch((e) => {
            console.log(e);
            setLoading(false);
          });
      })
      .catch((e) => {
        console.log(e);
        showAlert();
        setLoading(false);
      });
  }, [UUID]);

  useEffect(() => {
    if (!firstLoad) {
      loadInboxList(selectedType.value, levelBased ? "Escalated" : "Open");
    }
  }, [selectedType, dropDownFlag]);

  useEffect(() => {
    if (parameter) {
      if (selectedType.value === false) {
        //loadInboxList(false, parameter);
        if (dropDownValue.value === "Issue name") {
          loadInboxList(
            false,
            levelBased && parameter === null
              ? "Escalated"
              : !levelBased && parameter === null
              ? "Open"
              : parameter,
            0,
            selectedSearchDropValue.value,
            0,
            selectedSearchDropValue.serviceId
          );
        } else if (dropDownValue.value === "Issue ID") {
          loadInboxList(
            false,
            levelBased && parameter === null
              ? "Escalated"
              : !levelBased && parameter === null
              ? "Open"
              : parameter,
            parseInt(searchInput),
            "",
            0
          );
        } else {
          loadInboxList(
            false,
            levelBased && parameter === null
              ? "Escalated"
              : !levelBased && parameter === null
              ? "Open"
              : parameter,
            0,
            "",
            parseInt(searchInput)
          );
        }
      } else {
        // loadInboxList(true, parameter);
        if (dropDownValue.value === "Issue name") {
          loadInboxList(
            true,
            levelBased && parameter === null
              ? "Escalated"
              : !levelBased && parameter === null
              ? "Open"
              : parameter,
            0,
            selectedSearchDropValue.value,
            0,
            selectedSearchDropValue.serviceId
          );
        } else if (dropDownValue.value === "Issue ID") {
          loadInboxList(
            true,
            levelBased && parameter === null
              ? "Escalated"
              : !levelBased && parameter === null
              ? "Open"
              : parameter,
            parseInt(searchInput),
            "",
            0
          );
        } else {
          loadInboxList(
            true,
            levelBased && parameter === null
              ? "Escalated"
              : !levelBased && parameter === null
              ? "Open"
              : parameter,
            0,
            "",
            parseInt(searchInput)
          );
        }
      }
    }
  }, [parameter, roleWiseFilter]);

  useEffect(() => {
    if (appState) {
      loadInboxList(selectedType.value, levelBased ? "Escalated" : "Open");
    }
  }, [appState]);

  useEffect(() => {
    setprovince(null);
    if (country) {
      let sCountry = country.label,
        oProvince = computeOptions(Object.keys(locationData[sCountry]));
      setprovinceOptions(oProvince);
    }
  }, [country]);

  useEffect(() => {
    setdistrict(null);
    if (province) {
      let sProvince = province.label,
        sCountry = country ? country.label : "",
        nOptions =
          locationLevelId === 4
            ? locationData[sProvince]
            : locationData[sCountry][sProvince],
        oDist = computeOptions(nOptions);
      setdistrictOptions(oDist);
    }
  }, [province]);

  useEffect(() => {
    // console.log("globalFilters>>", globalFilters);
    loadInboxList(selectedType.value, levelBased ? "Escalated" : "Open");
  }, [
    facility,
    province,
    district,
    tbNumber,
    country,
    questionNumber,
    globalFilters,
  ]);

  useEffect(() => {
    getAllLangFilter();
  }, [UUID]);

  useEffect(() => {
    let oCurrent = {};
    let temp = { caseId: null };
    if (tabData) {
      (selectedTypes || []).forEach(({ value }) => {
        let oCases = tabData[value],
          j;
        for (j in oCases) {
          if (caseCounts[j] > 0) {
            if (!oCurrent[j]) {
              oCurrent[j] = [...oCases[j]];
            } else {
              oCurrent[j] = oCurrent[j].concat(oCases[j]);
            }
          }
        }
      });
      for (let k in oCurrent) {
        oCurrent[k] = oCurrent[k].sort((a, b) => b.caseId - a.caseId);
      }

      if (caseCounts !== null) {
        let obj = Object.keys(caseCounts);
        let currentObj = Object.keys(oCurrent);
        obj.forEach((element) => {
          if (caseCounts[element] > 0) {
            let tempArr = [];
            for (let index = 0; index < caseCounts[element]; index++) {
              tempArr.push(temp);
            }

            if (currentObj.length > 0) {
              currentObj.forEach((elm) => {
                if (elm !== element) {
                  oCurrent[element] = tempArr;
                }
              });
            } else {
              oCurrent[element] = tempArr;
            }
          }
        });
      }
      setCurrentCases(oCurrent);
    } else if (caseCounts) {
      // for (const k in caseCounts) {
      //   if(caseCounts[k]){
      //     oCurrent[k] = []
      //   }
      // }
      // setCurrentCases(oCurrent);
    }
  }, [selectedTypes, tabData, caseCounts]);

  useEffect(() => {
    if (UUID) {
      setLoading(true);
      let oRequest = {
        communityId: UUID,
        languageId: languageId,
        type: "dashboard",
      };
      API.post(URL.getServiceByCommunityId, oRequest)
        .then(({ data }) => {
          const activeListData = [];
          data.data &&
            data.data.forEach((activeList) => {
              if (activeList.isActive) {
                activeListData.push({
                  serviceId: activeList.id,
                  value: activeList.name,
                  label: t(activeList.name),
                });
              }
            });
          setActiveServiceList(activeListData);
          setLoading(false);
        })
        .catch((e) => {
          setLoading(false);
        });
    }
  }, [UUID, languageId]);

  useEffect(() => {
    if (isOpen && hideDrawer) {
      toggleDrawer();
    }
  }, [hideDrawer]);

  const getAllLangFilter = () => {
    var allLangFilter = [];
    for (let i = 0; i < languageList.length; i++) {
      let oRequest = {
        communityId: UUID,
        languageId: languageList[i].languageId,
      };
      API.post(URL.getGlobalFiltersForCommunity, oRequest).then(({ data }) => {
        allLangFilter.push(data.data);
      });
    }
    setAllLangFilter(allLangFilter);
  };

  const loadInboxList = (
    flag = false,
    caseStatus = "Open",
    caseId = 0,
    caseName = "",
    userId = 0,
    searchServiceId = null,
    serviceQuestionOption = ""
  ) => {
    setLoading(true);

    let requestOptions =
        caseStatus !== ""
          ? {
              communityId: UUID,
              selectedLanguage: languageId,
              communityService: flag,
              loadAllData: false,
              caseStatus: caseStatus,
              limitDataFlag: true,
              limitFrom: 0,
              limitTo: selectedValueForDD,
              caseStatusList: [
                "Open",
                "Validated",
                "Declined",
                "Resolved",
                "Confirmed",
                "NotConfirmed",
                "Unable to resolve",
                "Deactivate",
                "Suspected TB case",
                "Escalated",
              ],
              roleId: roleId,
              isDefaultFilters: true,
              caseIdStatusFlag: true,
            }
          : {
              communityId: UUID,
              roleId: roleId,
              caseStatus: caseStatus,
              selectedLanguage: languageId,
              communityService: flag,
              loadAllData: false,
              caseStatusList: [
                "Open",
                "Validated",
                "Declined",
                "Resolved",
                "Confirmed",
                "NotConfirmed",
                "Unable to resolve",
                "Deactivate",
                "Suspected TB case",
              ],
              roleId: roleId,
              isDefaultFilters: true,
              caseIdStatusFlag: true,
            },
      oLocationFilter = {},
      aFilterTypes = [];

    if (questionNumber) {
      var filtered = questionNumber.filter(function (el) {
        return el != null;
      });
      aFilterTypes = filtered;
    }
    if (aFilterTypes.length > 0) {
      requestOptions.filterList = aFilterTypes;
    }
    if (country) {
      oLocationFilter.country = [country.label];
    }
    if (province) {
      oLocationFilter.province = [province.label];
    }
    if (district) {
      oLocationFilter.district = [district.label];
    }
    if (province || district || country) {
      requestOptions.locationWiseFilterList = oLocationFilter;
    }

    if (globalFilters) {
      let {
          dateFilter,
          registrationInfoFilter,
          serviceFilters,
          nearmeFilters,
          locationFilters,
          caseStatusFilter,
          dataSourceFilter,
          assistedModelFlag,
        } = globalFilters,
        oTempFilters = {};
      if (dateFilter) {
        let sToDate = moment(dateFilter ? dateFilter.toDate : "", "YYYY-MM-DD")
          // .add(1, "days")
          .format("YYYY-MM-DD");
        oTempFilters.dateFilter = {
          from: dateFilter.from + "T00:00:00",
          to: sToDate + "T23:59:59",
        };
      }

      let masterdataofselectedlang = allLangFilter.find(
        (ol, i) => ol?.languageId == languageId
      );

      let otherLanguages = allLangFilter.filter(
        (ol, i) => ol?.languageId !== languageId
      );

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
      if (locationFilters && locationFilters.length) {
        oTempFilters.locationFilters = computeLocationFilters(locationFilters);
      }
      if (caseStatusFilter && caseStatusFilter.length) {
        oTempFilters.caseStatusFilter = caseStatusFilter.map((e) => e[0]);
      }

      if (dataSourceFilter) {
        oTempFilters.dataSourceFilter = dataSourceFilter;
      }

      if (assistedModelFlag != undefined) {
        oTempFilters.assistedModelFlag = assistedModelFlag;
      }

      requestOptions.globalFilters = oTempFilters;

      let registrationBasedFilterNewFormat =
        RoleManagementUtils.transformFilterData(
          requestOptions.globalFilters,
          false
        );
      requestOptions.globalFilters["userRegistrationFilterData"] = {
        userRegQuestionOptionData: registrationBasedFilterNewFormat,
      };
    }

    requestOptions.dashboardV2 = true;

    // This condition used only for ATM kenya
    if (serviceQuestionOption != "") {
      requestOptions.globalFilters = {
        ...requestOptions.globalFilters,
        commonQuestionFliter: {
          optionSelected: [serviceQuestionOption],
          questionIds: getAllServices.questionIds,
        },
      };
    }

    if (requestOptions.hasOwnProperty("globalFilters")) {
      requestOptions["isDefaultFilters"] = false;
    }

    let dstbService = [
      "Clinical assessment DSTB",
      "TB drugs DSTB",
      "Household contact screening DSTB",
      "Testing and investigations at the laboratory",
      "Transmission prevention DSTB",
      "Patient education/ counseling support  DSTB",
      "Behaviors and opportunities DSTB",
    ];
    if (roleWiseFilter) {
      requestOptions["roleFilterId"] = roleWiseFilter.value;
    }

    if (caseId != "") {
      // delete requestOptions.caseStatus;
      requestOptions["searchCaseId"] = caseId;
    } else if (caseName != "") {
      // delete requestOptions.caseStatus;
      requestOptions["searchCaseName"] = caseName;
    } else if (userId != "") {
      // delete requestOptions.caseStatus;
      requestOptions["searchUserId"] = userId;
    }
    if (searchServiceId) {
      requestOptions["searchServiceId"] = searchServiceId;
    }
    console.log("getCaseListForInboxWithGlobalFilters", requestOptions);
    API.post(URL.getCaseListForInboxWithGlobalFilters, requestOptions)
      .then(({ data }) => {
        let oServiceData = data.data.serviceCaseList;
        let caseCount = data.data.caseStatusCount;
        setCaseCounts(caseCount);
        let loaddata = false;
        if (caseCount && Object.keys(oServiceData).length == 0) {
          if (!caseCount[caseStatus]) {
            for (const ck in caseCount) {
              if (caseCount[ck] && !loaddata) {
                // caseStatus = ck
                loaddata = true;
                //loadInboxList(false, ck)
              }
            }
          }
        }
        if (Object.keys(oServiceData).length == 0) {
          setLoading(false);
          // return;
        }

        let serviceKeys = Object.keys(oServiceData);
        if (flag) {
          serviceKeys.forEach((element) => {
            if (selectedTypes.findIndex((x) => x.value == element) === -1) {
              selectedTypes.push({ value: element, label: element });
            }
          });
        }

        if (roleName === "DS-TB") {
          if (
            UUID === "04f3a1d75961dc94d6cf2a32744aacc9" &&
            oServiceData["Report a Success"]
          ) {
            delete oServiceData["Report a Success"];
          }

          let serviceList = {};
          serviceKeys.forEach((element) => {
            if (dstbService.indexOf(element) !== -1) {
              serviceList[element] = oServiceData[element];
            }
          });
          setTabdata(serviceList);
        } else if (roleName === "MDR-TB") {
          if (
            UUID === "04f3a1d75961dc94d6cf2a32744aacc9" &&
            oServiceData["Report a Success"]
          ) {
            delete oServiceData["Report a Success"];
          }
          let serviceList = {};
          serviceKeys.forEach((element) => {
            if (dstbService.indexOf(element) === -1) {
              serviceList[element] = oServiceData[element];
            }
          });
          setTabdata(serviceList);
        } else {
          if (
            UUID === "04f3a1d75961dc94d6cf2a32744aacc9" &&
            oServiceData["Report a Success"]
          ) {
            delete oServiceData["Report a Success"];
          }
          setTabdata(oServiceData);
        }
        setLoading(false);
        reloadPage(false);
      })
      .catch((error) => {
        setLoading(false);
        reloadPage(false);
      });
  };

  const handleChange = (e) => {
    e.preventDefault();
    setSearchInput(e.target.value.trim());
  };

  const submit = () => {
    try {
      if (dropDownValue.value === "Issue name") {
        loadInboxList(
          false,
          levelBased && parameter === null
            ? "Escalated"
            : !levelBased && parameter === null
            ? "Open"
            : parameter,
          0,
          selectedSearchDropValue.value,
          0,
          selectedSearchDropValue.serviceId
        );
      } else if (dropDownValue.value === "Issue ID") {
        loadInboxList(
          false,
          levelBased && parameter === null
            ? "Escalated"
            : !levelBased && parameter === null
            ? "Open"
            : parameter,
          parseInt(searchInput),
          "",
          0
        );
      } else if (dropDownValue.value === "User ID") {
        loadInboxList(
          false,
          levelBased && parameter === null
            ? "Escalated"
            : !levelBased && parameter === null
            ? "Open"
            : parameter,
          0,
          "",
          parseInt(searchInput)
        );
      } else {
        loadInboxList(
          false,
          levelBased && parameter === null
            ? "Escalated"
            : !levelBased && parameter === null
            ? "Open"
            : parameter,
          0,
          "",
          parseInt(searchInput),
          null,
          selectedServiceDropValue?.value
        );
      }
      setLoading(false);
    } catch (e) {
      const errorObj = {
        component: "Inbox",
        method: "submit",
        error: e,
      };
      logError(errorObj);
    }
  };

  const onClear = () => {
    setcountry(null);
    setprovince(null);
    setdistrict(null);
    setfacility(null);
    settbNumber(null);
    setquestionNumber([]);
  };
  const onClearDropDown = () => {
    setSelectedServiceDropValue({
      value: "",
      label: t("Service Search"),
    });
    setSearchInput("");
    setSelectedSearchDropValue({
      id: null,
      value: "",
      label: t("Search"),
    });
    loadInboxList(false, levelBased ? "Escalated" : "Open");
  };

  const handleResolutionProtocol = async () => {
    try {
      setLoading(true);

      const response = await API.post(URL.downloadResolutionProtocolExcel, {
        communityId: UUID,
      });
      const data = response.data;

      if (data && data.status === 404) {
        swal("Resolution Protocol file is not uploaded.", { icon: "warning" });
      } else if (data) {
        const sPath = data?.data?.path;
        const sFilename = sPath
          ? sPath.split("/resolutionprotocolexcel")[1]
          : "";
        if (sFilename) {
          const sFinalUrl = `${URL.baseUrl}/resolutionprotocolexcel${sFilename}`;
          window.open(sFinalUrl);
        }
      }
    } catch (e) {
      showAlert();
      console.log(e);
    } finally {
      setLoading(false);
    }
  };

  const toggleChatModal = () => {
    setchatModal((prev) => !prev);
  };

  const toggleFilterModal = () => {
    setOpenFilterModal((prev) => !prev);
  };

  const toggleDrawer = () => {
    setIsOpen((prevState) => !prevState);
  };

  const handleDrpChange = (data, key) => {
    let questionListArray = [];
    for (var item in data) {
      questionListArray.push({
        value: data[item],
        label: data[item],
      });
    }

    return questionListArray;
  };

  const questionDataInfofn = (e, p_key) => {
    questionDataInfo[p_key] = !questionDataInfo[p_key];
    setquestionDataInfo([...questionDataInfo]);
  };

  const questionInfofn = (e, p_key, data) => {
    let temparray = questionNumber.slice();
    if (temparray[p_key] == null || temparray[p_key] == undefined) {
      temparray[p_key] = {};
    }
    temparray[p_key].optionsshow = [e.value];
    if (data.type == "text") {
      temparray[p_key].responseOptions = [e.value];
    } else {
      Object.keys(data.optionMap).map((i, v) => {
        if (data.optionMap[i] == e.value) {
          temparray[p_key].options = [i];
        }
      });
    }

    temparray[p_key].questionId = data.questionId;
    temparray[p_key].name = data.name;
    temparray[p_key].questionName = data.question;

    setquestionNumber(temparray);
  };

  const setSelectTypeValue = (e) => {
    firstLoad = false;
    setSelectedType(e);
  };

  const updatedParameter = (e) => {
    setParameter(e);
  };

  const loadMoreData = (e) => {
    selectedValueForDD += 50;
    if (selectedType.value === false) {
      if (dropDownValue.value === "Issue name") {
        loadInboxList(
          false,
          levelBased && parameter === null
            ? "Escalated"
            : !levelBased && parameter === null
            ? "Open"
            : parameter,
          0,
          selectedSearchDropValue.value,
          0
        );
      } else if (dropDownValue.value === "Issue ID") {
        loadInboxList(
          false,
          levelBased && parameter === null
            ? "Escalated"
            : !levelBased && parameter === null
            ? "Open"
            : parameter,
          parseInt(searchInput),
          "",
          0
        );
      } else if (dropDownValue.value === "User ID") {
        loadInboxList(
          false,
          levelBased && parameter === null
            ? "Escalated"
            : !levelBased && parameter === null
            ? "Open"
            : parameter,
          0,
          "",
          parseInt(searchInput)
        );
      } else {
        loadInboxList(
          false,
          levelBased && parameter === null
            ? "Escalated"
            : !levelBased && parameter === null
            ? "Open"
            : parameter,
          0,
          "",
          parseInt(searchInput),
          null,
          selectedServiceDropValue?.value
        );
      }
      //loadInboxList(false, e);
    } else {
      // loadInboxList(true, e);
      if (dropDownValue.value === "Issue name") {
        loadInboxList(
          true,
          levelBased && parameter === null
            ? "Escalated"
            : !levelBased && parameter === null
            ? "Open"
            : parameter,
          0,
          selectedSearchDropValue.value,
          0
        );
      } else if (dropDownValue.value === "Issue ID") {
        loadInboxList(
          true,
          levelBased && parameter === null
            ? "Escalated"
            : !levelBased && parameter === null
            ? "Open"
            : parameter,
          parseInt(searchInput),
          "",
          0
        );
      } else if (dropDownValue.value === "User ID") {
        loadInboxList(
          true,
          levelBased && parameter === null
            ? "Escalated"
            : !levelBased && parameter === null
            ? "Open"
            : parameter,
          0,
          "",
          parseInt(searchInput)
        );
      } else {
        loadInboxList(
          true,
          levelBased && parameter === null
            ? "Escalated"
            : !levelBased && parameter === null
            ? "Open"
            : parameter,
          0,
          "",
          parseInt(searchInput),
          null,
          selectedServiceDropValue?.value
        );
      }
    }
  };

  const onDropDownClick = (ele) => {
    if (ele.value === "Issue name") {
      setSearchInput("");
      setSelectedServiceDropValue({
        value: "",
        label: t("Service Search"),
      });
    } else if (ele.value === "User ID" || ele.value === "Issue ID") {
      setSelectedServiceDropValue({
        value: "",
        label: t("Service Search"),
      });
      setSelectedSearchDropValue({
        id: null,
        value: "",
        label: t("Search"),
      });
    } else {
      setSearchInput("");
      setSelectedSearchDropValue({
        id: null,
        value: "",
        label: t("Search"),
      });
    }
    setdropDownValue(ele);
  };

  const customStyles = {
    control: (base, state) => ({
      ...base,
      background: "#ffffff",
    }),
    option: (base, state) => ({
      ...base,
      color: "#1e2022",
      backgroundColor: state.isSelected ? "rgba(189,197,209,.3)" : "white",
      padding: ".5rem 3rem .5rem .5rem",
      cursor: "pointer",
    }),
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid mt-3 inbox">
        {serviceTypes.length > 0 || facility || tbNumber ? (
          <>
            <Row className="mb-2">
              {/* <a type="button" href={IMGURL.resolutionProtocol} target="_blank" className="btn btn-primary text-white font-weight-bold">
                <Trans>Resolution Protocol</Trans>
              </a> */}
              <Col sm="6" className="inboxleftBtns showOnDashboard">
                <Button
                  className="inboxleftBtnChild"
                  variant="primary"
                  onClick={handleResolutionProtocol}
                >
                  <Trans>Resolution Protocol</Trans>
                </Button>

                {pageFilterFlag && (
                  <>
                    <Button
                      outline
                      color="light"
                      className={
                        filterAppliedFlag
                          ? "filterapplied ml-1 filterBtn inboxleftBtnChild"
                          : "ml-1 filterBtn inboxleftBtnChild"
                      }
                      onClick={(e) => toggleModal()}
                    >
                      <Trans>Advanced Filters</Trans>
                      <i className={`nav-icon fa fa-filter`}></i>
                    </Button>
                    {dropDownFlag && (
                      <Col className="ml-1 inboxleftBtnChild inboxServiceDropdown">
                        <Select
                          styles={customStyles}
                          className="react-select-container"
                          name="selectType"
                          placeholder={t("Select Type")}
                          value={selectedType}
                          onChange={(e) => setSelectTypeValue(e)}
                          options={selectTypeOption}
                        />
                      </Col>
                    )}
                    <GLobalFilter
                      setDateFilter={true}
                      filterApplied={filterApplied}
                      isOpen={filterModal}
                      toggleModal={toggleModal}
                    />
                  </>
                )}
              </Col>

              {/* ----------- Below code only display in Desktop view Start ----------------------  */}
              <Col sm="6" className="text-left hideOnTablet">
                <div className="d-flex justify-content-end">
                  <Select
                    name="Search"
                    className="issueRaiseDropdown"
                    value={dropDownValue}
                    onChange={(e) => onDropDownClick(e)}
                    // This is ATM kenya community ID so first option only display for that community
                    options={
                      UUID === "fee5c0c217af285485abb2e583cb806c" &&
                      getAllServices.questionTitle
                        ? [
                            {
                              value: "Issue name",
                              label: "Issue name",
                            },
                            { value: "Issue ID", label: "Issue ID" },
                            { value: "User ID", label: "User ID" },
                            {
                              value: getAllServices.questionTitle,
                              label: getAllServices.questionTitle,
                            },
                          ]
                        : [
                            { value: "Issue name", label: "Issue name" },
                            { value: "Issue ID", label: "Issue ID" },
                            { value: "User ID", label: "User ID" },
                          ]
                    }
                  />
                  {dropDownValue.value === "Issue name" ||
                  dropDownValue.value === "Filter Based On" ? (
                    <Select
                      name="Search"
                      className="issueRaiseDropdown"
                      placeholder={t("Search")}
                      value={selectedSearchDropValue}
                      onChange={(e) => setSelectedSearchDropValue(e)}
                      options={activeServiceList}
                    />
                  ) : dropDownValue.value === "Issue ID" ||
                    dropDownValue.value === "User ID" ? (
                    <input
                      className="ml-1 mx-2"
                      type="text"
                      placeholder="Search"
                      onChange={handleChange}
                      value={searchInput}
                    />
                  ) : (
                    <Select
                      name="Service"
                      className="issueRaiseDropdown"
                      placeholder={t("Search")}
                      value={selectedServiceDropValue}
                      onChange={(e) => setSelectedServiceDropValue(e)}
                      options={getAllServiceOptions}
                    />
                  )}

                  <Button
                    className="ml-1 inboxClearBtn"
                    variant="primary"
                    onClick={(e) => submit()}
                    id="submitHeight"
                  >
                    {t("Submit")}
                  </Button>

                  <Button
                    className="ml-1"
                    color="danger"
                    onClick={onClearDropDown}
                  >
                    {t("Clear")}
                  </Button>
                </div>
              </Col>

              {/* ----------- Below code only display in Desktop view End ----------------------  */}

              <Col sm="6" md="6" className="text-right mobileInboxFilters">
                <Button
                  className="inboxleftBtnChild inboxMobileButton "
                  variant="primary"
                  onClick={toggleDrawer}
                >
                  <Trans>Cases</Trans>
                </Button>
              </Col>

              <Col sm="6" md="6" className="text-right tabletInboxFilters">
                <div onClick={() => toggleFilterModal()}>
                  <i className={`nav-icon fa fa-filter`}></i>
                </div>
              </Col>

              {/* <Col sm="6" className="text-right mobileInboxFilters"></Col> */}

              {/* ----------- Below code only display in Mobile view Start ----------------------  */}

              <Modal fullscreen="lg" isOpen={openFilterModal} className="">
                <ModalBody>
                  <div className="inboxFilterModalHeader">
                    <Button
                      variant="primary"
                      onClick={() => setOpenFilterModal(false)}
                    >
                      <i className=" fa fa-window-close "></i>
                    </Button>
                  </div>
                  <Container>
                    <Col sm="12" md="12" className="text-right">
                      <div className="caseFilter">
                        <div className="caseFilterOptions">
                          <Select
                            name="Search"
                            className="issueRaiseDropdown"
                            value={dropDownValue}
                            onChange={(e) => onDropDownClick(e)}
                            // This is ATM kenya community ID so first option only display for that community
                            options={
                              UUID === "fee5c0c217af285485abb2e583cb806c" &&
                              getAllServices.questionTitle
                                ? [
                                    {
                                      value: "Issue name",
                                      label: "Issue name",
                                    },
                                    { value: "Issue ID", label: "Issue ID" },
                                    { value: "User ID", label: "User ID" },
                                    {
                                      value: getAllServices.questionTitle,
                                      label: getAllServices.questionTitle,
                                    },
                                  ]
                                : [
                                    {
                                      value: "Issue name",
                                      label: "Issue name",
                                    },
                                    { value: "Issue ID", label: "Issue ID" },
                                    { value: "User ID", label: "User ID" },
                                  ]
                            }
                          />
                          {dropDownValue.value === "Issue name" ||
                          dropDownValue.value === "Filter based on" ? (
                            <Select
                              name="Search"
                              className="issueRaiseDropdown"
                              placeholder={t("Search")}
                              value={selectedSearchDropValue}
                              onChange={(e) => setSelectedSearchDropValue(e)}
                              options={activeServiceList}
                            />
                          ) : dropDownValue.value === "Issue ID" ||
                            dropDownValue.value === "User ID" ? (
                            <div className="issueRaiseSearch">
                              <input
                                className="ml-1"
                                type="text"
                                placeholder="Search"
                                onChange={handleChange}
                                value={searchInput}
                              />
                            </div>
                          ) : (
                            <Select
                              name="Service"
                              className="issueRaiseDropdown"
                              placeholder={t("Search")}
                              value={selectedServiceDropValue}
                              onChange={(e) => setSelectedServiceDropValue(e)}
                              options={getAllServiceOptions}
                            />
                          )}
                        </div>
                        <div className="caseFilterButton">
                          <Button
                            className="ml-1"
                            color="danger"
                            onClick={() => {
                              onClearDropDown();
                              setOpenFilterModal(false);
                            }}
                          >
                            {t("Clear")}
                          </Button>

                          <Button
                            className="ml-1"
                            variant="primary"
                            onClick={(e) => {
                              submit();
                              setOpenFilterModal(false);
                            }}
                            id="submitHeight"
                          >
                            {t("Submit")}
                          </Button>
                        </div>
                      </div>
                    </Col>
                  </Container>
                </ModalBody>
              </Modal>
              {/* ----------- Below code only display in Mobile view End ----------------------  */}

              {/* {dropDownFlag && (
                <Col sm="6">
                  <Select
                    styles={customStyles}
                    className="react-select-container col-8"
                    name="selectType"
                    placeholder={t("Select Type")}
                    value={selectedType}
                    onChange={(e) => setSelectTypeValue(e)}
                    options={selectTypeOption}
                  />
                </Col>
              )} */}
              {/* <Col sm="6" className="text-right">
                <Button variant="primary" onClick={toggleChatModal}>
                  {t("User Chat")}
                </Button>
              </Col> */}
            </Row>
            <div className="row">
              {selectedTypes.length > 0 ? (
                <>
                  <div className="col-12">
                    {selectedTypes.length > 0 && currentCases && (
                      <Inboxtab
                        cases={caseCounts}
                        data={currentCases}
                        UUID={UUID}
                        notificationState={location.state}
                        updateData={updatedParameter}
                        loadMore={loadMoreData}
                        isOpen={isOpen}
                        drawerOpenFun={toggleDrawer}
                        setRoleWiseFilter={setRoleWiseFilter}
                        roleWiseFilter={roleWiseFilter}
                        enableEscalation={enableEscalation}
                        levelBased={levelBased}
                      />
                    )}
                  </div>

                  {/* <div className="col-12">
                    {selectedTypes.length > 0 && currentCases && (
                      <InboxtabMobile
                        cases={caseCounts}
                        data={currentCases}
                        UUID={UUID}
                        notificationState={location.state}
                        updateData={updatedParameter}
                        loadMore={loadMoreData}
                      />
                    )}
                  </div> */}
                </>
              ) : (
                <div className="col-12">
                  <div className="alert alert-warning text-center" role="alert">
                    {loading ? (
                      <Trans>Loading</Trans>
                    ) : (
                      <Trans>No cases raised!</Trans>
                    )}
                  </div>
                </div>
              )}
            </div>
          </>
        ) : (
          <div className="col-12">
            <div className="alert alert-warning text-center" role="alert">
              {loading ? (
                <Trans>Loading</Trans>
              ) : (
                <Trans>No cases raised!</Trans>
              )}
            </div>
          </div>
        )}
      </div>
      {chatModal && (
        <Userchat isOpen={chatModal} toggleModal={toggleChatModal} />
      )}
    </>
  );
};
const mapStateToProps = ({
  communityData,
  appState,
  selectedLang,
  globalFilters,
  pageFilterFlag,
}) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang ? selectedLang.languageId : 1,
    appState: appState,
    globalFilters: globalFilters,
    pageFilterFlag: pageFilterFlag,
    roleName: communityData.roleName ? communityData.roleName : "",
    roleId: communityData.roleId ? communityData.roleId : "",
    enableEscalation: communityData.enableEscalation
      ? communityData.enableEscalation
      : false,
    levelBased: communityData.levelBased ? communityData.levelBased : false,
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
  };
};

export default connect(mapStateToProps, { reloadPage })(Inbox);
