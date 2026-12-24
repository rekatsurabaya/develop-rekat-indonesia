import React, { useEffect, useState, useRef } from "react";
import Card from "react-bootstrap/Card";
import OverlayTrigger from "react-bootstrap/OverlayTrigger";
import Tooltip from "react-bootstrap/Tooltip";
import { useTranslation } from "react-i18next";
import Dropdown from "react-bootstrap/Dropdown";
import ProgressBar from "react-bootstrap/ProgressBar";
import { Alert } from "reactstrap";
import { setResetFilterFunction } from "../../../actions";
import { connect, useSelector } from "react-redux";
import Chartloader from "./Chartloader";
import { toPng } from "html-to-image";
import * as htmlToImage from "html-to-image";

const renderTooltip = (props) => (
  <Tooltip id="button-tooltip" {...props}>
    {props}
  </Tooltip>
);

function GenderGroup({ data, resetFilterReducer, setResetFilterFunction }) {
  const elementRef = useRef(null);
  const [t] = useTranslation();
  const [genderDropDownVal, setGenderDropDownVal] = useState(3);
  const [showGenderData, setGenderData] = useState([]);
  const [ageAndGenderMasterData, setAgeAndGenderMasterData] = useState([]);
  const [loading, setLoading] = useState(true);
  const maleArr = [
    "Men",
    "Man",
    "Male",
    "Cis man",
    "Cis Man",
    "Non Binary",
    "NON BINARY",
    "Non binary",
    "NON – BINARY",
    "Non – Binary ",
  ];
  const femaleArr = ["Women", "Woman", "Female", "Cis Woman", "Cis woman"];
  const transManArr = [
    "TRANS MAN",
    "Transman",
    "Trans man",
    "Cis Man",
    "Cis man",
    "TRANSGENDER",
    "Transgender",
    "Transgender Man",
  ];
  const transFemaleArr = [
    "Trans Woman",
    "Trans woman",
    "Cis Woman",
    "Cis woman",
    "Transgender Woman",
    "Transwoman",
    "Other",
  ];
  const preferNotArr = ["Prefer not to answer", "Prefer Not"];
  const genderDataStore = useSelector((state) => state.demoGraphicsData);

  useEffect(() => {
    setLoading(true);
    if (genderDataStore !== null) {
      genderData(genderDataStore, 3);
      setAgeAndGenderMasterData(genderDataStore);
      setLoading(false);
    }
  }, [genderDataStore]);

  useEffect(() => {
    if (resetFilterReducer) {
      genderData(ageAndGenderMasterData, 3);
      setGenderDropDownVal(3);
      setResetFilterFunction(false);
    }
  }, [resetFilterReducer]);

  let genderData = (data, flag) => {
    setGenderData([]);

    if (Object.keys(data.Gender).length > 0) {
      let genderLoop = Object.keys(data.Gender);

      let genderArrObjeWise = [];
      let genderSlicedArr = [];
      // code to fetch first three properties from object commenting logic for no use
      // const slicedData = Object.keys(data.Gender[genderLoop[0]])
      //   .slice(0, 3)
      //   .reduce((result, key) => {
      //     result[key] = data.Gender[genderLoop[0]][key];

      //     return result;
      //   }, {});

      for (let i = 0; i < genderLoop.length; i++) {
        // This logic is used to remove the keys ( All Indicators and Top 5) from the object
        let mainObj = Object.keys(data.Gender[genderLoop[i]])
          .filter(
            (objKey) =>
              objKey !== "All Indicators" &&
              objKey !== "Top 5" &&
              objKey !== "Top 3"
          )
          .reduce((newObj, key) => {
            newObj[key] = data.Gender[genderLoop[i]][key];
            return newObj;
          }, {});

        let obj = mainObj;

        const values = Object.values(obj);
        const sum = values.reduce((accumulator, value) => {
          return accumulator + value;
        }, 0);

        //console.log("innergenderLoopTake", sum);
        genderArrObjeWise.push(sum);
        //console.log("finalArr", genderArrObjeWise);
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
        genderSlicedArr.push(numObj);
      }
      // //console.log(
      //   "genderSlicedArr",
      //   genderLoop,
      //   genderArrObjeWise,
      //   genderSlicedArr
      // );
      let allPercent = genderArrObjeWise.reduce((accumulator, value) => {
        return accumulator + value;
      }, 0);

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
      let finalGenderArr = [];
      for (let i = 0; i < genderLoop.length; i++) {
        let sumObj = {};
        sumObj["percent"] = sum(genderSlicedArr[i].percent);
        sumObj["number"] = sum(genderSlicedArr[i].number);
        finalGenderArr.push({
          gender: genderLoop[i],
          // total: Math.round((genderArrObjeWise[i] / allPercent) * 100),
          total: sumObj,
          topData: genderSlicedArr[i],
        });
      }
      setGenderData(finalGenderArr);
    }
  };

  const htmlToImageConvert = () => {
    toPng(elementRef.current, { cacheBust: false })
      .then((dataUrl) => {
        const link = document.createElement("a");
        link.download = "genderGroup.png";
        link.href = dataUrl;
        link.click();
      })
      .catch((err) => {
        console.log(err);
      });
  };

  return (
    <>
      <div ref={elementRef} className="mapdivholder">
        <div className="row py20">
          <div className="col-12">
            <Card className="text-left progressbarcardsdiv">
              <Card.Header>
                {t("TOP CHALLENGES FACED BY EACH GENDERS")}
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
                          genderDropDownVal == 3
                            ? "Top 3 challenges"
                            : genderDropDownVal == 5
                            ? "Top 5 challenges"
                            : genderDropDownVal == 10
                            ? "Top 10 challenges"
                            : "Challenges"
                        } faced by each genders icon`
                      )
                    )}
                  >
                    <i className="fas fa-info-circle"></i>
                  </OverlayTrigger>
                </div>
                <div className="chaldropdiv disaggreationDropdown">
                  <Dropdown>
                    <Dropdown.Toggle variant="success" id="dropdown-map">
                      {genderDropDownVal == ""
                        ? t("See all")
                        : genderDropDownVal == 3
                        ? t("Top 3")
                        : genderDropDownVal == 5
                        ? t("Top 5")
                        : genderDropDownVal == 10
                        ? t("Top 10")
                        : t("See all")}
                    </Dropdown.Toggle>

                    <Dropdown.Menu>
                      <Dropdown.Item
                        value="3"
                        onClick={(e) => {
                          genderData(ageAndGenderMasterData, 3);
                          setGenderDropDownVal(3);
                        }}
                      >
                        Top 3
                      </Dropdown.Item>
                      <Dropdown.Item
                        onClick={() => {
                          genderData(ageAndGenderMasterData, 5);
                          setGenderDropDownVal(5);
                        }}
                      >
                        Top 5
                      </Dropdown.Item>
                      <Dropdown.Item
                        onClick={() => {
                          genderData(ageAndGenderMasterData, 10);
                          setGenderDropDownVal(10);
                        }}
                      >
                        Top 10
                      </Dropdown.Item>
                      <Dropdown.Item
                        onClick={() => {
                          genderData(ageAndGenderMasterData, "All");
                          setGenderDropDownVal("All");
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
                  <div className="row">
                    {showGenderData && showGenderData.length > 0 ? (
                      showGenderData.map((ele, index) => {
                        return (
                          <>
                            <div
                              className={
                                showGenderData.length == 2
                                  ? "genderCard col-6 col-md-6 col-lg-6 col-xl-6"
                                  : showGenderData.length == 3
                                  ? "genderCard col-4 col-md-4 col-lg-4 col-xl-4"
                                  : showGenderData.length == 4
                                  ? "genderCard col-3 col-md-6 col-lg-6 col-xl-3"
                                  : "genderCard co-3 col-md-6 col-lg-6 col-xl-3"
                              }
                            >
                              {/* add class here */}
                              <div
                                className={`challengesinglediv ${
                                  maleArr.includes(ele.gender)
                                    ? "male"
                                    : transManArr.includes(ele.gender)
                                    ? "Transgender Man"
                                    : femaleArr.includes(ele.gender)
                                    ? "female"
                                    : transFemaleArr.includes(ele.gender)
                                    ? "Transgender Woman"
                                    : preferNotArr.includes(ele.gender)
                                    ? "prefer-not"
                                    : ""
                                }`}
                              >
                                <div className="headersection">
                                  <div className="row">
                                    <div className="col-8 vertcent">
                                      {/* <i class="fas fa-male chalgendericon"></i> */}
                                      {
                                        // ele.gender == "Male"  || ele.gender == "Man"  || ele.gender == "Men"?
                                        // <i className="fas fa-male chalgendericon"></i>:
                                        // ele.gender == "Female" || ele.gender == "Women" || ele.gender == "Woman"?
                                        // <i className="fas fa-female chalgendericon"></i>:
                                        // ele.gender == "Trans Man" || ele.gender == "Cis man" || ele.gender == "Cis Man"  ?
                                        // <img src="/uatdashboardplus/static/media/malefemalepic_prev_ui.825a26e0.png" alt="gallary" className="h-50px"></img>:
                                        // ele.gender == "Trans Woman" || ele.gender == "Cis Woman" || ele.gender == "Cis woman"  ?
                                        // <img src="/uatdashboardplus/static/media/malefemalepic_prev_ui.825a26e0.png" alt="gallary" className="h-50px"></img>:""

                                        maleArr.includes(ele.gender) ? (
                                          <i className="fas fa-male chalgendericon"></i>
                                        ) : femaleArr.includes(ele.gender) ? (
                                          <i className="fas fa-female chalgendericon"></i>
                                        ) : transManArr.includes(ele.gender) ? (
                                          <img
                                            src={require("../../../assets/images/icons/malefemalepic_prev_ui.png")}
                                            alt="gallary"
                                            className="h-50px"
                                          ></img>
                                        ) : transFemaleArr.includes(
                                            ele.gender
                                          ) ? (
                                          <img
                                            src={require("../../../assets/images/icons/malefemalepic_prev_ui.png")}
                                            alt="gallary"
                                            className="h-50px"
                                          ></img>
                                        ) : (
                                          ""
                                        )
                                      }
                                      <p className="gendertitle">
                                        {t(ele.gender)}
                                      </p>
                                    </div>
                                    <div
                                      className={
                                        genderDropDownVal == "All"
                                          ? "col-4 vertcent justify-content-end textRight genderNumber"
                                          : "col-4 vertcent justify-content-end textRight"
                                      }
                                    >
                                      <p className="gendertitle ml-0px">
                                        {genderDropDownVal == "All" &&
                                        !isNaN(ele.total.percent)
                                          ? `${ele.total.number} (100%)`
                                          : isNaN(ele.total.percent)
                                          ? "NA"
                                          : ele.total.percent > 100
                                          ? 100
                                          : ` ${ele.total.number} (${ele.total.percent}%)`}
                                      </p>
                                    </div>
                                  </div>
                                </div>
                                <div className="progressbarsection">
                                  {Object.keys(ele.topData.percent).length >
                                  0 ? (
                                    Object.keys(ele.topData.percent).map(
                                      (el, i) => {
                                        return (
                                          <>
                                            <div
                                              className="row indprogressdiv"
                                              style={{ minHeight: "75px" }}
                                            >
                                              <div
                                                className={
                                                  showGenderData.length == 2
                                                    ? "col-9"
                                                    : showGenderData.length == 3
                                                    ? "col-8"
                                                    : showGenderData.length >= 4
                                                    ? "col-7"
                                                    : "col-9"
                                                }
                                              >
                                                <p className="w-100 mb-0">
                                                  <ProgressBar
                                                    key={
                                                      ele.topData.percent[el]
                                                    }
                                                  >
                                                    <ProgressBar
                                                      variant="chartblue"
                                                      now={
                                                        ele.topData.percent[el]
                                                      }
                                                      key={1}
                                                    />
                                                    <ProgressBar
                                                      variant="chartwhite"
                                                      now={
                                                        100 -
                                                        +ele.topData.percent[el]
                                                      }
                                                      key={2}
                                                    />
                                                  </ProgressBar>
                                                </p>
                                              </div>
                                              <div
                                                className={
                                                  showGenderData.length == 2
                                                    ? "col-3"
                                                    : showGenderData.length == 3
                                                    ? "col-4"
                                                    : showGenderData.length >= 4
                                                    ? "col-5"
                                                    : "col-3"
                                                }
                                              >
                                                {" "}
                                                <p className="gendertitle ml-0px text-right">
                                                  {isNaN(
                                                    ele.topData.percent[el]
                                                  ) == true
                                                    ? " - "
                                                    : `${ele.topData.number[el]} (${ele.topData.percent[el]})%`}
                                                </p>
                                              </div>
                                              <div className="col-12">
                                                <p className="progressbartitlegrey">
                                                  {t(el)}
                                                </p>
                                              </div>
                                            </div>
                                          </>
                                        );
                                      }
                                    )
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
    </>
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
})(GenderGroup);
