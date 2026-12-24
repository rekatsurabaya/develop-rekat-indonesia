import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
import {
  Row,
  Col,
  Button,
  Accordion,
  Card,
  Badge,
  Form,
  Dropdown,
  Table,
} from "react-bootstrap";
import _ from "lodash";
import { useTranslation } from "react-i18next";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import Loader from "../../../../components/loaders/loader";
import AddSurveyModal from "./AddSurveyModal";
import AddIndicatorModal from "./AddIndicatorModal";
import {
  successWarning,
  showAlert,
} from "../../../../components/core/errorhandling";
import AddSectionModal from "./AddSectionModal";
import AddQuestionModal from "./AddQuestionModal";
import AddDependantqustionModal from "./AddDependantqustionModal";
import AddCloneSurveyModal from "./AddCloneSurveyModal";
import IntiateSurveyModal from "./IntiateSurveyModal";
// import {BroadCastMessage} from '../../../../services/fcm';
import Broadcastchange from "../Broadcastchange";
import AdditionalConfModal from "./AdditionalConfModal";
import AddLegendModal from "./AddLegendModal";
import { Modal, ModalHeader, ModalBody, ModalFooter } from "reactstrap";
import Select from "react-select";
import AddSurveyCategoryModal from "./AddSurveyCategoryModal";
import { RoleManagementUtils } from "../../../User/Rolemanagement/RoleManagementUtils";
import { CustomInput } from "reactstrap";
import QuestionBasedSectionTerminated from "./QuestionBasedSectionTerminated";
import { logError } from "../../../../helper/auth";
import AddBroadCastModal from "./AddBroadCastModal";
import { FcmNotification, BroadCastMessage } from "../../../../services/fcm";

const Survey = ({ UUID, languageList, languageId, isCloningAVailable }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  /* Survey */
  const [surveyList, setsurveyList] = useState([]);
  const [surveySections, setsurveySections] = useState(null);
  const [addSurveyModal, setaddSurveyModal] = useState(false);
  const [addIndicatorModal, setAddIndicatorModal] = useState(false);
  const [showAllQuestions, setShowAllQuestions] = useState(false);
  const [lat, setlat] = useState("");
  const [lng, setlng] = useState("");
  const [surveyToEdit, setsurveyToEdit] = useState(null);
  const [currentSurvey, setcurrentSurvey] = useState(null);
  /*  */
  /* Section  */
  const [addSectionModal, setaddSectionModal] = useState(false);
  const [sectionToEdit, setsectionToEdit] = useState(null);
  const [currentSection, setcurrentSection] = useState(null);
  /* Question */
  const [addQuestionModal, setaddQuestionModal] = useState(false);
  const [questionToEdit, setquestionToEdit] = useState(null);
  const [currentQuestion, setcurrentQuestion] = useState(null);
  /* Dependant Question */
  const [addDependantModal, setaddDependantModal] = useState(false);
  const [addOptionBasedModal, setAddOptionBasedModal] = useState(false);
  const [currentParentQuestion, setcurrentParentQuestion] = useState(null);
  const [allSectionWiseQuestions, setAllSectionWiseQuestions] = useState({});
  const [currentDependantQuestion, setcurrentDependantQuestion] =
    useState(null);
  const [addCloneSurveyModal, setCloneSurveyModal] = useState(false);
  /*  */

  const [currentQuestionSec, setcurrentQuestionSec] = useState(null);
  const [initiateModal, setinitiateModal] = useState(false);
  const [broadCastModal, setbroadCastModal] = useState(false);
  const [currentEditedNode, setcurrentEditedNode] = useState(null);
  const [additionalConfModal, setadditionalConfModal] = useState(false);

  /* Legend  */
  const [addLegendModal, setaddLegendModal] = useState(false);
  const [legendToEdit, setlegendToEdit] = useState(null);
  const [currentLegend, setcurrentLegend] = useState(null);

  // master survey modal
  const [AddMasterSurveyToggle, setAddMasterSurveyToggle] = useState(false);

  // category survey modal
  const [AddCategorySurveyToggle, setAddCategorySurveyToggle] = useState(false);

  const [scrollYPosition, setScrollYPosition] = useState();

  const [addBroadMessageModal, setBroadMessageModal] = useState(false);
  const [userList, setuserList] = useState([]);

  let oData;
  /* Surveys Add Edit */
  useEffect(() => {
    loadSurveys();
    navigator.geolocation.getCurrentPosition((position) => {
      setlat(position.coords.latitude);
      setlng(position.coords.longitude);
    });
    if (oData) {
      loadSections(oData.id);
    }
  }, [UUID, showAllQuestions]);

  // useEffect(() => {
  //   if(surveyList){
  //     loadSections();
  //   }
  // }, [showAllQuestions]);

  useEffect(() => {
    if (surveyToEdit) {
      toggleSurveyModal();
    }
  }, [surveyToEdit]);

  const toggleBroadCastModal = () => {
    if (broadCastModal) {
      setcurrentEditedNode(null);
    }
    setScrollYPosition(window.pageYOffset);
    setbroadCastModal((prev) => !prev);
    setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
  };

  // master survey modal start
  const toggleAddMasterSurvey = () => {
    setScrollYPosition(window.pageYOffset);
    setAddMasterSurveyToggle((prev) => !prev);
    setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
  };
  // master survey modal end

  // category survey modal start
  const toggleAddCategorySurvey = () => {
    setScrollYPosition(window.pageYOffset);
    setAddCategorySurveyToggle((prev) => !prev);
    setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
  };
  // category survey modal end

  const loadSurveys = () => {
    let oRequest = {
      communityId: UUID,
      languageId: 1,
      type: "dashboard",
    };
    API.post(URL.getSurveyByCommunityId, oRequest).then(({ data }) => {
      let aSurveys = data.data ? data.data : [];
      let activeSurveys = data.data.filter((ele) => ele.isActive == true);
      if (showAllQuestions == true) {
        setsurveyList(aSurveys);
      } else {
        setsurveyList(activeSurveys);
      }
      setLoading(false);
    });
  };

  const loadSectionBySurveyId = (p_id) => {
    let oRequest = {
      communityId: UUID,
      languageId: 1,
      surveyId: p_id,
      type: "dashboard",
    };
    API.post(URL.getSectionBySurveyId, oRequest)
      .then(({ data }) => {
        let oSec = surveySections;
        if (!surveySections) {
          oSec = {};
        }
        oSec[p_id] = data.data ? data.data : [];
        let activeOSec = {};
        activeOSec[p_id] = data.data
          ? data.data.filter((ele) => ele.isActive == true)
          : [];
        // setsurveySections(oSec);
        if (showAllQuestions == true) {
          setsurveySections(oSec);
        } else {
          setsurveySections(activeOSec);
        }
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
      });
  };

  const loadSections = (e) => {
    e.stopPropagation();
    oData = e.target.dataset;
    // if (surveySections === null || !surveySections[oData.id]) {
    setLoading(true);
    loadSectionBySurveyId(oData.id);
    // }
  };

  const loadSectionQuestions = (p_sectionId, p_surveyId) => {
    let oRequest = {
      communityId: UUID,
      languageId: 1,
      sectionId: p_sectionId,
      surveyId: p_surveyId,
    };
    API.post(URL.getSurveyQuestionsForDashboard, oRequest).then(({ data }) => {
      let aQuestion = data.data ? data.data : [],
        oStore = surveySections;
      oStore[p_surveyId].forEach((elem) => {
        if (elem.id === p_sectionId * 1) {
          let finalQuestions;
          if (showAllQuestions == true) {
            finalQuestions = aQuestion;
          } else {
            finalQuestions = aQuestion.filter(
              (ele) => ele.questionnaire[0].isActive == true
            );
          }
          elem.questions = finalQuestions.map((question) => {
            return question.questionnaire[0];
          });
        }
      });
      setsurveySections(oStore);
      setLoading(false);
    });
  };

  const loadQuestions = (e) => {
    e.stopPropagation();
    setLoading(true);
    let oQData = e.target.dataset;
    loadSectionQuestions(oQData.id, oQData.surveyid);
  };

  const onEditSurvey = (evt, p_data) => {
    evt.stopPropagation();
    setLoading(true);
    setcurrentSurvey(p_data);
    let oRequest = {
      communityId: UUID,
      surveyId: p_data.id,
    };
    API.post(URL.getSurveyById, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [];
        setsurveyToEdit(aData);
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
      });
  };

  const onDeleteSurvey = (evt, p_data, p_isActive) => {
    evt.stopPropagation();
    successWarning(
      t("Confirm"),
      p_isActive
        ? t("Do you want to set survey active")
        : t("Do you want to set survey inactive"),
      (willDelete) => {
        if (willDelete) {
          setLoading(true);
          let oRequest = {
            communityId: UUID,
            surveyId: p_data.id,
            isActive: p_isActive,
          };
          API.post(URL.deleteSurvey, oRequest)
            .then((res) => {
              resetPage();
              loadSurveys();
            })
            .catch((err) => {
              setLoading(false);
              showAlert();
            });
        }
      }
    );
  };

  const resetPage = () => {
    // setsurveySections(null);
    // setsurveyList([]);
    setsurveyToEdit(null);
    setcurrentSurvey(null);
    setcurrentSection(null);
    setcurrentQuestion(null);
    setcurrentParentQuestion(null);
    setcurrentDependantQuestion(null);
    setcurrentQuestionSec(null);
  };

  const processQuestions = (questions) => {
    return questions.reduce((result, question) => {
      const {
        label,
        children,
        isactive,
        type,
        parentid,
        optionkey,
        leveloneparentid,
      } = question;

      if (isactive) {
        if (type === "o") {
          result.push({
            questionId: parentid,
            option: label,
            optionkey: optionkey,
            additionalParam: {
              dependentquestionid: leveloneparentid,
            },
          });
        }
      }

      if (children && children.length > 0) {
        result = result.concat(processQuestions(children));
      }

      return result;
    }, []);
  };

  const addSurvey = (
    p_val,
    p_isSectionEnabled,
    p_isAIspecific,
    p_isWeightageEnabled,
    isSurveyRegistor,
    filteredSelectedReqQuesMenuList,
    selectedSurveyCategory
  ) => {
    const finalregarr = processQuestions(
      _.cloneDeep(filteredSelectedReqQuesMenuList)
    );

    setLoading(true);
    let aSurveys = [];
    for (let l in p_val) {
      aSurveys.push({
        channelType: "APP",
        description: p_val[l].description,
        iconUrl: p_val[l].iconUrl ? p_val[l].iconUrl : "",
        languageId: l,
        location: {
          coordinates: [lat, lng],
          type: "point",
        },
        name: p_val[l].name,
        isSectionEnabled: p_isSectionEnabled,
        surveyScoreFlag: p_isWeightageEnabled,
        isAIspecific: p_isAIspecific,
        specialSurvey: isSurveyRegistor,
        status: "DRAFT",
        masterCategory: selectedSurveyCategory?.id || null,
        categoryName: selectedSurveyCategory?.value || null,
      });
    }
    //"isSurveyRegistor" inside ORequest I added this condition because if that toggle is off then not pass registration data
    let oRequest = {
      communityId: UUID,
      registrationInfoFilter: isSurveyRegistor ? finalregarr : [],
      userRegistrationFilterData: isSurveyRegistor
        ? {
            userRegQuestionOptionData: RoleManagementUtils.transformFilterData(
              {
                registrationInfoFilter: finalregarr,
              },
              true
            ),
          }
        : {},
      surveyDetailsList: aSurveys,
    };
    API.post(URL.addSurvey, oRequest)
      .then((res) => {
        // broadCastSurveyAddition();
        resetPage();
        loadSurveys();
        toggleBroadCastModal();
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
    toggleSurveyModal();
  };

  const addLegend = (p_val, surveyId, languageId) => {
    setLoading(true);
    let legendVal = {};
    p_val.forEach((element) => {
      if (element.language === languageId) {
        legendVal[element.message] = element.range;
      }
    });
    let oRequest = {
      communityId: UUID,
      legends: legendVal,
      surveyId: surveyId,
      languageId: languageId,
      isActive: true,
    };

    API.post(URL.addSurveyWeightageLegendsRequest, oRequest)
      .then((res) => {
        resetPage();
        loadSurveys();
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
    toggleLegendModal();
  };

  const editSurvey = (
    p_data,
    p_isSectionEnabled,
    p_isAIspecific,
    p_isWeightageEnabled,
    isSurveyRegistor,
    filteredSelectedReqQuesMenuList,
    selectedSurveyCategory
  ) => {
    const finalregarr = processQuestions(
      _.cloneDeep(filteredSelectedReqQuesMenuList)
    );

    setLoading(true);
    let aSurveys = [];
    for (let l in p_data) {
      aSurveys.push({
        channelType: currentSurvey.channelType,
        id: currentSurvey.id,
        sequenceId: currentSurvey.sequenceId,
        description: p_data[l].description,
        location: currentSurvey.location,
        communityId: UUID,
        iconUrl: p_data[l].iconUrl ? p_data[l].iconUrl : "",
        name: p_data[l].name,
        languageId: l,
        isSectionEnabled: p_isSectionEnabled,
        isAIspecific: p_isAIspecific,
        surveyScoreFlag: p_isWeightageEnabled,
        specialSurvey: isSurveyRegistor,
        masterCategory: selectedSurveyCategory?.id || null,
        categoryName: selectedSurveyCategory?.value || null,
      });
    }
    //"isSurveyRegistor" inside ORequest I added this condition because if that toggle is off then not pass registration data
    let oRequest = {
      communityId: UUID,
      registrationInfoFilter: isSurveyRegistor ? finalregarr : [],
      userRegistrationFilterData: isSurveyRegistor
        ? {
            userRegQuestionOptionData: RoleManagementUtils.transformFilterData(
              {
                registrationInfoFilter: finalregarr,
              },
              true
            ),
          }
        : {},
      surveyDetailsList: aSurveys,
      surveyId: currentSurvey.id,
    };
    setcurrentEditedNode(currentSurvey.id);
    API.post(URL.editSurvey, oRequest)
      .then((res) => {
        resetPage();
        loadSurveys();
        toggleBroadCastModal();
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
    toggleSurveyModal();
  };

  const toggleSurveyModal = () => {
    setScrollYPosition(window.pageYOffset);
    if (addSurveyModal) {
      setsurveyToEdit(null);
      setcurrentSurvey(null);
    }
    setaddSurveyModal((prev) => !prev);
    setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
  };

  const toggleIndicatorModal = () => {
    setScrollYPosition(window.pageYOffset);
    setAddIndicatorModal((prev) => !prev);
    setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
  };

  /*  */

  /* Sections Add Edit */
  useEffect(() => {
    if (sectionToEdit) {
      toggleSectionModal();
    }
  }, [sectionToEdit]);

  useEffect(() => {
    if (legendToEdit) {
      toggleLegendModal();
    }
  }, [legendToEdit]);

  const onAddSection = (evt, p_data) => {
    evt.stopPropagation();
    setcurrentSurvey(p_data);
    toggleSectionModal();
  };

  const onBroadCastMessage = (evt, p_data) => {
    evt.stopPropagation();
    setcurrentSurvey(p_data);
    toggleBroadCastMessageModal();
  };

  const onAddLegend = (evt, p_data) => {
    evt.stopPropagation();
    setLoading(true);
    setcurrentLegend(p_data);
    let oRequest = {
      communityId: UUID,
      surveyId: p_data.id,
    };
    API.post(URL.getSurveyWeightageLegends, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [];
        setlegendToEdit(aData);
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
      });
  };

  const onEditSection = (evt, p_data) => {
    evt.stopPropagation();
    setLoading(true);
    setcurrentSection(p_data);
    let oRequest = {
      communityId: UUID,
      sectionId: p_data.id,
      surveyId: p_data.surveyId,
    };
    API.post(URL.getSectionById, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [];
        setsectionToEdit(aData);
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
        console.log(e);
      });
  };

  const onDeleteSection = (evt, p_data, p_isActive) => {
    evt.stopPropagation();
    successWarning(
      t("Confirm"),
      t("Do You want to toggle Survey section Activation"),
      (willDelete) => {
        if (willDelete) {
          setLoading(true);
          let oRequest = {
            communityId: UUID,
            // languageId:1,
            sectionId: p_data.id,
            surveyId: p_data.surveyId,
            isActive: p_isActive,
          };
          API.post(URL.deleteSurveySection, oRequest)
            .then((res) => {
              resetPage();
              loadSectionBySurveyId(oRequest.surveyId);
              // loadSurveys();
            })
            .catch((err) => {
              setLoading(false);
              showAlert();
              // console.log("err>>", err);
            });
        }
      }
    );
  };
  const toggleSectionModal = () => {
    if (addSectionModal) {
      setsectionToEdit(null);
      setcurrentSection(null);
    }
    setScrollYPosition(window.pageYOffset);
    setaddSectionModal((prev) => !prev);
    setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
  };

  const toggleBroadCastMessageModal = () => {
    setBroadMessageModal((prev) => !prev);
  };

  const toggleLegendModal = () => {
    setScrollYPosition(window.pageYOffset);
    setaddLegendModal((prev) => !prev);
    setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
  };
  const addSection = (p_data, p_isWeightageEnabled) => {
    setLoading(true);
    let aSections = [];
    for (let l in p_data) {
      aSections.push({
        description: p_data[l].description,
        languageId: l,
        name: p_data[l].name,
        sectionScoreFlag: false,
      });
    }
    let oRequest = {
      communityId: UUID,
      sectionDetailsList: aSections,
      surveyId: currentSurvey.id,
      surveyQuestionnaireList: [],
    };
    API.post(URL.addSectionAndSectionQuestion, oRequest)
      .then((res) => {
        resetPage();
        loadSectionBySurveyId(oRequest.surveyId);
        // loadSurveys();
        // setLoading(false);
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
        console.log("err>>", err);
      });
    toggleSectionModal();
  };
  const editSection = (p_data, p_isWeightageEnabled) => {
    setLoading(true);
    let aSections = [];
    for (let l in p_data) {
      aSections.push({
        description: p_data[l].description,
        languageId: l,
        name: p_data[l].name,
        sectionScoreFlag: false,
      });
    }
    let oRequest = {
      communityId: UUID,
      sectionDetailsList: aSections,
      sectionId: currentSection.id,
      surveyId: currentSection.surveyId,
    };

    API.post(URL.editSection, oRequest)
      .then((res) => {
        resetPage();
        loadSectionBySurveyId(oRequest.surveyId);
        // loadSurveys();
      })
      .catch((err) => {
        setLoading(false);
        console.log("err>>", err);
        showAlert();
      });
    toggleSectionModal();
  };

  // Broadcast Message
  const sendBroadCastMessage = (p_data) => {
    setLoading(true);

    let oRequest = {
        communityId: UUID,
      },
      oList = API.post(URL.getApplicantByCommunityId, oRequest);
    Promise.all([oList])
      .then(([data]) => {
        let aList = data.data || [];

        let oBroadCastRequest = {
          message: p_data["title"],
          name: p_data["description"],
          fcmId: UUID,
          page: "/layout/survey",
          users: aList?.data,
          pageService: {
            id: currentSurvey.id + "",
            type: "update",
          },
        };

        BroadCastMessage(oBroadCastRequest);
        toggleBroadCastMessageModal();
        setLoading(false);
      })
      .catch((error) => {
        console.log(error);
        setLoading(false);
      });
  };
  /* Add survey Questions */
  useEffect(() => {
    if (questionToEdit) {
      toggleQuestionModal();
    }
  }, [questionToEdit]);

  useEffect(() => {
    if (currentQuestionSec) {
      toggleQuestionModal();
    }
  }, [currentQuestionSec]);

  const onAddQuestion = (evt, p_data) => {
    evt.stopPropagation();
    setcurrentSection(p_data);
    setcurrentQuestionSec(p_data);
    // toggleQuestionModal();
  };

  const onEditQuestion = (evt, p_data, p_sectionId, p_surveyId) => {
    evt.stopPropagation();
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      questionId: p_data.id,
      sectionId: p_sectionId,
      surveyId: p_surveyId,
    };
    setcurrentQuestion({
      ...p_data,
      sectionId: p_sectionId,
      surveyId: p_surveyId,
    });
    API.post(URL.getSurveyQuestionById, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [];
        let temp = [];
        aData.forEach((element) => {
          temp.push(element);
        });
        setquestionToEdit({
          questions: temp,
          sectionId: p_sectionId,
          surveyId: p_surveyId,
        });
        setLoading(false);
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
        console.log("err>>", err);
      });
  };

  const onDeleteQuestion = (
    evt,
    p_data,
    p_sectionId,
    p_surveyId,
    p_isActive
  ) => {
    evt.stopPropagation();
    successWarning(
      t("Confirm"),
      t("Do You want to toggle Survey question activation"),
      (willDelete) => {
        if (willDelete) {
          setLoading(true);
          let oRequest = {
            // languageId: 1,
            questionId: p_data.id,
            sectionId: p_sectionId,
            isActive: p_isActive,
          };
          API.post(URL.deleteSurveySectionQuestion, oRequest)
            .then((res) => {
              resetPage();
              // loadSurveys();
              loadSectionQuestions(p_sectionId, p_surveyId);
            })
            .catch((err) => {
              setLoading(false);
              showAlert();
            });
        }
      }
    );
  };

  const toggleQuestionModal = () => {
    if (addQuestionModal) {
      setquestionToEdit(null);
      setcurrentQuestion(null);
      setcurrentQuestionSec(null);
    }
    setScrollYPosition(window.pageYOffset);
    setaddQuestionModal((prev) => !prev);
    setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
  };
  const addQuestion = (p_data, p_isMand, p_terminate) => {
    setLoading(true);
    let terminatedOptionsList = [];
    if (p_terminate) {
      terminatedOptionsList = p_data[languageId]?.teminateQues?.map((p) => {
        return p.value;
      });
    }
    let aQuestionData = [];
    for (let l in p_data) {
      let nominals = p_data[l].nominals ? p_data[l].nominals : [],
        marks = p_data[l].optionWeightAge ? p_data[l].optionWeightAge : [],
        oMap = {},
        oMapMarks = {},
        aDepQuestion = p_data[l].dependantQuestion
          ? p_data[l].dependantQuestion
          : [],
        aDepOptions = p_data[l].dependantOptions
          ? p_data[l].dependantOptions
          : [];
      nominals.forEach((e, index) => {
        oMap[`option_${index + 1}`] = e;
      });

      marks.forEach((e, index) => {
        oMapMarks[`option_${index + 1}`] = parseInt(e);
      });

      if (oMapMarks && Object.keys(oMapMarks).length === 0) {
        aQuestionData.push({
          description: p_data[l].title,
          isActive: true,
          isMandatory: p_isMand,
          languageId: l,
          optionMap: oMap,
          question: p_data[l].name,
          title: p_data[l].title,
          type: p_data[l].type.value,
          dependentQuestion: aDepQuestion,
          dependentOption: aDepOptions,
          commonIdentifier: p_data[l].commonIdentifier,
          imageTags: p_data[l].imageTags,
          terminateQues: terminatedOptionsList,
          terminateQuesFlag: p_terminate,
        });
      } else {
        aQuestionData.push({
          description: p_data[l].title,
          isActive: true,
          isMandatory: p_isMand,
          languageId: l,
          optionMap: oMap,
          optionWeightageMap: oMapMarks,
          question: p_data[l].name,
          title: p_data[l].title,
          type: p_data[l].type.value,
          dependentQuestion: aDepQuestion,
          dependentOption: aDepOptions,
          commonIdentifier: p_data[l].commonIdentifier,
          imageTags: p_data[l].imageTags,
          terminateQues: terminatedOptionsList,
          terminateQuesFlag: p_terminate,
        });
      }
    }
    let oRequest = {
      communityId: UUID,
      sectionId: currentSection.id,
      surveyId: currentSection.surveyId,
      surveyQuestionnaireList: aQuestionData,
    };

    API.post(URL.addSurveySectionQuestion, oRequest)
      .then((res) => {
        resetPage();
        loadSectionQuestions(oRequest.sectionId, oRequest.surveyId);
        // loadSurveys();
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
    toggleQuestionModal();
  };
  const editQuestion = (p_data, p_isMand, p_terminate) => {
    setLoading(true);
    let terminatedOptionsList = [];
    if (p_terminate) {
      terminatedOptionsList = p_data[languageId]?.teminateQues?.map((p) => {
        return p.value;
      });
    }
    let aQuestionData = [];
    for (let l in p_data) {
      let nominals = p_data[l].nominals ? p_data[l].nominals : [],
        marks = p_data[l].optionWeightAge ? p_data[l].optionWeightAge : [],
        oMap = {},
        oMapMarks = {},
        aDepQuestion = p_data[l].dependantQuestion
          ? p_data[l].dependantQuestion
          : [],
        aDepOptions = p_data[l].dependantOptions
          ? p_data[l].dependantOptions
          : [];
      nominals.forEach((e, index) => {
        oMap[`option_${index + 1}`] = e;
      });

      marks.forEach((e, index) => {
        oMapMarks[`option_${index + 1}`] = parseInt(e);
      });

      if (oMapMarks && Object.keys(oMapMarks).length === 0) {
        aQuestionData.push({
          description: p_data[l].title,
          isActive: true,
          isMandatory: p_isMand,
          languageId: l,
          id: currentQuestion.id,
          optionMap: oMap,
          question: p_data[l].name,
          title: p_data[l].title,
          type: p_data[l].type.value,
          dependentQuestion: aDepQuestion,
          dependentOption: aDepOptions,
          commonIdentifier: p_data[l].commonIdentifier,
          imageTags: p_data[l].imageTags,
          terminateQues: terminatedOptionsList,
          terminateQuesFlag: p_terminate,
        });
      } else {
        aQuestionData.push({
          description: p_data[l].title,
          isActive: true,
          isMandatory: p_isMand,
          languageId: l,
          id: currentQuestion.id,
          optionMap: oMap,
          question: p_data[l].name,
          title: p_data[l].title,
          type: p_data[l].type.value,
          dependentQuestion: aDepQuestion,
          dependentOption: aDepOptions,
          optionWeightageMap: oMapMarks,
          commonIdentifier: p_data[l].commonIdentifier,
          imageTags: p_data[l].imageTags,
          terminateQues: terminatedOptionsList,
          terminateQuesFlag: p_terminate,
        });
      }
    }
    let oRequest = {
      communityId: UUID,
      sectionId: currentQuestion.sectionId,
      surveyId: currentQuestion.surveyId,
      surveySectionQuestionnaireList: aQuestionData,
    };

    API.post(URL.editSectionQuestion, oRequest)
      .then(({ data }) => {
        resetPage();
        loadSectionQuestions(oRequest.sectionId, oRequest.surveyId);
        // loadSurveys();
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
    toggleQuestionModal();
  };
  /* Dependant Question */
  useEffect(() => {
    if (currentParentQuestion) {
      toggleDependantModal();
    }
  }, [currentParentQuestion]);

  const optionBasedSectionTerminatedRoot = (
    evt,
    p_data,
    p_sectionId,
    p_surveyId
  ) => {
    setLoading(true);
    let getRequest = {
      communityId: UUID,
      questionId: p_data.id,
      sectionId: p_sectionId,
      surveyId: p_surveyId,
    };

    const oRequest = {
      communityId: UUID,
      surveyId: p_surveyId,
      getSectionWise: true,
      sectionLanguageId: languageId,
      sectionIdWiseName: true, // set this true because section Name and Id are mapping with underscore
      allTypeDataFlag: true,
    };

    let oIndividualSectionList = API.post(
      URL.getSurveyQuestionById,
      getRequest
    );
    let oAllSectionList = API.post(URL.getParentChildQuestionIds, oRequest);
    Promise.all([oIndividualSectionList, oAllSectionList])
      .then(([individualSectionList, allSectionList]) => {
        let aData = individualSectionList.data
          ? individualSectionList.data.data
          : [];
        aData = aData.filter((e) => {
          if (e.languageId === languageId) {
            return { ...e, sectionId: p_sectionId, surveyId: p_surveyId };
          }
          return null;
        });
        setAllSectionWiseQuestions({
          ...allSectionWiseQuestions,
          sectionId: p_sectionId,
          questionInfo: aData[0],
          sectionList: allSectionList.data.data,
        });
        setLoading(false);
      })
      .catch((error) => {
        showAlert();
        const errorObj = {
          component: "QuestionBasedSectionTermoinated",
          method: "optionBasedSectionTerminatedRoot",
          error,
        };
        logError(errorObj);
        setLoading(false);
      });

    toggleOptionBasedSection();
  };

  const optionBasedSectionTerminatedNested = (
    evt,
    p_data,
    p_sectionId,
    p_surveyId
  ) => {
    setLoading(true);
    let getRequest = {
      questionId: p_data.questionId,
      sectionId: p_sectionId,
      surveyId: p_surveyId,
      subQuestionId: p_data.subQuestionId,
    };

    let oRequest = {
      communityId: UUID,
      surveyId: p_surveyId,
      getSectionWise: true,
      sectionLanguageId: languageId,
      sectionIdWiseName: true, // set this true because section Name and Id are mapping with underscore
      allTypeDataFlag: true,
    };

    let individualSectionList = API.post(URL.getSurveyQuestionById, getRequest);
    let allSectionList = API.post(URL.getParentChildQuestionIds, oRequest);

    Promise.all([individualSectionList, allSectionList])
      .then(([individualSectionList, allSectionList]) => {
        let aData = individualSectionList.data
          ? individualSectionList.data.data
          : [];
        aData = aData.filter((e) => {
          if (e.languageId === languageId) {
            return { ...e, sectionId: p_sectionId, surveyId: p_surveyId };
          }
          return null;
        });

        setAllSectionWiseQuestions({
          ...allSectionWiseQuestions,
          sectionId: p_sectionId,
          questionInfo: aData[0],
          sectionList: allSectionList.data.data,
        });
        setLoading(false);
      })
      .catch((error) => {
        setLoading(false);
        showAlert();
        const errorObj = {
          component: "Survey Index.js",
          method: "optionBasedSectionTerminatedNested",
          error,
        };
        logError(errorObj);
      });
    toggleOptionBasedSection();
  };

  const onAddDependentQuestionRoot = (evt, p_data, p_sectionId, p_surveyId) => {
    evt.stopPropagation();
    setLoading(true);
    let oRequest = {
      questionId: p_data.id,
      sectionId: p_sectionId,
      surveyId: p_surveyId,
    };
    setcurrentQuestion({
      ...p_data,
      sectionId: p_sectionId,
      surveyId: p_surveyId,
    });
    API.post(URL.getSurveySectionQuestionsById, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [];
        setcurrentParentQuestion(aData);
        setLoading(false);
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
        console.log("err>>", err);
      });
  };
  const toggleOptionBasedSection = () => {
    setScrollYPosition(window.pageYOffset);

    setAddOptionBasedModal((prev) => !prev);
    setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
  };
  const toggleDependantModal = () => {
    if (addDependantModal) {
      setcurrentDependantQuestion(null);
      setcurrentParentQuestion(null);
    }
    setScrollYPosition(window.pageYOffset);

    setaddDependantModal((prev) => !prev);
    setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
  };
  const addDepQuestion = (p_data, p_isMand, p_terminate) => {
    setLoading(true);
    let terminatedOptionsList = [];
    if (p_terminate) {
      terminatedOptionsList = p_data[languageId]?.teminateQues?.map((p) => {
        return p.value;
      });
    }
    let aQuestionData = [];
    for (let l in p_data) {
      let nominals = p_data[l].nominals ? p_data[l].nominals : [],
        oMap = {},
        oMapMarks = {},
        marks = p_data[l].optionWeightAge ? p_data[l].optionWeightAge : [];
      nominals.forEach((e, index) => {
        oMap[`option_${index + 1}`] = e;
      });

      marks.forEach((e, index) => {
        oMapMarks[`option_${index + 1}`] = parseInt(e);
      });
      aQuestionData.push({
        description: p_data[l].title,
        isActive: true,
        isMandatory: p_isMand,
        languageId: l,
        optionMap: oMap,
        weightageOptionMap: oMapMarks,
        question: p_data[l].name,
        title: p_data[l].title,
        // selectedOption: p_data[l].dependant ? p_data[l].dependant.value : '',
        selectedOption: Array.isArray(p_data[l].dependant)
          ? p_data[l].dependant.map(({ value }) => value)
          : [],
        type: p_data[l].type.value,
        terminateQues: terminatedOptionsList,
        terminateQuesFlag: p_terminate,
        commonIdentifier: p_data[l].commonIdentifier,
        imageTags: p_data[l].imageTags,
      });
    }
    let oRequest = {},
      nSectionId = currentQuestion.sectionId,
      nSurveyId = currentQuestion.surveyId;
    if (!currentQuestion.isNested) {
      oRequest = {
        communityId: UUID,
        dependentQuestionsList: aQuestionData,
        surveySectionQuestionId: currentQuestion.id,
      };
    } else {
      oRequest = {
        communityId: UUID,
        dependentQuestionsList: aQuestionData,
        subQuestionId: currentQuestion.subQuestionId,
        surveySectionQuestionId: currentQuestion.questionId,
      };
    }
    API.post(URL.addSurveyDependentQuestions, oRequest)
      .then(({ data }) => {
        resetPage();
        loadSectionQuestions(nSectionId, nSurveyId);
        // loadSurveys();
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
        console.log("err>>", err);
      });
    toggleDependantModal();
  };

  const onEditDepQuestion = (
    evt,
    p_data,
    p_sectionId,
    p_surveyId,
    p_parent
  ) => {
    evt.stopPropagation();
    setLoading(true);
    let oRequest = {
      questionId: p_data.questionId,
      sectionId: p_sectionId,
      surveyId: p_surveyId,
      subQuestionId: p_data.subQuestionId,
    };
    API.post(URL.getSurveyQuestionById, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [];
        aData = aData.map((e) => {
          return { ...e, sectionId: p_sectionId, surveyId: p_surveyId };
        });
        setcurrentDependantQuestion(aData);

        let oParentRqust = {
          communityId: UUID,
          questionId: p_parent.questionId || p_parent.id,
          sectionId: p_sectionId,
          surveyId: p_surveyId,
          subQuestionId: p_parent.subQuestionId,
        };
        API.post(URL.getSurveyQuestionById, oParentRqust)
          .then(({ data }) => {
            let aData = data.data ? data.data : [];
            setcurrentParentQuestion(aData);
            setLoading(false);
          })
          .catch((e) => {
            setLoading(false);
          });
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
        console.log("err>>", err);
      });
  };

  const editDepQuestion = (p_data, p_isMand, p_terminate) => {
    setLoading(true);
    let terminatedOptionsList = [];
    if (p_terminate) {
      terminatedOptionsList = p_data[languageId]?.teminateQues?.map((p) => {
        return p.value;
      });
    }
    let aDepQuestion = [];
    for (let l in p_data) {
      let nominals = p_data[l].nominals ? p_data[l].nominals : [],
        oMap = {};
      nominals.forEach((e, index) => {
        oMap[`option_${index + 1}`] = e;
      });

      if (p_data[l] && Object.keys(p_data[l]).length !== 0) {
        aDepQuestion.push({
          isMandatory: p_isMand,
          languageId: l,
          optionMap: oMap,
          question: p_data[l].name,
          // selectedOption: p_data[l].dependant ? p_data[l].dependant.value : '',
          selectedOption: Array.isArray(p_data[l].dependant)
            ? p_data[l].dependant.map(({ value }) => value)
            : [],
          title: p_data[l].title,
          type: p_data[l].type.value,
          commonIdentifier: p_data[l].commonIdentifier,
          imageTags: p_data[l].imageTags,
          terminateQues: terminatedOptionsList,
          terminateQuesFlag: p_terminate,
        });
      }
    }
    let oRequest = {
        communityId: UUID,
        dependentSubQuestionId: currentParentQuestion[0].subQuestionId,
        subQuestionId: currentDependantQuestion[0].subQuestionId,
        surveySectionQuestionId: currentDependantQuestion[0].questionId,
        dependentQuestionList: aDepQuestion,
      },
      nSectionId = currentDependantQuestion[0].sectionId,
      nSurveyId = currentDependantQuestion[0].surveyId;
    API.post(URL.editSurveyDependentQuestions, oRequest)
      .then(({ data }) => {
        resetPage();
        loadSectionQuestions(nSectionId, nSurveyId);
        // loadSurveys();
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
    toggleDependantModal();
  };

  const onAddDependentQuestionNested = (
    evt,
    p_data,
    p_sectionId,
    p_surveyId
  ) => {
    evt.stopPropagation();
    let aData = [];
    languageList.forEach(({ languageId }) => {
      aData.push({ ...p_data, languageId: languageId });
    });
    setcurrentQuestion({
      ...p_data,
      sectionId: p_sectionId,
      surveyId: p_surveyId,
      isNested: true,
    });
    setcurrentParentQuestion(aData);
  };
  const onDeleteDependantQuestion = (
    evt,
    p_data,
    p_id,
    p_surveyID,
    p_isActive
  ) => {
    evt.stopPropagation();
    successWarning(
      t("Confirm"),
      t("Do You want to toggle Survey question activation"),
      (willDelete) => {
        if (willDelete) {
          setLoading(true);
          let { id, questionId, languageId, subQuestionId } = p_data,
            oRequest = {
              communityId: UUID,
              subQuestionId: subQuestionId,
              // languageId: languageId,
              questionId: questionId,
              isActive: p_isActive,
            };
          API.post(URL.deleteSurveySectionDependentQuestion, oRequest)
            .then((res) => {
              resetPage();
              loadSectionQuestions(p_id, p_surveyID);
              // loadSurveys();
            })
            .catch((err) => {
              setLoading(false);
              showAlert();
            });
        }
      }
    );
  };

  const handleShowAllQuestions = () => {
    setShowAllQuestions((prev) => !prev);
  };

  /*  */
  const onMoveSurvey = (evt, p_data, p_sequenceId, p_id, p_from, p_to) => {
    evt.stopPropagation();
    let aSurvey = surveyList.slice(),
      nLen = aSurvey.length,
      nTarget = p_to === -1 ? nLen - 1 : p_to > nLen - 1 ? 0 : p_to;
    setLoading(true);
    if (aSurvey.length !== 1) {
      let oNode = aSurvey.splice(p_from, 1)[0];
      aSurvey.splice(nTarget, 0, oNode);
    }
    let oRequest = {
      communityId: UUID,
      surveySequenceList: aSurvey.map(({ sequenceId, id }, index) => {
        return {
          sequenceId: index + 1,
          surveyId: id,
        };
      }),
    };

    API.post(URL.rearrangeSurveys, oRequest)
      .then((res) => {
        resetPage();
        loadSurveys();
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
  };

  const onMoveQuestion = (
    evt,
    p_surveyID,
    p_sectionId,
    p_data,
    p_from,
    p_to,
    p_parent
  ) => {
    evt.stopPropagation();
    let aSurvey = [],
      questions = [];
    if (!p_parent) {
      aSurvey = surveySections[p_surveyID] ? surveySections[p_surveyID] : [];
      let oSection = aSurvey.filter(({ id }) => id === p_sectionId)[0];
      questions = oSection.questions;
    } else {
      questions = p_parent.dependentQuestionsList;
    }

    let nLen = questions.length,
      nTarget = p_to === -1 ? nLen - 1 : p_to > nLen - 1 ? 0 : p_to;
    setLoading(true);
    if (questions.length !== 1) {
      let oNode = questions.splice(p_from, 1)[0];
      questions.splice(nTarget, 0, oNode);
    }
    let oRequest = {
      communityId: UUID,
      sectionId: p_sectionId,
      surveyId: p_surveyID,
      sectionQuestionSequenceList: questions.map(
        ({ subQuestionId, id }, index) => {
          return {
            sequenceId: index + 1,
            questionId: p_parent ? subQuestionId : id,
          };
        }
      ),
      subQuestionId:
        p_parent && p_parent.subQuestionId ? p_parent.subQuestionId : null,
      questionId: p_parent ? p_data.questionId : 0,
    };
    API.post(URL.rearrangeSurveySectionQuestions, oRequest)
      .then((res) => {
        resetPage();
        loadSectionQuestions(oRequest.sectionId, oRequest.surveyId);
        // loadSurveys();
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
  };
  /*  */

  const toggleCloneSurveyModal = () => {
    setScrollYPosition(window.pageYOffset);

    setCloneSurveyModal((prev) => !prev);
    setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
  };

  const renderQuestions = (p_data, p_id, p_surveyID, p_isDep, p_parent) => {
    let questions = [];
    if (p_isDep) {
      questions = p_data;
    } else {
      questions = p_data.questions;
    }
    let oAccord = [];
    if (questions) {
      oAccord = questions.map((surveyQ, index) => {
        let { dependentQuestionsList, id, question, type, isActive } = surveyQ;
        let activeDependentQuestionList = dependentQuestionsList.filter(
          (ele) => ele.isActive == true
        );
        return (
          <Card key={`${type}~${id}`}>
            <Accordion.Toggle
              as={Card.Header}
              eventKey={`${type}~${id}`}
              data-id={`${type}~${id}`}
            >
              {question}
              <div className="float-right">
                <Badge variant="secondary">
                  {p_isDep ? t("Dependant Question") : t("Question")}{" "}
                </Badge>
                <button
                  className="btn btn-sm btn-custom bg-transparent mx-1"
                  type="button"
                  title={t("Option Based Section Terminate")}
                  onClick={(evt) => {
                    if (!p_isDep) {
                      optionBasedSectionTerminatedRoot(
                        evt,
                        surveyQ,
                        p_id,
                        p_surveyID
                      );
                    } else {
                      optionBasedSectionTerminatedNested(
                        evt,
                        surveyQ,
                        p_id,
                        p_surveyID
                      );
                    }
                  }}
                >
                  <i className="fa fa-bars"></i>
                </button>
                {/* {type === "radio" && ( */}
                <button
                  className="btn btn-sm btn-custom bg-transparent mx-1"
                  type="button"
                  title={t("Add Dependant Question")}
                  onClick={(evt) => {
                    if (!p_isDep) {
                      onAddDependentQuestionRoot(
                        evt,
                        surveyQ,
                        p_id,
                        p_surveyID
                      );
                    } else {
                      onAddDependentQuestionNested(
                        evt,
                        surveyQ,
                        p_id,
                        p_surveyID
                      );
                    }
                  }}
                >
                  <i className="fa fa-plus"></i>
                </button>
                {/* )} */}
                <button
                  className="btn btn-sm btn-custom bg-transparent mx-1"
                  type="button"
                  title={t("Edit Question")}
                  onClick={(evt) => {
                    if (p_isDep) {
                      onEditDepQuestion(
                        evt,
                        surveyQ,
                        p_id,
                        p_surveyID,
                        p_parent
                      );
                    } else {
                      onEditQuestion(evt, surveyQ, p_id, p_surveyID);
                    }
                  }}
                >
                  <i className="fa fa-pencil-alt"></i>
                </button>
                {(p_isDep || true) && (
                  <>
                    <button
                      className="btn btn-sm btn-custom bg-transparent"
                      type="button"
                      title="Move Content Up"
                      onClick={(evt) =>
                        onMoveQuestion(
                          evt,
                          p_surveyID,
                          p_id,
                          surveyQ,
                          index,
                          index - 1,
                          p_parent
                        )
                      }
                    >
                      <i className="fa fa-long-arrow-alt-up"></i>
                    </button>
                    <button
                      className="btn btn-sm btn-custom bg-transparent"
                      type="button"
                      title="Move Content Up"
                      onClick={(evt) =>
                        onMoveQuestion(
                          evt,
                          p_surveyID,
                          p_id,
                          surveyQ,
                          index,
                          index + 1,
                          p_parent
                        )
                      }
                    >
                      <i className="fa fa-long-arrow-alt-down"></i>
                    </button>
                  </>
                )}

                <button
                  className={`mx-1 btn btn-sm ${
                    isActive ? "bg-success" : "bg-danger"
                  }`}
                  type="button"
                  title="Toggle Activation"
                  onClick={(evt) => {
                    if (!p_isDep) {
                      onDeleteQuestion(
                        evt,
                        surveyQ,
                        p_id,
                        p_surveyID,
                        !isActive
                      );
                    } else {
                      onDeleteDependantQuestion(
                        evt,
                        surveyQ,
                        p_id,
                        p_surveyID,
                        !isActive
                      );
                    }
                  }}
                >
                  {isActive ? t("Active") : t("In Active")}
                </button>
              </div>
            </Accordion.Toggle>
            <Accordion.Collapse
              eventKey={`${type}~${id}`}
              data-id={`${type}~${id}`}
            >
              <Card.Body>
                <div className="my-3">
                  {showAllQuestions == true
                    ? dependentQuestionsList &&
                      dependentQuestionsList.length > 0 &&
                      renderQuestions(
                        dependentQuestionsList,
                        p_id,
                        p_surveyID,
                        true,
                        surveyQ
                      )
                    : dependentQuestionsList &&
                      dependentQuestionsList.length > 0 &&
                      renderQuestions(
                        activeDependentQuestionList,
                        p_id,
                        p_surveyID,
                        true,
                        surveyQ
                      )}
                </div>
              </Card.Body>
            </Accordion.Collapse>
          </Card>
        );
      });
    }
    return <Accordion key={`question${p_id}`}>{oAccord}</Accordion>;
  };

  const renderAccordion = () => {
    let oAccord = surveyList.map((e, index) => {
      let { name, sequenceId, id, description, isActive, surveyScoreFlag } = e;
      return (
        <Card key={id}>
          <Accordion.Toggle
            as={Card.Header}
            eventKey={id}
            onClick={loadSections}
            data-id={id}
          >
            {name}
            <div className="float-right">
              <Badge variant="secondary">{t("Survey")}</Badge>
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Add Section")}
                onClick={(evt) => onAddSection(evt, e)}
              >
                <i className="fa fa-plus"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Broadcast Message")}
                onClick={(evt) => onBroadCastMessage(evt, e)}
              >
                <i className="fa fa-comments"></i>
              </button>
              {surveyScoreFlag && (
                <button
                  className="btn btn-sm btn-custom bg-transparent mx-1"
                  type="button"
                  title={t("Add Legend")}
                  onClick={(evt) => onAddLegend(evt, e)}
                >
                  <i className="fa fa-tasks"></i>
                </button>
              )}
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Edit Survey")}
                onClick={(evt) => onEditSurvey(evt, e)}
              >
                <i className="fa fa-pencil-alt"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Archive Survey")}
                onClick={(evt) => onArchiveSurvey(evt, e)}
              >
                <i className="fa fa-trash-alt"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent"
                type="button"
                title="Move Content Up"
                onClick={(evt) =>
                  onMoveSurvey(evt, e, sequenceId, id, index, index - 1)
                }
              >
                <i className="fa fa-long-arrow-alt-up"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent"
                type="button"
                title="Move Content Up"
                onClick={(evt) =>
                  onMoveSurvey(evt, e, sequenceId, id, index, index + 1)
                }
              >
                <i className="fa fa-long-arrow-alt-down"></i>
              </button>

              <button
                className={`mx-1 btn btn-sm ${
                  isActive ? "bg-success" : "bg-danger"
                }`}
                type="button"
                title="Toggle Activation"
                onClick={(evt) => onDeleteSurvey(evt, e, !isActive)}
              >
                {isActive ? t("Active") : t("In Active")}
              </button>
            </div>
          </Accordion.Toggle>
          <Accordion.Collapse eventKey={id} data-id={id} key={showAllQuestions}>
            <Card.Body>
              <div className="my-3">
                {surveySections &&
                surveySections[id] &&
                surveySections[id].length > 0 ? (
                  showAllQuestions == true ? (
                    surveySections[id].map((e, p_index) => {
                      let { name, description, id, surveyId, isActive } = e;
                      return (
                        <Accordion key={id}>
                          <Card key={id}>
                            <Accordion.Toggle
                              as={Card.Header}
                              eventKey={id}
                              onClick={loadQuestions}
                              data-surveyid={surveyId}
                              data-id={id}
                            >
                              {name}
                              <div className="float-right">
                                <Badge variant="secondary">
                                  {t("Section")}
                                </Badge>
                                <button
                                  className="btn btn-sm btn-custom bg-transparent mx-1"
                                  type="button"
                                  title={t("Add Question")}
                                  onClick={(evt) => onAddQuestion(evt, e)}
                                >
                                  <i className="fa fa-plus"></i>
                                </button>
                                <button
                                  className="btn btn-sm btn-custom bg-transparent mx-1"
                                  type="button"
                                  title={t("Edit Section")}
                                  onClick={(evt) => onEditSection(evt, e)}
                                >
                                  <i className="fa fa-pencil-alt"></i>
                                </button>
                                <button
                                  className={`mx-1 btn btn-sm ${
                                    isActive ? "bg-success" : "bg-danger"
                                  }`}
                                  type="button"
                                  title="Toggle Activation"
                                  onClick={(evt) =>
                                    onDeleteSection(evt, e, !isActive)
                                  }
                                >
                                  {isActive ? t("Active") : t("In Active")}
                                </button>
                              </div>
                            </Accordion.Toggle>
                            <Accordion.Collapse eventKey={id} data-id={id}>
                              <Card.Body>
                                <div className="my-3">
                                  {showAllQuestions == true
                                    ? renderQuestions(
                                        surveySections[surveyId][p_index],
                                        id,
                                        surveyId
                                      )
                                    : renderQuestions(
                                        surveySections[surveyId].filter(
                                          (ele) => ele.isActive == true
                                        )[p_index],
                                        id,
                                        surveyId
                                      )}
                                </div>
                              </Card.Body>
                            </Accordion.Collapse>
                          </Card>
                        </Accordion>
                      );
                    })
                  ) : (
                    surveySections[id]
                      .filter((ele) => ele.isActive == true)
                      .map((e, p_index) => {
                        let { name, description, id, surveyId, isActive } = e;
                        return (
                          <Accordion key={id}>
                            <Card key={id}>
                              <Accordion.Toggle
                                as={Card.Header}
                                eventKey={id}
                                onClick={loadQuestions}
                                data-surveyid={surveyId}
                                data-id={id}
                              >
                                {name}
                                <div className="float-right">
                                  <Badge variant="secondary">
                                    {t("Section")}
                                  </Badge>
                                  <button
                                    className="btn btn-sm btn-custom bg-transparent mx-1"
                                    type="button"
                                    title={t("Add Question")}
                                    onClick={(evt) => onAddQuestion(evt, e)}
                                  >
                                    <i className="fa fa-plus"></i>
                                  </button>
                                  <button
                                    className="btn btn-sm btn-custom bg-transparent mx-1"
                                    type="button"
                                    title={t("Edit Section")}
                                    onClick={(evt) => onEditSection(evt, e)}
                                  >
                                    <i className="fa fa-pencil-alt"></i>
                                  </button>
                                  <button
                                    className={`mx-1 btn btn-sm ${
                                      isActive ? "bg-success" : "bg-danger"
                                    }`}
                                    type="button"
                                    title="Toggle Activation"
                                    onClick={(evt) =>
                                      onDeleteSection(evt, e, !isActive)
                                    }
                                  >
                                    {isActive ? t("Active") : t("In Active")}
                                  </button>
                                </div>
                              </Accordion.Toggle>
                              <Accordion.Collapse eventKey={id} data-id={id}>
                                <Card.Body>
                                  <div className="my-3">
                                    {renderQuestions(
                                      surveySections[surveyId].filter(
                                        (ele) => ele.isActive == true
                                      )[p_index],
                                      id,
                                      surveyId
                                    )}
                                  </div>
                                </Card.Body>
                              </Accordion.Collapse>
                            </Card>
                          </Accordion>
                        );
                      })
                  )
                ) : (
                  <div className="my-2 text-white">
                    <strong>{t("Section not found")}</strong>
                  </div>
                )}
              </div>
            </Card.Body>
          </Accordion.Collapse>
        </Card>
      );
    });
    return <Accordion key={showAllQuestions}>{oAccord}</Accordion>;
  };

  const cloneSurveyQuestion = (p_data, p_sur, p_sec) => {
    setLoading(true);
    toggleCloneSurveyModal();
    let oRequest = {
        languageId: languageId,
        questionList: [],
        sectionId: p_sec.value,
        surveyId: p_sur.value,
        targetCommunityId: UUID,
      },
      aQuestionList = [];
    for (let i in p_data) {
      for (let j in p_data[i]) {
        for (let k in p_data[i][j]) {
          aQuestionList.push({
            communityId: i,
            languageId: languageId,
            sectionId: k * 1,
            surveyId: j * 1,
            questions: p_data[i][j][k],
          });
        }
      }
    }
    oRequest.questionList = aQuestionList;
    API.post(URL.cloneSurveyQuestions, oRequest)
      .then(({ data }) => {
        setsurveySections(null);
        setsurveyList([]);
        resetPage();
        loadSurveys();
      })
      .catch((e) => {
        setLoading(false);
      });
  };
  const cloneSurvey = (p_data) => {
    setLoading(true);
    toggleCloneSurveyModal();
    let aSurveyList = [],
      oRequest = {
        languageId: languageId,
        surveyList: [],
        targetCommunityId: UUID,
      };
    for (let i in p_data) {
      for (let j in p_data[i]) {
        let oTemp = {
          communityId: i,
          languageId: languageId,
          surveyId: j * 1,
          sectionList: [],
        };
        for (let k in p_data[i][j]) {
          oTemp.sectionList.push({
            sectionId: k * 1,
            questions: p_data[i][j][k],
          });
        }
        aSurveyList.push(oTemp);
      }
    }
    oRequest.surveyList = aSurveyList;
    API.post(URL.cloneMultipleSurvey, oRequest)
      .then(({ data }) => {
        setsurveySections(null);
        setsurveyList([]);
        resetPage();
        loadSurveys();
      })
      .catch((e) => {
        setLoading(false);
      });
  };

  const toggleInitiationModal = () => {
    setinitiateModal((prev) => !prev);
  };

  const toggleAddtionalConfModal = () => {
    setadditionalConfModal((prev) => !prev);
  };

  const onArchiveSurvey = (evt, p_data) => {
    evt.stopPropagation();
    // setLoading(true);
    successWarning(
      p_data.name,
      t("Do you want to delete information, it won't be recoverable"),
      (willDelete) => {
        if (willDelete) {
          let oRequest = {
            surveyIds: [p_data.id],
          };
          API.post(URL.archiveSurveys, oRequest)
            .then(({ data }) => {
              resetPage();
              loadSurveys();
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
      <div>
        <Col sm="6" className="ml-auto">
          <Form.Group className="showalltoggle">
            <Form.Label className="showalltoggletext">
              {t("Show All Questions")}
            </Form.Label>
            <CustomInput
              type="switch"
              id="customeSwitch"
              name="toggle"
              checked={showAllQuestions}
              onChange={handleShowAllQuestions}
            />
          </Form.Group>
        </Col>
      </div>
      <Loader isLoading={loading} />
      {addCloneSurveyModal && (
        <AddCloneSurveyModal
          isOpen={addCloneSurveyModal}
          toggleModal={toggleCloneSurveyModal}
          cloneSurveyQuestion={cloneSurveyQuestion}
          cloneSurvey={cloneSurvey}
          surveyList={surveyList}
        />
      )}
      {addSurveyModal && (
        <AddSurveyModal
          isOpen={addSurveyModal}
          toggleModal={toggleSurveyModal}
          addSurvey={addSurvey}
          currentSurvey={surveyToEdit}
          sectionEnabled={
            currentSurvey ? currentSurvey.isSectionEnabled : false
          }
          aiSpecificEnable={currentSurvey ? currentSurvey.isAIspecific : false}
          optionWeightageEnable={
            currentSurvey ? currentSurvey.surveyScoreFlag : false
          }
          editSurvey={editSurvey}
        />
      )}

      {addIndicatorModal && (
        <AddIndicatorModal
          isOpen={addIndicatorModal}
          toggleModal={toggleIndicatorModal}
        />
      )}

      {addSectionModal && (
        <AddSectionModal
          isOpen={addSectionModal}
          toggleModal={toggleSectionModal}
          addSection={addSection}
          currentSection={sectionToEdit}
          editSection={editSection}
          optionWeightageEnable={
            currentSurvey ? currentSurvey.surveyScoreFlag : false
          }
        />
      )}

      {addBroadMessageModal && (
        <AddBroadCastModal
          isOpen={addBroadMessageModal}
          toggleModal={toggleBroadCastMessageModal}
          sendBroadCastMessage={sendBroadCastMessage}
          currentSection={sectionToEdit}
          editSection={editSection}
          optionWeightageEnable={
            currentSurvey ? currentSurvey.surveyScoreFlag : false
          }
        />
      )}
      {addLegendModal && (
        <AddLegendModal
          isOpen={addLegendModal}
          toggleModal={toggleLegendModal}
          addLegend={addLegend}
          currentLegend={currentLegend}
          legendToEdit={legendToEdit}
          sectionEnabled={
            currentSurvey ? currentSurvey.isSectionEnabled : false
          }
          aiSpecificEnable={currentSurvey ? currentSurvey.isAIspecific : false}
          optionWeightageEnable={
            currentSurvey ? currentSurvey.surveyScoreFlag : false
          }
          editSurvey={editSurvey}
        />
      )}
      {addOptionBasedModal && (
        <QuestionBasedSectionTerminated
          isOpen={addOptionBasedModal}
          toggleModal={toggleOptionBasedSection}
          allSectionWiseQuestions={allSectionWiseQuestions}
          communityId={UUID}
          languageId={languageId}
        />
      )}
      {addQuestionModal && (
        <AddQuestionModal
          isOpen={addQuestionModal}
          toggleModal={toggleQuestionModal}
          addQuestion={addQuestion}
          currentQuestion={questionToEdit}
          editQuestion={editQuestion}
          currQues={currentQuestion}
          currntSection={currentQuestionSec}
        />
      )}
      {addDependantModal && (
        <AddDependantqustionModal
          isOpen={addDependantModal}
          toggleModal={toggleDependantModal}
          addQuestion={addDepQuestion}
          currentParent={currentParentQuestion}
          editQuestion={editDepQuestion}
          currentQuestion={currentDependantQuestion}
        />
      )}
      {initiateModal && (
        <IntiateSurveyModal
          isOpen={initiateModal}
          toggleModal={toggleInitiationModal}
          surveyList={surveyList}
        />
      )}
      {additionalConfModal && (
        <AdditionalConfModal
          isOpen={additionalConfModal}
          toggleModal={toggleAddtionalConfModal}
          surveys={surveyList}
        />
      )}
      {/* <Row>
        <Col sm="7" className="text-left my-3">
          {isCloningAVailable && (
            <Button variant="primary" onClick={toggleCloneSurveyModal}>
              {t("Clone Survey")}
            </Button>
          )}
        </Col>
        <Col sm="5" className="text-right my-3">
          <Button variant="primary" onClick={toggleIndicatorModal}>
            {t("Add Indicator")}
          </Button>
          <Button
            variant="primary"
            className="ml-2"
            onClick={toggleSurveyModal}
          >
            {t("Add Survey")}
          </Button>
          <Button
            variant="primary"
            className="ml-2"
            onClick={toggleInitiationModal}
          >
            {t("Initiate Survey")}
          </Button>
        </Col>
        <Col sm="3" className=" my-3">
          <Button variant="primary" onClick={toggleAddtionalConfModal}>
            {t("Additional Configuration")}
          </Button>
        </Col>
      </Row> */}

      <Row className="mb-2">
        <Col sm="12">
          <Dropdown className="d-flex justify-content-end align-items-center">
            <Dropdown.Toggle variant="success" id="dropdown-basic">
              <i class="fa fa-ellipsis-v mx-2" aria-hidden="true"></i>
            </Dropdown.Toggle>

            <Dropdown.Menu>
              {isCloningAVailable && (
                <Dropdown.Item onClick={toggleCloneSurveyModal}>
                  {t("Clone Survey")}
                </Dropdown.Item>
              )}

              <Dropdown.Item onClick={toggleIndicatorModal}>
                {t("Add Indicator")}
              </Dropdown.Item>

              <Dropdown.Item onClick={toggleAddMasterSurvey}>
                {t("Add Master Survey")}
              </Dropdown.Item>
              {/* master survey modal */}
              <Modal
                isOpen={AddMasterSurveyToggle}
                toggle={toggleAddMasterSurvey}
                size="lg"
                className="masterSurvey"
              >
                <ModalHeader toggle={toggleAddMasterSurvey}>
                  {t("Master Survey")}
                  <Button variant="primary" onClick={toggleAddMasterSurvey}>
                    <i className=" fa fa-window-close "></i>
                  </Button>
                </ModalHeader>
                <ModalBody>
                  <div className="row p-3 mt-3">
                    <div className="col-lg-6">
                      <Form.Group>
                        <Form.Label>{t("Master Data")}</Form.Label>
                        <Select
                          name="Please select Master Data"
                          placeholder={t("Please select Master Data")}
                          options={[
                            {
                              value: "Test",
                              label: "Test",
                            },
                            {
                              value: "Test12",
                              label: "Test12",
                            },
                          ]}
                        />
                      </Form.Group>
                    </div>
                  </div>
                </ModalBody>
                <ModalFooter>
                  <Button variant="primary" className="addbtn">
                    {t("Add")}
                  </Button>
                </ModalFooter>
              </Modal>

              <Dropdown.Item onClick={toggleSurveyModal}>
                {t("Add Survey")}
              </Dropdown.Item>

              <Dropdown.Item onClick={toggleAddCategorySurvey}>
                {t("Add Survey Category")}
              </Dropdown.Item>
              {/* category survey modal */}
              {/* <Modal
                isOpen={AddCategorySurveyToggle}
                toggle={toggleAddCategorySurvey}
                size="lg"
                className="masterSurvey surveycategory"
              >
                <ModalHeader toggle={toggleAddCategorySurvey}>
                  {t("Add Survey Category")}
                  <Button variant="primary" onClick={toggleAddCategorySurvey}>
                    <i className=" fa fa-window-close "></i>
                  </Button>
                </ModalHeader>
                <ModalBody>
                  <div className="row p-3 mt-3 categorySurvey">
                    <div className="col-lg-6">
                      <Form.Group className="mb-3">
                        <Form.Label>Survey Category</Form.Label>
                        <Form.Control type="text" placeholder="Enter" />
                      </Form.Group>
                      <Button variant="primary" className="submitbtn">
                        {t("Submit")}
                      </Button>
                    </div>
                  </div>

                  <div className="row p-3 mt-3">
                    <div className="col-lg-12">
                      <Table striped bordered hover>
                        <thead>
                          <tr>
                            <th>Survey Category</th>
                            <th>Active/InActive</th>
                            <th>Action</th>
                          </tr>
                        </thead>
                        <tbody>
                          <tr>
                            <td>Chilhood TB</td>
                            <td>
                              <Form>
                                <Form.Check // prettier-ignore
                                  type="switch"
                                  id="custom-switch"
                                  // label="Check this switch"
                                />
                              </Form>
                            </td>

                            <td>
                              <button class="btn btn-info">Edit</button>
                            </td>
                          </tr>
                          <tr>
                            <td>Stigma</td>
                            <td>
                              {" "}
                              <Form>
                                <Form.Check // prettier-ignore
                                  type="switch"
                                  id="custom-switch"
                                  // label="Check this switch"
                                />
                              </Form>
                            </td>
                            <td>
                              <button class="btn btn-info">Edit</button>
                            </td>
                          </tr>
                          <tr>
                            <td>HIV</td>
                            <td>
                              {" "}
                              <Form>
                                <Form.Check // prettier-ignore
                                  type="switch"
                                  id="custom-switch"
                                  // label="Check this switch"
                                />
                              </Form>
                            </td>
                            <td>
                              <button class="btn btn-info">Edit</button>
                            </td>
                          </tr>
                          <tr>
                            <td>TB</td>
                            <td>
                              {" "}
                              <Form>
                                <Form.Check // prettier-ignore
                                  type="switch"
                                  id="custom-switch"
                                  // label="Check this switch"
                                />
                              </Form>
                            </td>
                            <td>
                              <button class="btn btn-info">Edit</button>
                            </td>
                          </tr>
                        </tbody>
                      </Table>
                    </div>
                  </div>
                </ModalBody>
                <ModalFooter>
                  <Button variant="primary" className="addbtn">
                    {t("Add")}
                  </Button>
                </ModalFooter>
              </Modal> */}
              <AddSurveyCategoryModal
                AddCategorySurveyToggle={AddCategorySurveyToggle}
                toggleAddCategorySurvey={toggleAddCategorySurvey}
              />
              <Dropdown.Item onClick={toggleInitiationModal}>
                {t("Initiate Survey")}
              </Dropdown.Item>
              <Dropdown.Item onClick={toggleAddtionalConfModal}>
                {t("Additional Configuration")}
              </Dropdown.Item>
            </Dropdown.Menu>
          </Dropdown>
        </Col>
      </Row>

      <Row>
        <Col>
          {surveyList.length > 0 ? (
            renderAccordion()
          ) : (
            <div className="my-2 text-white">
              <strong>{t("Surveys not found")}</strong>
            </div>
          )}
        </Col>
      </Row>
      {broadCastModal && (
        <Broadcastchange
          isOpen={broadCastModal}
          toggleModal={toggleBroadCastModal}
          UUID={UUID}
          PageToRedirect={"/layout/survey"}
          currentNode={currentEditedNode}
          chatType="Survey"
        />
      )}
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
    languageId: selectedLang.languageId,
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
    isCloningAVailable,
  };
};

export default connect(mapStateToProps, null)(Survey);
