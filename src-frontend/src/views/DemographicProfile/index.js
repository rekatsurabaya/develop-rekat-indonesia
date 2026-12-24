import React, { useState, useEffect } from "react";
import { Trans, useTranslation } from "react-i18next";
import { connect } from "react-redux";
import { Row, Col } from "react-bootstrap";
import API from "../../services";
import * as URL from "../../services/urls";
import Indicatordetails from "../../components/dashboard/Indicatordetails";
import Loader from "../../components/loaders/loader";
import { showAlert } from "../../components/core/errorhandling";
import { filterData, filterRegWithDep } from "./../../helper";
import moment from "moment";

const DemographicProfile = ({
  UUID,
  languageId,
  roleName,
  globalFilters,
  languageList,
  roleId
}) => {
  const [loading, setLoading] = useState(true);
  const [regUserCount, setregUserCount] = useState([]);
  const [aRegInfoCharts, setaRegInfoCharts] = useState([]);
  const [allLangFilter, setAllLangFilter] = useState([]);
  const [registrationInfoFilter, setRegistrationInfoFilter] = useState([]);
  const [noDataText, setnoDataText] = useState("No data found");
  const [t] = useTranslation();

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

  const checkNull = (arr) => {
    console.log("21212", arr)
    if (arr.length > 0) {
      let tempArr = []
      arr.map((val) => {
        if (val.answerCount != null) {
          tempArr.push('true');
        }
      })
      console.log("dassd", tempArr)
      if (tempArr.length == 0) {
        setregUserCount([])
        setnoDataText(t("No data found"));
        console.log("asjajs", regUserCount)
      }
      else { setregUserCount(arr) }
    }

  }

  useEffect(() => {
    getAllLangFilter();
  }, []);

  useEffect(() => {
    let oSurveyRequest = {
      communityId: UUID,
      languageId: languageId,
      roleId: roleId,
      isDefaultFilters: true,
    };
    if (globalFilters) {
      let { dateFilter, registrationInfoFilter } = globalFilters,
        oTempFilters = {},
        sToDate = moment(dateFilter ? dateFilter.toDate : "", "YYYY-MM-DD")
          // .add(1, "days")
          .format("YYYY-MM-DD");
      let otherLanguages = allLangFilter.filter(
        (ol, i) => ol?.languageId !== languageId
      );
      if (registrationInfoFilter) {

        let formattedregisrationarr = filterRegWithDep(
          registrationInfoFilter
        );

        // console.log('registrationInfoFilter>>', registrationInfoFilter, formattedregisrationarr, otherLanguages)
        let regotherlang = []
        formattedregisrationarr.forEach(regoption => {
          let {
            toplevelparentid,
            leveloneQuestionId,
            option,
            optionIndex,
            questionId,
          } = regoption;

          otherLanguages.forEach(element => {
            if (element !== null) {
              let { registrationQuestionsFilters } = element

              let filteredglobalreg = (registrationQuestionsFilters || []).map((e) => {
                return e.questionList[0];
              })


              let levelonequesobj = filteredglobalreg.find(qtn => qtn.questionId == toplevelparentid)
              if (levelonequesobj) {
                const checkdeplist = (depquesobj) => {
                  depquesobj.forEach(dep => {
                    if (dep.subQuestionId == leveloneQuestionId) {
                      let optionsel = dep.optionMap[optionIndex]
                      regotherlang.push({
                        ...regoption,
                        option: optionsel
                      })
                    } else if (dep.dependentQuestionsList && dep.dependentQuestionsList.length) {
                      checkdeplist(dep.dependentQuestionsList)
                    }
                  })
                }

                if (!levelonequesobj.subQuestionId &&
                  leveloneQuestionId == levelonequesobj.questionId
                ) {
                  let optionselp = levelonequesobj.optionMap[optionIndex]
                  regotherlang.push({
                    ...regoption,
                    option: optionselp
                  })
                } else if (questionId !== levelonequesobj.subQuestionId &&
                  levelonequesobj.dependentQuestionsList &&
                  levelonequesobj.dependentQuestionsList.length
                ) {
                  checkdeplist(levelonequesobj.dependentQuestionsList)
                }
              }
            }
          })
        })

        // console.log('regotherlang>>>11', regotherlang)

        let alllangregcombinearr = [...formattedregisrationarr, ...regotherlang]
        oSurveyRequest.registrationInfoFilter = alllangregcombinearr;

        // console.log('registrationInfoFilter>>>3434', alllangregcombinearr)

      }

      if (dateFilter) {
        oTempFilters.dateFilter = {
          from: dateFilter.from + 'T00:00:00',
          to: sToDate+ 'T23:59:59',
        };
        oSurveyRequest.dateFilter = oTempFilters.dateFilter;
      }

    } else {
      setRegistrationInfoFilter([]);
    }

    if (oSurveyRequest.hasOwnProperty("registrationInfoFilter")) {
      oSurveyRequest["isDefaultFilters"] = false;
    }

    setLoading(true)
    // console.log('oSurveyRequest>>>', oSurveyRequest, JSON.stringify(oSurveyRequest));
    let oCombined = API.post(URL.getDemographicProfileContent, oSurveyRequest);
    Promise.all([oCombined])
      .then(([overviewInfo]) => {
        let oOverView = overviewInfo.data.data ? overviewInfo.data.data : {};
        // console.log("123skfns", oOverView.registrationInfoAnalysis)
        // setregUserCount(
        //   oOverView.registrationInfoAnalysis
        //     ? oOverView.registrationInfoAnalysis
        //     : []
        // );
        checkNull(oOverView.registrationInfoAnalysis);
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
        showAlert();
      });
  }, [UUID, globalFilters]);

  useEffect(() => {
    if (regUserCount.length > 0) {
      setRegistrationInfoAnalysis();
    }
  }, [regUserCount]);

  const computeRegUserData = (answerCount) => {
    let aData = [],
      nTotal = 0;

    // console.log('computeRegUserData>>', answerCount)
    for (const iterator in answerCount) {
      // if (registrationInfoFilter.length > 0) {
      //   registrationInfoFilter.map((filter) => {
      //     if (filter.option == iterator) {
      //       aData.push({ name: iterator, val: answerCount[iterator] });
      //       nTotal = nTotal + answerCount[iterator];
      //     }
      //   });
      // } else {
      aData.push({ name: iterator, val: answerCount[iterator] });
      nTotal = nTotal + answerCount[iterator];
      // }
    }
    return { aData, nTotal };
  };

  const setRegistrationInfoAnalysis = () => {
    let aData = [];
    let questionForDSTB = [
      "Age DSTB",
      "Gender DSTB",
      "GP",
      "District",
      "Cluster",
    ];
    regUserCount.map(({ answerCount, name, questionName }) => {
      // console.log("answerCount", answerCount)
      let tempArray = [];
      tempArray.push(answerCount)
      // console.log("tempArray", tempArray)
      let oTemp = {};
      if (answerCount && Object.keys(answerCount).length > 0) {
        oTemp = computeRegUserData(answerCount);
        oTemp = Object.assign(oTemp, {
          name: questionName,
        });
        aData.push(oTemp);
      }
    });
    let newOData = [];
    if (roleName === "DS-TB") {
      aData.forEach((element) => {
        if (questionForDSTB.indexOf(element.name) !== -1) {
          newOData.push(element);
        }
      });
      // console.log("11", newOData)
      setaRegInfoCharts(newOData);
    } else if (roleName === "MDR-TB") {
      aData.forEach((element) => {
        if (questionForDSTB.indexOf(element.name) === -1) {
          newOData.push(element);
        }
      });
      // console.log("22", newOData)
      setaRegInfoCharts(newOData);
    } else {
      // console.log("33", aData)
      setaRegInfoCharts(aData);
    }
    // console.log(aData);
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid my-4 servicesdiv demographicprofilepage">
        <Row>
          {aRegInfoCharts.map(({ name, nTotal, aData }, index) => {
            if (aData.length > 0 && regUserCount.length > 0) {
              { console.log("444", aRegInfoCharts) }
              return (
                <Col sm="12" md="6" key={index}>
                  <Indicatordetails
                    title={name}
                    total={nTotal}
                    data={aData}
                    totalText="Total Reported"
                    showTotal={false}
                  />
                </Col>
              );
            }
            // else {
            //   
            // }
          })}
        </Row>
        <Row>
          {
          regUserCount.length == 0 && 
          <div className="col-12">
          <div className="alert alert-warning text-center" role="alert">
            {loading ? (
              <Trans>Loading</Trans>
            ) : (
              <Trans>No data found for applied filter!</Trans>
            )}
          </div>
        </div>
          } 
        </Row>
      </div>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang, globalFilters }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
    roleName: communityData.roleName ? communityData.roleName : "",
    globalFilters: globalFilters,
    languageList: communityData.communityLanguageLinking,
    roleId: communityData.roleId ? communityData.roleId : "",
  };
};

export default connect(mapStateToProps, null)(DemographicProfile);
