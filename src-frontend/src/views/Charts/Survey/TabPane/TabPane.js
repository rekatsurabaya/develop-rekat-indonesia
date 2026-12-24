import React, { useState, useEffect, useCallback } from "react";
import { useSelector } from "react-redux";
import { Alert, CardBody, Row } from "reactstrap";
import Card from "react-bootstrap/Card";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import { useTranslation } from "react-i18next";

import ChartTab from "../ChartTab/ChartTab";

const ComputeTabPane = ({ surverId, location, globalLevelAdvanceFilter }) => {
  const UUID = useSelector((state) =>
    state.communityData.communityId ? state.communityData.communityId : null
  );
  const languageId = useSelector((state) =>
    state.selectedLang.languageId ? state.selectedLang.languageId : null
  );
  const [t] = useTranslation();
  const [questionList, setQuestionList] = useState([]);
  const [masterObject, setMasterObject] = useState([]);
  const checkSurveyFilter = useSelector((state) => state.applySurveyFilter);

  useEffect(() => {
    localStorage.removeItem("surveyIndicatorKeys");

    return () => {
      localStorage.removeItem("surveyIndicatorKeys");
    };
  }, []);

  const creatChunk = (questionList) => {
    // setQuestionList(questionList)
    const chunkSize = 6;
    const chunks = [];

    for (let i = 0; i < questionList.length; i += chunkSize) {
      const chunk = questionList.slice(i, i + chunkSize);
      chunks.push(chunk);
    }
    let idArr = [];
    chunks.forEach((ele, index) => {
      idArr = [...idArr, `chart${index}`];
    });
    // let stringArr = JSON.string(idArr)
    return chunks;
  };

  const render = useCallback(() => {
    setQuestionList([]);
    API.post(URL.getParentChildQuestionIds, {
      communityId: UUID,
      surveyId: surverId,
      getSectionWise: true,
      sectionLanguageId: languageId,
    }).then((res) => {
      // let tempArr = [];
      // for (let i in res.data.data.questionIds) {
      //   for (let j in res.data.data.questionIds[i]) {
      //     if (tempArr[j] == undefined) {
      //       //'The index does not exists in the array'
      //       tempArr[j] = [];
      //     }
      //     tempArr[j].push(res.data.data.questionIds[i][j].questionId);
      //   }
      // }

      let sectionArr = Object.keys(res.data.data.sectionWiseQuestionIds);
      let sectionQuesId = [];
      let groupChunk = {};

      // This is used to fetch languages list and use index of current language

      let firstObject = Object.keys(res.data.data.sectionWiseQuestionIds)[0];
      let getLanguageList = Object.keys(
        res.data.data.sectionWiseQuestionIds[firstObject]
      );
      let languageNum = languageId.toString();
      let checkCurrentLangIndx = getLanguageList.indexOf(languageNum);

      for (let k = 0; k < sectionArr.length; k++) {
        let tempArr = [];
        let obj = {};

        for (let i in res.data.data.sectionWiseQuestionIds[sectionArr[k]]) {
          for (let j in res.data.data.sectionWiseQuestionIds[sectionArr[k]][
            i
          ]) {
            if (tempArr[j] == undefined) {
              //'The index does not exists in the array'
              tempArr[j] = [];
            }
            tempArr[j].push(
              res.data.data.sectionWiseQuestionIds[sectionArr[k]][i][j]
                .questionId
            );

            obj["sectionName"] = sectionArr[k];
            obj["qustionId"] = tempArr;
          }
        }
        sectionQuesId = [...sectionQuesId, obj];

        let questionListData =
          res.data.data.sectionWiseQuestionIds[sectionArr[k]][languageId];

        groupChunk[sectionArr[k]] = creatChunk(questionListData);
      }

      setMasterObject(sectionQuesId);
      // setQuestionList(questionList)
      sectionQuesId.forEach((item) => {
        if (Object.keys(item).length > 0) {
          let sectionName = item.sectionName;
          let matchedValue = groupChunk[sectionName];
          if (matchedValue.length > 0) {
            item.qustionId.forEach((arrVal) => {
              let firstVal = arrVal[checkCurrentLangIndx]; //arrVal[0];
              matchedValue.forEach((innerArr) => {
                innerArr.forEach((obj) => {
                  if (firstVal == obj.questionId) {
                    obj["commonIds"] = arrVal;
                  }
                });
              });
            });
          }
          /* matchedValue */

          /* item.qustionId.map((ele) => {
                     console.log("itemm>>",ele[0]) 
          }) */
        }
      });
      setQuestionList(groupChunk);

      // setting new object for chartdownload
      let chartSection = Object.keys(groupChunk);
      let pdfObject = [];

      chartSection.forEach((ele, index) => {
        pdfObject = [
          ...pdfObject,
          // {
          //   sectionHeader: "sectionName" + index,
          //   chartId: returnChartId(groupChunk[ele], index),
          // },
          ...returnChartId(groupChunk[ele], index),
        ];
      });

      localStorage.setItem("surveyIndicatorKeys", JSON.stringify(pdfObject));

      // to give margin right on pdf for section names
      let sectionKeys = [];
      Object.keys(groupChunk).forEach((element, index) => {
        sectionKeys = [...sectionKeys, `sectionName${index}`];
      });
      localStorage.setItem("sectionNameKeys", JSON.stringify(sectionKeys));
    });
  }, [surverId]);

  useEffect(() => {
    render();
  }, [surverId]);

  const returnChartId = (data, mainInd) => {
    let mainArr = [];
    data.forEach((subArr, index) => {
      let arr = [];
      arr = [...arr, "subChart" + mainInd + index];
      mainArr = [...mainArr, ...arr];
    });

    return mainArr;
  };

  return (
    <>
      {/* <div className="p-2" id="chartContainer">
        {questionList &&
          questionList.map((questionGroup, index) => (
            <React.Fragment key={index + checkSurveyFilter}>
              <Row className="p-2" id={`chart${index}`}>
                {questionGroup.map((item, itemIndex) => {
                  return (
                    <React.Fragment key={itemIndex}>
                      {item.questionType === "time" ||
                      item.questionType === "date" ? null : (
                        <ChartTab
                          surverId={surverId}
                          masterList={{
                            questionGroup: questionList,
                            masterObject: masterObject,
                            chartCount: item.chartCount,
                          }}
                          questionObject={item}
                          questionList={questionGroup}
                          location={location}
                          checkSurveyFilter={checkSurveyFilter}
                          globalLevelAdvanceFilter={globalLevelAdvanceFilter}
                        />
                      )}
                    </React.Fragment>
                  );
                })}
              </Row>
            </React.Fragment>
          ))}
      </div> */}

      <div className="p-2 chartContainer" id="chartContainer">
        {Object.keys(questionList).length > 0 ? (
          <>
            {Object.keys(questionList).map((item, indexContainer) => {
              return (
                <>
                  <div className="p-2" id={`card${indexContainer}`}>
                    <Card>
                      {questionList[item].length > 0 ? (
                        <CardBody className="surveyWrapper">
                          {questionList[item] &&
                            questionList[item].map((questionGroup, index) => (
                              <React.Fragment key={index + checkSurveyFilter}>
                                <Row id={`subChart${indexContainer}${index}`}>
                                  {index == 0 ? (
                                    <Card.Header
                                      className="surveyHeader"
                                      id={`sectionName${indexContainer}`}
                                    >
                                      {item}
                                    </Card.Header>
                                  ) : (
                                    ""
                                  )}
                                  {questionGroup.map((item, itemIndex) => {
                                    return (
                                      <React.Fragment key={itemIndex}>
                                        {item.questionType === "time" ||
                                        item.questionType === "date" ? null : (
                                          <ChartTab
                                            surverId={surverId}
                                            masterList={{
                                              masterObject: masterObject,
                                            }}
                                            questionObject={item}
                                            questionList={questionGroup}
                                            location={location}
                                            checkSurveyFilter={
                                              checkSurveyFilter
                                            }
                                            globalLevelAdvanceFilter={
                                              globalLevelAdvanceFilter
                                            }
                                          />
                                        )}
                                      </React.Fragment>
                                    );
                                  })}
                                </Row>
                              </React.Fragment>
                            ))}
                        </CardBody>
                      ) : (
                        <CardBody className="surveyWrapper">
                          <Row>
                            <Card.Header
                              className="surveyHeader"
                              id={`sectionName${indexContainer}`}
                            >
                              {item}
                            </Card.Header>
                            <div className="surveyAlert">
                              <Alert
                                variant="warning"
                                className="text-center alert-warning my-3"
                              >
                                {t("Data not available!")}
                              </Alert>
                            </div>
                          </Row>
                        </CardBody>
                      )}
                    </Card>
                  </div>
                </>
              );
            })}
          </>
        ) : (
          ""
        )}
      </div>

      {/* <Row className="p-2">
                {questionList.length > 0 ?
                    questionList.map(question => {
                        {console.log("questionList",question)}
                        return <> 
                        {
                            question.questionType == "time" || question.questionType == "date" ?
                            "":<ChartTab surverId={surverId} questionObject={question} questionList={questionList} />
                        }
                        </>
                        
                    })
                    : null}
            </Row> */}
    </>
  );
};
export default React.memo(ComputeTabPane);
