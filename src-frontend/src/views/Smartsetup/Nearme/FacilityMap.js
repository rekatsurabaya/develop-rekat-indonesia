import React, { Component, useMemo, useStates } from "react";
import swal from 'sweetalert'
import { compose, withProps, withHandlers } from "recompose";
import { useMap } from "react-leaflet";
import {
  withScriptjs,
  withGoogleMap,
  GoogleMap,
  Marker,
  InfoWindow,
} from "react-google-maps";
import { ListGroup, ListGroupItem } from "reactstrap";
import { Image } from "react-bootstrap";
import { MarkerClusterer } from "react-google-maps/lib/components/addons/MarkerClusterer";
import HeatmapLayer from "react-google-maps/lib/components/visualization/HeatmapLayer";
import { connect } from "react-redux";
import moment from "moment";
import { mapStyles, defaultCenter } from "../../../data/mapconfig";
import { googleMapsScriptUrl } from "../../../config/runtime";
import API from "../../../services";
import Loader from "../../../components/loaders/loader";
// import { mapListUrl } from "../../../services/urls";
import * as URL from "../../../services/urls";
// import Spiderfy from "./Spiderfy";
import Facilitydetails from "./Facilitydetails";
import { Trans } from "react-i18next";
import { showAlert } from "../../../components/core/errorhandling";
import { markerData } from "./Markerdata";
import orgMarker from "../../../assets/images/hospitalOrange.svg";
import {
  filterData,
  filterServiceData,
  filterServiceDataMap,
  computeLocationFilters,
} from "./../../../helper";
let blueMarker =
  "https://res.cloudinary.com/dcusvjvcf/image/upload/v1636640032/hospitalBlue_yzfcuh.svg";
let yellowMarker =
  "https://res.cloudinary.com/dcusvjvcf/image/upload/v1636640033/hospitalYellow_zit6so.svg";
let redMarker =
  "https://res.cloudinary.com/dcusvjvcf/image/upload/v1636640032/hospitalRed_k0pfpt.svg";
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
  // Memoize the legend so it's not affected by position changes
  const legend = useMemo(
    () => (
      <div
        className="maplegend facilitymaplegend"
        style={{ background: "rgba(0, 0, 0, 0.3)", color: "#fff" }}
      >
        {(smallestLegend != 0)  ? 
        ( (legendTotal > 7) ?
        <div className="col-12 maplegendmain">
            <a href="#">
			      <Image className="legendIcon" src={blueMarker} rounded />
			              0-{smallestLegend > 0 ? smallestLegend - 1 : 0}
            </a>
            <a href="#">
            <Image className="legendIcon" src={blueMarker} rounded />{" "}
                    {smallestLegend}-{smallestLegend + smallestLegend -1}
            </a>
            <a href="#">
            <Image className="legendIcon" src={blueMarker} rounded />{" "}
			              {smallestLegend + smallestLegend }-
                    {smallestLegend + smallestLegend + smallestLegend -1}
            </a>
            <a href="#">
            <Image className="legendIcon" src={blueMarker} rounded />{" "}
                    {smallestLegend + smallestLegend + smallestLegend } -{" "}
                    {legendTotal}
            </a>
        </div>
        : 
        <>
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
        </>
        )  
        : 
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
        }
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
    googleMapURL: googleMapsScriptUrl,
    // googleMapURL:"",
    loadingElement: <div style={{ height: `120%` }} />,
    containerElement: <div style={{ height: `320px` }} />,
    mapElement: <div style={{ height: `100%` }} />,
  }),
  withScriptjs,
  withGoogleMap
)((props) => (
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
      fullscreenControl: true,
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
              <Facilitydetails
                data={marker}
                serviceOptions={props.serviceOptions}
                allLangFilter={props.allLangFilter}
                aServiceOptions={props.aServiceOptions}
              />
            )}
          </Marker>
        );
      })}
    <LegendControl />
  </GoogleMap>
));

class FacilityMap extends Component {
  constructor(props) {
    super(props);
    this.state = {
      loading: true,
      isHeatMap: false,
      mapData: [],
      showMarker: {},
      currentMarker: null,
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
        sToDate = moment(dateFilter ? dateFilter.toDate : "", "YYYY-MM-DD")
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
          from: dateFilter.from + 'T00:00:00',
          to: sToDate+ 'T23:59:59',
        };
      }
      if (registrationInfoFilter) {
        // oTempFilters.registrationInfoFilter = filterData(
        //   registrationInfoFilter
        // );
        console.log('programoverviewmapfilter>>>regg11', registrationInfoFilter)

        // return;

        var finalArr = [];
        registrationInfoFilter.map((regfilter) => {
          if (!regfilter[1]) {
            regfilter.push(...regfilter[0].children);
          }

          regfilter.map((regobj, idx) => {
            if (idx + 1 == regfilter.length) {
              return;
            }

            var index = regfilter[0].children.findIndex(
              (x) => x.label == regfilter[idx + 1].label
            );

            var langValueArr = [];
            for (let i = 0; i < allLangFilter.length; i++) {
              if (allLangFilter[i] != null) {
                var langValue = allLangFilter[
                  i
                ].registrationQuestionsFilters.filter(
                  (q) => q.questionList[0].questionId == regfilter[0].value
                )[0].questionList[0];
                langValueArr.push(langValue);
              }
            }

            for (let k = 0; k < langValueArr.length; k++) {
              let arr =
                langValueArr[k].optionMap[
                  Object.keys(langValueArr[k].optionMap)[index]
                ];
              finalArr.push({
                option: arr,
                questionId: regfilter[0].value,
                languageId: langValueArr[k].languageId,
              });
            }
          });
        });

        oTempFilters.registrationInfoFilter = finalArr;
      }
      if (serviceFilters) {
        let service1 = [...serviceFilters]
        console.log('programoverviewmapfilter>>>serv11fac', service1, this.props.languageId, masterdataofselectedlang, allLangFilter)
        // return
        // oTempFilters.serviceFilters
        let formattedservicearr = filterServiceDataMap(serviceFilters);
        
        let selectedServiceArr =  [...formattedservicearr]

        console.log('programoverviewmapfilter>>>serv22fac', selectedServiceArr, allLangFilter, this.props.aServiceOptions)
        
        let serviceotherlang = []
        selectedServiceArr.forEach(serv => {
          let { 
            leveloneQuestionId, 
            levelzeroServiceid,
            option,
            optionIndex,
            parentid,
            questionId,
            serviceId
          } = serv
          otherLanguages.forEach(element => {
            if (element !== null) {
            let { serviceFilters } = element
            serviceFilters.forEach(ele => {
              let { serviceQuestions } = ele
              let servobjid = serviceQuestions.find(s => s.serviceId == levelzeroServiceid)
              // let servid = servobjid.serviceId
              if(servobjid) {
                serviceQuestions.forEach(sq => {
                  let { questionnaire } = sq
                  let levelonequesobj = questionnaire.find(qtn => qtn.id == leveloneQuestionId)
                  // let levelonequesid = levelonequesobj.id

                  if(levelonequesobj) {
                    const checkdeplist = (depquesobj) => {
                      depquesobj.forEach(dep => {
                        if(dep.subQuestionId == questionId) {
                          let optionsel = dep.optionMap[optionIndex]

                          let duplicatefound = serviceotherlang.find(o => 
                            o.option == option && 
                            o.leveloneQuestionId == leveloneQuestionId &&
                            o.levelzeroServiceid == levelzeroServiceid
                          )
                          if(!duplicatefound) {
                            serviceotherlang.push({
                              ...serv,
                              option: optionsel
                            })
                          }
                        } else if(dep.dependentQuestionsList && dep.dependentQuestionsList.length) {
                          checkdeplist(dep.dependentQuestionsList)    
                        }
                      })
                    }
                    if(questionId !== levelonequesobj.subQuestionId && 
                      levelonequesobj.dependentQuestionsList &&
                      levelonequesobj.dependentQuestionsList.length 
                      ) {
                      checkdeplist(levelonequesobj.dependentQuestionsList)
                    }

                  }


                })
              }
            
            
            })
          }
          });
        })

        console.log('serviceotherlang>>>11fac', serviceotherlang)
        let alllangcombinearr = [...selectedServiceArr, ...serviceotherlang]
        console.log('serviceotherlang>>>22fac', alllangcombinearr)

        let formattedArr = alllangcombinearr.map(o => {
          return {
            option: o.option,
            questionId: o.leveloneQuestionId,
            serviceId: o.levelzeroServiceid
          }
        })
        
        console.log('serviceotherlang>>>33fac', formattedArr)
        oTempFilters.serviceFilters = formattedArr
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
      oRequest.globalFilters = oTempFilters;
      oNearmenRequest.globalFilters = oTempFilters;

      if (oRequest.hasOwnProperty("globalFilters")) {
        oRequest["isDefaultFilters"] = false;
      }

      if (oNearmenRequest.hasOwnProperty("globalFilters")) {
        oNearmenRequest["isDefaultFilters"] = false;
      }
    }

    console.log('programoverviewmapfilter>>11', oNearmenRequest, JSON.stringify(oNearmenRequest))
    console.log('programoverviewmapfilter>>22', oRequest, JSON.stringify(oRequest))
    let filterRequest = {
      communityId: this.props.UUID,
      indicatorQuestionsMapping: this.props.indicatorFilter ? [this.props.indicatorFilter] : []
    }
    let oNearmeCount = API.post(
        URL.getNearmeWiseCasesCountWithGlobalFilters,
        oNearmenRequest
      ),

     
      onearmeServiceList = API.post(
        URL.getFacilityMapDetailsByIndicator,
        filterRequest
      );
    Promise.all([oNearmeCount, onearmeServiceList])
      .then(([onearme, oservice]) => {
        // onearme.data.data.forEach((x) => {
        //   caseCount += x.countOfCasesRaised;
        // });
        
        if(oRequest.isDefaultFilters == false && onearme.data.data &&  !onearme.data.data.length) {
          swal({
            title: "",
            text: "Facility is not mapped to selected barrier" ,
            icon: "error",
            button: "OK"
          })
          // return
        }

        onearme.data.data.sort(function (a, b) {
          let at = 0,
            bt = 0;
          Object.values(a.barrierwiseCount).map((e) => {
            at += e.length;
          });
          Object.values(b.barrierwiseCount).map((e) => {
            bt += e.length;
          });
          return at - bt;
        });

        let oValue = onearme.data.data[onearme.data.data.length - 1];
        let total = 0;
        smallestLegend = 0;
        legendTotal = 0;
        Object.values(oValue.barrierwiseCount).map((e) => {
          total += e.length;
        });
        console.log(total, oValue);
        legendTotal = total;
        if (total > 7) smallestLegend = Math.ceil(total / 4);
        else smallestLegend = 1;

        console.log(smallestLegend,total,"smallestLegend")

        /*  */
        let oData = oservice.data.data.nearmeMapList,
          aMapData = [],
          aMapDataTemp = [];

        for (let i in oData) {
          aMapData = [...aMapData, ...oData[i]];
        }
        console.log('aMapData>>>', aMapData)
        

        // COMMENTED AS THIS WAS VALUE WAS NOT IN USE
        // let groups = {};
        // aMapData.forEach(function (o) {
        //   if (groups[o.id]) {
        //     groups[o.id].countOfCasesRaised += o.countOfCasesRaised;
        //   } else {
        //     groups[o.id] = {
        //       id: o.id,
        //       countOfCasesRaised: o.countOfCasesRaised,
        //     };
        //   }
        // });
        // var data = Object.keys(groups).map(function (k) {
        //   return groups[k];
        // });

        aMapDataTemp = aMapData.map((el) => {
          let oValue = onearme.data.data.find((x) => x.facilityId === el.id);
          let oCount = 0;
          Object.values(oValue.barrierwiseCount).map((e) => {
            oCount += e.length;
          });
          // let oValue = data.find((x) => x.id == el.id); // COMMENTED AS THIS WAS VALUE WAS NOT IN USE
          if(smallestLegend != 0){
            if(legendTotal > 7){
              if (oCount > 0 && oCount <= smallestLegend - 1) {
                el.typeIcon = blueMarker;
              } else if (
                oCount >= smallestLegend - 1 &&
                oCount <= smallestLegend + smallestLegend
              ) {
                el.typeIcon = yellowMarker;
              } else if (
                oCount >= smallestLegend + smallestLegend - 1 &&
                oCount <= smallestLegend + smallestLegend + smallestLegend
              ) {
                el.typeIcon = orgMarker;
              } else {
                el.typeIcon = redMarker;
              }
            }else{
              el.typeIcon = blueMarker;  
            }
          }else{
            el.typeIcon = blueMarker;
          }
        });

        console.log('aMapDataTemp>>>111', aMapDataTemp, aMapData)

        this.setState({
          mapData: aMapData,
          loading: false,
        });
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
        {/* <Loader isLoading={loading} /> */}
        {!loading && (
          <div className="">
            {/*<div className="">
              <div className="">
                <div className="card">
                  <div className="card-body">*/}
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
            />
            {/* <div className="leaflet-top leaflet-right">
              <div className="leaflet-control leaflet-bar">
                <div
                  className=""
                  onClick={() => this.props.toggleWidth()}
                  style={{
                    position: "absolute",
                    right: "9px",
                    background: "#1d2028",
                    top: "9px",
                    color: "#fff",
                    width: "30px",
                    height: "30px",
                    padding: "6px",
                    border: "1px solid #c8ced3",
                  }}
                >
                  <i className={"fas fa-expand"}></i>
                </div>
              </div>
            </div> */}
            {/* </div>
                </div>
              </div>
            </div>*/}
          </div>
        )}
        {/* {showMarker && currentMarker && (
          
          <Modal isOpen={showMarker} toggle={this.toggleMarker} size="md-down" className="facilityDetailsModal">
            <ModalHeader toggle={this.toggleMarker}>
              Facility Id#{currentMarker.id}
            </ModalHeader>
            <ModalBody className="px-3 py-2" style={modalStyle}>
              {<Facilitydetails data={currentMarker} /> }
              <p ref={ref => this.fooRef = ref} data-tip='tooltip'>ttttbtbtthht</p>
              <button onClick={() => { ReactTooltip.show(this.fooRef) }}>awdwd</button>
              <ReactTooltip>
                <Facilitydetails data={currentMarker} />
              </ReactTooltip>
             </ModalBody>
          </Modal>
        )} */}
      </>
    );
  }
}

const mapStateToProps = ({ communityData, selectedLang, globalFilters }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
    globalFilters: globalFilters,
    roleId: communityData.roleId ? communityData.roleId : ""
  };
};

const modalStyle = {
  maxHeight: "450px",
  height: "450px",
  overflow: "auto",
};

export default connect(mapStateToProps, null)(FacilityMap);
