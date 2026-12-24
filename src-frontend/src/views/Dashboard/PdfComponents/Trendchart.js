import React, { useEffect, useState, useRef } from "react";
import Card from "react-bootstrap/Card";
import OverlayTrigger from "react-bootstrap/OverlayTrigger";
import Tooltip from "react-bootstrap/Tooltip";
import { useTranslation } from "react-i18next";
import Dropdown from "react-bootstrap/Dropdown";
import ChartComponent from "../../../components/highcharts/ChartComponent";
import { Alert } from "reactstrap";
import API from "../../../services";
import * as URL from "../../../services/urls";
import {
  setImageURL,
  setResetFilterFunction,
  setServiceIndicatorList,
} from "../../../actions";
import { connect, useDispatch } from "react-redux";
import trendSound from "../../../assets/sounds/aud2.mp3";
import { trendchartdropdown } from "../../../services/DropdownUtils";
import moment from "moment";
import Chartloader from "./Chartloader";
import { toPng } from "html-to-image";
import * as htmlToImage from "html-to-image";
import { DashboardOverviewPageUtils } from "../Utils/DashboardOverviewPageUtils";

const renderTooltip = (props) => (
  <Tooltip id="button-tooltip" {...props}>
    {props}
  </Tooltip>
);

function Trendchart({ data, resetFilterReducer, setResetFilterFunction }) {
  const elementRef = useRef(null);
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [trendChart, setTrendData] = useState(3);
  const [mapAud, setMapAud] = useState();
  const [trendAud, setTrendAud] = useState();
  const [isTrendPlaying, setIsTrendPlaying] = useState(0);
  const [isMapPlaying, setIsMapPlaying] = useState(0);
  const [trendChartType, setTrendChartType] = useState("line");
  const [graphData, setgrpahData] = useState([]);
  const [showAgeData, setAgeData] = useState([]);
  const [ageDropDownVal, setAgeDropDownVal] = useState(3);
  const [ageAndGenderMasterData, setAgeAndGenderMasterData] = useState([]);
  const [renderKey, setRenderKey] = useState(0);
  const dispatch = useDispatch();
  let dummyArr = [];

  useEffect(() => {
    if (Object.keys(data).length > 0) {
      let oReqTrendchartData =
        DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.serviceIndicatorWiseLineChart
        )
          ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
              URL.serviceIndicatorWiseLineChart
            )
          : API.post(URL.serviceIndicatorWiseLineChart, data);
      setLoading(true);
      Promise.all([oReqTrendchartData])
        .then(([oTrendchartData]) => {
          !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
            URL.serviceIndicatorWiseLineChart
          ) &&
            DashboardOverviewPageUtils.setApiResponseInLocalStorage(
              URL.serviceIndicatorWiseLineChart,
              oTrendchartData,
              data
            );
          let trendchartDataRespose =
            oTrendchartData && oTrendchartData.data.data
              ? oTrendchartData.data.data.getPDFDataByCommunityIdData
                ? oTrendchartData.data.data.getPDFDataByCommunityIdData
                : oTrendchartData.data.data
              : [];
          setgrpahData(trendchartDataRespose);
          dispatch(setServiceIndicatorList(trendchartDataRespose));
          setLoading(false);
        })
        .catch((error) => {
          setLoading(false);
          console.log(error);
        });
    }
  }, [data]);

  useEffect(() => {
    if (resetFilterReducer) {
      setTrendData(3);
      setResetFilterFunction(false);
    }
  }, [resetFilterReducer]);

  const handleTrendAudio = () => {
    if (
      trendAud &&
      trendAud.currentTime > 0 &&
      !trendAud.ended &&
      !trendAud.paused
    ) {
      trendAud.pause();
      setIsTrendPlaying(!isTrendPlaying);
      // setIsMapPlaying(false);
    } else if (
      mapAud &&
      mapAud.currentTime > 0 &&
      !mapAud.ended &&
      !mapAud.paused
    ) {
      mapAud.pause();
      setIsMapPlaying(!isMapPlaying);
      // setIsTrendPlaying(false);
      let audio = new Audio(trendSound);
      setTrendAud(audio);
      audio.play();
      setIsTrendPlaying(true);
    } else {
      let audio = new Audio(trendSound);
      setTrendAud(audio);
      audio.play();
      setIsTrendPlaying(true);
    }
  };

  let chartOne = (item, chartType, flag) => {
    let seriesArr = [];
    if (Object.keys(item).length > 0) {
      let legendsArr = Object.keys(item.serviceWiseLineChart);

      if (Object.keys(item.serviceWiseLineChart).length > 0) {
        // let categoiesData = Object.keys(item.serviceWiseLineChart[legendsArr[0]]);

        var arrMonth = [];
        var arrMonthSec = [];
        let filterdate = data?.dateFilter?.to;
        if (filterdate !== "") {
          for (let i = 0; i < 12; i++) {
            var dateFrom = moment(filterdate)
              .subtract(i, "months")
              .endOf("month")
              .format("MMM");
            arrMonthSec.push(dateFrom);
          }

          for (let i = 0; i < 12; i++) {
            var dateFrom = moment(filterdate)
              .subtract(i, "months")
              .endOf("month")
              .format("MMM YYYY");
            arrMonth.push(dateFrom);
          }
        } else {
          let d = moment(new Date()).format("MMM YYYY");
          for (let i = 0; i < 12; i++) {
            var dateFrom = moment(d)
              .subtract(i, "months")
              .endOf("month")
              .format("MMM");
            arrMonthSec.push(dateFrom);
          }

          for (let i = 0; i < 12; i++) {
            var dateFrom = moment(d)
              .subtract(i, "months")
              .endOf("month")
              .format("MMM YYYY");
            arrMonth.push(dateFrom);
          }
        }
        let translatedArr = arrMonth.map((ele) => {
          return t(ele);
        });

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
              if (item.serviceWiseLineChart[ele] !== null) {
                if (item.serviceWiseLineChart[ele][data] !== undefined) {
                  tempArr.push(item.serviceWiseLineChart[ele][data]);
                } else {
                  tempArr.push(0);
                }
              }
            });

            let obj = {};
            obj["name"] = t(ele);
            //obj["data"] = Object.values(item.serviceWiseLineChart[ele]);
            obj["data"] = tempArr.reverse();
            obj["color"] = color[index];
            seriesArr.push(obj);
            if (index <= legendsArr.length - 1) {
              dummyArr.push({
                name: ele,
              });
            }
          });

        // console.log(
        //   "dummyArr",
        //   dummyArr.push({
        //     name: t("All Indicators"),
        //   })
        // );
        // add list here

        const chart1 = {
          title: {
            text: "",
          },

          chart: {
            height: 360,
            type: chartType,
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

          legend: {
            // width: 500,
            // itemWidth: 250
          },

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

          series: seriesArr.slice(0, flag),
          responsive: {
            rules: [
              {
                condition: {
                  // maxWidth: 500,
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

    // setDisaggreationMenu([...seriesArr.slice(0,3)])
  };

  const htmlToImageConvert = () => {
    toPng(elementRef.current, { cacheBust: false })
      .then((dataUrl) => {
        const link = document.createElement("a");
        link.download = "trendChart.png";
        link.href = dataUrl;
        link.click();
      })
      .catch((err) => {
        console.log(err);
      });
  };

  return (
    <div
      ref={elementRef}
      className="col-6 col-md-12 col-lg-12 col-xl-6"
      id="chartContainer"
    >
      <Card className="text-left">
        <Card.Header>
          <span
            className="cardtitle"
            title={t(`TOP ${trendChart} CHALLENGES TREND OVER LAST YEAR`)}
          >
            {t(`TOP ${trendChart} CHALLENGES TREND OVER LAST YEAR`)}
          </span>
          <div className="tooltipdivmain">
            <div className="d-flex align-items-center justify-content-end">
              {/* <i className="fa fa-volume-up p-lg-2 bg-white text-dark rounded-left"></i> */}
              <i
                onClick={() => handleTrendAudio()}
                className={
                  isTrendPlaying
                    ? "fa fa-volume-off mr-sm-1 p-lg-2"
                    : "fa fa-volume-up mr-sm-1 p-lg-2"
                }
              ></i>
              {/* {isPlaying ? <i onClick={() => pauseSound('trend')} className="fa fa-pause m-lg-2" aria-hidden="true"></i> : <i onClick={() => playSound('trend')} id="sound" className="fa fa-play m-lg-2" aria-hidden="true"></i>} */}
              <i
                class="fa fa-download mr-2 cursor-pointer"
                onClick={htmlToImageConvert}
              ></i>
              <OverlayTrigger
                placement="bottom"
                delay={{ show: 250, hide: 400 }}
                overlay={renderTooltip(
                  t(`Top ${trendChart} challenges trends over last year icon`)
                )}
              >
                <i className="fas fa-info-circle"></i>
              </OverlayTrigger>

              <div className="chaldropdiv trendchartdropdown">
                <Dropdown>
                  <Dropdown.Toggle variant="success" id="dropdown-map">
                    {t(`Top ${trendChart == 3 ? "3" : "5"}`)}
                  </Dropdown.Toggle>

                  <Dropdown.Menu>
                    {trendchartdropdown &&
                      trendchartdropdown.map((item, index) => {
                        return (
                          <>
                            <Dropdown.Item
                              key={index}
                              onClick={() => {
                                setTrendData(item.value);
                              }}
                            >
                              {t(item.lable)}
                            </Dropdown.Item>
                          </>
                        );
                      })}
                  </Dropdown.Menu>
                </Dropdown>
              </div>
            </div>
          </div>
        </Card.Header>
        <Card.Body>
          <div className="mb-10px">
            <button
              className={
                trendChartType == "line"
                  ? "active nav-link chartswitchlink chartCategory"
                  : "nav-link chartswitchlink chartCategory"
              }
              onClick={() => {
                setTrendChartType("line");
              }}
            >
              {t("Trend Chart")}
            </button>
            <button
              className={
                trendChartType == "bar"
                  ? "active nav-link chartswitchlink chartCategory"
                  : "nav-link chartswitchlink chartCategory"
              }
              onClick={() => {
                setTrendChartType("bar");
              }}
            >
              {t("Bar Chart")}
            </button>
            <button
              className={
                trendChartType == "column"
                  ? "active nav-link chartswitchlink chartCategory"
                  : "nav-link chartswitchlink chartCategory"
              }
              onClick={() => {
                setTrendChartType("column");
              }}
            >
              {t("Column Chart")}
            </button>
          </div>
          <div id="natchartholder" className="natchartholder">
            {loading ? (
              <Chartloader />
            ) : loading == false &&
              graphData &&
              Object.keys(graphData).length > 0 &&
              Object.keys(graphData.serviceWiseLineChart).length > 0 ? (
              <ChartComponent
                options={chartOne(graphData, trendChartType, trendChart)}
                key={trendChartType + trendChart}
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
        </Card.Body>
      </Card>
    </div>
  );
}

const mapStateToProps = ({
  communityData,
  updateNavbar,
  pageFilterFlag,
  setDownloadPdf,
  resetFilterReducer,
}) => {
  return {
    communityData: communityData,
    updateNavbar: updateNavbar,
    pageFilterFlag: pageFilterFlag,
    downloadData: setDownloadPdf,
    resetFilterReducer: resetFilterReducer,
  };
};
export default connect(mapStateToProps, {
  setResetFilterFunction,
})(Trendchart);

// export default AgeGroup
