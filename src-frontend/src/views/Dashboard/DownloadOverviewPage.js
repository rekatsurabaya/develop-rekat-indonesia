import React, { useEffect, useState } from "react";
import { compose, withProps, withHandlers } from "recompose";
import Spiderfy from "../Maps/Spiderfy";
import html2canvas from "html2canvas";
import { jsPDF } from "jspdf";
import { Alert } from "reactstrap";
import {
  withScriptjs,
  withGoogleMap,
  GoogleMap,
  Marker,
} from "react-google-maps";
import { mapStyles, defaultCenter } from "../../data/mapconfig";
import { MarkerClusterer } from "react-google-maps/lib/components/addons/MarkerClusterer";
import Select from "react-select";
import ChartComponent from "../../components/highcharts/ChartComponent";
import { MapContainer, TileLayer, GeoJSON, useMap } from "react-leaflet";
import { Trans } from "react-i18next";
import API from "../../services";
import * as URL from "../../services/urls";
import { googleMapsScriptUrl } from "../../config/runtime";
import Loader from "../../components/loaders/loader";
import { connect } from "react-redux";
import moment from "moment";
import { Container, Row, Col, Button, Form } from "react-bootstrap";
import {
  filterData,
  filterServiceData,
  computeLocationFilters,
  filterRegWithDep,
} from "./../../helper";
import { useTranslation } from "react-i18next";
import { successWarning, showAlert } from "../../components/core/errorhandling";
import "../../assets/css/flag-icon.css";
import { isEmpty } from "lodash";
import swal from "sweetalert";

const chart1 = {
  chart: {
    type: "column",
  },
  title: {
    style: {
      fontWeight: "bold",
      color: "red",
    },
    text: "",
  },
  xAxis: {
    labels: {
      style: {
        fontWeight: "bold",
      },
    },
    categories: [
      "BARRIERS TO TB HEALTH SERVICES",
      "BARRIERS TO TB SUPPORT SERVICES",
      "HUMAN RIGHTS VIOLATION",
      "TB STIGMA",
    ],
    crosshair: true,
  },
  yAxis: {
    labels: {
      format: "{value}%",
      style: {
        fontWeight: "bold",
      },
    },
    min: 0,
    title: {
      text: "",
    },
  },
  credits: {
    enabled: false,
  },
  tooltip: {
    headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
    pointFormat:
      '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
      '<td style="padding:0"><b>{point.y:,.0f}% </b></td></tr>',
    footerFormat: "</table>",
    shared: true,
    useHTML: true,
  },
  plotOptions: {
    column: {
      pointPadding: 0.2,
      borderWidth: 0,
      stacking: "normal",
      dataLabels: {
        format: "<b>{point.y}</b>%",
        enabled: true,

        style: {
          color: "white",
        },
      },
    },
  },
  series: [
    {
      name: "Treatment",
      data: [21, 100, 83, 30],
      color: "#02afca",
    },
    {
      name: "Testing",
      data: [72, null, 17, 70],
      color: "#ff0066",
    },
    {
      name: "Screening",
      data: [7, null, null, null],
      color: "#f2a900",
    },
  ],

  exporting: {},
};

// const chart5 = {
//   chart: {
//     type: "column",
//   },
//   title: {
//     style: {
//       fontWeight: "bold",
//       color: "red",
//     },
//     text: "",
//   },
//   /*subtitle: {
//       text: 'Data Source: Data source name',
//        floating: false,
//        useHTML: true,
//     align: 'left',
//     x: 10,
//     verticalAlign: 'bottom',
//     y: 15,
//     style: {
//       fontSize: '9px',
//       color: '#014363',
//       fontWeight: 'bold',
//     }
//   },*/
//   xAxis: {
//     labels: {
//       style: {
//         fontWeight: "bold",
//       },
//     },
//     categories: ["17-30", "31-45", "46-65", "66 or Older"],
//     crosshair: true,
//   },
//   yAxis: {
//     labels: {
//       format: "{value}",
//       style: {
//         fontWeight: "bold",
//       },
//     },
//     min: 0,
//     title: {
//       text: "",
//     },
//   },
//   credits: {
//     enabled: false,
//   },
//   tooltip: {
//     headerFormat: '<span style="font-size:12px">{point.key}</span><table>',
//     pointFormat:
//       '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
//       '<td style="padding:0"><b>{point.y:,.0f}% </b></td></tr>',
//     footerFormat: "</table>",
//     shared: true,
//     useHTML: true,
//   },
//   plotOptions: {
//     column: {
//       pointPadding: 0.2,
//       borderWidth: 0,
//       stacking: "normal",
//       dataLabels: {
//         format: "{point.y}%",
//         enabled: true,

//         style: {
//           //fontWeight: 'bold',
//           textShadow: false,
//           color: "#1F2227",
//         },
//       },
//     },
//   },
//   series: [
//     {
//       name: "",
//       data: [
//         { y: 61, color: "#ff0066" },
//         { y: 29, color: "#02afca" },
//         { y: 9, color: "#f2a900" },
//         { y: 1, color: "#4472C4" },
//       ],
//       showInLegend: false,
//     },
//   ],

//   exporting: {},
// };

let selectedValueForDD = 50;
let localVar = {};

const DownloadOverviewPage = ({
  UUID,
  languageId,
  globalFilters,
  languageList,
  roleId,
}) => {
  const [dataDD, setDataDD] = useState(false);
  const tConvertcols = (p_cols) => {
    return p_cols.map((e) => {
      return { ...e, text: t(e.text) };
    });
  };

  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [allLangFilter, setAllLangFilter] = useState([]);
  const [communityMaster, setCommunityMaster] = useState([]);

  const [communityLocation, setcommunityLocation] = useState({
    lat: 19.2183,
    lon: 72.9781,
  });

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
    label: "Please select district",
    obj: "",
  });

  const [graphData, setgrpahData] = useState([]);
  const [countOfCasesRaised, setcountOfCasesRaised] = useState([]);

  const [graphOne, setGraphOne] = useState(false);
  const [graphTwo, setGraphTwo] = useState(false);
  const [graphThree, setGraphThree] = useState(false);
  const [graphFour, setGraphFour] = useState(false);
  const [fromDate, setfromDate] = useState("");
  const [toDate, settoDate] = useState("");

  const [title, setTitle] = useState("");

  const [markerPoints, setMarkerPoints] = useState([
    {
      latitude: 45.0221928,
      longitude: 25.7181375,
    },

    {
      latitude: 9.93491976912694,
      longitude: 30.90665816515684,
    },

    {
      latitude: 11.93491976912694,
      longitude: 48.90665816515684,
    },

    {
      latitude: -26.0402706,
      longitude: 56.3277578,
    },
  ]);

  const [showMap, setShowMap] = useState(null);

  useEffect(() => {
    getAllLangFilter();
    setShowMap(true);
  }, []);

  const MapWithAMarkerClusterer = compose(
    withProps({
      googleMapURL: googleMapsScriptUrl,
      loadingElement: <div style={{ height: `100%` }} />,
      containerElement: (
        <div
          style={{ height: `230px`, paddingTop: `20px`, borderRadius: `10px` }}
        />
      ),
      mapElement: <div style={{ height: `100%` }} />,
    }),
    withHandlers({
      onMarkerClustererClick: () => (markerClusterer) => {
        const clickedMarkers = markerClusterer.getMarkers();
        // console.log(`Current clicked markers length: ${clickedMarkers.length}`);
        // console.log(clickedMarkers);
      },
    }),
    withScriptjs,
    withGoogleMap
  )((props) => (
    <GoogleMap
      defaultZoom={2}
      center={{ lat: 41, lng: 41 }}
      options={{
        styles: mapStyles,
        streetViewControl: false,
        mapTypeControl: false,
      }}
    >
      <MarkerClusterer
        averageCenter
        enableRetinaIcons
        gridSize={60}
        minimumClusterSize={10}
      >
        <Spiderfy>
          {markerPoints &&
            markerPoints.map((marker, index) => {
              return (
                <Marker
                  key={index}
                  position={{
                    lat: parseFloat(marker.latitude),
                    lng: parseFloat(marker.longitude),
                  }}
                  onClick={() => props.onMarkerClick(marker)}
                  zIndex={index}
                />
              );
            })}
        </Spiderfy>
      </MarkerClusterer>
    </GoogleMap>
  ));

  let charTwoData = (item) => {
    if (Object.keys(item).length > 0) {
      let arr;
      let total;
      let tempArr = [];
      if (Object.keys(item.PeopleReportingTBChallenge) == null) {
        arr = ["AVAILABILITY", "ACCESSIBILITY", "ACCEPTABILITY", "QUALITY"];
        tempArr = [0, 0, 0, 0];
      } else {
        arr = Object.keys(item.PeopleReportingTBChallenge);
        total = Object.values(item.PeopleReportingTBChallenge);
        // console.log("totalTwo",total)
        let sum;
        if (total.length > 0) {
          sum = total.reduce((accumulator, value) => {
            return accumulator + value;
          }, 0);
        }

        // console.log("sum",sum)
        if (arr.length > 0) {
          arr.forEach((ele) => {
            let percent = (item.PeopleReportingTBChallenge[ele] / sum) * 100;
            // console.log("perTwo",percent);
            if (isNaN(percent) == true) {
              tempArr.push(0);
            } else {
              tempArr.push(Math.round(percent));
            }
          });
          // console.log("chartTwo", tempArr);
        }
      }

      let chart2 = {
        chart: {
          type: "column",
        },
        title: {
          style: {
            fontWeight: "bold",
            color: "red",
          },
          text: "",
        },
        /*subtitle: {
          text: 'Data Source: Data source name',
           floating: false,
           useHTML: true,
        align: 'left',
        x: 10,
        verticalAlign: 'bottom',
        y: 15,
        style: {
          fontSize: '9px',
          color: '#014363',
          fontWeight: 'bold',
        }
      },*/
        xAxis: {
          labels: {
            style: {
              fontWeight: "bold",
            },
          },

          categories: [
            "ACCEPTABILITY",
            "ACCESSIBILITY",
            "QUALITY",
            "AVAILABILITY",
          ],
          crosshair: true,
        },
        yAxis: {
          labels: {
            format: "{value}%",
            style: {
              fontWeight: "bold",
            },
          },
          min: 0,
          title: {
            text: "",
          },
        },
        credits: {
          enabled: false,
        },
        tooltip: {
          headerFormat:
            '<span style="font-size:10px">{point.key}</span><table>',
          pointFormat:
            '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
            '<td style="padding:0"><b>{point.y:,.0f}% </b></td></tr>',
          footerFormat: "</table>",
          shared: true,
          useHTML: true,
        },
        plotOptions: {
          column: {
            pointPadding: 0.2,
            borderWidth: 0,
            //stacking: 'normal',
            dataLabels: {
              format: "<b>{point.y}</b>%",
              enabled: true,
              y: 35,
              style: {
                // fontWeight: 'bold',
                color: "white",
              },
            },
          },
        },
        series: [
          {
            name: "",
            data: tempArr,
            color: "#02afca",
            showInLegend: false,
          },
        ],

        exporting: {},
      };
      // console.log("chart", chart2);
      return chart2;
    }
  };

  let charTThreeData = (item) => {
    if (Object.keys(item).length > 0) {
      let legendsArr = Object.keys(item.TBReportedOverTime);
      let seriesArr = [];
      let categoiesData = Object.keys(item.TBReportedOverTime[legendsArr[0]]);
      // console.log("categoiesData", categoiesData);
      let color = ["#4472c4", "#02afca", "#a5a5a5", "#f2a900"];

      legendsArr &&
        legendsArr.length > 0 &&
        legendsArr.forEach((ele, index) => {
          let obj = {};
          obj["name"] = ele;
          obj["data"] = Object.values(item.TBReportedOverTime[ele]);
          obj["color"] = color[index];

          seriesArr.push(obj);
        });
      // console.log("seriesArr", seriesArr);

      const chart3 = {
        chart: {
          type: "line",
        },
        title: {
          style: {
            fontWeight: "bold",
            color: "red",
          },
          text: "",
        },
        /*subtitle: {
              text: 'Data Source: Data source name',
               floating: false,
               useHTML: true,
            align: 'left',
            x: 10,
            verticalAlign: 'bottom',
            y: 15,
            style: {
              fontSize: '9px',
              color: '#014363',
              fontWeight: 'bold',
            }
          },*/
        xAxis: {
          labels: {
            style: {
              fontWeight: "bold",
            },
          },
          categories: categoiesData,
          crosshair: true,
        },
        yAxis: {
          labels: {
            // format: '{value}%',
            style: {
              fontWeight: "bold",
            },
          },
          min: 0,
          title: {
            text: "",
          },
        },
        credits: {
          enabled: false,
        },
        tooltip: {
          headerFormat:
            '<span style="font-size:10px">{point.key}</span><table>',
          pointFormat:
            '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
            '<td style="padding:0"><b>{point.y:,.0f} </b></td></tr>',
          footerFormat: "</table>",
          shared: true,
          useHTML: true,
        },
        plotOptions: {
          line: {
            pointPadding: 0.2,
            borderWidth: 0,
            //stacking: 'normal',
            dataLabels: {
              format: "<b>{point.y}</b>",
              enabled: true,
              //  y:35,
              style: {
                // fontWeight: 'bold',
                color: "black",
              },
            },
          },
        },
        series: seriesArr,

        exporting: {},
      };

      return chart3;
    }
  };

  let chartFourData = (item) => {
    if (Object.keys(item).length > 0) {
      let subArr = Object.keys(item.PeopleReportingBarriers);
      let arr = Object.keys(item.PeopleReportingBarriers[subArr[0]]);

      let total = Object.values(item.PeopleReportingBarriers[subArr[0]]);

      let sum = total.reduce((accumulator, value) => {
        return accumulator + value;
      }, 0);

      let tempArr = [];
      if (arr.length > 0) {
        arr.forEach((ele) => {
          let percent =
            (item.PeopleReportingBarriers[subArr[0]][ele] / sum) * 100;
          // console.log(percent);
          if (isNaN(percent) == true) {
            tempArr.push(0);
          } else {
            tempArr.push(Math.round(percent));
          }
        });
        // console.log("newtemp", tempArr);
      }

      const chart4 = {
        chart: {
          type: "column",
        },
        title: {
          style: {
            fontWeight: "bold",
            color: "red",
          },
          text: "",
        },
        /*subtitle: {
          text: 'Data Source: Data source name',
           floating: false,
           useHTML: true,
        align: 'left',
        x: 10,
        verticalAlign: 'bottom',
        y: 15,
        style: {
          fontSize: '9px',
          color: '#014363',
          fontWeight: 'bold',
        }
      },*/
        xAxis: {
          labels: {
            style: {
              fontWeight: "bold",
            },
          },
          categories: arr,
          crosshair: true,
        },
        yAxis: {
          labels: {
            format: "{value}%",
            style: {
              fontWeight: "bold",
            },
          },
          min: 0,
          title: {
            text: "",
          },
        },
        credits: {
          enabled: false,
        },
        tooltip: {
          headerFormat:
            '<span style="font-size:10px">{point.key}</span><table>',
          pointFormat:
            '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
            '<td style="padding:0"><b>{point.y:,.0f}% </b></td></tr>',
          footerFormat: "</table>",
          shared: true,
          useHTML: true,
        },
        plotOptions: {
          column: {
            pointPadding: 0.2,
            borderWidth: 0,
            //stacking: 'normal',
            dataLabels: {
              format: "<b>{point.y}</b>%",
              enabled: true,
              //  y:35,
              style: {
                // fontWeight: 'bold',
                color: "black",
              },
            },
          },
        },
        series: [
          {
            name: "",
            data: tempArr,
            color: "#ff0066",
            showInLegend: false,
          },
        ],

        exporting: {},
      };

      // console.log("chart", chart4);
      return chart4;
    }
  };

  let chartSevenData = (item) => {
    if (Object.keys(item).length > 0) {
      let arr;
      let total;
      let tempArr = [];
      if (item.Demographics[0].answerCount == null) {
        arr = ["17 to 30", "31 to 45", "46 to 65", "66 or Older"];
        tempArr = [0, 0, 0, 0];
      } else {
        // console.log("arr", arr);
        arr = Object.keys(item.Demographics[0].answerCount);
        total = Object.values(item.Demographics[0].answerCount);
        let color = ["#ff0066", "#02afca", "#f2a900", "#4472C4"];
        let sum = total.reduce((accumulator, value) => {
          return accumulator + value;
        }, 0);

        if (arr.length > 0) {
          arr.forEach((ele, index) => {
            let percent = (item.Demographics[0].answerCount[ele] / sum) * 100;
            // console.log(percent);
            if (isNaN(percent) == true) {
              let obj = {};
              obj["y"] = 0;
              obj["color"] = color[index];
              tempArr.push(obj);
            } else {
              let obj = {};
              obj["y"] = Math.round(percent);
              obj["color"] = color[index];
              tempArr.push(obj);
            }
          });
          // console.log("temp", tempArr);
        }
      }

      const chart5 = {
        chart: {
          type: "column",
        },
        title: {
          style: {
            fontWeight: "bold",
            color: "red",
          },
          text: "",
        },
        /*subtitle: {
          text: 'Data Source: Data source name',
           floating: false,
           useHTML: true,
        align: 'left',
        x: 10,
        verticalAlign: 'bottom',
        y: 15,
        style: {
          fontSize: '9px',
          color: '#014363',
          fontWeight: 'bold',
        }
      },*/
        xAxis: {
          labels: {
            style: {
              fontWeight: "bold",
            },
          },
          categories: arr,
          crosshair: true,
        },
        yAxis: {
          labels: {
            format: "{value}",
            style: {
              fontWeight: "bold",
            },
          },
          min: 0,
          title: {
            text: "",
          },
        },
        credits: {
          enabled: false,
        },
        tooltip: {
          headerFormat:
            '<span style="font-size:12px">{point.key}</span><table>',
          pointFormat:
            '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
            '<td style="padding:0"><b>{point.y:,.0f}% </b></td></tr>',
          footerFormat: "</table>",
          shared: true,
          useHTML: true,
        },
        plotOptions: {
          column: {
            pointPadding: 0.2,
            borderWidth: 0,
            stacking: "normal",
            dataLabels: {
              format: "{point.y}%",
              enabled: true,

              style: {
                //fontWeight: 'bold',
                textShadow: false,
                color: "#1F2227",
              },
            },
          },
        },
        series: [
          {
            name: "",
            data: tempArr,
            showInLegend: false,
          },
        ],

        exporting: {},
      };

      // console.log("chart", chart5);
      return chart5;
    }
  };

  let pieChartData = (item) => {
    if (Object.keys(item).length > 0) {
      let arr;
      let tempArr = [];
      let total;
      if (item.Demographics[1].answerCount == null) {
        tempArr = [
          {
            name: "Male",
            y: 0,
            color: "#f2a900",
            //sliced: true,
            //selected: true
          },
          {
            name: "Female",
            y: 0,
            color: "#02AFCA",
          },
        ];
      } else {
        arr = Object.keys(item.Demographics[1].answerCount);
        let color = ["#f2a900", "#02AFCA"];
        // console.log("arr", arr);
        total = Object.values(item.Demographics[1].answerCount);

        let sum = total.reduce((accumulator, value) => {
          return accumulator + value;
        }, 0);
        // console.log("sum", sum);

        if (arr.length > 0) {
          arr.forEach((ele, index) => {
            // console.log("answer", item.Demographics[1].answerCount[ele]);
            let percent = (item.Demographics[1].answerCount[ele] / sum) * 100;
            // console.log("percentage", percent);
            if (isNaN(percent) == true) {
              let obj = {};

              obj["name"] = ele;
              obj["y"] = 0;
              obj["color"] = color[index];
              tempArr.push(obj);
            } else {
              let obj = {};
              obj["name"] = ele;
              obj["y"] = Math.round(percent);
              obj["color"] = color[index];
              tempArr.push(obj);
            }
          });
          // console.log("pie", tempArr);
        }
      }

      let chart6 = {
        chart: {
          plotBackgroundColor: null,
          plotBorderWidth: 0,
          plotShadow: false,
        },
        title: {
          style: {
            fontWeight: "bold",
            color: "red",
          },
          text: "",
        },
        credits: {
          enabled: false,
        },
        /* subtitle: {
          text: 'Data Source: <a href="https://fdoh.maps.arcgis.com/apps/opsdashboard/index.html#/8d0de33f260d444c852a615dc7837c86">Florida Department of Health, Division of Disease Control and Health Protection</a>',
          floating: false,
          align: 'left',
          x: 10,
          verticalAlign: 'bottom',
          y: 2,
          style: {
            fontSize: '9px',
            color: '#014363',
            fontWeight: 'bold'
          }
        },*/

        tooltip: {
          useHTML: true,
          headerFormat:
            '<span style="font-size:12px">{point.key}</span><table>',
          pointFormat: ": <b>{point.y}</b>%",
          shared: true,
        },
        accessibility: {
          point: {
            valueSuffix: "%",
          },
        },

        series: [
          {
            type: "pie",
            name: "",
            //innerSize: '50%',
            data: tempArr,
          },
        ],

        plotOptions: {
          pie: {
            allowPointSelect: true,
            cursor: "pointer",
            dataLabels: {
              style: {
                fontSize: "15px",
                // color: 'white',
                fontWeight: "bold",
              },
              distance: -50,
              /*x:50,
                  y:50,*/
              format: "<b>{point.y}</b>%",
              enabled: true,
            },
            showInLegend: true,
          },
        },

        exporting: {},
      };

      return chart6;
    }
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

  const loadRecord = () => {
    setLoading(true);
    let oGetRoleTypeRequest = {
      communityId: UUID,
      limitFrom: 0,
      limitTo: selectedValueForDD,
      loadAllData: selectedValueForDD === 0 ? true : false,
      roleId: roleId,
      isDefaultFilters: true,
    };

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

      let otherLanguages = allLangFilter.filter(
        (ol, i) => ol?.languageId !== languageId
      );

      if (dateFilter) {
        oTempFilters.dateFilter = {
          from: dateFilter.from + 'T00:00:00',
          to: sToDate+ 'T23:59:59',
        };
      }
      if (registrationInfoFilter) {
        let formattedregisrationarr = filterRegWithDep(registrationInfoFilter);

        // console.log(
        //   "registrationInfoFilter>>",
        //   registrationInfoFilter,
        //   formattedregisrationarr,
        //   otherLanguages
        // );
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

        // console.log("regotherlang>>>11", regotherlang);

        let alllangregcombinearr = [
          ...formattedregisrationarr,
          ...regotherlang,
        ];
        oTempFilters.registrationInfoFilter = alllangregcombinearr;

        // console.log("registrationInfoFilter>>>3434", alllangregcombinearr);
      }
      if (locationFilters && locationFilters.length) {
        oTempFilters.locationFilters = computeLocationFilters(locationFilters);
      }

      if (serviceFilters) {
        oTempFilters.serviceFilters = filterServiceData(serviceFilters);
      }
      if (nearmeFilters && nearmeFilters.length) {
        oTempFilters.nearmeFilters = nearmeFilters.map((e) => e[0]);
      }
      if (caseStatusFilter && caseStatusFilter.length) {
        oTempFilters.caseStatusFilter = caseStatusFilter.map((e) => e[0]);
      }
      oGetRoleTypeRequest.globalFilters = oTempFilters;

      if (oGetRoleTypeRequest.hasOwnProperty("registrationInfoFilter")) {
        oGetRoleTypeRequest["isDefaultFilters"] = false;
      }
    }
  };

  useEffect(() => {
    let oRequest = {
        id: UUID,
      },
      oCountryRequest = {
        communityId: UUID,
        levelId: 1,
      },
      oComDetails = API.post(URL.getCommunityAndBranding, oRequest),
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
          // console.log("value", MasterCountry);
          let oData = communityDetails.data.data,
            { latitude, longitude, locationMappedCommunity } = oData;

          localVar = locationMappedCommunity;

          // console.log("MasterCountry", MasterCountry);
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
            // console.log("tempList", tempList);

            setselectedCountry(tempList[0]);
          }
        }
      )
      .catch((e) => {
        console.log(e);
        showAlert();
        setLoading(false);
      });
  }, [UUID]);

  useEffect(() => {
    setgrpahData([]);
    // console.log("selected", selectedCountry);
    if (
      Object.keys(selectedCountry).length > 0 &&
      selectedProvince.value == "Select"
    ) {
      setmasterDistrictList([]);

      let oRequest = {
        communityId: UUID,
        countryId: selectedCountry.value,
        levelId: 2,
      };
      // ogetMasterProvince = API.post(
      //   URL.getMasterProvinceByCountryId,
      //   oRequest
      // );

      API.post(URL.getMasterProvinceByCommunityIDandLevelIdandIso, oRequest)
        .then((res) => {
          setLoading(false);
          if (res && res.data && Array.isArray(res.data.data)) {
            let tempList = [];
            res.data.data.forEach((e) => {
              tempList.push({
                value: e.provinceid,
                label: e.provincename,
                obj: e,
              });
            });

            setmasterProvinceList(tempList);
          }
        })
        .catch((e) => {
          setLoading(false);
          console.log(e);
        });

      let countryData = {};
      if (fromDate == "") {
        settoDate("");
      }

      if (fromDate == "" && toDate == "") {
        countryData = {
          communityId: UUID,
          languageId: languageId,
          locationFilters: {
            country: selectedCountry.obj.countryaliasname,
          },
        };
      } else if (fromDate != "" && toDate != "") {
        // settoDate("")
        countryData = {
          communityId: UUID,
          languageId: languageId,
          locationFilters: {
            country: selectedCountry.obj.countryaliasname,
          },
          dateFilter: {
            from: fromDate,
            to: toDate,
          },
        };
      }

      // console.log("json", countryData);
      if (Object.keys(countryData).length > 0) {
        let oReqCountryData = API.post(URL.getPdfOneImpactJson, countryData);
        setLoading(true);
        Promise.all([oReqCountryData])
          .then(([oCountryDataRes]) => {
            
            let countryResponse =
              oCountryDataRes && oCountryDataRes.data
                ? oCountryDataRes.data
                : [];
            if (
              countryResponse.data &&
              Object.keys(countryResponse.data).length > 0
            ) {
              setgrpahData(countryResponse.data);
              setLoading(false);
            }
          })
          .catch((error) => {
            console.log(error);
            setLoading(false);
          });
      }
    }
  }, [selectedCountry, selectedProvince, fromDate, toDate]);

  useEffect(() => {
    setgrpahData([]);
    // console.log("selectedProvince", selectedProvince);

    setselectedDistrict({ value: "Select", label: "Please select district" });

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
      };

      API.post(URL.getMasterDistrictCommunitywise, oRequest)
        .then((res) => {
          setLoading(false);
          if (res && res.data && Array.isArray(res.data.data)) {
            let tempList = [];
            res.data.data.forEach((e) => {
              tempList.push({
                value: e.districtid,
                label: e.districtname,
                obj: e,
              });
            });

            setmasterDistrictList(tempList);
          }
        })
        .catch((e) => {
          setLoading(false);
          console.log(e);
        });
      // setLoading(true);

      // let countryProvinceData = {
      //   communityId: UUID,
      //   languageId: 1, //languageId,
      //   locationFilters: {
      //     country: selectedCountry.obj.countryaliasname,
      //     province: selectedProvince.obj.provincealiasname,
      //   },
      // };

      // console.log("countryProvince", countryProvinceData);

      //   let oReqcountryProvinceData = API.post(
      //     URL.getPdfOneImpactJson,
      //     countryProvinceData
      //   );
      //   Promise.all([oReqcountryProvinceData])
      //     .then(([ocountryProvinceDataRes]) => {
      //       let countryProvinceDataRespose =
      //         ocountryProvinceDataRes && ocountryProvinceDataRes.data
      //           ? ocountryProvinceDataRes.data
      //           : [];
      //       // console.log("provinceData", countryProvinceDataRespose.data);
      //       setgrpahData(countryProvinceDataRespose.data);
      //       setLoading(false);
      //     })
      //     .catch((error) => {
      //       console.log(error);
      //       setLoading(false);
      //     });
    }
  }, [selectedProvince]);

  useEffect(() => {
    if (fromDate == "") {
      settoDate("");
    }

    if (
      selectedCountry.value !== "Select" &&
      selectedProvince.value !== "Select" &&
      selectedDistrict.value == "Select" &&
      fromDate == "" &&
      toDate == ""
    ) {
      setgrpahData([]);

      let allData = {
        communityId: UUID,
        languageId: 1, //languageId,
        locationFilters: {
          country: selectedCountry.obj.countryaliasname,
          province: selectedProvince.obj.provincealiasname,
        },
      };

      // console.log("province with no Date", allData);

      if (Object.keys(allData).length > 0) {
        let oReqallDataData = API.post(URL.getPdfOneImpactJson, allData);
        setLoading(true);
        Promise.all([oReqallDataData])
          .then(([oReqallDataDataRes]) => {
            let oallDataDataRespose =
              oReqallDataDataRes && oReqallDataDataRes.data
                ? oReqallDataDataRes.data
                : [];
            // console.log("allData", oallDataDataRespose.data);
            setgrpahData(oallDataDataRespose.data);
            setLoading(false);
          })
          .catch((error) => {
            console.log(error);
            setLoading(false);
          });
      }
    }

    if (
      selectedCountry.value !== "Select" &&
      selectedProvince.value !== "Select" &&
      selectedDistrict.value !== "Select" &&
      fromDate == "" &&
      toDate == ""
    ) {
      setgrpahData([]);

      let allData = {
        communityId: UUID,
        languageId: 1, //languageId,
        locationFilters: {
          country: selectedCountry.obj.countryaliasname,
          province: selectedProvince.obj.provincealiasname,
          district: selectedDistrict.obj.districtaliasname,
        },
      };

      // console.log("allData With no date", allData);
      if (Object.keys(allData).length > 0) {
        let oReqallDataData = API.post(URL.getPdfOneImpactJson, allData);
        setLoading(true);
        Promise.all([oReqallDataData])
          .then(([oReqallDataDataRes]) => {
            let oallDataDataRespose =
              oReqallDataDataRes && oReqallDataDataRes.data
                ? oReqallDataDataRes.data
                : [];
            // console.log("allData", oallDataDataRespose.data);
            setgrpahData(oallDataDataRespose.data);
            setLoading(false);
          })
          .catch((error) => {
            console.log(error);
            setLoading(false);
          });
      }
    }
  }, [selectedDistrict, fromDate, toDate]);

  useEffect(() => {
    if (
      Object.keys(selectedCountry).length > 0 &&
      Object.keys(selectedProvince).length > 0 &&
      selectedProvince.value !== "Select" &&
      selectedDistrict.value == "Select" &&
      fromDate !== "" &&
      toDate !== ""
    ) {
      let allData = {
        communityId: UUID,
        languageId: 1, //languageId,
        locationFilters: {
          country: selectedCountry.obj.countryaliasname,
          province: selectedProvince.obj.provincealiasname,
        },
        dateFilter: {
          from: fromDate,
          to: toDate,
        },
      };
      // console.log("province with Date", allData);
      if (Object.keys(allData).length > 0) {
        let oReqallDataData = API.post(URL.getPdfOneImpactJson, allData);
        setLoading(true);
        Promise.all([oReqallDataData])
          .then(([oReqallDataDataRes]) => {
            let oallDataDataRespose =
              oReqallDataDataRes && oReqallDataDataRes.data
                ? oReqallDataDataRes.data
                : [];
            // console.log("allData", oallDataDataRespose.data);
            setgrpahData(oallDataDataRespose.data);
            setLoading(false);
          })
          .catch((error) => {
            console.log(error);
            setLoading(false);
          });
      }
    }

    if (
      Object.keys(selectedDistrict).length > 0 &&
      selectedProvince.value !== "Select" &&
      selectedDistrict.value !== "Select" &&
      fromDate !== "" &&
      toDate !== ""
    ) {
      setgrpahData([]);

      let allData = {
        communityId: UUID,
        languageId: 1, //languageId,
        locationFilters: {
          country: selectedCountry.obj.countryaliasname,
          province: selectedProvince.obj.provincealiasname,
          district: selectedDistrict.obj.districtaliasname,
        },
        dateFilter: {
          from: fromDate,
          to: toDate,
        },
      };
      // console.log("allData With with date", allData);
      if (Object.keys(allData).length > 0) {
        let oReqallDataData = API.post(URL.getPdfOneImpactJson, allData);
        setLoading(true);
        Promise.all([oReqallDataData])
          .then(([oReqallDataDataRes]) => {
            let oallDataDataRespose =
              oReqallDataDataRes && oReqallDataDataRes.data
                ? oReqallDataDataRes.data
                : [];
            // console.log("allData", oallDataDataRespose.data);
            setgrpahData(oallDataDataRespose.data);
            setLoading(false);
          })
          .catch((error) => {
            console.log(error);
            setLoading(false);
          });
      }
    }
  }, [selectedDistrict, fromDate, toDate]);

  // useEffect(() => {
  //   setgrpahData([]);

  // },[selectedProvince,fromDate,toDate])

  const downloadAsPdf = () => {
    setLoading(true);
    // const date = moment(new Date()).format("MMMM YYYY");
    const input = document.getElementById("pdfSection1");
    const divHeight = input.clientHeight;
    const divWidth = input.clientWidth;
    const ratio = divHeight / divWidth;

    html2canvas(input, { allowTaint: true, useCORS: true }).then((canvas) => {
      const imgData = canvas.toDataURL("image/jpeg");
      const pdfDOC = new jsPDF("1", "mm", "a0");

      const width = pdfDOC.internal.pageSize.getWidth();
      let height = pdfDOC.internal.pageSize.getHeight();
      height = ratio * width;

      pdfDOC.addImage(imgData, "JPEG", 15, 40, width - 20, height - 25);
      // PDF second page
      const input2 = document.getElementById("pdfSection2");
      const divHeight2 = input2.clientHeight;
      const divWidth2 = input2.clientWidth;
      const ratio2 = divHeight2 / divWidth2;
      html2canvas(input2, { allowTaint: true, useCORS: true }).then(
        (canvas) => {
          const imgData2 = canvas.toDataURL("image/jpeg");
          const width2 = pdfDOC.internal.pageSize.getWidth();
          let height2 = pdfDOC.internal.pageSize.getHeight();
          height2 = ratio2 * width2;

          pdfDOC.addPage();
          pdfDOC.addImage(imgData2, "JPEG", 15, 40, width2 - 20, height2 - 25);

          // PDF 3rd page
          const input3 = document.getElementById("pdfSection3");
          const divHeight3 = input3.clientHeight;
          const divWidth3 = input3.clientWidth;
          const ratio3 = divHeight3 / divWidth3;
          html2canvas(input3, { allowTaint: true, useCORS: true }).then(
            (canvas) => {
              const imgData3 = canvas.toDataURL("image/jpeg");
              const width3 = pdfDOC.internal.pageSize.getWidth();
              let height3 = pdfDOC.internal.pageSize.getHeight();
              height3 = ratio3 * width3;

              pdfDOC.addPage();
              pdfDOC.addImage(
                imgData3,
                "JPEG",
                15,
                40,
                width3 - 20,
                height3 - 25
              );
              // Download PDF
              pdfDOC.save("overview.pdf");
              setLoading(false);
            }
          );
        }
      );
    });
  };

  useEffect(() => {
    if (graphData && Object.keys(graphData).length > 0) {
      let tempArr = [];
      if (graphData.FacilitiesReported !== null) {
        let arr = Object.keys(graphData.FacilitiesReported);
        let total = Object.values(graphData.FacilitiesReported);

        let sum = total.reduce((accumulator, value) => {
          return accumulator + value.countOfCasesRaised;
        }, 0);

        arr.forEach((ele) => {
          let percent =
            (graphData.FacilitiesReported[ele].countOfCasesRaised / sum) * 100;
          tempArr.push(Math.round(percent));
        });
      }
      setcountOfCasesRaised([...tempArr]);
      // console.log("count", Object.keys(graphData.PeopleReportingBarriers)[0]);
    }
  }, [graphData]);

  return (
    <div className="container-fluid my-2">
      <Loader isLoading={loading} />
      <div className="row bgwhiteopaque mx-0px">
        <Row className="topRow">
          <div className="col-12">
            <p className="text-right mb-0">
              <Button variant="primary" onClick={() => downloadAsPdf()}>
                {t("Download PDF")}
              </Button>
            </p>
          </div>

          <div className="col-12">
            <Row>
              <Col xs>
                <Row>
                  <Col lg="12">
                    <label
                      htmlFor={`Country`}
                      className="col-form-label dorpdownLabel"
                    >
                      <Trans>Country</Trans>
                    </label>
                  </Col>
                  <Col lg="12">
                    <Select
                      name="Country"
                      placeholder={t("Country")}
                      options={masterCountryList}
                      // options={[{ value: "Select", label: "Please select country" },
                      // ...masterCountryList]}
                      value={selectedCountry}
                      onChange={(e) => setselectedCountry(e)}
                    />
                  </Col>
                </Row>
              </Col>
              <Col xs>
                <Row>
                  <Col lg="12">
                    <label
                      htmlFor={`Province`}
                      className="col-form-label dorpdownLabel"
                    >
                      <Trans>Province</Trans>
                    </label>
                  </Col>
                  <Col lg="12">
                    <Select
                      name="Province"
                      placeholder={t("Province")}
                      value={selectedProvince}
                      onChange={(e) => setselectedProvince(e)}
                      options={[
                        { value: "Select", label: t("Please select province")},
                        ...masterProvinceList,
                      ]}
                    />
                  </Col>
                </Row>
              </Col>
              <Col xs>
                <Row>
                  <Col lg="12">
                    <label
                      htmlFor={`District`}
                      className="col-form-label dorpdownLabel"
                    >
                      <Trans>District</Trans>
                    </label>
                  </Col>
                  <Col lg="12">
                    <Select
                      name="District"
                      placeholder={t("District")}
                      value={selectedDistrict}
                      onChange={(e) => setselectedDistrict(e)}
                      options={[
                        { value: "Select", label: "Please select district" },
                        ...masterDistrictList,
                      ]}
                    />
                  </Col>
                </Row>
              </Col>

              <Col xs>
                <Row className="dateColumn">
                  <Col lg="12">
                    <Form.Group>
                      <Form.Label>{t("From Date")}</Form.Label>
                      <Form.Control
                        type="date"
                        name="fromdate"
                        value={fromDate}
                        onChange={({ target }) => {
                          setfromDate(target.value);
                        }}
                      />
                    </Form.Group>
                  </Col>
                </Row>
              </Col>
              {fromDate && fromDate !== "" ? (
                <Col xs>
                  <Row className="dateColumn">
                    <Col lg="12">
                      <Form.Group>
                        <Form.Label>{t("To Date")}</Form.Label>
                        <Form.Control
                          type="date"
                          name="todate"
                          value={toDate}
                          min={fromDate}
                          onChange={({ target }) => {
                            settoDate(target.value);
                          }}
                        />
                      </Form.Group>
                    </Col>
                  </Row>
                </Col>
              ) : (
                ""
              )}
            </Row>
          </div>
        </Row>
      </div>

      {/* download button pdf */}
      {/* <Row className="justify-content-md-end text-right mt-2 mb-2">
    <Col lg="2">
      <Button variant="primary" onClick={() => downloadAsPdf()}>
        {t("Download PDF")}
      </Button>
    </Col>
    </Row> */}
      <div className="pdfmaindiv">
        <div id="pdfSection1">
          <div className="row bgwhiteopaque mx-0px">
            <Row className="topRow">
              <div className="col-9">
                {/* <Row>
              <Col lg="4">
                <Row>
                  <Col lg="4">
                    <label
                      htmlFor={`Country`}
                      className="ml-4 col-form-label dorpdownLabel"
                    >
                      <Trans>Country</Trans>
                    </label>
                  </Col>
                  <Col lg="8">
                    <Select
                      name="Country"
                      placeholder={t("Country")}
                      options={masterCountryList}
                      value={selectedCountry}
                      onChange={(e) => setselectedCountry(e)}
                    />
                  </Col>
                </Row>
              </Col>
              <Col lg="4">
                <Row>
                  <Col lg="4">
                    <label
                      htmlFor={`Province`}
                      className="ml-4 col-form-label dorpdownLabel"
                    >
                      <Trans>Province</Trans>
                    </label>
                  </Col>
                  <Col lg="8">
                    <Select
                      name="Province"
                      placeholder={t("Province")}
                      value={selectedProvince}
                      onChange={(e) => setselectedProvince(e)}
                      options={[{ value: "Select", label: "Please select province" },
                        ...masterProvinceList]}
                    />
                  </Col>
                </Row>
              </Col>
              <Col lg="4">
                <Row>
                  <Col lg="4">
                    <label
                      htmlFor={`District`}
                      className="ml-4 col-form-label dorpdownLabel"
                    >
                      <Trans>District</Trans>
                    </label>
                  </Col>
                  <Col lg="8">
                    <Select
                      name="District"
                      placeholder={t("District")}
                      value={selectedDistrict}
                      onChange={(e) => setselectedDistrict(e)}
                      options={[{ value: "Select", label: "Please select district" },...masterDistrictList]}
                    />
                  </Col>
                </Row>
              </Col>
            </Row> */}
              </div>

              <div className="col-3">
                <p className="text-right mb-0">
                  <div className="oilogobg"></div>
                </p>
              </div>
            </Row>
          </div>
          <div className="row bgwhiteopaque mx-0px pb-20px">
            <div className="col-3 pr-0px">
              <div className="flagcircle">
                {/* <div className="countryflag"></div> */}
                {Object.keys(selectedCountry).length > 0 ? (
                  <span
                    className={`countryflagimg flag-icon flag-icon-${
                      Object.keys(selectedCountry).length > 0
                        ? selectedCountry.obj.countryisocode.toLowerCase()
                        : ""
                    }`}
                  ></span>
                ) : (
                  ""
                )}

                {/* <img
              src={require("../../assets/images/mozflag.png")}
              alt="gallary"
              className="countryflagimg"
            /> */}
              </div>
            </div>
            <div className="col-9 pl-0px">
              <div className="countryheadertext">
                <p className="countryheading">
                  {Object.keys(selectedCountry).length > 0
                    ? selectedCountry.label.toUpperCase()
                    : ""}
                </p>
                <div className="yellowborderdiv"></div>
                <p className="countrysubheading">
                  {selectedProvince.value !== "Select" &&
                  selectedDistrict.value !== "Select"
                    ? "District Level Data"
                    : selectedProvince.value !== "Select" &&
                      selectedDistrict.value == "Select"
                    ? "Province Level Data"
                    : "Country Level Data"}
                </p>
              </div>
              {/* code changed */}
            </div>
          </div>
          {graphData && Object.keys(graphData).length > 0 
          && (( fromDate == "" && toDate == "") || ( fromDate != "" && toDate != ""))
          ?  (
            <>
              <div className="row mx-20px pb-20px mapholderdiv">
                {showMap && showMap == true ? (
                  <div className="col-6">
                    <MapWithAMarkerClusterer UUID={UUID} />
                  </div>
                ) : (
                  ""
                )}

                <div className="col-6">
                  <p className="maptitle">Background</p>
                  {graphData && Object.keys(graphData).length > 0 ? (
                    <>
                      <p>
                        <span className="colorpink fw-bold">
                          {graphData.BackGround.totalCaseRased}
                        </span>{" "}
                        TB challenges have been reported by{" "}
                        <span className="colorpink fw-bold">
                          {graphData.BackGround.userRaisedCase}
                        </span>{" "}
                        unique people affected by TB.
                      </p>
                      <p>
                        <span className="colorpink fw-bold">
                          {graphData.BackGround.numberOfApplicantAndGuestUsers}
                        </span>{" "}
                        people affected by TB have onboarded into the{" "}
                        <b>
                          iMonitor NextGn
                          {" " + selectedCountry.label}
                        </b>{" "}
                        application from the period{" "}
                        <span className="colorpink fw-bold">
                          {fromDate !== "" && toDate !== ""
                            ? moment(fromDate).format("Do MMMM YYYY")
                            : moment(
                                graphData.BackGround.CommunityStartDate
                              ).format("Do MMMM YYYY")}
                        </span>{" "}
                        to{" "}
                        <span className="colorpink fw-bold">
                          {fromDate !== "" && toDate !== ""
                            ? moment(toDate).format("Do MMMM YYYY")
                            : moment(graphData.BackGround.TodaysDate).format(
                                "Do MMMM YYYY"
                              )}
                        </span>
                        .
                      </p>
                    </>
                  ) : (
                    <p></p>
                  )}
                </div>
              </div>

              <div className="row mx-5px pb-20px ">
                {/* <div className="col-6">
                  <div className="chartholderdiv">
                  <p className="charttitle">Cascade of Care</p>
                  <div className="chartcontainer">
                  <ChartComponent
                  options={chart1}
                  className=""
                  showBtns={true}
                  hideDropdown={true}
                />
                </div>
                </div>
                </div> */}
                <div className="col-12">
                  <div className="chartholderdiv">
                    <p className="charttitle">PEOPLE REPORTING TB CHALLENGES</p>
                    <div className="chartcontainer">
                      {graphTwo ? (
                        <Alert
                          variant="warning"
                          className="text-center alert-warning my-3"
                        >
                          {t("No data is available for this category")}
                        </Alert>
                      ) : (
                        <ChartComponent
                          options={charTwoData(graphData)}
                          className=""
                          showBtns={true}
                          hideDropdown={true}
                        />
                      )}
                    </div>
                  </div>
                </div>
              </div>
            </>
          ) : 
          graphData && Object.keys(graphData).length == 0 && fromDate != "" && toDate == "" ?
          (
            <Alert variant="info" className="text-center alert-info my-3">
              {t("Please select end date!")}
            </Alert>
          ):
          (
            <Alert variant="warning" className="text-center alert-warning my-3">
              {t("Data not available!")}
            </Alert>
          )
          }
        </div>

        {graphData && Object.keys(graphData).length > 0 ? (
          <>
            <div id="pdfSection2">
              <div className="row mx-5px pb-20px ">
                <div className="col-6">
                  <div className="chartholderdiv">
                    <p className="charttitle">
                      TB CHALLENGES REPORTED OVERTIME
                    </p>
                    <div className="chartcontainer">
                      <ChartComponent
                        options={charTThreeData(graphData)}
                        className=""
                        showBtns={true}
                        hideDropdown={true}
                      />
                    </div>
                  </div>
                </div>
                <div className="col-6">
                  <div className="chartholderdiv">
                    <p className="charttitle">
                      PEOPLE REPORTING{" "}
                      {graphData && Object.keys(graphData).length > 0
                        ? Object.keys(graphData.PeopleReportingBarriers)[0]
                        : ""}
                    </p>
                    <div className="chartcontainer">
                      <ChartComponent
                        options={chartFourData(graphData)}
                        className=""
                        showBtns={true}
                        hideDropdown={true}
                      />
                    </div>
                  </div>
                </div>
              </div>

              <div className="row mx-20px pb-20px mt-0px ">
                <div className="col-12 tablediv">
                  <p className="charttitle">
                    TOP 10 FACILITIES WHERE MORE TB CHALLENGES HAVE BEEN
                    REPORTED
                  </p>
                  <div className="table-responsive">
                    <table className="table table-bordered">
                      <thead>
                        <tr>
                          <th>Name of the Facility</th>
                          <th>Province</th>
                          <th>Number of barriers reported</th>
                          <th>Number of unique people reporting barriers</th>
                        </tr>
                      </thead>
                      <tbody>
                        {graphData &&
                        Object.keys(graphData).length > 0 &&
                        countOfCasesRaised &&
                        countOfCasesRaised.length > 0 ? (
                          graphData.FacilitiesReported.map((ele, index) => {
                            return (
                              <>
                                <tr>
                                  <td>{ele.facilityName}</td>
                                  <td>{ele.state}</td>
                                  <td>{countOfCasesRaised[index]}%</td>
                                  <td>{ele.countofPeopleReported}</td>
                                </tr>
                              </>
                            );
                          })
                        ) : (
                          <tr>
                            <td colSpan={4}>
                              <Alert
                                variant="warning"
                                className="text-center alert-warning my-3"
                              >
                                {t("Data not available2!")}
                              </Alert>
                            </td>
                          </tr>
                        )}
                      </tbody>
                    </table>
                  </div>
                </div>
              </div>
            </div>

            <div id="pdfSection3">
              <div className="row mx-20px pb-20px mt-0px ">
                <div className="col-12 tablediv">
                  <p className="charttitle">
                    TOP 10 PEOPLE AFFECTED BY TB FACING BARRIERS
                  </p>
                  <div className="table-responsive">
                    <table className="table table-bordered">
                      <thead>
                        <tr>
                          <th>Unique User ID</th>
                          <th>Onboarding date</th>
                          <th>Number of barriers reported</th>
                          <th>Date of last barrier reported</th>
                        </tr>
                      </thead>
                      <tbody>
                        {Object.keys(graphData).length > 0 &&
                        graphData.Top10ReportBarriers.topTenUsersCasesRaiseData
                          .length > 0 ? (
                          graphData.Top10ReportBarriers.topTenUsersCasesRaiseData.map(
                            (ele) => {
                              return (
                                <>
                                  <tr>
                                    <td>{ele.userId}</td>
                                    <td>
                                      {moment(ele.onboardingDate).format(
                                        "dddd, MMMM Do, YYYY"
                                      )}
                                    </td>
                                    <td>{ele.casesRaise}</td>
                                    <td>
                                      {moment(ele.lastCaseRaised).format(
                                        "dddd, MMMM Do, YYYY"
                                      )}
                                    </td>
                                  </tr>
                                </>
                              );
                            }
                          )
                        ) : (
                          <tr>
                            <td colSpan={4}>
                              <Alert
                                variant="warning"
                                className="text-center alert-warning my-3"
                              >
                                {t("Data not available3!")}
                              </Alert>
                            </td>
                          </tr>
                        )}
                      </tbody>
                    </table>
                  </div>
                </div>
              </div>
              <div className="row mx-5px pb-20px ">
                <div className="col-6">
                  <div className="chartholderdiv">
                    <p className="charttitle">AGE</p>
                    <div className="chartcontainer">
                      <ChartComponent
                        options={chartSevenData(graphData)}
                        className=""
                        showBtns={true}
                        hideDropdown={true}
                      />
                    </div>
                  </div>
                </div>
                <div className="col-6">
                  <div className="chartholderdiv">
                    <p className="charttitle">GENDER</p>
                    <div className="chartcontainer">
                      <ChartComponent
                        options={pieChartData(graphData)}
                        className=""
                        showBtns={true}
                        hideDropdown={true}
                      />
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </>
        ) : (
          ""
        )}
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

export default connect(mapStateToProps, null)(DownloadOverviewPage);

// export default DownloadOverviewPage;
