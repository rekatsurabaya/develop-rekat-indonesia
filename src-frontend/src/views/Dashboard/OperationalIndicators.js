import React, { useState, useEffect } from "react";
import { useTranslation } from "react-i18next";
import { connect } from "react-redux";
import { Row, Col, Form } from "react-bootstrap";
import {
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
} from "reactstrap";
import {
  lineConfig,
  columnConfig,
  pieConf,
  bubbleConfig,
  heatConfig,
} from "../../components/highcharts/chartconfig";
import ChartComponent from "../../components/highcharts/ChartComponent";
import HeatMapComponent from "../../components/highcharts/HeatMapComponent";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
import { logError } from "../../helper/auth";
//import DatePicker from "react-datepicker";
//import "react-datepicker/dist/react-datepicker.css";

const getWindowDimensions = () => {
  const { innerWidth: width, innerHeight: height } = window;
  return {
    width,
    height,
  };
};

const OperationalIndicators = ({ UUID, languageId }) => {
  const [loading, setLoading] = useState(false);
  const [markerData, setMarkerData] = useState([]);
  const [avgPostPerActiveUserChartObj, setAvgPostPerActiveUserChartObj] =
    useState([]);
  const [mapData, setMapdata] = useState([]);
  const [serviceData, setServiceData] = useState([]);
  const [channelwiseregistrationData, setchannelwiseregistrationData] =
    useState([]);
  const [yearList, setyearList] = useState([]);
  const [isLangDropdownOpen, setIsLangDropdownOpen] = useState(false);
  const [changeYear, setchangeYear] = useState();
  const [chartType, setchartType] = useState("Column");
  const [bubbleChart, setbubbleChart] = useState([]);
  const [heatChart, setheatChart] = useState([]);
  const [startDate, setStartDate] = useState(new Date("2021-08-09"));
  const [windowDimensions, setWindowDimensions] = useState(
    getWindowDimensions()
  );
  const [t] = useTranslation();

  useEffect(() => {
    var date = new Date(startDate),
      m = date.getMonth() + 1,
      d = date.getDate(),
      ed = date.getDate() + 7,
      startdate =
        date.getFullYear() +
        "-" +
        (m < 10 ? "0" + m : m) +
        "-" +
        (d < 10 ? "0" + d : d),
      enddate =
        date.getFullYear() +
        "-" +
        (m < 10 ? "0" + m : m) +
        "-" +
        (ed < 10 ? "0" + ed : ed);
    let oConfigHeatMap = {
      communityId: UUID,
      endDate: enddate,
      startDate: startdate,
    };

    let oHeatmap = API.post(URL.getWeeklyDashboardChartData, oConfigHeatMap);

    Promise.all([oHeatmap])
      .then(([heatmapdata]) => {
        let heatmapValue =
          heatmapdata.data.data.weeklyData != null
            ? heatmapdata.data.data.weeklyData
            : [];
        setheatChart(heatmapValue);
      })
      .catch((e) => {
        console.log(e);
        // showAlert();
        // setLoading(false);
      });
  }, [startDate]);

  useEffect(() => {
    setLoading(true);
    let oConfigFilter = {
        communityId: UUID,
      },
      oConfigHeatMap = {
        communityId: UUID,
        /*,
                endDate: "2021-08-16",
                startDate: "2021-08-09"*/
      },
      oConfig = API.post(URL.getDashboardChartsData, oConfigFilter),
      oBubble = API.post(URL.getBubbleDashboardChartsData, {}),
      oHeatmap = API.post(URL.getWeeklyDashboardChartData, oConfigHeatMap);

    Promise.all([oConfig, oBubble, oHeatmap])
      .then(([config, bubbledata, heatmapdata]) => {
        let aData = config.data.data || [];
        let yearData = [];
        let bubbleValue =
          bubbledata.data.data.categoryWiseResponseData != null
            ? bubbledata.data.data.categoryWiseResponseData
            : [];
        setbubbleChart(bubbleValue);
        let heatmapValue =
          heatmapdata.data.data.weeklyData != null
            ? heatmapdata.data.data.weeklyData
            : [];
        setheatChart(heatmapValue);
        Object.keys(aData[0]).map((i, v) => {
          if (i != "socialChannels") {
            Object.keys(aData[0][i]).map((data, index) => {
              var obj = {};
              obj.label = data;
              obj.value = data;
              yearData.push(obj);
            });
          }
        });
        let yearDatalist = Object.values(
          yearData.reduce(
            (acc, cur) => Object.assign(acc, { [cur.label]: cur }),
            {}
          )
        );
        setchangeYear(yearDatalist[yearDatalist.length - 1]);
        setyearList(
          Object.values(
            yearData.reduce(
              (acc, cur) => Object.assign(acc, { [cur.label]: cur }),
              {}
            )
          )
        );
        setServiceData(aData);
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        //showAlert();
        setLoading(false);
      });
    computeChatData(UUID);
  }, [UUID]);

  const computeServiceSummary = () => {
    let config = {
      chart: {
        type: "column",
      },
      title: {
        text: "Channel Summary",
        useHTML: true,
        style: {
          color: "#ffc107",
          fill: "#ffc107",
          fontize: "18px",
        },
      },
      xAxis: {
        categories: ["Whats App", "IVR", "USSD", "Mobile App"],
        crosshair: true,
      },
      tooltip: {
        headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
        pointFormat:
          '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
          '<td style="padding:0"><b>{point.y}</b></td></tr>',
        footerFormat: "</table>",
        shared: true,
        useHTML: true,
      },
      plotOptions: {
        column: {
          pointPadding: 0.2,
          borderWidth: 0,
          dataLabels: {
            enabled: false,
          },
        },
      },
      series: [
        {
          name: "Registered",
          data: [300, 100, 180, 220],
        },
        {
          name: "Surveys Taken",
          data: [260, 45, 100, 140],
        },
      ],
    };
    return config;
  };

  const computeServiceApplicantCount = () => {
    let config = {
      chart: {
        type: "column",
      },
      title: {
        text: "Sustainable Channel",
        useHTML: true,
        style: {
          color: "#ffc107",
          fill: "#ffc107",
          fontize: "18px",
        },
      },
      xAxis: {
        categories: ["Whats App", "IVR", "USSD", "Mobile App"],
        crosshair: true,
      },
      tooltip: {
        headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
        pointFormat:
          '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
          '<td style="padding:0"><b>{point.y}</b></td></tr>',
        footerFormat: "</table>",
        shared: true,
        useHTML: true,
      },
      plotOptions: {
        column: {
          pointPadding: 0.2,
          borderWidth: 0,
          dataLabels: {
            enabled: false,
          },
        },
      },
      series: [
        {
          name: "Responded",
          data: [220, 60, 40, 100],
        },
        {
          name: "Completed",
          data: [180, 40, 30, 65],
        },
      ],
    };

    return config;
  };

  const computeChannelPie = (p_data, p_text, p_height) => {
    if (p_data) {
      let oData = {},
        nTotal = 0,
        aLables = [],
        aPie = [];
      for (let i in p_data) {
        nTotal += p_data[i];
        oData[i] = p_data[i];
        aLables.push(i);
      }
      for (let y in aLables) {
        let nCount = parseInt(oData[aLables[y]]),
          nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
        aPie.push({
          name: aLables[y],
          count: nCount,
          y: nCount,
          percent: nPer,
        });
      }

      let oChartConf = pieConf(aPie, t(p_text), false, p_height);
      return oChartConf;
    }
    return null;
  };

  const computeChatData = () => {
    let xaxis = [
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
    ]; //Object.keys(datePostObj);

    let seriesData = [
      {
        name: "New Users",
        data: [10, 8, 12, 5, 10, 15, 7, 0, 0, 0, 0, 0],
      },
      {
        name: "Existing Users",
        data: [6, 3, 7, 3, 6, 5, 4, 0, 0, 0, 0, 0],
      },
    ];

    let oChartConf = lineConfig(seriesData, xaxis, t("User Engagement"));
    setAvgPostPerActiveUserChartObj(oChartConf);
  };

  const getHeatMapData1 = () => {
    let oData = {
      chart: {
        type: "heatmap",
        marginTop: 40,
        marginBottom: 80,
        plotBorderWidth: 1,
      },

      title: {
        text: "Usage Pattern",
        useHTML: true,
        style: {
          color: "#ffc107",
          fill: "#ffc107",
          fontize: "18px",
        },
      },

      xAxis: {
        categories: [
          "8-9 am",
          "9-10 am",
          "10-11 am",
          "11-12 pm",
          "12-1 pm",
          "1-2 pm",
          "2-3 pm",
          "3-4 pm",
          "4-5 pm",
          "5-6 pm",
        ],
      },

      yAxis: {
        categories: ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"],
        title: null,
        reversed: true,
      },

      accessibility: {
        point: {
          descriptionFormatter: function (point) {
            var yName = getPointCategoryName(point, "y");
            return yName;
          },
        },
      },

      colorAxis: {
        min: 0,
        minColor: "#FFFFFF",
        maxColor: "#6f80ed",
      },

      legend: {
        align: "right",
        layout: "vertical",
        margin: 0,
        verticalAlign: "top",
        y: 25,
        symbolHeight: 280,
      },

      tooltip: {
        formatter: function () {
          return "<b>" + this.point.value + "</b> Surveys taken <br><b>";
        },
      },

      series: [
        {
          name: "Usage Pattern",
          borderWidth: 1,
          data: [
            [0, 0, 10],
            [0, 1, 19],
            [0, 2, 8],
            [0, 3, 24],
            [0, 4, 67],
            [1, 0, 92],
            [1, 1, 58],
            [1, 2, 78],
            [1, 3, 117],
            [1, 4, 48],
            [2, 0, 35],
            [2, 1, 15],
            [2, 2, 123],
            [2, 3, 64],
            [2, 4, 52],
            [3, 0, 72],
            [3, 1, 132],
            [3, 2, 114],
            [3, 3, 19],
            [3, 4, 16],
            [4, 0, 38],
            [4, 1, 5],
            [4, 2, 8],
            [4, 3, 117],
            [4, 4, 115],
            [5, 0, 88],
            [5, 1, 32],
            [5, 2, 12],
            [5, 3, 6],
            [5, 4, 120],
            [6, 0, 13],
            [6, 1, 44],
            [6, 2, 88],
            [6, 3, 98],
            [6, 4, 96],
            [7, 0, 31],
            [7, 1, 1],
            [7, 2, 82],
            [7, 3, 32],
            [7, 4, 30],
            [8, 0, 85],
            [8, 1, 97],
            [8, 2, 123],
            [8, 3, 64],
            [8, 4, 84],
            [9, 0, 47],
            [9, 1, 114],
            [9, 2, 31],
            [9, 3, 48],
            [9, 4, 91],
          ],
          dataLabels: {
            enabled: true,
            color: "#000000",
          },
        },
      ],

      responsive: {
        rules: [
          {
            condition: {
              maxWidth: 700,
            },
            chartOptions: {
              yAxis: {
                labels: {
                  formatter: function () {
                    return this.value;
                  },
                },
              },
            },
          },
        ],
      },
    };

    return oData;
  };

  const getHeatMapData = () => {
    var chartData = {
      categories: [],
      ycategories: [],
      series: [
        {
          name: "",
          data: [],
        },
      ],
    };
    if (
      heatChart.length != undefined ||
      heatChart.length != 0 ||
      Object.keys(heatChart).length != 0
    ) {
      Object.keys(heatChart).map((i, v) => {
        chartData.categories.push(i);

        Object.entries(heatChart[i]).map((j, k) => {
          chartData.ycategories.push(j[0]);
          // chartData.series[0].data.push([v,k,j[1]])
        });
      });
      const uniqueNames = Array.from(new Set(chartData.ycategories));

      uniqueNames.sort(function (a, b) {
        let m =
          a.split("-")[1].split(" ")[0] < 10
            ? "0" + a.split("-")[1].split(" ")[0]
            : a.split("-")[1].split(" ")[0];
        let d =
          b.split("-")[1].split(" ")[0] < 10
            ? "0" + b.split("-")[1].split(" ")[0]
            : b.split("-")[1].split(" ")[0];

        return (
          new Date(
            "1970/01/01 " + (m + ":00 " + a.split("-")[1].split(" ")[1])
          ) -
          new Date("1970/01/01 " + (d + ":00 " + b.split("-")[1].split(" ")[1]))
        );
      });
      let tempdata = [
        {
          name: "",
          borderWidth: 1,
          data: [],
          dataLabels: {
            enabled: true,
            color: "#000000",
          },
        },
      ];
      Object.keys(heatChart).map((i, v) => {
        Object.keys(heatChart[i]).map((a, b) => {
          Object.keys(uniqueNames).map((j, k) => {
            Object.keys(chartData.categories).map((m, o) => {
              if (i == chartData.categories[m]) {
                if (a == uniqueNames[j]) {
                  tempdata[0].data.push([k, o, heatChart[i][a]]);
                }
              }
            });
          });
        });
      });

      const sorter = {
        // "sunday": 0, // << if sunday is first day of week
        monday: 1,
        tuesday: 2,
        wednesday: 3,
        thursday: 4,
        friday: 5,
        saturday: 6,
        sunday: 7,
      };

      chartData.categories.sort(function sortByDay(a, b) {
        let day1 = a.toLowerCase();
        let day2 = b.toLowerCase();
        return sorter[day1] - sorter[day2];
      });
      let configData = heatConfig(
        "heatmap",
        tempdata,
        chartData.categories,
        uniqueNames,
        t("Representation of the usage of the App at different times"),
        "36"
      );
      return configData;
    }

    return null;
  };

  const getPointCategoryName = (point, dimension) => {
    var series = point.series,
      isY = dimension === "y",
      axis = series[isY ? "yAxis" : "xAxis"];
    return axis.categories[point[isY ? "y" : "x"]];
  };

  const computePieSummary = (data) => {
    if (serviceData.length) {
      let xaxis = Object.keys(serviceData[0].channelwiseregistration);
      let arraytemp = [];
      var chartData = {};

      Object.keys(serviceData[0].channelwiseregistration).map((i, v) => {
        if (!chartData[i]) {
          chartData[i] = {
            categories: [],
            series: {},
          };
        }
        Object.keys(serviceData[0].channelwiseregistration[i]).map((j, k) => {
          chartData[i].categories.push(j);
          serviceData[0].channelwiseregistration[i][j].map((a, b) => {
            let sKey = Object.keys(a)[0];
            if (!chartData[i].series[sKey]) {
              chartData[i].series[sKey] = [];
            } else {
              chartData[i].series[sKey].push(a[sKey]);
            }
          });
        });
      });
      var tempYear = data != undefined && data != "" ? data : changeYear.label;

      Object.keys(chartData[tempYear].series).map((i, v) => {
        var obj = {};
        obj.name = i;
        obj.data = chartData[tempYear].series[i];
        arraytemp.push(obj);
      });

      arraytemp.map((i, v) => {
        var a = i.data;
        var sum = a.reduce(function (a, b) {
          return a + b;
        }, 0);
        return (i.data = [sum]);
      });

      var temparray = [
        {
          name: "Brand",
          data: [],
        },
      ];

      for (var i in arraytemp) {
        var obj = {};
        obj.name = arraytemp[i].name;
        obj.y = arraytemp[i].data[0];
        temparray[0].data.push(obj);
      }

      let oChartConf1 = pieConf(
        temparray[0].data,
        t("Channel Wise Registration"),
        "",
        "56"
      );

      oChartConf1.plotOptions.pie.dataLabels.format =
        "<b>{point.name}</b>: {point.percentage:.1f} %";
      return oChartConf1;
    }
    return null;
  };

  const computeServicesSummary = (data) => {
    if (serviceData.length) {
      let xaxis = Object.keys(serviceData[0].channelwiseregistration);
      let arraytemp = [];
      var chartData = {};

      Object.keys(serviceData[0].channelwiseregistration).map((i, v) => {
        if (!chartData[i]) {
          chartData[i] = {
            categories: [],
            series: {},
          };
        }

        Object.keys(serviceData[0].channelwiseregistration[i]).map((j, k) => {
          chartData[i].categories.push(j);
          serviceData[0].channelwiseregistration[i][j].map((a, b) => {
            let sKey = Object.keys(a)[0];
            if (sKey != "cmdline") {
              // temparary condition
              if (!chartData[i].series[sKey]) {
                chartData[i].series[sKey] = [];
              }
            }
          });
        });

        Object.keys(serviceData[0].channelwiseregistration[i]).map((l, k) => {
          serviceData[0].channelwiseregistration[i][l].map((a, b) => {
            let sKey = Object.keys(a)[0];
            if (sKey != "cmdline") {
              // temparary condition
              chartData[i].series[sKey].push(a[sKey]);
            }
          });
        });
      });

      var tempYear = data != undefined && data != "" ? data : changeYear.label;

      Object.keys(chartData[tempYear].series).map((i, v) => {
        var obj = {};
        obj.name = i;
        obj.data = chartData[tempYear].series[i];
        arraytemp.push(obj);
      });

      let oChartConf = columnConfig(
        "column",
        arraytemp,
        chartData[tempYear].categories,
        t("Channel Wise Registration")
      );
      oChartConf.tooltip.enabled = true;
      oChartConf.plotOptions.column.dataLabels.enabled = false;
      oChartConf.legend.enabled = true;
      oChartConf.plotOptions.column.stacking = "percent";
      oChartConf.tooltip = {
        formatter() {
          // Use a normal fn, not a fat arrow fn
          return this.points.reduce(function (s, point) {
            return (
              s +
              "<br/>" +
              point.series.name +
              ": " +
              point.y +
              " (" +
              parseInt(point.percentage) +
              "%)"
            );
          }, "<b>" + this.x + "</b>");
        },
        shared: true,
      };
      return oChartConf;
    }
    return null;
  };

  const computeRegistration = (data) => {
    if (serviceData.length) {
      let xaxis = Object.keys(serviceData[0].registrationvsregistration);
      let arraytemp = [];
      var chartData = {};

      Object.keys(serviceData[0].registrationvsregistration).map((i, v) => {
        if (!chartData[i]) {
          chartData[i] = {
            categories: [],
            series: {},
          };
        }

        Object.keys(serviceData[0].registrationvsregistration[i]).map(
          (j, k) => {
            chartData[i].categories.push(j);
            serviceData[0].registrationvsregistration[i][j].map((a, b) => {
              Object.keys(a).map((h, l) => {
                if (!chartData[i].series[h]) {
                  chartData[i].series[h] = [];
                }
              });
            });
          }
        );

        Object.keys(serviceData[0].registrationvsregistration[i]).map(
          (l, k) => {
            serviceData[0].registrationvsregistration[i][l].map((a, b) => {
              Object.keys(a).map((h, m) => {
                chartData[i].series[h].push(a[h]);
              });
            });
          }
        );
      });

      var tempYear = data != undefined && data != "" ? data : changeYear.label;
      let colors = ["#2f7ed8", "#db722c"];
      Object.keys(chartData[tempYear].series).map((i, v) => {
        var obj = {};
        if (i == "registrationCount") {
          obj.name = "Registration";
        } else if (i == "reportedCount") {
          obj.name = "Issue Reported";
        } else {
          obj.name = i;
        }

        obj.color = colors[v];
        obj.data = chartData[tempYear].series[i];
        arraytemp.push(obj);
      });

      let oChartConf2 = columnConfig(
        "column",
        arraytemp,
        chartData[tempYear].categories,
        t("Registration Vs Issue Reported")
      );
      oChartConf2.tooltip.enabled = true;
      oChartConf2.plotOptions.column.dataLabels.enabled = false;
      oChartConf2.legend.enabled = true;
      return oChartConf2;
    }
    return null;
  };

  const computeBubbleChart = () => {
    if (bubbleChart) {
      let bubbleTempArray = [];
      let arraytemp = [];
      let findmedian = [];
      let arrayName = [{ name: "", data: [] }];
      let colors = [
        "#4572A7",
        "#AA4643",
        "#89A54E",
        "#80699B",
        "#3D96AE",
        "#DB843D",
        "#92A8CD",
        "#A47D7C",
        "#B5CA92",
        "#2f7ed8",
        "#0d233a",
        "#8bbc21",
        "#910000",
        "#1aadce",
        "#492970",
        "#f28f43",
        "#77a1e5",
        "#c42525",
        "#a6c96a",
      ];
      let nameOmit = [
        "Because",
        "There",
        "Needs",
        "Cannot",
        "Enough",
        "Hi",
        "Hello",
        "Don't",
        "Please",
        "Thanks",
        "Thank you",
        "Okay",
        "How",
        "Bye",
        "Lol",
        "Where",
        "Why",
        "Is",
        "Are",
        "Many",
        "Only",
        "Yes",
        "No",
        "What",
        "Still",
        "Want",
        "Fine",
        "Ago",
        "Me",
        "Too",
      ];
      let i = 0;
      var obj = {};
      Object.keys(bubbleChart).map((j, k) => {
        Object.keys(bubbleChart[j]).map((i, v) => {
          let sKey = i.toUpperCase();

          if (!obj[sKey]) {
            obj[sKey] = [bubbleChart[j][i]];
          } else {
            obj[sKey].push(bubbleChart[j][i]);
          }
        });
      });

      bubbleTempArray.push(obj);

      Object.keys(bubbleTempArray[0]).map((i, v) => {
        var obj = {};
        obj.name = i;
        obj.data = bubbleTempArray[0][i];
        arraytemp.push(obj);
      });

      nameOmit.map((j, k) => {
        arraytemp.filter((i, v) => {
          if (i.name == j.toUpperCase()) {
            arraytemp.splice(v, 1);
          }
        });
      });

      arraytemp.map((i, v) => {
        var obj = {};

        var a = i.data;
        var sum = a.reduce(function (a, b) {
          return a + b;
        }, 0);

        obj.name = i.name;
        obj.value = sum;
        findmedian.push(sum);
        obj.color = {
          linearGradient: { x1: 1, x2: 0, y1: 0, y2: 1 },
          stops: [
            [0, "#003399"],
            [1, "#3366AA"],
          ],
        };
        arrayName[0].data.push(obj);
        return (i.y = sum);
        // }
      });

      const chunkSize = 5;
      const arr = findmedian.sort(function (a, b) {
        return a - b;
      });
      const groups = arr
        .map((e, i) => {
          return i % chunkSize === 0 ? arr.slice(i, i + chunkSize) : null;
        })
        .filter((e) => {
          return e;
        });

      arrayName[0].data.map((i, v) => {
        if (
          i.value >= groups[0][0] &&
          i.value <= groups[0][groups[0].length - 1]
        ) {
          i.color = {
            linearGradient: { x1: 1, x2: 0, y1: 0, y2: 1 },
            stops: [
              [0, "red"],
              [1, "#3366AA"],
            ],
          };
        } else if (
          i.value >= groups[1][0] &&
          i.value <= groups[1][groups[1].length - 1]
        ) {
          i.color = {
            linearGradient: { x1: 1, x2: 0, y1: 0, y2: 1 },
            stops: [
              [0, "white"],
              [1, "#3366AA"],
            ],
          };
        } else if (
          i.value >= groups[2][0] &&
          i.value <= groups[2][groups[2].length - 1]
        ) {
          i.color = {
            linearGradient: { x1: 1, x2: 0, y1: 0, y2: 1 },
            stops: [
              [0, "green"],
              [1, "#3366AA"],
            ],
          };
        } else {
          i.color = {
            linearGradient: { x1: 1, x2: 0, y1: 0, y2: 1 },
            stops: [
              [0, "yellow"],
              [1, "#3366AA"],
            ],
          };
        }
      });
      //if(groups[0][0] > )
      let bubbleConf = bubbleConfig(
        "packedbubble",
        arrayName[0],
        t("Most Used Keywords"),
        "64"
      );
      // bubbleConf.legend.enabled = true;
      return bubbleConf;
    }
    return null;
  };

  const computeBubbleChartReg = () => {
    try {
      delete bubbleChart.rest; // temporary fix for not showing rest
    } catch {
      const errorObj = {
        component: "OperationalIndicators",
        method: "computeBubbleChartReg",
      };
      logError(errorObj);
    }
    if (bubbleChart) {
      let xaxis = Object.keys(bubbleChart);
      let arraytemp = [];
      var chartData = {};

      let colors = [
        "#4572A7",
        "#AA4643",
        "#89A54E",
        "#80699B",
        "#3D96AE",
        "#DB843D",
        "#92A8CD",
        "#A47D7C",
        "#B5CA92",
        "#2f7ed8",
        "#0d233a",
        "#8bbc21",
        "#910000",
        "#1aadce",
        "#492970",
        "#f28f43",
        "#77a1e5",
        "#c42525",
        "#a6c96a",
      ];

      Object.keys(bubbleChart).map((i, v) => {
        if (!chartData[i]) {
          chartData[i] = {};
        }
        Object.keys(bubbleChart[i]).map((j, k) => {
          let sKey = i;
          if (!chartData[i][sKey]) {
            chartData[i][sKey] = [bubbleChart[i][j]];
          } else {
            chartData[i][sKey].push(bubbleChart[i][j]);
          }
        });
      });

      Object.keys(chartData).map((i, v) => {
        var obj = {};
        obj.name = i;

        obj.data = chartData[i][i];
        arraytemp.push(obj);
      });
      let sumvalue = [{ name: "", data: [] }];
      arraytemp.map((i, v) => {
        var a = i.data;
        if (a != undefined) {
          var sum = a.reduce(function (a, b) {
            return a + b;
          }, 0);
          var obj = {};
          obj.name = i.name;
          obj.y = sum;
          obj.color = colors[v];
          sumvalue[0].data.push(obj);
          return (i.data = [sum]);
        }
      });

      let oChartConf = columnConfig(
        "column",
        sumvalue,
        ["WebApp", "Facebook", "Telegram"],
        t("Channel Wise Most Used Keywords"),
        "",
        "64"
      );

      oChartConf.plotOptions.column.dataLabels.enabled = false;
      return oChartConf;
    }
    return null;
  };

  const languageToggle = () => {
    setIsLangDropdownOpen((prev) => !prev);
  };

  const handleLanguageChange = (p_val) => {
    setchangeYear(p_val);
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid my-4 servicesdiv">
        {serviceData.length != 0 && (
          <Dropdown
            isOpen={isLangDropdownOpen}
            toggle={languageToggle}
            className="mt-3 mb-4 text-right mr-4"
          >
            <DropdownToggle caret outline color="light">
              {changeYear && changeYear.length != 0
                ? changeYear.label
                : "Select Year"}
            </DropdownToggle>
            <DropdownMenu>
              {yearList.map((ele, ind) => (
                <DropdownItem
                  key={ind}
                  onClick={(e) => handleLanguageChange(ele)}
                >
                  {ele.value}
                </DropdownItem>
              ))}
            </DropdownMenu>
          </Dropdown>
        )}
        <Row>
          {/* <Col sm="12" md="6">
                        <ChartComponent
                            options={avgPostPerActiveUserChartObj}
                            className="h-300 overflow-auto"
                        />
                    </Col>
                    <Col sm="12" md="6">
                        <ChartComponent
                            options={computeChannelPie({ 'New Users': 66, 'Existing Users': 34 }, 'User Acquisition', 60)}
                            className={`overflow-auto  h-300`}
                        />
                    </Col>
                    <Col sm="12" md="6">
                        <ChartComponent
                            options={computeServiceSummary()}
                            className="h-400 overflow-auto"
                        />
                    </Col>
                    <Col sm="12" md="6">
                        <ChartComponent
                            options={computeServiceApplicantCount()}
                            className="h-400 overflow-auto"
                        />
                    </Col>*/}
          <Col sm="12" md="6">
            <div className="chartRadio">
              {serviceData.length != 0 && (
                <Form.Check type="radio" id={`radio`} custom>
                  <Form.Check.Input
                    type="radio"
                    name="checkbased"
                    checked={chartType == "Column"}
                    onChange={(e) => setchartType("Column")}
                  />
                  <Form.Check.Label style={{ color: "#fff" }}>
                    {t("Monthly")}
                  </Form.Check.Label>
                </Form.Check>
              )}
              {serviceData.length != 0 && (
                <Form.Check type="radio" id={`radio~1`} custom>
                  <Form.Check.Input
                    type="radio"
                    name="checkbased"
                    checked={chartType == "Pie"}
                    onChange={(e) => setchartType("Pie")}
                  />
                  <Form.Check.Label style={{ color: "#fff" }}>
                    {t("Aggregated")}
                  </Form.Check.Label>
                </Form.Check>
              )}
            </div>
            {chartType == "Pie" && serviceData.length != 0 && (
              <ChartComponent
                options={computePieSummary(changeYear ? changeYear.label : "")}
                className="h-500 overflow-auto"
              />
            )}
            {chartType == "Column" && serviceData.length != 0 && (
              <ChartComponent
                options={computeServicesSummary(
                  changeYear ? changeYear.label : ""
                )}
                className="h-200 overflow-auto"
              />
            )}
          </Col>
          <Col sm="12" md="6">
            {serviceData.length != 0 && (
              <ChartComponent
                options={computeRegistration(
                  changeYear ? changeYear.label : ""
                )}
                className="h-200 overflow-auto"
              />
            )}
          </Col>

          <Col sm="12" md="6">
            <ChartComponent options={computeBubbleChart()} className="h-350" />
          </Col>
          {/* <Col sm="12" md="6">
            <ChartComponent
              options={computeBubbleChartReg()}
              className="h-350"
            />
          </Col> */}
          <Col sm="12" md="6" className="hide">
            <div className="hide">
              {/*<label>Start Date</label>
                            <DatePicker selected={startDate} onChange={(date) => setStartDate(date)} maxDate={new Date()}/>*/}
            </div>
          </Col>
        </Row>
        <div className="row">
          <div className="col-12 col-md-12">
            {heatChart.length != 0 ? (
              <HeatMapComponent
                options={getHeatMapData()}
                className="h-400 overflow-auto"
              />
            ) : (
              ""
            )}
            {/*  <HeatMapComponent
                            options={getHeatMapData()}
                            // className="h-300 overflow-auto"
                            className={`overflow-auto  h-400`}
                        /> */}
          </div>
          {/* <div className="col-12 col-md-6">
                        <Dashboardmap markers={markerData} />
                    </div> */}
        </div>
      </div>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
  };
};

export default connect(mapStateToProps, null)(OperationalIndicators);
