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
import { setImageURL, setResetFilterFunction } from "../../../actions";
import { connect, useDispatch, useSelector } from "react-redux";
import Chartloader from "./Chartloader";
import { toPng } from "html-to-image";
import * as htmlToImage from "html-to-image";

const renderTooltip = (props) => (
  <Tooltip id="button-tooltip" {...props}>
    {props}
  </Tooltip>
);

function KeyPopulation({ data, resetFilterReducer, setResetFilterFunction }) {
  const elementRef = useRef(null);
  const [t] = useTranslation();
  const [disAggreationDropdown, setDisAggreationDropdown] = useState(3);
  const [showUserData, setUserData] = useState([]);
  const [ageAndGenderMasterData, setAgeAndGenderMasterData] = useState([]);
  const [loading, setLoading] = useState(true);
  const dispatch = useDispatch();
  const KeyPopulationStore = useSelector((state) => state.demoGraphicsData);

  useEffect(() => {
    setLoading(true);
    if (KeyPopulationStore !== null) {
      userTypeCall(KeyPopulationStore, 3);
      setAgeAndGenderMasterData(KeyPopulationStore);
      setLoading(false);
    }
  }, [KeyPopulationStore]);

  useEffect(() => {
    if (resetFilterReducer) {
      userTypeCall(ageAndGenderMasterData, 3);
      setDisAggreationDropdown(3);
      setResetFilterFunction(false);
    }
  }, [resetFilterReducer]);

  let userTypeCall = (data, flag) => {
    let chartArr = [];
    // console.log("data", Object.keys(data.userTypeIndicator));
    let userLoop = Object.keys(data.userTypeIndicator);

    let userSlicedArr = [];
    let keySlicedArr = [];
    let sum = (obj) => {
      var sum = 0;
      for (var el in obj) {
        if (obj.hasOwnProperty(el)) {
          sum += parseInt(obj[el]);
        }
      }
      return sum;
    };

    for (let i = 0; i < userLoop.length; i++) {
      let agrArrObjeWise = [];
      // let obj = data.userTypeIndicator[userLoop[i]];
      // console.log("myobj", obj);

      let mainObj = Object.keys(data.userTypeIndicator[userLoop[i]])
        .filter(
          (objKey) =>
            objKey !== "All Indicators" &&
            objKey !== "Top 5" &&
            objKey !== "Top 3"
        )
        .reduce((newObj, key) => {
          newObj[key] = data.userTypeIndicator[userLoop[i]][key];
          return newObj;
        }, {});

      let obj = mainObj;

      const values = Object.values(obj);
      const sum = values.reduce((accumulator, value) => {
        return accumulator + value;
      }, 0);

      agrArrObjeWise.push(sum);

      let sliced = (Object.keys(mainObj) || [])
        .slice(
          0,
          flag == 3
            ? 3
            : flag == 5
            ? 5
            : Object.keys(data.userTypeIndicator).length - 3 // To avoid Top 3 , Top 5 and All Indicators from array
        )
        .reduce((result, key) => {
          result[key] = Math.round((mainObj[key] / sum) * 100);

          if (isNaN(result[key])) {
            result[key] = 0;
          }

          return result;
        }, {});

      // console.log("innerAgeLoopTake", userLoop[i], values, sum, sliced);
      keySlicedArr.push(sliced);
    }

    for (let i = 0; i < userLoop.length; i++) {
      userSlicedArr.push({
        label: userLoop[i],
        percent: keySlicedArr[i],
        total: sum(keySlicedArr[i]),
      });
    }

    setUserData(userSlicedArr);
  };

  let disAggretionChart = (data) => {
    let valuesArr = [];
    let catArr = [];
    let translatedArr = [];

    catArr = Object.keys(data.percent);
    if (catArr.length > 0) {
      catArr.forEach((arrValue) => {
        let tranlateLabel = t(arrValue);
        translatedArr.push(tranlateLabel);
      });
    }

    valuesArr = Object.values(data.percent);

    const filteredArr = valuesArr.filter((val) => val != 0);
    const chartValues = valuesArr.slice(0, filteredArr.length); // get the chart values array
    const chartIndicators = translatedArr.slice(0, filteredArr.length); // get the chart indicators array
    // Check all array values are zero or not
    const isAllZero = valuesArr.every((val) => val == 0);
    const chartradial = {
      colors: ["#FFD700", "#C0C0C0", "#CD7F32"],
      chart: {
        type: "column",
        inverted: true,
        polar: true,
        style: {
          fontFamily: "Roboto",
        },
        width: 250,
        height: 250,
      },
      title: {
        text: "",
        align: "left",
      },
      subtitle: {
        text: "",
        align: "left",
      },
      tooltip: {
        outside: true,
        pointFormat:
          '<tr style="background:transparent"><td style="padding:0;background:transparent;color:#000000">{series.name}: </td>' +
          `<td style="padding:0;background:transparent;color:#000000"><b>  {point.y} %</b></td></tr>`,
      },
      credits: {
        enabled: false,
      },
      legend: {
        enabled: false,
      },
      pane: {
        size: "65%",
        innerSize: "20%",
        endAngle: 270,
      },
      exporting: {
        enabled: false,
      },
      xAxis: {
        tickInterval: 1,
        labels: {
          align: "right",
          useHTML: true,
          allowOverlap: true,
          step: 1,
          y: 3,
          x: -40,
          style: {
            fontSize: "11px",
          },
        },
        lineWidth: 0,
        categories: isAllZero ? ["", "", ""] : chartIndicators,
      },
      yAxis: {
        crosshair: {
          enabled: true,
          color: "#333",
        },
        labels: {
          style: {
            fontSize: "10px",
          },
          formatter: function () {
            return this.axis.defaultLabelFormatter.call(this) + "%";
          },
        },

        lineWidth: 3,
        lineColor: "#ddd",
        min: 0,
        max: 100,
        tickInterval: 10,
        reversedStacks: false,
        endOnTick: true,
        showLastLabel: true,
      },
      plotOptions: {
        column: {
          stacking: "normal",
          dataLabels: {
            allowOverlap: true,
            enabled: true,
            format: "{y}%",
          },
          labels: {
            format: "{y}%", // The $ is literally a dollar unit
          },
          colorByPoint: true,
          borderWidth: 0,
          pointPadding: 0,
          groupPadding: 0.15,
        },
      },
      series: [
        {
          name: "Challenges by Disaggregation",
          colors: ["#38a889", "#ed7d32", "#ffbf00", "#0070c0", "#FF0066"],
          data: chartValues,
        },
      ],
    };
    return chartradial;
  };

  const htmlToImageConvert = () => {
    toPng(elementRef.current, { cacheBust: false })
      .then((dataUrl) => {
        const link = document.createElement("a");
        link.download = "keyPopulation.png";
        link.href = dataUrl;
        link.click();
      })
      .catch((err) => {
        console.log(err);
      });
  };

  return (
    <div ref={elementRef} className="row py20">
      <div className="col-12">
        <Card className="text-left">
          <Card.Header>
            {t("Top challenges faced by Key Population")}
            <div className="tooltipdivmain leftalign">
              <i
                class="fa fa-download mr-2 cursor-pointer"
                onClick={htmlToImageConvert}
              ></i>
              <OverlayTrigger
                placement="bottom"
                delay={{ show: 250, hide: 400 }}
                overlay={renderTooltip(
                  t(
                    `${
                      disAggreationDropdown == 3
                        ? "Top 3 challenges"
                        : disAggreationDropdown == 5
                        ? "Top 5 challenges"
                        : disAggreationDropdown == 10
                        ? "Top 10 challenges"
                        : "Challenges"
                    } faced by Key population`
                  )
                )}
              >
                <i className="fas fa-info-circle"></i>
              </OverlayTrigger>
            </div>
            <div className="chaldropdiv disaggreationDropdown">
              <Dropdown>
                <Dropdown.Toggle variant="success" id="dropdown-map">
                  {disAggreationDropdown == 3
                    ? t("Top 3")
                    : disAggreationDropdown == 5
                    ? t("Top 5")
                    : disAggreationDropdown == 10
                    ? t("Top 10")
                    : ""}
                </Dropdown.Toggle>

                <Dropdown.Menu>
                  <Dropdown.Item
                    value="3"
                    onClick={(e) => {
                      userTypeCall(ageAndGenderMasterData, 3);
                      setDisAggreationDropdown(3);
                    }}
                  >
                    Top 3
                  </Dropdown.Item>
                  <Dropdown.Item
                    onClick={() => {
                      userTypeCall(ageAndGenderMasterData, 5);
                      setDisAggreationDropdown(5);
                    }}
                  >
                    Top 5
                  </Dropdown.Item>
                </Dropdown.Menu>
              </Dropdown>
            </div>
          </Card.Header>
          <Card.Body className="disaggreationUserType ageGroupLoader">
            {loading == true ? (
              <Chartloader />
            ) : (
              <div className="row">
                {showUserData && showUserData.length > 0 ? (
                  showUserData.map((item) => {
                    let checkzero = Object.values(item.percent);
                    const isAllZero = checkzero.every((obj) => obj === 0);

                    return (
                      <>
                        <div className="col-3 col-md-6 col-lg-6 col-xl-4">
                          <div className="challengesinglediv">
                            <div className="headersection">
                              <div className="row">
                                <div className="col-8 showTitlelabelParent">
                                  <p
                                    title={t(item.label)}
                                    className="gendertitle showTitlelabel keyPopulationTitle"
                                  >
                                    {t(item.label)}
                                  </p>
                                </div>
                                <div className="col-4 vertcent">
                                  <p className="gendertitle showTitlepercent textRight">
                                    {isNaN(item.total)
                                      ? "NA"
                                      : item.total > 100
                                      ? 100
                                      : item.total}
                                    %
                                  </p>
                                  {/* <p className="mgTopZero">%</p> */}
                                </div>
                              </div>
                            </div>
                            <div className="progressbarsection">
                              <div className="row indprogressdiv">
                                <div className="col-12">
                                  <div className="">
                                    <div className="bg-darkblue border-0  card">
                                      <div className="card-body">
                                        <div className="natchartholder">
                                          <ChartComponent
                                            options={disAggretionChart(item)}
                                            key={disAggreationDropdown}
                                            className=""
                                            showBtns={false}
                                            hideDropdown={true}
                                          />
                                        </div>
                                      </div>
                                    </div>
                                  </div>
                                </div>
                              </div>
                            </div>
                          </div>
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
            )}
          </Card.Body>
        </Card>
      </div>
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
})(KeyPopulation);
