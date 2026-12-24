import React, { useState, Component, useMemo, useEffect } from "react";
import swal from "sweetalert";
import { compose, withProps } from "recompose";
import {
  withScriptjs,
  withGoogleMap,
  GoogleMap,
  Marker,
  InfoWindow,
} from "react-google-maps";
import { Card, CardBody } from "reactstrap";
import { Image } from "react-bootstrap";
import { connect } from "react-redux";
import moment from "moment";
import { defaultCenter } from "../../../data/mapconfig";
import { googleMapsScriptUrl } from "../../../config/runtime";
import API from "../../../services";
// import { mapListUrl } from "../../../services/urls";
import * as URL from "../../../services/urls";
// import Spiderfy from "./Spiderfy";
import Facilitydetailsclone from "./Facilitydetailsclone";
import orgMarker from "../../../assets/images/hospitalOrange.svg";
import {
  filterServiceDataMap,
  computeLocationFilters,
  filterRegWithDep,
} from "../../../helper";
import _ from "lodash";
import { RoleManagementUtils } from "../../User/Rolemanagement/RoleManagementUtils";
import Chartloader from "../../Dashboard/PdfComponents/Chartloader";

let blueMarker =
  "https://res.cloudinary.com/dcusvjvcf/image/upload/v1636640032/hospitalBlue_yzfcuh.svg";
let yellowMarker =
  "https://res.cloudinary.com/dcusvjvcf/image/upload/v1636640033/hospitalYellow_zit6so.svg";
let redMarker =
  "https://res.cloudinary.com/dcusvjvcf/image/upload/v1636640032/hospitalRed_k0pfpt.svg";
let greenMarker =
  "https://res.cloudinary.com/digz7clcj/image/upload/v1695639707/icons/greenMarker.svg";

let totalCaseCount = 0;
let smallestLegend = 0;
let legendTotal = 0;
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

// previous legendControl code

// const LegendControl = (props) => {
//   // Memoize the legend so it's not affected by position changes
//   const legend = useMemo(
//     () => (
//       <div
//         className="maplegend"
//         style={{ background: "rgba(0, 0, 0, 0.3)", color: "#fff" }}
//       >
//         {(smallestLegend != 0)  ?
//         ( (legendTotal > 7) ?
//         <ListGroup vertical>
//           <ListGroupItem className="listGroupItems lastitem">
//             <Image className="legendIcon" src={redMarker} rounded />
//             {smallestLegend + smallestLegend + smallestLegend } -{" "}
//             {legendTotal}
//           </ListGroupItem>
//           <ListGroupItem className="listGroupItems lastitem">
//             <Image className="legendIcon" src={orgMarker} rounded />
//             {smallestLegend + smallestLegend }-
//             {smallestLegend + smallestLegend + smallestLegend -1}
//           </ListGroupItem>
//           <ListGroupItem className="listGroupItems lastitem">
//             <Image className="legendIcon" src={yellowMarker} rounded />
//             {smallestLegend}-{smallestLegend + smallestLegend -1}
//           </ListGroupItem>
//           <ListGroupItem className="listGroupItems lastitem">
//             <Image className="legendIcon" src={blueMarker} rounded />
//             0-{smallestLegend > 0 ? smallestLegend - 1 : 0}
//           </ListGroupItem>
//         </ListGroup> :
//         <>
//         <ListGroup vertical>
//           <ListGroupItem className="listGroupItems lastitem">
//           <Image className="legendIcon" src={blueMarker} rounded />
//           0-{smallestLegend > 0 ? legendTotal : 0}
//         </ListGroupItem>
//         </ListGroup>
//         </>
//         )
//         :
//         <ListGroup vertical>
//           <ListGroupItem className="listGroupItems lastitem">
//           <Image className="legendIcon" src={blueMarker} rounded />
//           0-{smallestLegend > 0 ? legendTotal : 0}
//         </ListGroupItem>
//         </ListGroup>
//         }
//       </div>
//     ),
//     [totalCaseCount, smallestLegend]
//   );

//   return (
//     <div className="leaflet-bottom leaflet-right">
//       <div className="leaflet-control leaflet-bar">{legend}</div>
//     </div>
//   );
// };

const LegendControl = (props) => {
  // console.log("legendTotal",legendTotal)
  // Memoize the legend so it's not affected by position changes
  const legend = useMemo(
    () => (
      
      <div
        className="maplegend facilitymaplegend"
        style={{ background: "rgba(0, 0, 0, 0.3)", color: "#fff" }}
      >
        {smallestLegend != 0 ? (
          legendTotal > 7 ? (
            <div className="col-12 maplegendmain">
              <a href="#">
                <Image className="legendIcon" src={blueMarker} rounded />
                0-{smallestLegend > 0 ? smallestLegend - 1 : 0}
              </a>
              <a href="#">
                <Image className="legendIcon" src={yellowMarker} rounded />{" "}
                {smallestLegend}-{smallestLegend + smallestLegend - 1}
              </a>
              <a href="#">
                <Image className="legendIcon" src={orgMarker} rounded />{" "}
                {smallestLegend + smallestLegend}-
                {smallestLegend + smallestLegend + smallestLegend - 1}
              </a>
              <a href="#">
                <Image className="legendIcon" src={redMarker} rounded />{" "}
                {smallestLegend + smallestLegend + smallestLegend} -{" "}
                {legendTotal}
              </a>
            </div>
          ) : (
            <div>
              {/* <ListGroup vertical>
          <ListGroupItem className="listGroupItems lastitem">
          <Image className="legendIcon" src={blueMarker} rounded />
          0-{smallestLegend > 0 ? legendTotal : 0}
        </ListGroupItem>
        </ListGroup> */}

              <div className="col-12 maplegendmain">
                <a href="#">
                  <Image className="legendIcon" src={blueMarker} rounded />
                  0-{smallestLegend > 0 ? legendTotal : 0}
                </a>
              </div>
            </div>
          )
        ) : (
          // <ListGroup vertical>
          //   <ListGroupItem className="listGroupItems lastitem">
          //   <Image className="legendIcon" src={blueMarker} rounded />
          //   0-{smallestLegend > 0 ? legendTotal : 0}
          // </ListGroupItem>
          // </ListGroup>
          <div className="col-12 maplegendmain">
            <a href="#">
              <Image className="legendIcon" src={blueMarker} rounded />
              0-{smallestLegend > 0 ? legendTotal : 0}
            </a>
          </div>
        )}
      </div>
    ),
    [totalCaseCount, smallestLegend]
  );

  return (
    <div className="leaflet-bottom leaflet-right">
      <div className="leaflet-control leaflet-bar">{legend}</div>
    </div>
  );
};

const MapWithMarker = compose(
  withProps({
    googleMapURL:
      googleMapsScriptUrl,
    // googleMapURL:"",
    loadingElement: <div style={{ height: `120%` }} />,
    containerElement: (
      <div className="mapfullheight" style={{ height: `320px` }} />
    ),
    mapElement: <div style={{ height: `100%` }} />,
  }),
  withScriptjs,
  withGoogleMap
)((props) => {
  const [activeMarker, setActiveMarker] = useState(null);
  const [loading, setLoading] = useState(false);
  const [realTimeCaseDetail, setRealTimeCaseDetail] = useState(null);
  const [raiseCaseMarkerShow, setRaiseCaseMarkerShow] = useState(false);

  useEffect(() => {
    if (props?.raisedCaseLocationReducer) {
      let requestOptions = {
        caseId: props?.raisedCaseLocationReducer?.caseId,
        languageId: props?.raisedCaseLocationReducer?.languageId,
        selectedLanguage: props?.languageId,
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
      setRaiseCaseMarkerShow(true);
    }
  }, [props?.raisedCaseLocationReducer]);

  const handleActiveMarker = (marker) => {
    if (marker === activeMarker) {
      return;
    }
    setActiveMarker(marker);
  };
  return (
    <GoogleMap
      defaultZoom={6}
      // defaultCenter={Object.keys(this.state.latLng).length > 0 ? this.state.latLng : defaultCenter}
      defaultCenter={getDefaultValue()}
      options={{
        // styles: mapStyles,
        streetViewControl: false,
        mapTypeControl: false,
        zoomControl: true,
        zoomControlOptions: { position: 5 },
        fullscreenControl: false,
        fullscreenControlOptions: { position: 5 },
        restriction: {
          latLngBounds: { north: 85, south: -85, west: -180, east: 180 },
        },
      }}
    >
      {props.markers &&
        props.markers.map((marker, index) => {
          return (
            <Marker
              ref={props.ref}
              key={index}
              icon={{
                url: marker.typeIcon,
                //url: "https://res.cloudinary.com/digz7clcj/image/upload/v1606307981/fkkiblwsxjyen8ryx3rx.svg",
                scaledSize: new window.google.maps.Size(30, 30),
                //fillColor: "yellow",
              }}
              position={{
                lat: parseFloat(marker.latitude),
                lng: parseFloat(marker.longitude),
              }}
              onClick={() => props.onMarkerClick(marker, index)}
              zIndex={index}
              title={marker.type || ""}
              onMouseOver={props.handleMouseOver}
              onMouseOut={props.handleMouseExit}
            >
              {props.showInfoWindow[index] && (
                <Facilitydetailsclone
                  data={marker}
                  serviceOptions={props.serviceOptions}
                  allLangFilter={props.allLangFilter}
                  aServiceOptions={props.aServiceOptions}
                />
              )}
            </Marker>
          );
        })}
      {!loading && props?.raisedCaseLocationReducer && raiseCaseMarkerShow && (
        <Marker
          key={props?.raisedCaseLocationReducer?.caseId}
          icon={{
            url: greenMarker,
            scaledSize: new window.google.maps.Size(30, 30),
          }}
          position={{
            lat: parseFloat(props?.raisedCaseLocationReducer?.location.lat),
            lng: parseFloat(props?.raisedCaseLocationReducer?.location.lng),
          }}
          title={props?.raisedCaseLocationReducer?.casetitle || ""}
          onClick={() =>
            handleActiveMarker(props?.raisedCaseLocationReducer?.caseId)
          }
        >
          {activeMarker === props?.raisedCaseLocationReducer?.caseId &&
            realTimeCaseDetail && (
              <InfoWindow onCloseClick={() => setActiveMarker(null)}>
                <Card className="border-0">
                  <CardBody className="table_react_bootstrap responsive_table">
                    <div className="facilityDetailsPopup">
                      <div className="facilityDetailsPopupDiv">
                        <div className="facilityDetailsInsideDiv mt-3">
                          <p>
                            Case Responder Id:{" "}
                            {realTimeCaseDetail.caseStatus.caseResponderId}
                          </p>
                          <p>Service Name: {realTimeCaseDetail.serviceName}</p>
                        </div>
                      </div>
                    </div>
                  </CardBody>
                </Card>
              </InfoWindow>
            )}
        </Marker>
      )}
      ;
      <LegendControl />
    </GoogleMap>
  );
});

class FacilityMap extends Component {
  constructor(props) {
    super(props);
    this.state = {
      loading: true,
      isHeatMap: false,
      mapData: [],
      showMarker: {},
      currentMarker: null,
      raiseCaseMarkerShow: false,
      latLng: {},
    };
    this.fooRef = React.createRef();
  }
  onMarkerClick = (p_val, index) => {
    this.setState(
      (prev) => {
        return {
          currentMarker: p_val,
        };
      },
      () => this.toggleMarker(index)
    );
  };

  toggleMarker = (index) => {
    this.setState((prev) => {
      let oFinal = {
        showMarker: {
          [index]: prev.showMarker[index] ? !prev.showMarker[index] : true,
        },
      };
      if (prev.showMarker) {
        oFinal.currentMarker = null;
      }
      return oFinal;
    });
  };

  loadData = ({
    questionId,
    serviceId,
    serviceOptions,
    globalFilters,
    allLangFilter,
    roleId,
    
  }) => {
    this.setState({
      loading: true,
      mapData: [],
    });
    let caseCount = 0,
      oRequest = {
        communityId: this.props.UUID,
        roleId: roleId,
        isDefaultFilters: true,
        indicatorQuestionsMapping: this.props.indicatorFilter
          ? this.props.indicatorFilter
          : [],
      },
      oNearmenRequest = {
        communityId: this.props.UUID,
        roleId: roleId,
        isDefaultFilters: true,
      };
    /*  if (questionId && serviceId) {
      oRequest.questionId = questionId;
      oRequest.serviceId = serviceId;
    } */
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
        smaptoDate = moment(
          dateFilter ? dateFilter.maptoDate : "",
          "YYYY-MM-DD"
        )
          // .add(1, "days")
          .format("YYYY-MM-DD");

      let masterdataofselectedlang = allLangFilter.find(
        (ol, i) => ol?.languageId == this.props.languageId
      );

      let otherLanguages = allLangFilter.filter(
        (ol, i) => ol?.languageId !== this.props.languageId
      );

      if (serviceOptions.length > 0) {
        serviceFilters = [...serviceOptions];
      }
      if (dateFilter) {
        oTempFilters.dateFilter = {
          from: dateFilter.from + "T00:00:00",
          to: smaptoDate + "T23:59:59",
        };
      }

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

      if (serviceFilters) {
        let service1 = [...serviceFilters];
        // console.log('programoverviewmapfilter>>>serv11fac', service1, this.props.languageId, masterdataofselectedlang, allLangFilter)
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

        // console.log('serviceotherlang>>>11fac', serviceotherlang)
        let alllangcombinearr = [...selectedServiceArr, ...serviceotherlang];
        // console.log('serviceotherlang>>>22fac', alllangcombinearr)

        let formattedArr = alllangcombinearr.map((o) => {
          return {
            option: o.option,
            questionId: o.leveloneQuestionId,
            serviceId: o.levelzeroServiceid,
          };
        });

        // console.log('serviceotherlang>>>33fac', formattedArr)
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
        oTempFilters.locationFilters = computeLocationFilters(locationFilters);
      }
      if (caseStatusFilter && caseStatusFilter.length) {
        oTempFilters.caseStatusFilter = caseStatusFilter.map((e) => e[0]);
      }

      oRequest = { ...oRequest, ...oTempFilters };
      oNearmenRequest.globalFilters = oTempFilters;

      if (oNearmenRequest.hasOwnProperty("globalFilters")) {
        oNearmenRequest["isDefaultFilters"] = false;
      }

      let registrationBasedFilterNewFormat =
        RoleManagementUtils.transformFilterData(oTempFilters, false);
      oRequest["userRegistrationFilterData"] = {
        userRegQuestionOptionData: registrationBasedFilterNewFormat,
      };

      if (oRequest.hasOwnProperty("userRegistrationFilterData")) {
        oRequest["isDefaultFilters"] = false;
      }
    }

    // console.log('programoverviewmapfilter>>11', oNearmenRequest, JSON.stringify(oNearmenRequest))
    // console.log('programoverviewmapfilter>>22', oRequest, JSON.stringify(oRequest))
    let filterRequest = {
      communityId: this.props.UUID,
      indicatorQuestionsMapping: this.props.indicatorFilter
        ? this.props.indicatorFilter
        : [],
    };

    if (
      this.props.setLevel !== undefined &&
      this.props.datacountry !== undefined &&
      this.props.dataprovince !== undefined
    ) {
      if (this.props.setLevel == 1) {
        let d = {
          country: this.props.datacountry,
          province: this.props.dataprovince,
        };
        oRequest["locationFilters"] = d;
        oRequest["isDefaultFilters"] = false;
      }

      if (this.props.setLevel == 0) {
        oRequest["isDefaultFilters"] = true;
      }
    }

    if (
      this.props.passDate[0].maptoDate !== "" &&
      this.props.passDate[0].mapfromDate !== ""
    ) {
      oRequest["dateFilter"] = {
        from: this.props.passDate[0].mapfromDate + "T00:00:00",
        to: this.props.passDate[0].maptoDate + "T23:59:59",
      };
      oRequest["isDefaultFilters"] = false;
    }

    let oNearmeCount = API.post(
      URL.getNearmeWiseCasesCountforIndicators,
      //filterRequest
      oRequest
    );

    Promise.all([oNearmeCount])
      .then(([onearme]) => {
        // console.log("nearme",onearme)

        if (onearme.data.data && !onearme.data.data.length) {
          swal({
            title: "",
            text: "Facility is not mapped to selected barrier",
            icon: "error",
            button: "OK",
          });
          // return
        }

        onearme.data.data.sort(function (a, b) {
          let at = a.totalIndicatorWiseUsers,
            bt = b.totalIndicatorWiseUsers;
          return at - bt;
        });

        // console.log("onearme.data.data",onearme.data.data)

        let oValue = onearme.data.data[onearme.data.data.length - 1];
        // console.log("oValue",oValue)
        let total = 0;
        smallestLegend = 0;
        legendTotal = 0;
        // Object.values(oValue.barrierwiseCount).map((e) => {
        //   total += e.length;
        // });
        total = oValue.totalIndicatorWiseUsers;
        // console.log(total,"total");
        legendTotal = total;
        if (total > 7) smallestLegend = Math.ceil(total / 4);
        else smallestLegend = 1;

        // console.log(smallestLegend,total,"smallestLegend")
        var aMapData = onearme.data.data;
        var aMapDataTemp = aMapData.map((el) => {
          // let oValue = onearme.data.data.find((x) => x.facilityId === el.id);
          let oCount = 0;
          // Object.values(oValue.barrierwiseCount).map((e) => {
          //   oCount += e.length;
          // });
          oCount = el.totalIndicatorWiseUsers;
          // let oValue = data.find((x) => x.id == el.id); // COMMENTED AS THIS WAS VALUE WAS NOT IN USE
          if (smallestLegend != 0) {
            if (legendTotal > 7) {
              if (oCount > 0 && oCount <= smallestLegend - 1) {
                el.typeIcon = blueMarker;
              } else if (
                oCount >= smallestLegend &&
                oCount <= smallestLegend + smallestLegend - 1
              ) {
                el.typeIcon = yellowMarker;
              } else if (
                oCount >= smallestLegend + smallestLegend &&
                oCount <= smallestLegend + smallestLegend + smallestLegend - 1
              ) {
                el.typeIcon = orgMarker;
              } else {
                el.typeIcon = redMarker;
              }
            } else {
              el.typeIcon = blueMarker;
            }
          } else {
            el.typeIcon = blueMarker;
          }
        });
        this.setState({
          globalmapdata: aMapData,
        });

        this.setState({
          mapData: aMapData,
          loading: false,
        });
        // console.log('aMapDataTemp>>>112', aMapDataTemp, aMapData)
      })

      .catch((e) => {
        this.setState({
          loading: false,
        });
      });
  };

  getLocation = () => {
    this.setState({
      latLng: {},
      loading: true,
    });
    let reqPara = {
      id: this.props.UUID,
    };

    let locServiceList = API.post(URL.getCommunityAndBranding, reqPara);
    Promise.all([locServiceList])
      .then(([onearme]) => {
        const finalData = onearme.data.data ? onearme.data.data : {};
        if (finalData.latitude && finalData.longitude) {
          localStorage.setItem(
            "latlng",
            JSON.stringify({
              lat: finalData.latitude,
              lng: finalData.longitude,
            })
          );
          this.setState({
            latLng: {
              lat: parseFloat(finalData.latitude),
              lng: parseFloat(finalData.longitude),
            },
            loading: false,
          });
        } else {
          localStorage.setItem(
            "latlng",
            JSON.stringify({ lat: defaultCenter.lat, lng: defaultCenter.lng })
          );
          this.setState({
            latLng: {
              lat: parseFloat(defaultCenter.lat),
              lng: parseFloat(defaultCenter.lng),
            },
            loading: false,
          });
        }
      })
      .catch((e) => {
        this.setState({
          loading: false,
        });
      });
  };

  componentDidMount = () => {
    this.loadData(this.props);
    this.getLocation(this.props);
  };

  componentWillReceiveProps = (nextProps, prevProps) => {
    let {
      serviceId,
      questionId,
      changeDetector,
      serviceOptions,
      globalFilters,
      allLangFilter,
    } = nextProps;

    if (
      this.props.globalFilters !== globalFilters ||
      this.props.changeDetector !== changeDetector ||
      this.props.serviceOptions !== serviceOptions ||
      this.props.allLangFilter !== allLangFilter
    ) {
      this.loadData(nextProps);
    }
  };

  componentDidUpdate(prevProps, prevState) {
    if (prevProps.indicatorFilter !== this.props.indicatorFilter) {
      this.loadData(this.props);
    }

    if (prevProps.setLevel !== this.props.setLevel) {
      this.loadData(this.props);
    }

    if (
      prevProps.passDate[0].maptoDate !== this.props.passDate[0].maptoDate ||
      prevProps.passDate[0].mapfromDate !== this.props.passDate[0].mapfromDate
    ) {
      this.loadData(this.props);
    }
  }

  toggleHeatMap = () => {
    this.setState((prev) => {
      return {
        isHeatMap: !prev.isHeatMap,
      };
    });
  };

  render() {
    let { loading, isHeatMap, mapData, showMarker, currentMarker, latLng } =
      this.state;
    return (
      <>
        {loading ? (
          <Chartloader />
        ) : (
          <div className="">
            <MapWithMarker
              // key={Math.random() * 99999}
              ref={(ref) => (this.fooRef = ref)}
              markers={mapData}
              onMarkerClick={(marker, index) =>
                this.onMarkerClick(marker, index)
              }
              showInfoWindow={this.state.showMarker}
              serviceOptions={this.props.serviceOptions}
              allLangFilter={this.props.allLangFilter}
              raiseCaseMarkerShow={this.state.raiseCaseMarkerShow}
              raisedCaseLocationReducer={this.props.raisedCaseLocationReducer}
              languageId={this.props.languageId}
            />
          </div>
        )}
      </>
    );
  }
}

const mapStateToProps = ({
  communityData,
  selectedLang,
  globalFilters,
  raisedCaseLocationReducer,
}) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
    globalFilters: globalFilters,
    roleId: communityData.roleId ? communityData.roleId : "",
    raisedCaseLocationReducer,
  };
};

const modalStyle = {
  maxHeight: "450px",
  height: "450px",
  overflow: "auto",
};

export default connect(mapStateToProps, null)(FacilityMap);
