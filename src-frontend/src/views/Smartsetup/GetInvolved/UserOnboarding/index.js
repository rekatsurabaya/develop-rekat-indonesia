import React, { useState, useEffect } from "react";
import { connect } from "react-redux";
import { Row, Col, Button, Accordion, Card, Form } from "react-bootstrap";
import { CustomInput } from "reactstrap";
import { useTranslation } from "react-i18next";
import {
  successAlert,
  showAlert,
  successWarning,
} from "../../../../components/core/errorhandling";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import Loader from "../../../../components/loaders/loader";
import AddQuestionModal from "./AddQuestionModal";
import AddDependantQuestionModal from "./AddDependantQuestionModal";
import AddCloneRegistrationFormModal from "./AddCloneRegistrationFormModal";
import AddIndicatorModal from "../../GetInvolved/Surveys/AddIndicatorModal";
import {
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
} from "reactstrap";

const RegFormContentId = 73;

const Useronboarding = ({ UUID, languageId, isCloningAVailable }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [addQuestionModal, setaddQuestionModal] = useState(false);
  const [questionList, setquestionList] = useState([]);
  const [currentQuestion, setcurrentQuestion] = useState(null);

  const [parentNode, setparentNode] = useState(null);
  const [ParentcurrentQuestion, setParentcurrentQuestion] = useState(null);
  const [ParentQuestionName, setParentQuestionName] = useState(null);
  const [addDepQuestionModal, setaddDepQuestionModal] = useState(false);
  const [currentDpendantQuestion, setcurrentDpendantQuestion] = useState(null);
  const [isSliderDropdownOpen, setisSliderDropdownOpen] = useState(false);
  const [sliderOption, setsliderOption] = useState([]);
  const [selectedSlider, setselectedSlider] = useState(null);
  const [addCloneRegistrationFormModal, setCloneRegistrationFormModal] =
    useState(false);
  const [addIndicatorModal, setAddIndicatorModal] = useState(false);
  const [aliseNameData, setAliseNameData] = useState([]);
  const [districtOptionList, setDistrictOptionList] = useState([]);
  const [formactive, setformactive] = useState(false);
  const [showAllQuestions, setShowAllQuestions] = useState(false);

  useEffect(() => {
    let oReqLocationMasterList = {
      communityId: UUID,
      countryIds: [],
      levelId: 1,
    };
    API.post(
      URL.getMasterLocationDataUsingCommunityId,
      oReqLocationMasterList
    ).then((res) => {
      const data = res?.data?.data?.[0];

      if (data) {
        const masterLocationCommunityIds = data;
        const democraticObject = Object.keys(masterLocationCommunityIds);
        const democraticKeys = democraticObject.filter((o) => {
          if (!o.includes("World" || "WORLD" || "World")) {
            return o;
          }
        });
        setDistrictOptionList(masterLocationCommunityIds[democraticKeys[0]]);
        const alisNameKeys = Object.keys(
          masterLocationCommunityIds[democraticKeys[0]] || {}
        );
        const aliseNameData = alisNameKeys.map((alisNameKey) => {
          return alisNameKey.split("@#")[0];
        });
        setAliseNameData(aliseNameData);
      }
    });
  }, []);

  useEffect(() => {
    let oRequest = {
      communityId: UUID,
    };
    let oMasterView = API.post(URL.getMasterViewTypeList, oRequest),
      oContentList = API.post(URL.getcontentListByCommunityId, oRequest);

    Promise.all([oMasterView, oContentList])
      .then(([masterData, contentData]) => {
        let aMaster = masterData.data.data ? masterData.data.data : [],
          aContentList = contentData.data.data
            ? contentData.data.data.contentTypeList
            : [],
          oRegForm = aContentList.filter(
            ({ contentId }) => contentId === RegFormContentId
          )[0],
          oDefType = oRegForm
            ? aMaster.filter(({ viewId }) => viewId === oRegForm.viewId)[0]
            : null,
          bisActive = oRegForm ? oRegForm.isactive : false;

        setselectedSlider(oDefType ? oDefType : null);
        setsliderOption(aMaster);
        setformactive(bisActive);
        loadQuestions();
      })
      .catch((e) => {
        console.log(e);
        showAlert();
      });
  }, [UUID, languageId, showAllQuestions]);

  useEffect(() => {
    if (currentQuestion) {
      toggleQuestionModal();
    }
  }, [currentQuestion]);
  useEffect(() => {
    if (ParentcurrentQuestion) {
      toggleDependantModal();
    }
  }, [ParentcurrentQuestion]);

  const toggleQuestionModal = () => {
    if (addQuestionModal) {
      setcurrentQuestion(null);
    }
    setaddQuestionModal((prev) => !prev);
  };

  const toggleIndicatorModal = () => {
    setAddIndicatorModal((prev) => !prev);
  };

  const toggleDependantModal = () => {
    if (addDepQuestionModal) {
      setparentNode(null);
      setParentcurrentQuestion(null);
      setParentQuestionName(null);
      setcurrentDpendantQuestion(null);
    }
    setaddDepQuestionModal((prev) => !prev);
  };

  const handleShowAllQuestions = () => {
    setShowAllQuestions((prev) => !prev);
  };

  const resetPage = () => {
    // setquestionList([]);
    setcurrentQuestion(null);
    setparentNode(null);
    setParentcurrentQuestion(null);
    setParentQuestionName(null);
    setcurrentDpendantQuestion(null);
  };

  const loadQuestions = () => {
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
    };
    API.post(URL.getRegistrationQuestionsForDashboard, oRequest)
      .then(({ data }) => {
        let activeQues = data.data.filter(
          (ele) => ele.questionList[0].isActive == true
        );
        if (showAllQuestions == true) {
          setquestionList(data.data ? data.data : []);
        } else {
          setquestionList(data.data ? activeQues : []);
        }
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        console.log(e);
        showAlert();
      });
  };

  const addQuestion = (p_data, p_isMandatory, p_isValidation) => {
    setLoading(true);
    let aQuestionData = [];
    for (let l in p_data) {
      let nominals = p_data[l].nominals ? p_data[l].nominals : [],
        oMap = {},
        aDepQuestion = p_data[l].dependantQuestion
          ? p_data[l].dependantQuestion
          : [],
        aDepOptions = p_data[l].dependantOptions
          ? p_data[l].dependantOptions
          : [];
      nominals.forEach((e, index) => {
        oMap[`${index + 1}`] = e;
      });
      aQuestionData.push({
        dependentQuestionsList: [],
        description: p_data[l].title,
        isActive: true,
        isMandatory: p_isMandatory,
        isValidation: p_isValidation,
        languageId: l,
        optionMap: oMap,
        name: p_data[l].name,
        question: p_data[l].name,
        title: p_data[l].title,
        type: p_data[l].type.value,
        validations: [],
        dependentQuestion: aDepQuestion,
        dependentOption: aDepOptions,
        commonIdentifier: p_data[l].commonIdentifier,
        imageTags: p_data[l].imageTags,
      });
    }
    let oRequest = {
      communityId: UUID,
      registrationQuestionnaireList: aQuestionData,
    };
    API.post(URL.addRegistrationQuestion, oRequest)
      .then((res) => {
        resetPage();
        loadQuestions();
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
    toggleQuestionModal();
  };

  const onEditQuestion = (evt, p_data) => {
    evt.stopPropagation();
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      questionId: p_data.questionId,
    };
    API.post(URL.getRegistrationQuestionsById, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [];
        setcurrentQuestion(aData);
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        showAlert();
      });
  };

  const editQuestion = (p_data, p_isMandatory, p_isValidation) => {
    setLoading(true);
    let aQuestionData = [];
    for (let l in p_data) {
      let nominals = p_data[l].nominals ? p_data[l].nominals : [],
        oMap = {},
        // iTags = [],
        aDepQuestion = p_data[l].dependantQuestion
          ? p_data[l].dependantQuestion
          : [],
        aDepOptions = p_data[l].dependantOptions
          ? p_data[l].dependantOptions
          : [];
      nominals.forEach((e, index) => {
        oMap[`${index + 1}`] = e;
      });
      // nominals.forEach((e, index) => {
      //   iTags[`${index + 1}`] = e;
      // });
      aQuestionData.push({
        dependentQuestionsList: [],
        id: currentQuestion[0].questionId,
        description: p_data[l].title,
        isActive: true,
        isMandatory: p_isMandatory,
        isValidation: p_isValidation,
        languageId: l,
        optionMap: oMap,
        name: p_data[l].name,
        question: p_data[l].name,
        title: p_data[l].title,
        type: p_data[l].type ? p_data[l].type.value : "",
        validations: [],
        dependentOption: aDepOptions,
        dependentQuestion: aDepQuestion,
        commonIdentifier: p_data[l].commonIdentifier,
        imageTags: p_data[l].imageTags,
      });
    }
    let oRequest = {
      communityId: UUID,
      registrationQuestionnaireList: aQuestionData,
    };
    API.post(URL.editRegistrationQuestions, oRequest)
      .then((res) => {
        resetPage();
        loadQuestions();
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
    toggleQuestionModal();
  };

  const onEditDepQuestion = (evt, p_data, p_parent) => {
    evt.stopPropagation();
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      questionId: p_data.questionId,
      subQuestionId: p_data.subQuestionId,
    };
    API.post(URL.getRegistrationQuestionsById, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [];
        setcurrentDpendantQuestion(aData);
        let oParentRequest = {
          communityId: UUID,
          questionId: p_parent.questionId,
          subQuestionId: p_parent.subQuestionId,
        };
        API.post(URL.getRegistrationQuestionsById, oParentRequest)
          .then(({ data }) => {
            let aData = data.data ? data.data : [];
            setParentcurrentQuestion(aData);
            setParentQuestionName(aData);
            setLoading(false);
          })
          .catch((e) => {
            console.log(e);
          });
      })
      .catch((e) => {
        console.log(e);
        showAlert();
      });
  };

  const editDepQuestion = (p_data, p_isMandatory, p_isValidation) => {
    setLoading(true);
    let aQuestionData = [];
    for (let l in p_data) {
      let nominals = p_data[l].nominals ? p_data[l].nominals : [],
        oMap = {};
      nominals.forEach((e, index) => {
        oMap[`${index + 1}`] = e;
      });
      aQuestionData.push({
        childQuestionList: [],
        description: p_data[l].title,
        isActive: true,
        isMandatory: p_isMandatory,
        isValidation: p_isValidation,
        languageId: l,
        optionMap: oMap,
        name: p_data[l].name,
        question: p_data[l].name,
        title: p_data[l].title,
        type: p_data[l].type ? p_data[l].type.value : p_data[1].type.value,
        // selectedOption: p_data[l].dependant ? p_data[l].dependant.value * 1 : '',
        selectedOption: Array.isArray(p_data[l].dependant)
          ? p_data[l].dependant.map(({ value }) => value * 1)
          : [],
        validations: [],
        commonIdentifier: p_data[l].commonIdentifier,
        imageTags: p_data[l].imageTags,
      });
    }
    let oRequest = {
      communityId: UUID,
      dependentQuestionsList: aQuestionData,
      questionId: currentDpendantQuestion[0].questionId,
      subQuestionId: currentDpendantQuestion[0].subquestionId,
      dependentSubQuestionId: ParentcurrentQuestion[0].subquestionId,
    };
    API.post(URL.editRegistrationDependentQuestions, oRequest)
      .then((res) => {
        resetPage();
        loadQuestions();
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
    toggleDependantModal();
  };

  const onAddDepQuestion = (evt, p_data, p_isNested, p_parent) => {
    evt.stopPropagation();
    setLoading(true);
    setparentNode({ ...p_data, isNested: !!p_isNested });
    let oRequest = {
      communityId: UUID,
      questionId: p_data.questionId,
      subQuestionId: p_data.subQuestionId,
    };
    API.post(URL.getRegistrationQuestionsById, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [];
        setParentcurrentQuestion(aData);
        if (p_data) {
          let oParentRequest = {
            communityId: UUID,
            questionId: p_data.questionId,
            subQuestionId: p_data.subQuestionId,
          };
          API.post(URL.getRegistrationQuestionsById, oParentRequest)
            .then(({ data }) => {
              let aData = data.data ? data.data : [];
              setParentQuestionName(aData);
              setLoading(false);
            })
            .catch((e) => {
              console.log(e);
            });
        }
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        showAlert();
      });
  };

  const addDepQuestion = (p_data, p_isMandatory, p_isValidation) => {
    setLoading(true);
    let aQuestionData = [];
    for (let l in p_data) {
      let nominals = p_data[l].nominals ? p_data[l].nominals : [],
        oMap = {};
      nominals.forEach((e, index) => {
        oMap[`${index + 1}`] = e;
      });
      aQuestionData.push({
        childQuestionList: [],
        description: p_data[l].title,
        isActive: true,
        isMandatory: p_isMandatory,
        isValidation: p_isValidation,
        languageId: l,
        optionMap: oMap,
        name: p_data[l].name,
        question: p_data[l].name,
        title: p_data[l].title,
        type: p_data[l].type.value,
        commonIdentifier: p_data[l].commonIdentifier,
        // selectedOption: p_data[l].dependant ? p_data[l].dependant.value * 1 : '',
        selectedOption: Array.isArray(p_data[l].dependant)
          ? p_data[l].dependant.map(({ value }) => value * 1)
          : [],
        validations: [],
        imageTags: p_data[l].imageTags,
      });
    }
    let oRequest = {
      communityId: UUID,
      dependentQuestionsList: aQuestionData,
      questionId: parentNode.questionId,
      subQuestionId: parentNode.subQuestionId,
    };
    API.post(URL.addRegistrationDependentQuestions, oRequest)
      .then((res) => {
        resetPage();
        loadQuestions();
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
    toggleDependantModal();
  };

  const handleActivation = (evt, p_data, p_isDep) => {
    evt.stopPropagation();
    successWarning(
      t("Confirm"),
      t("Do You want to toggle Registration section Activation"),
      (willDelete) => {
        if (willDelete) {
          setLoading(true);
          let oRequest = {
              communityId: UUID,
              isActive: !p_data.isActive,
              languageId: languageId,
            },
            sURL = "";
          if (p_isDep) {
            oRequest.subQuestionId = p_data.subQuestionId;
            sURL = URL.inactiveRegistrationDependentQuestion;
          } else {
            oRequest.questionId = p_data.questionId;
            sURL = URL.inactiveRegistrationQuestion;
          }
          API.post(sURL, oRequest)
            .then(({ data }) => {
              resetPage();
              loadQuestions();
            })
            .catch((e) => {
              setLoading(false);
              showAlert();
            });
        }
      }
    );
  };

  const onMoveQuestion = (evt, p_data, p_parent, p_from, p_to) => {
    evt.stopPropagation();
    let aFinalList = [];
    if (!p_parent) {
      aFinalList = questionList.map(({ questionList }) => questionList[0]);
    } else {
      aFinalList = p_parent.dependentQuestionsList;
    }
    let aQuestion = aFinalList.slice(),
      nLen = aQuestion.length,
      nTarget = p_to === -1 ? nLen - 1 : p_to > nLen - 1 ? 0 : p_to;
    if (aQuestion.length !== 1) {
      setLoading(true);
      let oNode = aQuestion.splice(p_from, 1)[0];
      aQuestion.splice(nTarget, 0, oNode);
      let oRequest = {
        communityId: UUID,
        questionId: p_parent ? p_data.questionId : 0,
        registrationQuestionSequenceList: aQuestion.map(
          ({ questionId, subQuestionId }, index) => {
            return {
              questionId: subQuestionId ? subQuestionId : questionId,
              sequenceId: index + 1,
            };
          }
        ),
        subQuestionId:
          p_parent && p_parent.subQuestionId ? p_parent.subQuestionId : null,
      };
      API.post(URL.rearrangeRegistrationQuestions, oRequest)
        .then(({ data }) => {
          resetPage();
          loadQuestions();
        })
        .catch((e) => {
          setLoading(false);
          showAlert();
        });
    }
  };

  const renderAccordion = (p_questionList, p_isDep, p_parent) => {
    let oAccord = p_questionList.map((e, index) => {
      let questionList,
        id,
        name,
        title,
        dependentQuestionsList,
        oQues,
        isActive = true,
        oParent = null;
      if (!p_isDep) {
        questionList = e.questionList;
        id = questionList[0].id;
        name = questionList[0].name;
        title = questionList[0].title;
        dependentQuestionsList = questionList[0].dependentQuestionsList;
        isActive = questionList[0].isActive;
        oQues = questionList[0];
        oParent = questionList[0];
      } else {
        id = e.id;
        name = e.name;
        title = e.title;
        dependentQuestionsList = e.dependentQuestionsList;
        oQues = e;
        isActive = e.isActive;
        oParent = e;
      }
      let activeDependentQuestionsList = dependentQuestionsList.filter(
        (ele) => ele.isActive == true
      );
      return (
        <Card key={id}>
          <Accordion.Toggle as={Card.Header} eventKey={id} data-id={id}>
            {name}
            <div className="float-right">
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Add Dependant Question")}
                onClick={(evt) =>
                  onAddDepQuestion(evt, oQues, p_isDep, p_parent)
                }
              >
                <i className="fa fa-plus"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Edit Question")}
                onClick={(evt) => {
                  if (p_isDep) {
                    onEditDepQuestion(evt, oQues, p_parent);
                  } else {
                    onEditQuestion(evt, oQues);
                  }
                }}
              >
                <i className="fa fa-pencil-alt"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Archive Question")}
                onClick={(evt) => onArchiveQuestion(evt, e)}
              >
                <i className="fa fa-trash-alt"></i>
              </button>

              <button
                className="btn btn-sm btn-custom bg-transparent"
                type="button"
                title="Move Content Down"
                onClick={(evt) =>
                  onMoveQuestion(evt, e, p_parent, index, index + 1)
                }
              >
                <i className="fa fa-long-arrow-alt-down"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent"
                type="button"
                title="Move Content Up"
                onClick={(evt) =>
                  onMoveQuestion(evt, e, p_parent, index, index - 1)
                }
              >
                <i className="fa fa-long-arrow-alt-up"></i>
              </button>
              <button
                className={`mx-1 btn btn-sm ${
                  isActive ? "bg-success" : "bg-danger"
                }`}
                type="button"
                title="Toggle Activation"
                onClick={(evt) => handleActivation(evt, oQues, p_isDep)}
              >
                {isActive ? t("Active") : t("In Active")}
              </button>
            </div>
          </Accordion.Toggle>
          <Accordion.Collapse eventKey={id} data-id={id}>
            <Card.Body>
              {showAllQuestions == true
                ? dependentQuestionsList &&
                  dependentQuestionsList.length > 0 &&
                  renderAccordion(dependentQuestionsList, true, oParent)
                : dependentQuestionsList &&
                  dependentQuestionsList.length > 0 &&
                  renderAccordion(
                    dependentQuestionsList.filter(
                      (ele) => ele.isActive == true
                    ),
                    true,
                    oParent
                  )}
            </Card.Body>
          </Accordion.Collapse>
        </Card>
      );
    });
    return <Accordion key={0}>{oAccord}</Accordion>;
  };

  const selectedSliderViewOption = (data) => {
    setLoading(true);
    setselectedSlider(data);
    let oRequest = {
      communityId: UUID,
      contentId: RegFormContentId,
      viewId: data.viewId,
      viewType: data.viewType,
    };
    API.post(URL.getdefineViewTypeForContentList, oRequest)
      .then(({ data }) => {
        setLoading(false);
        successAlert(t("View type changed successfully"), () => {
          //setReloadPage((prev) => !prev);
        });
      })
      .catch((e) => {
        setLoading(false);
      });
  };

  const toggleCloneRegistrationFormModal = () => {
    setCloneRegistrationFormModal((prev) => !prev);
  };

  const registrationFormCloning = (p_data) => {
    toggleCloneRegistrationFormModal();
    let aList = [];
    for (let i in p_data) {
      let aQuestions = [];
      for (let j in p_data[i]) {
        if (p_data[i][j]) {
          aQuestions.push(j * 1);
        }
      }
      if (aQuestions.length > 0) {
        aList.push({
          communityId: i,
          questions: aQuestions,
        });
      }
    }
    let oRequest = {
      languageId: languageId,
      questionList: aList,
      targetCommunityId: UUID,
    };
    if (aList.length > 0) {
      setLoading(true);
      API.post(URL.cloneMultipleRegistrationQuestions, oRequest)
        .then(({ data }) => {
          loadQuestions();
        })
        .catch((e) => {
          setLoading(false);
          console.log(e);
        });
    }
  };

  const handlFormActivation = ({ target }) => {
    setformactive((prev) => !prev);
    let oRequest = {
      communityId: UUID,
      isactive: target.checked,
    };
    setLoading(true);
    API.put(URL.showRegistrationContentList, oRequest)
      .then(({ data }) => {
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        console.log(e);
      });
  };

  const onArchiveQuestion = (evt, p_data) => {
    evt.stopPropagation();
    // setLoading(true);
    successWarning(
      p_data.name,
      t("Do you want to delete information, it won't be recoverable"),
      (willDelete) => {
        if (willDelete) {
          let oRequest = {
            registrationQtnIds: p_data.questionList
              ? [p_data.questionList[0].id]
              : [p_data.id],
          };
          API.post(URL.archiveRegistrationQuestions, oRequest)
            .then(({ data }) => {
              resetPage();
              loadQuestions();
            })
            .catch((e) => {
              setLoading(false);
              showAlert();
            });
        }
      }
    );
  };

  return (
    <>
      <Loader isLoading={loading} />
      {addCloneRegistrationFormModal && (
        <AddCloneRegistrationFormModal
          isOpen={addCloneRegistrationFormModal}
          toggleModal={toggleCloneRegistrationFormModal}
          registrationForm={registrationFormCloning}
        />
      )}
      {addQuestionModal && (
        <AddQuestionModal
          isOpen={addQuestionModal}
          toggleModal={toggleQuestionModal}
          addQuestion={addQuestion}
          currentQuestion={currentQuestion}
          editQuestion={editQuestion}
          aliseNameData={aliseNameData}
        />
      )}

      {addIndicatorModal && (
        <AddIndicatorModal
          isOpen={addIndicatorModal}
          toggleModal={toggleIndicatorModal}
        />
      )}

      {addDepQuestionModal && (
        <AddDependantQuestionModal
          toggleModal={toggleDependantModal}
          isOpen={addDepQuestionModal}
          addDepQuestion={addDepQuestion}
          parent={ParentcurrentQuestion}
          ParentQuestionName={ParentQuestionName}
          currentQuestion={currentDpendantQuestion}
          editDepQuestion={editDepQuestion}
          aliseNameData={aliseNameData}
          districtOptionList={districtOptionList}
        />
      )}
      <Row>
        <Col sm="6">
          <Dropdown
            className="d-inline mr-3"
            isOpen={isSliderDropdownOpen}
            toggle={() => setisSliderDropdownOpen((prev) => !prev)}
          >
            <DropdownToggle caret outline color="light">
              {selectedSlider ? selectedSlider.viewType : t("Select View Type")}
            </DropdownToggle>
            <DropdownMenu>
              {sliderOption.map((ele, ind) => (
                <DropdownItem
                  key={ind}
                  onClick={(e) => selectedSliderViewOption(ele)}
                >
                  {ele.viewType}
                </DropdownItem>
              ))}
            </DropdownMenu>
          </Dropdown>
        </Col>
        <Col sm="3" className="text-right text-white">
          <Form.Group className="showalltoggle">
            <Form.Label
              className="showalltoggletext"
              htmlFor="customeSwitchShowAllQuestions"
            >
              {t("Show All Questions")}
            </Form.Label>
            <CustomInput
              type="switch"
              id="customeSwitchShowAllQuestions"
              name="toggle"
              checked={showAllQuestions}
              onChange={handleShowAllQuestions}
            />
          </Form.Group>
        </Col>
        <Col sm="3" className="text-right text-white">
          <Form.Group className="showalltoggle">
            <Form.Label className="showalltoggletext" htmlFor="customeSwitch">
              {t("Toggle Form Activation")}
            </Form.Label>
            <CustomInput
              type="switch"
              id="customeSwitch"
              name="toggle"
              checked={formactive}
              onChange={handlFormActivation}
            />
          </Form.Group>
        </Col>
        <Col sm="6" className="text-left my-3">
          {isCloningAVailable && (
            <Button
              variant="primary"
              onClick={toggleCloneRegistrationFormModal}
            >
              {t("Clone Registration Form")}
            </Button>
          )}
        </Col>
        <Col sm="6" className="text-right my-3">
          <Button variant="primary" onClick={toggleIndicatorModal}>
            {t("Add Indicator")}
          </Button>
          <Button
            variant="primary"
            className="ml-2"
            onClick={toggleQuestionModal}
          >
            {t("Add Question")}
          </Button>
        </Col>
        <Col>
          {questionList.length > 0 ? (
            renderAccordion(questionList)
          ) : (
            <div className="my-2 text-white">
              <strong>{t("Questions not found")}</strong>
            </div>
          )}
        </Col>
      </Row>
    </>
  );
};
const mapStateToProps = ({
  communityData,
  selectedLang,
  isCloningAVailable,
}) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
    languageId: selectedLang.languageId,
    isCloningAVailable,
  };
};

export default connect(mapStateToProps, null)(Useronboarding);
