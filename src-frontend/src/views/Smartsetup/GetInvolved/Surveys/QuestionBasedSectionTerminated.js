import Select from "react-select";
import React, { useEffect, useState } from "react";
import { Accordion, Button, Card, Form } from "react-bootstrap";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import { useTranslation } from "react-i18next";
import {
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  TabContent,
  TabPane,
  Nav,
  NavItem,
  NavLink,
  FormGroup,
} from "reactstrap";
import {
  showAlert,
  successAlert,
} from "../../../../components/core/errorhandling";
import { logError } from "../../../../helper/auth";
import Loader from "../../../../components/loaders/loader";

const QuestionBasedSectionTerminated = ({
  communityId,
  languageId,
  isOpen,
  toggleModal,
  allSectionWiseQuestions,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(false);
  const [sectionOptions, setSectionOptions] = useState([]);
  const [selectedOptionLists, setSelectedOptionLists] = useState([]);
  const [surveySelectedQuestionOption, setSurveySelectedQuestionOption] =
    useState({});
  const [allSection, setAllSection] = useState([]);
  const [activeTab, setActiveTab] = useState(selectedOptionLists[0]?.value);
  useEffect(() => {
    if (
      Object.keys(allSectionWiseQuestions).length > 0 &&
      allSectionWiseQuestions.questionInfo.multipleSectionDependentKeys !== null
    ) {
      const selectedOptions = Object.keys(
        allSectionWiseQuestions.questionInfo.multipleSectionDependentKeys
      );

      const selectedKeys = [];
      selectedOptions.forEach((selectedOption) => {
        selectedKeys.push({
          label:
            allSectionWiseQuestions?.questionInfo?.optionMap?.[selectedOption],
          value: selectedOption,
        });
      });
      setActiveTab(selectedKeys[0]?.value);
      setSelectedOptionLists(selectedKeys);

      const selectedQuestionIdList = {};

      for (const optionKey in allSectionWiseQuestions.questionInfo
        .multipleSectionDependentKeys) {
        selectedQuestionIdList[optionKey] = {};

        for (const sectionId in allSectionWiseQuestions.questionInfo
          .multipleSectionDependentKeys[optionKey]) {
          selectedQuestionIdList[optionKey][sectionId] = [];

          for (const allSection in allSectionWiseQuestions?.sectionList
            ?.sectionWiseQuestionIds) {
            if (allSection.includes(sectionId)) {
              const basedOnLanguages =
                allSectionWiseQuestions?.sectionList?.sectionWiseQuestionIds[
                  allSection
                ][languageId];
              const questions =
                allSectionWiseQuestions.questionInfo
                  .multipleSectionDependentKeys[optionKey][sectionId];

              questions.forEach((questionId) => {
                const matchQuestion = basedOnLanguages.find(
                  (q) => q.questionIdentifier === questionId
                );
                if (matchQuestion) {
                  selectedQuestionIdList[optionKey][sectionId].push({
                    label: matchQuestion.questionName,
                    value: matchQuestion.questionIdentifier,
                  });
                }
              });
            }
          }
        }
      }

      setSurveySelectedQuestionOption(() => ({
        ...selectedQuestionIdList,
      }));
    } else {
      setSurveySelectedQuestionOption({});
      setActiveTab({});
      setSelectedOptionLists([]);
    }
  }, [allSectionWiseQuestions]);
  useEffect(() => {
    if (
      Object.keys(allSectionWiseQuestions).length > 0 &&
      Object.keys(allSectionWiseQuestions.questionInfo).length > 0 &&
      Object.keys(allSectionWiseQuestions.questionInfo.optionMap).length > 0
    ) {
      const optionLists = [];
      for (let option in allSectionWiseQuestions.questionInfo.optionMap) {
        optionLists.push({
          label: allSectionWiseQuestions.questionInfo.optionMap[option],
          value: option,
        });
      }
      setSectionOptions(optionLists);
    }
    if (allSectionWiseQuestions?.sectionList?.sectionWiseQuestionIds) {
      let sectionWiseQuestionkeys = Object.keys(
        allSectionWiseQuestions?.sectionList?.sectionWiseQuestionIds
      );
      setAllSection(sectionWiseQuestionkeys);
    }
  }, [allSectionWiseQuestions]);

  const optionBasedSurveyTerminated = () => {
    const payload = { ...surveySelectedQuestionOption };
    const dependentQuesMapObject = {};
    const multipleSectionDependentKeys = {};
    for (const tab in payload) {
      dependentQuesMapObject[tab] = {};
      multipleSectionDependentKeys[tab] = {};
      for (const sectionId in payload[tab]) {
        dependentQuesMapObject[tab][sectionId] = payload[tab][sectionId].map(
          (item) =>
            // Added this if condition because if we remove main option then updated questionId not set there so we set that questionId here in Number format
            item.questionId ? item.questionId : Number(item.value.split("_")[0])
        );
        multipleSectionDependentKeys[tab][sectionId] = payload[tab][
          sectionId
        ].map((item) => item.value);
      }
    }

    const oRequest = {
      communityId,
      languageId,
      parentCheck:
        allSectionWiseQuestions.questionInfo.subQuestionId === null
          ? true
          : false,
      surveySectionQuestionId: allSectionWiseQuestions.questionInfo.questionId,
      subQuestionId: allSectionWiseQuestions.questionInfo.subQuestionId,
      dependentQuesMap: dependentQuesMapObject,
      multipleSectionDependentKeys,
      sectionId: allSectionWiseQuestions?.sectionId,
    };
    setLoading(true);
    API.post(URL.updateMultiSectionDependency, oRequest)
      .then(({ data }) => {
        const updatedStatus = data.data ? data.data : [];
        setLoading(false);
        successAlert(updatedStatus);
        toggleModal(false);
      })
      .catch((error) => {
        setLoading(false);
        showAlert();
        const errorObj = {
          component: "QuestionBasedSectionTerminated",
          method: "optionBasedSurveyTerminated",
          error,
        };
        logError(errorObj);
      });
  };
  const handleOptionChange = (p_value) => {
    setSelectedOptionLists(p_value);
    setActiveTab(p_value[0]?.value);
    const optionsList = Object.keys(surveySelectedQuestionOption);
    if (optionsList.length > p_value.length) {
      // This if condition call when you remove option from option list
      let object = {};
      optionsList.forEach((o) => {
        const match = p_value.findIndex((p) => p.value == o);
        if (match !== -1) {
          object = {
            ...object,
            [o]: surveySelectedQuestionOption[o],
          };
        }
      });
      setSurveySelectedQuestionOption(object);
    }
  };
  const handleSurveyQuestionsOptionChange = (
    p_value,
    sectionId,
    currentTab
  ) => {
    setSurveySelectedQuestionOption((prev) => ({
      ...prev,
      [currentTab]: {
        ...prev[currentTab],
        [sectionId]: p_value,
      },
    }));
  };

  const renderTerminatedSections = () => {
    // This function write because if we open second accordion then first accordion is closed
    const terminatedSections =
      allSection.length > 0 ? (
        allSection.map((sectionWiseQuestionkey) => {
          let languageWiseQuestions =
            allSectionWiseQuestions?.sectionList?.sectionWiseQuestionIds[
              sectionWiseQuestionkey
            ][languageId];
          let sectionName = sectionWiseQuestionkey?.split("_")[0];
          let sectionId = sectionWiseQuestionkey?.split("_")[1];
          let surveyQuestionOptionList = [];
          languageWiseQuestions.map((languageWiseQuestion) => {
            if (
              allSectionWiseQuestions?.questionInfo?.questionId !==
              languageWiseQuestion?.questionId
            ) {
              surveyQuestionOptionList.push({
                label: languageWiseQuestion.questionName,
                value: languageWiseQuestion.questionIdentifier,
                questionId: languageWiseQuestion.questionId,
              });
            }
          });
          return (
            <Card key={sectionId}>
              <Accordion.Toggle
                as={Card.Header}
                eventKey={sectionId}
                data-id={sectionId}
              >
                {sectionName}
              </Accordion.Toggle>
              <Accordion.Collapse
                eventKey={sectionId}
                data-id={sectionId}
                className="terminated-option-acoordion"
              >
                <Card.Body>
                  <Form.Group>
                    <Form.Label>Please Select Question List</Form.Label>
                    <Select
                      name={`type#${languageId}`}
                      placeholder={t("Please Select Option")}
                      options={surveyQuestionOptionList}
                      onChange={(e) =>
                        handleSurveyQuestionsOptionChange(
                          e,
                          sectionId,
                          activeTab
                        )
                      }
                      isMulti={true}
                      value={
                        surveySelectedQuestionOption?.[activeTab]?.[
                          sectionId
                        ] || []
                      }
                      closeMenuOnSelect={false}
                    />
                  </Form.Group>
                </Card.Body>
              </Accordion.Collapse>
            </Card>
          );
        })
      ) : (
        <div className="my-2">
          <strong>{t("Sections Not Found")}</strong>
        </div>
      );
    return <Accordion key="question">{terminatedSections}</Accordion>;
  };
  return (
    <>
      <Loader isLoading={loading} />
      <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
        <ModalHeader toggle={toggleModal}>
          {t("Multiple Section Based Question Selection")}
          <Button
            variant="primary"
            className="userDetailBtn"
            onClick={() => toggleModal(false)}
          >
            <i className=" fa fa-window-close color-white "></i>
          </Button>
        </ModalHeader>
        <ModalBody>
          <Card className="border-0 text-black terminated-question-card">
            <Card.Body>
              <TabPane key={`tabpane-${languageId}`}>
                <Form.Group>
                  <Form.Label>
                    {allSectionWiseQuestions?.questionInfo?.title}
                  </Form.Label>
                  <Select
                    name={`type#${languageId}`}
                    placeholder={t("Please Select Option")}
                    options={sectionOptions}
                    onChange={(e) => handleOptionChange(e)}
                    isMulti={true}
                    value={selectedOptionLists}
                  />
                </Form.Group>
                <Form.Group>
                  {selectedOptionLists.length > 0 && (
                    <Nav tabs className="gap-10">
                      {selectedOptionLists.map((selectedOptionList, index) => {
                        return (
                          <NavItem key={index + 1}>
                            <NavLink
                              onClick={() =>
                                setActiveTab(selectedOptionList?.value)
                              }
                              className={`${
                                activeTab == selectedOptionList?.value
                                  ? "active"
                                  : ""
                              }`}
                            >
                              {t(selectedOptionList.label)}
                            </NavLink>
                          </NavItem>
                        );
                      })}
                    </Nav>
                  )}
                </Form.Group>
                {selectedOptionLists.length > 0 && (
                  <TabContent
                    activeTab={activeTab}
                    className="tab-content-survey"
                  >
                    <FormGroup>{renderTerminatedSections()}</FormGroup>
                  </TabContent>
                )}
              </TabPane>
            </Card.Body>
          </Card>
        </ModalBody>
        <ModalFooter>
          <Button
            variant="primary"
            onClick={() => optionBasedSurveyTerminated()}
          >
            {t("Save")}
          </Button>
        </ModalFooter>
      </Modal>
    </>
  );
};

export default QuestionBasedSectionTerminated;
