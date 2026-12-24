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
import { useHistory } from "react-router-dom";
import {
  setResetFilterFunction,
  setActiveCLLTabFunction,
  setImageURL,
} from "../../../actions";
import { connect } from "react-redux";
import { useDispatch } from "react-redux";
import Chartloader from "./Chartloader";
import { toPng } from "html-to-image";
import * as htmlToImage from "html-to-image";
import { DashboardOverviewPageUtils } from "../Utils/DashboardOverviewPageUtils";

const renderTooltip = (props) => (
  <Tooltip id="button-tooltip" {...props}>
    {props}
  </Tooltip>
);

function DistrictReportingChallenge({
  data,
  resetFilterReducer,
  setResetFilterFunction,
}) {
  const districtsRef = useRef(null);
  const facilityRef = useRef(null);
  let history = useHistory();
  const [t] = useTranslation();
  const dispatch = useDispatch();
  const [
    districtReportChallengeMasterData,
    setDistrictReportChallengeMasterData,
  ] = useState([]);
  const [
    facilityReportChallengeMasterData,
    setFacilityReportChallengeMasterData,
  ] = useState([]);
  const [loading, setLoading] = useState(true);
  const [districtReportChallenge, setDistrictReportChallenge] = useState([]);
  const [facilityReportChallenge, setFacilityReportChallenge] = useState([]);
  const [districtDropdown, setDistrictDropdown] = useState(5);
  const [facilityDropdown, setFacilityDropdown] = useState(5);

  useEffect(() => {
    if (Object.keys(data).length > 0) {
      setDistrictReportChallenge([]);
      setDistrictReportChallengeMasterData([]);
      setFacilityReportChallenge([]);
      setFacilityReportChallengeMasterData([]);

      // let oReqCountryData = API.post(URL.getPDFDataByCommunityId, data),
      let oReqCountryReportingChallenge =
          DashboardOverviewPageUtils.getApiResponseInLocalStorage(
            URL.getIndicatorsDistrictWise
          )
            ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
                URL.getIndicatorsDistrictWise
              )
            : API.post(URL.getIndicatorsDistrictWise, data),
        oReqCountryReportingChallengeFacility =
          DashboardOverviewPageUtils.getApiResponseInLocalStorage(
            URL.getFaciltyWiseCounter
          )
            ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
                URL.getFaciltyWiseCounter
              )
            : API.post(URL.getFaciltyWiseCounter, data);
      setLoading(true);
      Promise.all([
        ,
        oReqCountryReportingChallenge,
        oReqCountryReportingChallengeFacility,
      ])
        .then(
          ([
            oCountryDataRes,
            oCountryReportingChallengeRes,
            oCountryReportingChallengeFacilityRes,
          ]) => {
            !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
              URL.getIndicatorsDistrictWise,
              oCountryReportingChallengeRes
            ) &&
              DashboardOverviewPageUtils.setApiResponseInLocalStorage(
                URL.getIndicatorsDistrictWise,
                oCountryReportingChallengeRes,
                data
              );

            !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
              URL.getFaciltyWiseCounter,
              oCountryReportingChallengeFacilityRes
            ) &&
              DashboardOverviewPageUtils.setApiResponseInLocalStorage(
                URL.getFaciltyWiseCounter,
                oCountryReportingChallengeFacilityRes,
                data
              );

            let distData =
              oCountryReportingChallengeRes &&
              oCountryReportingChallengeRes.data.data
                ? oCountryReportingChallengeRes.data.data
                    .getIndicatorsDistrictWiseResponseData
                    ?.getIndicatorsDistrictWiseResponse
                  ? oCountryReportingChallengeRes.data.data
                      .getIndicatorsDistrictWiseResponseData
                      .getIndicatorsDistrictWiseResponse
                  : oCountryReportingChallengeRes.data.data
                : [];

            let facilityData =
              oCountryReportingChallengeFacilityRes &&
              oCountryReportingChallengeFacilityRes.data.data
                ? oCountryReportingChallengeFacilityRes.data.data
                    .getFacilityWiseCounterResponseData
                    ?.getFacilityWiseCounterResponse
                  ? oCountryReportingChallengeFacilityRes.data.data
                      .getFacilityWiseCounterResponseData
                      .getFacilityWiseCounterResponse
                  : oCountryReportingChallengeFacilityRes.data.data
                : [];

            if (Object.keys(distData).length > 0) {
              districtReportChallengedata(distData);
              setDistrictReportChallengeMasterData(distData);
            }

            if (Object.keys(facilityData).length > 0) {
              facilityReportChallengedata(facilityData, 5);
              setFacilityReportChallengeMasterData(facilityData);
            }

            // if (
            //   Object.keys(oCountryReportingChallengeFacilityRes.data.data)
            //     .length > 0
            // ) {
            //   facilityReportChallengedata(oCountryReportingChallengeFacilityRes.data.data,5);
            //   setFacilityReportChallengeMasterData(oCountryReportingChallengeFacilityRes.data.data);
            // }

            setLoading(false);
          }
        )
        .catch((e) => {
          setLoading(false);
          console.log(e);
        });
    }
  }, [data]);

  useEffect(() => {
    if (resetFilterReducer) {
      if (districtDropdown !== 5) {
        districtReportChallengedata(districtReportChallengeMasterData, 5);
        setDistrictDropdown(5);
      }

      if (facilityDropdown !== 5) {
        facilityReportChallengedata(facilityReportChallengeMasterData, 5);
        setFacilityDropdown(5);
      }

      setResetFilterFunction(false);
    }
  }, [resetFilterReducer]);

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
          y: 10,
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

  let districtReportChallengedata = (data, flag) => {
    setDistrictReportChallenge([]);
    let reportChallengeLoop = Object.keys(data);
    //console.log("reportChallengeLoop", reportChallengeLoop);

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

      // adding new line for overAllPercentage

      function add(obj) {
        let num = 0;
        for (var el in obj) {
          if (obj.hasOwnProperty(el)) {
            let d = Math.round((obj[el] / sum) * 100);
            num += parseInt(d);
          }
        }
        return num;
      }

      newObj["distNames"] = d;
      newObj["distValues"] = sliced;
      newObj[`totalValuesofdist`] = sum;
      // adding here
      newObj[`overAllPercentage`] = add(sliced);
      totalObjOfDistricts.push(newObj);
      //console.log("totalObjOfDistricts",totalObjOfDistricts)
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

      // commenting for new logic

      // sortedtotalObjOfDistrict.forEach((object) => {
      //   object.overAllPercentage = Math.round(
      //     (object.totalValuesofdist / result) * 100
      //   );
      // });

      let sortedArr =
        flag == 3
          ? sortedtotalObjOfDistrict.slice(0, 3)
          : flag == 5
          ? sortedtotalObjOfDistrict.slice(0, 5)
          : flag == 10
          ? sortedtotalObjOfDistrict.slice(0, 10)
          : flag == "All"
          ? sortedtotalObjOfDistrict
          : sortedtotalObjOfDistrict.slice(0, 5);

      setDistrictReportChallenge([...sortedArr]);
    }
  };

  let facilityReportChallengedata = (data, flag) => {
    //console.log("flag", flag);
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

      function add(obj) {
        let num = 0;
        for (var el in obj) {
          if (obj.hasOwnProperty(el)) {
            let d = Math.round((obj[el] / sum) * 100);
            //console.log("clear", obj, obj[el], d);
            num += parseInt(d);
          }
        }
        return num;
      }

      newObj["distNames"] = d;
      newObj["distValues"] = sliced;
      newObj[`totalValuesofdist`] = sum;
      newObj[`overAllPercentage`] = add(sliced);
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

      // sortedtotalObjOfDistrict.forEach((object) => {
      //   object.overAllPercentage = Math.round(
      //     (object.totalValuesofdist / result) * 100
      //   );
      // });

      let sortedArr =
        flag == 3
          ? sortedtotalObjOfDistrict.slice(0, 3)
          : flag == 5
          ? sortedtotalObjOfDistrict.slice(0, 5)
          : flag == 10
          ? sortedtotalObjOfDistrict.slice(0, 10)
          : sortedtotalObjOfDistrict;
      //console.log("facilityArr", sortedArr);

      setFacilityReportChallenge([...sortedArr]);
    }
  };

  const redirectToCLL = (activeTabNumber) => {
    dispatch(setActiveCLLTabFunction(activeTabNumber));
    history.push("/communitylinelist");
  };

  const htmlToImageConvert = () => {
    toPng(districtsRef.current, { cacheBust: false })
      .then((dataUrl) => {
        const link = document.createElement("a");
        link.download = "DistrictReportingChallenge.png";
        link.href = dataUrl;
        link.click();
      })
      .catch((err) => {
        console.log(err);
      });
  };

  const htmlToImageConvertForFacility = () => {
    toPng(facilityRef.current, { cacheBust: false })
      .then((dataUrl) => {
        const link = document.createElement("a");
        link.download = "facilityChanlleges.png";
        link.href = dataUrl;
        link.click();
      })
      .catch((err) => {
        console.log(err);
      });
  };

  return (
    <div className="mapdivholder repochallengemaindiv">
      <div className="row py20">
        <div ref={districtsRef} className="col-6 col-md-12 col-lg-12 col-xl-6">
          <Card className="text-left progressbarcardsdiv">
            <Card.Header>
              {t("TOP DISTRICTS REPORTING CHALLENGES")}
              <div className="tooltipdivmain leftalign">
                <i
                  class="fa fa-download mr-2 cursor-pointer"
                  onClick={htmlToImageConvert}
                ></i>
                <OverlayTrigger
                  placement="bottom"
                  delay={{ show: 250, hide: 400 }}
                  overlay={renderTooltip(t(`Top ${districtDropdown} districts reporting challenges icon`))}>
                  <i className="fas fa-info-circle"></i>
                </OverlayTrigger>
              </div>
              <div className="chaldropdiv">
                <Dropdown>
                  <Dropdown.Toggle variant="success" id="dropdown-map">
                    {districtDropdown == 3
                      ? t("Top 3")
                      : districtDropdown == 5
                      ? t("Top 5")
                      : districtDropdown == 10
                      ? t("Top 10")
                      : districtDropdown == "All"
                      ? t("See all")
                      : t("Top 5")}
                  </Dropdown.Toggle>

                  <Dropdown.Menu>
                    <Dropdown.Item
                      href="#/action-1"
                      onClick={() => {
                        districtReportChallengedata(
                          districtReportChallengeMasterData,
                          3
                        );
                        setDistrictDropdown(3);
                      }}
                    >
                      {t("Top 3")}
                    </Dropdown.Item>
                    <Dropdown.Item
                      href="#/action-2"
                      onClick={() => {
                        districtReportChallengedata(
                          districtReportChallengeMasterData,
                          5
                        );
                        setDistrictDropdown(5);
                      }}
                    >
                      {t("Top 5")}
                    </Dropdown.Item>
                    <Dropdown.Item
                      href="#/action-2"
                      onClick={() => {
                        districtReportChallengedata(
                          districtReportChallengeMasterData,
                          10
                        );
                        setDistrictDropdown(10);
                      }}
                    >
                      {t("Top 10")}
                    </Dropdown.Item>
                    {/* <Dropdown.Item
                    href="#/action-2"
                    onClick={() => {
                      districtReportChallengedata(
                        districtReportChallengeMasterData,
                        "All"
                      );
                      setDistrictDropdown("All");
                    }}
                  >
                    {t("See all")}
                  </Dropdown.Item> */}
                    <Dropdown.Item onClick={() => redirectToCLL("fourth")}>
                      {t("Go to District line list")}
                    </Dropdown.Item>
                  </Dropdown.Menu>
                </Dropdown>
              </div>
            </Card.Header>
            <Card.Body className="ageGroupLoader">
              {loading == true ? (
                <Chartloader />
              ) : (
                <div className="row">
                  <div className="col-12">
                    {districtReportChallenge &&
                    districtReportChallenge.length > 0 ? (
                      districtReportChallenge.map((ele) => {
                        return (
                          <>
                            <div className="challengesinglediv age">
                              <div className="headersection">
                                <div className="row">
                                  <div className="col-6 vertcent">
                                    <p className="gendertitle ml-0px">
                                      {ele.distNames} -{" "}
                                      {ele.overAllPercentage > 100
                                        ? 100
                                        : ele.overAllPercentage}
                                      %
                                    </p>
                                  </div>
                                  <div className="col-6">
                                    <p className="gendertitle ml-0px text-right">
                                      {ele.totalValuesofdist}
                                    </p>
                                  </div>
                                </div>
                              </div>
                              <div className="progressbarsection">
                                <div className="row">
                                  {Object.keys(ele.distValues).length > 0 ? (
                                    Object.keys(ele.distValues).map((item) => {
                                      let num = ele.distValues[item];
                                      let percent = Math.round(
                                        (ele.distValues[item] /
                                          ele.totalValuesofdist) *
                                          100
                                      );
                                      return (
                                        <>
                                          <div className="col-4">
                                            <div className="row indprogressdiv">
                                              <div className="col-6">
                                                <ChartComponent
                                                  options={chartAge(
                                                    percent,
                                                    num
                                                  )}
                                                  className=""
                                                  showBtns={false}
                                                  hideDropdown={true}
                                                />
                                              </div>
                                              <div className="col-6 vertcent">
                                                <p className="progressbartitlegrey mt-0px">
                                                  {t(item)}
                                                </p>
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
                </div>
              )}
            </Card.Body>
          </Card>
        </div>
        <div ref={facilityRef} className="col-6 col-md-12 col-lg-12 col-xl-6">
          <Card className="text-left progressbarcardsdiv">
            <Card.Header>
              {t("TOP FACILITIES REPORTING CHALLENGES")}
              <div className="tooltipdivmain leftalign">
                <i
                  class="fa fa-download mr-2 cursor-pointer"
                  onClick={htmlToImageConvertForFacility}
                ></i>
                <OverlayTrigger
                  placement="bottom"
                  delay={{ show: 250, hide: 400 }}
                  overlay={renderTooltip(
                    t(`Top ${facilityDropdown} facilities reporting challenges icon`))}>
                  <i className="fas fa-info-circle"></i>
                </OverlayTrigger>
              </div>
              <div className="chaldropdiv">
                <Dropdown>
                  <Dropdown.Toggle variant="success" id="dropdown-map">
                    {facilityDropdown == 3
                      ? t("Top 3")
                      : facilityDropdown == 5
                      ? t("Top 5")
                      : facilityDropdown == 10
                      ? t("Top 10")
                      : facilityDropdown == "All"
                      ? t("See all")
                      : t("Top 5")}
                  </Dropdown.Toggle>

                  <Dropdown.Menu>
                    <Dropdown.Item
                      href="#/action-1"
                      onClick={() => {
                        facilityReportChallengedata(
                          facilityReportChallengeMasterData,
                          3
                        );
                        setFacilityDropdown(3);
                      }}
                    >
                      {t("Top 3")}
                    </Dropdown.Item>
                    <Dropdown.Item
                      href="#/action-2"
                      onClick={() => {
                        facilityReportChallengedata(
                          facilityReportChallengeMasterData,
                          5
                        );
                        setFacilityDropdown(5);
                      }}
                    >
                      {t("Top 5")}
                    </Dropdown.Item>
                    <Dropdown.Item
                      href="#/action-2"
                      onClick={() => {
                        facilityReportChallengedata(
                          facilityReportChallengeMasterData,
                          10
                        );
                        setFacilityDropdown(10);
                      }}
                    >
                      {t("Top 10")}
                    </Dropdown.Item>
                    {/* <Dropdown.Item
                    href="#/action-2"
                    onClick={() => {
                      facilityReportChallengedata(
                        facilityReportChallengeMasterData,
                        "All"
                      );
                      setFacilityDropdown("All");
                    }}
                  >
                    {t("See all")}
                  </Dropdown.Item> */}
                    <Dropdown.Item onClick={() => redirectToCLL("third")}>
                      {t("Go to facility line list")}
                    </Dropdown.Item>
                  </Dropdown.Menu>
                </Dropdown>
              </div>
            </Card.Header>
            <Card.Body className="ageGroupLoader">
              {loading == true ? (
                <Chartloader />
              ) : (
                <div className="row">
                  <div className="col-12">
                    {facilityReportChallenge &&
                    facilityReportChallenge.length > 0 ? (
                      facilityReportChallenge.map((ele) => {
                        return (
                          <>
                            <div className="challengesinglediv age">
                              <div className="headersection">
                                <div className="row">
                                  <div className="col-6 vertcent">
                                    <p className="gendertitle ml-0px">
                                      {ele.distNames} -{" "}
                                      {ele.overAllPercentage > 100
                                        ? 100
                                        : ele.overAllPercentage}
                                      %
                                    </p>
                                  </div>
                                  <div className="col-6">
                                    <p className="gendertitle ml-0px text-right">
                                      {ele.totalValuesofdist}
                                    </p>
                                  </div>
                                </div>
                              </div>
                              <div className="progressbarsection">
                                <div className="row">
                                  {Object.keys(ele.distValues).length > 0 ? (
                                    Object.keys(ele.distValues).map((item) => {
                                      let num = ele.distValues[item];
                                      let percent = Math.round(
                                        (ele.distValues[item] /
                                          ele.totalValuesofdist) *
                                          100
                                      );
                                      return (
                                        <>
                                          <div className="col-4">
                                            <div className="row indprogressdiv">
                                              <div className="col-6">
                                                <ChartComponent
                                                  options={chartAge(
                                                    percent,
                                                    num
                                                  )}
                                                  className=""
                                                  showBtns={false}
                                                  hideDropdown={true}
                                                />
                                              </div>
                                              <div className="col-6 vertcent">
                                                <p className="progressbartitlegrey mt-0px">
                                                  {t(item)}
                                                </p>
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
})(DistrictReportingChallenge);
