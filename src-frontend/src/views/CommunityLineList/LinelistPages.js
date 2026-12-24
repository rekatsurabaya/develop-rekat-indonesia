import React, { useCallback, useEffect, useRef, useState } from "react";
import Form from "react-bootstrap/Form";
import API from "../../services";
import * as URL from "../../services/urls";
import { showAlert } from "../../components/core/errorhandling";
import moment from "moment";
import Select from "react-select";
import { connect, useDispatch, useSelector } from "react-redux";
import OverlayTrigger from "react-bootstrap/OverlayTrigger";
import Tooltip from "react-bootstrap/Tooltip";
import { Trans, useTranslation } from "react-i18next";
import Tab from "react-bootstrap/Tab";
import Nav from "react-bootstrap/Nav";
import {
  setCummulativeFilter,
  setFilterData,
  setResetDownloadFunction,
  setResetFilterFunction,
} from "../../actions";
import { Row, Col, Button, Image, Badge } from "react-bootstrap";
import {
  computeLocationFilters,
  filterRegWithDep,
  filterServiceDataMap,
} from "../../helper";
import { RoleManagementUtils } from "../../views/User/Rolemanagement/RoleManagementUtils";
import GlobalFIlter from "../../components/header/globalFIlter";
import { CommunityLineListUtils } from "./CommunityLineListUtils";

const LinelistPages = ({
  setFilterData,
  UUID,
  languageId,
  loadHandler,
  isOperational,
  activeMembers,
  monthlyActiveMembers,
  roleId,
  setResetFilterFunction,
  globalFilters,
}) => {
  const [masterCountryList, setmasterCountryList] = useState([]);
  const [selectedCountry, setselectedCountry] = useState({});
  const [masterProvinceList, setmasterProvinceList] = useState([]);
  const [masterDistrictList, setmasterDistrictList] = useState([]);
  const [datacountryaliasname, setdatacountryaliasname] = useState([]);
  const [showOverAllPercent, setshowOverAllPercent] = useState(0);
  const [showMonthyOverAllPercent, setshowMonthyOverAllPercent] = useState(0);
  const [allLangFilter, setAllLangFilter] = useState([]);
  const [showStartDate, setshowStartDate] = useState("");
  const [showEndDate, setshowEndDate] = useState("");
  const [t] = useTranslation();
  const [isoCode, setIsoCode] = useState("");
  const [loading, setLoading] = useState(true);
  const [selectedDistrict, setselectedDistrict] = useState({
    value: "Select",
    label: t("Please select district"),
    obj: "",
  });
  const [selectedProvince, setselectedProvince] = useState({
    value: "Select",
    label: t("Please select province"),
    obj: "",
  });
  const [fromDate, setfromDate] = useState("");
  const [toDate, settoDate] = useState("");

  const [partnerLogo, setPartnerLogo] = useState("");
  const [bannerImg, setBannerImg] = useState("");
  const [countryEmblem, setCountryEmblem] = useState("");
  const [reportLogo, setReportLogo] = useState("");
  const [isbannerImg, setIsBannerImg] = useState(false);
  const [graphData, setgrpahData] = useState([]);
  const todaysDate = moment(new Date()).format("DD-MMM-YYYY");
  const [filterAppliedFlag, setfilterAppliedFlag] = useState(false);
  const [filterModal, setfilterModal] = useState(false);
  const dispatch = useDispatch();
  const [globalLevelAdvanceFilter, setGlobalLevelAdvanceFilter] = useState({});
  const [updateRegistration, setUpdateRegistration] = useState({});
  const isFirstRender = useRef(true);
  const [activeCllTab, setActiveCllTab] = useState(
    useSelector((state) => state.activeCLLReducer.activeTab) || "first"
  );
  const [requestPayload, setRequestPayload] = useState({});
  const customStyles = {
    control: (base, state) => ({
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
          color: "#D8D8D8",
        },
      };
    },
  };

  useEffect(() => {
    // defaultApplyFilter()

    //dispatch(setFilterData(null))
    const handleScroll = () => {
      setIsBannerImg(window.scrollY > 150);
    };

    window.addEventListener("scroll", handleScroll);

    return () => {
      dispatch(setFilterData(null));
      window.removeEventListener("scroll", handleScroll);
    };
  }, []);

  useEffect(() => {
    if (isFirstRender.current) {
      isFirstRender.current = false;
    } else {
      if (globalFilters) {
        let {
          dateFilter,
          registrationInfoFilter,
          serviceFilters,
          nearmeFilters,
          locationFilters,
          caseStatusFilter,
          dataSourceFilter,
        } = globalFilters;

        let advancedFilterGlobalLevel = {};
        let oTempFilters = {};

        let otherLanguages = allLangFilter.filter(
          (ol, i) => ol?.languageId !== languageId
        );

        if (registrationInfoFilter) {
          let formattedregisrationarr = filterRegWithDep(
            registrationInfoFilter
          );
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
          let service1 = [...serviceFilters];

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

        if (dataSourceFilter) {
          oTempFilters.dataSourceFilter = dataSourceFilter;
        }
        advancedFilterGlobalLevel.globalFilters = oTempFilters;

        if (Object.keys(advancedFilterGlobalLevel).length > 0) {
          let registrationBasedFilterNewFormat =
            RoleManagementUtils.transformFilterData(
              advancedFilterGlobalLevel.globalFilters,
              false
            );
          advancedFilterGlobalLevel.globalFilters[
            "userRegistrationFilterData"
          ] = {
            userRegQuestionOptionData: registrationBasedFilterNewFormat,
          };
          setUpdateRegistration({
            ...advancedFilterGlobalLevel,
          });

          setGlobalLevelAdvanceFilter(advancedFilterGlobalLevel);
        } else {
          setUpdateRegistration({});
        }
      }
    }
  }, [globalFilters]);

  const toggleModal = useCallback(() => {
    setfilterModal((prev) => !prev);
  }, []);

  useEffect(() => {
    let oRequest = {
        id: UUID,
      },
      oCountryRequest = {
        communityId: UUID,
        levelId: 1,
        roleId: roleId,
        isDefaultFilters: true,
      },
      oMapIndicatorObjList = {
        communityId: UUID,
      };

    let oComDetails = API.post(URL.getCommunityAndBranding, oRequest),
      ogetMasterCountry = API.post(
        URL.getMasterCountryByCommunityIDandLevelIdandIso,
        oCountryRequest
      );
    Promise.all([ogetMasterCountry, oComDetails])
      .then(
        ([
          MasterCountry,
          communityDetails,
          /* languageList, */ communityTypeList /* , brandingDetails */,
        ]) => {
          let oData = communityDetails.data.data,
            {
              latitude,
              longitude,
              locationMappedCommunity,
              communityBranding,
            } = oData;

          if (communityBranding) {
            let aBrandingDetails = communityBranding.brandingDetails;
            setPartnerLogo(aBrandingDetails[3] ? aBrandingDetails[3].icon : "");
            setBannerImg(aBrandingDetails[4] ? aBrandingDetails[4].icon : "");
            setCountryEmblem(
              aBrandingDetails[5] ? aBrandingDetails[5].icon : ""
            );
            setReportLogo(aBrandingDetails[6] ? aBrandingDetails[6].icon : "");
          }
          if (
            MasterCountry &&
            MasterCountry.data &&
            Array.isArray(MasterCountry.data.data)
          ) {
            setdatacountryaliasname(
              MasterCountry.data.data[0].countryaliasname
            );
            let tempList = [];
            MasterCountry.data.data.forEach((e) => {
              if (e.countryname !== "World") {
                tempList.push({
                  value: e.countryid,
                  label: e.countryname,
                  obj: e,
                });
              }
            });

            setmasterCountryList(tempList);
            setIsoCode(tempList[0].obj.countryisocode);
            setselectedCountry(tempList[0]);
          }
        }
      )
      .catch((e) => {
        showAlert();
      });
    // document
    //   .querySelector(".nationalpdfmaindiv")
    //   .addEventListener("wheel", myFunction);
  }, [UUID]);

  useEffect(() => {
    if (
      Object.keys(selectedCountry).length > 0 &&
      selectedProvince.value == "Select"
    ) {
      setmasterDistrictList([]);

      let oRequest = {
        communityId: UUID,
        countryId: selectedCountry.value,
        levelId: 2,
        countryname: selectedCountry.obj.countryname,
        roleId: roleId,
        isDefaultFilters: true,
      };
      // ogetMasterProvince = API.post(
      //   URL.getMasterProvinceByCountryId,
      //   oRequest
      // );

      API.post(URL.getMasterProvinceByCommunityIDandLevelIdandIso, oRequest)
        .then((res) => {
          if (res && res.data && Array.isArray(res.data.data)) {
            let tempList = [];
            res.data.data.forEach((e) => {
              tempList.push({
                value: e.provinceid,
                label: t(e.provincename),
                obj: e,
              });
            });

            setmasterProvinceList(tempList);
            if (tempList.length === 1) {
              setselectedProvince(tempList[0]);
            }
          }
          // setLoading(false);
        })

        .catch((e) => {
          // setLoading(false);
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
    if (
      (globalLevelAdvanceFilter !== null &&
        Object.keys(globalLevelAdvanceFilter).length > 0) ||
      selectedProvince.value != "Select" ||
      selectedDistrict.value != "Select" ||
      fromDate ||
      toDate
    ) {
      applyFilter();
    } else {
      defaultApplyFilter();
    }
  }, [globalLevelAdvanceFilter]);

  const applyFilter = () => {
    let cummulativePayload;
    let linelistPayload;
    let startOfMonth = moment(fromDate).format("YYYY-MM-DD");

    let endOfMonth = moment(toDate).format("YYYY-MM-DD");

    linelistPayload = {
      communityId: UUID,
      languageId: languageId, //languageId,
      locationFilters: {
        country:
          selectedProvince.value !== "Select"
            ? selectedCountry.obj.countryaliasname
            : null,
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
      roleType: ["Applicant", "GuestUser", "DS-TB", "MDR-TB"],
      ...globalLevelAdvanceFilter,
    };

    cummulativePayload = {
      communityId: UUID,
      languageId: languageId, //languageId,
      locationFilters: {
        country:
          selectedProvince.value !== "Select"
            ? selectedCountry.obj.countryaliasname
            : null,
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
      ...updateRegistration,
    };

    setRequestPayload(linelistPayload);
    if (Object.keys(cummulativePayload).length > 0) {
      let oReqCountryData = API.post(
        URL.getCumulativeAndMonthWise,
        cummulativePayload
      );
      // take here
      setLoading(true);

      Promise.all([oReqCountryData]).then(([oCountryDataRes]) => {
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

  const defaultApplyFilter = (setCountryDetail) => {
    let cummulativePayload;
    let linelistPayload;
    linelistPayload = {
      communityId: UUID,
      languageId: languageId, //languageId,
      roleType: ["Applicant", "GuestUser", "DS-TB", "MDR-TB"],
      roleId: roleId,
      isDefaultFilters: true,
    };

    cummulativePayload = {
      communityId: UUID,
      languageId: languageId, //languageId,
      roleId: roleId,
      isDefaultFilters: true,
      locationFilters: {},
    };

    setRequestPayload(linelistPayload);
    if (Object.keys(cummulativePayload).length > 0) {
      let oReqCountryData = API.post(
        URL.getCumulativeAndMonthWise,
        cummulativePayload
      );
      // take here
      setLoading(true);
      Promise.all([oReqCountryData]).then(([oCountryDataRes]) => {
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

  useEffect(() => {
    if (Object.keys(graphData).length > 0) {
      const startOfMonth = moment(fromDate)
        .startOf("month")
        .format("YYYY-MM-DD hh:mm");

      const endOfMonth = moment(fromDate)
        .endOf("month")
        .format("YYYY-MM-DD hh:mm");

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
    if (fromDate !== "" || toDate !== "") {
      setfromDate("");
      settoDate("");
    }
    if (selectedProvince.value !== "Select") {
      setselectedProvince({
        value: "Select",
        label: t("Please select province"),
        obj: "",
      });
    }
    dispatch(setFilterData(null));
    setResetDownloadFunction(true);
    setGlobalLevelAdvanceFilter({});
    defaultApplyFilter(selectedCountry);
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

  const totalReports = (obj) => {
    return Object.values(obj).reduce((a, b) => a + b, 0);
  };

  const filterApplied = useCallback((flag) => {
    setfilterAppliedFlag(flag);
  }, []);

  const renderTooltip = (props) => (
    <Tooltip id="button-tooltip" {...props}>
      {props}
    </Tooltip>
  );

  return (
    <>
      <div className="headerselectionmaindiv ">
        {/* <div className={((fromDate == "" && toDate == ""))||
        ((fromDate != "" && toDate != "")) ? "headerselectiondiv" : "fullheight headerselectiondiv"}>
        </div> */}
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
            //src={bannerImg}
          />
        ) : (
          <div className="banner-img"></div>
        )}
        <div
          className={`row mx-0px selectddholder pt-20px pb-10px ${
            isbannerImg ? "banner-img-sticky" : ""
          }`}
          style={{
            backgroundImage: isbannerImg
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
                isDisabled={true}
                styles={customStyles}
                // options={[{ value: "Select", label: "Please select country" },
                // ...masterCountryList]}
                value={selectedCountry}
                onChange={(e) => setselectedCountry(e)}
              />
            </div>
            <div className="col cummulativeBox">
              <p className="headerdropdowntitle">{t("Province")}</p>
              <Select
                name="Province"
                className="selectDropdown selectDropdownCLM"
                type="multiple"
                isDisabled={masterProvinceList.length === 1}
                placeholder={t("Province")}
                value={selectedProvince}
                styles={customStyles}
                onChange={(e) => setselectedProvince(e)}
                options={[
                  {
                    value: "Select",
                    label: t("Please select province"),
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
            {/* {selectedProvince.value !== "Select" ||
            selectedDistrict.value !== "Select" ||
            (fromDate !== "" && toDate !== "") ||
            (globalFilters !== null &&
              (globalFilters?.registrationInfoFilter !== null ||
                globalFilters?.nearmeFilters !== null ||
                globalFilters?.caseStatusFilter !== null)) ? (
              <div className="col d-flex align-items-center justify-content-between applyresetContainer">
                <div
                  className="applyFilterContainer"
                  onClick={() => {
                    applyFilter();
                  }}
                >
                  <Button className="applyFilterButton">
                    <i className="fas fa-filter"></i>
                    <span>{t("Apply")}</span>
                  </Button>
                </div>

                <div
                  className="resetFilterContainer"
                  onClick={() => resetFilter()}
                >
                  <Button id="resetFilter" className="resetFilterButton">
                    <i className="fas fa-sync-alt"></i>
                    <span>{t("Reset")}</span>
                  </Button>
                </div>
              </div>
            ) : (
              ""
            )} */}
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
              onClick={(e) => {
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
        </div>
        <div className="row mx-0px">
          <div className="secondchild col-6 advancefilterleftbtndiv">
            {/* <Button
                outline
                color="light"
                className={
                  filterAppliedFlag
                    ? "filterapplied ml-1 filterBtn dexcelbtn advancedFilter"
                    : "ml-1 filterBtn dexcelbtn advancedFilter"
                }
                onClick={(e) => {
                  toggleModal();
                }}
              >
                <i className={`nav-icon fa fa-solid fa-redo`}></i>
                <Trans>Sync Dashboard</Trans>
              </Button>
              <p className="lastupdatedstatus mb-0">Last updated on: 28 Sept 2023</p>
              <GlobalFIlter
                filterApplied={filterApplied}
                isOpen={filterModal}
                toggleModal={toggleModal}
                hideClearButton={true}
              /> */}
          </div>
          <div className="secondchild col-6 advancefilterrightbtndiv">
            <div className="rightdiv">
              <Button
                outline
                color="light"
                className={
                  filterAppliedFlag
                    ? "filterapplied ml-1 filterBtn dexcelbtn advancedFilter"
                    : "ml-1 filterBtn dexcelbtn advancedFilter"
                }
                onClick={(e) => {
                  toggleModal();
                }}
              >
                <i className={`nav-icon fa fa-plus mr-1`}></i>
                <Trans>Advance Filters</Trans>
              </Button>
              <Button
                outline
                color="light"
                className="ml-1 filterBtn dexcelbtn advancedFilter"
                onClick={() => resetFilter()}
              >
                <Trans>Reset</Trans>
              </Button>

              <Button
                outline
                color="light"
                className="ml-1 filterBtn dexcelbtn advancedFilter"
                onClick={() => {
                  applyFilter();
                }}
              >
                <Trans>Apply</Trans>
              </Button>
            </div>
          </div>
        </div>
        <div className="row mx-0px selectborderdiv"></div>
      </div>
      <div className="row mx-0px statboxholder">
        <div className="col-12">
          <p className="headerdropdowntitle">{t("Cumulative")}</p>
        </div>
        <div className="col-3 col-md-6 col-lg-6 col-xl-3">
          <div className="statboxmaindiv">
            <div className="statboxtopsection">
              <div className="row">
                <div className="col-9">
                  <p className="headerdropdowntitle fw-500">
                    {isOperational
                      ? t("TOTAL DOWNLOADS")
                      : t("TOTAL PEOPLE ENGAGED")}
                  </p>
                </div>
                <div className="col-2 tooltipdivmain">
                  <OverlayTrigger
                    placement="bottom"
                    delay={{ show: 250, hide: 400 }}
                    overlay={renderTooltip(
                      t(
                        "Total number of unique onboarded on the OneImpact mobile application/Webapp/Social media channels. This could provide you with an overall engagement of the platform."
                      )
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
                      ? graphData.overviewStats.numberOfApplicantAndGuestUsers
                      : "0"}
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
                    {/* {toDate != "" ? "Selected period" : ""} */}
                  </p>
                </div>
              </div>
              <div className="row">
                <div className="col-4">
                  <p className="statboxnumbers">
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStatsForCurrentMonth
                          .numberOfApplicantAndGuestUsers
                      : "0"}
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
                    {t("from last")} {dateRange(fromDate, toDate)} {t("days")}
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
                    {isOperational
                      ? t("TOTAL PEOPLE ONBOARDED")
                      : t("TOTAL PEOPLE REGISTERED")}
                  </p>
                </div>
                <div className="col-2 tooltipdivmain">
                  <OverlayTrigger
                    placement="bottom"
                    delay={{ show: 250, hide: 400 }}
                    overlay={renderTooltip(
                      t(
                        "Total number of unique people registered to engage through OneImpact. It indicates number of people who have answered the registration questions/completed the registration process to engage with the services."
                      )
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
                      : "0"}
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
                    {toDate != "" ? "" : ""}
                  </p>
                </div>
              </div>
              <div className="row">
                <div className="col-4">
                  <p className="statboxnumbers">
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStatsForCurrentMonth
                          .numberOfApplicants
                      : "0"}
                  </p>
                </div>
                <div className="col-8 statpercentholdermain">
                  <p className="statpercentage">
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
                    {t("from last")} {dateRange(fromDate, toDate)} {t("days")}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="col-3 col-md-6 col-lg-6 col-xl-3">
          <div className="statboxmaindiv">
            {isOperational ? (
              <div className="statboxtopsection">
                <div className="row">
                  <div className="col-9">
                    <p className="headerdropdowntitle fw-500">
                      {t("ACTIVE PLATFORM USERS")}
                    </p>
                  </div>
                  <div className="col-2 tooltipdivmain">
                    <OverlayTrigger
                      placement="bottom"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip(t("ACTIVE PLATFORM USERS"))}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                </div>
                <div className="row">
                  <div className="col-12">
                    <p className="statboxnumbers">
                      {activeMembers ? activeMembers : 0}
                    </p>
                  </div>
                </div>
              </div>
            ) : (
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
                      overlay={renderTooltip(
                        t(
                          "Total number of challenges reported using the Oneimpact Mobile app/Webapp/social media channels. This number indicates total reported indicators marked by any person while reporting any challenge"
                        )
                      )}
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
                      {graphData?.overviewStats?.totalCaseRaisedIndicatorWise
                        ? totalReports(
                            graphData.overviewStats.totalCaseRaisedIndicatorWise
                          )
                        : "0"}
                    </p>
                    <div className="statbtmicon ticon">
                      <i className="fas fa-exclamation-triangle"></i>
                    </div>
                  </div>
                </div>
              </div>
            )}
            {isOperational ? (
              <div className="statboxbottomsection">
                <div className="row">
                  <div className="col-12">
                    <p className="statsmonth">
                      {/* {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate} */}
                      {toDate != "" ? "" : ""}
                      {t("Active Users - Last 30 Days")}
                    </p>
                  </div>
                </div>
                <div className="row">
                  <div className="col-4 border-right-white">
                    {/* <p className="statsmonth">
                                    {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate}
                                    </p> */}
                    <p className="statboxnumbers">
                      {monthlyActiveMembers ? monthlyActiveMembers : 0}
                    </p>
                  </div>
                  {/* <div className="col-8 statpercentholdermain">
                              <p className="statboxnumbers staboxnumnersRight">
                                {monthlyActiveMembers ?monthlyActiveMembers:0}
                              </p>
                            </div> */}
                </div>
              </div>
            ) : (
              <div className="statboxbottomsection">
                <div className="row">
                  <div className="col-12">
                    <p className="statsmonth">
                      {/* {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate} */}
                      {toDate != "" ? "" : ""}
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
            )}
          </div>
        </div>
        <div className="col-3 col-md-6 col-lg-6 col-xl-3">
          <div className="statboxmaindiv">
            {isOperational == true ? (
              <div className="statboxtopsection">
                <div className="row">
                  <div className="col-9">
                    <p className="headerdropdowntitle fw-500">
                      {t("AVG SESSION DURATION")}
                    </p>
                  </div>
                  <div className="col-2 tooltipdivmain">
                    <OverlayTrigger
                      placement="bottom"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip(t("AVG SESSION DURATION"))}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                </div>
                <div className="row">
                  <div className="col-12">
                    <p className="statboxnumbers">{0}</p>
                    <div className="statbtmicon flagicon">
                      <i className="fas fa-flag-checkered"></i>
                    </div>
                  </div>
                </div>
              </div>
            ) : (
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
                      overlay={renderTooltip(
                        t(
                          "Total number of challenges validated and resolved by the first responder through 'response inbox'"
                        )
                      )}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                </div>
                <div className="row">
                  <div className="col-12">
                    <p className="statboxnumbers">
                      {graphData?.overviewStats?.totalCaseResolvedIndicatorWise
                        ? totalReports(
                            graphData.overviewStats
                              .totalCaseResolvedIndicatorWise
                          )
                        : "0"}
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
            )}
            <div className="statboxbottomsection">
              <div className="row">
                <div className="col-12">
                  <p className="statsmonth">
                    {/* {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate} */}
                    {toDate != "" ? "" : ""}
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
                      : "0"}
                  </p>
                </div>
                <div className="col-8 statpercentholdermain">
                  <p className="statpercentage">
                    {/* <span className="bg-red">NA</span> */}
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
                    {t("from last")} {dateRange(fromDate, toDate)} {t("days")}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div className="mapdivholder">
        <div className="row">
          <div className="col-12 linelisttabsmainholder">
            <Tab.Container
              id="linelisttabs"
              defaultActiveKey={activeCllTab}
              activeKey={activeCllTab}
              onSelect={(e) => setActiveCllTab(e)}
              justify
            >
              <Row>
                <Col sm={12}>
                  <Nav variant="pills" className="flex-row nav-justified">
                    {CommunityLineListUtils.RenderNavTabs()}
                  </Nav>
                </Col>
                <Col sm={12}>
                  <Tab.Content>
                    {CommunityLineListUtils.RenderNavTabPane(
                      activeCllTab,
                      requestPayload
                    )}
                  </Tab.Content>
                </Col>
              </Row>
            </Tab.Container>
          </div>
        </div>
      </div>

      <div className="row mx-0px commlinelistpage">
        <div className="col-12 headervertcenter px-0px">
          <div className="w-100">
            <div className="redfooterdivbg">
              <div className="row mx-0px">
                <div className="col-6 footerleftdiv">
                  <p className="mb-0 text-left color-white">
                    {t(
                      "Please refer to the online dashboard for a more comprehensive view of TB community needs and how social barriers might be impacting programmatic outcomes and targets"
                    )}
                  </p>
                </div>
                <div className="col-6 pl-40px">
                  <p className=" text-left color-white">
                    {t("Need help or have any suggestions?")}
                  </p>
                  <div className="row contactsection">
                    <div className="col-9">
                      <div className="row">
                        <div className="col-6">
                          <Form.Control type="text" placeholder="Full Name" />
                        </div>
                        <div className="col-6">
                          <Form.Control type="email" placeholder="Email ID" />
                        </div>
                      </div>
                    </div>
                    <div className="col-3"></div>
                  </div>

                  <div className="row contactsection mt-11px">
                    <div className="col-9">
                      <div className="row">
                        <div className="col-12">
                          <Form.Control
                            type="text"
                            placeholder="Your concern or suggestions?"
                          />
                        </div>
                      </div>
                    </div>
                    <div className="col-3">
                      <Button variant="primary" type="submit">
                        Send
                      </Button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </>
  );
};

const mapStateToProps = ({ communityData, globalFilters, selectedLang }) => {
  return {
    UUID: communityData.communityId,
    languageId: selectedLang.languageId,
    globalFilters: globalFilters,
    roleId: communityData.roleId ? communityData.roleId : "",
  };
};

export default connect(mapStateToProps, {
  setFilterData,
  setResetFilterFunction,
})(LinelistPages);
