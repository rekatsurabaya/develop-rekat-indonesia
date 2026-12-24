import React, { useEffect, useState } from "react";
import html2canvas from "html2canvas";
import { jsPDF } from "jspdf";
import { Alert } from "reactstrap";
import Select from "react-select";
import ChartComponent from "../../components/highcharts/ChartComponent";
import Highcharts from "highcharts";

import "leaflet-dvf";
import "leaflet-geometryutil";
import { Trans } from "react-i18next";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
import { connect } from "react-redux";
import moment from "moment";
import { Row, Col, Button, Form } from "react-bootstrap";
import {
  filterServiceData,
  computeLocationFilters,
  filterRegWithDep,
} from "./../../helper";
import { useTranslation } from "react-i18next";
import { showAlert } from "../../components/core/errorhandling";
import "../../assets/css/flag-icon.css";
import ProgressBar from "react-bootstrap/ProgressBar";
import { Card, CardBody } from "reactstrap";
import Programdashboardclone from "./Programdashboardclone";
import { logError } from "../../helper/auth";
import Tree from "react-d3-tree";

let selectedValueForDD = 50;
let localVar = {};

const DownloadOverviewPageSecond = ({
  UUID,
  languageId,
  globalFilters,
  languageList,
  roleId,
}) => {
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
        "Availability",
        "Accessibility",
        "Acceptibility",
        "Quality",
        "Stigma",
        "Discrimination",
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
        '<td style="padding:0"><b>{point.y:,.0f} </b></td></tr>',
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
          enabled: false,

          style: {
            color: "white",
          },
        },
      },
    },
    series: [
      {
        name: "Treatment",
        data: [200, 230, 50, 50, 150, 110],
        color: "#f8cbad",
      },
      {
        name: "Testing",
        data: [50, 100, 30, 100, 150, 80],
        color: "#ffe699",
      },
      {
        name: "Screening",
        data: [100, 50, 150, 50, 200, 250],
        color: "#2d9290",
      },
    ],

    exporting: {
      enabled: false,
    },
  };

  const chart2 = {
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
      categories: ["Availability", "Accessibility", "Acceptabality", "Quality"],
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
        data: [29, 20, 10, 41],
        color: "#02afca",
        showInLegend: false,
      },
    ],

    exporting: {},
  };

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
      categories: [
        "Jan",
        "Feb",
        "March",
        "April",
        "May",
        "June",
        "July",
        "August",
        "September",
      ],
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
      headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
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
    series: [
      {
        name: "Barriers to TB Health Services",
        data: [0, 10, 20, 0, 20, 40, 60, 80, 100],
        color: "#4472c4",
        // showInLegend:false
      },
      {
        name: "Barriers to TB Support Services",
        data: [0, 15, 0, 0, 10, 20, 30, 40, 50],
        color: "#02afca",
        // showInLegend:false
      },
      {
        name: "Human Rights Violations",
        data: [0, 0, 50, 0, 15, 30, 45, 60, 75],
        color: "#a5a5a5",
        // showInLegend:false
      },
      {
        name: "TB Stigma",
        data: [0, 0, 0, 40, 30, 60, 90, 110, 120],
        color: "#f2a900",
        // showInLegend:false
      },
    ],

    exporting: {},
  };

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
      categories: [
        "Skin Rash",
        "Red urine",
        "No urine output",
        "Headache",
        "Nausea",
        "Jaundice",
        "Vomiting",
        "Dizziness",
        "Joint pains",
        "Hearing loss",
        "Numbness",
        "Visual impairment",
        "Renal failure",
        "Other",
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
        data: [13, 15, 3, 12, 8, 3, 5, 9, 14, 2, 4, 2, 1, 6],
        color: "#ff0066",
        showInLegend: false,
      },
    ],

    exporting: {},
  };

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
      categories: ["17-30", "31-45", "46-65", "66 or Older"],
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
      headerFormat: '<span style="font-size:12px">{point.key}</span><table>',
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
        data: [
          { y: 61, color: "#ff0066" },
          { y: 29, color: "#02afca" },
          { y: 9, color: "#f2a900" },
          { y: 1, color: "#4472C4" },
        ],
        showInLegend: false,
      },
    ],

    exporting: {},
  };

  const chart6 = {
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
      headerFormat: '<span style="font-size:12px">{point.key}</span><table>',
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
        data: [
          {
            name: "Male",
            y: 64,
            color: "#f2a900",
            //sliced: true,
            //selected: true
          },
          {
            name: "Female",
            y: 36,
            color: "#02AFCA",
          },
        ],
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

  const chart7 = {
    chart: {
      type: "bar",
    },
    title: {
      text: "",
    },
    subtitle: {
      text: "",
    },
    credits: {
      enabled: false,
    },
    exporting: {
      enabled: false,
    },
    accessibility: {
      point: {
        valueDescriptionFormat: "{index}. Age {xDescription}, {value}%.",
      },
    },
    xAxis: [
      {
        categories: [
          "0-4",
          "5-14",
          "15-24",
          "25-34",
          "35-44",
          "45-54",
          "55-64",
          ">64",
        ],
        reversed: false,
        labels: {
          step: 1,

          // format: '{text}'
        },
        accessibility: {
          description: "Age (male)",
        },
      },
      {
        // mirror axis on right side
        opposite: true,
        reversed: false,
        categories: [
          "0-4",
          "5-14",
          "15-24",
          "25-34",
          "35-44",
          "45-54",
          "55-64",
          ">64",
        ],
        linkedTo: 0,
        labels: {
          step: 1,
          //  format: '{text}'
        },
        accessibility: {
          description: "Age (female)",
        },
      },
    ],
    yAxis: {
      title: {
        text: null,
      },
      labels: {
        formatter: function () {
          return Math.abs(this.value) + "%";
        },
        enabled: false,
      },
      accessibility: {
        description: "Percentage population",
        rangeDescription: "Range: 0 to 5%",
      },
    },

    plotOptions: {
      series: {
        stacking: "normal",
      },
    },

    tooltip: {
      formatter: function () {
        return (
          "<b>" +
          this.series.name +
          ", age " +
          this.point.category +
          "</b><br/>" +
          "Population: " +
          Highcharts.numberFormat(Math.abs(this.point.y), 1) +
          "%"
        );
      },
    },

    series: [
      {
        name: "Male",
        color: "#0070c0",
        data: [-4, -6, -6, -6, -3, -3, -2, -1],
      },
      {
        name: "Female",
        color: "#fc0065",
        data: [3, 6, 6, 6, 3, 3, 1, 1],
      },
    ],
  };

  var chart8 = {
    chart: {
      type: "pie",
      height: 120,
      width: 120,
      colors: ["#000", "#ddd"],
      options3d: {
        enabled: false,
        alpha: 45,
      },
    },
    title: {
      text: "455%",
      align: "center",
      verticalAlign: "middle",
      y: 20,
    },
    subtitle: {
      text: "",
    },
    credits: {
      enabled: false,
    },
    exporting: {
      enabled: false,
    },
    tooltip: {
      enabled: false,
    },
    plotOptions: {
      pie: {
        innerSize: 55,
        depth: 45,
        dataLabels: {
          enabled: false,
        },
      },
    },
    series: [
      {
        name: "Medals",
        colors: ["#2d92aa", "#bfbfbf"],
        data: [
          ["Norway", 50],
          ["Germany", 50],
        ],
      },
    ],
  };

  const chart9 = {
    chart: {
      type: "pie",
      height: 120,
      width: 120,
      colors: ["#000", "#ddd"],
      options3d: {
        enabled: false,
        alpha: 45,
      },
    },
    title: {
      text: "87%",
      align: "center",
      verticalAlign: "middle",
      y: 20,
    },
    subtitle: {
      text: "",
    },
    credits: {
      enabled: false,
    },
    exporting: {
      enabled: false,
    },
    tooltip: {
      enabled: false,
    },
    plotOptions: {
      pie: {
        innerSize: 55,
        depth: 45,
        dataLabels: {
          enabled: false,
        },
      },
    },
    series: [
      {
        name: "Medals",
        colors: ["#bf9002", "#bfbfbf"],
        data: [
          ["Norway", 87],
          ["Germany", 13],
        ],
      },
    ],
  };

  const chart10 = {
    chart: {
      type: "pie",
      height: 120,
      width: 120,
      colors: ["#000", "#ddd"],
      options3d: {
        enabled: false,
        alpha: 45,
      },
    },
    title: {
      text: "77%",
      align: "center",
      verticalAlign: "middle",
      y: 20,
    },
    subtitle: {
      text: "",
    },
    credits: {
      enabled: false,
    },
    exporting: {
      enabled: false,
    },
    tooltip: {
      enabled: false,
    },
    plotOptions: {
      pie: {
        innerSize: 55,
        depth: 45,
        dataLabels: {
          enabled: false,
        },
      },
    },
    series: [
      {
        name: "Medals",
        colors: ["#ed7d32", "#bfbfbf"],
        data: [
          ["Norway", 77],
          ["Germany", 23],
        ],
      },
    ],
  };

  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [allLangFilter, setAllLangFilter] = useState([]);
  const [communityMaster, setCommunityMaster] = useState([]);
  const [mapDefaultZoom, setMapZoom] = useState(6);
  const [communityLocation, setcommunityLocation] = useState({
    lat: 19.2183,
    lon: 72.9781,
  });

  const [masterCountryList, setmasterCountryList] = useState([]);
  const [selectedCountry, setselectedCountry] = useState({});

  const [masterProvinceList, setmasterProvinceList] = useState([]);
  const [datacountryaliasname, setdatacountryaliasname] = useState([]);
  const [dataprovincealiasname, setdataprovincealiasname] = useState("");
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

  const [graphData, setgrpahData] = useState([]);
  const [countOfCasesRaised, setcountOfCasesRaised] = useState([]);

  const [graphOne, setGraphOne] = useState(false);
  const [graphTwo, setGraphTwo] = useState(false);
  const [graphThree, setGraphThree] = useState(false);
  const [graphFour, setGraphFour] = useState(false);
  const [fromDate, setfromDate] = useState("");
  // const [toDate, settoDate] = useState(moment().format('YYYY-MM'));

  const [toDate, settoDate] = useState("");
  const [showStartDate, setshowStartDate] = useState("");
  const [showEndDate, setshowEndDate] = useState("");
  const [hideFooter, setHideFooter] = useState(false);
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

  const [renderagekey, setrenderagekey] = useState(0);
  const [showMap, setShowMap] = useState(null);
  const [showOverAllPercent, setshowOverAllPercent] = useState(0);
  const [showMonthyOverAllPercent, setshowMonthyOverAllPercent] = useState(0);
  const [showAgeData, setAgeData] = useState({});

  const [showGenderData, setGenderData] = useState([]);
  const [showUserData, setUserData] = useState([]);
  const [TotalTPT, setTotalTPT] = useState({});
  const [MonthlyTPT, setMonthlyTPT] = useState({});
  const [UserGenderData, setUserGenderData] = useState({});
  const [GenderTypes, setGenderTypes] = useState([]);
  // Variable for Toggle logic
  const [ageAndGenderMasterData, setAgeAndGenderMasterData] = useState([]);

  const [districtReportChallenge, setDistrictReportChallenge] = useState([]);
  const [
    districtReportChallengeMasterData,
    setDistrictReportChallengeMasterData,
  ] = useState([]);

  const [facilityReportChallenge, setFacilityReportChallenge] = useState([]);
  const [
    facilityReportChallengeMasterData,
    setFacilityReportChallengeMasterData,
  ] = useState([]);

  const [UserGenderMasterData, setUserGenderMasterData] = useState([]);
  const genderDropDown = [
    {
      label: "Top 3",
      value: false,
    },
    {
      label: "All",
      value: true,
    },
  ];
  const [isoCode, setIsoCode] = useState("");

  const [TreeArr, setTreeArr] = useState([]);
  const [SocialTree, setSocialTree] = useState([]);
  // END

  useEffect(() => {
    getAllLangFilter();
    setShowMap(true);
  }, []);

  let chartOne = (item) => {
    if (Object.keys(item).length > 0) {
      console.log("itemh", item);
      let legendsArr = Object.keys(item.serviceWiseLineChart);
      let seriesArr = [];
      if (Object.keys(item.serviceWiseLineChart).length > 0) {
        let categoiesData = Object.keys(
          item.serviceWiseLineChart[legendsArr[0]]
        );

        var arrMonth = [];
        var arrMonthSec = [];
        if (toDate !== "") {
          for (let i = 0; i < 12; i++) {
            var dateFrom = moment(toDate)
              .subtract(i, "months")
              .endOf("month")
              .format("MMM");
            // arrMonthSec.push(t(dateFrom))
            arrMonthSec.push(dateFrom);
          }

          for (let i = 0; i < 12; i++) {
            var dateFrom = moment(toDate)
              .subtract(i, "months")
              .endOf("month")
              .format("MMM YYYY");
            // arrMonth.push(t(dateFrom))
            arrMonth.push(dateFrom);
          }
        } else {
          let d = moment(new Date()).format("MMM YYYY");
          for (let i = 0; i < 12; i++) {
            var dateFrom = moment(d)
              .subtract(i, "months")
              .endOf("month")
              .format("MMM");
            // arrMonthSec.push(t(dateFrom))
            arrMonthSec.push(dateFrom);
          }

          for (let i = 0; i < 12; i++) {
            var dateFrom = moment(d)
              .subtract(i, "months")
              .endOf("month")
              .format("MMM YYYY");
            // arrMonth.push(t(dateFrom))
            arrMonth.push(dateFrom);
          }
        }

        let color = [
          "#4472c4",
          "#ed7d32",
          "#a5a5a5",
          "#ffc100",
          "#5b9bd5",
          "#71ad47",
        ];

        legendsArr &&
          legendsArr.length > 0 &&
          legendsArr.forEach((ele, index) => {
            let tempArr = [];
            arrMonthSec.forEach((data) => {
              console.log("here1", data);
              console.log("here2", item.serviceWiseLineChart[ele]);
              if (item.serviceWiseLineChart[ele][data] !== undefined) {
                tempArr.push(item.serviceWiseLineChart[ele][data]);
              } else {
                tempArr.push(0);
              }
            });

            let obj = {};
            obj["name"] = t(ele);
            //obj["data"] = Object.values(item.serviceWiseLineChart[ele]);
            obj["data"] = tempArr.reverse();
            obj["color"] = color[index];
            seriesArr.push(obj);
          });

        let translatedArr = arrMonth.map((ele) => {
          console.log("translat", t(ele));
          return t(ele);
        });
        console.log("translatedArr", translatedArr);
        console.log("seriesArr", seriesArr.slice(0, 3));

        const chart1 = {
          title: {
            text: "",
          },

          subtitle: {
            text: "",
          },

          yAxis: {
            title: {
              text: t("Number of People"),
            },
          },

          xAxis: {
            categories: translatedArr.reverse(),
          },

          legend: {},

          exporting: {
            enabled: false,
          },
          credits: {
            enabled: false,
          },

          plotOptions: {
            series: {
              label: {
                connectorAllowed: false,
              },
            },
          },

          series: seriesArr.slice(0, 3),
          responsive: {
            rules: [
              {
                condition: {
                  maxWidth: 500,
                },
                chartOptions: {
                  legend: {
                    layout: "horizontal",
                    align: "center",
                    verticalAlign: "bottom",
                  },
                },
              },
            ],
          },
        };

        return chart1;
      } else {
      }
    }
  };

  let imgObj = {};

  let chartAge = (item) => {
    if (true) {
      var chart8 = {
        chart: {
          type: "pie",
          height: 100,
          width: 100,
          colors: ["#000", "#ddd"],
          options3d: {
            enabled: false,
            alpha: 45,
          },
        },
        title: {
          text: isNaN(item) == true ? " - " : item + "%",
          align: "center",
          verticalAlign: "middle",
          y: 12,
        },
        subtitle: {
          text: "",
        },
        credits: {
          enabled: false,
        },
        exporting: {
          enabled: false,
        },
        tooltip: {
          enabled: false,
        },
        plotOptions: {
          pie: {
            innerSize: 40,
            depth: 45,
            dataLabels: {
              enabled: false,
            },
          },
        },
        series: [
          {
            name: "Medals",
            colors: ["#2d92aa", "#bfbfbf"],

            data: [
              ["Germany", item],
              ["Norway", 100 - +item],
            ],
          },
        ],
      };

      return chart8;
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
          if (isNaN(percent) == true) {
            tempArr.push(0);
          } else {
            tempArr.push(Math.round(percent));
          }
        });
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
          categories: t(arr),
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
        arr = Object.keys(item.Demographics[0].answerCount);
        total = Object.values(item.Demographics[0].answerCount);
        let color = ["#ff0066", "#02afca", "#f2a900", "#4472C4"];
        let sum = total.reduce((accumulator, value) => {
          return accumulator + value;
        }, 0);

        if (arr.length > 0) {
          arr.forEach((ele, index) => {
            let percent = (item.Demographics[0].answerCount[ele] / sum) * 100;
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
        total = Object.values(item.Demographics[1].answerCount);

        let sum = total.reduce((accumulator, value) => {
          return accumulator + value;
        }, 0);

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
        (ol, i) => ol.languageId !== languageId
      );

      if (dateFilter) {
        oTempFilters.dateFilter = {
          from: dateFilter.from + "T00:00:00",
          to: sToDate + "T23:59:59",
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
            setdatacountryaliasname(
              MasterCountry.data.data[0].countryaliasname
            );
            setIsoCode(MasterCountry.data.data[0].countryisocode);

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
            // console.log("selectedCountry", tempList[0]);

            setselectedCountry(tempList[0]);
          }
        }
      )
      .catch((e) => {
        // console.log(e);
        showAlert();
        setLoading(false);
      });
  }, [UUID]);

  let ageDataCall = (data, flag) => {
    setAgeData({});
    let chartArr = [];
    let ageLoop = Object.keys(data.Age);
    // console.log("ageLoop", ageLoop);
    // console.log("innerAgeLoop", data.Age[ageLoop[0]]);

    // code to fetch first three properties from object
    const sliced = Object.keys(data.Age[ageLoop[0]])
      .slice(0, 3)
      .reduce((result, key) => {
        result[key] = data.Age[ageLoop[0]][key];

        return result;
      }, {});

    // console.log("innerAgeLoopSlice", sliced);
    // for loop moving in all age of array
    let agrArrObjeWise = [];
    let ageSlicedArr = [];
    for (let i = 0; i < ageLoop.length; i++) {
      let obj = data.Age[ageLoop[i]];
      // console.log("myobj", obj);
      const values = Object.values(obj);
      const sum = values.reduce((accumulator, value) => {
        return accumulator + value;
      }, 0);

      agrArrObjeWise.push(sum);

      let sliced = Object.keys(data.Age[ageLoop[i]])
        .slice(0, flag ? Object.keys(data.Age[ageLoop[i]]).length : 3)
        .reduce((result, key) => {
          result[key] = Math.round((data.Age[ageLoop[i]][key] / sum) * 100);

          return result;
        }, {});

      // console.log("innerAgeLoopTake", ageLoop[i], values, sum, sliced);

      ageSlicedArr.push(sliced);
    }
    // console.log("totalAgrArrObjeWise", agrArrObjeWise, ageSlicedArr);
    // all overAddition of total objects
    // 66 above + 46-65 + 31-45 + 17-30 + 0-16
    let totalAgrArrObjeWise = agrArrObjeWise.reduce((accumulator, value) => {
      return accumulator + value;
    }, 0);

    // console.log("mainDenominator", totalAgrArrObjeWise);

    agrArrObjeWise &&
      agrArrObjeWise.length > 0 &&
      agrArrObjeWise.forEach((ele, index) => {
        // chartArr.push({ ageLoop[index] :{
        //   Total: Math.round((ele / totalAgrArrObjeWise) * 100),
        //   progressBars: ageSlicedArr[index],
        //   lable:ageLoop[index]
        // }} )

        chartArr[ageLoop[index]] = {
          Total: Math.round((ele / totalAgrArrObjeWise) * 100),
          progressBars: ageSlicedArr[index],
          lable: ageLoop[index],
        };
      });
    // let fChartArr =  chartArr.reverse()
    // console.log("usedArr", chartArr);
    setAgeData(chartArr);
  };

  let genderData = (data, flag) => {
    setGenderData([]);
    let genderLoop = Object.keys(data.Gender);
    // console.log("genderLoop", genderLoop);
    // console.log("genderInnerLoop1", data.Gender[genderLoop[0]]);

    let genderArrObjeWise = [];
    let genderSlicedArr = [];
    // code to fetch first three properties from object
    const sliced = Object.keys(data.Gender[genderLoop[0]])
      .slice(0, 3)
      .reduce((result, key) => {
        result[key] = data.Gender[genderLoop[0]][key];

        return result;
      }, {});

    for (let i = 0; i < genderLoop.length; i++) {
      let obj = data.Gender[genderLoop[i]];
      // console.log("genderobj", obj);

      const values = Object.values(obj);
      const sum = values.reduce((accumulator, value) => {
        return accumulator + value;
      }, 0);

      // console.log("innergenderLoopTake", sum);
      genderArrObjeWise.push(sum);

      let sliced = Object.keys(data.Gender[genderLoop[i]])
        .slice(0, flag ? Object.keys(data.Gender[genderLoop[i]]).length : 3)
        .reduce((result, key) => {
          result[key] = Math.round(
            (data.Gender[genderLoop[i]][key] / sum) * 100
          );

          return result;
        }, {});

      genderSlicedArr.push(sliced);
    }
    // console.log(
    //   "genderSlicedArr",
    //   genderLoop,
    //   genderArrObjeWise,
    //   genderSlicedArr
    // );

    let allPercent = genderArrObjeWise.reduce((accumulator, value) => {
      return accumulator + value;
    }, 0);

    let finalGenderArr = [];
    for (let i = 0; i < genderLoop.length; i++) {
      finalGenderArr.push({
        gender: genderLoop[i],
        total: Math.round((genderArrObjeWise[i] / allPercent) * 100),
        topData: genderSlicedArr[i],
      });
    }
    // console.log("finalGenderArr", finalGenderArr);
    setGenderData(finalGenderArr);
  };

  let userTypeCall = (data, flag) => {
    let chartArr = [];
    // console.log("data", Object.keys(data.userTypeIndicator));
    let userLoop = Object.keys(data.userTypeIndicator);

    let agrArrObjeWise = [];
    let userSlicedArr = [];
    for (let i = 0; i < userLoop.length; i++) {
      let obj = data.userTypeIndicator[userLoop[i]];
      // console.log("myobj", obj);
      const values = Object.values(obj);
      const sum = values.reduce((accumulator, value) => {
        return accumulator + value;
      }, 0);

      agrArrObjeWise.push(sum);

      let sliced = Object.keys(data.userTypeIndicator[userLoop[i]])
        .slice(
          0,
          flag ? Object.keys(data.userTypeIndicator[userLoop[i]]).length : 3
        )
        .reduce((result, key) => {
          result[key] = Math.round(
            (data.userTypeIndicator[userLoop[i]][key] / sum) * 100
          );

          return result;
        }, {});

      // console.log("innerAgeLoopTake", userLoop[i], values, sum, sliced);

      userSlicedArr.push(sliced);
    }
    // console.log("totalAgrArrObjeWise", agrArrObjeWise, userSlicedArr);
    let totalAgrArrObjeWise = agrArrObjeWise.reduce((accumulator, value) => {
      return accumulator + value;
    }, 0);

    // console.log("mainDenominator", totalAgrArrObjeWise);

    agrArrObjeWise &&
      agrArrObjeWise.length > 0 &&
      agrArrObjeWise.forEach((ele, index) => {
        // chartArr.push({ ageLoop[index] :{
        //   Total: Math.round((ele / totalAgrArrObjeWise) * 100),
        //   progressBars: ageSlicedArr[index],
        //   lable:ageLoop[index]
        // }} )

        chartArr[userLoop[index]] = {
          Total: Math.round((ele / totalAgrArrObjeWise) * 100),
          progressBars: userSlicedArr[index],
          lable: userLoop[index],
        };
      });
    // let fChartArr =  chartArr.reverse()
    // console.log("usedArr", chartArr);
    setUserData(chartArr);
  };

  let userGenderCall = (data) => {
    // console.log("usergender", data);
    setTotalTPT(data.tptIdentified);
    setMonthlyTPT(data.tptIdentifiedForMonth);
    // setUserGenderData(data.genderVsUserTypeChart)
    var usertypes = Object.keys(data.genderVsUserTypeChart);
    var genders = Object.keys(data.genderVsUserTypeChart[usertypes[0]]);
    setGenderTypes(genders);
    // console.log("usergender", usertypes, genders);

    for (let i = 0; i < usertypes.length; i++) {
      const values = Object.values(data.genderVsUserTypeChart[usertypes[i]]);
      const keys = Object.keys(data.genderVsUserTypeChart[usertypes[i]]);
      const sum = values.reduce((accumulator, value) => {
        return accumulator + value;
      }, 0);

      for (let j = 0; j < keys.length; j++) {
        var perc = (values[j] / sum) * 100;
        data.genderVsUserTypeChart[usertypes[i]][keys[j]] = isNaN(perc)
          ? 0
          : Math.round(perc);
      }
      // console.log("values", values, sum, data.genderVsUserTypeChart);
      setUserGenderData(data.genderVsUserTypeChart);
    }
  };

  let districtReportChallengedata = (data, flag = false) => {
    // console.log("callingData",data)

    setDistrictReportChallenge([]);
    let reportChallengeLoop = Object.keys(data);
    // console.log("reportChallengeLoop", reportChallengeLoop);

    let totalOfDistricts = [];
    let totalObjOfDistricts = [];
    //total of prop from every district object
    let ageSlicedArr = [];
    for (let i = 0; i < reportChallengeLoop.length; i++) {
      let obj = reportChallengeLoop[i];
      // console.log("reportChallengemyobj", obj, data[reportChallengeLoop[i]][0]);

      const values = Object.values(data[reportChallengeLoop[i]][0]);
      const sum = values.reduce((accumulator, value) => {
        return accumulator + value;
      }, 0);

      //used to slice first 3 prop from each object of dist
      let p = data[reportChallengeLoop[i]][0];
      const sliced = Object.keys(p)
        .slice(0, 3)
        .reduce((result, key) => {
          result[key] = p[key];
          return result;
        }, {});

      let d = reportChallengeLoop[i];
      let newObj = {};

      //to take key name as district wise
      //newObj[`${d}`]= sliced //data[reportChallengeLoop[i]][0]
      newObj["distNames"] = d;
      newObj["distValues"] = sliced;
      newObj[`totalValuesofdist`] = sum;
      totalObjOfDistricts.push(newObj);
    }

    let overAllTotalOfDist = totalOfDistricts.reduce((accumulator, value) => {
      return accumulator + value;
    }, 0);

    let sortedtotalObjOfDistrict = totalObjOfDistricts.sort((a, b) =>
      a.totalValuesofdist < b.totalValuesofdist ? 1 : -1
    );

    if (sortedtotalObjOfDistrict.length > 0) {
      var result = sortedtotalObjOfDistrict.reduce(function (acc, obj) {
        return acc + obj.totalValuesofdist;
      }, 0);
      // console.log("result",result)

      sortedtotalObjOfDistrict.forEach((object) => {
        object.overAllPercentage = Math.round(
          (object.totalValuesofdist / result) * 100
        );
      });

      let sortedArr =
        flag == false
          ? sortedtotalObjOfDistrict.slice(0, 5)
          : sortedtotalObjOfDistrict;
      // console.log("totalOfDistricts",sortedArr,result);

      setDistrictReportChallenge([...sortedArr]);
    }
  };

  let facilityReportChallengedata = (data, flag = false) => {
    setFacilityReportChallenge([]);
    let reportChallengeLoop = Object.keys(data);

    let totalOfDistricts = [];
    let totalObjOfDistricts = [];
    //total of prop from every district object
    let ageSlicedArr = [];
    for (let i = 0; i < reportChallengeLoop.length; i++) {
      let obj = reportChallengeLoop[i];

      const values = Object.values(data[reportChallengeLoop[i]][0]);
      const sum = values.reduce((accumulator, value) => {
        return accumulator + value;
      }, 0);

      //used to slice first 3 prop from each object of dist
      let p = data[reportChallengeLoop[i]][0];
      const sliced = Object.keys(p)
        .slice(0, 3)
        .reduce((result, key) => {
          result[key] = p[key];
          return result;
        }, {});

      let d = reportChallengeLoop[i];
      let newObj = {};

      //to take key name as district wise
      //newObj[`${d}`]= sliced //data[reportChallengeLoop[i]][0]
      newObj["distNames"] = d;
      newObj["distValues"] = sliced;
      newObj[`totalValuesofdist`] = sum;
      totalObjOfDistricts.push(newObj);
    }

    let overAllTotalOfDist = totalOfDistricts.reduce((accumulator, value) => {
      return accumulator + value;
    }, 0);

    let sortedtotalObjOfDistrict = totalObjOfDistricts.sort((a, b) =>
      a.totalValuesofdist < b.totalValuesofdist ? 1 : -1
    );

    if (sortedtotalObjOfDistrict.length > 0) {
      var result = sortedtotalObjOfDistrict.reduce(function (acc, obj) {
        return acc + obj.totalValuesofdist;
      }, 0);
      // console.log("result",result)

      sortedtotalObjOfDistrict.forEach((object) => {
        object.overAllPercentage = Math.round(
          (object.totalValuesofdist / result) * 100
        );
      });

      let sortedArr =
        flag == false
          ? sortedtotalObjOfDistrict.slice(0, 5)
          : sortedtotalObjOfDistrict;
      // console.log("totalOfDistricts",sortedArr,result);

      setFacilityReportChallenge([...sortedArr]);
    }
  };
  let indicatorCall = (data) => {
    // console.log("indicator", data)
    var len = 1;
    var indicators = data.socialIndicators;
    var indicatorskeys = Object.keys(data.socialIndicators);
    var indicatorvar = [];
    for (let i = 0; i < indicatorskeys.length; i++) {
      if (Object.keys(indicators[indicatorskeys[i]]).length > 0) {
        len = Object.keys(indicators[indicatorskeys[i]]).length;
        var arr = Object.keys(indicators[indicatorskeys[i]]);
        for (let j = 0; j < arr.length; j++) {
          if (!indicatorvar.includes(arr[j])) {
            indicatorvar.push(arr[j]);
          }
        }
      }
    }
    var indicatorobj = {};
    for (let i = 0; i < indicatorvar.length; i++) {
      indicatorobj[indicatorvar[i]] = 0;
    }

    for (let i = 0; i < indicatorskeys.length; i++) {
      for (let j = 0; j < indicatorvar.length; j++) {
        if (indicatorvar[j] in indicators[indicatorskeys[i]]) {
          indicatorobj[indicatorvar[j]] =
            indicatorobj[indicatorvar[j]] +
            indicators[indicatorskeys[i]][indicatorvar[j]];
        }
      }
    }

    var total = 0;
    indicatorvar.map((i) => {
      total = total + indicatorobj[i];
    });
    // console.log("abc", indicators, indicatorskeys, indicatorvar, indicatorobj, total)

    var treearr = [];

    for (let i = 0; i < indicatorvar.length; i++) {
      var obj = {
        name: indicatorvar[i],
        size: Math.round((indicatorobj[indicatorvar[i]] / total) * 100),
        attributes: {
          percentage: Math.round((indicatorobj[indicatorvar[i]] / total) * 100),
        },
        children: [],
      };

      var children = [];
      for (let j = 0; j < indicatorskeys.length; j++) {
        if (indicatorvar[i] in indicators[indicatorskeys[j]]) {
          var childobj = {
            name: indicatorskeys[j],
            size: Math.round(
              (indicators[indicatorskeys[j]][indicatorvar[i]] /
                indicatorobj[indicatorvar[i]]) *
                100
            ),
            attributes: {
              percentage: Math.round(
                (indicators[indicatorskeys[j]][indicatorvar[i]] /
                  indicatorobj[indicatorvar[i]]) *
                  100
              ),
            },
            children: [],
          };
          // console.log("child",indicators[indicatorskeys[j]],indicators[indicatorskeys[j]][indicatorvar[i]],indicatorobj[indicatorvar[i]])
          children.push(childobj);
        }
      }
      obj.children = sortByKey(children, "size").slice(0, 3);
      treearr.push(obj);
    }
    setTreeArr(treearr);
    // console.log("keys", indicatorvar, indicatorobj, treearr)

    var socialindicator = data.socialIndicatorsDistrictList;
    var socialtree = [];
    for (var i = 0; i < treearr.length; i++) {
      var child = treearr[i].children;
      var obj = {};
      // console.log("ind", treearr[i].name)
      var newarr = [];
      for (var j = 0; j < child.length; j++) {
        var indicator = socialindicator[child[j].name];
        var distobj = {};
        if (treearr[i].name in indicator) {
          var districts = indicator[treearr[i].name].reduce(function (
            acc,
            curr
          ) {
            return acc[curr] ? ++acc[curr] : (acc[curr] = 1), acc;
          },
          {});
          // console.log("ind1", indicator, districts, socialindicator[child[j].name])
          var newarr2 = [];

          var distkey = Object.keys(districts);
          var total = 0;
          distkey.forEach((d) => {
            total = total + districts[d];
          });
          distkey.forEach((d) => {
            var newobj = {};
            newobj.name = d;
            newobj.size = Math.round((districts[d] / total) * 100);
            newarr2.push(newobj);
          });

          distobj[[child[j].name]] = sortByKey(newarr2, "size").slice(0, 3);
        }
        newarr.push(distobj);
      }
      obj[treearr[i].name] = newarr;
      socialtree.push(obj);
    }
    // console.log("ind2", socialtree)
    setSocialTree(socialtree);
  };

  function sortByKey(array, key) {
    return array.sort(function (a, b) {
      var x = a[key];
      var y = b[key];
      return x > y ? -1 : x < y ? 1 : 0;
    });
  }

  useEffect(() => {
    var trees = document.getElementsByClassName("rd3t-g");
    if (trees.length > 0) {
      TreeArr.map((x, i) => {
        var paths = trees[i].children;
        var data = x.children;
        for (let i = 0; i < paths.length; i++) {
          if (paths[i].tagName == "path") {
            paths[i].setAttribute(
              "style",
              "opacity: 1;stroke-width:" +
                (data[i].size > 20 ? 25 : data[i].size)
            );
          } else if (paths[i].tagName == "g") {
            // console.log("g", paths[i].className.baseVal)
            if (paths[i].innerHTML) {
              var title = paths[i].children[1].children[0];
              if (title.innerHTML) {
                title.innerHTML = t(title.innerHTML);
                if (!paths[i].className.baseVal.includes("node__branch")) {
                  title.setAttribute("x", "-40");
                  title.setAttribute("text-anchor", "end");
                } else {
                  title.setAttribute("x", "-40");
                  title.setAttribute("y", "50");
                  title.setAttribute("text-anchor", "middle");
                }
              }

              var desc = paths[i].children[1].children[1];
              var descchild = desc.children[0];
              if (descchild.innerHTML.split(":").length > 1) {
                var desctxt = descchild.innerHTML.split(":")[1];
                descchild.innerHTML = desctxt + "%";
                descchild.setAttribute("x", "10");
                descchild.setAttribute("text-anchor", "end");
                descchild.setAttribute("dy", "0.2em");
                // console.log("ele",descchild.innerHTML.split(":"))
              }
            }
          }
        }
      });
    }
    setTimeout(() => {
      var graphs = document.getElementsByClassName("rd3t-g");
      if (graphs.length > 0) {
        for (var i = 0; i < graphs.length; i++) {
          graphs[i].setAttribute("transform", "translate(125,190) scale(1)");
        }
      }
    }, 2000);
  }, [TreeArr]);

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
            // console.log("setmasterProvinceList", tempList)
          }
        })
        .catch((e) => {
          setLoading(false);
          // console.log(e);
        });

      let countryData = {};
      // if (fromDate == "") {
      //   settoDate("");
      // }
      // console.log("seeTwo", toDate);

      let startOfMonth = moment(toDate).startOf("month").format("YYYY-MM-DD");

      let endOfMonth = moment(toDate).endOf("month").format("YYYY-MM-DD");

      if (toDate == "") {
        countryData = {
          communityId: UUID,
          languageId: languageId,
          // locationFilters: {
          //   country: selectedCountry.obj.countryaliasname,
          // },
        };
      } else if (toDate != "") {
        // settoDate("")
        countryData = {
          communityId: UUID,
          languageId: languageId,
          // locationFilters: {
          //   country: selectedCountry.obj.countryaliasname,
          // },
          dateFilter: {
            from: startOfMonth + "T00:00:00",
            to: endOfMonth + "T23:59:59",
          },
        };
      }

      // from: dateFilter.from + 'T00:00:00',
      // to: sToDate+ 'T23:59:59',
      // console.log("json", countryData);

      if (Object.keys(countryData).length > 0) {
        let oReqCountryData = API.post(
            URL.getPDFDataByCommunityId,
            countryData
          ),
          oReqCountryDataAge = API.post(
            URL.getIndicatorWiseDemographicsByCommunityId,
            countryData
          ),
          oReqCountryDataUser = API.post(
            URL.getGenderUserTypeAndTPT,
            countryData
          ),
          oReqCountryReportingChallenge = API.post(
            URL.getIndicatorsDistrictWise,
            countryData
          ),
          oReqCountryReportingChallengeFacility = API.post(
            URL.getFaciltyWiseCounter,
            countryData
          ),
          oReqIndicatorData = API.post(URL.getSocialIndicator, countryData);
        // take here
        setLoading(true);
        Promise.all([
          oReqCountryData,
          oReqCountryDataAge,
          oReqCountryDataUser,
          oReqCountryReportingChallenge,
          oReqCountryReportingChallengeFacility,
          oReqIndicatorData,
        ])
          .then(
            ([
              oCountryDataRes,
              oCountryDataAgeRes,
              oCountryDataUserRes,
              oCountryReportingChallengeRes,
              oCountryReportingChallengeFacilityRes,
              oReqIndicatorDataRes,
            ]) => {
              // setLoading(true);
              // Promise.all([oReqCountryData, oReqCountryDataAge, oReqCountryDataUser, oReqIndicatorData])
              //   .then(
              //     ([oCountryDataRes, oCountryDataAgeRes, oCountryDataUserRes, oReqIndicatorDataRes]) => {
              let countryResponse =
                oCountryDataRes && oCountryDataRes.data
                  ? oCountryDataRes.data
                  : [];
              let countryDataAgeRespose =
                oCountryDataAgeRes && oCountryDataAgeRes.data
                  ? oCountryDataAgeRes.data.data
                  : [];
              let countryDataUserResponse =
                oCountryDataUserRes && oCountryDataUserRes.data
                  ? oCountryDataUserRes.data.data
                  : [];

              let oCountryReportingChallengeResponse =
                oCountryReportingChallengeRes &&
                oCountryReportingChallengeRes.data
                  ? oCountryReportingChallengeRes.data.data
                  : [];

              let oCountryReportingChallengeFacilityResponse =
                oCountryReportingChallengeFacilityRes &&
                oCountryReportingChallengeFacilityRes.data
                  ? oCountryReportingChallengeFacilityRes.data.data
                  : [];

              // console.log("overAllData", oCountryReportingChallengeFacilityResponse);
              let indicatorDataResponse =
                oReqIndicatorDataRes && oReqIndicatorDataRes.data
                  ? oReqIndicatorDataRes.data.data
                  : [];
              // console.log("ageData", countryDataAgeRespose);

              if (
                countryResponse.data &&
                Object.keys(countryResponse.data).length > 0
              ) {
                setgrpahData(countryResponse.data);
                setLoading(false);
              }

              if (
                countryDataAgeRespose &&
                Object.keys(countryDataAgeRespose).length > 0
              ) {
                userTypeCall(countryDataAgeRespose);
                setAgeAndGenderMasterData(countryDataAgeRespose);
              }
              if (
                countryDataAgeRespose &&
                Object.keys(countryDataAgeRespose).length > 0
              ) {
                ageDataCall(countryDataAgeRespose);
                genderData(countryDataAgeRespose);
                setAgeAndGenderMasterData(countryDataAgeRespose);
              }

              if (
                countryDataUserResponse &&
                Object.keys(countryDataUserResponse).length > 0
              ) {
                userGenderCall(countryDataUserResponse);
                setUserGenderMasterData(countryDataUserResponse);
              }

              if (
                Object.keys(oCountryReportingChallengeRes.data.data).length > 0
              ) {
                districtReportChallengedata(
                  oCountryReportingChallengeRes.data.data
                );
                setDistrictReportChallengeMasterData(
                  oCountryReportingChallengeRes.data.data
                );
              }

              if (
                Object.keys(oCountryReportingChallengeFacilityRes.data.data)
                  .length > 0
              ) {
                facilityReportChallengedata(
                  oCountryReportingChallengeFacilityRes.data.data
                );
                setFacilityReportChallengeMasterData(
                  oCountryReportingChallengeFacilityRes.data.data
                );
              }
              if (
                indicatorDataResponse &&
                Object.keys(indicatorDataResponse).length > 0
              ) {
                indicatorCall(indicatorDataResponse);
              }
            }
          )
          .catch((error) => {
            // console.log(error);
            setLoading(false);
          });
      }
    }
  }, [selectedCountry, selectedProvince, fromDate, toDate]);

  useEffect(() => {
    setgrpahData([]);
    // console.log("selectedProvince", selectedProvince);

    setselectedDistrict({
      value: "Select",
      label: t("Please select district"),
    });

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
      //     URL.getPDFDataByCommunityId,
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
    // if (fromDate == "") {
    //   settoDate("");
    // }

    if (
      selectedCountry.value !== "Select" &&
      selectedProvince.value !== "Select" &&
      selectedDistrict.value == "Select" &&
      // fromDate == "" &&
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
        let oReqallDataData = API.post(
            URL.getPDFDataByCommunityId,
            allData
          ),
          oReqCountryDataAge = API.post(
            URL.getIndicatorWiseDemographicsByCommunityId,
            allData
          ),
          oReqCountryDataUser = API.post(URL.getGenderUserTypeAndTPT, allData),
          oReqCountryReportingChallenge = API.post(
            URL.getIndicatorsDistrictWise,
            allData
          ),
          oReqCountryReportingChallengeFacility = API.post(
            URL.getFaciltyWiseCounter,
            allData
          ),
          oReqIndicatorData = API.post(URL.getSocialIndicator, allData);
        setLoading(true); //sss
        Promise.all([
          oReqallDataData,
          oReqCountryDataAge,
          oReqCountryDataUser,
          oReqCountryReportingChallenge,
          oReqCountryReportingChallengeFacility,
          oReqIndicatorData,
        ])
          .then(
            ([
              oReqallDataDataRes,
              oCountryDataAgeRes,
              oCountryDataUserRes,
              oCountryReportingChallengeRes,
              oCountryReportingChallengeFacilityRes,
              oReqIndicatorDataRes,
            ]) => {
              let oallDataDataRespose =
                oReqallDataDataRes && oReqallDataDataRes.data
                  ? oReqallDataDataRes.data
                  : [];

              let countryDataAgeRespose =
                oCountryDataAgeRes && oCountryDataAgeRes.data
                  ? oCountryDataAgeRes.data.data
                  : [];
              let countryDataUserResponse =
                oCountryDataUserRes && oCountryDataUserRes.data
                  ? oCountryDataUserRes.data.data
                  : [];

              let oCountryReportingChallengeResponse =
                oCountryReportingChallengeRes &&
                oCountryReportingChallengeRes.data
                  ? oCountryReportingChallengeRes.data.data
                  : [];

              let oCountryReportingChallengeFacilityResponse =
                oCountryReportingChallengeFacilityRes &&
                oCountryReportingChallengeFacilityRes.data
                  ? oCountryReportingChallengeFacilityRes.data.data
                  : [];
              let indicatorDataResponse =
                oReqIndicatorDataRes && oReqIndicatorDataRes.data
                  ? oReqIndicatorDataRes.data.data
                  : [];
              // console.log("allData", oallDataDataRespose.data);
              setgrpahData(oallDataDataRespose.data);

              if (
                countryDataAgeRespose &&
                Object.keys(countryDataAgeRespose).length > 0
              ) {
                ageDataCall(countryDataAgeRespose);
                genderData(countryDataAgeRespose);
              }

              if (
                countryDataAgeRespose &&
                Object.keys(countryDataAgeRespose).length > 0
              ) {
                userTypeCall(countryDataAgeRespose);
                setAgeAndGenderMasterData(countryDataAgeRespose);
              }

              if (
                countryDataUserResponse &&
                Object.keys(countryDataUserResponse).length > 0
              ) {
                userGenderCall(countryDataUserResponse);
                setUserGenderMasterData(countryDataUserResponse);
              }

              if (
                Object.keys(oCountryReportingChallengeRes.data.data).length > 0
              ) {
                districtReportChallengedata(
                  oCountryReportingChallengeRes.data.data
                );
                setDistrictReportChallengeMasterData(
                  oCountryReportingChallengeRes.data.data
                );
              }

              if (
                Object.keys(oCountryReportingChallengeFacilityRes.data.data)
                  .length > 0
              ) {
                facilityReportChallengedata(
                  oCountryReportingChallengeFacilityRes.data.data
                );
                setFacilityReportChallengeMasterData(
                  oCountryReportingChallengeFacilityRes.data.data
                );
              }

              // add here

              if (
                indicatorDataResponse &&
                Object.keys(indicatorDataResponse).length > 0
              ) {
                indicatorCall(indicatorDataResponse);
              }
              setLoading(false);
            }
          )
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
      // fromDate == "" &&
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
        let oReqallDataData = API.post(
            URL.getPDFDataByCommunityId,
            allData
          ),
          oReqCountryDataAge = API.post(
            URL.getIndicatorWiseDemographicsByCommunityId,
            allData
          ),
          oReqCountryDataUser = API.post(URL.getGenderUserTypeAndTPT, allData),
          oReqCountryReportingChallenge = API.post(
            URL.getIndicatorsDistrictWise,
            allData
          ),
          oReqCountryReportingChallengeFacility = API.post(
            URL.getFaciltyWiseCounter,
            allData
          ),
          oReqIndicatorData = API.post(URL.getSocialIndicator, allData);

        setLoading(true);
        Promise.all([
          oReqallDataData,
          oReqCountryDataAge,
          oReqCountryDataUser,
          oReqCountryReportingChallenge,
          oReqCountryReportingChallengeFacility,
          oReqIndicatorData,
        ])
          .then(
            ([
              oReqallDataDataRes,
              oCountryDataAgeRes,
              oCountryDataUserRes,
              oCountryReportingChallengeRes,
              oCountryReportingChallengeFacilityRes,
              oReqIndicatorDataRes,
            ]) => {
              let oallDataDataRespose =
                oReqallDataDataRes && oReqallDataDataRes.data
                  ? oReqallDataDataRes.data
                  : [];

              let countryDataAgeRespose =
                oCountryDataAgeRes && oCountryDataAgeRes.data
                  ? oCountryDataAgeRes.data.data
                  : [];
              let countryDataUserResponse =
                oCountryDataUserRes && oCountryDataUserRes.data
                  ? oCountryDataUserRes.data.data
                  : [];

              let oCountryReportingChallengeResponse =
                oCountryReportingChallengeRes &&
                oCountryReportingChallengeRes.data
                  ? oCountryReportingChallengeRes.data.data
                  : [];

              let oCountryReportingChallengeFacilityResponse =
                oCountryReportingChallengeFacilityRes &&
                oCountryReportingChallengeFacilityRes.data
                  ? oCountryReportingChallengeFacilityRes.data.data
                  : [];
              let indicatorDataResponse =
                oReqIndicatorDataRes && oReqIndicatorDataRes.data
                  ? oReqIndicatorDataRes.data.data
                  : [];
              if (
                countryDataAgeRespose &&
                Object.keys(countryDataAgeRespose).length > 0
              ) {
                ageDataCall(countryDataAgeRespose);
                genderData(countryDataAgeRespose);
              }

              if (
                countryDataAgeRespose &&
                Object.keys(countryDataAgeRespose).length > 0
              ) {
                userTypeCall(countryDataAgeRespose);
                setAgeAndGenderMasterData(countryDataAgeRespose);
              }
              // console.log("allData", oallDataDataRespose.data);

              if (
                countryDataUserResponse &&
                Object.keys(countryDataUserResponse).length > 0
              ) {
                userGenderCall(countryDataUserResponse);
                setUserGenderMasterData(countryDataUserResponse);
              }

              if (
                Object.keys(oCountryReportingChallengeRes.data.data).length > 0
              ) {
                districtReportChallengedata(
                  oCountryReportingChallengeRes.data.data
                );
                setDistrictReportChallengeMasterData(
                  oCountryReportingChallengeRes.data.data
                );
              }

              if (
                Object.keys(oCountryReportingChallengeFacilityRes.data.data)
                  .length > 0
              ) {
                facilityReportChallengedata(
                  oCountryReportingChallengeFacilityRes.data.data
                );
                setFacilityReportChallengeMasterData(
                  oCountryReportingChallengeFacilityRes.data.data
                );
              }

              if (
                indicatorDataResponse &&
                Object.keys(indicatorDataResponse).length > 0
              ) {
                indicatorCall(indicatorDataResponse);
              }
              setgrpahData(oallDataDataRespose.data);
              setLoading(false);
            }
          )
          .catch((error) => {
            console.log(error);
            setLoading(false);
          });
      }
    }
  }, [selectedDistrict, fromDate, toDate]);

  useEffect(() => {
    // console.log("seeTwo", toDate);
    let startOfMonth = moment(toDate).startOf("month").format("YYYY-MM-DD");
    let endOfMonth = moment(toDate).endOf("month").format("YYYY-MM-DD");

    if (
      Object.keys(selectedCountry).length > 0 &&
      Object.keys(selectedProvince).length > 0 &&
      selectedProvince.value !== "Select" &&
      selectedDistrict.value == "Select" &&
      // fromDate !== "" &&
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
          from: startOfMonth,
          to: endOfMonth,
        },
      };
      // console.log("province with Date", allData);
      if (Object.keys(allData).length > 0) {
        let oReqallDataData = API.post(
            URL.getPDFDataByCommunityId,
            allData
          ),
          oReqCountryDataAge = API.post(
            URL.getIndicatorWiseDemographicsByCommunityId,
            allData
          ),
          oReqCountryDataUser = API.post(URL.getGenderUserTypeAndTPT, allData),
          oReqCountryReportingChallenge = API.post(
            URL.getIndicatorsDistrictWise,
            allData
          ),
          oReqCountryReportingChallengeFacility = API.post(
            URL.getFaciltyWiseCounter,
            allData
          ),
          oReqIndicatorData = API.post(URL.getSocialIndicator, allData);

        setLoading(true);
        Promise.all([
          oReqallDataData,
          oReqCountryDataAge,
          oReqCountryDataUser,
          oReqCountryReportingChallenge,
          oReqCountryReportingChallengeFacility,
          oReqIndicatorData,
        ])
          .then(
            ([
              oReqallDataDataRes,
              oCountryDataAgeRes,
              oCountryDataUserRes,
              oCountryReportingChallengeRes,
              oCountryReportingChallengeFacilityRes,
              oReqIndicatorDataRes,
            ]) => {
              let oallDataDataRespose =
                oReqallDataDataRes && oReqallDataDataRes.data
                  ? oReqallDataDataRes.data
                  : [];

              let countryDataAgeRespose =
                oCountryDataAgeRes && oCountryDataAgeRes.data
                  ? oCountryDataAgeRes.data.data
                  : [];
              let countryDataUserResponse =
                oCountryDataUserRes && oCountryDataUserRes.data
                  ? oCountryDataUserRes.data.data
                  : [];

              let oCountryReportingChallengeResponse =
                oCountryReportingChallengeRes &&
                oCountryReportingChallengeRes.data
                  ? oCountryReportingChallengeRes.data.data
                  : [];

              let oCountryReportingChallengeFacilityResponse =
                oCountryReportingChallengeFacilityRes &&
                oCountryReportingChallengeFacilityRes.data
                  ? oCountryReportingChallengeFacilityRes.data.data
                  : [];
              let indicatorDataResponse =
                oReqIndicatorDataRes && oReqIndicatorDataRes.data
                  ? oReqIndicatorDataRes.data.data
                  : [];
              if (
                countryDataAgeRespose &&
                Object.keys(countryDataAgeRespose).length > 0
              ) {
                ageDataCall(countryDataAgeRespose);
                genderData(countryDataAgeRespose);
              }

              if (
                countryDataAgeRespose &&
                Object.keys(countryDataAgeRespose).length > 0
              ) {
                userTypeCall(countryDataAgeRespose);
                setAgeAndGenderMasterData(countryDataAgeRespose);
              }

              if (
                countryDataUserResponse &&
                Object.keys(countryDataUserResponse).length > 0
              ) {
                userGenderCall(countryDataUserResponse);
                setUserGenderMasterData(countryDataUserResponse);
              }

              if (
                Object.keys(oCountryReportingChallengeRes.data.data).length > 0
              ) {
                districtReportChallengedata(
                  oCountryReportingChallengeRes.data.data
                );
                setDistrictReportChallengeMasterData(
                  oCountryReportingChallengeRes.data.data
                );
              }

              if (
                Object.keys(oCountryReportingChallengeFacilityRes.data.data)
                  .length > 0
              ) {
                facilityReportChallengedata(
                  oCountryReportingChallengeFacilityRes.data.data
                );
                setFacilityReportChallengeMasterData(
                  oCountryReportingChallengeFacilityRes.data.data
                );
              }
              if (
                indicatorDataResponse &&
                Object.keys(indicatorDataResponse).length > 0
              ) {
                indicatorCall(indicatorDataResponse);
              }
              setgrpahData(oallDataDataRespose.data);
              setLoading(false);
            }
          )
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
      // fromDate !== "" &&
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
          from: startOfMonth,
          to: endOfMonth,
        },
      };
      // console.log("allData With with date", allData);
      if (Object.keys(allData).length > 0) {
        let oReqallDataData = API.post(
            URL.getPDFDataByCommunityId,
            allData
          ),
          oReqCountryDataAge = API.post(
            URL.getIndicatorWiseDemographicsByCommunityId,
            allData
          ),
          oReqCountryDataUser = API.post(URL.getGenderUserTypeAndTPT, allData),
          oReqCountryReportingChallenge = API.post(
            URL.getIndicatorsDistrictWise,
            allData
          ),
          oReqCountryReportingChallengeFacility = API.post(
            URL.getFaciltyWiseCounter,
            allData
          ),
          oReqIndicatorData = API.post(URL.getSocialIndicator, allData);
        setLoading(true);
        Promise.all([
          oReqallDataData,
          oReqCountryDataAge,
          oReqCountryDataUser,
          oReqCountryReportingChallenge,
          oReqCountryReportingChallengeFacility,
          oReqIndicatorData,
        ])
          .then(
            ([
              oReqallDataDataRes,
              oCountryDataAgeRes,
              oCountryDataUserRes,
              oCountryReportingChallengeRes,
              oCountryReportingChallengeFacilityRes,
              oReqIndicatorDataRes,
            ]) => {
              let oallDataDataRespose =
                oReqallDataDataRes && oReqallDataDataRes.data
                  ? oReqallDataDataRes.data
                  : [];

              let countryDataAgeRespose =
                oCountryDataAgeRes && oCountryDataAgeRes.data
                  ? oCountryDataAgeRes.data.data
                  : [];
              let countryDataUserResponse =
                oCountryDataUserRes && oCountryDataUserRes.data
                  ? oCountryDataUserRes.data.data
                  : [];

              let oCountryReportingChallengeResponse =
                oCountryReportingChallengeRes &&
                oCountryReportingChallengeRes.data
                  ? oCountryReportingChallengeRes.data.data
                  : [];

              let oCountryReportingChallengeFacilityResponse =
                oCountryReportingChallengeFacilityRes &&
                oCountryReportingChallengeFacilityRes.data
                  ? oCountryReportingChallengeFacilityRes.data.data
                  : [];
              let indicatorDataResponse =
                oReqIndicatorDataRes && oReqIndicatorDataRes.data
                  ? oReqIndicatorDataRes.data.data
                  : [];
              if (
                countryDataAgeRespose &&
                Object.keys(countryDataAgeRespose).length > 0
              ) {
                ageDataCall(countryDataAgeRespose);
                genderData(countryDataAgeRespose);
              }

              if (
                countryDataAgeRespose &&
                Object.keys(countryDataAgeRespose).length > 0
              ) {
                userTypeCall(countryDataAgeRespose);
                setAgeAndGenderMasterData(countryDataAgeRespose);
              }

              if (
                countryDataUserResponse &&
                Object.keys(countryDataUserResponse).length > 0
              ) {
                userGenderCall(countryDataUserResponse);
                setUserGenderMasterData(countryDataUserResponse);
              }

              if (
                Object.keys(oCountryReportingChallengeRes.data.data).length > 0
              ) {
                districtReportChallengedata(
                  oCountryReportingChallengeRes.data.data
                );
                setDistrictReportChallengeMasterData(
                  oCountryReportingChallengeRes.data.data
                );
              }

              if (
                Object.keys(oCountryReportingChallengeFacilityRes.data.data)
                  .length > 0
              ) {
                facilityReportChallengedata(
                  oCountryReportingChallengeFacilityRes.data.data
                );
                setFacilityReportChallengeMasterData(
                  oCountryReportingChallengeFacilityRes.data.data
                );
              }

              // console.log("allData", oallDataDataRespose.data);

              if (
                indicatorDataResponse &&
                Object.keys(indicatorDataResponse).length > 0
              ) {
                indicatorCall(indicatorDataResponse);
              }
              // console.log("allData", oallDataDataRespose.data);
              setgrpahData(oallDataDataRespose.data);
              setLoading(false);
            }
          )
          .catch((error) => {
            console.log(error);
            setLoading(false);
          });
      }
    }
  }, [selectedDistrict, fromDate, toDate]);

  // const downloadAsPdf = () => {
  //   var element = document.getElementById("pdfDiv");
  //   element.classList.remove("dbdarktheme");
  //   setLoading(true);
  //   // const date = moment(new Date()).format("MMMM YYYY");
  //   const input = document.getElementById("pdfSection1");
  //   const divHeight = input.clientHeight;
  //   const divWidth = input.clientWidth;
  //   const ratio = divHeight / divWidth;

  //   html2canvas(input, { allowTaint: true, useCORS: true }).then((canvas) => {
  //     const imgData = canvas.toDataURL("image/jpeg");
  //     const pdfDOC = new jsPDF("1", "mm", "a0");

  //     const width = pdfDOC.internal.pageSize.getWidth();
  //     let height = pdfDOC.internal.pageSize.getHeight();
  //     height = ratio * width;

  //     pdfDOC.addImage(imgData, "JPEG", 15, 40, width - 20, height - 25);
  //     // let d = new Date();
  //     // pdfDOC.save("Advance_Overview_" + d.getTime() + ".pdf");
  //     // setLoading(false);
  //     // PDF second page
  //     const input2 = document.getElementById("pdfSection2");
  //     const divHeight2 = input2.clientHeight;
  //     const divWidth2 = input2.clientWidth;
  //     const ratio2 = divHeight2 / divWidth2;
  //     html2canvas(input2, { allowTaint: true, useCORS: true }).then(
  //       (canvas) => {
  //         const imgData2 = canvas.toDataURL("image/jpeg");
  //         const width2 = pdfDOC.internal.pageSize.getWidth();
  //         let height2 = pdfDOC.internal.pageSize.getHeight();
  //         height2 = ratio2 * width2;

  //         pdfDOC.addPage();
  //         pdfDOC.addImage(imgData2, "JPEG", 15, 40, width2 - 20, height2 - 25);
  //         // let d = new Date();
  //         // pdfDOC.save("Advance_Overview_" + d.getTime() + ".pdf");
  //         // setLoading(false);

  //         // PDF 3rd page
  //         const input3 = document.getElementById("pdfSection3");
  //         const divHeight3 = input3.clientHeight;
  //         const divWidth3 = input3.clientWidth;
  //         const ratio3 = divHeight3 / divWidth3;
  //         html2canvas(input3, { allowTaint: true, useCORS: true }).then(
  //           (canvas) => {
  //             const imgData3 = canvas.toDataURL("image/jpeg");
  //             const width3 = pdfDOC.internal.pageSize.getWidth();
  //             let height3 = pdfDOC.internal.pageSize.getHeight();
  //             height3 = ratio3 * width3;

  //             pdfDOC.addPage();
  //             pdfDOC.addImage(
  //               imgData3,
  //               "JPEG",
  //               15,
  //               40,
  //               width3 - 20,
  //               height3 - 25
  //             );
  //             // let d = new Date()
  //             // pdfDOC.save("Advance_Overview_" + d.getTime() + ".pdf");
  //             // setLoading(false);
  //             // var element = document.getElementById("pdfDiv");
  //             // element.classList.add("dbdarktheme");

  //             // Download PDFsection4

  //             // let d = new Date();
  //             // pdfDOC.save("Advance_Overview_" + d.getTime() + ".pdf");
  //             // setLoading(false);

  //             const input4 = document.getElementById("pdfSection4");
  //             const divHeight4 = input4.clientHeight;
  //             const divWidth4 = input4.clientWidth;
  //             const ratio4 = divHeight4 / divWidth3;
  //             html2canvas(input4, { allowTaint: true, useCORS: true }).then(
  //               (canvas) => {
  //                 const imgData4 = canvas.toDataURL("image/jpeg");
  //                 const width4 = pdfDOC.internal.pageSize.getWidth();
  //                 let height4 = pdfDOC.internal.pageSize.getHeight();
  //                 height4 = ratio4 * width4;

  //                 pdfDOC.addPage();
  //                 pdfDOC.addImage(
  //                   imgData4,
  //                   "JPEG",
  //                   20,
  //                   59,
  //                   width3 - 20,
  //                   height4 - 115
  //                 );
  //                 // let d = new Date();
  //                 // pdfDOC.save("Advance_Overview_" + d.getTime() + ".pdf");
  //                 // setLoading(false);
  //                 // var element = document.getElementById("pdfDiv");
  //                 // element.classList.add("dbdarktheme");

  //                 // Download PDFsection5

  //                 const input5 = document.getElementById("pdfSection5");
  //                 const divHeight5 = input4.clientHeight;
  //                 const divWidth5 = input4.clientWidth;
  //                 const ratio5 = divHeight4 / divWidth3;
  //                 html2canvas(input5, { allowTaint: true, useCORS: true }).then(
  //                   (canvas) => {
  //                     const imgData5 = canvas.toDataURL("image/jpeg");
  //                     const width5 = pdfDOC.internal.pageSize.getWidth();
  //                     let height5 = pdfDOC.internal.pageSize.getHeight();
  //                     height5 = ratio5 * width5;

  //                     pdfDOC.addPage();
  //                     pdfDOC.addImage(
  //                       imgData5,
  //                       "JPEG",
  //                       15,
  //                       40,
  //                       width5 - 20,
  //                       height5 - 120
  //                     );
  //                     // let d = new Date();
  //                     // pdfDOC.save("Advance_Overview_" + d.getTime() + ".pdf");
  //                     // setLoading(false);
  //                     // var element = document.getElementById("pdfDiv");
  //                     // element.classList.add("dbdarktheme");

  //                     // Download PDFsection6

  //                     const input6 = document.getElementById("pdfSection6");
  //                     const divHeight6 = input6.clientHeight;
  //                     const divWidth6 = input6.clientWidth;
  //                     const ratio6 = divHeight6 / divWidth6;

  //                     html2canvas(input6, {
  //                       allowTaint: true,
  //                       useCORS: true,
  //                     }).then((canvas) => {
  //                       const imgData6 = canvas.toDataURL("image/jpeg");
  //                       const width6 = pdfDOC.internal.pageSize.getWidth();
  //                       let height6 = pdfDOC.internal.pageSize.getHeight();
  //                       height6 = ratio6 * width6;

  //                       pdfDOC.addPage();
  //                       pdfDOC.addImage(
  //                         imgData6,
  //                         "JPEG",
  //                         15,
  //                         40,
  //                         width6 - 20,
  //                         height6 - 45
  //                       );

  //                       const input7 = document.getElementById("pdfSection7");
  //                     const divHeight7 = input7.clientHeight;
  //                     const divWidth7 = input7.clientWidth;
  //                     const ratio7 = divHeight7 / divWidth7;

  //                     html2canvas(input7, {
  //                       allowTaint: true,
  //                       useCORS: true,
  //                     }).then((canvas) => {
  //                       const imgData7 = canvas.toDataURL("image/jpeg");
  //                       const width7 = pdfDOC.internal.pageSize.getWidth();
  //                       let height7 = pdfDOC.internal.pageSize.getHeight();
  //                       height7 = ratio7 * width7;

  //                       pdfDOC.addPage();
  //                       pdfDOC.addImage(
  //                         imgData7,
  //                         "JPEG",
  //                         15,
  //                         40,
  //                         width7 - 20,
  //                         height7 - 45
  //                       );
  //                       let d = new Date();
  //                       pdfDOC.save("Advance_Overview_" + d.getTime() + ".pdf");
  //                       setLoading(false);
  //                       var element = document.getElementById("pdfDiv");
  //                       element.classList.add("dbdarktheme");

  //                       })
  //                     });
  //                   }
  //                 );
  //               }
  //             );
  //           }
  //         );
  //       }
  //     );
  //   });
  // };

  const downloadAsPdf = () => {
    console.log("function called");
    var element = document.getElementById("pdfDiv");
    element.classList.remove("dbdarktheme");
    setLoading(true);

    var imgWidth = 210;
    var pageHeight = 320;
    var margin = 3;
    var doc = new jsPDF("p", "mm");

    // for(let i=0;i<=arr.length;i++){
    let input1 = document.getElementById("pdfSection1");

    html2canvas(input1, { allowTaint: true, useCORS: true })
      .then((canvas) => {
        var imgHeight = (canvas.height * imgWidth) / canvas.width;
        var heightLeft = imgHeight;

        let imgData = canvas.toDataURL("image/jpeg");

        var position = 0;

        doc.addImage(imgData, "PNG", margin, position, imgWidth, imgHeight);

        heightLeft -= pageHeight;

        while (heightLeft >= 0) {
          console.log("function called inside");
          position = heightLeft - imgHeight;
          doc.addPage();
          doc.addImage(imgData, "PNG", margin, position, imgWidth, imgHeight);
          heightLeft -= pageHeight;
        }
        doc.addPage();
        // if(i != arr.length-1){
        //   doc.addPage();
        // }
        // if(i == arr.length-1){
        //   doc.save('file.pdf')
        // }

        // doc.save('file.pdf')
        // setLoading(false)

        // ele1.classList.remove("hide")
        // ele2.classList.remove("hide")
      })
      .then(() => {
        var imgWidth = 210;
        var pageHeight = 320;
        let input2 = document.getElementById("pdfSection2");

        html2canvas(input2, { allowTaint: true, useCORS: true })
          .then((canvas) => {
            var imgHeight = (canvas.height * imgWidth) / canvas.width;
            var heightLeft = imgHeight;

            let imgData = canvas.toDataURL("image/jpeg");

            var position = 10;

            doc.addImage(imgData, "PNG", margin, position, imgWidth, imgHeight);

            heightLeft -= pageHeight;

            while (heightLeft >= 0) {
              console.log("function called inside");
              position = heightLeft - imgHeight;
              doc.addPage();
              doc.addImage(
                imgData,
                "PNG",
                margin,
                position,
                imgWidth,
                imgHeight
              );
              heightLeft -= pageHeight;
            }
            doc.addPage();

            // if(i != arr.length-1){
            //   doc.addPage();
            // }
            // if(i == arr.length-1){
            //   doc.save('file.pdf')
            // }

            // doc.save('file.pdf')
            // setLoading(false)

            // ele1.classList.remove("hide")
            // ele2.classList.remove("hide")
          })
          .then(() => {
            var imgWidth = 210;
            var pageHeight = 320;
            let input3 = document.getElementById("pdfSection3");

            html2canvas(input3, { allowTaint: true, useCORS: true }).then(
              (canvas) => {
                var imgHeight = (canvas.height * imgWidth) / canvas.width;
                var heightLeft = imgHeight;
                console.log("input3", input3);
                let imgData = canvas.toDataURL("image/jpeg");

                var position = 10;

                doc.addImage(imgData, "PNG", 0, position, imgWidth, imgHeight);

                heightLeft -= pageHeight;

                while (heightLeft >= 0) {
                  console.log("function called inside3");
                  position = heightLeft - imgHeight;
                  doc.addPage();
                  doc.addImage(
                    imgData,
                    "PNG",
                    0,
                    position,
                    imgWidth,
                    imgHeight
                  );
                  heightLeft -= pageHeight;
                }
                doc.addPage();
                // if(i != arr.length-1){
                //   doc.addPage();
                // }
                // if(i == arr.length-1){
                //   doc.save('file.pdf')
                // }

                // doc.save('file.pdf')
                // setLoading(false)

                // ele1.classList.remove("hide")
                // ele2.classList.remove("hide")
              }
            );
          })
          .then(() => {
            var imgWidth = 210;
            var pageHeight = 235;
            let input4 = document.getElementById("pdfSection4");

            html2canvas(input4, { allowTaint: true, useCORS: true }).then(
              (canvas) => {
                var imgHeight = (canvas.height * imgWidth) / canvas.width;
                var heightLeft = imgHeight;

                let imgData = canvas.toDataURL("image/jpeg");

                var position = 10;

                doc.addImage(imgData, "PNG", 0, position, imgWidth, imgHeight);

                heightLeft -= pageHeight;

                while (heightLeft >= 0) {
                  console.log("function called inside");
                  position = heightLeft - imgHeight;
                  doc.addPage();
                  doc.addImage(
                    imgData,
                    "PNG",
                    0,
                    position,
                    imgWidth,
                    imgHeight
                  );
                  heightLeft -= pageHeight;
                }
                doc.addPage();
                // if(i != arr.length-1){
                //   doc.addPage();
                // }
                // if(i == arr.length-1){
                //   doc.save('file.pdf')
                // }

                // doc.save('file.pdf')
                // setLoading(false)

                // ele1.classList.remove("hide")
                // ele2.classList.remove("hide")
              }
            );
          })
          .then(() => {
            var imgWidth = 210;
            var pageHeight = 320;
            let input5 = document.getElementById("pdfSection5");

            html2canvas(input5, { allowTaint: true, useCORS: true }).then(
              (canvas) => {
                var imgHeight = (canvas.height * imgWidth) / canvas.width;
                var heightLeft = imgHeight;

                let imgData = canvas.toDataURL("image/jpeg");

                var position = 10;

                doc.addImage(imgData, "PNG", 0, position, imgWidth, imgHeight);

                heightLeft -= pageHeight;

                while (heightLeft >= 0) {
                  console.log("function called inside");
                  position = heightLeft - imgHeight;
                  doc.addPage();
                  doc.addImage(
                    imgData,
                    "PNG",
                    0,
                    position,
                    imgWidth,
                    imgHeight
                  );
                  heightLeft -= pageHeight;
                }
                doc.addPage();
                // if(i != arr.length-1){
                //   doc.addPage();
                // }
                // if(i == arr.length-1){
                //   doc.save('file.pdf')
                // }

                // doc.save('file.pdf')
                // setLoading(false)

                // ele1.classList.remove("hide")
                // ele2.classList.remove("hide")
              }
            );
          })
          .then(() => {
            var imgWidth = 210;
            var pageHeight = 235;
            let input6 = document.getElementById("pdfSection6");

            html2canvas(input6, { allowTaint: true, useCORS: true })
              .then((canvas) => {
                var imgHeight = (canvas.height * imgWidth) / canvas.width - 35;
                var heightLeft = imgHeight;

                let imgData = canvas.toDataURL("image/jpeg");

                var position = 10;

                doc.addImage(imgData, "PNG", 0, position, imgWidth, imgHeight);

                heightLeft -= pageHeight;

                while (heightLeft >= 0) {
                  console.log("function called inside6");
                  position = heightLeft - imgHeight;
                  doc.addPage();
                  doc.addImage(
                    imgData,
                    "PNG",
                    0,
                    position,
                    imgWidth,
                    imgHeight
                  );
                  heightLeft -= pageHeight;
                }
                doc.addPage();
                // if(i != arr.length-1){
                //   doc.addPage();
                // }
                // if(i == arr.length-1){
                //   doc.save('file.pdf')
                // }

                // doc.save('file.pdf')
                // setLoading(false)
              })
              .then(() => {
                var imgWidth = 210;
                var pageHeight = 240;
                let input6 = document.getElementById("pdfSection7");

                html2canvas(input6, { allowTaint: true, useCORS: true }).then(
                  (canvas) => {
                    var imgHeight =
                      (canvas.height * imgWidth) / canvas.width - 35;
                    var heightLeft = imgHeight;

                    let imgData = canvas.toDataURL("image/jpeg");

                    var position = 10;

                    doc.addImage(
                      imgData,
                      "PNG",
                      0,
                      position,
                      imgWidth,
                      imgHeight
                    );

                    heightLeft -= pageHeight;

                    while (heightLeft >= 0) {
                      console.log("function called inside6");
                      position = heightLeft - imgHeight;
                      doc.addPage();
                      doc.addImage(
                        imgData,
                        "PNG",
                        0,
                        position,
                        imgWidth,
                        imgHeight
                      );
                      heightLeft -= pageHeight;
                    }

                    // if(i != arr.length-1){
                    //   doc.addPage();
                    // }
                    // if(i == arr.length-1){
                    //   doc.save('file.pdf')
                    // }

                    // doc.save('file.pdf')
                    // setLoading(false)

                    let d = new Date();
                    doc.save("Advance_Overview_" + d.getTime() + ".pdf");
                    var element = document.getElementById("pdfDiv");
                    element.classList.add("dbdarktheme");
                    setLoading(false);
                  }
                );
              });
          });
      })
      .catch(() => {
        const errorObj = {
          component: "DownloadOverviewPageSecond",
          method: "downloadAsPdf",
        };
        logError(errorObj);
      });
    // }

    // setLoading(false)
    // setResetDownloadFunction(false);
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
        (graphData.overviewStats.totalCaseResolved /
          graphData.overviewStats.totalCaseRaised) *
          100 >
          0
          ? (graphData.overviewStats.totalCaseResolved /
              graphData.overviewStats.totalCaseRaised) *
              100
          : //.toFixed(2)
            (graphData.overviewStats.totalCaseResolved /
              graphData.overviewStats.totalCaseRaised) *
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

      if (toDate == "") {
        setshowEndDate(
          moment(graphData.communityDetails.TodaysDate).format("MMMM YYYY")
        );
      } else if (toDate != "") {
        setshowEndDate(moment(toDate).format("MMMM YYYY"));
      }
    }
  }, [graphData, fromDate, toDate]);

  let renderAgeChart = () => {
    // console.log(showAgeData, Object.keys(showAgeData).length, "showAgeData");
    if (Object.keys(showAgeData).length > 0) {
      return Object.keys(showAgeData).map((el) => {
        return (
          // <p>
          // {el}
          // {JSON.stringify(showAgeData[el].Total)}
          // </p>
          // removed id="pdfSection3" from here
          <div className="row mx-0px w-100 mb-0px">
            <div className="col-4 leftchallengediv">
              <div className="row">
                <div className="col-3 hide">
                  <p className="mb-0 text-center">
                    {/* <img
                      src={require("../../assets/images/icons/walkingman.png")}
                      alt="gallary"
                      className=""
                    /> */}
                  </p>
                </div>
                <div className="col-2">
                  <p className="mb-0 text-center">
                    {/* <img
                      src={require("../../assets/images/icons/walkingman.png")}
                      alt="gallary"
                      className=""
                    /> */}
                  </p>
                </div>
                <div className="col-4 headervertcenter">
                  <p className="mb-0 text-center">{t(el)}</p>
                </div>
                <div className="col-4 headervertcenter">
                  <p className="mb-0 text-center">
                    <span className="challengenumber">
                      {isNaN(showAgeData[el].Total) == true
                        ? "NA"
                        : showAgeData[el].Total + "%"}
                    </span>
                  </p>
                </div>
                <div className="col-2">
                  <p className="mb-0 text-center">
                    {/* <img
                      src={require("../../assets/images/icons/walkingman.png")}
                      alt="gallary"
                      className=""
                    /> */}
                  </p>
                </div>
              </div>
            </div>

            <div className="col-8">
              {/* hhh */}
              <div className="row mx-0px rightsection">
                {Object.keys(showAgeData[el].progressBars).length > 0 ? (
                  Object.keys(showAgeData[el].progressBars).map((ele) => {
                    return (
                      <>
                        <div className="col">
                          <div className="natchartholder circlechart">
                            <ChartComponent
                              options={chartAge(
                                showAgeData[el].progressBars[ele]
                              )}
                              className=""
                              showBtns={false}
                              hideDropdown={true}
                            />
                            <p className="mb-2 text-center legendcircleholder">
                              <div className=""></div>
                              {t(ele)}
                            </p>
                          </div>
                        </div>
                      </>
                    );
                  })
                ) : (
                  <div className="dataWarning">
                    <Alert
                      variant="warning"
                      className="text-center alert-warning my-3"
                    >
                      {Object.keys(graphData).length == 0
                        ? t("Loading...")
                        : t("Data not available!")}
                      {/* {t("Data not available!")} */}
                    </Alert>
                  </div>
                )}
              </div>
            </div>
          </div>
        );
      });
    }
    return null;
  };

  // let renderGenderchart = () => {};
  let renderUserChart = () => {
    // console.log(showAgeData, Object.keys(showAgeData).length, "showAgeData");
    if (Object.keys(showUserData).length > 0) {
      return Object.keys(showUserData).map((el) => {
        return (
          <div className="row mx-0px ">
            <div className="col-2 headervertcenter">
              <p className="mb-0 text-right">
                {/* <img
src={require("../../assets/images/icons/fever.svg")}
alt="gallary"
className="w-100px"
/> */}
              </p>
              <p className="mb-0 w-100 text-center">{t(el)}</p>
            </div>
            <div className="col-1 headervertcenter">
              <p className="mb-0 text-center">
                <span className="challengenumber">
                  {isNaN(showUserData[el].Total) == true
                    ? "NA"
                    : showUserData[el].Total + "%"}
                </span>
              </p>
            </div>
            {
              // updated code here
              isNaN(showUserData[el].Total) == true ? (
                <Alert
                  variant="warning"
                  className="text-center alert-warning my-3 col-9"
                >
                  {t("Data not available!")}
                </Alert>
              ) : Object.keys(showUserData[el].progressBars).length > 0 ? (
                Object.keys(showUserData[el].progressBars).map((ele) => {
                  return (
                    <>
                      <div className="col-3 ">
                        <div className="natchartholder circlechart">
                          <ChartComponent
                            options={chartAge(
                              showUserData[el].progressBars[ele]
                            )}
                            className=""
                            showBtns={false}
                            hideDropdown={true}
                          />
                        </div>
                        <p className="mb-0 w-100 text-center">{t(ele)}</p>
                      </div>
                    </>
                  );
                })
              ) : (
                <div className="dataWarning col-9">
                  <Alert
                    variant="warning"
                    className="text-center alert-warning my-3"
                  >
                    {Object.keys(graphData).length == 0
                      ? t("Loading...")
                      : t("Data not available!")}
                    {/* {t("Data not available!")} */}
                  </Alert>
                </div>
              )
            }
          </div>
        );
      });
    }
    return null;
  };

  return (
    <div className="container-fluid my-4 dbdarktheme" id="pdfDiv">
      <Loader isLoading={loading} />
      <div className="row bgwhiteopaque mx-0px headerdiv">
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
                      <Trans>{t("Country")}</Trans>
                    </label>
                  </Col>
                  <Col lg="12" className="controlholderheader">
                    <Select
                      name="Country"
                      placeholder={t("Country")}
                      options={masterCountryList}
                      isDisabled={true}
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
                      <Trans>{t("Province")}</Trans>
                    </label>
                  </Col>
                  <Col lg="12" className="controlholderheader">
                    <Select
                      name="Province"
                      placeholder={t("Province")}
                      value={selectedProvince}
                      onChange={(e) => setselectedProvince(e)}
                      options={[
                        { value: "Select", label: t("Please select province") },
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
                      <Trans>{t("District")}</Trans>
                    </label>
                  </Col>
                  <Col lg="12" className="controlholderheader">
                    <Select
                      name="District"
                      placeholder={t("District")}
                      value={selectedDistrict}
                      onChange={(e) => setselectedDistrict(e)}
                      options={[
                        { value: "Select", label: t("Please select district") },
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
                      <Form.Label>{t("Select Month")}</Form.Label>
                      <Form.Control
                        type="month"
                        name="todate"
                        value={t(toDate)}
                        onChange={({ target }) => {
                          settoDate(target.value);
                        }}
                      />
                    </Form.Group>
                  </Col>
                </Row>
              </Col>
            </Row>
          </div>
        </Row>
      </div>

      {graphData &&
      Object.keys(graphData).length > 0 &&
      (toDate == "" || toDate != "") ? (
        <>
          <div className="nationalpdfmaindiv" id="pdfSection1">
            <div className="row bgwhiteopaque mx-0px px40py20">
              <div className="col-2 headervertcenter">
                {/* {console.log("countryisocode,", selectedCountry.obj.countryisocode)} */}
                {selectedCountry &&
                Object.keys(selectedCountry).length > 0 &&
                selectedCountry.obj.countryisocode == "MOZ" ? (
                  <>
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/mozemb.png")}
                        alt="gallary"
                        className="w-100px"
                      />
                    </p>
                    <p className="text-uppercase text-center mt-10px mb-10px">
                      <b>
                        {Object.keys(selectedCountry).length > 0
                          ? selectedCountry.label.toUpperCase()
                          : ""}
                      </b>
                    </p>
                  </>
                ) : Object.keys(selectedCountry).length > 0 &&
                  selectedCountry.obj.countryisocode == "TJK" ? (
                  <>
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/NTP.png")}
                        alt="gallary"
                        className="w-100px"
                      />
                    </p>
                    <p className="text-uppercase text-center mt-10px mb-10px">
                      <b>
                        {Object.keys(selectedCountry).length > 0
                          ? selectedCountry.label.toUpperCase()
                          : ""}
                      </b>
                    </p>
                  </>
                ) : (
                  ""
                )}
              </div>
              <div className="col-7 headervertcenter">
                <p className="mb-0 text-center">
                  {/* <img
                    src={require("../../assets/images/oibiglogo.png")}
                    alt="gallary"
                    className="w-300px"
                  /> */}
                  <div className="appbgpdflogo"></div>
                </p>

                <p className="text-uppercase text-center mb-0 color-titlered fw-bold fs-18px">
                  <b>
                    {Object.keys(selectedCountry).length > 0 &&
                    selectedProvince.value == "Select" &&
                    selectedDistrict.value == "Select"
                      ? t(selectedCountry.label.toUpperCase())
                      : Object.keys(selectedCountry).length > 0 &&
                        selectedProvince.value != "Select" &&
                        selectedDistrict.value == "Select"
                      ? t(
                          selectedCountry.label
                            .toUpperCase()
                            .concat(
                              ` - ${selectedProvince.label.toUpperCase()}`
                            )
                        )
                      : Object.keys(selectedCountry).length > 0 &&
                        selectedProvince.value != "Select" &&
                        selectedDistrict.value != "Select"
                      ? t(
                          selectedCountry.label.toUpperCase()
                            .concat(` - ${selectedProvince.label.toUpperCase()}
                - ${selectedDistrict.label.toUpperCase()}`)
                        )
                      : ""}
                  </b>
                </p>

                <p className="text-center mt-0px mb-0 font-italic">
                  <b>
                    {selectedProvince.value !== "Select" &&
                    selectedDistrict.value !== "Select"
                      ? t("(District Report)")
                      : selectedProvince.value !== "Select" &&
                        selectedDistrict.value == "Select"
                      ? t("(Province Report)")
                      : t("(National Report)")}
                  </b>
                </p>
                <p className="text-center mt-0px mb-10px fw-bold color-titleorange">
                  {showEndDate === "Invalid date"
                    ? moment(Date()).format("MMMM YYYY")
                    : t(showEndDate)}
                </p>
              </div>
              <div className="col-3 headervertcenter">
                {selectedCountry &&
                Object.keys(selectedCountry).length > 0 &&
                selectedCountry.obj.countryisocode == "MOZ" ? (
                  <>
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/adpp.png")}
                        alt="gallary"
                        className="w-150px"
                      />
                    </p>
                    <p className="text-uppercase text-center mt-10px mb-10px fs-18px">
                      <b>ADPP</b>
                    </p>
                  </>
                ) : selectedCountry &&
                  Object.keys(selectedCountry).length > 0 &&
                  selectedCountry.obj.countryisocode == "TJK" ? (
                  <>
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/StopTBPTLogo_CMYK.png")}
                        alt="gallary"
                        className="w-150px"
                      />
                    </p>
                  </>
                ) : (
                  ""
                )}
              </div>
            </div>
            <div className="row bgwhiteopaque mx-0px px40py20">
              <div className="col-12 headervertcenter">
                <p className="redboxtext">{t("CUMULATIVE")}</p>
              </div>

              <div className="col-3 headervertcenter">
                <p className=" text-center statsnumberred">
                  {Object.keys(graphData).length > 0
                    ? graphData.overviewStats.numberOfApplicantAndGuestUsers
                    : ""}
                </p>
                <p className=" text-center  statstitlegrey">
                  <span>{t("People engaged")}</span>
                </p>
              </div>
              <div className="col-3 headervertcenter">
                <p className=" text-center statsnumberred">
                  {Object.keys(graphData).length > 0
                    ? graphData.overviewStats.numberOfApplicants
                    : ""}
                </p>
                <p className=" text-center  statstitlegrey">
                  <span>{t("Registered")}</span>
                </p>
              </div>

              <div className="col-3 headervertcenter">
                <p className=" text-center statsnumberred">
                  <span className="leftspantext">
                    {/* {Object.keys(graphData).length > 0
                  ? ((graphData.overviewStats.totalCaseResolved/graphData.overviewStats.totalCaseRaised * 100)) > 0 ? ((graphData.overviewStats.totalCaseResolved/graphData.overviewStats.totalCaseRaised * 100)).toFixed(2) : ((graphData.overviewStats.totalCaseResolved/graphData.overviewStats.totalCaseRaised * 100))
                  : ""} */}
                    {/* {isNaN(showOverAllPercent) == true ? 0 : showOverAllPercent}
                    % */}
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStats.numberOfUsersWhoRaiseCase
                      : ""}
                  </span>
                  <span className="rightspantext">
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStats.totalCaseRaised
                      : ""}
                  </span>
                </p>
                <p className=" text-center  statstitlegrey separatedivposition">
                  <p className="leftspandowntext">
                    {t("People Reported Challenges")}
                  </p>
                  <p className="leftspandowntext">{t("Challenges Reported")}</p>
                </p>
              </div>
              <div className="col-3 headervertcenter">
                <p className=" text-center statsnumberred">
                  <span className="leftspantext">
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStats.totalCaseResolved
                      : ""}
                  </span>
                  <span className="rightspantext">
                    {/* {Object.keys(graphData).length > 0
                  ? ((graphData.overviewStats.totalCaseResolved/graphData.overviewStats.totalCaseRaised * 100)) > 0 ? ((graphData.overviewStats.totalCaseResolved/graphData.overviewStats.totalCaseRaised * 100)).toFixed(2) : ((graphData.overviewStats.totalCaseResolved/graphData.overviewStats.totalCaseRaised * 100))
                  : ""} */}
                    {isNaN(showOverAllPercent) == true
                      ? 0
                      : Math.round(showOverAllPercent)}
                    %
                  </span>
                </p>
                <p className=" text-center  statstitlegrey">
                  <span>{t("Challenges resolved")}</span>
                </p>
              </div>
            </div>
            <div className="row bgwhiteopaque mx-0px px40py20">
              <div className="col-12 headervertcenter">
                <p className="redboxtext">
                  {showEndDate === "Invalid date"
                    ? moment(Date()).format("MMMM YYYY")
                    : t(showEndDate)}
                </p>
              </div>
              <div className="col-3 headervertcenter">
                <p className=" text-center statsnumberred">
                  {Object.keys(graphData).length > 0
                    ? graphData.overviewStatsForCurrentMonth
                        .numberOfApplicantAndGuestUsers
                    : ""}
                </p>
                <p className=" text-center  statstitlegrey">
                  <span>{t("People engaged")}</span>
                </p>
              </div>
              <div className="col-3 headervertcenter">
                <p className=" text-center statsnumberred">
                  {Object.keys(graphData).length > 0
                    ? graphData.overviewStatsForCurrentMonth.numberOfApplicants
                    : ""}
                </p>
                <p className=" text-center  statstitlegrey">
                  <span>{t("Registered")}</span>
                </p>
              </div>
              <div className="col-3 headervertcenter">
                <p className=" text-center statsnumberred">
                  <span className="leftspantext">
                    {/* {Object.keys(graphData).length > 0
                  ? ((graphData.overviewStats.totalCaseResolved/graphData.overviewStats.totalCaseRaised * 100)) > 0 ? ((graphData.overviewStats.totalCaseResolved/graphData.overviewStats.totalCaseRaised * 100)).toFixed(2) : ((graphData.overviewStats.totalCaseResolved/graphData.overviewStats.totalCaseRaised * 100))
                  : ""} */}
                    {/* {isNaN(showOverAllPercent) == true ? 0 : showOverAllPercent}
                    % */}
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStatsForCurrentMonth
                          .numberOfUsersWhoRaiseCase
                      : ""}
                  </span>
                  <span className="rightspantext">
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStatsForCurrentMonth.totalCaseRaised
                      : ""}
                  </span>
                </p>
                <p className=" text-center  statstitlegrey separatedivposition">
                  <p className="leftspandowntext">
                    {t("People Reported Challenges")}
                  </p>
                  <p className="leftspandowntext">{t("Challenges Reported")}</p>
                </p>
              </div>
              <div className="col-3 headervertcenter">
                <p className=" text-center statsnumberred">
                  <span className="leftspantext">
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStatsForCurrentMonth.totalCaseResolved
                      : ""}
                  </span>
                  <span className="rightspantext">
                    {/* {Object.keys(graphData).length > 0
                  ? ((graphData.overviewStatsForCurrentMonth.totalCaseResolved/graphData.overviewStatsForCurrentMonth.totalCaseRaised * 100)) > 0 ? ((graphData.overviewStatsForCurrentMonth.totalCaseResolved/graphData.overviewStatsForCurrentMonth.totalCaseRaised * 100)).toFixed(2) : ((graphData.overviewStatsForCurrentMonth.totalCaseResolved/graphData.overviewStatsForCurrentMonth.totalCaseRaised * 100))
                  : ""} */}
                    {isNaN(showMonthyOverAllPercent) == true
                      ? 0
                      : Math.round(showMonthyOverAllPercent)}
                    %
                  </span>
                </p>
                <p className=" text-center  statstitlegrey">
                  <span>{t("Challenges resolved")}</span>
                </p>
              </div>
            </div>
            <div className="row bgwhiteopaque mx-0px px40py20">
              <div className="col-12 headervertcenter">
                <div className="w-100">
                  <p className=" text-center statsnumberred">
                    {t("TOP 3 CHALLENGES TRENDS OVER LAST YEAR")}
                  </p>
                  <div className="greydivbg">
                    <div className="row mx-0px">
                      <div className="col-12">
                        <div className="natchartholder">
                          {/* {console.log("graphData",graphData)} */}
                          {graphData &&
                          Object.keys(graphData).length > 0 &&
                          Object.keys(graphData.serviceWiseLineChart).length >
                            0 ? (
                            <ChartComponent
                              options={chartOne(graphData)}
                              className=""
                              showBtns={false}
                              hideDropdown={true}
                            />
                          ) : (
                            <Alert
                              variant="warning"
                              className="text-center alert-warning my-3"
                            >
                              {t("Data not available!")}
                            </Alert>
                          )}
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <div className="row bgwhiteopaque mx-0px px40py20">
              <div className="col-3 headervertcenter">
                <div className="reddiv">
                  <p className="mb-0 text-center">
                    <img
                      src={require("../../assets/images/icons/newTB.png")}
                      alt="gallary"
                      className="w-80px"
                    />
                  </p>
                  <p className="mb-0 text-center yellownumber">
                    {graphData && Object.keys(graphData).length > 0
                      ? graphData.updatedContentAndTBFacility
                          .TBRelatedContentPublished
                      : ""}
                  </p>
                  <p className="mb-0 text-center color-white">
                    {t("New TB related contents published")}
                  </p>
                </div>
              </div>

              <div className="col-3 headervertcenter">
                <div className="reddiv">
                  <p className="mb-0 text-center">
                    <img
                      src={require("../../assets/images/icons/redbulb.png")}
                      alt="gallary"
                      className="w-80px"
                    />
                  </p>
                  <p className="mb-0 text-center yellownumber">
                    {graphData && Object.keys(graphData).length > 0
                      ? graphData.updatedContentAndTBFacility.InformationToTB
                      : ""}
                  </p>
                  <p className="mb-0 text-center color-white">
                    {t("People were provided with information on TB")}
                  </p>
                </div>
              </div>
              <div className="col-3 headervertcenter">
                <div className="reddiv">
                  <p className="mb-0 text-center">
                    <img
                      src={require("../../assets/images/icons/redpeople.png")}
                      alt="gallary"
                      className="w-80px"
                    />
                  </p>
                  <p className="mb-0 text-center yellownumber">
                    {graphData && Object.keys(graphData).length > 0
                      ? graphData.updatedContentAndTBFacility
                          .PeopleInDiscussionForum
                      : ""}
                  </p>
                  <p className="mb-0 text-center color-white">
                    {t(
                      "People participated in important discussions on community forum"
                    )}
                  </p>
                </div>
              </div>
              <div className="col-3 headervertcenter">
                <div className="reddiv">
                  <p className="mb-0 text-center">
                    <img
                      src={require("../../assets/images/icons/redmarker.png")}
                      alt="gallary"
                      className="w-80px"
                    />
                  </p>
                  <p className="mb-0 text-center yellownumber">
                    {graphData && Object.keys(graphData).length > 0
                      ? graphData.updatedContentAndTBFacility.caseCountForNearme
                      : ""}
                  </p>
                  <p className="mb-0 text-center color-white">
                    {t(
                      "Were helped with accessing their nearest health facilities"
                    )}
                  </p>
                </div>
              </div>
            </div>
          </div>
          {/* updated html start from here */}
          <div className="nationalpdfmaindiv" id="pdfSection2">
            <div className="row bgwhiteopaque mx-0px px40py20">
              <div className="col-12 headervertcenter">
                <div className="w-100">
                  <p className="text-center statsnumberred p-2 d-flex justify-space-between">
                    {/* <select onChange={e =>{
                        console.log(e.target.value,"e.target.value")
                        genderData(ageAndGenderMasterData,Boolean(e.target.value))
                    }}
                    style={{
                      "background-color": "transparent",
                      "border": "none"
                      }}>
                      <option value="false">TOP 3</option>
                      <option value="true">ALL</option>
                    </select> */}
                    {t("TOP 3 CHALLENGES FACED BY EACH GENDERS")}
                    <div className="alltoplocationselectionbtnholder">
                      {/* {console.log("ageAndGenderMasterData",ageAndGenderMasterData)} */}
                      <Button
                        variant="primary"
                        // size="sm"
                        className="mx-2 p-1"
                        onClick={(e) => {
                          // setToggleGender(true)
                          genderData(ageAndGenderMasterData, true);
                          // setisTrend(true);
                        }}
                      >
                        {t("All")}
                      </Button>
                      /
                      <Button
                        variant="primary"
                        // size="sm"
                        className="mx-2 p-1"
                        onClick={(e) => {
                          // setToggleGender(false)
                          genderData(ageAndGenderMasterData, false);
                          // setisTrend(true);
                        }}
                      >
                        {t("Top 3")}
                      </Button>
                    </div>
                  </p>
                  <div className="greydivbg vert_center p-20px">
                    <div className="row mx-0px w-100">
                      {/* {console.log("showGenderData",showGenderData)} */}
                      {showGenderData &&
                        showGenderData.length > 0 &&
                        showGenderData.map((ele, index) => {
                          // console.log(ele);
                          return (
                            <>
                              <div className="col">
                                {/* <p className="mb-0 text-center">
                                  <img
                                    src={require("../../assets/images/icons/malefemalepic.png")}
                                    alt="gallary"
                                    className="mw-12percent"
                                  />
                                </p> */}
                                <p className="blackboldtext">{t(ele.gender)}</p>
                                {Object.keys(ele.topData).length > 0 ? (
                                  Object.keys(ele.topData).map((el, i) => {
                                    // console.log("elsd", el);
                                    return (
                                      <>
                                        <div className="progresspercentdivholder w-100">
                                          <p className="progresspercent">
                                            {isNaN(ele.topData[el]) == true
                                              ? " - "
                                              : ele.topData[el] + "%"}
                                          </p>
                                          <p className="w-100 mb-0">
                                            <ProgressBar>
                                              <ProgressBar
                                                variant="chartblue"
                                                now={ele.topData[el]}
                                                key={1}
                                              />
                                              <ProgressBar
                                                variant="chartgrey"
                                                now={100 - +ele.topData[el]}
                                                key={2}
                                              />
                                            </ProgressBar>
                                          </p>
                                          <p className="progresstitle">
                                            {t(el)}
                                          </p>
                                        </div>
                                      </>
                                    );
                                  })
                                ) : (
                                  <Alert
                                    variant="warning"
                                    className="text-center alert-warning my-3"
                                  >
                                    {t("Data not available!")}
                                  </Alert>
                                )}
                                {Object.keys(ele.topData).length > 0 ? (
                                  <p className="numberdivholder">
                                    <span className="spanblue">
                                      {isNaN(ele.total) == true
                                        ? "NA"
                                        : ele.total + "%"}
                                    </span>
                                  </p>
                                ) : (
                                  ""
                                )}
                              </div>
                            </>
                          );
                        })}
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div className="nationalpdfmaindiv" id="pdfSection3">
            <div className="row bgwhiteopaque mx-0px px40py20">
              <div className="col-12 headervertcenter">
                <div className="w-100">
                  <p className=" text-center statsnumberred p-2 d-flex justify-space-between">
                    {t("TOP 3 CHALLENGES FACED BY EACH AGE GROUPS")}
                    <div className="alltoplocationselectionbtnholder">
                      <Button
                        variant="primary"
                        // size="sm"
                        className="mx-2 p-1"
                        onClick={(e) => {
                          // setToggleGender(true)
                          ageDataCall(ageAndGenderMasterData, true);
                          // setisTrend(true);
                        }}
                      >
                        {t("All")}
                      </Button>
                      /
                      <Button
                        variant="primary"
                        // size="sm"
                        className="mx-2 p-1"
                        onClick={(e) => {
                          // setToggleGender(false)
                          ageDataCall(ageAndGenderMasterData, false);
                          // setisTrend(true);
                        }}
                      >
                        {t("Top 3")}
                      </Button>
                    </div>
                  </p>
                  <div className="greydivbg vert_center p-20px flex-column">
                    <div className="row mx-0px w-100 mb-0px">
                      <div className="col-4 p-0px">
                        {" "}
                        <p className="redboxmedtext text-center mt-10px">
                          {t("TOTAL CHALLENGES")}
                        </p>
                      </div>
                      <div className="col-8">
                        {" "}
                        <p className="redboxmedtext text-center mt-10px">
                          {t("TOP 3 CHALLENGES UNDER EACH AGE CATEGORY")}
                        </p>
                      </div>
                    </div>

                    {renderAgeChart()}
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div className="nationalpdfmaindiv" id="pdfSection4">
            <div className="row bgwhiteopaque mx-0px px40py20">
              <div className="col-12 headervertcenter">
                <div className="w-100">
                  <p className=" text-center statsnumberred">
                    {t("TOP 3 CHALLENGES FACED BY EACH TB RISK GROUPS/KP")}
                    <div className="alltoplocationselectionbtnholder">
                      <Button
                        variant="primary"
                        // size="sm"
                        className="mx-2 p-1"
                        onClick={(e) => {
                          // setToggleGender(true)
                          userTypeCall(ageAndGenderMasterData, true);
                          // setisTrend(true);
                        }}
                      >
                        {t("All")}
                      </Button>
                      /
                      <Button
                        variant="primary"
                        // size="sm"
                        className="mx-2 p-1"
                        onClick={(e) => {
                          // setToggleGender(false)
                          userTypeCall(ageAndGenderMasterData, false);
                          // setisTrend(true);
                        }}
                      >
                        {t("Top 3")}
                      </Button>
                    </div>
                  </p>
                  <div className="greydivbg p-20px">
                    <div className="row mx-0px w-100 mb-30px">
                      <div className="col-4">
                        {" "}
                        <p className="redboxmedtext text-right mt-10px">
                          {t("TOTAL CHALLENGES")}
                        </p>
                      </div>
                      <div className="col-8">
                        {" "}
                        <p className="redboxmedtext text-center mt-10px">
                          {t("TOP 3 CHALLENGES UNDER EACH AGE CATEGORY")}
                        </p>
                      </div>
                    </div>
                    {renderUserChart()}
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div className="nationalpdfmaindiv" id="pdfSection5">
            <div className="row bgwhiteopaque mx-0px px40py20">
              <div className="col-6 headervertcenter">
                <div className="w-100">
                  <p className=" text-center statsnumberred">
                    {t("TOP 3 CHALLENGES FACED BY EACH TB RISK GROUPS/KP")}
                  </p>
                  <div className="greydivbg vert_center p-20px flex-column">
                    {Object.keys(UserGenderData).length > 0 ? (
                      Object.keys(UserGenderData).map((data, i) => {
                        return (
                          <div className="row mx-0px w-100 mb-3 mt-3">
                            <div className="col-4">
                              <div className="row">
                                <div className="col-12">
                                  <p className="mb-0 w-100 text-center">
                                    {t(data)}
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-8 headervertcenter">
                              <div className="kpprogressbarholder">
                                <ProgressBar>
                                  {GenderTypes.length > 0 &&
                                    GenderTypes.map((g, i) => {
                                      return (
                                        <ProgressBar
                                          variant={`chart${i}`}
                                          now={
                                            UserGenderData[data][g] == 0
                                              ? 100
                                              : UserGenderData[data][g]
                                          }
                                          key={i}
                                          label={`${UserGenderData[data][g]}%`}
                                        />
                                      );
                                    })}
                                </ProgressBar>
                              </div>
                            </div>
                            {/* {console.log("data", data)} */}
                          </div>
                        );
                      })
                    ) : (
                      <Alert
                        variant="warning"
                        className="text-center alert-warning my-3"
                      >
                        {t("Data not available!")}
                      </Alert>
                    )}

                    <div className="row mx-0px w-100 mb-0 mt-4 mb-3 legendHolder">
                      {GenderTypes &&
                        GenderTypes.length > 0 &&
                        GenderTypes.map((g, i) => (
                          <div className="col-3">
                            <div
                              className={`mb-2 legendbox bg-chart${i}`}
                            ></div>
                            <p className="mb-0 text-center fs-12px">{t(g)}</p>
                          </div>
                        ))}
                    </div>
                  </div>
                </div>
              </div>
              <div className="col-6 justify-flex-start twoDivContainer">
                <div className="w-100 mb-15px">
                  <p className=" text-center statsnumberred">
                    {t("ELIGIBLE FOR TPT IDENTIFIED (CUMULATIVE)")}
                  </p>
                  <div className="greydivbg p-20px">
                    <div className="row mx-0px">
                      <div className="col p-0">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/mancough.png")}
                            alt="gallary"
                            className="w-80px"
                          />
                        </p>
                        <p className="mb-0 text-center clmnumber redcolortext">
                          {TotalTPT.TBPatients == null
                            ? 0
                            : TotalTPT.TBPatients}
                        </p>
                        <p className="mb-0 text-center">
                          {t("Active TB patient engaged")}
                        </p>
                      </div>
                      <div className="col headervertcenter p-0">
                        <i className="fas fa-angle-right arrowrightbig"></i>
                      </div>
                      <div className="col p-0">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/family.png")}
                            alt="gallary"
                            className="w-80px"
                          />
                        </p>
                        <p className="mb-0 text-center clmnumber redcolortext">
                          {TotalTPT.HouseHoldContacts == null
                            ? 0
                            : TotalTPT.HouseHoldContacts}
                        </p>
                        <p className="mb-0 text-center">
                          {t("Household contacts")}
                        </p>
                      </div>
                      <div className="col headervertcenter p-0">
                        <i className="fas fa-angle-right arrowrightbig"></i>
                      </div>
                      <div className="col p-0">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/childbaloon.png")}
                            alt="gallary"
                            className="w-80px"
                          />
                        </p>
                        <p className="mb-0 text-center clmnumber redcolortext">
                          {TotalTPT.ChildCount == null
                            ? 0
                            : TotalTPT.ChildCount}
                        </p>
                        <p className="mb-0 text-center">{t("Child 0-5")}</p>
                      </div>
                      <div className="col headervertcenter p-0">
                        <i className="fas fa-angle-right arrowrightbig"></i>
                      </div>
                      <div className="col p-0">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/scope.png")}
                            alt="gallary"
                            className="w-80px"
                          />
                        </p>
                        <p className="mb-0 text-center clmnumber redcolortext">
                          {TotalTPT.NotScreened == null
                            ? 0
                            : TotalTPT.NotScreened}
                        </p>
                        <p className="mb-0 text-center">{t("Not screened")}</p>
                      </div>
                    </div>
                  </div>
                </div>

                <div className="w-100">
                  <p className=" text-center statsnumberred">
                    {t("ELIGIBLE FOR TPT IDENTIFIED")}
                    {t(" ")}
                    {showEndDate === "Invalid date"
                      ? moment(Date()).format("MMMM YYYY")
                      : t(showEndDate)}
                  </p>
                  <div className="greydivbg p-20px">
                    <div className="row mx-0px">
                      <div className="col p-0">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/mancough.png")}
                            alt="gallary"
                            className="w-80px"
                          />
                        </p>
                        <p className="mb-0 text-center clmnumber redcolortext">
                          {MonthlyTPT.TBPatients == null
                            ? 0
                            : MonthlyTPT.TBPatients}
                        </p>
                        <p className="mb-0 text-center">
                          {t("Active TB patient engaged")}
                        </p>
                      </div>
                      <div className="col headervertcenter p-0">
                        <i className="fas fa-angle-right arrowrightbig"></i>
                      </div>
                      <div className="col p-0">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/family.png")}
                            alt="gallary"
                            className="w-80px"
                          />
                        </p>
                        <p className="mb-0 text-center clmnumber redcolortext">
                          {MonthlyTPT.HouseHoldContacts == null
                            ? 0
                            : MonthlyTPT.HouseHoldContacts}
                        </p>
                        <p className="mb-0 text-center">
                          {t("Household contacts")}
                        </p>
                      </div>
                      <div className="col headervertcenter p-0">
                        <i className="fas fa-angle-right arrowrightbig"></i>
                      </div>
                      <div className="col p-0">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/childbaloon.png")}
                            alt="gallary"
                            className="w-80px"
                          />
                        </p>
                        <p className="mb-0 text-center clmnumber redcolortext">
                          {MonthlyTPT.ChildCount == null
                            ? 0
                            : MonthlyTPT.ChildCount}
                        </p>
                        <p className="mb-0 text-center">{t("Child 0-5")} </p>
                      </div>
                      <div className="col headervertcenter p-0">
                        <i className="fas fa-angle-right arrowrightbig"></i>
                      </div>
                      <div className="col p-0">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/scope.png")}
                            alt="gallary"
                            className="w-80px"
                          />
                        </p>
                        <p className="mb-0 text-center clmnumber redcolortext">
                          {MonthlyTPT.NotScreened == null
                            ? 0
                            : MonthlyTPT.NotScreened}
                        </p>
                        <p className="mb-0 text-center">{t("Not screened")}</p>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div className="nationalpdfmaindiv" id="pdfSection6">
            <div className="row bgwhiteopaque mx-0px px40py20">
              {/* div for map */}
              {/* <div className="col-12">
                <div className="w-100 greenpathwaydiv">
                  <p className=" text-center statsnumberred">
                    CLM ACROSS CONTINUUM OF CARE
                  </p>
                </div>
              </div> */}
              <div className="col-12 mapContainer">
                <div className="col-12 headervertcenter mapheader">
                  <p className="text-center statsnumberred">
                    {t("GEOGRAPHICAL DISTRIBUTION OF CHALLENGES")}
                  </p>
                </div>
                <Card
                  className="text-white border-0 text-center bg-darkblue mb-0 mapBody"
                  style={{ zIndex: 1 }}
                >
                  <CardBody className="pb-0 p-2 bx">
                    <div className="font-weight-bold text-uppercase text-warning text-truncate">
                      {/* <Dashboardmap
                          serviceOptions={serviceoptions}
                        /> */}
                      {/* <MapContainer
                        center={getDefaultValue()}
                        zoom={mapDefaultZoom}
                        minZoom={parseInt(mapDefaultZoom) - 5}
                        maxZoom={parseInt(mapDefaultZoom) + 5}
                        scrollWheelZoom={false}
                        style={{
                          height: "350px",
                          background: "rgba(0, 0, 0, 0.0)",
                          zIndex: "10",
                        }}
                      >
                        <TileLayer url="https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png" />

                        <FullscreenControl position="topleft" />

                      </MapContainer> */}
                      <Programdashboardclone
                        level={selectedProvince.value !== "Select" ? 1 : 0}
                        iscode={isoCode}
                        countryAlias={datacountryaliasname}
                        provinceAlias={
                          selectedProvince.value !== "Select"
                            ? selectedProvince.obj.provincealiasname
                            : ""
                        }
                      />
                    </div>
                  </CardBody>
                </Card>
              </div>
              <div className="col-12 p-0 headervertcenter">
                <Row className="col-12 p-0">
                  <div className="col-6 headervertcenter distReport">
                    <p className="text-center statsnumberred">
                      {t("TOP 5 DISTRICTS REPORTING CHALLENGES")}
                      <div className="alltoplocationselectionbtnholder">
                        <Button
                          variant="primary"
                          // size="sm"
                          className="mx-2 p-1"
                          onClick={(e) => {
                            // setToggleGender(true)
                            districtReportChallengedata(
                              districtReportChallengeMasterData,
                              true
                            );
                            // setisTrend(true);
                          }}
                        >
                          {t("All")}
                        </Button>
                        /
                        <Button
                          variant="primary"
                          // size="sm"
                          className="mx-2 p-1"
                          onClick={(e) => {
                            // setToggleGender(false)
                            districtReportChallengedata(
                              districtReportChallengeMasterData,
                              false
                            );
                            // setisTrend(true);
                          }}
                        >
                          {t("Top 5")}
                        </Button>
                      </div>
                    </p>

                    <div className="greydivbg">
                      <div className="row mx-0px ">
                        <div className="col-3 headervertcenter">
                          <p className="redtitle">{t("DISTRICTS")}</p>
                        </div>
                        <div className="col-9 headervertcenter">
                          <p className="redtitle">{t("TOP 3 CHALLENGES")} </p>
                        </div>
                      </div>

                      {/* here we need to call new function */}
                      {/* {console.log("districtReportChallenge",districtReportChallenge)} */}

                      {districtReportChallenge &&
                      districtReportChallenge.length > 0 ? (
                        districtReportChallenge.map((ele) => {
                          return (
                            <>
                              <div className="row mx-0px ">
                                <div className="col-3 headervertcenter">
                                  <p className="mb-0 redpercentdiv">
                                    {ele.overAllPercentage}%
                                  </p>
                                  <p className="mb-0 w-100 darkgreytitlediv">
                                    {t(ele.distNames)}
                                  </p>
                                </div>
                                {Object.keys(ele.distValues).map((item) => {
                                  let num = Math.round(
                                    (ele.distValues[item] /
                                      ele.totalValuesofdist) *
                                      100
                                  );
                                  return (
                                    <>
                                      <div className="col-3">
                                        <div className="natchartholder circlechart">
                                          <ChartComponent
                                            options={chartAge(num)}
                                            className=""
                                            showBtns={false}
                                            hideDropdown={true}
                                          />
                                        </div>
                                        <p className="mb-0 w-100 text-center">
                                          {t(item)}
                                        </p>
                                      </div>
                                    </>
                                  );
                                })}
                              </div>
                            </>
                          );
                        })
                      ) : (
                        <div className="dataWarning col-12">
                          <Alert
                            variant="warning"
                            className="text-center alert-warning my-3"
                          >
                            {t("Data not available!")}
                          </Alert>
                        </div>
                      )}
                    </div>
                  </div>
                  <div className="col-6 headervertcenter facilityReport">
                    <p className="text-center statsnumberred">
                      {t("TOP 5 FACILITIES REPORTING CHALLENGES")}
                      <div className="alltoplocationselectionbtnholder">
                        <Button
                          variant="primary"
                          // size="sm"
                          className="mx-2 p-1"
                          onClick={(e) => {
                            // setToggleGender(true)
                            facilityReportChallengedata(
                              facilityReportChallengeMasterData,
                              true
                            );
                            // setisTrend(true);
                          }}
                        >
                          {t("All")}
                        </Button>
                        /
                        <Button
                          variant="primary"
                          // size="sm"
                          className="mx-2 p-1"
                          onClick={(e) => {
                            // setToggleGender(false)
                            facilityReportChallengedata(
                              facilityReportChallengeMasterData,
                              false
                            );
                            // setisTrend(true);
                          }}
                        >
                          {t("Top 5")}
                        </Button>
                      </div>
                    </p>

                    <div className="greydivbg">
                      <div className="row mx-0px ">
                        <div className="col-3 headervertcenter">
                          <p className="redtitle">{t("FACILITY")}</p>
                        </div>
                        <div className="col-9 headervertcenter">
                          <p className="redtitle">{t("TOP 3 CHALLENGES")}</p>
                        </div>
                      </div>

                      {/* here we need to call new function */}

                      {facilityReportChallenge &&
                      facilityReportChallenge.length > 0 ? (
                        facilityReportChallenge.map((ele) => {
                          return (
                            <>
                              <div className="row mx-0px ">
                                <div className="col-3 headervertcenter">
                                  <p className="mb-0 redpercentdiv">
                                    {ele.overAllPercentage}%
                                  </p>
                                  <p className="mb-0 w-100 darkgreytitlediv">
                                    {t(ele.distNames)}
                                  </p>
                                </div>
                                {Object.keys(ele.distValues).map((item) => {
                                  let num = Math.round(
                                    (ele.distValues[item] /
                                      ele.totalValuesofdist) *
                                      100
                                  );
                                  return (
                                    <>
                                      <div className="col-3">
                                        <div className="natchartholder circlechart">
                                          <ChartComponent
                                            options={chartAge(num)}
                                            className=""
                                            showBtns={false}
                                            hideDropdown={true}
                                          />
                                        </div>
                                        <p className="mb-0 w-100 text-center">
                                          {t(item)}
                                        </p>
                                      </div>
                                    </>
                                  );
                                })}
                              </div>
                            </>
                          );
                        })
                      ) : (
                        <div className="dataWarning col-12">
                          <Alert
                            variant="warning"
                            className="text-center alert-warning my-3"
                          >
                            {t("Data not available!")}
                          </Alert>
                        </div>
                      )}
                    </div>
                  </div>
                </Row>
              </div>
            </div>
          </div>

          <div
            className="row nationalpdfmaindiv mx-0px px40py20"
            id="pdfSection7"
          >
            <div className="col-6">
              <div className="w-100 greenpathwaydiv">
                <p className=" text-center statsnumberred">
                  {t("CLM ACROSS CONTINUUM OF CARE")}
                </p>
                {TreeArr.length > 0 &&
                  TreeArr.map((t) => {
                    return (
                      <Tree
                        data={t}
                        rootNodeClassName="node__root1"
                        branchNodeClassName="node__branch"
                        leafNodeClassName="node__leaf"
                        initialDepth={1}
                        shouldCollapseNeighborNodes={false}
                        depthFactor={250}
                        zoomable={false}
                        draggable={false}
                        // onNodeClick={(n,e)=>reRenderNode(n,e)}
                      />
                    );
                  })}
              </div>
            </div>

            <div className="col-6 ">
              <div className="w-100 mb-10px">
                <p className=" text-center statsnumberred">
                  {t("TOP 3 DISTRICTS CONTRIBUTING TO EACH CHALLENGES")}
                </p>
                <div className="greydivbg">
                  {/* <div className="row mx-0px ">
                    <div className="col-3 headervertcenter">
          <p className="redtitle">DISTRICTS</p>
        </div>
        <div className="col-9 headervertcenter">
          <p className="redtitle">TOP 3 CHALLENGES</p>
        </div>
                  </div> */}
                  {SocialTree.length > 0 &&
                    SocialTree.map((indicators) => {
                      return (
                        <div className="row mx-0px indicdiv">
                          {/* <div className="col-3 headervertcenter">
        <p className="mb-0 redpercentdiv">
       15%
        </p>
        <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 1</p>
        </div> */}
                          {Object.keys(indicators).length > 0 &&
                            Object.keys(indicators).map((ind) => {
                              return (
                                <>
                                  {indicators[ind].length > 0 &&
                                    indicators[ind].map((dist) => {
                                      return (
                                        <>
                                          {Object.values(dist)[0].length > 0 &&
                                            Object.values(dist)[0].map((d) => {
                                              return (
                                                <div className="col-4 districtgraph">
                                                  <div className="natchartholder circlechart">
                                                    <ChartComponent
                                                      options={chartAge(d.size)}
                                                      className=""
                                                      showBtns={false}
                                                      hideDropdown={true}
                                                    />
                                                  </div>
                                                  <p className="mb-0 w-100 text-center">
                                                    {t(d.name)}
                                                  </p>
                                                </div>
                                              );
                                            })}
                                        </>
                                      );
                                    })}
                                </>
                              );
                            })}
                          {/* <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Stigma</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Screening contacts</p>
        </div> */}
                        </div>
                      );
                    })}

                  {/* <div className="row mx-0px ">
        <div className="col-3 headervertcenter">
        <p className="mb-0 redpercentdiv">
       13%
        </p>
        <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 2</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Drug stock out</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Stigma</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Screening contacts</p>
        </div>
        </div>
        <div className="row mx-0px ">
        <div className="col-3 headervertcenter">
        <p className="mb-0 redpercentdiv">
       12%
        </p>
        <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 3</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Drug stock out</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Stigma</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Screening contacts</p>
        </div>
        </div>
        <div className="row mx-0px ">
        <div className="col-3 headervertcenter">
        <p className="mb-0 redpercentdiv">
       11%
        </p>
        <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 4</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Drug stock out</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Stigma</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Screening contacts</p>
        </div>
        </div>
        <div className="row mx-0px ">
        <div className="col-3 headervertcenter">
        <p className="mb-0 redpercentdiv">
       9%
        </p>
        <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 5</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Drug stock out</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Stigma</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Screening contacts</p>
        </div>
        </div> */}
                </div>
              </div>
            </div>
          </div>

          <div className="row bgwhiteopaque mx-0px footerholder">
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
                        Log-in to:{" "}
                        <span
                          className={
                            Object.keys(graphData).length > 0 &&
                            graphData.communityDetails.DashboardURL != null
                              ? "text-underline"
                              : ""
                          }
                        >
                          {Object.keys(graphData).length > 0 &&
                          graphData.communityDetails.DashboardURL != null
                            ? graphData.communityDetails.DashboardURL
                            : "NA"}
                        </span>
                      </p>

                      <p className="mb-0 text-left color-white">
                        Contact:{" "}
                        <span
                          className={
                            Object.keys(graphData).length > 0 &&
                            graphData.communityDetails.Mail != null
                              ? "text-underline"
                              : ""
                          }
                        >
                          {Object.keys(graphData).length > 0 &&
                          graphData.communityDetails.Mail != null
                            ? graphData.communityDetails.Mail
                            : "NA"}
                        </span>
                      </p>

                      <p className="mb-0 text-left color-white">
                        Or WhatsApp:{" "}
                        {Object.keys(graphData).length > 0 &&
                        graphData.communityDetails.ContactNumber != null
                          ? graphData.communityDetails.ContactNumber
                          : "NA"}
                      </p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </>
      ) : graphData &&
        Object.keys(graphData).length == 0 &&
        fromDate != "" &&
        toDate == "" ? (
        <Alert variant="info" className="text-center alert-info my-3">
          {t("Please select end date!")}
        </Alert>
      ) : (
        <Alert variant="warning" className="text-center alert-warning my-3">
          {Object.keys(graphData).length == 0
            ? t("Loading...")
            : t("Data not available!")}
        </Alert>
      )}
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
export default connect(mapStateToProps, null)(DownloadOverviewPageSecond);
