import React, { useState, useMemo, useEffect, useRef } from "react";
import L from "leaflet";
import { connect, useDispatch, useSelector } from "react-redux";
import {
  MapContainer,
  TileLayer,
  GeoJSON,
  useMap,
  Marker,
  Popup,
} from "react-leaflet";
import "leaflet-dvf";
import "leaflet-geometryutil";
import { useTranslation } from "react-i18next";
import {
  ListGroup,
  ListGroupItem,
  Button,
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
  Row,
  Col,
} from "reactstrap";
import API from "../../services";
import FullscreenControl from "react-leaflet-fullscreen-plugin";
import moment from "moment";
import geoJson from "./geoJson";
import level2Geo from "./Ukraine-level2";
import {
  tootldata as tootldata1,
  distrcitData as distrcitData1,
} from "./config";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
import { mapStyles, defaultCenter } from "../../data/mapconfig";
import {
  filterData,
  filterServiceData,
  computeLocationFilters,
  filterServiceDataMap,
  filterRegWithDep,
} from "../../helper";
import swal from "sweetalert";
import Chartloader from "./PdfComponents/Chartloader";
import { logError } from "../../helper/auth";
import { RoleManagementUtils } from "../User/Rolemanagement/RoleManagementUtils";
import { setStoreImageURL } from "../../actions";

var _ = require("underscore");

require("leaflet-dvf/dist/css/dvf.css");
let DefaultIcon = L.icon({
  iconSize: [20, 20],
  shadowSize: [20, 20],
  iconUrl: "http://leafletjs.com/docs/images/logo.png",
});

L.Marker.prototype.options.icon = DefaultIcon;

let jsonFlag = false;
let jsonObj = null;
let isoDataCode = "";
let isoDataName = "";
let drillDownDataVariable = [];
const Dashboardmapclone = ({
  UUID,
  updateKey,
  passDate,
  indicatorChange,
  serviceId,
  questionId,
  toggleWidth,
  roleName,
  serviceOptions,
  globalFilters,
  allLangFilter,
  roleId,
  languageId,
  setLevel,
  conIsoCode,
  datacountry,
  dataprovince,
  indicatorFilter,
  raisedCaseLocationReducer,
}) => {
  let getCaseLocation =
    raisedCaseLocationReducer &&
    Object.keys(raisedCaseLocationReducer.location).length > 0
      ? Object.values(raisedCaseLocationReducer.location)
      : null;

  const [t] = useTranslation();
  let [tootldata, settootldata] = useState(tootldata1);
  const [dataLevel, setDataLevel] = useState(setLevel);
  let [distrcitData, setdistrcitData] = useState(distrcitData1);
  const [mapDefaultZoom, setMapZoom] = useState(6);
  const [mapDefaultCenter, setMapCenter] = useState([-9.1010475, 124.8822442]);

  const getDefaultValue = () => {
    let getLatLng = localStorage.getItem("latlng");
    if (getLatLng) {
      let getLoc = JSON.parse(getLatLng);
      let latVal = parseFloat(getLoc.lat);
      let lngVal = parseFloat(getLoc.lng);
      let locObj = { lat: latVal, lng: lngVal };
      let finalValue = Object.keys(locObj).length > 0 ? locObj : defaultCenter;
      return finalValue;
    } else {
      localStorage.setItem(
        "latlng",
        JSON.stringify({ lat: defaultCenter.lat, lng: defaultCenter.lng })
      );
      return defaultCenter;
    }
  };
  // New color scale
  const colorScales = ["#95e9e9", "#008080", "#166a6a", "#0a3030"];
  // const colorScales = ["#008080", "#95e9e9","#0a4a4a", "#0a3030"];
  const colorScalest1 = ["#3c868c", "#215E63", "#104D5A", "#0B3C4B"];
  const colorScalest2 = ["#3c868c", "#215E63", "#104D5A", "#0B3C4B"];
  const colorScalest3 = ["#3c868c", "#215E63", "#104D5A", "#0B3C4B"];
  const colorScalest4 = ["#3c868c", "#215E63", "#104D5A", "#0B3C4B"];

  const [geojsonFile, setgeojsonFile] = useState(null);
  const [getjsonFlag, setgetjsonFlag] = useState(false);
  const [isoData, setisoData] = useState(null);
  const [showMarker, setShowMarker] = useState(false);
  // const [isoDataCode, setisoDataCode] = useState(null);
  const [mapIndicatorValue, setmapIndicatorValue] = useState([]);
  const [isYearDropdownOpen, setisYearDropdownOpen] = useState(false);
  const [selectedYear, setselectedYear] = useState("2022");
  const [yearArr, setyearArr] = useState([
    "2022",
    "2021",
    "2020",
    "2019",
    "2018",
  ]);

  const [featureIndex, setfeatureIndex] = useState(0);
  const [featuredata, setfeaturedata] = useState([]);
  const [lowScaleValue, setlowScaleValue] = useState(null);
  const [highScaleValue, sethighScaleValue] = useState(null);
  const [stateofData, setstateofData] = useState(null);
  const [mapcounter, setmapcounter] = useState(0);
  const [playMap, setplayMap] = useState(false);
  const [mapInterval, setmapInterval] = useState(null);
  const [rangeScalesLow, setrangeScalesLow] = useState(null);
  const [rangeScalesHigh, setrangeScalesHigh] = useState(null);
  const [mapReference, setMapReference] = useState(null);
  const [expandIcon, setExpandIcon] = useState("fas fa-expand");
  const mapRef = useRef(null);
  const [mapRefData, setmapRefData] = useState([]);
  const [mapRefInfo, setmapRefInfo] = useState([]);
  const [indicatorName, setIndicatorName] = useState(null);
  const [indicatorId, setIndicatorId] = useState(null);
  const [countryList, setCountryList] = useState([]);
  const [smallestLegend, setSmallestLegend] = useState(0);
  const [legendTotal, setLegendTotal] = useState(0);
  const [massagedGeojsonFile, setMassagedGeojsonFile] = useState(null);
  const [loading, setLoading] = useState(false);
  const [realTimeCaseDetail, setRealTimeCaseDetail] = useState(null);
  const [provincemap, setprovincemap] = useState(null);
  const [districtmap, setdistrictmap] = useState(null);
  const [mapLevel, setMapLevel] = useState(0);

  let tempClist = [];

  const prevFormDateRef = useRef();
  const prevToDateRef = useRef();
  const prevDataprovinceRef = useRef();
  const dispatch = useDispatch();

  useEffect(() => {
    if (
      passDate[0].mapfromDate !== prevFormDateRef.current ||
      passDate[0].maptoDate !== prevToDateRef.current ||
      indicatorFilter ||
      dataprovince[0] !== prevDataprovinceRef.current ||
      updateKey ||
      serviceOptions.length > 0
    ) {
      getMapData();
    }

    if (serviceOptions) {
      getJsonDataNew();
    }

    prevFormDateRef.current = passDate[0].mapfromDate;
    prevToDateRef.current = passDate[0].maptoDate;
    prevDataprovinceRef.current = dataprovince[0];
  }, [serviceOptions, indicatorFilter, dataprovince, passDate]);

  useEffect(() => {
    if (globalFilters !== null) {
      getMapData();
    }
  }, [globalFilters]);

  const getMapData = () => {
    let oRequest;
    setMapLevel(0);
    drillDownDataVariable = [];
    if (questionId != "" && serviceId != "") {
      oRequest = {
        communityId: UUID,
        questionId: questionId,
        serviceId: serviceId,
        userSpecificData: false,
        // dateFrom: `${selectedYear}-01-01 00:00:00`,
        // dateTo: `${selectedYear}-12-31 23:59:59`,
      };
      setLoading(true);
      API.post(URL.getUserLocationByServiceQuestionId, oRequest)
        .then(({ data }) => {
          if (data.status == 200) {
            drillDownDataVariable = [];
            let tempObj = [];
            let countries = [];
            let totalCount = 0;
            if (data.data.nearmeMapList) {
              let obj = Object.keys(data.data.nearmeMapList);
              data.data.nearmeMapList[obj[0]].map((el) => {
                let keys = Object.keys(el.regionNearmeList);
                keys.forEach((x) => {
                  if (typeof el.regionNearmeList[x] === "object") {
                    let countriesKeys = Object.keys(el.regionNearmeList[x]);
                    let filteredCountries = countriesKeys.filter(
                      (e) => e !== "totalCount"
                    );
                    let ototalCount = 0;
                    filteredCountries.forEach((c) => {
                      ototalCount = ototalCount + el.regionNearmeList[x][c];
                    });
                    countries.push({
                      label: x,
                      value: ototalCount,
                    });
                    totalCount += ototalCount;
                    let drillDownKeys = Object.keys(el.regionNearmeList[x]);
                    drillDownKeys.forEach((y) => {
                      if (y != "totalCount") {
                        tempObj.push({
                          parent: x,
                          label: y,
                          value: el.regionNearmeList[x][y],
                        });
                      }
                    });
                  } else if (el.regionNearmeList[x] === "indicatorName") {
                    setIndicatorName(el.regionNearmeList[x]);
                  } else if (el.regionNearmeList[x] === "indicatorId") {
                    setIndicatorId(el.regionNearmeList[x]);
                  }
                });
              });
            }
            tempClist = countries;
            let finalObj = [];
            tempObj.forEach((t) => {
              let finalPercentage = (t.value / totalCount) * 100;
              finalObj.push({
                parent: t.parent,
                label: t.label,
                value: `${t.value} (${finalPercentage}%)`,
              });
            });
            drillDownDataVariable = finalObj;
            setCountryList(countries);
            let val = Math.ceil(totalCount / 3);
            setSmallestLegend(val);
            console.log("legen1",val)
            setLoading(false);
          }
        })
        .catch((e) => {});
    } else {
      setLoading(true);
      oRequest = {
        communityId: UUID,
        userSpecificData: true,
        // dateFrom: `${selectedYear}-01-01 00:00:00`,
        // dateTo: `${selectedYear}-12-31 23:59:59`,
      };
      if (globalFilters || serviceOptions.length > 0) {
        let {
            dateFilter,
            registrationInfoFilter,
            serviceFilters,
            nearmeFilters,
            locationFilters,
            caseStatusFilter,
          } = globalFilters ? globalFilters : {},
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
        if (serviceOptions.length > 0) {
          serviceFilters = serviceOptions;
        }
        if (dateFilter) {
          oTempFilters.dateFilter = {
            from: dateFilter.from + "T00:00:00",
            to: sToDate + "T23:59:59",
          };
        }
        if (registrationInfoFilter) {
          let formattedregisrationarr = filterRegWithDep(
            registrationInfoFilter
          );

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
          // return
          // oTempFilters.serviceFilters
          let formattedservicearr = filterServiceDataMap(serviceFilters);

          let selectedServiceArr = [...formattedservicearr];

          // console.log('programoverviewmapfilter>>>serv22fac', selectedServiceArr, allLangFilter, this.props.aServiceOptions)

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
        oRequest = oTempFilters;
        let registrationBasedFilterNewFormat =
          RoleManagementUtils.transformFilterData(oTempFilters, false);
        oRequest["userRegistrationFilterData"] = {
          userRegQuestionOptionData: registrationBasedFilterNewFormat,
        };
      }
      let oRequestSub = {
        communityId: UUID,
        country: "World",
      };

      let filterReq = {
        communityId: UUID,
        indicatorQuestionsMapping: indicatorFilter ? indicatorFilter : [],
        locationFilters: {},
        dateFilter: {},
        ...oRequest,
      };

      if (
        setLevel !== undefined &&
        datacountry !== undefined &&
        dataprovince !== undefined
      ) {
        if (setLevel == 1) {
          let d = {
            country: datacountry,
            province: dataprovince,
          };
          filterReq["locationFilters"] = d;
          filterReq["isDefaultFilters"] = false;
          filterReq["roleId"] = roleId;
          getJsonDataNew();
        }

        if (setLevel == 0) {
          filterReq["isDefaultFilters"] = true;
          filterReq["roleId"] = roleId;
          // getJsonDataNew();
        }
      }
      if (passDate[0].maptoDate !== "" && passDate[0].mapfromDate !== "") {
        filterReq["dateFilter"] = {
          from: passDate[0].mapfromDate + "T00:00:00",
          to: passDate[0].maptoDate + "T23:59:59",
        };
        filterReq["isDefaultFilters"] = false;
        filterReq["roleId"] = roleId;
      }
      let oRequestList = API.post(
        URL.getMapDetailsByIndicator,
        // URL.getUserLocationByServiceQuestionIdWithGlobalFilters,
        filterReq
      );

      // if (setLevel !== undefined) {
      //   oRequestSub = {
      //     communityId: UUID,
      //     country: "MOZ",
      //   };
      // }
      let oRequestList2 = API.post(URL.downloadFile, oRequestSub);
      // .then(({ data }) => {
      // })
      // .catch((e) => {
      //   swal({
      //     title: "Error 404",
      //     text: "Cannot Load Map",
      //     icon: "error",
      //     button: "OK"
      //   })
      //   setLoading(false);
      // });
      let oReqRoleDetails = {
          communityId: UUID,
          roleId: roleId,
        },
        getRoleDetails = API.post(URL.getRoleDetails, oReqRoleDetails);
      let MasterCountyISO = [];
      let MasterDistrictISO = [];
      Promise.all([oRequestList, oRequestList2, getRoleDetails])
        .then(([data, data2, roledetails]) => {
          data = data.data;
          data2 = data2.data;
          if (data.status == 200) {
            let masterLocation = JSON.parse(
              sessionStorage.getItem("masterLocationByCommunityId")
            );

            // if(roledetails?.data?.data?.roleSpecificFilters?.geoLocationFilter == null) {
            //   roledetails.data.data.roleSpecificFilters.geoLocationFilter = []
            // }

            roledetails.data.data.roleSpecificFilters != null &&
              (roledetails.data.data.roleSpecificFilters.geoLocationFilter !=
              null
                ? roledetails.data.data.roleSpecificFilters.geoLocationFilter
                : []
              ).map((location) => {
                Object.keys(masterLocation || []).map((mLocation) => {
                  if (mLocation.includes(Object.keys(location)[0])) {
                    MasterCountyISO.push(mLocation.split("@#")[1]);
                    Object.keys(location[Object.keys(location)[0]] || []).map(
                      (d_loc) => {
                        Object.keys(masterLocation[mLocation] || []).map(
                          (d_master) => {
                            if (d_master.includes(d_loc)) {
                              MasterDistrictISO.push(d_master.split("@#")[1]);
                            }
                          }
                        );
                      }
                    );
                  }
                });
              });
            let tempObj = [];
            let countries = [];
            let totalCount = 0;
            let nearmeData;
            if (data.data.hasOwnProperty("nearmeMapData")) {
              nearmeData = data.data.nearmeMapData.nearmeMapList;
            } else {
              nearmeData = data.data.nearmeMapList;
            }
            if (nearmeData) {
              let obj = Object.keys(nearmeData);
              for (let index = 0; index < obj.length; index++) {
                (nearmeData[obj[index]] || []).map((el) => {
                  let keys = Object.keys(el.regionNearmeList);
                  keys.forEach((x) => {
                    if (typeof el.regionNearmeList[x] === "object") {
                      let countriesKeys = Object.keys(el.regionNearmeList[x]);
                      let filteredCountries = countriesKeys.filter(
                        (e) => e !== "totalCount"
                      );
                      let ototalCount = 0;
                      filteredCountries.forEach((c) => {
                        if (MasterDistrictISO.length > 0) {
                          if (MasterDistrictISO.includes(c))
                            ototalCount =
                              ototalCount + el.regionNearmeList[x][c];
                        }});
                        let objVal =
                          countries.length > 0
                            ? countries.find((f) => f.label === x)
                            : undefined;
                        if (objVal == undefined) {
                          countries.push({
                            label: x,
                            value: ototalCount,
                          });
                        } else {
                          objVal.value += ototalCount;
                        }
                        totalCount += ototalCount;
                        let drillDownKeys = Object.keys(el.regionNearmeList[x]);
                        drillDownKeys.forEach((y) => {
                          if (y != "totalCount") {
                            let objDrillVal =
                              tempObj.length > 0
                                ? tempObj.find((z) => z.label === y)
                                : undefined;
                            if (objDrillVal == undefined) {
                              if (MasterDistrictISO.length > 0) {
                                if (MasterDistrictISO.includes(y))
                                  tempObj.push({
                                    label: y,
                                    value: el.regionNearmeList[x][y],
                                    country: x,
                                  });
                              } else
                                tempObj.push({
                                  label: y,
                                  value: el.regionNearmeList[x][y],
                                  country: x,
                                });
                            } else {
                              objDrillVal.value += el.regionNearmeList[x][y];
                            }
                          }
                        });
                      } else if (el.regionNearmeList[x] === "indicatorName") {
                        setIndicatorName(el.regionNearmeList[x]);
                      } else if (el.regionNearmeList[x] === "indicatorId") {
                        setIndicatorId(el.regionNearmeList[x]);
                      }
                    });
                  }
                );
              }
            }
            tempClist = countries;
            let finalObj = [];
            let total = 0;

            // CODE FOR PERCENTAGE ONLY COUNTRY WISE
            // const uniqueValue = [
            //   ...new Set(tempObj.map((item) => item.country)),
            // ];

            // uniqueValue.forEach((u) => {
            //   let total = 0;
            //   let tempObject = tempObj.filter((x) => x.country === u);
            //   tempObject.forEach((z) => {
            //     total = total + z.value;
            //   });

            //   tempObj.forEach((t) => {
            //     let finalPercentage = Math.round((t.value / total) * 100);
            //     finalObj.push({
            //       label: t.label,
            //       tooltip:`${t.value} (${finalPercentage}%)`,
            //       value: t.value,
            //     });
            //   });
            // });
            // CODE FOR PERCENTAGE ONLY COUNTRY WISE

            // CODE FOR PERCENTAGE ENTIRE COMMUNITY WISE
            tempObj.forEach((z) => {
              total = total + z.value;
            });

            tempObj.forEach((t) => {
              let finalPercentage = Math.round((t.value / total) * 100);
              finalObj.push({
                country: t.country,
                label: t.label,
                tooltip: `${t.value} (${finalPercentage}%)`,
                value: t.value,
              });
            });
            countries.sort(function (a, b) {
              return a.value - b.value;
            });
            // CODE FOR PERCENTAGE ENTIRE COMMUNITY WISE
            setCountryList(countries);
            drillDownDataVariable = finalObj;

            if (countries.length > 0) {
              let val = Math.ceil(countries[countries.length - 1].value / 4);
              setLegendTotal(countries[countries.length - 1].value);
              setSmallestLegend(val);
            } else {
              setLegendTotal(0);
              setSmallestLegend(0);
            }
            setLoading(false);
            if (data2 && data2.data) {
              let path = data2.data.path.substring(
                data2.data.path.lastIndexOf("/") + 1
              );
              if (
                MasterCountyISO.length > 0 ||
                (oRequest.globalFilters &&
                  oRequest.globalFilters.locationFilters &&
                  oRequest.globalFilters.locationFilters.province &&
                  oRequest.globalFilters.locationFilters.province.length > 0)
              ) {
                // path  = MasterCountyISO[0]
                if (MasterCountyISO.length) path = MasterCountyISO[0];
                else if (countries.length > 0) path = countries[0].label;
                let finalPath = `${URL.baseUrl}/test/shapes/global/${path}`;
                let e = {
                  target: {
                    feature: {
                      properties: {
                        iso_a3: path,
                      },
                    },
                  },
                };
                console.log("finalPath", finalPath);
                getJsonFromUrlAsync(finalPath, false, e);
                setisoData(path);

                //setisoDataCode(e.target.feature.properties.iso_a3);
                isoDataCode = path;

                getJsonData();

                // mapDrilldown(e);
              } else {
                let finalPath = `${URL.baseUrl}/test/shapes/global/${path}`;
                getJsonFromUrlAsync(finalPath, false);
              }
            } else {
              swal({
                title: "Error 404",
                text: "Cannot Load Map",
                icon: "error",
                button: "OK",
              });
            }
          }
        })
        .catch((e) => {
          setLoading(false);
        });
    }
  };

  useEffect(() => {
    //console.log(UUID);
    let oData = JSON.parse(localStorage.getItem(`worldJson_${UUID}`));
    //console.log(oData);
    if (oData) {
      let province = (
        <>
          <GeoJSON
            key={Math.random() * 999}
            data={oData}
            style={(e) => mapGeoJsonStyle(e)}
            onEachFeature={onEachFeature}
          >
            <MapReferenceDistrictGeoJson />
          </GeoJSON>
          <LegendControl
            lowscale={rangeScalesLow}
            highscale={rangeScalesHigh}
          />
        </>
      );
      setprovincemap(province);
    }
  }, [geojsonFile, jsonObj]);

  useEffect(() => {
    if (
      raisedCaseLocationReducer?.location &&
      raisedCaseLocationReducer?.caseId
    ) {
      setShowMarker(true);
      let requestOptions = {
        caseId: raisedCaseLocationReducer?.caseId,
        languageId: raisedCaseLocationReducer?.languageId,
        selectedLanguage: languageId,
      };
      setLoading(true);
      API.post(URL.CaseDetailUrl, requestOptions)
        .then(({ data }) => {
          setRealTimeCaseDetail(data.data);
          setLoading(false);
        })
        .catch((error) => {
          setLoading(false);
        });
    }
  }, [raisedCaseLocationReducer]);

  // Needs to re-develop this code. Commeting to avoid error in console
  // Use when you need to play the map, avoid for multiple reload
  // useEffect(() => {
  //   let counter = 0;
  //   const interval = setInterval(() => {
  //     if (!yearArr[counter]) {
  //       setplayMap((prev) => !prev);
  //       clearInterval(interval);
  //     }
  //     handleYearChange(yearArr[counter]);
  //   }, 5000);

  //   return () => {
  //     clearInterval(interval);
  //   };
  // }, [playMap]);

  useEffect(() => {
    if (mapRefData && mapReference) {
      var textFunction = function (value) {
        return {
          text: value,
          style: {
            fill: "#000",
            "font-size": "7px",
          },
        };
      };
      var markerOptions = {
        recordsField: null,
        locationMode: L.LocationModes.LATLNG,
        latitudeField: "lat",
        longitudeField: "lng",
        displayOptions: {
          value: {
            displayName: "abc",
            //radius: radiusFunction,
            text: textFunction,
          },
        },
        layerOptions: {
          numberOfSides: 50,
          radius: 1,
          weight: 0,
          color: "#fff",
          opacity: 0,
          stroke: true,
          fillOpacity: 0.1,
          dropShadow: false,
          gradient: false,
        },
      };
      var dataLayer = new L.DataLayer(mapRefData, markerOptions).addTo(
        mapReference
      );
    }
  }, [mapRefData, mapRefInfo]);

  useEffect(() => {
    if (jsonFlag) {
      distrcitData.map((i) => {
        Object.keys(i).map((j, k) => {
          if (indicatorChange && j == indicatorChange.value) {
            setmapIndicatorValue(i[j]);
          }
        });
      });
      setmapcounter((prev) => prev + 1);
    } else {
      tootldata.map((i) => {
        Object.keys(i).map((j, k) => {
          if (indicatorChange && j == indicatorChange.value) {
            setmapIndicatorValue(i[j]);
          }
        });
      });
      setmapcounter((prev) => prev + 1);
    }
  }, [indicatorChange, jsonFlag]);

  // const mapLoadingCompleted = () => {
  //   setTimeout(() => {
  //     setShowMarker(false);
  //   }, 10000);
  // };

  const getJsonFromUrlAsync = async (url, flag, e) => {
    try {
      //console.log(UUID);
      let oData = JSON.parse(localStorage.getItem(`worldJson_${UUID}`));
      //console.log(oData);
      if (oData && flag === false) {
        setgeojsonFile(oData);
        jsonObj = oData;
      } else if (flag) {
        const response = await fetch(url);
        const responseJson = await response.json();

        let obj = {
          type: "FeatureCollection",
          crs: {
            type: "name",
            properties: { name: "urn:ogc:def:crs:OGC:1.3:CRS84" },
          },
          features: [],
        };
        responseJson.features.forEach((x) => {
          if (!flag) {
            tempClist.forEach((c) => {
              //if (x.properties.NAME_1 === c.label) {
              if (x.properties.iso_a3 === c.label) {
                // Changed logic to read from ISO CODE
                return obj.features.push(x);
              }
            });
          } else {
            drillDownDataVariable.forEach((c) => {
              // if (x.properties.NAME_1 === c.label) {
              return obj.features.push(x);
              // }
            });
          }
        });

        if (obj.features.length > 0) {
          //let data = _.filter(drillDownData,{"country":isoDataName})
          let data = _.filter(drillDownDataVariable, { country: isoDataCode }); // Changed logic to read from ISO CODE

          //console.log(isoDataName,data)
          data.sort(function (a, b) {
            return a.value - b.value;
          });

          let smallestLegend =
            data[data.length - 1].value / 4 < 1
              ? 1
              : data[data.length - 1].value / 4;

          setLegendTotal(data[data.length - 1].value);
          setSmallestLegend(parseInt(smallestLegend));
          console.log("legen3",parseInt(smallestLegend),data)
          setgeojsonFile(obj);
          jsonObj = obj;
        }
      } else {
        const response = await fetch(url);
        const responseJson = await response.json();

        let obj = {
          type: "FeatureCollection",
          crs: {
            type: "name",
            properties: { name: "urn:ogc:def:crs:OGC:1.3:CRS84" },
          },
          features: [],
        };

        let availableShapes = localStorage.getItem(`worldJson_${UUID}`);
        //console.log("flag", flag);

        responseJson.features.forEach((x) => {
          if (!flag || availableShapes === null) {
            //console.log("country");
            tempClist.forEach((c) => {
              //if (x.properties.NAME_1 === c.label) {
              if (x.properties.iso_a3 === c.label) {
                // Changed logic to read from ISO CODE
                return obj.features.push(x);
              }
            });
          } else {
            drillDownDataVariable.forEach((c) => {
              //if (x.properties.NAME_1 === c.label) {
              if (x.properties.iso_a3 === c.label) {
                // Changed logic to read from ISO CODE
                return obj.features.push(x);
              }
            });
          }
        });

        //console.log(responseJson);
        //console.log(obj);

        if (obj.features.length > 0) {
          if (flag === false) {
            // if (localStorage.getItem(`worldJson_${UUID}`) !== null) {
            //   localStorage.removeItem(`worldJson_${UUID}`);
            // }
            //console.log(UUID);
            //console.log(obj);
            localStorage.setItem(`worldJson_${UUID}`, JSON.stringify(obj));
          }
          setgeojsonFile(obj);
          jsonObj = obj;
        }
      }
      setmapcounter((prev) => prev + 1);
      // setTimeout(() => {
      //   setLoading(false);
      // }, 1000);
    } catch (error) {
      const errorObj = {
        component: "Dashboardmapclone",
        method: "getJsonFromUrlAsync",
        error: error,
      };
      logError(errorObj);
    }
  };

  const mapGeoJsonStyle = (feature, scalelow, scalehigh) => {
    let val =
      countryList.length > 0
        ? countryList.find((x) => x.label === feature.properties.iso_a3)
        : undefined;

    // Changed logic to read from ISO CODE
    let drillData = isoData
      ? drillDownDataVariable.find((x) => x.label === feature.properties.iso_a3)
      : // ? drillDownData.find((x) => x.label.includes((feature.properties.NAME_1).slice(0, 3)))
        undefined;
    if (val != undefined && drillData == undefined) {
      return {
        fillColor: getMapColor(val.value, scalelow, scalehigh),
        weight: 0.7,
        opacity: 1,
        color: "#808080",
        //dashArray: "3",
        fillOpacity: 0.8,
        fontSize: "12px",
      };
    } else if (drillData != undefined) {
      //console.log(drillDownData);
      return {
        fillColor: getMapColor(drillData.value, scalelow, scalehigh),
        weight: 0.7,
        opacity: 1,
        color: "#808080",
        //dashArray: "3",
        fillOpacity: 0.8,
        fontSize: "12px",
      };
    } else {
      return {
        fillColor: "#999999",
        weight: 0.7,
        opacity: 1,
        color: "#808080",
        //dashArray: "3",
        fillOpacity: 1,
        fontSize: "12px",
      };
    }
  };

  // previous function

  // const LegendControl = (props) => {
  //   const legend = useMemo(
  //     () => (
  //       <div
  //         className="maplegend"
  //         style={{ background: "rgba(0, 0, 0, 0.3)", color: "#fff" }}
  //       >
  //         {smallestLegend != 0 ? (
  //           legendTotal > 7 ? (
  //             <ListGroup vertical>
  //               <ListGroupItem className="listGroupItems lastitem">
  //                 <i
  //                   className="fa fa-circle fs-12px mr-2"
  //                   style={{ color: "#0a3030" }}
  //                 ></i>
  //                 {smallestLegend + smallestLegend + smallestLegend} -{" "}
  //                 {legendTotal}
  //               </ListGroupItem>
  //               <ListGroupItem className="listGroupItems lastitem">
  //                 <i
  //                   className="fa fa-circle fs-12px mr-2"
  //                   style={{ color: "#0a4a4a" }}
  //                 ></i>
  //                 {smallestLegend + smallestLegend}-
  //                 {smallestLegend + smallestLegend + smallestLegend - 1}
  //               </ListGroupItem>
  //               <ListGroupItem className="listGroupItems lastitem">
  //                 <i
  //                   className="fa fa-circle fs-12px mr-2"
  //                   style={{ color: "#008080" }}
  //                 ></i>
  //                 {smallestLegend}-{smallestLegend + smallestLegend - 1}
  //               </ListGroupItem>
  //               <ListGroupItem className="listGroupItems lastitem">
  //                 <i
  //                   className="fa fa-circle fs-12px mr-2"
  //                   style={{ color: "#95e9e9" }}
  //                 ></i>
  //                 1 - {smallestLegend > 0 ? smallestLegend - 1 : 0}
  //               </ListGroupItem>
  //               <ListGroupItem className="listGroupItems lastitem">
  //                 <i
  //                   className="fa fa-circle fs-12px mr-2"
  //                   style={{ color: "#8e8e8e" }}
  //                 ></i>
  //                 0
  //               </ListGroupItem>
  //             </ListGroup>
  //           ) : (
  //             <ListGroup>
  //               <ListGroupItem className="listGroupItems lastitem">
  //                 <i
  //                   className="fa fa-circle fs-12px mr-2"
  //                   style={{ color: "#95e9e9" }}
  //                 ></i>
  //                 0 - {smallestLegend > 0 ? legendTotal : 0}
  //               </ListGroupItem>
  //             </ListGroup>
  //           )
  //         ) : (
  //           <ListGroup>
  //             <ListGroupItem className="listGroupItems lastitem">
  //               <i
  //                 className="fa fa-circle fs-12px mr-2"
  //                 style={{ color: "#95e9e9" }}
  //               ></i>
  //               0 - {smallestLegend > 0 ? legendTotal : 0}
  //             </ListGroupItem>
  //           </ListGroup>
  //         )}
  //       </div>
  //     ),
  //     [smallestLegend, legendTotal]
  //   );

  //   if (smallestLegend <= 0) {
  //     console.log("idhar")
  //     return (
  //       <div className="leaflet-bottom leaflet-right">
  //         <div className="leaflet-control leaflet-bar"></div>
  //       </div>
  //     );
  //   }
  //   return (
  //     <div className="leaflet-bottom leaflet-right">
  //       <div className="leaflet-control leaflet-bar">{legend}</div>
  //     </div>
  //   );
  // };

  const LegendControl = (props) => {
    const legend = useMemo(
      () => (
        <div
          className="maplegend"
          style={{ background: "rgba(0, 0, 0, 0.3)", color: "#fff" }}
        >
          {smallestLegend != 0 ? (
            legendTotal > 7 ? (
              <div className="row mt-11px">
                <div className="col-12 pr-0px pl-6px border-right-grey">
                  <p className="statsmonth">{t("Challenges Reported")}</p>
                </div>
                <div className="col-12 maplegendmain">
                  <a href="#">
                    <i className="fas fa-circle greenbg"></i> 0
                  </a>
                  <a href="#">
                    <i className="fas fa-circle greenbgfirst"></i> 1 -{" "}
                    {smallestLegend > 0 ? smallestLegend - 1 : 0}
                  </a>
                  <a href="#">
                    <i className="fas fa-circle greenbgsecond"></i>{" "}
                    {smallestLegend}-{smallestLegend + smallestLegend - 1}
                  </a>
                  <a href="#">
                    <i className="fas fa-circle greenbgthird"></i>{" "}
                    {smallestLegend + smallestLegend}-
                    {smallestLegend + smallestLegend + smallestLegend - 1}
                  </a>
                  <a href="#">
                    <i className="fas fa-circle greenbgfourth"></i>{" "}
                    {smallestLegend + smallestLegend + smallestLegend} -{" "}
                    {legendTotal}
                  </a>
                </div>
              </div>
            ) : (
              // <ListGroup>
              //   <ListGroupItem className="listGroupItems lastitem">
              //     <i
              //       className="fa fa-circle fs-12px mr-2"
              //       style={{ color: "#95e9e9" }}
              //     ></i>
              //     0 - {smallestLegend > 0 ? legendTotal : 0}
              //   </ListGroupItem>
              // </ListGroup>
              <div className="row mt-11px">
                <div className="col-12 pr-0px pl-6px border-right-grey">
                  <p className="statsmonth">{t("Challenges Reported")}</p>
                </div>
                <div className="col-12 maplegendmain">
                  <a href="#">
                    <i className="fas fa-circle greenbgzero"></i>0 -{" "}
                    {smallestLegend > 0 ? legendTotal : 0}
                  </a>
                </div>
              </div>
            )
          ) : (
            // <ListGroup>
            //   <ListGroupItem className="listGroupItems lastitem">
            //     <i
            //       className="fa fa-circle fs-12px mr-2"
            //       style={{ color: "#95e9e9" }}
            //     ></i>
            //     0 - {smallestLegend > 0 ? legendTotal : 0}
            //   </ListGroupItem>
            // </ListGroup>
            <div className="row mt-11px">
              <div className="col-12 pr-0px pl-6px border-right-grey">
                <p className="statsmonth">{t("Challenges Reported")}</p>
              </div>
              <div className="col-12 maplegendmain">
                <a href="#">
                  <i className="fas fa-circle greenbgzero"></i>0 -{" "}
                  {smallestLegend > 0 ? legendTotal : 0}
                </a>
              </div>
            </div>
          )}
        </div>
      ),
      [smallestLegend, legendTotal]
    );

    if (smallestLegend <= 0) {
      // console.log("idhar")
      return (
        <div className="leaflet-bottom leaflet-right">
          <div className="leaflet-control leaflet-bar"></div>
        </div>
      );
    }
    return (
      <div className="leaflet-bottom leaflet-right">
        <div className="leaflet-control leaflet-bar">{legend}</div>
      </div>
    );
  };

  const yearDropdownToggle = () => {
    setisYearDropdownOpen((prev) => !prev);
  };

  const handleYearChange = (val) => {
    setselectedYear(val);
    setmapcounter((prev) => prev + 1);
  };

  const handlePlayClick = () => {
    let counter = 0;
    let interval = null;

    yearArr.reverse();
    setplayMap((prev) => !prev);
    interval = setInterval(() => {
      if (!yearArr[counter]) {
        setplayMap((prev) => !prev);
        clearInterval(interval);
      } else {
        handleYearChange(yearArr[counter]);
        counter++;
      }
    }, 1000);
  };

  const YearlySlider = () => {
    return (
      <div className="leaflet-bottom leaflet-left">
        <div className="leaflet-control leaflet-bar">
          <Row>
            <Col>
              <Dropdown isOpen={isYearDropdownOpen} toggle={yearDropdownToggle}>
                <DropdownToggle caret>{selectedYear}</DropdownToggle>
                <DropdownMenu container="body">
                  {yearArr.map((ele, ind) => (
                    <DropdownItem
                      key={ind}
                      onClick={(e) => handleYearChange(ele)}
                    >
                      {ele}
                    </DropdownItem>
                  ))}
                </DropdownMenu>
              </Dropdown>
            </Col>
            <Button size="sm" onClick={() => handlePlayClick()}>
              {playMap ? (
                <i className="fas fa-pause"></i>
              ) : (
                <i className="fas fa-play"></i>
              )}
            </Button>
          </Row>
        </div>
      </div>
    );
  };

  const getMapColor = (value, scalelow, scalehigh) => {
    let returnColor = "#02FEBB";
    if (legendTotal <= 7) return returnColor;
    let lowScale = [
      0,
      smallestLegend,
      smallestLegend + smallestLegend,
      smallestLegend + smallestLegend + smallestLegend,
    ];
    let highScale = [
      smallestLegend - 1,
      smallestLegend + smallestLegend - 1,
      smallestLegend + smallestLegend + smallestLegend - 1,
      legendTotal,
    ];
    let colorScale = colorScales;
    if (value !== undefined && value !== -1) {
      value = Number(value);
      if (value > highScale[highScale.length - 1]) {
        returnColor = colorScale[colorScale.length - 1];
      } else {
        for (var i = 0; i < lowScale.length; i++) {
          if (value >= lowScale[i] && value <= highScale[i]) {
            returnColor = colorScale[i];
            break;
          }
          if (value < lowScale[i]) {
            returnColor = colorScale[i];
            break;
          }
        }
      }
    }
    return returnColor;
  };

  const mapDrilldown = (e) => {
    console.log("event", e);
    console.log("drill function called")
    // setMapLevel(mapLevel + 1);
    //setisoData(e.target.feature.properties.NAME_1);

    setTimeout(() => {
      setisoData(e.target.feature.properties.iso_a3);

      //setisoDataCode(e.target.feature.properties.iso_a3);
      isoDataCode = e.target.feature.properties.iso_a3;
      // isoDataName = e.target.feature.properties.NAME_1;
      getJsonData();

      return;
    }, 1000);
  };

  const onEachFeature = (feature, layer) => {
    if (layer) layer.remove();
    let val =
      countryList.length > 0
        ? countryList.find((x) => x.label === feature.properties.iso_a3) // Changed logic to read from ISO CODE
        : undefined;
    let drillData = isoData
      ? // ? drillDownData.find((x) => x.label.includes((feature.properties.NAME_1).slice(0, 3)))
        drillDownDataVariable.find((x) => x.label === feature.properties.iso_a3) // Changed logic to read from ISO CODE
      : undefined;

    // console.log('onEachFeature>>', drillData,val,drillDownData,countryList,feature.properties.NAME_1,feature.properties)
    if (val != undefined && drillData == undefined) {
      if (
        featuredata.length > 0 &&
        featuredata &&
        featuredata[featureIndex] &&
        !featuredata[featureIndex][selectedYear]
      ) {
        return null;
      }

      let toolindex = 0;
      if (indicatorChange && indicatorChange.value) {
        tootldata.map((t, i) => {
          for (const [key, value] of Object.entries(t)) {
            if (key == indicatorChange.value) {
              toolindex = i;
            }
          }
        });
      }

      let featuredata1 = [];
      if (mapIndicatorValue.length > 0) {
        featuredata1 = [...mapIndicatorValue];
      } else {
        featuredata1 =
          tootldata[toolindex][
            (indicatorChange && indicatorChange.value) || "T1"
          ];
      }

      if (feature.properties && feature.properties.NAME_1) {
        let toolTipContent = `<b>${t(
          feature.properties.NAME_1
        )}</b><b></b><br><span>${t("Reported challenges")} : ${
          val.value
        }</span>`;
        layer.bindTooltip(toolTipContent, {
          direction: "auto",
          sticky: true,
        });

        layer.on({
          click: function (e) {
            mapDrilldown(e); // commented for Migrant TB
          },
          dblclick: function (e) {},
        });
      }
    } else if (drillData != undefined) {
      if (
        featuredata.length > 0 &&
        featuredata &&
        featuredata[featureIndex] &&
        !featuredata[featureIndex][selectedYear]
      ) {
        return null;
      }

      let toolindex = 0;
      if (indicatorChange && indicatorChange.value) {
        tootldata.map((t, i) => {
          for (const [key, value] of Object.entries(t)) {
            if (key == indicatorChange.value) {
              toolindex = i;
            }
          }
        });
      }

      let featuredata1 = [];
      if (mapIndicatorValue.length > 0) {
        featuredata1 = [...mapIndicatorValue];
      } else {
        featuredata1 =
          tootldata[toolindex][
            (indicatorChange && indicatorChange.value) || "T1"
          ];
      }

      if (feature.properties && feature.properties.NAME_1) {
        // let toolTipContent = `<b></b><br><b>${feature.properties.NAME_1} : ${drillData.tooltip}</b>`;
        let toolTipContent = `<b>${t(
          feature.properties.NAME_1
        )}</b><b></b><br><span>${t("Reported challenges")} : ${
          drillData.tooltip
        }</span>`;
        layer.bindTooltip(toolTipContent, {
          direction: "auto",
          sticky: true,
        });

        layer.on({
          click: function (e) {
            mapDrilldown(e); // commented for Migrant TB
          },
          dblclick: function (e) {},
        });
      }
    } else {
      if (feature.properties && feature.properties.NAME_1) {
        let toolTipContent = `<b>${t(
          feature.properties.NAME_1
        )}</b><b></b><br><span>${t("Reported challenges")} : N/A</span>`;
        layer.bindTooltip(toolTipContent, {
          direction: "auto",
          sticky: true,
        });
      }
    }
  };

  const MapReferenceGeoJson = () => {
    const map = useMap();
    setMapReference(map);
    var layerFeatureJSON = L.geoJson(geoJson);
    var mapCentroid = layerFeatureJSON.getBounds();
    map.fitBounds(mapCentroid);
    return null;
  };

  useEffect(() => {
    if (setLevel == 1) {
      getJsonData();
    }
  }, [setLevel]);

  const resetMap = (e) => {
    e.preventDefault();
    setMapLevel(0);
    getMapData();
  };

  const MapReferenceDistrictGeoJson = () => {
    const map = useMap();
    var layerFeatureJSON = L.geoJson(geojsonFile);
    var mapCentroid = layerFeatureJSON.getBounds();
    map.fitBounds(mapCentroid);
    return null;
  };

  const toggleMapSize = (e) => {
    e.preventDefault();
    toggleWidth();
    var data = [
      { lat: 47.339288, lng: 28.981934, value: "Andaman and Nicobar" },
    ];
    setTimeout(function () {}, 510);

    return null;
  };

  // useEffect(() => {
  //   if(dataLevel !== undefined){
  //     if(dataLevel == 1){
  //       getJsonData()
  //     }
  //   }
  // },[dataLevel])

  // this function used for advance overview pdf map
  const getJsonDataNew = () => {
    let oRequest = {};
    // setLevel is a prop pass from advance overview report
    oRequest = {
      communityId: UUID,
      country: conIsoCode,
    };
    // console.log("calling: ", mapLevel, oRequest);
    //setLoading(true);
    API.post(URL.downloadFile, oRequest)
      .then(({ data }) => {
        // console.log("working");
        if (data && data.data && data.data.path) {
          let path = data.data.path.substring(
            data.data.path.lastIndexOf("/") + 1
          );
          // console.log("AfinalPath", path);
          // let finalPath = `${URL.baseUrl}/test/shapes/global/${path}`;
          // getJsonFromUrlAsync(finalPath, false);
          let finalPath = `${URL.baseUrl}/test/shapes/global/${path}`;
          let e = {
            target: {
              feature: {
                properties: {
                  iso_a3: conIsoCode,
                },
              },
            },
          };
          mapDrilldown(e);
          // console.log("newfinalPath", finalPath);
          // add here
          // getJsonFromUrlAsync(finalPath, true,e);
          // setmapcounter((prev) => prev + 1)
        }
        // dispatch(setStoreImageURL(true))
      })
      .catch((e) => {
        swal({
          title: "Something went wrong.",
          text: e.data.message,
          icon: "error",
          button: "OK",
        });
      });
  };

  const getJsonData = () => {
    let oRequest = {};
    // setLevel is a prop pass from advance overview report

    // oRequest = {
    //   communityId: UUID,
    //   country: isoDataCode,
    // };
    // console.log("mapLevel",mapLevel)
    if (mapLevel >= 1) {
      oRequest = {
        communityId: UUID,
        district: isoDataCode,
      };
    } else {
      oRequest = {
        communityId: UUID,
        country: isoDataCode,
      };
    }

    // console.log("Drilldown_Level: ", mapLevel, oRequest);
    // console.log(oRequest);
    //setLoading(true);
    API.post(URL.downloadFile, oRequest)
      .then(({ data }) => {
        // console.log("added file",data)
        if (data && data.data && data.data.path) {
          let path = data.data.path.substring(
            data.data.path.lastIndexOf("/") + 1
          );
          let finalPath = `${URL.baseUrl}/test/shapes/global/${path}`;
          getJsonFromUrlAsync(finalPath, true);
        }
      })
      .catch((e) => {
        swal({
          title: "Something went wrong.",
          text: e.data.message,
          icon: "error",
          button: "OK",
        });
        //setLoading(false);
      });

    // let oRequest = {
    //   communityId: UUID,
    //   country: isoDataCode,
    // };
  };

  const getIcon = () => {
    let greenMarker =
      "https://res.cloudinary.com/digz7clcj/image/upload/v1695639707/icons/greenMarker.svg";
    return L.icon({
      iconSize: [20, 20],
      shadowSize: [20, 20],
      iconUrl: greenMarker,
    });
  };

  return (
    <>
      {/* <Loader isLoading={loading} /> */}
      {loading == true ? (
        <Chartloader />
      ) : (
        <>
          <MapContainer
            key={Math.random() * 999}
            style={{
              height: "320px",
              background: "rgba(0, 0, 0, 0.0)",
              zIndex: "10",
            }}
            // center={mapDefaultCenter}
            defaultCenter={getDefaultValue()}
            zoom={mapDefaultZoom}
            minZoom={parseInt(mapDefaultZoom) - 5}
            maxZoom={parseInt(mapDefaultZoom) + 5}
            scrollWheelZoom={false}
            // whenReady={mapLoadingCompleted()}
          >
            {/* <TileLayer url="https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png" /> */}
            <TileLayer url="https://{s}.tile.openstreetmap.de/{z}/{x}/{y}.png" />

            {/* commeting to redevelop below code */}
            {/* {getCaseLocation && !showMarker ? <Marker key='markerMap' position={getCaseLocation}></Marker> : ''} */}

            {getCaseLocation !== null && showMarker && realTimeCaseDetail && (
              <Marker
                key="markerMap"
                position={getCaseLocation}
                icon={getIcon()}
              >
                <Popup>
                  <div className="facilityDetailsInsideDiv mt-3 text-capitalize">
                    <p>
                      Case Responder Id:{" "}
                      {realTimeCaseDetail.caseStatus.caseResponderId}
                    </p>
                    <p>Service Name: {realTimeCaseDetail.serviceName}</p>
                  </div>
                </Popup>
              </Marker>
            )}

            {geojsonFile != null && provincemap && (
              <>
                <GeoJSON
                  key={Math.random() * 999}
                  data={geojsonFile}
                  style={mapGeoJsonStyle}
                  onEachFeature={onEachFeature}
                >
                  <MapReferenceDistrictGeoJson />
                </GeoJSON>
                <LegendControl />
              </>
            )}

            {jsonFlag == false && mapIndicatorValue && districtmap && (
              <>
                <GeoJSON
                  key={Math.random() * 999}
                  data={geoJson}
                  style={mapGeoJsonStyle}
                  onEachFeature={onEachFeature}
                >
                  <MapReferenceGeoJson />
                </GeoJSON>
                <LegendControl />
              </>
            )}

            <FullscreenControl position="topleft" />

            {/* <YearlySlider /> */}
            {/* <div>1</div> */}
          </MapContainer>

          <div className="reset-top leaflet-top leaflet-left">
            <div className="leaflet-top leaflet-left" style={{ width: "95px" }}>
              <div className="leaflet-control leaflet-bar">
                <div
                  className="resetButton"
                  onClick={resetMap}
                  style={{
                    left: "9px",
                    position: "relative",
                    background: "#1d2028 !important",
                    borderColor: "#fff !important",
                    color: "#fff !important",
                  }}
                >
                  <i className="fas fa-sync-alt"></i>
                </div>
              </div>
            </div>
          </div>
        </>
      )}
    </>
  );
};

const mapStateToProps = ({
  communityData,
  selectedLang,
  globalFilters,
  raisedCaseLocationReducer,
}) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
    roleName: communityData.roleName,
    globalFilters: globalFilters,
    roleId: communityData.roleId ? communityData.roleId : "",
    raisedCaseLocationReducer,
  };
};

export default connect(mapStateToProps, null)(Dashboardmapclone);
