import React, { useEffect, useState, useRef } from "react";
import Card from "react-bootstrap/Card";
import OverlayTrigger from "react-bootstrap/OverlayTrigger";
import Tooltip from "react-bootstrap/Tooltip";
import { useTranslation } from "react-i18next";
import Dropdown from "react-bootstrap/Dropdown";
import ChartComponent from "../../../components/highcharts/ChartComponent";
import API from "../../../services";
import * as URL from "../../../services/urls";
import {
  setDemoGrpahicsData,
  setImageURL,
  setResetFilterFunction,
} from "../../../actions";
import { connect, useDispatch, useSelector } from "react-redux";
import Chartloader from "./Chartloader";
import { Alert } from "reactstrap";
import { toPng } from "html-to-image";
import * as htmlToImage from "html-to-image";
import { DashboardOverviewPageUtils } from "../Utils/DashboardOverviewPageUtils";

const renderTooltip = (props) => (
  <Tooltip id="button-tooltip" {...props}>
    {props}
  </Tooltip>
);

function Demographics({ data, resetFilterReducer, setResetFilterFunction }) {
  const refContainer = useRef();
  const elementRef = useRef(null);
  const [t] = useTranslation();
  const [filterMenu, setFilterMenu] = useState("All Indicators");
  const [showOverAllAgeData, setOverAllAgeData] = useState([]);
  const [showOverAllMasterAgeData, setOverAllMasterAgeData] = useState(null);
  const [showOverAllGenderData, setOverAllGenderData] = useState([]);
  const [showOverAllPieChartrData, setOverAllPieCharData] = useState([]);
  const [showOverAllFilterAgeData, setOverAllFilterAgeData] = useState([]);
  const [showOverAllFilterGenderData, setOverAllFilterGenderData] = useState(
    []
  );
  const [showOverAllFilterPieChartrData, setOverAllFilterPieCharData] =
    useState([]);
  const [ageAndGenderMasterData, setAgeAndGenderMasterData] = useState([]);
  const [updateAgeChart, setUpdateAgeChart] = useState("percent");
  const [updateGenderChart, setUpdateGenderChart] = useState("percent");
  const [updatePieChart, setUpdatePieChart] = useState("percent");
  const [showGenderData, setGenderData] = useState([]);
  const [showUserData, setUserData] = useState([]);
  const [showAgeData, setAgeData] = useState([]);
  const [indicatorList, setIndicatorList] = useState([]);
  const [legendList, setLegendList] = useState([]);
  const [loading, setLoading] = useState(false);
  const [width, setWidth] = useState();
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
  const dispatch = useDispatch();
  const serviceIndList = useSelector((state) => state.serviceIndicatorList);

  useEffect(() => {
    if (Object.keys(data).length > 0) {
      if (Object.keys(serviceIndList).length > 0) {
        let dataArr = [];
        let legendsArr = Object.keys(serviceIndList.serviceWiseLineChart);
        let obj = [
          { name: t("All Indicators") },
          { name: t("Top 3") },
          { name: t("Top 5") },
          // {"name":"Top 10"},
        ];
        legendsArr &&
          legendsArr.length > 0 &&
          legendsArr.forEach((ele, index) => {
            if (index <= legendsArr.length - 1) {
              dataArr.push({
                name: t(ele),
              });
            }
          });

        setLegendList([...dataArr]);
        setIndicatorList([...obj, ...dataArr]);
      }
      let topIndicator = {
        top_three_indicator: Object.keys(
          serviceIndList.serviceWiseLineChart
        ).slice(0, 3),
        top_five_indicator: Object.keys(
          serviceIndList.serviceWiseLineChart
        ).slice(0, 5),
      };
      data = {
        ...data,
        getAge: true,
        getGender: true,
        getKP: true,
        topIndicator: topIndicator,
      };
      let oReqCountryDataAge =
        DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getIndicatorWiseDemographicsByCommunityId
        )
          ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
              URL.getIndicatorWiseDemographicsByCommunityId
            )
          : API.post(URL.getIndicatorWiseDemographicsByCommunityId, data);

      setLoading(true);
      Promise.all([oReqCountryDataAge]).then(([oCountryDataAgeRes]) => {
        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getIndicatorWiseDemographicsByCommunityId
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getIndicatorWiseDemographicsByCommunityId,
            oCountryDataAgeRes,
            data
          );

        let demographicRes = oCountryDataAgeRes.data.data;
        let countryDataAgeResponse;
        if (
          demographicRes.hasOwnProperty(
            "getIndicatorWiseDemographicsByCommunityId"
          )
        ) {
          countryDataAgeResponse =
            demographicRes.getIndicatorWiseDemographicsByCommunityIdData
              .getIndicatorWiseDemographicsByCommunityId;
        } else if (
          !oCountryDataAgeRes.hasOwnProperty(
            "getIndicatorWiseDemographicsByCommunityIdData"
          ) &&
          oCountryDataAgeRes.hasOwnProperty(
            "getIndicatorWiseDemographicsByCommunityIdData"
          )
        ) {
          countryDataAgeResponse =
            demographicRes.getIndicatorWiseDemographicsByCommunityIdData;
        } else if (
          !oCountryDataAgeRes.hasOwnProperty(
            "getIndicatorWiseDemographicsByCommunityIdData"
          ) &&
          !oCountryDataAgeRes.hasOwnProperty(
            "getIndicatorWiseDemographicsByCommunityIdData"
          )
        ) {
          countryDataAgeResponse = demographicRes;
        } else {
          countryDataAgeResponse = [];
        }

        if (
          countryDataAgeResponse &&
          Object.keys(countryDataAgeResponse).length > 0
        ) {
          dispatch(setDemoGrpahicsData(countryDataAgeResponse));
          userTypeCall(countryDataAgeResponse, 3);
          setAgeAndGenderMasterData(countryDataAgeResponse);
          overAllDataCall(countryDataAgeResponse.Age, serviceIndList);
          overAllPopulationDataCall(
            countryDataAgeResponse.userTypeIndicator,
            serviceIndList
          );
          pieChart(countryDataAgeResponse.Gender, serviceIndList);
          setLoading(false);
        }
      });
    }
  }, [data]);

  useEffect(() => {
    if (resetFilterReducer) {
      setFilterMenu(t("All Indicators"));
      setResetFilterFunction(false);
    }
  }, [resetFilterReducer]);

  let userTypeCall = (data, flag) => {
    let chartArr = [];

    if (Object.keys(data.userTypeIndicator).length > 0) {
      let userLoop = Object.keys(data.userTypeIndicator);

      let userSlicedArr = [];
      for (let i = 0; i < userLoop.length; i++) {
        let agrArrObjeWise = [];
        let obj = data.userTypeIndicator[userLoop[i]];

        const values = Object.values(obj);
        const sum = values.reduce((accumulator, value) => {
          return accumulator + value;
        }, 0);

        agrArrObjeWise.push(sum);

        let sliced = Object.keys(data.userTypeIndicator[userLoop[i]])
          .slice(
            0,
            flag == 3
              ? 3
              : flag == 5
              ? 5
              : Object.keys(data.userTypeIndicator).length
          )
          .reduce((result, key) => {
            result[key] = Math.round(
              (data.userTypeIndicator[userLoop[i]][key] / sum) * 100
            );

            if (isNaN(result[key])) {
              result[key] = 0;
            }

            return result;
          }, {});

        userSlicedArr.push({
          label: userLoop[i],
          percent: sliced,
        });
      }
      setUserData(userSlicedArr);
    }
  };

  let genderData = (data, flag) => {
    setGenderData([]);
    let genderLoop = Object.keys(data.Gender);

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

      //console.log("innergenderLoopTake", sum);
      genderArrObjeWise.push(sum);
      //console.log("finalArr", genderArrObjeWise);

      let sliced = Object.keys(data.Gender[genderLoop[i]])
        .slice(
          0,
          flag == 3
            ? 3
            : flag == 5
            ? 5
            : flag == 10
            ? 10
            : flag == "All"
            ? Object.keys(data.Gender[genderLoop[i]]).length
            : Object.keys(data.Gender[genderLoop[i]]).length
        )
        .reduce((result, key) => {
          result[key] = Math.round(
            (data.Gender[genderLoop[i]][key] / sum) * 100
          );

          return result;
        }, {});

      genderSlicedArr.push(sliced);
    }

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
      finalGenderArr.push({
        gender: genderLoop[i],
        // total: Math.round((genderArrObjeWise[i] / allPercent) * 100),
        total: sum(genderSlicedArr[i]),
        topData: genderSlicedArr[i],
      });
    }
    setGenderData(finalGenderArr);
  };

  let overAllDataCall = (data, masterData) => {
    setOverAllMasterAgeData(data);
    setOverAllAgeData([]);
    setOverAllFilterAgeData([]);

    let ageLoop = Object.keys(data);
    let ageArrObjeWise = [];
    let percentArr = [];
    let finalArr = [];

    for (let i = 0; i < ageLoop.length; i++) {
      let obj = data[ageLoop[i]];
      const values = Object.values(obj);
      // console.log("values>>", values)
      const sum = values.reduce((accumulator, value) => {
        return accumulator + value;
      }, 0);
      ageArrObjeWise.push(sum);
      // below code is used to check the top 3 filter data from line chart legends array
    }

    let totalArr = ageArrObjeWise.reduce((accumulator, value) => {
      return accumulator + value;
    }, 0);

    ageArrObjeWise.forEach((ele) => {
      let percentNumber =
        totalArr == 0 ? 0 : Math.round((ele / totalArr) * 100);
      percentArr.push(percentNumber);
    });

    let obj = {
      keys: ageLoop,
      numberArr: ageArrObjeWise,
      percentArr: percentArr,
    };
    finalArr.push(obj);
    if (finalArr[0].keys.length > 0) {
      setOverAllAgeData([...finalArr]);
    } else {
      setOverAllAgeData([]);
    }

    let d1 = Object.keys(masterData.serviceWiseLineChart || {});
    // console.log("d1",d1)
    let topThreeLinechartkey = [...d1, "All Indicators", "Top 3", "Top 5"];
    let filterArr = [];
    let percentFilterArr = [];
    let filteredData = [];

    for (let i = 0; i < ageLoop.length; i++) {
      let obj = data[ageLoop[i]];
      let values = Object.values(obj);
      for (let k = 0; k < topThreeLinechartkey.length; k++) {
        filterArr = [];
        percentFilterArr = [];

        let d = Object.keys(obj)
          .filter(
            (key) => key.toLowerCase() == topThreeLinechartkey[k].toLowerCase()
          )
          .reduce((cur, key) => {
            return Object.assign(cur, { [ageLoop[i]]: { [key]: obj[key] } });
          }, {});

        const sum = values.reduce((accumulator, value) => {
          return accumulator + value;
        }, 0);

        if (Object.keys(d).length > 0) {
          // console.log("inside2")
          filterArr.push(Object.values(d[ageLoop[i]])[0]);

          if (Object.values(d[ageLoop[i]])[0] == 0 && sum == 0) {
            percentFilterArr.push(0);
          } else {
            percentFilterArr.push(
              Math.round((Object.values(d[ageLoop[i]])[0] / sum) * 100)
            );
          }

          let fileterObj = {
            keys: ageLoop[i],
            lineChartKey: topThreeLinechartkey[k],
            numberArr: filterArr,
            percentArr: percentFilterArr,
          };
          // console.log("filterArr", fileterObj);
          filteredData.push(fileterObj);
        }
        //console.log("indicator", d);
      }
    }
    setOverAllFilterAgeData([...filteredData]);
  };

  let overAllPopulationDataCall = (data, masterData) => {
    setOverAllGenderData([]);
    setOverAllFilterGenderData([]);

    if (Object.keys(data).length > 0) {
      let ageLoop = Object.keys(data);
      let ageArrObjeWise = [];
      let percentArr = [];
      let finalArr = [];

      for (let i = 0; i < ageLoop.length; i++) {
        let obj = data[ageLoop[i]];
        const values = Object.values(obj);
        const sum = values.reduce((accumulator, value) => {
          return accumulator + value;
        }, 0);
        ageArrObjeWise.push(sum);
      }

      let totalArr = ageArrObjeWise.reduce((accumulator, value) => {
        return accumulator + value;
      }, 0);

      ageArrObjeWise.forEach((ele) => {
        let percentNumber =
          totalArr == 0 || ele == 0 ? 0 : Math.round((ele / totalArr) * 100);
        percentArr.push(percentNumber);
      });

      let obj = {
        keys: ageLoop,
        numberArr: ageArrObjeWise,
        percentArr: percentArr,
      };
      finalArr.push(obj);
      //console.log("allAge", ageArrObjeWise, totalArr, percentArr, obj);
      setOverAllGenderData([...finalArr]);

      let d1 = Object.keys(masterData.serviceWiseLineChart || {});
      let topThreeLinechartkey = [...d1, "All Indicators", "Top 3", "Top 5"];

      let filterArr = [];
      let percentFilterArr = [];
      let filteredData = [];

      for (let i = 0; i < ageLoop.length; i++) {
        // filterArr = []
        // percentFilterArr = []

        // segregate the top 3 logic here

        let obj = data[ageLoop[i]];
        let values = Object.values(obj);

        for (let k = 0; k < topThreeLinechartkey.length; k++) {
          filterArr = [];
          percentFilterArr = [];
          let d = Object.keys(obj)
            .filter(
              (key) =>
                key.toLowerCase() == topThreeLinechartkey[k].toLowerCase()
            )
            .reduce((cur, key) => {
              return Object.assign(cur, { [ageLoop[i]]: { [key]: obj[key] } });
            }, {});

          const sum = values.reduce((accumulator, value) => {
            return accumulator + value;
          }, 0);

          if (Object.keys(d).length > 0) {
            filterArr.push(Object.values(d[ageLoop[i]])[0]);

            if (Object.values(d[ageLoop[i]])[0] == 0 && sum == 0) {
              percentFilterArr.push(0);
            } else {
              percentFilterArr.push(
                Math.round((Object.values(d[ageLoop[i]])[0] / sum) * 100)
              );
            }

            let fileterObj = {
              keys: ageLoop[i],
              lineChartKey: topThreeLinechartkey[k],
              numberArr: filterArr,
              percentArr: percentFilterArr,
            };
            //console.log("filterArr", fileterObj);
            filteredData.push(fileterObj);
          }
        }
      }

      //console.log("filterGenderData", filteredData);
      setOverAllFilterGenderData([...filteredData]);
    }
  };

  let pieChart = (data, masterData) => {
    setOverAllPieCharData([]);
    setOverAllFilterPieCharData([]);

    let genderLoop = Object.keys(data);
    // console.log("genderLoop", genderLoop);
    // console.log("genderInnerLoop1", data.Gender[genderLoop[0]]);

    let genderArrObjeWise = [];
    let finalArr = [];

    for (let i = 0; i < genderLoop.length; i++) {
      let obj = data[genderLoop[i]];
      //console.log("genderobj", obj);
      const values = Object.values(obj);
      const sum = values.reduce((accumulator, value) => {
        return accumulator + value;
      }, 0);

      genderArrObjeWise.push(sum);
    }

    let totalArr = genderArrObjeWise.reduce((accumulator, value) => {
      return accumulator + value;
    }, 0);
    //console.log("finalGenderArrPie", genderLoop, genderArrObjeWise, totalArr);

    genderLoop.forEach((item, index) => {
      finalArr.push({
        gender: item,
        numberArr: genderArrObjeWise[index],
        percentArr:
          totalArr == 0
            ? 0
            : Math.round((genderArrObjeWise[index] / totalArr) * 100),
      });
    });

    //console.log("genderLoopnew", finalArr);
    setOverAllPieCharData([...finalArr]);

    let d1 = Object.keys(masterData.serviceWiseLineChart || {});
    let topThreeLinechartkey = [...d1, "All Indicators", "Top 3", "Top 5"];

    let filterArr = [];
    let percentFilterArr = [];
    let filteredData = [];

    for (let i = 0; i < genderLoop.length; i++) {
      // filterArr = []
      // percentFilterArr = []

      // segregate the top 3 logic here

      let obj = data[genderLoop[i]];
      let values = Object.values(obj);

      for (let k = 0; k < topThreeLinechartkey.length; k++) {
        filterArr = [];
        percentFilterArr = [];

        let d = Object.keys(obj)
          .filter((key) => key == topThreeLinechartkey[k])
          .reduce((cur, key) => {
            return Object.assign(cur, { [genderLoop[i]]: { [key]: obj[key] } });
          }, {});

        const sum = values.reduce((accumulator, value) => {
          return accumulator + value;
        }, 0);

        if (Object.keys(d).length > 0) {
          filterArr.push(Object.values(d[genderLoop[i]])[0]);
          if (Object.values(d[genderLoop[i]])[0] == 0 && sum == 0) {
            percentFilterArr.push(0);
          } else {
            percentFilterArr.push(
              Math.round((Object.values(d[genderLoop[i]])[0] / sum) * 100)
            );
          }

          let fileterObj = {
            keys: genderLoop[i],
            lineChartKey: topThreeLinechartkey[k],
            numberArr: filterArr,
            percentArr: percentFilterArr,
          };
          filteredData.push(fileterObj);
        }
      }
    }

    //console.log("filterGenderData", filteredData);
    setOverAllFilterPieCharData([...filteredData]);
  };

  let ageDataCall = (data, flag) => {
    setAgeData([]);
    let ageLoop = Object.keys(data.Age);
    // console.log("genderLoop", genderLoop);
    // console.log("genderInnerLoop1", data.Gender[genderLoop[0]]);

    let ageArrObjeWise = [];
    let ageSlicedArr = [];
    // code to fetch first three properties from object
    const sliced = Object.keys(data.Age[ageLoop[0]])
      .slice(0, 3)
      .reduce((result, key) => {
        result[key] = data.Age[ageLoop[0]][key];

        return result;
      }, {});

    for (let i = 0; i < ageLoop.length; i++) {
      let obj = data.Age[ageLoop[i]];
      // console.log("genderobj", obj);

      const values = Object.values(obj);
      const sum = values.reduce((accumulator, value) => {
        return accumulator + value;
      }, 0);

      //console.log("innerageLoopTake", sum);
      ageArrObjeWise.push(sum);

      let sliced = Object.keys(data.Age[ageLoop[i]])
        .slice(
          0,
          flag == 3
            ? 3
            : flag == 5
            ? 5
            : flag == 10
            ? 10
            : flag == "All"
            ? Object.keys(data.Age[ageLoop[i]]).length
            : Object.keys(data.Age[ageLoop[i]]).length
        )
        .reduce((result, key) => {
          result[key] = Math.round((data.Age[ageLoop[i]][key] / sum) * 100);

          return result;
        }, {});

      ageSlicedArr.push(sliced);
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
      finalAgeArr.push({
        age: ageLoop[i],

        // total: Math.round((ageArrObjeWise[i] / allPercent) * 100),
        total: sum(ageSlicedArr[i]),
        topData: ageSlicedArr[i],
      });
    }
    //console.log("finalAgeArr", finalAgeArr);
    setAgeData(finalAgeArr);
  };

  const topSelectedData = (setData) => {
    // To take the unqiue keys from array.
    let uniqueKeys = [...new Set(setData.map((item) => item.keys))];

    let topSelectedIndicatorObj = [];

    // To create the neccessary format of object
    const createObj = (arrObj) => {
      let sumOftopselected = arrObj.reduce(function (acc, obj) {
        return acc + obj.numberArr[0];
      }, 0);
      let obj = {};
      obj.keys = arrObj[0].keys;
      obj.lineChartKeys = [
        ...new Set(arrObj.map((item) => item.lineChartKey)),
      ].join(", ");
      obj.numberArr = [sumOftopselected];
      topSelectedIndicatorObj = [...topSelectedIndicatorObj, obj];
    };

    uniqueKeys &&
      uniqueKeys.forEach((keyVal) => {
        //console.log(keyVal);
        let newObj = [];
        setData &&
          setData.filter((values) => {
            if (values.keys === keyVal) {
              // newObj.push(values)
              newObj = [...newObj, values];
            }
          });
        //  console.log("newObj",newObj)
        createObj(newObj);
      });

    if (uniqueKeys.length === topSelectedIndicatorObj.length) {
      let total = topSelectedIndicatorObj.reduce(function (acc, obj) {
        return acc + obj.numberArr[0];
      }, 0);
      topSelectedIndicatorObj.forEach((getObj) => {
        let getPercent = (getObj.numberArr[0] / total) * 100;
        getObj.percentArr = [Math.round(getPercent)];
      });
    }

    return topSelectedIndicatorObj;
  };

  const disaggbyageCall = (
    data,
    flag,
    type,
    filterData,
    filterFlag = filterMenu,
    indicatorList
  ) => {
    let numArr1 = [];
    let percentArr2 = [];
    let finalArr = [];
    let getData;
    let tooltipName = "";

    // below conde is used to filter data based on selection of dropdown (top 3/ top 5)
    let fData = filterData.filter((key) => key.lineChartKey == filterFlag);

    // console.log("indicatorList>>>", indicatorList);

    fData.forEach((item) => {
      numArr1.push(item.numberArr[0]);
    });

    // console.log("fData", fData)

    const initialValue = 0;
    const sumOfNumberArr1 = numArr1.reduce(
      (accumulator, currentValue) => accumulator + currentValue,
      initialValue
    );
    fData.forEach((item) => {
      let num =
        sumOfNumberArr1 == 0
          ? 0
          : Math.round((item.numberArr[0] / sumOfNumberArr1) * 100);
      percentArr2.push(num);
    });

    finalArr.push({
      key: "Self stigma",
      numberArr: numArr1,
      percentArr: percentArr2,
    });
    getData = finalArr;

    if (data.length > 0 || filterData.length > 0) {
      let translatedArr = data[0].keys.map((ele) => {
        return t(ele);
      });

      let toolTiplistFormat = legendList.slice(
        0,
        filterFlag == "Top 3" ? 3 : filterFlag == "Top 5" ? 5 : 5
      ); //tooltipName.trim().split(",");
      let separateList = "<ul>";
      toolTiplistFormat.forEach((value) => {
        separateList += `<li>${value.name}</li>`;
      });
      separateList += "</ul>";

      const disaggbyage = {
        chart: {
          type: type,
          width: 280,
          marginTop: 5,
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
        legend: {
          enabled: false,
        },
        exporting: {
          enabled: false,
        },
        xAxis: {
          categories: translatedArr,
          crosshair: true,
        },
        yAxis: {
          min: 0,
          title: {
            text: "",
          },
          labels: {
            format: flag == "percent" ? "{value}%" : "{value}",
          },
        },
        tooltip: {
          headerFormat:
            '<span style="font-size:10px">{point.key}</span><table>',
          pointFormat:
            '<tr style="background:transparent"><td style="padding:0;background:transparent;color:#000000">{series.name}: </td>' +
            `<td style="padding:0;background:transparent;color:#000000"><b>  {point.y} ${
              flag == "percent" ? "%" : ""
            }</b></td></tr>`,
          footerFormat: "</table>",
          shared: true,
          useHTML: true,
        },
        plotOptions: {
          column: {
            colorByPoint: true,
            pointPadding: 0.2,
            borderWidth: 0,
            dataLabels: {
              enabled: true,
              format: flag == "percent" ? "{point.y}%" : "{point.y}",
            },
          },
          bar: {
            dataLabels: {
              enabled: true,
              format: flag == "percent" ? "{point.y}%" : "{point.y}",
            },
          },
        },
        series: [
          {
            name:
              filterFlag == "Top 3" ||
              filterFlag == "Top 5" ||
              filterFlag == "Top 10"
                ? separateList
                : filterFlag,
            colors: ["#4D9DE0", "#F13452", "#3452F1", "#ED7D31", "#426A5A"],
            data:
              flag == "percent" ? getData[0].percentArr : getData[0].numberArr,
          },
        ],

        responsive: {
          rules: [
            {
              condition: {
                maxWidth: 300,
              },
              chartOptions: {
                legend: {
                  align: "center",
                  verticalAlign: "bottom",
                  layout: "horizontal",
                },
                yAxis: {
                  labels: {
                    align: type === "bar" ? "center" : "left",
                    x: 0,
                    y: type === "bar" ? 10 : -5,
                  },
                  title: {
                    text: null,
                  },
                },
                subtitle: {
                  text: null,
                },
                credits: {
                  enabled: false,
                },
              },
            },
          ],
        },
      };

      return disaggbyage;
    }
  };

  const disaggbyPiechart = (
    data,
    flag,
    filterData,
    filterFlag = filterMenu,
    indicatorList
  ) => {
    let pieArr = [];
    let tooltipName = "";
    let fData = filterData.filter((key) => key.lineChartKey == filterFlag);
    let numArr1 = [];
    let percentArr2 = [];
    let name = "";
    // console.log("piechartFdata",fData)

    fData.forEach((item) => {
      numArr1.push(item.numberArr[0]);
    });

    const initialValue = 0;
    const sumOfNumberArr1 = numArr1.reduce(
      (accumulator, currentValue) => accumulator + currentValue,
      initialValue
    );

    fData.forEach((item) => {
      let num = Math.round((item.numberArr[0] / sumOfNumberArr1) * 100);
      percentArr2.push(num);
    });

    fData.forEach((item) => {
      pieArr.push({
        name: t(item.keys),
        y:
          sumOfNumberArr1 == 0
            ? 0
            : Math.round((item.numberArr[0] / sumOfNumberArr1) * 100),
        number: item.numberArr[0],
      });
    });

    // console.log("piechart", pieArr);

    let toolTiplistFormat = legendList.slice(
      0,
      filterFlag == "Top 3" ? 3 : filterFlag == "Top 5" ? 5 : 5
    ); //tooltipName.trim().split(",");
    let separateList = "<ul>";
    toolTiplistFormat.forEach((value) => {
      separateList += `<li>${value.name}</li>`;
    });
    separateList += "</ul>";

    const disaggbygender = {
      chart: {
        plotBackgroundColor: null,
        plotBorderWidth: null,
        plotShadow: false,
        type: "pie",
        width: 330,
      },
      title: {
        text: "",
        align: "left",
      },
      credits: {
        enabled: false,
      },
      exporting: {
        enabled: false,
      },
      // tooltip: {
      //   pointFormat: "{series.name}: <b>{point.percentage:.1f}%</b>",
      // },
      tooltip: {
        headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
        pointFormat:
          '<tr style="background:transparent"><td style="padding:0;background:transparent;color:#000000">{series.name}: </td>' +
          `<td style="padding:0;background:transparent;color:#000000"><b>  ${
            flag == "percent" ? `{point.percentage:.1f}%` : `{point.number}`
          }</b></td></tr>`,
        footerFormat: "</table>",
        shared: true,
        useHTML: true,
      },
      accessibility: {
        point: {
          valueSuffix: "%",
        },
      },
      plotOptions: {
        pie: {
          allowPointSelect: true,
          cursor: "pointer",
          colors: maleArr.includes(data[0].gender)
            ? ["#4D9DE0", "#F13452", "#3452F1", "#ED7D31", "#426A5A"]
            : ["#F13452", "#4D9DE0", "#3452F1", "#ED7D31", "#426A5A"],
          dataLabels: {
            allowOverlap: true,
            enabled: true,
            format:
              flag == "percent" ? `{point.percentage:.1f}%` : `{point.number}`,
            distance: -50,
            filter: {
              property: "percentage",
              operator: ">",
              value: 2,
            },
          },
          showInLegend: true,
        },
      },
      series: [
        {
          name:
            filterFlag == "Top 3" ||
            filterFlag == "Top 5" ||
            filterFlag == "Top 10"
              ? separateList
              : filterFlag,
          // data: [
          //   { name: "Male", y: 45 },
          //   { name: "Female", y: 25 },
          //   { name: "Transman", y: 20 },
          //   { name: "Transwoman", y: 10 },
          // ],
          data: [...pieArr],
        },
      ],
    };

    return disaggbygender;
  };

  // useEffect(() => {

  //     const width = refContainer.current.offsetWidth;
  //     setWidth(width);
  //     console.log(width, "width here");
  // }, [width])
  const htmlToImageConvert = () => {
    toPng(elementRef.current, { cacheBust: false })
      .then((dataUrl) => {
        const link = document.createElement("a");
        link.download = "demoGraphics.png";
        link.href = dataUrl;
        link.click();
      })
      .catch((err) => {
        console.log(err);
      });
  };

  return (
    <div ref={elementRef} className="mapdivholder disaggdivsection">
      <div className="row py20">
        <div className="col-12">
          <Card className="text-left progressbarcardsdiv">
            <Card.Header>
              {t("TOTAL CHALLENGES BY DISAGGREATION")}
              <div className="tooltipdivmain leftalign">
                <i
                  class="fa fa-download mr-2 cursor-pointer"
                  onClick={htmlToImageConvert}
                ></i>
                <OverlayTrigger
                  placement="bottom"
                  delay={{ show: 250, hide: 400 }}
                  overlay={renderTooltip(
                    t("Total challenges disaggreation icon")
                  )}
                >
                  <i className="fas fa-info-circle"></i>
                </OverlayTrigger>
              </div>
              <div className="chaldropdiv">
                <Dropdown>
                  <Dropdown.Toggle variant="success" id="dropdown-map">
                    {filterMenu}
                  </Dropdown.Toggle>

                  <Dropdown.Menu>
                    {indicatorList &&
                      indicatorList.length > 0 &&
                      indicatorList.map((ele) => {
                        return (
                          <Dropdown.Item
                            value={ele.name}
                            onClick={(e) => {
                              setFilterMenu(t(ele.name));
                            }}
                          >
                            {" "}
                            {ele.name}{" "}
                          </Dropdown.Item>
                        );
                      })}
                    {/* <Dropdown.Item value="3" onClick={(e) => {}} > Treatment counseling not provided </Dropdown.Item>
                              <Dropdown.Item value="3" onClick={(e) => {}} > Stigma at Community Level</Dropdown.Item>
                              <Dropdown.Item value="Self stigma" onClick={(e) => {setFilterMenu("Self stigma")}} > Self stigma</Dropdown.Item>
                              <Dropdown.Item value=t("See all") onClick={(e) => {setFilterMenu(t("See all"))}} > See All</Dropdown.Item> */}
                  </Dropdown.Menu>
                </Dropdown>
              </div>
            </Card.Header>
            <Card.Body className="disaggbody ageGroupLoader">
              {loading == true ? (
                <Chartloader />
              ) : (
                <>
                  <div className="row">
                    {(showOverAllAgeData && showOverAllAgeData.length > 0) ||
                    (showOverAllFilterAgeData &&
                      showOverAllFilterAgeData.lenght > 0) ? (
                      <div className="col-4 col-md-6 col-lg-6 col-xl-4">
                        <div className="challengesinglediv">
                          <div className="headersection">
                            <div className="row">
                              <div className="col-8 vertcent">
                                <p className="gendertitle">{t("BY AGE")}</p>
                              </div>
                              <div className="col-4 vertcent just-cent">
                                <div className="row">
                                  <div className="col-12 charticonlinks">
                                    <a href="#">
                                      {/* <i className="fas fa-chart-line"></i> */}
                                    </a>
                                    <button
                                      href=""
                                      onClick={() => {
                                        setUpdateAgeChart("num");
                                      }}
                                      className={
                                        updateAgeChart == "num" ? "active" : ""
                                      }
                                    >
                                      #
                                    </button>
                                    <button
                                      onClick={() => {
                                        setUpdateAgeChart("percent");
                                      }}
                                      className={
                                        updateAgeChart == "percent"
                                          ? "active"
                                          : ""
                                      }
                                    >
                                      %
                                    </button>
                                  </div>
                                </div>
                              </div>
                            </div>
                          </div>
                          <div className="progressbarsection">
                            <div className="row indprogressdiv">
                              <div className="col-12">
                                <div className="">
                                  <ChartComponent
                                    options={disaggbyageCall(
                                      showOverAllAgeData,
                                      updateAgeChart,
                                      "column",
                                      showOverAllFilterAgeData,
                                      filterMenu,
                                      indicatorList
                                    )}
                                    key={updateAgeChart + "" + filterMenu}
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
                    ) : (
                      <div className="dataWarning col-4">
                        <Alert
                          variant="warning"
                          className="text-center alert-warning my-3"
                        >
                          {t("Data not available!")}
                        </Alert>
                      </div>
                    )}

                    {(showOverAllPieChartrData &&
                      showOverAllPieChartrData.length > 0) ||
                    (showOverAllFilterPieChartrData &&
                      showOverAllFilterPieChartrData.length > 0) ? (
                      <div className="col-4 col-md-6 col-lg-6 col-xl-4">
                        <div className="challengesinglediv">
                          <div className="headersection">
                            <div className="row">
                              <div className="col-8 vertcent">
                                <p className="gendertitle">{t("BY GENDER")}</p>
                              </div>
                              <div className="col-4 vertcent just-cent">
                                <div className="row">
                                  <div className="col-12 charticonlinks">
                                    <a href="#">
                                      {/* <i className="fas fa-chart-line"></i> */}
                                    </a>
                                    <button
                                      href=""
                                      onClick={() => {
                                        setUpdatePieChart("num");
                                      }}
                                      className={
                                        updatePieChart == "num" ? "active" : ""
                                      }
                                    >
                                      #
                                    </button>
                                    <button
                                      onClick={() => {
                                        setUpdatePieChart("percent");
                                      }}
                                      className={
                                        updatePieChart == "percent"
                                          ? "active"
                                          : ""
                                      }
                                    >
                                      %
                                    </button>
                                  </div>
                                </div>
                              </div>
                            </div>
                          </div>
                          <div className="progressbarsection">
                            <div className="row indprogressdiv">
                              <div className="col-12">
                                <div className="">
                                  <ChartComponent
                                    options={disaggbyPiechart(
                                      showOverAllPieChartrData,
                                      updatePieChart,
                                      showOverAllFilterPieChartrData,
                                      filterMenu,
                                      indicatorList
                                    )}
                                    key={updatePieChart + "" + filterMenu}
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
                    ) : (
                      <div className="dataWarning col-4">
                        <Alert
                          variant="warning"
                          className="text-center alert-warning my-3"
                        >
                          {t("Data not available!")}
                        </Alert>
                      </div>
                    )}

                    {(showOverAllGenderData &&
                      showOverAllGenderData.length > 0) ||
                    (showOverAllFilterGenderData &&
                      showOverAllFilterGenderData.length > 0) ? (
                      <div className="col-4 col-md-6 col-lg-6 col-xl-4">
                        <div className="challengesinglediv">
                          <div className="headersection">
                            <div className="row">
                              <div className="col-8 vertcent">
                                <p className="gendertitle">
                                  {t("BY KEY POPULATION")}
                                </p>
                              </div>
                              <div className="col-4 vertcent just-cent">
                                <div className="row">
                                  <div className="col-12 charticonlinks">
                                    <a href="#">
                                      {/* <i className="fas fa-chart-line"></i> */}
                                    </a>
                                    <button
                                      href=""
                                      onClick={() => {
                                        setUpdateGenderChart("num");
                                      }}
                                      className={
                                        updateGenderChart == "num"
                                          ? "active"
                                          : ""
                                      }
                                    >
                                      #
                                    </button>
                                    <button
                                      onClick={() => {
                                        setUpdateGenderChart("percent");
                                      }}
                                      className={
                                        updateGenderChart == "percent"
                                          ? "active"
                                          : ""
                                      }
                                    >
                                      %
                                    </button>
                                  </div>
                                </div>
                              </div>
                            </div>
                          </div>
                          <div className="progressbarsection">
                            <div className="row indprogressdiv">
                              <div className="col-12">
                                <div className="">
                                  <ChartComponent
                                    options={disaggbyageCall(
                                      showOverAllGenderData,
                                      updateGenderChart,
                                      "bar",
                                      showOverAllFilterGenderData,
                                      filterMenu,
                                      indicatorList
                                    )}
                                    key={updateGenderChart + "" + filterMenu}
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
                    ) : (
                      <div className="dataWarning col-4">
                        <Alert
                          variant="warning"
                          className="text-center alert-warning my-3"
                        >
                          {t("Data not available!")}
                        </Alert>
                      </div>
                    )}
                  </div>
                  <div className="row lengedListing">
                    <p className="legendHeading" style={{ marginRight: "3px" }}>
                      {filterMenu == "Top 3"
                        ? "Top 3 Challenges:"
                        : filterMenu == "Top 5"
                        ? "Top 5 Challenges:"
                        : ""}
                    </p>
                    <p>
                      {legendList &&
                        legendList.length > 0 &&
                        legendList.map((val, index) => {
                          return filterMenu == "Top 3" && index < 3 ? (
                            <span style={{ color: "#000" }}>
                              {index == 2 ? val.name : val.name + ", "}
                            </span>
                          ) : filterMenu == "Top 5" && index < 5 ? (
                            <span style={{ color: "#000" }}>
                              {index == 4 ? val.name : val.name + ", "}
                            </span>
                          ) : (
                            ""
                          );
                        })}
                    </p>
                  </div>
                </>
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
})(Demographics);
