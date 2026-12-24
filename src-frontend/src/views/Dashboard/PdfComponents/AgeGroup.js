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

function AgeGroup({ data, resetFilterReducer, setResetFilterFunction }) {
  const elementRef = useRef(null);
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [showAgeData, setAgeData] = useState([]);
  const [ageDropDownVal, setAgeDropDownVal] = useState(3);
  const [ageAndGenderMasterData, setAgeAndGenderMasterData] = useState([]);
  const [renderKey, setRenderKey] = useState(0);
  const dispatch = useDispatch();
  const ageDataStore = useSelector((state) => state.demoGraphicsData);

  useEffect(() => {
    setLoading(true);
    if (ageDataStore !== null) {
      ageDataCall(ageDataStore, 3);
      setAgeAndGenderMasterData(ageDataStore);
      setLoading(false);
    }
  }, [ageDataStore]);

  useEffect(() => {
    if (resetFilterReducer) {
      ageDataCall(ageAndGenderMasterData, 3);
      setAgeDropDownVal(3);
      setResetFilterFunction(false);
    }
  }, [resetFilterReducer]);

  let ageDataCall = (data, flag) => {
    setAgeData([]);
    let ageLoop = Object.keys(data.Age);

    // console.log("genderInnerLoop1", data.Gender[genderLoop[0]]);

    let ageArrObjeWise = [];
    let ageSlicedArr = [];

    // code to fetch first three properties from object not required now for new requirement, logic write below so comment this code

    // const sliced = Object.keys(data.Age[ageLoop[0]] || [])
    //   .slice(0, 3)
    //   .reduce((result, key) => {
    //     result[key] = data.Age[ageLoop[0]][key];

    //     return result;
    //   }, {});

    for (let i = 0; i < ageLoop.length; i++) {
      // let obj = data.Age[ageLoop[i]];
      // console.log("genderobj", obj);

      let mainObj = Object.keys(data.Age[ageLoop[i]])
        .filter(
          (objKey) =>
            objKey !== "All Indicators" &&
            objKey !== "Top 5" &&
            objKey !== "Top 3"
        )
        .reduce((newObj, key) => {
          newObj[key] = data.Age[ageLoop[i]][key];
          return newObj;
        }, {});

      let obj = mainObj;

      const values = Object.values(obj);
      const sum = values.reduce((accumulator, value) => {
        return accumulator + value;
      }, 0);

      //console.log("innerageLoopTake", sum);
      ageArrObjeWise.push(sum);
      let numObj = {};
      let sliced = (Object.keys(mainObj) || [])
        .slice(
          0,
          flag == 3
            ? 3
            : flag == 5
            ? 5
            : flag == 10
            ? 10
            : flag == "All"
            ? Object.keys(mainObj).length - 3 // To avoid Top 3 , Top 5 and All Indicators from array
            : Object.keys(mainObj).length - 3 // To avoid Top 3 , Top 5 and All Indicators from array
        )
        .reduce((result, key) => {
          result[key] = Math.round((mainObj[key] / sum) * 100);

          return result;
        }, {});

      let slicedNum = (Object.keys(mainObj) || [])
        .slice(
          0,
          flag == 3
            ? 3
            : flag == 5
            ? 5
            : flag == 10
            ? 10
            : flag == "All"
            ? Object.keys(mainObj).length - 3 // To avoid Top 3 , Top 5 and All Indicators from array
            : Object.keys(mainObj).length - 3 // To avoid Top 3 , Top 5 and All Indicators from array
        )
        .reduce((result, key) => {
          result[key] = mainObj[key];

          return result;
        }, {});

      numObj["percent"] = sliced;
      numObj["number"] = slicedNum;
      ageSlicedArr.push(numObj);
    }
    // console.log(
    //   "genderSlicedArr",
    //   genderLoop,
    //   genderArrObjeWise,
    //   genderSlicedArr
    // );

    // for new logic we are only showing addition of keys selected in top dropdown

    // addition of for loop genderArrObjeWise[i]

    function sum(obj) {
      var sum = 0;
      for (var el in obj) {
        if (obj.hasOwnProperty(el)) {
          sum += parseInt(obj[el]);
        }
      }
      return sum;
    }

    let allPercent = ageArrObjeWise.reduce((accumulator, value) => {
      return accumulator + value;
    }, 0);

    let finalAgeArr = [];
    for (let i = 0; i < ageLoop.length; i++) {
      let sumObj = {};
      sumObj["percent"] = sum(ageSlicedArr[i].percent);
      sumObj["number"] = sum(ageSlicedArr[i].number);
      finalAgeArr.push({
        age: ageLoop[i],

        // total: Math.round((ageArrObjeWise[i] / allPercent) * 100),
        total: sumObj,
        topData: ageSlicedArr[i],
      });
    }
    setAgeData(finalAgeArr);
  };

  let chartAge = (item, number) => {
    if (true) {
      const chart8 = {
        chart: {
          type: "pie",
          height: 110,
          width: 110,
          colors: ["#000", "#ddd"],
          options3d: {
            enabled: false,
            alpha: 45,
          },
        },
        title: {
          style: {
            fontSize: "12px",
          },
          text: isNaN(item) == true ? " - " : `${number} (${item}%)`,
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
            innerSize: 45,
            depth: 15,
            dataLabels: {
              enabled: false,
            },
          },
        },
        series: [
          {
            name: "Medals",
            colors: ["#36A98A", "#eae8e8"],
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

  const htmlToImageConvert = () => {
    toPng(elementRef.current, { cacheBust: false })
      .then((dataUrl) => {
        const link = document.createElement("a");
        link.download = "ageGroup.png";
        link.href = dataUrl;
        link.click();
      })
      .catch((err) => {
        console.log(err);
      });
  };

  return (
    <div ref={elementRef} className="mapdivholder">
      <div className="row py20">
        <div className="col-12">
          <Card className="text-left progressbarcardsdiv">
            <Card.Header>
              {t("TOP CHALLENGES FACED BY EACH AGE GROUP")}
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
                        ageDropDownVal == 3
                          ? "Top 3 challenges"
                          : ageDropDownVal == 5
                          ? "Top 5 challenges"
                          : ageDropDownVal == 10
                          ? "Top 10 challenges"
                          : "Challenges"
                      } faced by each age groups icon`
                    )
                  )}
                >
                  <i className="fas fa-info-circle"></i>
                </OverlayTrigger>
              </div>
              <div className="chaldropdiv">
                <Dropdown>
                  <Dropdown.Toggle variant="success" id="dropdown-map">
                    {ageDropDownVal == ""
                      ? t("See all")
                      : ageDropDownVal == 3
                      ? t("Top 3")
                      : ageDropDownVal == 5
                      ? t("Top 5")
                      : ageDropDownVal == 10
                      ? t("Top 10")
                      : t("See all")}
                  </Dropdown.Toggle>

                  <Dropdown.Menu>
                    <Dropdown.Item
                      onClick={() => {
                        ageDataCall(ageAndGenderMasterData, 3);
                        setAgeDropDownVal(3);
                      }}
                    >
                      Top 3
                    </Dropdown.Item>
                    <Dropdown.Item
                      onClick={() => {
                        ageDataCall(ageAndGenderMasterData, 5);
                        setAgeDropDownVal(5);
                      }}
                    >
                      Top 5
                    </Dropdown.Item>
                    <Dropdown.Item
                      onClick={() => {
                        ageDataCall(ageAndGenderMasterData, 10);
                        setAgeDropDownVal(10);
                      }}
                    >
                      Top 10
                    </Dropdown.Item>
                    <Dropdown.Item
                      onClick={() => {
                        ageDataCall(ageAndGenderMasterData, "All");
                        setAgeDropDownVal("All");
                      }}
                    >
                      {t("See all")}
                    </Dropdown.Item>
                  </Dropdown.Menu>
                </Dropdown>
              </div>
            </Card.Header>
            <Card.Body className="ageGroupLoader">
              {loading == true ? (
                <Chartloader />
              ) : (
                <div className="row agegrouprow">
                  {showAgeData && showAgeData.length > 0 ? (
                    showAgeData.map((ele) => {
                      return (
                        <>
                          <div
                            className={
                              showAgeData.length == 2
                                ? "col-6 col-md-6 col-lg-6 col-xl-6"
                                : showAgeData.length == 3
                                ? "col-4 col-md-6 col-lg-6 col-xl-4"
                                : showAgeData.length == 4
                                ? "col-3 col-md-6 col-lg-6 col-xl-3"
                                : "co-3 col-md-6 col-lg-6 col-xl-3"
                            }
                          >
                            <div className="challengesinglediv age">
                              <div className="headersection">
                                <div className="row">
                                  <div className="col-8 vertcent">
                                    <i className="fas fa-birthday-cake chalgendericon"></i>
                                    <p className="gendertitle">{t(ele.age)}</p>
                                  </div>
                                  <div className="col-4 vertcent pd-0">
                                    <p className="gendertitle">
                                      {ageDropDownVal == "All" &&
                                      !isNaN(ele.total.percent)
                                        ? "100%"
                                        : isNaN(ele.total.percent)
                                        ? "NA"
                                        : ` ${ele.total.number} (${
                                            ele.total.percent >= 100
                                              ? 100
                                              : ele.total.percent
                                          }%)`}
                                    </p>
                                  </div>
                                </div>
                              </div>
                              <div className="progressbarsection">
                                {Object.keys(ele.topData.percent).length > 0 ? (
                                  Object.keys(ele.topData.percent).map(
                                    (el, i) => {
                                      return (
                                        <>
                                          <div className="row indprogressdiv">
                                            <div className="col-6 vertcent">
                                              <p className="progressbartitlegrey mt-0px">
                                                {t(el)}
                                              </p>
                                            </div>
                                            <div className="col-6">
                                              <ChartComponent
                                                options={chartAge(
                                                  ele.topData.percent[el],
                                                  ele.topData.number[el]
                                                )}
                                                key={renderKey}
                                                className=""
                                                showBtns={false}
                                                hideDropdown={true}
                                              />
                                            </div>
                                          </div>
                                        </>
                                      );
                                    }
                                  )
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
})(AgeGroup);

// export default AgeGroup
