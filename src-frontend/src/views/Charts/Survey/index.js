import React, { useState, useEffect, useCallback } from "react";
import { connect, useDispatch, useSelector } from "react-redux";
import { Container } from "reactstrap";
import { Col } from "react-bootstrap";
import OverlayTrigger from "react-bootstrap/OverlayTrigger";
import moment from "moment";
import API from "../../../services";
import * as URL from "../../../services/urls";
import { showAlert } from "../../../components/core/errorhandling";
import { filterSurveyData, filterRegWithDep } from "../../../helper";
import Select from "react-select";
import Button from "react-bootstrap/Button";
import { Trans, useTranslation } from "react-i18next";
import { DashboardOverviewPageUtils } from "../../Dashboard/Utils/DashboardOverviewPageUtils";
import { setApplySurveyFilter, setFilterData } from "../../../actions";
import GlobalFIlter from "../../../components/header/globalFIlter";
import { RoleManagementUtils } from "../../User/Rolemanagement/RoleManagementUtils";
import SurveyFormTotalPepole from "./TabPane/SurveyFormTotalPepole";
import { showSurveyCount } from "../../../services/CommunitySpecific";
import Tooltip from "react-bootstrap/Tooltip";

const NavigationTabs = React.lazy(() =>
  import("./NavigationTabs/NavigationTabs")
);

const SurveyCharts = ({
  UUID,
  languageId,
  globalFilters,
  roleName,
  roleId,
  languageList,
}) => {
  const [t] = useTranslation();
  const [allLangFilter, setAllLangFilter] = useState([]);
  const [surveyList, setSurveyList] = useState([]);
  const [bannerImg, setBannerImg] = useState("");
  const [isBannerImg, setIsBannerImg] = useState(false);
  const [graphData, setgrpahData] = useState([]);
  const [masterCountryList, setmasterCountryList] = useState([]);
  const [selectedCountry, setselectedCountry] = useState({});
  const [masterProvinceList, setmasterProvinceList] = useState([]);
  const [selectedProvince, setselectedProvince] = useState({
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
  const [loading, setLoading] = useState(false);
  const [filterAppliedFlag, setfilterAppliedFlag] = useState(false);
  const [filterModal, setfilterModal] = useState(false);
  const [globalLevelAdvanceFilter, setGlobalLevelAdvanceFilter] = useState({});
  const [location, setLocation] = useState({});
  const [fromDate, setfromDate] = useState("");
  const [toDate, settoDate] = useState("");
  const [showStartDate, setshowStartDate] = useState("");
  const [showEndDate, setshowEndDate] = useState("");
  const [overAllUserCount, setOverAllUserCount] = useState(0);
  const [surveyCount, setSurveyCount] = useState(0);
  const [
    uniqueHealthworkerSurveyRaisedCount,
    setUniqueHealthworkerSurveyRaisedCount,
  ] = useState(0);
  const todaysDate = moment(new Date()).format("DD-MMM-YYYY");

  const dispatch = useDispatch();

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

  const renderTooltip = (props) => (
    <Tooltip id="button-tooltip" {...props}>
      {props}
    </Tooltip>
  );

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
  const resetFilter = () => {
    if (selectedProvince.value !== "Select") {
      setselectedProvince({
        value: "Select",
        label: t("Please select province"),
        obj: "",
      });
    }
    setLocation({
      country: null,
      province: null,
      district: null,
    });
    setGlobalLevelAdvanceFilter({});
    dispatch(setFilterData(null));
    dispatch(setApplySurveyFilter("reset"));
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

  const totalReports = (obj) => {
    return Object.values(obj).reduce((a, b) => a + b, 0);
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

  const applyFilter = () => {
    dispatch(setApplySurveyFilter("filterApplied"));
    let obj = {
      country:
        selectedCountry.value == "Select"
          ? null
          : selectedCountry.obj.countryaliasname,
      province:
        selectedProvince.value == "Select"
          ? null
          : selectedProvince.obj.provincealiasname,
      district:
        selectedDistrict.value == "Select"
          ? null
          : selectedDistrict.obj.districtaliasname,
    };
    setLocation(obj);
  };

  useEffect(() => {
    const handleScroll = () => {
      setIsBannerImg(window.scrollY > 150);
    };
    window.addEventListener("scroll", handleScroll);
    return () => {
      window.removeEventListener("scroll", handleScroll);
    };
  }, []);

  useEffect(() => {
    getGlobalSurveyCounters();
    getAllLangFilter();
    getCummulativeData();
    callCountryData();
  }, [UUID, location, globalFilters]);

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
      if (
        DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getMasterProvinceByCommunityIDandLevelIdandIso
        )
      ) {
        setmasterProvinceList(
          DashboardOverviewPageUtils.getApiResponseInLocalStorage(
            URL.getMasterProvinceByCommunityIDandLevelIdandIso
          )
        );
      } else {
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
    let oConfigFilter = {
      communityId: UUID,
      languageId: languageId,
      roleId: roleId,
      isDefaultFilters: true,
    };
    if (globalFilters) {
      let advancedFilterGlobalLevel = {};
      let {
          dateFilter,
          registrationInfoFilter,
          surveyFilters,
          assistedModelFlag,
        } = globalFilters,
        oTempFilters = {},
        sToDate = moment(dateFilter ? dateFilter.toDate : "", "YYYY-MM-DD")
          // .add(1, "days")
          .format("YYYY-MM-DD");
      if (dateFilter) {
        oTempFilters.dateFilter = {
          from: dateFilter.from + "T00:00:00",
          to: sToDate + "T23:59:59",
        };
      }
      let otherLanguages = allLangFilter.filter(
        (ol, i) => ol?.languageId !== languageId
      );
      if (registrationInfoFilter) {
        let formattedregisrationarr = filterRegWithDep(registrationInfoFilter);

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
        let alllangregcombinearr = [
          ...formattedregisrationarr,
          ...regotherlang,
        ];
        oTempFilters.registrationInfoFilter = alllangregcombinearr;
      }
      if (surveyFilters) {
        oTempFilters.surveyFilters = filterSurveyData(surveyFilters);
      }

      if (assistedModelFlag != undefined) {
        oTempFilters.assistedModelFlag = assistedModelFlag;
      }

      oConfigFilter.globalFilters = oTempFilters;
      advancedFilterGlobalLevel = oTempFilters;
      if (Object.keys(advancedFilterGlobalLevel).length > 0) {
        let registrationBasedFilterNewFormat =
          RoleManagementUtils.transformFilterData(
            advancedFilterGlobalLevel,
            false
          );
        setGlobalLevelAdvanceFilter({
          userRegistrationQuestionOptionData: {
            userRegQuestionOptionData: registrationBasedFilterNewFormat,
          },
          dateFilter: oTempFilters.dateFilter,
          assistedModelFlag: assistedModelFlag,
        });
      }
    }
    if (oConfigFilter.hasOwnProperty("globalFilters")) {
      oConfigFilter["isDefaultFilters"] = false;
    }
    let aGetSurveyByCommunityId = API.post(URL.getSurveyByCommunityId, {
      communityId: UUID,
      languageId: languageId,
      type: "dashboard",
    });
    Promise.all([aGetSurveyByCommunityId])
      .then(([oGetSurveyByCommunityId]) => {
        let surveyList = oGetSurveyByCommunityId.data.data.filter(
          (item) => item.isActive == true && item.specialSurvey !== true
        );
        setSurveyList(surveyList);
      })
      .catch((e) => {
        showAlert(e);
      });
  }, [globalFilters]);

  const callCountryData = () => {
    let oCountryRequest = {
      communityId: UUID,
      levelId: 1,
      roleId: roleId,
      isDefaultFilters: true,
    };
    let ogetMasterCountry =
      DashboardOverviewPageUtils.getApiResponseInLocalStorage(
        URL.getMasterCountryByCommunityIDandLevelIdandIso
      )
        ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
            URL.getMasterCountryByCommunityIDandLevelIdandIso
          )
        : API.post(
            URL.getMasterCountryByCommunityIDandLevelIdandIso,
            oCountryRequest
          );
    Promise.all([ogetMasterCountry])
      .then(([MasterCountry]) => {
        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getMasterCountryByCommunityIDandLevelIdandIso
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getMasterCountryByCommunityIDandLevelIdandIso,
            MasterCountry,
            oCountryRequest
          );

        if (
          MasterCountry &&
          MasterCountry.data &&
          Array.isArray(MasterCountry.data.data)
        ) {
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
          setselectedCountry(tempList[0] || {});
        }
      })
      .catch(() => {
        showAlert();
      });
  };

  const getGlobalSurveyCounters = () => {
    let oRequest = {
      communityId: UUID,
      dateFilter: {
        from: globalFilters?.dateFilter
          ? globalFilters?.dateFilter?.from + "T00:00:00"
          : null,
        to: globalFilters?.dateFilter
          ? globalFilters?.dateFilter?.toDate + "T23:59:59"
          : null,
      },
      locationFilters: location,
    };

    API.post(URL.globalSurveyCounters, oRequest).then(({ data }) => {
      setOverAllUserCount(data.data.OverAllUserCount);
      setSurveyCount(data.data.SurveyCount);
      setUniqueHealthworkerSurveyRaisedCount(
        data.data.UniqueHealthworkerSurveyRaised
      );
    });
  };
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

  const getCummulativeData = () => {
    let cummulativePayload = {
      id: UUID,
      isDefaultFilters: true,
    };

    if (Object.keys(cummulativePayload).length > 0) {
      let oComDetails = DashboardOverviewPageUtils.getApiResponseInLocalStorage(
        URL.getCommunityAndBranding
      )
        ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
            URL.getCommunityAndBranding
          )
        : API.post(URL.getCommunityAndBranding, cummulativePayload);
      // take here
      setLoading(true);
      Promise.all([oComDetails]).then(([communityDetails]) => {
        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getCommunityAndBranding
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getCommunityAndBranding,
            communityDetails,
            cummulativePayload
          );

        let oData = communityDetails.data.data,
          { locationMappedCommunity, communityBranding } = oData;

        if (communityBranding) {
          let aBrandingDetails = communityBranding.brandingDetails;
          setBannerImg(aBrandingDetails[4] ? aBrandingDetails[4].icon : "");
        }

        setLoading(false);
      });
    }
  };
  const toggleModal = useCallback(() => {
    setfilterModal((prev) => !prev);
  }, []);

  const filterApplied = useCallback((flag) => {
    setfilterAppliedFlag(flag);
  }, []);

  return (
    <>
      <div
        className="row bgwhite mx-0px pb-0px pt-10px px-38px hide"
        id="countryBanner"
      >
        <div className="col-12 headervertcenter">
          <p
            className="text-uppercase text-center mb-0 color-titlered fw-bold fs-18px mb-10px"
            id="reportId"
          >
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
                ? selectedCountry.label
                    .toUpperCase()
                    .concat(
                      `- ${selectedProvince.label.toUpperCase()} - ${selectedDistrict.label.toUpperCase()}`
                    )
                : ""}
            </b>
          </p>
          {/* <hr/> */}
          <p className="text-uppercase text-center font-italic" id="reportName">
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
        </div>
      </div>
      <div className="headerselectionmaindiv" id="headerselectionmaindiv">
        {bannerImg ? (
          <img
            className={
              Object.keys(graphData).length > 0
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
          </div>
        </div>

        <div className="row mx-0px">
          <div className="secondchild col-12 advancefilterrightbtndiv">
            <div className="rightdiv">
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
                <i className={`nav-icon fa fa-plus mr-1`}></i>
                <Trans>Advance Filters</Trans>
              </Button>
              <GlobalFIlter
                filterApplied={filterApplied}
                isOpen={filterModal}
                toggleModal={toggleModal}
                hideClearButton={true}
                setDateFilter={true}
              />
              <Button
                outline
                color="light"
                onClick={() => resetFilter()}
                className="ml-1 filterBtn dexcelbtn advancedFilter"
              >
                <Trans>Reset</Trans>
              </Button>

              <Button
                outline
                color="light"
                className="ml-1 filterBtn dexcelbtn advancedFilter"
                onClick={() => {
                  applyFilter();
                  // callFunctionAfterRender()
                }}
              >
                <Trans>Apply</Trans>
              </Button>
            </div>
          </div>
          {UUID === "e98f1ddbb9a209caa860d3a204a5cc84" && (
            <div className="row mx-0px statboxholder survey-indicator">
              <div className="col-12">
                <p className="headerdropdowntitle cumulativeheader">
                  {t("Cumulative")}
                </p>
              </div>
              <div className="col-4 col-md-6 col-lg-6 col-xl-4">
                <div className="statboxmaindiv">
                  <div className="statboxtopsection">
                    <div className="row">
                      <div className="col-10">
                        <p className="survey-box-title fw-500">
                          {t("TOTAL AFFECTED COMMUNITY MEMBERS")}
                        </p>
                      </div>
                      <div className="col-1 tooltipdivmain">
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
                        <p className="statboxnumbers">{overAllUserCount}</p>
                        <div className="statbtmicon">
                          <i className="fas fa-users"></i>
                        </div>
                      </div>
                    </div>
                  </div>
                  <div className="statboxbottomsection"></div>
                </div>
              </div>
              <div className="col-4 col-md-6 col-lg-6 col-xl-4">
                <div className="statboxmaindiv">
                  <div className="statboxtopsection">
                    <div className="row">
                      <div className="col-10">
                        <p className="survey-box-title fw-500">
                          {t("TOTAL CLM INTERVIEWS CONDUCTED")}
                        </p>
                      </div>
                      <div className="col-1 tooltipdivmain">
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
                        <p className="statboxnumbers">{surveyCount}</p>
                        <div className="statbtmicon fileicon">
                          <i className="fas fa-file-alt"></i>
                        </div>
                      </div>
                    </div>
                  </div>
                  <div className="statboxbottomsection"></div>
                </div>
              </div>
              <div className="col-4 col-md-12 col-lg-12 col-xl-4">
                <div className="statboxmaindiv">
                  <div className="statboxtopsection">
                    <div className="row">
                      <div className="col-10">
                        <p className="survey-box-title fw-500">
                          {t("TOTAL NUMBER OF DATA COLLECTORS")}
                        </p>
                      </div>
                      <div className="col-1 tooltipdivmain">
                        <OverlayTrigger
                          placement="bottom"
                          delay={{ show: 250, hide: 400 }}
                          overlay={renderTooltip(
                            t(
                              "Total number of challenges reported using the Oneimpact Mobile app/Webapp/social media channels. This number indicates total reported indicators marked by any person while reporting any challenge."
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
                          {uniqueHealthworkerSurveyRaisedCount}
                        </p>
                        <div className="statbtmicon">
                          <i className="fas fa-users"></i>
                        </div>
                      </div>
                    </div>
                    <div className="row mt-5px"></div>
                  </div>
                  <div className="statboxbottomsection"></div>
                </div>
              </div>
            </div>
          )}
        </div>
        <div className="row mx-0px selectborderdiv"></div>
      </div>

      {showSurveyCount.includes(UUID) ? (
        <Col sm="12" className="uniqueSurevy">
          <SurveyFormTotalPepole />
        </Col>
      ) : (
        ""
      )}
      <Container
        className="pt-4 surveyChartstab service-cards"
        id="surveyChartstab"
      >
        {surveyList.length > 0 ? (
          <NavigationTabs
            surveyList={surveyList}
            globalLevelAdvanceFilter={globalLevelAdvanceFilter}
            location={location}
          />
        ) : null}
      </Container>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang, globalFilters }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang ? selectedLang.languageId : 1,
    globalFilters: globalFilters,
    roleName: communityData.roleName ? communityData.roleName : "",
    roleId: communityData.roleId ? communityData.roleId : "",
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
  };
};

export default connect(mapStateToProps, null)(React.memo(SurveyCharts));
