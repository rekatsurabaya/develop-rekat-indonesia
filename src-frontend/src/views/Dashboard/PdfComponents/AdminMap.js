import React, { useEffect, useState, useMemo, useRef } from "react";
import {
  MapContainer,
  TileLayer,
  GeoJSON,
  useMap,
  Marker,
  Popup,
} from "react-leaflet";
import API from "../../../services";
import * as URL from "../../../services/urls";
import { connect, useDispatch, useSelector } from "react-redux";
import swal from "sweetalert";
import { defaultCenter } from "../../../data/mapconfig";
import L from "leaflet";
import imgurl from "../../../assets/images/imgurl";
import { tootldata } from "../config";
import { useTranslation } from "react-i18next";
import { logError } from "../../../helper/auth";
import { Alert } from "reactstrap";
import { DashboardOverviewPageUtils } from "../Utils/DashboardOverviewPageUtils";
import Chartloader from "./Chartloader";
import { setDownlaodClmPdf } from "../../../actions";

var _ = require("underscore");

require("leaflet-dvf/dist/css/dvf.css");
let DefaultIcon = L.icon({
  iconSize: [20, 20],
  shadowSize: [20, 20],
  iconUrl: imgurl.midImg,
});

L.Marker.prototype.options.icon = DefaultIcon;
let jsonFlag = false;
let jsonObj = null;
let isoDataCode = "";
let isoDataName = "";
// let drillDownDataVariable = [];

function AdminMap({
  gpsData,
  conIsoCode,
  raisedCaseLocationReducer,
  indicatorFilter,
  passDate,
  datacountry,
  dataprovince,
  setLevel,
  indicatorChange = [],
  requestData,
  globFlag,
}) {
  const [geojsonFile, setgeojsonFile] = useState(null);
  const [isoData, setisoData] = useState(null);
  const [mapDefaultZoom, setMapZoom] = useState(6);
  const [showMarker, setShowMarker] = useState(false);
  const [realTimeCaseDetail, setRealTimeCaseDetail] = useState(null);
  const [countryList, setCountryList] = useState([]);
  const [smallestLegend, setSmallestLegend] = useState(0);
  const [legendTotal, setLegendTotal] = useState(0);
  const [featuredata, setfeaturedata] = useState([]);
  const [featureIndex, setfeatureIndex] = useState(0);
  const [selectedYear, setselectedYear] = useState("2022");
  const [mapIndicatorValue, setmapIndicatorValue] = useState([]);
  const [t] = useTranslation();
  const [mapLevel, setMapLevel] = useState(0);
  const [loading, setLoading] = useState(false);
  const [allLangFilter, setAllLangFilter] = useState([]);
  const [unmappedCount, setUnmappedCount] = useState(null);
  const [drillDownDataVariable, setDrillDownDataVariable] = useState([]);
  const [emptyData, setEmptyData] = useState(0);

  let tempClist = [];
  const [mapcounter, setmapcounter] = useState(0);
  const UUID = useSelector((state) => state.communityData.communityId);
  const languageId = useSelector((state) => state.selectedLang.languageId);
  const roleName = useSelector((state) =>
    state.communityData.roleName ? state.communityData.roleName : ""
  );
  const communityData = useSelector((state) => state.communityData);
  const languageList = useSelector((state) =>
    state.communityData.communityLanguageLinking
      ? state.communityData.communityLanguageLinking
      : []
  );
  const roleId = useSelector((state) =>
    state.communityData.roleId ? state.communityData.roleId : ""
  );
  const globalFilters = useSelector((state) => state.globalFilters);
  const prevFormDateRef = useRef();
  const prevToDateRef = useRef();
  const prevDataprovinceRef = useRef();
  const prevDataGpsLocation = useRef();
  const dispatch = useDispatch();
  let isoDataCode = "";

  useEffect(() => {
    let oData = JSON.parse(localStorage.getItem(`worldJson_${UUID}`));
    if (
      conIsoCode != "" &&
      (setLevel !== prevFormDateRef.current ||
        passDate[0].mapfromDate !== prevFormDateRef.current ||
        indicatorFilter ||
        dataprovince[0] !== prevDataprovinceRef.current)
    ) {
      getMapData(conIsoCode, {});
    }
  }, [conIsoCode, setLevel, indicatorFilter, passDate[0].maptoDate, gpsData]);

  useEffect(() => {
    if (Object.keys(requestData).length > 0) {
      getMapData(conIsoCode, requestData);
    }
  }, [requestData]);

  useEffect(() => {
    if (gpsData) {
      DashboardOverviewPageUtils.removeCachedKeyLapLocationFromLocalStorage();
      // getMapData(conIsoCode); // IN-6381 - Comment this line because of unnecessary API call are fired
    }
  }, [gpsData]);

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

  useEffect(() => {
    if (drillDownDataVariable.length > 0) {
      getJsonDataNew(conIsoCode);
    }
  }, [conIsoCode, drillDownDataVariable]);

  const getMapData = (checkCountryISo, globalFilterObj) => {
    let oRequest;
    setMapLevel(0);
    setDrillDownDataVariable([]);
    setLoading(true);

    if (Object.keys(globalFilterObj).length > 0) {
      oRequest = {
        communityId: UUID,
        userSpecificData: true,
        isDefaultFilters: false,
        ...globalFilterObj,
      };
    } else {
      oRequest = {
        communityId: UUID,
        userSpecificData: true,
        isDefaultFilters: true,
      };
    }

    let filterReq = {
      communityId: UUID,
      indicatorQuestionsMapping: indicatorFilter ? indicatorFilter : [],
      locationFilters: {},
      dateFilter: {},
      ...oRequest,
    };
    if (
      datacountry !== undefined &&
      UUID == "f4399405dc48e9bf94bd06b3f06bbe2f"
    ) {
      if (!datacountry.includes("World")) {
        let d = {
          country: datacountry,
        };
        filterReq["locationFilters"] = d;
      }
    }

    if (
      setLevel !== undefined &&
      dataprovince !== undefined &&
      datacountry !== undefined
    ) {
      if (setLevel == 1) {
        let d = {
          province: dataprovince,
          country: datacountry,
        };
        filterReq["locationFilters"] = d;
        filterReq["isDefaultFilters"] = false;
        filterReq["roleId"] = roleId;
        getJsonDataNew(checkCountryISo);
      }

      if (setLevel == 0) {
        filterReq["roleId"] = roleId;
        // getJsonDataNew(checkCountryISo);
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

    let gpsVal =
      gpsData.value == "all" ? null : gpsData.value == "gps" ? true : false;
    filterReq["gpsFlag"] = gpsVal;
    filterReq["globFlag"] = globFlag;
    let oRequestList = API.post(
      URL.getUserLocationForHighChartByServiceIndicator,
      // URL.getUserLocationByServiceQuestionIdWithGlobalFilters,
      filterReq
    );

    // if (setLevel !== undefined) {
    //   oRequestSub = {
    //     communityId: UUID,
    //     country: "MOZ",
    //   };
    // }
    let oRequestSub = {
      communityId: UUID,
      country: checkCountryISo,
      isDefaultFilters: true,
    };
    let oRequestList2 = DashboardOverviewPageUtils.getApiResponseInLocalStorage(
      URL.downloadFile
    )
      ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.downloadFile
        )
      : API.post(URL.downloadFile, oRequestSub);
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
      getRoleDetails = DashboardOverviewPageUtils.getApiResponseInLocalStorage(
        URL.getRoleDetails
      )
        ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
            URL.getRoleDetails
          )
        : API.post(URL.getRoleDetails, oReqRoleDetails);
    let MasterCountyISO = [];
    let MasterDistrictISO = [];
    Promise.all([oRequestList, oRequestList2, getRoleDetails])
      .then(([data, data2, roledetails]) => {
        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getUserLocationForHighChartByServiceIndicator
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getUserLocationForHighChartByServiceIndicator,
            data,
            filterReq
          );

        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getRoleDetails
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getRoleDetails,
            roledetails
          );

        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.downloadFile
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.downloadFile,
            oRequestList2,
            oRequestSub
          );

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
            (roledetails.data.data.roleSpecificFilters.geoLocationFilter != null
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
          let nearmeDatas;
          if (data.data) {
            nearmeDatas = data.data;
          }
          if (nearmeDatas) {
            const regionData = {};
            for (const category in nearmeDatas) {
              const categoryData = nearmeDatas[category];
              for (const region in categoryData) {
                const count = categoryData[region];
                // If region exists in regionData, add the count; otherwise, initialize it
                if (regionData[region]) {
                  regionData[region] += count;
                } else {
                  regionData[region] = count;
                }
              }
            }
            Object.entries(regionData).map(([label, value]) => {
              if (label == "NA") {
                setUnmappedCount(value);
              }
              return tempObj.push({
                label,
                value,
                country: conIsoCode,
              });
            });
            setTimeout(() => {
              startDownload();
            }, 4000);
          } else {
            setEmptyData(0);
            setTimeout(() => {
              startDownload();
            }, 4000);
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
          finalObj.sort(function (a, b) {
            return a.value - b.value;
          });
          // CODE FOR PERCENTAGE ENTIRE COMMUNITY WISE
          setCountryList(finalObj);
          // drillDownDataVariable = finalObj;
          setDrillDownDataVariable([...finalObj]);

          if (countries.length > 0) {
            let val = Math.ceil(countries[countries.length - 1].value / 4);
            setLegendTotal(countries[countries.length - 1].value);
            setSmallestLegend(val);
          } else {
            setLegendTotal(0);
            setSmallestLegend(0);
          }

          if (data2 && data2.data) {
            let path = data2.data.path.substring(
              data2.data.path.lastIndexOf("/") + 1
            );
            if (
              MasterCountyISO.length > 0 ||
              (oRequest.globalFilters &&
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
              getJsonFromUrlAsync(finalPath, true, e);
              setisoData(path);

              //setisoDataCode(e.target.feature.properties.iso_a3);
              isoDataCode = path;

              // getJsonData();

              // mapDrilldown(e);
            } else {
              let finalPath = `${URL.baseUrl}/test/shapes/global/${path}`;
              getJsonFromUrlAsync(finalPath, false);
            }
          } else {
            // Need to check this conidtion currently I am commenting this code
            // swal({
            //   title: "Error 404",
            //   text: "Cannot Load Map",
            //   icon: "error",
            //   button: "OK",
            // });
          }
        } else {
          // to clm download button
          setTimeout(() => {
            startDownload();
          }, 4000);
        }
      })
      .catch((e) => {
        setLoading(false);
      });
  };
  //   useEffect(() => {
  //     //console.log(UUID);
  //     let oData = JSON.parse(localStorage.getItem(`worldJson_${UUID}`));
  //     //console.log(oData);
  //     if (oData) {
  //       let province = (
  //         <>
  //           <GeoJSON
  //             key={Math.random() * 999}
  //             data={oData}
  //             // style={(e) => mapGeoJsonStyle(e)}
  //             onEachFeature={onEachFeature}
  //           >
  //             <MapReferenceDistrictGeoJson />
  //           </GeoJSON>
  //           <LegendControl
  //             lowscale={rangeScalesLow}
  //             highscale={rangeScalesHigh}
  //           />
  //         </>
  //       );
  //       setprovincemap(province);
  //     }
  //   }, [geojsonFile, jsonObj]);

  const colorScales = ["#95e9e9", "#008080", "#166a6a", "#0a3030"];

  const MapReferenceDistrictGeoJson = () => {
    const map = useMap();
    var layerFeatureJSON = L.geoJson(geojsonFile);
    var mapCentroid = layerFeatureJSON.getBounds();
    map.fitBounds(mapCentroid);
    return null;
  };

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

  const getJsonDataNew = (countryIsoId) => {
    let oRequest = {};
    // setLevel is a prop pass from advance overview report
    oRequest = {
      communityId: UUID,
      country: countryIsoId,
    };
    //setLoading(true);
    API.post(URL.downloadFile, oRequest)
      .then(({ data }) => {
        if (data && data.data && data.data.path) {
          let path = data.data.path.substring(
            data.data.path.lastIndexOf("/") + 1
          );
          let finalPath = `${URL.baseUrl}/test/shapes/global/${path}`;
          // getJsonFromUrlAsync(finalPath, false);
          let e = {
            target: {
              feature: {
                properties: {
                  iso_a3: "TZA",
                },
              },
            },
          };
          mapDrilldown(e);
          // add here
          getJsonFromUrlAsync(finalPath, true, e);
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

  const getJsonFromUrlAsync = async (url, flag, e, data) => {
    try {
      let oData = JSON.parse(localStorage.getItem(`worldJson_${UUID}`));
      if (oData && flag === false) {
        // setgeojsonFile(oData);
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
          let data = _.filter(drillDownDataVariable, { country: conIsoCode }); // Changed logic to read from ISO CODE

          data.sort(function (a, b) {
            return a.value - b.value;
          });

          let smallestLegend =
            data[data.length - 1].value / 4 < 1
              ? 1
              : data[data.length - 1].value / 4;

          setLegendTotal(data[data.length - 1].value);
          setSmallestLegend(parseInt(smallestLegend));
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

        responseJson.features.forEach((x) => {
          if (!flag || availableShapes === null) {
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

        if (obj.features.length > 0) {
          if (flag === false) {
            // if (localStorage.getItem(`worldJson_${UUID}`) !== null) {
            //   localStorage.removeItem(`worldJson_${UUID}`);
            // }
            localStorage.setItem(`worldJson_${UUID}`, JSON.stringify(obj));
          }
          //   setgeojsonFile(obj);
          jsonObj = obj;
        }
      }
      setmapcounter((prev) => prev + 1);
      setLoading(false);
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

  const mapDrilldown = (e) => {
    // setMapLevel(mapLevel + 1);
    //setisoData(e.target.feature.properties.NAME_1);

    setTimeout(() => {
      setisoData(e.target.feature.properties.iso_a3);

      //setisoDataCode(e.target.feature.properties.iso_a3);
      isoDataCode = e.target.feature.properties.iso_a3;
      // isoDataName = e.target.feature.properties.NAME_1;
      return;
    }, 1000);
  };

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

  const getIcon = () => {
    let greenMarker =
      "https://res.cloudinary.com/digz7clcj/image/upload/v1695639707/icons/greenMarker.svg";
    return L.icon({
      iconSize: [20, 20],
      shadowSize: [20, 20],
      iconUrl: greenMarker,
    });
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
        fillOpacity: 1,
        fontSize: "12px",
      };
    } else if (drillData != undefined) {
      return {
        fillColor: getMapColor(drillData.value, scalelow, scalehigh),
        weight: 0.7,
        opacity: 1,
        color: "#808080",
        //dashArray: "3",
        fillOpacity: 1,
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

  const onEachFeature = (feature, layer) => {
    if (layer) layer.remove();
    let val =
      countryList.length > 0
        ? countryList.find((x) => x.label === feature.properties.iso_a3) // Changed logic to read from ISO CODE
        : undefined;
    let drillData = "TZA"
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
        // if (UUID === "09e90a3b616bc911f2d9bb469aa71c49") {
        //   let toolTipPermanent = `<span>${drillData.tooltip}</span>`;
        //   layer
        //     .bindTooltip(toolTipPermanent, {
        //       permanent: true,
        //     })
        //     .openTooltip();
        // }

        layer.on({
          click: function (e) {
            mapDrilldown(e); // commented for Migrant TB
          },
          dblclick: function (e) {},
        });

        layer.on("mouseover", () => {
          layer
            .bindTooltip(toolTipContent, {
              direction: "auto",
              sticky: true,
            })
            .openTooltip();
        });

        layer.on("mouseout", () => {
          layer.unbindTooltip();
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
        // if (UUID === "09e90a3b616bc911f2d9bb469aa71c49") {
        //   let toolTipPermanent = `<span">${drillData.tooltip}</span>`;
        //   layer
        //     .bindTooltip(toolTipPermanent, {
        //       permanent: true,
        //     })
        //     .openTooltip();
        // }

        layer.on({
          click: function (e) {
            mapDrilldown(e); // commented for Migrant TB
          },
          dblclick: function (e) {},
        });

        layer.on("mouseover", () => {
          layer
            .bindTooltip(toolTipContent, {
              direction: "auto",
              sticky: true,
            })
            .openTooltip();
        });

        layer.on("mouseout", () => {
          layer.unbindTooltip();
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

  let getCaseLocation =
    raisedCaseLocationReducer &&
    Object.keys(raisedCaseLocationReducer.location).length > 0
      ? Object.values(raisedCaseLocationReducer.location)
      : null;

  const startDownload = () => {
    dispatch(setDownlaodClmPdf(true));
  };

  return (
    <div>
      <MapContainer
        // key={uuidv4()}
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
      >
        {/* <TileLayer url="https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png" /> */}
        <TileLayer url="https://{s}.tile.openstreetmap.de/{z}/{x}/{y}.png" />
        {getCaseLocation !== null && showMarker && realTimeCaseDetail && (
          <Marker key="markerMap" position={getCaseLocation} icon={getIcon()}>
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
        {loading && geojsonFile == null && emptyData > 0 ? (
          <Chartloader />
        ) : !loading && geojsonFile !== null ? (
          <>
            <GeoJSON
              //   key={uuidv4()}
              data={geojsonFile}
              style={mapGeoJsonStyle}
              onEachFeature={onEachFeature}
            >
              <MapReferenceDistrictGeoJson />
            </GeoJSON>
            <LegendControl />
          </>
        ) : (
          <Alert variant="warning" className="text-center alert-warning my-3">
            {t("Data not available!")}
          </Alert>
        )}

        {/* <YearlySlider /> */}
        {/* <div>1</div> */}
      </MapContainer>
      {unmappedCount > 0 && (
        <div style={{ color: "#000" }}>Unmapped:{unmappedCount}</div>
      )}
    </div>
  );
}

const mapStateToProps = ({ raisedCaseLocationReducer }) => {
  return {
    raisedCaseLocationReducer,
  };
};

export default connect(mapStateToProps, null)(AdminMap);
