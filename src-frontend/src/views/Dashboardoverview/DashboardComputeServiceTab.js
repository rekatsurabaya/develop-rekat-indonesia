import React, { useEffect, useState } from "react";
import { Row, Col, Container } from "reactstrap";
import DependantTabs from "./DashboardDependantTabs";
/* Handling sorting of qustions */
const sortArray = (p_obj) => {
  let { dependentQuestionsList } = p_obj;
  dependentQuestionsList.sort((a, b) => {
    return a.id - b.id;
  });
  p_obj.dependentQuestionsList = dependentQuestionsList;
  return p_obj;
};
/* Handling sorting of qustions*/
/*  */
const DashboardComputServiceTab = ({ questionData, caselist, tabname }) => {
  const [questionnaire, setquestionnaire] = useState(
    questionData[0] && Array.isArray(questionData[0].questionnaire)
      ? sortArray(questionData[0].questionnaire[0])
      : []
  );
  const [answers, setanswers] = useState(null);
  const [barrierdUser, setbarrierdUser] = useState(null);
  const [distinctUser, setdistinctUser] = useState(null);
  const [activeTab, setactiveTab] = useState("");
  const [nearmeFacilities, setnearmeFacilities] = useState(null);
  useEffect(() => {
    computeServiceSummary();
  }, [caselist]);

  const getNeamrQuestionIds = (p_data, p_Types) => {
    let { type, id, dependentQuestionsList } = p_data;
    if (type === "nearme") {
      p_Types[id] = true;
    }
    if (dependentQuestionsList && dependentQuestionsList.length) {
      dependentQuestionsList.forEach((e) => {
        getNeamrQuestionIds(e, p_Types);
      });
    }
  };

  const computeNearmeTabData = (p_ques, p_data, p_types) => {
    let { questionName, dependentQuestionResponse, questionId, response } =
        p_data,
      sOption = response && Array.isArray(response) ? response[0] : "";
    if (dependentQuestionResponse && dependentQuestionResponse.length) {
      dependentQuestionResponse.forEach(({ questionId, response }) => {
        let aResponse = response && Array.isArray(response) ? response : [];
        if (p_types[questionId]) {
          if (!p_ques[questionName]) {
            p_ques[questionName] = {};
          }
          aResponse.forEach((e) => {
            p_ques[questionName][e] = p_ques[questionName][e] || {};
            p_ques[questionName][e][sOption] =
              (p_ques[questionName][e][sOption] || 0) + 1;
          });
        }
      });
    }
  };

  const computeServiceSummary = () => {
    let { dependentQuestionsList } = questionnaire,
      aDep =
        dependentQuestionsList && dependentQuestionsList[0]
          ? dependentQuestionsList[0]
          : {},
      sActive = aDep.question ? aDep.question : "";
    setactiveTab(sActive);
    let oNearmeTypes = {};
    getNeamrQuestionIds(questionnaire, oNearmeTypes);
    if (Array.isArray(caselist) && caselist.length > 0) {
      let oVals = {};
      let dUser = {},
        distinctOptions = {},
        oNearmeQs = {};
      caselist.forEach(({ questionResponseAnalysis, userId, serviceName }) => {
        const recursive = (p_data) => {
          p_data.forEach((data) => {
            let { questionName, response, dependentQuestionResponse } = data;
            if (!oVals[questionName]) {
              oVals[questionName] = {};
            }

            if (!dUser[questionName]) {
              dUser[questionName] = {};
            }

            if (!distinctOptions[questionName]) {
              distinctOptions[questionName] = {};
            }

            response.forEach((e) => {
              oVals[questionName][e] = (oVals[questionName][e] || 0) + 1;

              if (!dUser[questionName][e]) {
                dUser[questionName][e] = {};
              }

              dUser[questionName][e][userId] =
                (dUser[questionName][e][userId] || 0) + 1;

              if (!distinctOptions[questionName][e]) {
                distinctOptions[questionName][e] = [];
              }
              if (distinctOptions[questionName][e].indexOf(userId) === -1) {
                distinctOptions[questionName][e].push(userId);
              }
            });

            if (
              dependentQuestionResponse &&
              dependentQuestionResponse.length > 0
            ) {
              let bFlag = false;
              dependentQuestionResponse.forEach(({ questionId }) => {
                if (oNearmeTypes[questionId]) {
                  bFlag = true;
                }
              });
              if (bFlag) {
                computeNearmeTabData(oNearmeQs, data, oNearmeTypes);
              }
              recursive(dependentQuestionResponse);
            }
          });
        };
        recursive(questionResponseAnalysis);
      });

      setanswers(oVals);
      setbarrierdUser(dUser);
      setnearmeFacilities(oNearmeQs);
      setdistinctUser(distinctOptions);
    } else {
      setanswers(null);
      setbarrierdUser(null);
      setdistinctUser(null);
    }
  };
  

  return (
    <Container className="indicators-overview">
      <Row>
        {distinctUser && nearmeFacilities ? (
          <Col>
            {questionData.map((e) => {
              return (
                <DependantTabs
                  distinctUser={distinctUser}
                  nearmeFacilities={nearmeFacilities}
                  questionData={e}
                  tabname={tabname}
                  barrierdUser={barrierdUser}
                  answers={answers}
                />
              );
            })}
          </Col>
        ) : null}
      </Row>
    </Container>
  );
};

export default DashboardComputServiceTab;
