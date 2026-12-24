import React, { useState, useEffect, useRef, useCallback } from "react";
import { Container } from "react-bootstrap";
import { connect, useDispatch } from "react-redux";
import { useTranslation } from "react-i18next";
import { TabContent, TabPane, Nav, NavItem, NavLink } from "reactstrap";

import { TreeSelect } from "antd";
import { lineConfig } from "../../components/highcharts/chartconfig";
import { Card, CardBody } from "reactstrap";
import { final_config } from "../../services/firebase";
import FacilityMapclone from "../Smartsetup/Nearme/FacilityMapclone";
import Map from "../Maps/Map";
import AdminMap from "./PdfComponents/AdminMap";
import Select from "react-select";
import { gpsDropDown } from "../../services/CommunitySpecific";

const trendOptions = [
  { name: "7 Days", value: 7 },
  { name: "30 Days", value: 30 },
  { name: "90 Days", value: 90 },
  { name: "1 Year", value: 365 },
];

const Programdashboardclone = ({
  UUID,
  languageId,
  communityName,
  globalFilters,
  languageList,
  roleName,
  roleId,
  level,
  iscode,
  countryAlias,
  provinceAlias,
  indicatorForMap,
  date,
  apiPayload,
  globFlag,
  uniqueKey,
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
  const [isExpanded, setIsExpanded] = useState("12 mb-4");
  const [RegServiceData, setRegServiceData] = useState([]);
  const [changeYear, setchangeYear] = useState({
    value: "2021",
    label: "2021",
  });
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
  const [locationVal, setlocationVal] = useState([]);
  const [TABS, setTabs] = useState(["Locations"]);
  const [updatedCode, setUpdatedCode] = useState(0);
  const [masterIndicatorList, setMasterIndicatorList] = useState([]);
  const [gpsLocation, setGpsLocation] = useState({
    value: "all",
    label: "GPS + Registration",
  });
  const dispatch = useDispatch();

  const customStyles = {
    control: (base) => ({
      ...base,
      background: "#ffffff",
      fontSize: "11px",
    }),
    option: (base, state) => ({
      ...base,
      textAlign: "left",

      color: state.isSelected ? "#ffffff" : "#1e2022",
      backgroundColor: state.isSelected ? "#2684ff" : "#ffffff",
      cursor: "pointer",
      "&:hover": {
        // Overwrittes the different states of border
        background: state.isFocused ? "#000000" : "",
        color: state.isFocused ? "#ffffff" : "",
      },
    }),
    dropdownIndicator: (styles) => ({
      ...styles,
      paddingTop: 3,
      paddingBottom: 3,
    }),
    menuList: (provided) => {
      return {
        ...provided,
        "& :first-child": {
          color: "#00000",
        },
      };
    },
  };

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
      console.log("setserviceOptions", arry);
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

  const onChangeMethod = (newValue) => {
    setValue(newValue);
    setUpdatedCode((prev) => prev + 1);
    if (newValue.length > 0) {
      document
        .querySelector(".ant-select-selection-overflow")
        .classList.add("fieldSelected");
    } else {
      document
        .querySelector(".ant-select-selection-overflow")
        .classList.remove("fieldSelected");
    }
    //
  };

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

  const toggleWidth = useCallback(() => {
    if (isExpanded === "6") {
      setIsExpanded("12 mb-4");
    } else {
      setIsExpanded("12 mb-4");
    }
  }, []);

  const toggleTabs = (type) => {
    setactiveTab(type);

    // if (type === "adminmap") {
    //   setDashboardKey((prev) => prev + 1);
    // } else {
    //   setFacilityKey((prev) => prev + 1);
    // }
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

  const getValue = (p_val) => {
    let aFinal = [];
    p_val.forEach((arr) => {
      //let aVal = arr.map(({ value }) => value);
      aFinal.push(arr);
    });
    return aFinal;
  };

  const handleTabsUi = (tabId) => {
    return (
      <TabPane tabId={tabId}>
        {isExpanded === "12 mb-4" ? (
          <div className="mapFilterContainer">
            <Nav
              tabs
              className="col-sm-12"
              // style={{
              //   width: "280px",
              //   position: "absolute",
              //   top: "35px",
              //   left: "270px",
              //   zIndex: "10",
              // }}
            >
              <NavItem className="chartCategory">
                <NavLink
                  onClick={() => {
                    toggleTabs("adminmap");
                    changeDataurl("sectionOneAll");
                  }}
                  className={`${activeTab === "adminmap" ? "active" : ""}`}
                >
                  {t("Administrative Map")}
                </NavLink>
              </NavItem>
              <NavItem className="chartCategory">
                <NavLink
                  onClick={() => {
                    toggleTabs("facilitmap");
                    changeDataurl("sectionOneAll");
                  }}
                  className={`${activeTab === "facilitmap" ? "active" : ""}`}
                >
                  {t("Facility Map")}
                </NavLink>
              </NavItem>
              <NavItem className="chartCategory">
                <NavLink
                  onClick={() => {
                    toggleTabs("heatmap");
                    changeDataurl("sectionOneAll");
                  }}
                  className={`${activeTab === "heatmap" ? "active" : ""}`}
                >
                  {t("Heat Map")}
                </NavLink>
              </NavItem>
            </Nav>
            <div
              className="col-sm-12 hide"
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
                  onChange={() => {
                    onChangeMethod();
                    changeDataurl("sectionOneAll");
                  }}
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

        {tabId === "adminmap" && (
          <Card
            className="text-white border-0 text-center bg-darkblue mb-0"
            style={{ zIndex: 1 }}
          >
            {gpsDropDown.includes(UUID) ? (
              <Select
                className="gpsDropDown"
                name="Country"
                placeholder={t("GPS + Registration")}
                styles={customStyles}
                value={gpsLocation}
                onChange={(e) => setGpsLocation(e)}
                options={[
                  { value: "all", label: "GPS + Registration" },
                  { value: "registration", label: "Registration" },
                  { value: "gps", label: "GPS" },
                ]}
              />
            ) : (
              ""
            )}

            <CardBody className="pb-0 p-2">
              <div className="font-weight-bold text-uppercase text-warning text-truncate">
                {/* <Dashboardmapclone
                  // renderCode={updatedCode}
                  datacountry={countryAlias}
                  dataprovince={provinceAlias}
                  passDate={date}
                  indicatorFilter={indicatorForMap}
                  conIsoCode={iscode}
                  setLevel={level}
                  // key={dashboardKey + level}
                  serviceId={serviceId}
                  questionId={questionId}
                  // updateKey={dashboardKey}
                  // indicatorChange={indicatorChange}
                  // toggleWidth={toggleWidth}
                  serviceOptions={serviceOptions}
                  // allLangFilter={allLangFilter}
                /> */}
                <AdminMap
                  key={globFlag + uniqueKey}
                  requestData={apiPayload}
                  datacountry={countryAlias}
                  dataprovince={provinceAlias}
                  gpsData={gpsLocation}
                  passDate={date}
                  indicatorFilter={indicatorForMap}
                  conIsoCode={iscode}
                  setLevel={level}
                  globFlag={globFlag}
                />
              </div>
            </CardBody>
          </Card>
        )}

        {tabId === "facilitmap" && (
          <Card
            className="text-white border-0 text-center bg-darkblue mb-0"
            style={{ zIndex: 1 }}
          >
            <CardBody className="pb-0 p-2">
              <div className="loadingblackdiv">
                <div className="loadingblackdivspinner"></div>
              </div>

              {((serviceId && questionId) || true) && (
                <FacilityMapclone
                  key={facilityKey}
                  setLevel={level}
                  passDate={date}
                  datacountry={countryAlias}
                  dataprovince={provinceAlias}
                  serviceId={serviceId}
                  questionId={questionId}
                  indicatorFilter={indicatorForMap}
                  toggleWidth={toggleWidth}
                  serviceOptions={serviceOptions}
                  changeDetector={changeDetector}
                  allLangFilter={allLangFilter}
                  aServiceOptions={aServiceOptions}
                />
              )}
            </CardBody>
          </Card>
        )}

        {tabId === "heatmap" && (
          <Card
            className="text-white border-0 text-center bg-darkblue mb-0"
            style={{ zIndex: 1 }}
          >
            <CardBody className="pb-0 p-2">
              <div className="loadingblackdiv">
                <div className="loadingblackdivspinner"></div>
              </div>
              <Map />
            </CardBody>
          </Card>
        )}
      </TabPane>
    );
  };

  const changeDataurl = (dataSection) => {
    // sessionStorage.removeItem(dataSection)
    // dispatch(setImageURL(true))
    // const el = document.getElementById(dataSection);
    // setTimeout( async () => {
    //   const imgData = await htmlToImage.toJpeg(el, {backgroundColor: '#FFFFFF', quality: 0.95});
    //   sessionStorage.setItem(dataSection, imgData)
    //   dispatch(setImageURL(false))
    // },3000)
  };

  return (
    <>
      {/* <Loader isLoading={loading} /> */}
      <Container className="my-4" style={{ color: "black" }} id="pdfSection">
        <TabContent activeTab={activeTab} className="bg-transparent">
          {activeTab === "adminmap" && handleTabsUi("adminmap")}
          {activeTab === "facilitmap" && handleTabsUi("facilitmap")}
          {activeTab === "heatmap" && handleTabsUi("heatmap")}
          {/* {activeTab === "bubblechart" && (
                <TabPane tabId="bubblechart">
                  {isExpanded === "12 mb-4" || true ? (
                    <div className="mapFilterContainer">
                      {
                        <Nav
                          tabs
                          
                          className="col-sm-12"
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
                          <NavItem>
                          <NavLink
                            onClick={() => toggleTabs("heatmap")}
                            className={`${
                              activeTab === "heatmap" ? "active" : ""
                            }`}
                          >
                            {t("Heat Map")}
                          </NavLink>
                        </NavItem>
                        <NavItem className="hide">
                          <NavLink
                            onClick={() => toggleTabs("bubblechart")}
                            className={`${
                              activeTab === "bubblechart" ? "active" : ""
                            }`}
                          >
                            {t("Bubble Chart")}
                          </NavLink>
                        </NavItem>
                        </Nav>
                      }
                    </div>
                  ) : (
                    ""
                  )}
                  <Card className="text-white border-0 text-center bg-darkblue mb-0"
                  style={{ zIndex: 1 }}>
                    <CardBody className="pb-0 p-2">
                      <div className="loadingblackdiv">
                        <div className="loadingblackdivspinner">
                         
                        </div>
                      </div>
                      

                    </CardBody>
                  </Card>
                </TabPane>
              )} */}
        </TabContent>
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

export default connect(
  mapStateToProps,
  null
)(React.memo(Programdashboardclone));
