import React, { useEffect, useState, lazy, useCallback, useRef } from "react";
import { useInView } from "react-intersection-observer";
import Form from "react-bootstrap/Form";
import Button from "react-bootstrap/Button";
import OverlayTrigger from "react-bootstrap/OverlayTrigger";
import { showAlert, successAlert } from "../../components/core/errorhandling";
import Tooltip from "react-bootstrap/Tooltip";
import Modal from "react-bootstrap/Modal";
import API from "../../services";
import * as URL from "../../services/urls";
import Card from "react-bootstrap/Card";
import mapSound from "../../assets/sounds/aud1.mp3";
import moment from "moment";
import Select from "react-select";
import { connect, useDispatch, useSelector } from "react-redux";
import {
  setCheckAllChartLoaded,
  setDownlaodClmPdf,
  setFilterData,
  setResetDownloadFunction,
  setResetFilterFunction,
} from "../../actions";
import { CheckPicker, Checkbox } from "rsuite";
import "rsuite/dist/rsuite.min.css";
import {
  computeLocationFilters,
  filterRegWithDep,
  filterServiceDataMap,
} from "../../helper";
import { RoleManagementUtils } from "../User/Rolemanagement/RoleManagementUtils";
import { Trans, useTranslation } from "react-i18next";
import GlobalFIlter from "../../components/header/globalFIlter";
import { toPng } from "html-to-image";
import { logError } from "../../helper/auth";
import { DashboardOverviewPageUtils } from "./Utils/DashboardOverviewPageUtils";
import imgurl from "../../assets/images/imgurl";
import { wolrdMapSelection } from "../../services/CommunitySpecific";
import { uniqueKey } from "highcharts";

const Trendchart = lazy(() => import("./PdfComponents/Trendchart"));
const Drilldownchart = lazy(() => import("./PdfComponents/Drilldownchart"));
const AAQchart = lazy(() => import("./PdfComponents/AAQchart"));
const Programdashboardclone = lazy(() => import("./Programdashboardclone"));
const Demographics = lazy(() => import("./PdfComponents/Demographics"));
const PdfLoader = lazy(() => import("../../components/loaders/PdfLoader"));
const GenderGroup = lazy(() => import("./PdfComponents/GenderGroup"));
const AgeGroup = lazy(() => import("./PdfComponents/AgeGroup"));
const KeyPopulation = lazy(() => import("./PdfComponents/KeyPopulation"));
const DistrictReportingChallenge = lazy(() =>
  import("./PdfComponents/DistrictReportingChallenge")
);
const Treemap = lazy(() => import("./PdfComponents/Treemap"));

let localVar = {};

const footerStyles = {
  padding: "10px 2px",
  borderTop: "1px solid #e5e5e5",
};

const renderTooltip = (props) => (
  <Tooltip id="button-tooltip" {...props}>
    {props}
  </Tooltip>
);

const totalReports = (obj) => {
  return Object.values(obj).reduce((a, b) => a + b, 0);
};

const DownloadOverviewPageSecondcloneInt = ({
  UUID,
  languageId,
  globalFilters,
  roleId,
}) => {
  const mapRef = useRef(null);
  const [t] = useTranslation();
  const picker = React.useRef();
  const [allLangFilter, setAllLangFilter] = useState([]);
  const [loading, setLoading] = useState(true);
  const [value, setValue] = useState([]);
  const [allValue, setAllValue] = useState([]);
  const [masterCountryList, setmasterCountryList] = useState([]);
  const [selectedCountry, setselectedCountry] = useState({});
  const [globFlag, setGlobFlag] = useState(true);
  const [uniqueKey, setuniqueKey] = useState(0);
  const [masterProvinceList, setmasterProvinceList] = useState([]);
  const [datacountryaliasname, setdatacountryaliasname] = useState([]);
  const [selectedProvince, setselectedProvince] = useState({
    value: "Select",
    label: t("Please select province"),
    obj: "",
  });
  const [selectedProvinceMap, setselectedProvinceMap] = useState({
    value: "Select",
    label: t("Please select province"),
    obj: "",
  });
  const [masterDistrictList, setmasterDistrictList] = useState([]);
  const [selectedDistrict, setselectedDistrict] = useState({
    value: "Select",
    label: t("Please select district"),
    obj: "",
  });
  const [graphData, setgrpahData] = useState([]);
  const [fromDate, setfromDate] = useState("");
  const [mapfromDate, setMapFromDate] = useState("");
  const [isEnter, setIsEnter] = useState(false);
  const [toDate, settoDate] = useState("");
  const [maptoDate, setMapToDate] = useState("");
  const [showStartDate, setshowStartDate] = useState("");
  const [showEndDate, setshowEndDate] = useState("");
  const [lastSync, setLastSync] = useState("NA");
  const [showOverAllPercent, setshowOverAllPercent] = useState(0);
  const [showMonthyOverAllPercent, setshowMonthyOverAllPercent] = useState(0);
  const [fullscreen, setFullscreen] = useState(false);
  const [show, setShow] = useState(false);
  const [worldObject, setWorldObject] = useState(false);
  const isFirstRender = useRef(true);

  const customStyles = {
    control: (base) => ({
      ...base,
      background: "#ffffff",
    }),
    option: (base, state) => ({
      ...base,
      color: state.isSelected ? "#ffffff" : "#1e2022",
      backgroundColor: state.isSelected ? "#2684ff" : "#ffffff",
      padding: ".5rem 3rem .5rem .5rem",
      cursor: "pointer",
      "&:hover": {
        // Overwrittes the different states of border
        background: state.isFocused ? "#000000" : "",
        color: state.isFocused ? "#ffffff" : "",
      },
    }),
    menuList: (provided) => {
      return {
        ...provided,
        "& :first-child": {
          color: "#D8D8D8",
        },
      };
    },
  };

  const customStylesWorldOptn = {
    control: (base) => ({
      ...base,
      background: "#ffffff",
    }),
    option: (base, state) => ({
      ...base,
      color: state.isSelected ? "#ffffff" : "#1e2022",
      backgroundColor: state.isSelected ? "#2684ff" : "#ffffff",
      padding: ".5rem 3rem .5rem .5rem",
      cursor: "pointer",
      "&:hover": {
        // Overwrittes the different states of border
        background: state.isFocused ? "#000000" : "",
        color: state.isFocused ? "#ffffff" : "",
      },
    }),
    menuList: (provided, state) => {
      return {
        ...provided,
        "& :first-child": {
          color: state.isFocused ? "#ffffff" : "",
        },
      };
    },
  };

  function handleShow() {
    setFullscreen((prev) => !prev);
    setShow((prev) => !prev);
  }
  // usesatet for top 3 filter disaggreation filter
  const [masterIndicatorList, setMasterIndicatorList] = useState([]);
  // Variable for Toggle logic
  const [mapAud, setMapAud] = useState();
  const [trendAud, setTrendAud] = useState();
  const [isBannerImg, setIsBannerImg] = useState(false);
  const [isoCode, setIsoCode] = useState("");
  const [indicatorForMap, setIndicatorForMap] = useState("");
  const [demoObj, setDemoObj] = useState({});
  // useState For Audio Player
  const [isMapPlaying, setIsMapPlaying] = useState(false);
  const [isTrendPlaying, setIsTrendPlaying] = useState(false);
  const [partnerLogo, setPartnerLogo] = useState("");
  const [bannerImg, setBannerImg] = useState("");
  const [countryEmblem, setCountryEmblem] = useState("");
  const [reportLogo, setReportLogo] = useState("");
  const todaysDate = moment(new Date()).format("DD-MMM-YYYY");
  const [globalLevelAdvanceFilter, setGlobalLevelAdvanceFilter] = useState({});
  const [filterModal, setfilterModal] = useState(false);
  const [filterAppliedFlag, setfilterAppliedFlag] = useState(false);
  const [tbPeopleCount, setTbPeopleCount] = useState({});

  const dispatch = useDispatch();

  const { ref: myRef, inView: demoGraphicSection } = useInView({
    triggerOnce: true,
    threshold: 1,
    rootMargin: "50px 0px",
  });

  const { ref: districtRef, inView: districtSection } = useInView({
    triggerOnce: true,
    threshold: 1,
    rootMargin: "50px 0px",
  });

  const { ref: treepMapRef, inView: treeMapSection } = useInView({
    triggerOnce: true,
    threshold: 1,
    rootMargin: "50px 0px",
  });

  useEffect(() => {
    const oRequest = {
      communityId: UUID,
      isDefaultFilters: true,
    };

    let tbCount = DashboardOverviewPageUtils.getApiResponseInLocalStorage(
      URL.getTBPeopleCount
    )
      ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getTBPeopleCount
        )
      : API.post(URL.getTBPeopleCount, oRequest);

    Promise.all([tbCount])
      .then(([tbPeoplesCount]) => {
        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getTBPeopleCount
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getTBPeopleCount,
            tbPeoplesCount,
            oRequest
          );
        setTbPeopleCount(tbPeoplesCount.data.data);
      })
      .catch((e) => {
        const errorObj = {
          component: "Use Effect",
          method: "DownloadOverviewPageSecondcloneInt",
          error: e,
        };
        logError(errorObj);
      });

    const handleScroll = () => {
      setIsBannerImg(window.scrollY > 150);
    };
    window.addEventListener("scroll", handleScroll);
    return () => {
      dispatch(setFilterData(null));
      window.removeEventListener("scroll", handleScroll);
    };
  }, []);
  // useEffect(() => {
  //   if (mapAud && isMapPlaying == false) {
  //     setIsMapPlaying(false);
  //     // setIsTrendPlaying(true);
  //   }
  //   const timer = setTimeout(() => {
  //     setIsMapPlaying(false);
  //   }, 25812);
  //   return () => clearTimeout(timer);
  // }, [isMapPlaying]);

  // useEffect(() => {
  //   if (trendAud && isTrendPlaying == false) {
  //     setIsTrendPlaying(false);
  //     // setIsPlaying(true);
  //   }
  //   const timer = setTimeout(() => {
  //     setIsTrendPlaying(false);
  //   }, 28764);
  //   return () => clearTimeout(timer);
  // }, [isTrendPlaying]);

  useEffect(() => {
    let oRequest = {
        id: UUID,
        isDefaultFilters: true,
      },
      oCountryRequest = {
        communityId: UUID,
        levelId: 1,
        roleId: roleId,
        isDefaultFilters: true,
      },
      oMapIndicatorObjList = {
        communityId: UUID,
        isDefaultFilters: true,
      };

    let oComDetails = DashboardOverviewPageUtils.getApiResponseInLocalStorage(
        URL.getCommunityAndBranding
      )
        ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
            URL.getCommunityAndBranding
          )
        : API.post(URL.getCommunityAndBranding, oRequest),
      ogetMasterCountry =
        DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getMasterCountryByCommunityIDandLevelIdandIso
        )
          ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
              URL.getMasterCountryByCommunityIDandLevelIdandIso
            )
          : API.post(
              URL.getMasterCountryByCommunityIDandLevelIdandIso,
              oCountryRequest
            ),
      oMapIndicatorList =
        DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getIndicatorQuestionMapping
        )
          ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
              URL.getIndicatorQuestionMapping
            )
          : API.post(URL.getIndicatorQuestionMapping, oMapIndicatorObjList);

    Promise.all([ogetMasterCountry, oComDetails])
      .then(([MasterCountry, communityDetails /* , brandingDetails */]) => {
        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getCommunityAndBranding
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getCommunityAndBranding,
            communityDetails,
            oRequest
          );

        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getMasterCountryByCommunityIDandLevelIdandIso
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getMasterCountryByCommunityIDandLevelIdandIso,
            MasterCountry,
            oCountryRequest
          );

        let oData = communityDetails.data.data,
          { locationMappedCommunity, communityBranding } = oData;

        localVar = locationMappedCommunity;
        if (communityBranding) {
          let aBrandingDetails = communityBranding.brandingDetails;
          setPartnerLogo(aBrandingDetails[3] ? aBrandingDetails[3].icon : "");
          setBannerImg(aBrandingDetails[4] ? aBrandingDetails[4].icon : "");
          setCountryEmblem(aBrandingDetails[5] ? aBrandingDetails[5].icon : "");
          setReportLogo(aBrandingDetails[6] ? aBrandingDetails[6].icon : "");
          setLastSync(communityBranding.lastSync);
        }
        if (
          MasterCountry &&
          MasterCountry.data &&
          Array.isArray(MasterCountry.data.data)
        ) {
          setdatacountryaliasname(MasterCountry.data.data[0].countryaliasname);
          let tempList = [];
          MasterCountry.data.data.forEach((e) => {
            if (e.countryname !== "World") {
              tempList.push({
                value: e.countryid,
                label: e.countryname,
                obj: e,
              });
            } else if (UUID === wolrdMapSelection) {
              tempList.push({
                value: e.countryid,
                label: e.countryname,
                obj: e,
              });
            }
          });

          setmasterCountryList(tempList);
          setIsoCode(tempList[0].obj.countryisocode);
          setWorldObject(tempList[0]);
          setselectedCountry(tempList[0]);
          if (tempList[0] && tempList[0].label == "World") {
            setGlobFlag(true);
          } else {
            setGlobFlag(false);
          }
        }
      })
      .catch(() => {
        showAlert();
      });

    Promise.all([oMapIndicatorList])
      .then(([oMapIndicatorListRes]) => {
        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getIndicatorQuestionMapping
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getIndicatorQuestionMapping,
            oMapIndicatorListRes,
            oMapIndicatorObjList
          );
        let oMapIndicatorListResponse = oMapIndicatorListRes.data.data
          ? oMapIndicatorListRes.data.data
          : [];

        let indicatorArr = [];
        oMapIndicatorListResponse.indicatorQuestionLinking.indicatorQuestionMapping.forEach(
          (questionObj) => {
            indicatorArr = [
              ...indicatorArr,
              {
                label: t(questionObj.indicatorName),
                value: questionObj,
              },
            ];
          }
        );
        setAllValue([...indicatorArr.map((item) => item.value)]);
        setMasterIndicatorList([...indicatorArr]);
        // setLoading(false);
      })
      .catch((e) => {
        console.log(e);
      });

    // document
    //   .querySelector(".nationalpdfmaindiv")
    //   .addEventListener("wheel", myFunction);
  }, [UUID]);

  useEffect(() => {
    if (Object.keys(selectedCountry).length > 0) {
      setmasterDistrictList([]);
      setselectedProvince({
        value: "Select",
        label: t("Please select province"),
        obj: "",
      });

      let oRequest = {
        communityId: UUID,
        countryId: selectedCountry.value,
        levelId: 2,
        countryname: selectedCountry?.obj?.countryname,
        roleId: roleId,
        isDefaultFilters: true,
      };
      // ogetMasterProvince = API.post(
      //   URL.getMasterProvinceByCountryId,
      //   oRequest
      // );
      API.post(URL.getMasterProvinceByCommunityIDandLevelIdandIso, oRequest)
        .then((res) => {
          let tempList = [];
          if (res && res.data && Array.isArray(res.data.data)) {
            res.data.data.forEach((e) => {
              tempList.push({
                value: e.provinceid,
                label: t(e.provincename),
                obj: e,
              });
            });

            // //console.log("setmasterProvinceList", tempList)
          }
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getMasterProvinceByCommunityIDandLevelIdandIso,
            tempList,
            oRequest
          );
          setmasterProvinceList(tempList);
          if (tempList.length === 1) {
            setselectedProvince(tempList[0]);
          }
          // setLoading(false);
        })
        .catch(() => {
          // setLoading(false);
          // //console.log(e);
        });
    }
  }, [selectedCountry]);

  useEffect(() => {
    setselectedDistrict({
      value: "Select",
      label: t("Please select district"),
    });
    setmasterDistrictList([]);
    if (
      Object.keys(selectedCountry).length > 0 &&
      Object.keys(selectedProvince).length > 0 &&
      selectedProvince.value !== "Select" &&
      selectedDistrict.value == "Select"
    ) {
      // setselectedDistrict({ value: "Select", label: "Please select district" });
      let oRequest = {
        communityId: UUID,
        countryId: selectedCountry.obj.countryid,
        provinceId: selectedProvince.obj.provinceid,
        provincename: selectedProvince.obj.provincename,
        roleId: roleId,
        isDefaultFilters: true,
      };
      API.post(URL.getMasterDistrictCommunitywise, oRequest)
        .then((res) => {
          if (res && res.data && Array.isArray(res.data.data)) {
            let tempList = [];
            res.data.data.forEach((e) => {
              tempList.push({
                value: e.districtid,
                label: t(e.districtname),
                obj: e,
              });
            });
            setmasterDistrictList(tempList);
          }
          // setLoading(false);
        })
        .catch((e) => {
          // setLoading(false);
          console.log(e);
        });
    }
  }, [selectedProvince]);

  useEffect(() => {
    if (isFirstRender.current) {
      isFirstRender.current = false;
    } else {
      // This code will run after the second render
      if (globalFilters) {
        let {
          registrationInfoFilter,
          serviceFilters,
          nearmeFilters,
          locationFilters,
          caseStatusFilter,
          dataSourceFilter,
          assistedModelFlag,
          userCategoryModelFlag,
        } = globalFilters;
        let advancedFilterGlobalLevel = {};
        let oTempFilters = {};

        let otherLanguages = allLangFilter.filter(
          (ol) => ol?.languageId !== languageId
        );

        if (dataSourceFilter) {
          oTempFilters.dataSourceFilter = dataSourceFilter;
        }
        if (registrationInfoFilter) {
          let formattedregisrationarr = filterRegWithDep(
            registrationInfoFilter
          );
          let regotherlang = [];
          formattedregisrationarr.forEach((regoption) => {
            let {
              toplevelparentid,
              leveloneQuestionId,
              optionIndex,
              questionId,
            } = regoption;

            otherLanguages.forEach((element) => {
              if (element !== null) {
                let { registrationQuestionsFilters } = element;

                let filteredglobalreg = (
                  registrationQuestionsFilters || []
                ).map((e) => {
                  return e.questionList[0];
                });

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
          let alllangregcombinearr = [
            ...formattedregisrationarr,
            ...regotherlang,
          ];
          oTempFilters.registrationInfoFilter = alllangregcombinearr;
        }
        if (serviceFilters) {
          // oTempFilters.serviceFilters
          let formattedservicearr = filterServiceDataMap(serviceFilters);

          let selectedServiceArr = [...formattedservicearr];
          let serviceotherlang = [];
          selectedServiceArr.forEach((serv) => {
            let {
              leveloneQuestionId,
              levelzeroServiceid,
              option,
              optionIndex,
              questionId,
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

          let alllangcombinearr = [...selectedServiceArr, ...serviceotherlang];

          let formattedArr = alllangcombinearr.map((o) => {
            return {
              option: o.option,
              questionId: o.leveloneQuestionId,
              serviceId: o.levelzeroServiceid,
            };
          });
          oTempFilters.serviceFilters = formattedArr;
          // this.setState({
          //   loading: false,
          // });
          // return
        }
        if (nearmeFilters && nearmeFilters.length) {
          oTempFilters.nearmeFilters = nearmeFilters.map((e) => e[0]);
        }
        if (locationFilters && locationFilters.length) {
          oTempFilters.locationFilters =
            computeLocationFilters(locationFilters);
        }
        if (caseStatusFilter && caseStatusFilter.length) {
          oTempFilters.caseStatusFilter = caseStatusFilter.map((e) => e[0]);
        }

        if (assistedModelFlag != undefined) {
          oTempFilters.assistedModelFlag = assistedModelFlag;
        }
        if (userCategoryModelFlag != undefined) {
          oTempFilters.isIndexUser = userCategoryModelFlag;
        }

        advancedFilterGlobalLevel = oTempFilters;

        if (Object.keys(advancedFilterGlobalLevel).length > 0) {
          let registrationBasedFilterNewFormat =
            RoleManagementUtils.transformFilterData(
              advancedFilterGlobalLevel,
              false
            );
          advancedFilterGlobalLevel["userRegistrationFilterData"] = {
            userRegQuestionOptionData: registrationBasedFilterNewFormat,
          };
          setGlobalLevelAdvanceFilter({
            ...advancedFilterGlobalLevel,
          });
        } else {
          setGlobalLevelAdvanceFilter({});
        }
      }
    }
    // DashboardOverviewPageUtils.removeCachedKeyFromLocalStorage()
  }, [globalFilters]);

  useEffect(() => {
    if (
      Object.keys(globalLevelAdvanceFilter).length > 0 ||
      selectedProvince.value != "Select" ||
      selectedDistrict.value != "Select" ||
      fromDate ||
      toDate
    ) {
      applyFilter();
      // DashboardOverviewPageUtils.removeCachedKeyFromLocalStorage()
    } else {
      defaultApplyFilter(selectedCountry);
    }
    // applyFilter()
  }, [globalLevelAdvanceFilter]);

  useEffect(() => {
    if (Object.keys(graphData).length > 0) {
      setshowOverAllPercent(
        (totalReports(graphData.overviewStats.totalCaseResolvedIndicatorWise) /
          totalReports(graphData.overviewStats.totalCaseRaisedIndicatorWise)) *
          100 >
          0
          ? (totalReports(
              graphData.overviewStats.totalCaseResolvedIndicatorWise
            ) /
              totalReports(
                graphData.overviewStats.totalCaseRaisedIndicatorWise
              )) *
              100
          : //.toFixed(2)
            (totalReports(
              graphData.overviewStats.totalCaseResolvedIndicatorWise
            ) /
              totalReports(
                graphData.overviewStats.totalCaseRaisedIndicatorWise
              )) *
              100
      );

      setshowMonthyOverAllPercent(
        (graphData.overviewStatsForCurrentMonth.totalCaseResolved /
          graphData.overviewStatsForCurrentMonth.totalCaseRaised) *
          100 >
          0
          ? (graphData.overviewStatsForCurrentMonth.totalCaseResolved /
              graphData.overviewStatsForCurrentMonth.totalCaseRaised) *
              100
          : //.toFixed(2)
            (graphData.overviewStatsForCurrentMonth.totalCaseResolved /
              graphData.overviewStatsForCurrentMonth.totalCaseRaised) *
              100
      );

      if (toDate != "") {
        setshowStartDate(moment(fromDate).format("DD-MMM-YYYY"));
        setshowEndDate(moment(toDate).format("DD-MMM-YYYY"));
      }
    }
  }, [graphData, fromDate, toDate]);

  useEffect(() => {
    if (treeMapSection) {
      dispatch(setCheckAllChartLoaded(treeMapSection));
    }
  }, [treeMapSection]);

  const applyFilter = () => {
    DashboardOverviewPageUtils.removeCachedKeyFromLocalStorage();
    let allData;
    let cummulativePayload;

    let startOfMonth = moment(fromDate).format("YYYY-MM-DD");

    let endOfMonth = moment(toDate).format("YYYY-MM-DD");

    setselectedProvinceMap(
      selectedProvince !== "Select" ? selectedProvince : ""
    );
    setMapFromDate(fromDate);
    setMapToDate(toDate);

    if (selectedCountry) {
      setIsoCode(selectedCountry?.obj?.countryisocode);
      setuniqueKey(selectedCountry.value);
      if (selectedCountry.label == "World") {
        setGlobFlag(true);
      } else {
        setGlobFlag(false);
      }
    }

    allData = {
      communityId: UUID,
      languageId: languageId, //languageId,
      locationFilters: {
        province:
          selectedProvince.value !== "Select"
            ? selectedProvince.obj.provincealiasname
            : null,
        district:
          selectedDistrict.value !== "Select"
            ? selectedDistrict.obj.districtaliasname
            : null,
      },
      dateFilter:
        fromDate !== "" && toDate !== ""
          ? { from: startOfMonth + "T00:00:00", to: endOfMonth + "T23:59:59" }
          : null,
      roleId: roleId,
      isDefaultFilters: false,
      ...globalLevelAdvanceFilter,
    };

    if (
      UUID !== "f4399405dc48e9bf94bd06b3f06bbe2f" &&
      selectedCountry.value !== "Select"
    ) {
      allData.locationFilters.country = selectedProvince.obj.provincealiasname
        ? selectedCountry.obj.countryaliasname
        : null;
    } else {
      allData.locationFilters.country = selectedCountry.obj.countryaliasname
        ? selectedCountry.obj.countryaliasname
        : null;
    }
    cummulativePayload = {
      communityId: UUID,
      languageId: languageId, //languageId,
      locationFilters: {
        province:
          selectedProvince.value !== "Select"
            ? selectedProvince.obj.provincealiasname
            : null,
        district:
          selectedDistrict.value !== "Select"
            ? selectedDistrict.obj.districtaliasname
            : null,
      },
      dateFilter:
        fromDate !== "" && toDate !== ""
          ? { from: startOfMonth + "T00:00:00", to: endOfMonth + "T00:00:00" }
          : null,
      roleId: roleId,
      isDefaultFilters: false,
      ...globalLevelAdvanceFilter,
    };

    if (
      UUID !== "f4399405dc48e9bf94bd06b3f06bbe2f" &&
      selectedCountry.value !== "Select"
    ) {
      cummulativePayload.locationFilters.country = selectedProvince.obj
        .provincealiasname
        ? selectedCountry.obj.countryaliasname
        : null;
    } else {
      cummulativePayload.locationFilters.country =
        selectedCountry.obj.countryaliasname &&
        !selectedCountry.obj.countryaliasname.includes("World")
          ? selectedCountry.obj.countryaliasname
          : null;
    }

    if (Object.keys(allData).length > 0) {
      let oReqCountryData =
        DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getCumulativeAndMonthWise
        )
          ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
              URL.getCumulativeAndMonthWise
            )
          : API.post(URL.getCumulativeAndMonthWise, cummulativePayload);
      // take here
      setLoading(true);
      setDemoObj(allData);
      Promise.all([oReqCountryData]).then(([oCountryDataRes]) => {
        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getCumulativeAndMonthWise
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getCumulativeAndMonthWise,
            oCountryDataRes,
            cummulativePayload
          );

        let countryResponse =
          oCountryDataRes && oCountryDataRes.data.data
            ? oCountryDataRes.data.data.getPDFDataByCommunityIdData
              ? oCountryDataRes.data.data.getPDFDataByCommunityIdData
              : oCountryDataRes.data.data
            : [];

        if (Object.keys(countryResponse).length > 0) {
          setgrpahData(countryResponse);
          // setLoading(false);
        }
        setLoading(false);
      });
    }
  };

  const defaultApplyFilter = () => {
    let allData;
    let cummulativePayload;

    allData = {
      communityId: UUID,
      languageId: languageId, //languageId,
      locationFilters: {},
      roleId: roleId,
      isDefaultFilters: true,
    };

    cummulativePayload = {
      communityId: UUID,
      languageId: languageId, //languageId,
      locationFilters: {},
      roleId: roleId,
      isDefaultFilters: true,
    };

    setselectedProvinceMap({
      value: "Select",
      label: t("Please select province"),
      obj: "",
    });

    setMapFromDate("");
    setMapToDate("");

    if (Object.keys(allData).length > 0) {
      let oReqCountryData =
        DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getCumulativeAndMonthWise
        )
          ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
              URL.getCumulativeAndMonthWise
            )
          : API.post(URL.getCumulativeAndMonthWise, cummulativePayload);
      // take here
      setLoading(true);
      setDemoObj(allData);
      Promise.all([oReqCountryData]).then(([oCountryDataRes]) => {
        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getCumulativeAndMonthWise
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getCumulativeAndMonthWise,
            oCountryDataRes,
            cummulativePayload
          );
        let countryResponse =
          oCountryDataRes && oCountryDataRes?.data?.data
            ? oCountryDataRes?.data?.data?.getPDFDataByCommunityIdData
              ? oCountryDataRes?.data?.data?.getPDFDataByCommunityIdData
              : oCountryDataRes?.data?.data
            : [];

        if (Object.keys(countryResponse).length > 0) {
          setgrpahData(countryResponse);
          // setLoading(false);
        }
        setLoading(false);
      });
    }
  };

  let dateRange = (startDate, endDate) => {
    if (endDate != "") {
      let d1, d2, range;
      d1 = moment(startDate).format("DD.MM.YYYY");
      d2 = moment(endDate).format("DD.MM.YYYY");
      var startDate = moment(d1, "DD.MM.YYYY");
      var endDate = moment(d2, "DD.MM.YYYY");

      range = endDate.diff(startDate, "days");
      return range;
    } else {
      const startOfMonth = moment(new Date())
        .startOf("month")
        .format("DD.MM.YYYY");

      let l1 = moment(startOfMonth, "DD.MM.YYYY");

      let endodMonth = moment(new Date()).format("DD.MM.YYYY");

      let l2 = moment(endodMonth, "DD.MM.YYYY");
      let initialRange = l2.diff(l1, "days");
      return initialRange;
    }
  };

  const resetFilter = () => {
    // callFunctionAfterRender()
    if (fromDate !== "" || toDate !== "") {
      setfromDate("");
      settoDate("");
    }

    if (indicatorForMap.indicatorName !== "") {
      setIndicatorForMap("");
    }
    dispatch(setFilterData(null));
    // setResetFilterFunction(true);
    dispatch(setResetDownloadFunction(true));

    // dispatch(setFilterData({
    //   registrationInfoFilter: null,
    //   nearmeFilters: null,
    //   caseStatusFilter: null,
    //   filterApplied: false,
    // }));

    if (selectedProvince.value !== "Select") {
      setselectedProvince({
        value: "Select",
        label: t("Please select province"),
        obj: "",
      });
    }

    if (UUID == wolrdMapSelection) {
      setselectedCountry(worldObject);
      setIsoCode(worldObject.obj.countryisocode);
      setGlobFlag(true);
      setdatacountryaliasname([]);
    }

    defaultApplyFilter(selectedCountry);
  };

  const handleMapAudio = () => {
    if (mapAud && mapAud.currentTime > 0 && !mapAud.ended && !mapAud.paused) {
      mapAud.pause();
      setIsMapPlaying(!isMapPlaying);
      // setIsTrendPlaying(false);
    } else if (
      trendAud &&
      trendAud.currentTime > 0 &&
      !trendAud.ended &&
      !trendAud.paused
    ) {
      trendAud.pause();
      setIsTrendPlaying(!isTrendPlaying);
      let audio = new Audio(mapSound);
      setMapAud(audio);
      audio.play();
      setIsMapPlaying(!isMapPlaying);
      // setIsMapPlaying(false);
    } else {
      let audio = new Audio(mapSound);
      setMapAud(audio);
      audio.play();
      setIsMapPlaying(!isMapPlaying);
    }
  };

  const cummulativeNumbers = (objOne, objTwo) => {
    const currentDate = Object.values(objOne).reduce((a, b) => a + b, 0);
    const backDatedDate = Object.values(objTwo).reduce((a, b) => a + b, 0);
    if (currentDate == 0 || backDatedDate == 0) {
      return 0;
    } else {
      let percent = ((currentDate - backDatedDate) / backDatedDate) * 100;

      return Math.round(percent) < -100 ? -100 : Math.round(percent);
    }
  };

  const totalPeopleCommulative = (objOne, objTwo) => {
    const currentDate = objOne;
    const backDatedDate = objTwo;

    if (currentDate == 0 || backDatedDate == 0) {
      return 0;
    } else {
      let percent = ((currentDate - backDatedDate) / backDatedDate) * 100;

      return Math.round(percent) > 100 ? 100 : Math.round(percent);
    }
  };

  const handleChange = (value) => {
    setValue(value);
    setIndicatorForMap(value);
  };

  const handleCheckAll = (value, checked) => {
    setValue(checked ? allValue : []);
    setIndicatorForMap(allValue);
  };

  const toggleModal = useCallback(() => {
    setfilterModal((prev) => !prev);
  }, []);

  const filterApplied = useCallback((flag) => {
    setfilterAppliedFlag(flag);
  }, []);

  const htmlToImageConvert = () => {
    toPng(mapRef.current, { cacheBust: false })
      .then((dataUrl) => {
        const link = document.createElement("a");
        link.download = "Map.png";
        link.href = dataUrl;
        link.click();
      })
      .catch((err) => {
        console.log(err);
      });
  };

  const handleSyncDashboard = () => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      hardReload: true,
      roleId: roleId,
    };

    let brandingRequest = {
      id: UUID,
    };

    API.post(URL.postClearCache, oRequest)
      .then(() => {
        API.post(URL.getCommunityAndBranding, brandingRequest)
          .then((data) => {
            let oData = data.data.data,
              { communityBranding } = oData;
            setLastSync(communityBranding.lastSync);
            if (
              Object.keys(globalLevelAdvanceFilter).length > 0 ||
              selectedProvince.value != "Select" ||
              selectedDistrict.value != "Select" ||
              fromDate ||
              toDate
            ) {
              applyFilter();
            } else {
              defaultApplyFilter(selectedCountry);
            }
          })
          .catch((err) => {
            const errorObj = {
              component: "DownloadOverviewPageSecondcloneInt",
              method: "handleSyncDashboard",
              error: err,
            };
            logError(errorObj);
          });
        successAlert(t("Sync dashboard successfully"));
        DashboardOverviewPageUtils.removeCachedKeyFromLocalStorage();
      })
      .catch((err) => {
        const errorObj = {
          component: "DownloadOverviewPageSecondcloneInt",
          method: "handleSyncDashboard",
          error: err,
        };
        logError(errorObj);
      });
  };

  const getCurrentIndianTimeZone = () => {
    const { DateTime } = require("luxon");
    const localTime = DateTime.fromISO(lastSync, { zone: "gmt" }).toLocal();
    return moment(localTime.toString()).format("DD-MMM-YYYY hh:mm A"); //Outputs the local time in your time zone

    // Below code are hardcoded server location

    // function convertToTargetTime(serverTime, serverTimeZone, targetTimeZone) {
    //   const serverDateTime = DateTime.fromISO(serverTime, {
    //     zone: serverTimeZone,
    //   });
    //   const targetDateTime = serverDateTime.setZone(targetTimeZone);
    //   return targetDateTime.toLocaleString(DateTime.DATETIME_SHORT);
    // }

    // const localTimeFromServerCountry = convertToTargetTime(
    //   lastSync,
    //   "America/Denver", // change timeZone as per Country
    //   userTimeZone
    // );
    // return localTimeFromServerCountry;
  };

  const numberWithCommas = (number) => {
    return number.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ",");
  };

  const handleInputChange = (e) => {
    setselectedCountry(e);
    setdatacountryaliasname(e.obj.countryaliasname);
  };

  return (
    <div className="container-fluid p-0px progdashboardgreen">
      {/* <Loader isLoading={loading} /> */}
      <PdfLoader isLoading={loading} />

      <div className="nationalpdfmaindiv" id="nationalpdfmaindiv">
        <div className="headerselectionmaindiv" id="headerselectionmaindiv">
          {bannerImg ? (
            <img
              className={
                (fromDate == "" &&
                  toDate == "" &&
                  Object.keys(graphData).length > 0) ||
                (fromDate != "" &&
                  toDate != "" &&
                  Object.keys(graphData).length > 0)
                  ? "banner-img"
                  : "fullheight banner-img"
              }
              style={{
                backgroundImage: `linear-gradient(0deg, rgba(0, 0, 0, 0.5), rgba(0, 0, 0, 0.5)), url(${bannerImg})`,
              }}
              // src={bannerImg}
            />
          ) : (
            <div className="banner-img"></div>
          )}
          <div
            className={`row mx-0px selectddholder pt-20px pb-10px ${
              isBannerImg ? "banner-img-sticky" : ""
            }`}
            style={{
              backgroundImage: isBannerImg
                ? `linear-gradient(0deg, rgba(0, 0, 0, 0.5), rgba(0, 0, 0, 0.5)), url(${bannerImg})`
                : "",
            }}
          >
            <div className="firstchild">
              <div className="col cummulativeBox">
                <p className="headerdropdowntitle">{t("Country")}</p>
                <Select
                  className="selectDropdown selectDropdownCountry"
                  name="Country"
                  placeholder={t("Country")}
                  options={masterCountryList}
                  isDisabled={UUID === wolrdMapSelection ? false : true}
                  styles={
                    UUID === wolrdMapSelection
                      ? customStylesWorldOptn
                      : customStyles
                  }
                  // options={[{ value: "Select", label: "Please select country" },
                  // ...masterCountryList]}
                  value={selectedCountry}
                  onChange={(e) => handleInputChange(e)}
                />
              </div>
              <div className="col cummulativeBox">
                <p className="headerdropdowntitle">{t("Province")}</p>
                <Select
                  name="Province"
                  className="selectDropdown selectDropdownCLM"
                  type="multiple"
                  isDisabled={
                    masterProvinceList.length === 1 ||
                    selectedCountry.label == "World"
                  }
                  placeholder={t("Province")}
                  value={selectedProvince}
                  styles={customStyles}
                  onChange={(e) => setselectedProvince(e)}
                  options={[
                    {
                      value: "Select",
                      label: t("Please select Province"),
                      isDisabled: true,
                      color: "#0052CC",
                    },
                    ...masterProvinceList,
                  ]}
                />
              </div>
              <div className="col cummulativeBox">
                <p className="headerdropdowntitle">{t("District")}</p>
                <Select
                  className="selectDropdown selectDropdownCLM"
                  name="District"
                  placeholder={t("District")}
                  value={selectedDistrict}
                  isDisabled={selectedCountry.label == "World"}
                  styles={customStyles}
                  onChange={(e) => setselectedDistrict(e)}
                  options={[
                    {
                      value: "Select",
                      label: t("Please select district"),
                      isDisabled: true,
                      color: "#0052CC",
                    },
                    ...masterDistrictList,
                  ]}
                />
              </div>
              <div className="col cummulativeBox">
                <div className="resetFilterWrapper">
                  <p className="headerdropdowntitle">{t("From")}</p>
                </div>
                <Form.Control
                  className="dateInput"
                  type="date"
                  name="fromdate"
                  placeholder="MM/DD/YYYY"
                  max={moment(new Date()).format("YYYY-MM-DD")}
                  value={fromDate}
                  onChange={({ target }) => {
                    setfromDate(target.value);
                  }}
                />
              </div>
              {fromDate !== "" ? (
                <div className="col cummulativeBox">
                  <div className="resetFilterWrapper">
                    <p className="headerdropdowntitle">{t("To")}</p>
                  </div>

                  <Form.Control
                    className={
                      toDate == "" ? "errorMsginput dateInput" : "dateInput"
                    }
                    type="date"
                    name="todate"
                    value={toDate}
                    min={fromDate}
                    max={moment(new Date()).format("YYYY-MM-DD")}
                    onChange={({ target }) => {
                      settoDate(target.value);
                    }}
                  />
                </div>
              ) : (
                ""
              )}
            </div>

            <div className="secondchild col-12 hide">
              <Button
                outline
                color="light"
                className={
                  filterAppliedFlag
                    ? "filterapplied ml-1 filterBtn dexcelbtn advancedFilter"
                    : "ml-1 filterBtn dexcelbtn advancedFilter"
                }
                onClick={() => {
                  toggleModal();
                }}
              >
                <i className={`nav-icon fa fa-filter`}></i>
                <Trans>Advanced Filters</Trans>
              </Button>
              <GlobalFIlter
                filterApplied={filterApplied}
                isOpen={filterModal}
                toggleModal={toggleModal}
                hideClearButton={true}
              />
            </div>
            {/* <div
              className={(fromDate == "" && toDate == "") || (fromDate != "" && toDate != "") ? "col-12 downloadBtn secondchild":"col-12 downloadBtn secondchild hide"}
              onClick={() => {
                resetFilter();
              }}
            >

            </div> */}
          </div>

          <div className="row mx-0px">
            <div className="secondchild col-6 advancefilterleftbtndiv">
              <button
                outline
                color="light"
                className="ml-1 filterBtn dexcelbtn advancedFilter"
                onClick={handleSyncDashboard}
              >
                <i className={`nav-icon fa fa-solid fa-redo`}></i>
                <Trans>{t("Sync Dashboard")}</Trans>
              </button>
              <p className="lastupdatedstatus">
                {t("Last updated on")}: {lastSync && getCurrentIndianTimeZone()}
              </p>
            </div>
            <div className="secondchild col-6 advancefilterrightbtndiv">
              <div className="rightdiv">
                <button
                  outline
                  color="light"
                  className={
                    filterAppliedFlag
                      ? "filterapplied ml-1 filterBtn dexcelbtn advancedFilter"
                      : "ml-1 filterBtn dexcelbtn advancedFilter"
                  }
                  onClick={() => {
                    toggleModal();
                  }}
                >
                  <i className={`nav-icon fa fa-plus mr-1`}></i>
                  <Trans>Advance Filters</Trans>
                </button>
                <button
                  outline
                  color="light"
                  onClick={() => resetFilter()}
                  className="ml-1 filterBtn dexcelbtn advancedFilter"
                >
                  <Trans>Reset</Trans>
                </button>

                <button
                  outline
                  color="light"
                  className="ml-1 filterBtn dexcelbtn advancedFilter"
                  onClick={() => {
                    applyFilter();
                    // callFunctionAfterRender()
                  }}
                >
                  <Trans>Apply</Trans>
                </button>
              </div>
            </div>
          </div>
          <div className="row mx-0px selectborderdiv"></div>
        </div>

        <div id="sectionOneAll">
          <div id="pdfSectionOne">
            <div
              className="row bgwhite mx-0px pb-0px pt-10px px-38px hide"
              id="countryBanner"
            >
              <div className="col-2 headervertcenter">
                <p className="mb-0 text-center">
                  {countryEmblem && countryEmblem !== "" ? (
                    <img
                      src={countryEmblem}
                      alt="gallary"
                      className="w-100px"
                    />
                  ) : (
                    ""
                  )}
                </p>
                <p className="text-uppercase text-center mt-10px mb-10px">
                  <b>
                    {Object.keys(selectedCountry).length > 0
                      ? selectedCountry.label.toUpperCase()
                      : ""}
                  </b>
                </p>
              </div>
              <div className="col-8 headervertcenter">
                {reportLogo ? (
                  <p className="mb-0 text-center">
                    <img
                      src={reportLogo}
                      alt="gallary"
                      className="w-300px logoClmImage"
                    />
                  </p>
                ) : (
                  <></>
                )}
                <p className="text-uppercase text-center mb-0 color-titlered fw-bold fs-18px mb-10px">
                  <b>
                    {Object.keys(selectedCountry).length > 0 &&
                    selectedProvince.value == "Select" &&
                    selectedDistrict.value == "Select"
                      ? selectedCountry.label.toUpperCase()
                      : Object.keys(selectedCountry).length > 0 &&
                        selectedProvince.value != "Select" &&
                        selectedDistrict.value == "Select"
                      ? selectedCountry.label
                          .toUpperCase()
                          .concat(` - ${selectedProvince.label.toUpperCase()}`)
                      : Object.keys(selectedCountry).length > 0 &&
                        selectedProvince.value != "Select" &&
                        selectedDistrict.value != "Select"
                      ? selectedCountry.label.toUpperCase()
                          .concat(` - ${selectedProvince.label.toUpperCase()}
                - ${selectedDistrict.label.toUpperCase()}`)
                      : ""}
                  </b>
                </p>
                {/* <hr/> */}
                <p className="text-uppercase text-center font-italic">
                  <b>
                    {selectedProvince.value !== "Select" &&
                    selectedDistrict.value !== "Select"
                      ? "(District Report)"
                      : selectedProvince.value !== "Select" &&
                        selectedDistrict.value == "Select"
                      ? "(Province Report)"
                      : "(National Report)"}
                  </b>
                </p>
                {/* <hr /> */}
                <p className="text-center fw-bold color-titleorange">
                  {fromDate == "" && toDate == ""
                    ? moment(Date()).format("DD-MM-YYYY")
                    : fromDate != ""
                    ? moment(fromDate).format("DD-MM-YYYY") +
                      " - " +
                      moment(toDate).format("DD-MM-YYYY")
                    : ""}
                </p>
              </div>
              <div className="col-2 headervertcenter">
                <p className="mb-0 text-center">
                  {partnerLogo && partnerLogo !== "" ? (
                    <img src={partnerLogo} alt="gallary" className="w-150px" />
                  ) : (
                    ""
                  )}
                </p>
                {/* <p className="text-uppercase text-center mt-10px mb-10px fs-18px">
                      ADPP
                    </p> */}
              </div>
            </div>
            <div className="row mx-0px statboxholder">
              <div className="col-12">
                <p className="headerdropdowntitle cumulativeheader">
                  {t("Cumulative")}
                </p>
              </div>
              <div className="col-3 col-md-6 col-lg-6 col-xl-3">
                <div className="statboxmaindiv">
                  <div className="statboxtopsection">
                    <div className="row">
                      <div className="col-9">
                        <p className="headerdropdowntitle fw-500">
                          {t("TOTAL PEOPLE ENGAGED")}
                        </p>
                      </div>
                      <div className="col-2 tooltipdivmain">
                        <OverlayTrigger
                          placement="bottom"
                          delay={{ show: 250, hide: 400 }}
                          overlay={renderTooltip(
                            t("Total people engaged icon")
                          )}
                        >
                          <i className="fas fa-info-circle"></i>
                        </OverlayTrigger>
                      </div>
                    </div>
                    <div className="row">
                      <div className="col-12">
                        <p className="statboxnumbers">
                          {
                            graphData?.overviewStats
                              ?.numberOfApplicantAndGuestUsers
                          }
                        </p>
                        <div className="statbtmicon">
                          <i className="fas fa-users"></i>
                        </div>
                      </div>
                    </div>
                  </div>
                  <div className="statboxbottomsection">
                    <div className="row">
                      <div className="col-12">
                        <p className="statsmonth">
                          {toDate == ""
                            ? todaysDate
                            : showStartDate + " - " + showEndDate}
                        </p>
                      </div>
                    </div>
                    <div className="row">
                      <div className="col-4">
                        <p className="statboxnumbers">
                          {Object.keys(graphData).length > 0
                            ? graphData.overviewStatsForCurrentMonth
                                .numberOfApplicantAndGuestUsers
                            : ""}
                        </p>
                      </div>
                      <div className="col-8 statpercentholdermain">
                        <p className="statpercentage">
                          {Object.keys(graphData).length > 0 ? (
                            <span
                              className={
                                totalPeopleCommulative(
                                  graphData.overviewStatsForCurrentMonth
                                    .numberOfApplicantAndGuestUsers,
                                  graphData.overviewStatsForCurrentMonth
                                    .numberOfApplicantAndGuestUsersDateWise
                                ) < 0
                                  ? "bg-red"
                                  : "bg-green"
                              }
                            >
                              {totalPeopleCommulative(
                                graphData.overviewStatsForCurrentMonth
                                  .numberOfApplicantAndGuestUsers,
                                graphData.overviewStatsForCurrentMonth
                                  .numberOfApplicantAndGuestUsersDateWise
                              ) + "%"}
                            </span>
                          ) : (
                            "0 "
                          )}
                          {t("from last")} {dateRange(fromDate, toDate)}{" "}
                          {t("days")}
                        </p>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div className="col-3 col-md-6 col-lg-6 col-xl-3">
                <div className="statboxmaindiv">
                  <div className="statboxtopsection">
                    <div className="row">
                      <div className="col-9">
                        <p className="headerdropdowntitle fw-500">
                          {t("TOTAL PEOPLE REGISTERED")}
                        </p>
                      </div>
                      <div className="col-2 tooltipdivmain">
                        <OverlayTrigger
                          placement="bottom"
                          delay={{ show: 250, hide: 400 }}
                          overlay={renderTooltip(
                            t("Total people registered icon")
                          )}
                        >
                          <i className="fas fa-info-circle"></i>
                        </OverlayTrigger>
                      </div>
                    </div>
                    <div className="row">
                      <div className="col-12">
                        <p className="statboxnumbers">
                          {Object.keys(graphData).length > 0
                            ? graphData.overviewStats.numberOfApplicants
                            : ""}
                        </p>
                        <div className="statbtmicon fileicon">
                          <i className="fas fa-file-alt"></i>
                        </div>
                      </div>
                    </div>
                  </div>
                  <div className="statboxbottomsection">
                    <div className="row">
                      <div className="col-12">
                        <p className="statsmonth">
                          {/* {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate} */}
                        </p>
                      </div>
                    </div>
                    <div className="row">
                      <div className="col-4">
                        <p className="statboxnumbers">
                          {Object.keys(graphData).length > 0
                            ? graphData.overviewStatsForCurrentMonth
                                .numberOfApplicants
                            : ""}
                        </p>
                      </div>
                      <div className="col-8 statpercentholdermain">
                        <p className="statpercentage">
                          {/* change1 */}
                          {/* <span className="bg-green">NA</span> */}
                          {Object.keys(graphData).length > 0 ? (
                            <span
                              className={
                                totalPeopleCommulative(
                                  graphData.overviewStatsForCurrentMonth
                                    .numberOfApplicants,
                                  graphData.overviewStatsForCurrentMonth
                                    .numberOfApplicantsDateWise
                                ) < 0
                                  ? "bg-red"
                                  : "bg-green"
                              }
                            >
                              {totalPeopleCommulative(
                                graphData.overviewStatsForCurrentMonth
                                  .numberOfApplicants,
                                graphData.overviewStatsForCurrentMonth
                                  .numberOfApplicantsDateWise
                              ) + "%"}
                            </span>
                          ) : (
                            "0 "
                          )}
                          {t("from last")} {dateRange(fromDate, toDate)}{" "}
                          {t("days")}
                        </p>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div className="col-3 col-md-6 col-lg-6 col-xl-3">
                <div className="statboxmaindiv">
                  <div className="statboxtopsection">
                    <div className="row">
                      <div className="col-9">
                        <p className="headerdropdowntitle fw-500">
                          {t("REPORTED CHALLENGES")}
                        </p>
                      </div>
                      <div className="col-2 tooltipdivmain">
                        <OverlayTrigger
                          placement="bottom"
                          delay={{ show: 250, hide: 400 }}
                          overlay={renderTooltip(t("Reported challenges icon"))}
                        >
                          <i className="fas fa-info-circle"></i>
                        </OverlayTrigger>
                      </div>
                    </div>
                    <div className="row mt-5px">
                      <div className="col-5 pr-0px border-right-white">
                        <p className="statboxnumbers fs-13px">
                          {t("TOTAL PEOPLE")}
                        </p>
                        <p className="statboxnumbers fs-13px">
                          {graphData?.overviewStats?.numberOfUsersWhoRaiseCase}
                        </p>
                      </div>
                      <div className="col-7 pr-0px">
                        <p className="statboxnumbers fs-13px">
                          {t("TOTAL REPORTS")}
                        </p>
                        <p className="statboxnumbers fs-13px">
                          {
                            graphData?.overviewStats
                              ?.totalCaseRaisedIndicatorWise
                              ? totalReports(
                                  graphData.overviewStats
                                    .totalCaseRaisedIndicatorWise
                                )
                              : "NA"
                            // Object.keys(graphData.overviewStats.totalCaseRaisedIndicatorWise).length>0?
                            //  totalReports(graphData.overviewStats.totalCaseRaisedIndicatorWise): 0
                          }
                        </p>
                        <div className="statbtmicon ticon">
                          <i className="fas fa-exclamation-triangle"></i>
                        </div>
                      </div>
                    </div>
                  </div>
                  <div className="statboxbottomsection">
                    <div className="row">
                      <div className="col-12">
                        <p className="statsmonth">
                          {/* {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate} */}
                        </p>
                      </div>
                    </div>
                    <div className="row">
                      <div className="col-4 border-right-white">
                        {/* <p className="statsmonth">
                        {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate}
                        </p> */}
                        <p className="statboxnumbers">
                          {Object.keys(graphData).length > 0
                            ? graphData.overviewStatsForCurrentMonth
                                .numberOfUsersWhoRaiseCase
                            : ""}
                        </p>
                      </div>
                      <div className="col-8 statpercentholdermain">
                        <p className="statboxnumbers staboxnumnersRight">
                          {graphData?.overviewStatsForCurrentMonth
                            ?.totalCaseRaisedIndicatorWise
                            ? totalReports(
                                graphData.overviewStatsForCurrentMonth
                                  .totalCaseRaisedIndicatorWise
                              )
                            : "NA"}
                        </p>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div className="col-3 col-md-6 col-lg-6 col-xl-3">
                <div className="statboxmaindiv">
                  <div className="statboxtopsection">
                    <div className="row">
                      <div className="col-9">
                        <p className="headerdropdowntitle fw-500">
                          {t("CHALLENGES RESOLVED")}
                        </p>
                      </div>
                      <div className="col-2 tooltipdivmain">
                        <OverlayTrigger
                          placement="bottom"
                          delay={{ show: 250, hide: 400 }}
                          overlay={renderTooltip(t("Challenges resolved icon"))}
                        >
                          <i className="fas fa-info-circle"></i>
                        </OverlayTrigger>
                      </div>
                    </div>
                    <div className="row">
                      <div className="col-12">
                        <p className="statboxnumbers">
                          {graphData?.overviewStats
                            ?.totalCaseResolvedIndicatorWise
                            ? totalReports(
                                graphData.overviewStats
                                  .totalCaseResolvedIndicatorWise
                              )
                            : "NA"}
                          (
                          {isNaN(showOverAllPercent) == true
                            ? 0
                            : Math.round(showOverAllPercent) > 100
                            ? 100
                            : Math.round(showOverAllPercent)}
                          % )
                        </p>
                        <div className="statbtmicon flagicon">
                          <i className="fas fa-flag-checkered"></i>
                        </div>
                      </div>
                    </div>
                  </div>
                  <div className="statboxbottomsection">
                    <div className="row">
                      <div className="col-12">
                        <p className="statsmonth">
                          {/* {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate} */}
                        </p>
                      </div>
                    </div>
                    <div className="row">
                      <div className="col-4">
                        <p className="statboxnumbers">
                          {graphData?.overviewStatsForCurrentMonth
                            ?.totalCaseResolvedIndicatorWise
                            ? totalReports(
                                graphData.overviewStatsForCurrentMonth
                                  .totalCaseResolvedIndicatorWise
                              )
                            : "NA"}
                        </p>
                      </div>
                      <div className="col-8 statpercentholdermain">
                        <p className="statpercentage">
                          {Object.keys(graphData).length > 0 ? (
                            <span
                              className={
                                cummulativeNumbers(
                                  graphData.overviewStatsForCurrentMonth
                                    .totalCaseResolvedIndicatorWise,
                                  graphData.overviewStatsForCurrentMonth
                                    .totalCaseResolvedIndicatorDateWise
                                ) < 0
                                  ? "bg-red"
                                  : "bg-green"
                              }
                            >
                              {cummulativeNumbers(
                                graphData.overviewStatsForCurrentMonth
                                  .totalCaseResolvedIndicatorWise,
                                graphData.overviewStatsForCurrentMonth
                                  .totalCaseResolvedIndicatorDateWise
                              ) + "%"}
                            </span>
                          ) : (
                            "0 "
                          )}
                          {t("from last")} {dateRange(fromDate, toDate)}{" "}
                          {t("days")}
                        </p>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div className="mapdivholder">
              <div className="row">
                <div
                  ref={mapRef}
                  className="col-6 col-md-12 col-lg-12 col-xl-6"
                  id="mapContainer"
                >
                  <Card
                    className={
                      isEnter ? "text-left mapfullscreenview" : "text-left"
                    }
                  >
                    <Card.Header>
                      <span className="cardtitle">
                        {t("GEOGRAPHICAL DISTRIBUTION OF CHALLENGES")}
                      </span>
                      <div className="tooltipdivmain">
                        <div>
                          {/* <i className="fa fa-volume-up p-lg-2 bg-white text-dark rounded-left "></i> */}
                          <i
                            onClick={() => handleMapAudio()}
                            className={
                              isMapPlaying
                                ? "fa fa-volume-off mr-sm-1 p-lg-2 "
                                : "fa fa-volume-up mr-sm-1 p-lg-2 "
                            }
                          ></i>
                          <i
                            class="fa fa-download mr-2 cursor-pointer"
                            onClick={htmlToImageConvert}
                          ></i>
                          {/* {isPlaying ? <i onClick={() => pauseSound('map')} className="fa fa-pause p-lg-2 bg-white text-dark rounded" aria-hidden="true"></i> : <i onClick={() => playSound('map')} id="sound" className="fa fa-play p-lg-2 bg-white text-dark rounded" aria-hidden="true"></i>} */}

                          <OverlayTrigger
                            placement="bottom"
                            delay={{ show: 250, hide: 400 }}
                            overlay={renderTooltip(
                              t("Geographical distribution of challenges icon")
                            )}
                          >
                            <i className="fas fa-info-circle"></i>
                          </OverlayTrigger>
                          <button
                            className="mapfullscreenbtn"
                            onClick={() => handleShow()}
                          >
                            <i className="fas fa-expand"></i>
                          </button>
                        </div>
                      </div>
                    </Card.Header>
                    <Card.Body className="mapContainer">
                      <div className="row">
                        <div className="col-8 pr-0px pl-6px mapswitchbtnholdermain">
                          <div className="mapswitchbtnholder">
                            <a href="#" className="hide">
                              Administrative Map
                            </a>
                            <a href="#" className="hide">
                              Facility Map
                            </a>
                            <a href="#" className="hide">
                              Heat Map
                            </a>
                            <a href="#" className="hide">
                              Bubble Chart
                            </a>
                          </div>
                        </div>

                        <div className="col-12 d-flex justify-content-end mapindchangeholder">
                          <Modal
                            className="fullscreenmodal"
                            show={show}
                            fullscreen={fullscreen}
                            onHide={() => setShow(false)}
                          >
                            <Modal.Header closeButton>
                              <span className="cardtitle">
                                {t("GEOGRAPHICAL DISTRIBUTION OF CHALLENGES")}
                              </span>
                              <div className="tooltipdivmain">
                                <div>
                                  {/* <i className="fa fa-volume-up p-lg-2 bg-white text-dark rounded-left "></i> */}
                                  <i
                                    onClick={() => handleMapAudio()}
                                    className={
                                      isMapPlaying
                                        ? "fa fa-volume-off mr-sm-1 p-lg-2 "
                                        : "fa fa-volume-up mr-sm-1 p-lg-2 "
                                    }
                                  ></i>
                                  {/* {isPlaying ? <i onClick={() => pauseSound('map')} className="fa fa-pause p-lg-2 bg-white text-dark rounded" aria-hidden="true"></i> : <i onClick={() => playSound('map')} id="sound" className="fa fa-play p-lg-2 bg-white text-dark rounded" aria-hidden="true"></i>} */}

                                  <OverlayTrigger
                                    placement="bottom"
                                    delay={{ show: 250, hide: 400 }}
                                    overlay={renderTooltip(
                                      t(
                                        `Geographical distribution of challenges icon`
                                      )
                                    )}
                                  >
                                    <i className="fas fa-info-circle"></i>
                                  </OverlayTrigger>

                                  <button
                                    className="mapfullscreenbtn"
                                    onClick={() => handleShow()}
                                  >
                                    <i className="fas fa-expand"></i>
                                  </button>
                                </div>
                              </div>
                              {/* <Modal.Title>Modal</Modal.Title> */}
                            </Modal.Header>
                            <Modal.Body>
                              {masterIndicatorList &&
                              masterIndicatorList.length > 0 ? (
                                <div className="example-item mapindchangeholder">
                                  <CheckPicker
                                    data={masterIndicatorList}
                                    placeholder={t("All Indicators")}
                                    ref={picker}
                                    style={{ width: 224 }}
                                    value={value}
                                    onChange={handleChange}
                                    renderExtraFooter={() => (
                                      <div style={footerStyles}>
                                        <Checkbox
                                          indeterminate={
                                            value.length > 0 &&
                                            value.length < allValue.length
                                          }
                                          checked={
                                            value.length === allValue.length
                                          }
                                          onChange={handleCheckAll}
                                        >
                                          {t("All Indicators")}
                                        </Checkbox>
                                      </div>
                                    )}
                                  />
                                </div>
                              ) : (
                                ""
                              )}
                              <div className="row mt-11px">
                                <div className="col-12">
                                  <div className="mapdivblank">
                                    <React.Suspense fallback={<></>}>
                                      <Programdashboardclone
                                        level={
                                          selectedProvinceMap.value !== "Select"
                                            ? 1
                                            : 0
                                        }
                                        indicatorForMap={indicatorForMap}
                                        iscode={isoCode}
                                        date={[{ mapfromDate, maptoDate }]}
                                        countryAlias={datacountryaliasname}
                                        provinceAlias={
                                          selectedProvinceMap.value !== "Select"
                                            ? selectedProvinceMap.obj
                                                .provincealiasname
                                            : ""
                                        }
                                        apiPayload={globalLevelAdvanceFilter}
                                        globFlag={globFlag}
                                        uniqueKey={uniqueKey}
                                      />
                                    </React.Suspense>
                                  </div>
                                </div>
                              </div>
                            </Modal.Body>
                          </Modal>
                          {masterIndicatorList &&
                          masterIndicatorList.length > 0 ? (
                            <div className="example-item mapindchangeholder">
                              <CheckPicker
                                data={masterIndicatorList}
                                placeholder={t("All Indicators")}
                                ref={picker}
                                style={{ width: 224 }}
                                value={value}
                                onChange={handleChange}
                                renderExtraFooter={() => (
                                  <div style={footerStyles}>
                                    <Checkbox
                                      indeterminate={
                                        value.length > 0 &&
                                        value.length < allValue.length
                                      }
                                      checked={value.length === allValue.length}
                                      onChange={handleCheckAll}
                                    >
                                      {t("All Indicators")}
                                    </Checkbox>
                                  </div>
                                )}
                              />
                            </div>
                          ) : (
                            ""
                          )}
                        </div>
                      </div>
                      <div className="row mt-11px">
                        <div className="col-12">
                          <div className="mapdivblank">
                            <React.Suspense fallback={<></>}>
                              <Programdashboardclone
                                level={
                                  selectedProvinceMap.value !== "Select" ? 1 : 0
                                }
                                indicatorForMap={indicatorForMap}
                                iscode={isoCode}
                                date={[{ mapfromDate, maptoDate }]}
                                countryAlias={datacountryaliasname}
                                provinceAlias={
                                  selectedProvinceMap.value !== "Select"
                                    ? selectedProvinceMap.obj.provincealiasname
                                    : ""
                                }
                                apiPayload={globalLevelAdvanceFilter}
                                globFlag={globFlag}
                                uniqueKey={uniqueKey}
                              />
                            </React.Suspense>
                          </div>
                        </div>
                      </div>
                      <div className="row mt-11px hide">
                        <div className="col-3 pr-0px pl-6px border-right-grey">
                          <p className="statsmonth">
                            {t("Challenges Reported")}
                          </p>
                        </div>
                        <div className="col-9 maplegendmain">
                          <a href="#">
                            <i className="fas fa-circle greenbgfirst"></i> 1-200
                          </a>
                          <a href="#">
                            <i className="fas fa-circle greenbgsecond"></i>{" "}
                            201-400
                          </a>
                          <a href="#">
                            <i className="fas fa-circle greenbgthird"></i>{" "}
                            401-600
                          </a>
                          <a href="#">
                            <i className="fas fa-circle greenbgfourth"></i>{" "}
                            601-800
                          </a>
                          <a href="#">
                            <i className="fas fa-circle greenbgfifth"></i> 800+
                          </a>
                        </div>
                      </div>
                    </Card.Body>
                  </Card>
                </div>
                <React.Suspense fallback={<></>}>
                  <Trendchart data={demoObj} />
                </React.Suspense>
              </div>
            </div>

            <div className="mapdivholder">
              <div className="row">
                <React.Suspense fallback={<></>}>
                  <AAQchart data={demoObj} />
                </React.Suspense>

                <React.Suspense fallback={<></>}>
                  <Drilldownchart data={demoObj} />
                </React.Suspense>
              </div>
            </div>
          </div>
        </div>

        <div id="sectionTwoAll" ref={myRef}>
          {demoGraphicSection && (
            <>
              <div id="pdfSectionTwo">
                <React.Suspense fallback={<></>}>
                  <Demographics data={demoObj} />
                </React.Suspense>
              </div>

              <div id="pdfSectionThree">
                <React.Suspense fallback={<></>}>
                  <GenderGroup data={demoObj} />
                </React.Suspense>
              </div>

              <div id="pdfSectionFour">
                <React.Suspense fallback={<></>}>
                  <AgeGroup data={demoObj} />
                </React.Suspense>
              </div>
            </>
          )}
        </div>

        {UUID == "3bbfca88f0985b56b871a7ba17ba3ba5" && (
          <div className="row mt-3 mb-3 mapdivholder">
            <div className="col-lg-12">
              <div className="card">
                <div className="card-header">
                  ELIGIBLE FOR TPT IDENTIFIED THROUGH ONEIMPACT (CUMULATIVE)
                </div>
                <div className="card-body">
                  <div className="row mainrowsection px-38px">
                    <div className="col">
                      <div className="border-dash">
                        <button className="">
                          <img src={imgurl.peoplelogo} className="" />
                        </button>
                      </div>
                      <div className="mt-3">
                        <h4>
                          {graphData?.overviewStats?.numberOfApplicants &&
                            numberWithCommas(
                              graphData?.overviewStats?.numberOfApplicants
                            )}
                        </h4>
                        <p>people interviewed </p>
                      </div>
                    </div>
                    <div className="col">
                      <div className="border-dash">
                        <button className="">
                          <img src={imgurl.coughlogo} className="" />
                        </button>
                      </div>
                      <div className="mt-3">
                        <h4>
                          {tbPeopleCount["Confirmed TB cases"] &&
                            numberWithCommas(
                              tbPeopleCount["Confirmed TB cases"]
                            )}
                        </h4>
                        <p>
                          people who were interviewed had confirmed TB cases
                        </p>
                      </div>
                    </div>
                    <div className="col">
                      <div className="border-dash">
                        <button className="">
                          <img src={imgurl.kidlogo} className="" />
                        </button>
                      </div>
                      <div className="mt-3">
                        <h4>
                          {tbPeopleCount["Children below 5 years age"] &&
                            numberWithCommas(
                              tbPeopleCount["Children below 5 years age"]
                            )}
                        </h4>
                        <p>
                          TB confirmed cases who reported having one or more
                          children below 5 years age
                        </p>
                      </div>
                    </div>
                    <div className="col">
                      <div className="border-dash">
                        <button className="">
                          <img src={imgurl.peoplelogo} className="" />
                        </button>
                      </div>
                      <div className="mt-3">
                        <h4>
                          {tbPeopleCount["Children between 5 - 15 years age"] &&
                            numberWithCommas(
                              tbPeopleCount["Children between 5 - 15 years age"]
                            )}
                        </h4>
                        <p>
                          TB confirmed cases who reported having one or more
                          children between 5-15 years age
                        </p>
                      </div>
                    </div>
                    <div className="col">
                      <div className="border-dash">
                        <button className="">
                          <img src={imgurl.pilllogo} className="" />
                        </button>
                      </div>
                      <div className="mt-3">
                        <h4>
                          {tbPeopleCount[
                            "Children below 5 years old who are not initiated on TPT"
                          ] &&
                            numberWithCommas(
                              tbPeopleCount[
                                "Children below 5 years old who are not initiated on TPT"
                              ]
                            )}
                        </h4>
                        <p>
                          TB confirmed cases who reported having contacts below
                          5 years old who are not initiated on TPT
                        </p>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        )}
        <div
          className="mapdivholder disaggdivsection radialrow"
          id="pdfSectionSeven"
        >
          <React.Suspense fallback={<></>}>
            <KeyPopulation data={demoObj} />
          </React.Suspense>
        </div>

        <div id="sectionThreeAll" ref={districtRef}>
          {districtSection && (
            <div id="pdfSectionFive">
              <React.Suspense fallback={<></>}>
                <DistrictReportingChallenge data={demoObj} />
              </React.Suspense>
            </div>
          )}

          <div id="pdfSectionSix" ref={treepMapRef}>
            {treeMapSection && (
              <React.Suspense fallback={<></>}>
                <Treemap data={demoObj} />
              </React.Suspense>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

const mapStateToProps = ({ communityData, selectedLang, globalFilters }) => {
  return {
    UUID: communityData.communityId,
    languageId: selectedLang.languageId,
    globalFilters: globalFilters,
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
    roleId: communityData.roleId ? communityData.roleId : "",
  };
};
export default connect(mapStateToProps, {
  setResetFilterFunction,
})(React.memo(DownloadOverviewPageSecondcloneInt));
