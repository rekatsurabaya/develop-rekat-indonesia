import React from "react";
import { Label } from "reactstrap";
import { Form } from "react-bootstrap";
import moment from "moment";
import Select from "react-select";

const SurveyAnalyticsFormQuestions = ({
  questionList,
  surveyQuestionInfo,
  editData,
}) => {
  const renderQuestionByType = (questionList) => {
    switch (questionList.type) {
      case "text":
      case "time":
      case "number":
        return (
          <div className="survey-container" key={questionList.id}>
            <Label>{questionList.title}</Label>
            <input
              type="text"
              value={surveyQuestionInfo[questionList.id] || ""}
              onChange={(e) => editData(questionList.id, e.target.value)}
            />
          </div>
        );

      case "date":
        return (
          <div className="survey-container" key={questionList.id}>
            <Label>{questionList.title}</Label>
            <Form.Control
              type="date"
              placeholder="MM/DD/YYYY"
              max={moment(new Date()).format("YYYY-MM-DD")}
              value={surveyQuestionInfo[questionList.id] || ""}
              onChange={(e) => {
                editData(questionList.id, e.target.value);
              }}
            />
          </div>
        );

      case "dropdown":
        let dropdownValue;
        const optionsList = Object.keys(questionList.optionMap).map((o) => {
          if (o === surveyQuestionInfo[questionList.id]) {
            dropdownValue = {
              label: questionList.optionMap[o],
              value: o,
            };
          }
          return {
            label: questionList.optionMap[o],
            value: o,
          };
        });

        let dependDropdownLists;
        let onChangeDropdownHideDepedant;
        if (questionList?.dependentQuestionResponse?.length > 0) {
          dependDropdownLists = questionList.dependentQuestionResponse?.filter(
            (o) =>
              o.selectedOption.some((s) => {
                if (
                  questionList?.response?.value?.includes(s) ||
                  s == surveyQuestionInfo[questionList.id]
                ) {
                  return s;
                }
              })
          );
          onChangeDropdownHideDepedant =
            questionList.dependentQuestionResponse?.filter((o) => {
              if (
                o.selectedOption.includes(surveyQuestionInfo[questionList.id])
              ) {
                return o;
              } else {
                surveyQuestionInfo[o.id] = "";
              }
            });
        }
        return (
          <>
            <div className="survey-container" key={questionList.id}>
              <Label>{questionList.title}</Label>
              <Select
                className="dropdown"
                value={dropdownValue}
                onChange={(e) => editData(questionList.id, e, "dropdown")}
                options={optionsList}
              />
            </div>
            {onChangeDropdownHideDepedant?.length > 0 &&
              dependDropdownLists?.map((dependDropdownList) => {
                return (
                  <SurveyAnalyticsFormQuestions
                    questionList={dependDropdownList}
                    surveyQuestionInfo={surveyQuestionInfo}
                    editData={editData}
                  />
                );
              })}
          </>
        );

      case "checkbox":
        let dependCheckboxLists;
        let onChangeCheckboxHideDepedant;
        if (questionList?.dependentQuestionResponse?.length > 0) {
          dependCheckboxLists = questionList.dependentQuestionResponse?.filter(
            (o) =>
              o.selectedOption.some((s) => {
                if (
                  surveyQuestionInfo[questionList.id]?.split(",").includes(s)
                ) {
                  return s;
                }
                return null;
              })
          );
          onChangeCheckboxHideDepedant =
            questionList.dependentQuestionResponse?.filter((o) => {
              let isFound = o.selectedOption?.some((s) =>
                surveyQuestionInfo[questionList.id]?.split(",").includes(s)
              );
              if (isFound) {
                return o;
              } else {
                surveyQuestionInfo[o.id] = "";
              }
            });
        }
        return (
          <>
            <div className="survey-container" key={questionList.id}>
              <Form.Check.Label>{questionList.title}</Form.Check.Label>
              {Object.keys(questionList.optionMap).map((optionKey) => {
                const checkboxAnswers = surveyQuestionInfo[questionList.id];
                const isSelected = checkboxAnswers
                  ?.split(",")
                  .includes(optionKey);

                return (
                  <Form.Check
                    key={optionKey}
                    type="checkbox"
                    value={optionKey}
                    name={`question_${questionList.id}_${optionKey}`}
                    label={questionList.optionMap[optionKey]}
                    checked={isSelected}
                    onChange={(e) =>
                      editData(questionList.id, optionKey, "checkbox")
                    }
                  />
                );
              })}
            </div>
            {onChangeCheckboxHideDepedant?.length > 0 &&
              dependCheckboxLists?.map((dependCheckboxList) => {
                return (
                  <SurveyAnalyticsFormQuestions
                    questionList={dependCheckboxList}
                    surveyQuestionInfo={surveyQuestionInfo}
                    editData={editData}
                  />
                );
              })}
          </>
        );

      case "radio":
        let dependLists;
        let onChangeHideDepedant;
        if (questionList?.dependentQuestionResponse?.length > 0) {
          dependLists = questionList?.dependentQuestionResponse?.filter((o) =>
            o.selectedOption.some((s) => {
              if (
                questionList?.response?.value?.includes(s) ||
                s == surveyQuestionInfo[questionList.id]
              ) {
                return s;
              }
            })
          );
          onChangeHideDepedant = questionList.dependentQuestionResponse?.filter(
            (o) => {
              if (
                o.selectedOption.includes(surveyQuestionInfo[questionList.id])
              ) {
                return o;
              } else {
                surveyQuestionInfo[o.id] = "";
                if (o.dependentQuestionResponse) {
                  o.dependentQuestionResponse.forEach((childLevel) => {
                    surveyQuestionInfo[childLevel.id] = "";
                  });
                }
              }
            }
          );
        }
        return (
          <>
            <div className="survey-container" key={questionList.id}>
              <Form.Group controlId={questionList.title}>
                <Form.Check.Label>{questionList.title}</Form.Check.Label>
                {Object.keys(questionList.optionMap).map((optionKey) => {
                  const option = questionList.optionMap[optionKey];
                  const value = optionKey;
                  const isChecked =
                    surveyQuestionInfo[questionList.id] === optionKey;

                  return (
                    <Form.Check
                      key={optionKey}
                      type="radio"
                      name={`radio-${questionList.id}`}
                      label={option}
                      value={value}
                      checked={isChecked}
                      onChange={() => editData(questionList.id, value)}
                    />
                  );
                })}
              </Form.Group>
            </div>
            {onChangeHideDepedant?.length > 0 &&
              dependLists?.map((dependList) => {
                return (
                  <SurveyAnalyticsFormQuestions
                    questionList={dependList}
                    surveyQuestionInfo={surveyQuestionInfo}
                    editData={editData}
                  />
                );
              })}
          </>
        );

      default:
        return null;
    }
  };

  return <>{renderQuestionByType(questionList)}</>;
};

export default SurveyAnalyticsFormQuestions;
