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
} from "react-bootstrap";
import { useTranslation } from "react-i18next";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import Loader from "../../../../components/loaders/loader";
import AddServiceModal from "./AddServiceModal";
import AddCloneServiceModal from "./AddCloneServiceModal";
import AddQuestionModal from "./AddQuestionModal";
import AddDependantqustionModal from "./AddDependantqustionModal";
import AdditionalConfModal from "./AdditionalConfModal";
import AdditionSupportnCatsModal from "./AdditionSupportnCatsModal";
import Responsesubmit from "./Responsesubmit";
import Communitymangstatus from "./Communitymangstatus";
import TransferServiceModal from "./TransferServiceModal";
import AddIndicatorModal from "../Surveys/AddIndicatorModal";
import {
  successWarning,
  showAlert,
} from "../../../../components/core/errorhandling";
import Broadcastchange from "../Broadcastchange";
import Select from "react-select";
import { CustomInput } from "reactstrap";
import { serviceDropDown } from "../../../../services/CommunitySpecific";

const Services = ({
  UUID,
  userId,
  languageList,
  languageId,
  isCloningAVailable,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [lat, setlat] = useState("");
  const [lng, setlng] = useState("");
  const [servicesList, setservicesList] = useState([]);
  const [serviceQuestions, setserviceQuestions] = useState(null);
  const [addServiceModal, setaddServiceModal] = useState(false);
  /*  */
  const [serviceToEdit, setserviceToEdit] = useState(null);
  const [addQuestionModal, setaddQuestionModal] = useState(false);
  const [showAllQuestions, setShowAllQuestions] = useState(false);
  const [questionToEdit, setquestionToEdit] = useState(null);
  const [currentQuestion, setcurrentQuestion] = useState(null);
  const [currentService, setcurrentService] = useState(null);

  const [addDependantModal, setaddDependantModal] = useState(false);
  const [currentParentQuestion, setcurrentParentQuestion] = useState(null);
  const [currentDependantQuestion, setcurrentDependantQuestion] =
    useState(null);
  const [questionId, setquestionId] = useState(null);

  const [addCloneServiceModal, setCloneServiceModal] = useState(false);
  const [additionalConfModal, setadditionalConfModal] = useState(false);

  const [currentServiceId, setcurrentServiceId] = useState(null);
  const [supportcatsModal, setsupportcatsModal] = useState(false);

  const [mangstatusview, setmangstatusview] = useState(false);

  const [responseview, setresponseview] = useState(false);
  const [addIndicatorModal, setAddIndicatorModal] = useState(false);

  const [transferServiceModal, setTransferServiceModal] = useState(false);
  const [pid, setPID] = useState();
  const [qid, setQID] = useState();
  const [linkedData, setLinkedData] = useState(null);
  const [broadCastModal, setbroadCastModal] = useState(false);
  const [currentEditedNode, setcurrentEditedNode] = useState(null);
  const [enableAiSpecificData, setenableAiSpecificData] = useState(null);
  const [optionsLabel, setoptionsLabel] = useState([]);
  const [selectedType, setSelectedType] = useState({
    value: false,
    label: "Service",
  });
  const [selectTypeOption, setselectTypeOption] = useState([
    { value: false, label: "Service" },
    { value: true, label: "Community Service" },
  ]);

  /*  */

  useEffect(() => {
    navigator.geolocation.getCurrentPosition((position) => {
      setlat(position.coords.latitude);
      setlng(position.coords.longitude);
    });
    API.post(URL.getOptionLabelList, { communityId: UUID })
      .then(({ data }) => {
        let { optionName } = data.data ? data.data : {},
          aMap = [];
        if (optionName) {
          aMap = optionName.map((e) => {
            return { value: e.lableName, label: t(e.lableName) };
          });
        }
        setoptionsLabel(aMap);
        loadServices(selectedType.value);
      })
      .catch((e) => {
        console.log(e);
      });
  }, []);

  useEffect(() => {
    if (serviceToEdit) {
      toggleServiceModal();
    }
  }, [serviceToEdit]);

  useEffect(() => {
    loadServices(selectedType.value);
  }, [selectedType, showAllQuestions]);

  useEffect(() => {
    if (questionToEdit) {
      // toggleQuestionModal();
      setcurrentServiceId(currentQuestion.surveyId);
    }
  }, [questionToEdit]);

  useEffect(() => {
    if (currentParentQuestion) {
      toggleDependantModal();
    }
  }, [currentParentQuestion]);

  useEffect(() => {
    if (currentServiceId) {
      toggleQuestionModal();
    }
  }, [currentServiceId]);

  useEffect(() => {}, [questionId]);

  const toggleBroadCastModal = () => {
    if (broadCastModal) {
      setcurrentEditedNode(null);
    }
    setbroadCastModal((prev) => !prev);
  };

  const handleShowAllQuestions = () => {
    setShowAllQuestions((prev) => !prev);
  };

  const loadServices = (flag = false) => {
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
      type: "dashboard",
      userId: userId,
      communityService: flag,
    };
    API.post(URL.getServiceByCommunityId, oRequest)
      .then(({ data }) => {
        let activeServices = data.data.filter((ele) => ele.isActive == true);
        // const valuewithoutisSome = data.data ? data.data.filter(o => o.communityService === false) : [];
        if (showAllQuestions == true) {
          setservicesList(data.data ? data.data : []);
        } else {
          setservicesList(data.data ? activeServices : []);
        }
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const resetPage = () => {
    // setservicesList([]);
    setserviceToEdit(null);
    // setserviceQuestions(null);
    setquestionToEdit(null);
    setcurrentService(null);
    setcurrentQuestion(null);
    setcurrentParentQuestion(null);
    setcurrentDependantQuestion(null);
  };

  const getQuestionsByServiceIdForDashboard = (p_id) => {
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
      serviceId: p_id,
    };
    API.post(URL.getQuestionsByServiceIdForDashboard, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [],
          aQuestionList = aData.map(({ questionnaire }) => {
            return questionnaire[0];
          });

        let oSec = serviceQuestions;
        if (!serviceQuestions) {
          oSec = {};
        }
        oSec[p_id] = aQuestionList;
        setserviceQuestions(oSec);
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const loadQuestions = (e) => {
    e.stopPropagation();
    let oData = e.target.dataset;
    if (serviceQuestions === null || !serviceQuestions[oData.id]) {
      setLoading(true);
      getQuestionsByServiceIdForDashboard(oData.id);
    }
  };

  const toggleServiceModal = () => {
    if (addServiceModal) {
      setserviceToEdit(null);
    }
    setaddServiceModal((prev) => !prev);
  };

  const toggleCloneServiceModal = () => {
    setCloneServiceModal((prev) => !prev);
  };

  const toggleTransferServiceModal = () => {
    setTransferServiceModal((prev) => !prev);
  };

  const addService = (p_data, p_isAIspecific) => {
    setLoading(true);
    let aServ = [];
    for (let l in p_data) {
      aServ.push({
        languageId: l,
        channelType: "APP",
        iconUrl: p_data[l].iconUrl || "",
        description: p_data[l].description || "",
        name: p_data[l].name || "",
        location: {
          coordinates: [lat, lng],
          type: "point",
        },
        status: "DRAFT",
        isTransferEnabled: p_data[l].isTransferEnabled,
        isAIspecific: p_isAIspecific,
        communityService: selectedType.value,
        serviceInfo: p_data[l].serviceInfo,
      });
    }

    let oRequest = {
      communityId: UUID,
      serviceDetailsList: aServ,
    };
    API.post(URL.addService, oRequest)
      .then(({ data }) => {
        // broadCastServiceAddition();
        resetPage();
        loadServices(selectedType.value);
        toggleBroadCastModal();
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
        showAlert();
      });
    toggleServiceModal();
  };

  const add = (
    selectedService,
    selectedQuestion,
    selectedOption,
    selectedDependentQuestion,
    selectedDependentQuestionOption
  ) => {
    let oRequest = [
      {
        communityId: UUID,
        questionId: qid,
        serviceId: pid,
        targetOptionId: selectedOption
          ? selectedOption.length > 0
            ? [selectedOption[0].value]
            : []
          : [],
        targetQuestionId: selectedQuestion ? selectedQuestion.value : "",
        targetServiceId: selectedService ? selectedService.value : "",
        targetSubQuestionId: selectedDependentQuestion
          ? selectedDependentQuestion.value
          : "",
        targetSubQuestionOptionId: selectedDependentQuestionOption
          ? selectedDependentQuestionOption.length > 0
            ? [selectedDependentQuestionOption[0].value]
            : []
          : [],
      },
    ];
    API.post(URL.linkServiceQuestion, oRequest)
      .then(({ data }) => {
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
      });

    toggleTransferServiceModal();
  };

  const editService = (p_data, p_isAIspecific) => {
    setLoading(true);
    let aServ = [];
    for (let l in p_data) {
      aServ.push({
        languageId: l,
        channelType: "APP",
        iconUrl: p_data[l].iconUrl || "",
        description: p_data[l].description || "",
        name: p_data[l].name || "",
        location: {
          coordinates: [lat, lng],
          type: "point",
        },
        status: "DRAFT",
        isTransferEnabled: p_data[l].isTransferEnabled,
        isAIspecific: p_isAIspecific,
        communityService: selectedType.value,
        serviceInfo: p_data[l].serviceInfo,
      });
    }
    let oRequest = {
      communityId: UUID,
      serviceDetailsList: aServ,
      serviceId: serviceToEdit[0].id,
    };
    setcurrentEditedNode(serviceToEdit[0].id);
    API.post(URL.editService, oRequest)
      .then(({ data }) => {
        resetPage();
        loadServices(selectedType.value);
        toggleBroadCastModal();
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
        showAlert();
      });
    toggleServiceModal();
  };

  const onEditService = (evt, p_data) => {
    evt.stopPropagation();
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      serviceId: p_data.id,
    };
    API.post(URL.getServiceById, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [];
        setenableAiSpecificData(aData[0].isAIspecific);
        setserviceToEdit(aData);
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
        showAlert();
      });
  };

  const toggleQuestionModal = () => {
    if (addQuestionModal) {
      setquestionToEdit(null);
      setcurrentService(null);
      setcurrentQuestion(null);
      setcurrentServiceId(null);
    }
    setaddQuestionModal((prev) => !prev);
  };

  const onAddQuestion = (evt, p_data) => {
    evt.stopPropagation();
    setcurrentService(p_data);
    setcurrentServiceId(p_data.id);
    // toggleQuestionModal();
  };

  const onTransferService = (evt, p_id, q_id) => {
    setPID();
    setQID();
    setPID(p_id);
    setQID(q_id);

    let oRequest = {
      questionId: q_id,
      serviceId: p_id,
    };

    API.post(URL.getServiceQuestionLinkingDetails, oRequest)
      .then((res) => {
        setLinkedData(res.data.data);
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });

    setTimeout(() => {
      setTransferServiceModal(true);
    }, 1000);
    evt.stopPropagation();
  };

  const addQuestion = (p_data, p_isMand) => {
    setLoading(true);
    let aQuestionData = [];
    for (let l in p_data) {
      let nominals = p_data[l].nominals ? p_data[l].nominals : [],
        oMap = {},
        oOptionLabels = {},
        optionLabels = p_data[l].optionLabels,
        aDepQuestion = p_data[l].dependantQuestion
          ? p_data[l].dependantQuestion
          : [],
        aDepOptions = p_data[l].dependantOptions
          ? p_data[l].dependantOptions
          : [];

      nominals.forEach((e, index) => {
        oMap[`option_${index + 1}`] = e;
        if (optionLabels && optionLabels[index] && optionLabels[index].value) {
          oOptionLabels[`option_${index + 1}`] = optionLabels[index].value;
        }
      });
      aQuestionData.push({
        description: p_data[l].title,
        isActive: true,
        isMandatory: p_isMand,
        languageId: l,
        optionMap: oMap,
        question: p_data[l].name,
        title: p_data[l].title,
        type: p_data[l].type.value,
        dependantQuestions: aDepQuestion,
        dependentOptions: aDepOptions,
        optionLabelMap: oOptionLabels,
        commonIdentifier: p_data[l].commonIdentifier,
        imageTags: p_data[l].imageTags,
      });
    }
    let oRequest = {
      communityId: UUID,
      serviceId: currentService.id,
      serviceQuestionnaireList: aQuestionData,
    };

    API.post(URL.addServiceQuestion, oRequest)
      .then((res) => {
        if (res.status == 200) {
          setLoading(false);
          resetPage();
          getQuestionsByServiceIdForDashboard(oRequest.serviceId);
        } else {
          setLoading(false);
          showAlert();
        }
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
    toggleQuestionModal();
  };

  const onEditQuestion = (evt, p_data, p_surveyId) => {
    evt.stopPropagation();
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
      questionId: p_data.id,
      subQuestionId: null,
    };
    setcurrentQuestion({ ...p_data, surveyId: p_surveyId });
    API.post(URL.getQuestionByIdForDashboard, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [];
        setquestionToEdit(aData);
        setLoading(false);
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
  };

  const editQuestion = (p_data, p_isMand) => {
    setLoading(true);
    let aQuestionData = [];
    for (let l in p_data) {
      let nominals = p_data[l].nominals ? p_data[l].nominals : [],
        oMap = {},
        oOptionLabels = {},
        optionLabels = p_data[l].optionLabels,
        aDepQuestion = p_data[l].dependantQuestion
          ? p_data[l].dependantQuestion
          : [],
        aDepOptions = p_data[l].dependantOptions
          ? p_data[l].dependantOptions
          : [];
      nominals.forEach((e, index) => {
        oMap[`option_${index + 1}`] = e;
        if (optionLabels && optionLabels[index] && optionLabels[index].value) {
          oOptionLabels[`option_${index + 1}`] = optionLabels[index].value;
        }
      });
      aQuestionData.push({
        description: p_data[l].title,
        commonIdentifier: p_data[1].commonIdentifier,
        isActive: true,
        isMandatory: p_isMand,
        languageId: l,
        id: currentQuestion.id,
        optionMap: oMap,
        question: p_data[l].name,
        title: p_data[l].title,
        type: p_data[l]?.type?.value ? p_data[l].type.value : "",
        dependantQuestions: aDepQuestion,
        dependentOptions: aDepOptions,
        optionLabelMap: Object.keys(oOptionLabels).length
          ? oOptionLabels
          : null,
        imageTags: p_data[l].imageTags,
      });
    }
    let oRequest = {
      communityId: UUID,
      serviceId: currentQuestion.surveyId,
      serviceQuestionnaireList: aQuestionData,
    };
    API.post(URL.editServiceQuestion, oRequest)
      .then(({ data }) => {
        resetPage();
        getQuestionsByServiceIdForDashboard(oRequest.serviceId);
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
    toggleQuestionModal();
  };

  const toggleDependantModal = () => {
    if (addDependantModal) {
      setcurrentParentQuestion(null);
      setcurrentDependantQuestion(null);
    }
    setaddDependantModal((prev) => !prev);
  };

  const onAddDepQuestion = (evt, p_data, p_srviceId) => {
    evt.stopPropagation();
    setLoading(true);
    setcurrentQuestion({ ...p_data, serviceId: p_srviceId });
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
      questionId: p_data.questionId ? p_data.questionId : p_data.id,
      subQuestionId: p_data.subQuestionId ? p_data.subQuestionId : null,
    };
    API.post(URL.getQuestionByIdForDashboard, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [];
        setcurrentParentQuestion(aData);
        setLoading(false);
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
  };

  const addDepQuestion = (p_data, p_isMand) => {
    setLoading(true);
    let aQuestionData = [];
    for (let l in p_data) {
      let nominals = p_data[l].nominals ? p_data[l].nominals : [],
        oMap = {},
        oOptionLabels = {},
        optionLabels = p_data[l].optionLabels;
      nominals.forEach((e, index) => {
        oMap[`option_${index + 1}`] = e;
        if (optionLabels && optionLabels[index] && optionLabels[index].value) {
          oOptionLabels[`option_${index + 1}`] = optionLabels[index].value;
        }
      });
      aQuestionData.push({
        description: p_data[l].title,
        commonIdentifier: p_data[l].commonIdentifier,
        isActive: true,
        isMandatory: p_isMand,
        languageId: l,
        optionMap: oMap,
        question: p_data[l].name,
        title: p_data[l].title,
        selectedOption: Array.isArray(p_data[l].dependant)
          ? p_data[l].dependant.map(({ value }) => value)
          : [],
        type: p_data[l].type.value,
        optionLabelMap: oOptionLabels,
        imageTags: p_data[l].imageTags,
      });
    }
    let oRequest = {
        communityId: UUID,
        dependentQuestionsList: aQuestionData,
        serviceQuestionId: currentQuestion.questionId
          ? currentQuestion.questionId
          : currentQuestion.id,
        subQuestionId: currentQuestion.subQuestionId
          ? currentQuestion.subQuestionId
          : null,
      },
      nServiceId = currentQuestion.serviceId;
    API.post(URL.addServiceDependentQuestion, oRequest)
      .then(({ data }) => {
        resetPage();
        getQuestionsByServiceIdForDashboard(nServiceId);
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
    toggleDependantModal();
  };

  const onEditDepQuestion = (evt, p_data, p_id, p_parent) => {
    evt.stopPropagation();
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
      questionId: p_data.questionId ? p_data.questionId : p_data.id,
      subQuestionId: p_data.subQuestionId ? p_data.subQuestionId : null,
    };

    API.post(URL.getQuestionByIdForDashboard, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [];
        setquestionId(aData[0].id);

        aData = aData.map((e) => {
          return { ...e, serviceId: p_id };
        });
        setcurrentDependantQuestion(aData);
        let oParentRqust = {
          communityId: UUID,
          languageId: languageId,
          questionId: p_parent.questionId ? p_parent.questionId : p_parent.id,
          subQuestionId: p_parent.subQuestionId ? p_parent.subQuestionId : null,
        };
        API.post(URL.getQuestionByIdForDashboard, oParentRqust)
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
      });
  };
  const editDepQuestion = (p_data, p_isMand) => {
    setLoading(true);
    let aDepQuestion = [];
    for (let l in p_data) {
      let nominals = p_data[l].nominals ? p_data[l].nominals : [],
        oMap = {},
        oOptionLabels = {},
        optionLabels = p_data[l].optionLabels;
      nominals.forEach((e, index) => {
        oMap[`option_${index + 1}`] = e;
        if (optionLabels && optionLabels[index] && optionLabels[index].value) {
          oOptionLabels[`option_${index + 1}`] = optionLabels[index].value;
        }
      });

      if (p_data[l] && Object.keys(p_data[l]).length !== 0) {
        aDepQuestion.push({
          isMandatory: p_isMand,
          languageId: l,
          optionMap: oMap,
          question: p_data[l].name,
          selectedOption: Array.isArray(p_data[l].dependant)
            ? p_data[l].dependant.map(({ value }) => value)
            : [],
          title: p_data[l].title,
          type: p_data[l]?.type?.value && p_data[l].type.value,
          optionLabelMap: Object.keys(oOptionLabels).length
            ? oOptionLabels
            : null,
          commonIdentifier: p_data[l].commonIdentifier,
          imageTags: p_data[l].imageTags,
        });
      }
    }
    let oRequest = {
        communityId: UUID,
        dependentSubQuestionId: currentParentQuestion[0].subQuestionId,
        subQuestionId: currentDependantQuestion[0].subQuestionId,
        questionId: currentDependantQuestion[0].questionId,
        dependentQuestionList: aDepQuestion,
      },
      nServiceId = currentDependantQuestion[0].serviceId;
    API.post(URL.editServiceDependentQuestions, oRequest)
      .then(({ data }) => {
        resetPage();
        getQuestionsByServiceIdForDashboard(nServiceId);
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
    toggleDependantModal();
  };

  const onDeleteService = (evt, p_data, p_isActive) => {
    evt.stopPropagation();
    successWarning(
      t("Confirm"),
      p_isActive
        ? t("Do you want to make the selected service active?")
        : t("Do you want to make the selected service inactive?"),
      (willDelete) => {
        if (willDelete) {
          setLoading(true);
          let oRequest = {
            communityId: UUID,
            // languageId: languageId,
            serviceId: p_data.id,
            isActive: p_isActive,
          };
          API.post(URL.deleteService, oRequest)
            .then(({ data }) => {
              resetPage();
              loadServices(selectedType.value);
            })
            .catch((e) => {
              setLoading(false);
              showAlert();
            });
        }
      }
    );
  };
  const onDeleteServiceDependantQuestion = (
    evt,
    p_data,
    p_isActive,
    p_serviceId
  ) => {
    evt.stopPropagation();
    successWarning(
      t("Activation"),
      t("Do You want to toggle Service question activation"),
      (willDelete) => {
        if (willDelete) {
          setLoading(true);
          let oRequest = {
            communityId: UUID,
            subQuestionId: p_data.subQuestionId,
            questionId: p_data.questionId,
            isActive: p_isActive,
          };
          API.post(URL.deleteServiceDependentQuestion, oRequest)
            .then(({ data }) => {
              resetPage();
              getQuestionsByServiceIdForDashboard(p_serviceId);
            })
            .catch((e) => {
              setLoading(false);
              showAlert();
            });
        }
      }
    );
  };

  const onDeleteServiceQuestion = (evt, p_data, p_serviceId, p_isActive) => {
    evt.stopPropagation();
    successWarning(
      t("Activation"),
      t("Do You want to toggle Service question activation"),
      (willDelete) => {
        if (willDelete) {
          setLoading(true);
          let oRequest = {
            communityId: UUID,
            questionId: p_data.id,
            serviceId: p_serviceId,
            isActive: p_isActive,
          };
          API.post(URL.deleteServiceQuestion, oRequest)
            .then(({ data }) => {
              resetPage();
              getQuestionsByServiceIdForDashboard(oRequest.serviceId);
            })
            .catch((e) => {
              setLoading(false);
              showAlert();
            });
        }
      }
    );
  };

  const onMoveService = (evt, p_from, p_to) => {
    evt.stopPropagation();
    let aService = servicesList.slice(),
      nLen = aService.length,
      nTarget = p_to === -1 ? nLen - 1 : p_to > nLen - 1 ? 0 : p_to;
    if (aService.length !== 1) {
      setLoading(true);
      let oNode = aService.splice(p_from, 1)[0];
      aService.splice(nTarget, 0, oNode);
      let oRequest = {
        communityId: UUID,
        serviceSequenceList: aService.map(({ sequenceId, id }, index) => {
          return {
            sequenceId: index + 1,
            serviceId: id,
          };
        }),
      };
      API.post(URL.rearrangeServices, oRequest)
        .then((res) => {
          resetPage();
          loadServices(selectedType.value);
        })
        .catch((err) => {
          setLoading(false);
          showAlert();
        });
    }
  };

  const onMoveQuestion = (evt, p_data, p_serviceId, p_from, p_to, p_parent) => {
    evt.stopPropagation();
    let questions = [];
    if (!p_parent) {
      questions = serviceQuestions[p_serviceId]
        ? serviceQuestions[p_serviceId]
        : [];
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
      serviceId: p_serviceId,
      serviceQuestionSequenceList: questions.map(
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
    API.post(URL.rearrangeServiceQuestions, oRequest)
      .then((res) => {
        resetPage();
        getQuestionsByServiceIdForDashboard(oRequest.serviceId);
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
  };

  const renderQuestions = (p_data, p_id, p_isDep, p_parent) => {
    let service = servicesList.find((x) => x.id === p_id);
    let oAccord = [];
    oAccord = p_data.map((e, index) => {
      let { dependentQuestionsList, id, question, type, isActive } = e;
      let activeDependentQuestionsList = dependentQuestionsList
        ? dependentQuestionsList.filter((ele) => ele.isActive == true)
        : dependentQuestionsList;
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
              {service.isTransferEnabled && (
                <button
                  className="btn btn-sm btn-custom bg-transparent mx-1"
                  type="button"
                  title={t("Link Question")}
                  onClick={(evt) => {
                    onTransferService(evt, p_id, id);
                  }}
                >
                  <i className="fa fa-link"></i>
                </button>
              )}
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Add Question")}
                onClick={(evt) => onAddDepQuestion(evt, e, p_id)}
              >
                <i className="fa fa-plus"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Edit Service question")}
                onClick={(evt) => {
                  if (p_isDep) {
                    onEditDepQuestion(evt, e, p_id, p_parent);
                  } else {
                    onEditQuestion(evt, e, p_id);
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
                    title={t("Move Content Up")}
                    onClick={(evt) =>
                      onMoveQuestion(evt, e, p_id, index, index - 1, p_parent)
                    }
                  >
                    <i className="fa fa-long-arrow-alt-up"></i>
                  </button>
                  <button
                    className="btn btn-sm btn-custom bg-transparent"
                    type="button"
                    title={t("Move Content Down")}
                    onClick={(evt) =>
                      onMoveQuestion(evt, e, p_id, index, index + 1, p_parent)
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
                  if (p_isDep) {
                    onDeleteServiceDependantQuestion(evt, e, !isActive, p_id);
                  } else {
                    onDeleteServiceQuestion(evt, e, p_id, !isActive);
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
                    renderQuestions(dependentQuestionsList, p_id, true, e)
                  : dependentQuestionsList &&
                    dependentQuestionsList.length > 0 &&
                    renderQuestions(
                      activeDependentQuestionsList,
                      p_id,
                      true,
                      e
                    )}
              </div>
            </Card.Body>
          </Accordion.Collapse>
        </Card>
      );
    });
    return <Accordion key={`question${p_id}`}>{oAccord}</Accordion>;
  };

  const onArchiveService = (evt, p_data) => {
    evt.stopPropagation();
    // setLoading(true);
    successWarning(
      p_data.name,
      t("Do you want to delete information, it won't be recoverable"),
      (willDelete) => {
        if (willDelete) {
          let oRequest = {
            serviceIds: [p_data.id],
          };
          API.post(URL.archiveService, oRequest)
            .then(({ data }) => {
              resetPage();
              loadServices();
            })
            .catch((e) => {
              setLoading(false);
              showAlert();
            });
        }
      }
    );
  };

  const renderAccordion = (p_data) => {
    let oAccord = p_data.map((e, index) => {
      let { id, name, isActive, isTransferEnabled } = e;
      return (
        <Card key={id}>
          <Accordion.Toggle
            as={Card.Header}
            eventKey={id}
            onClick={loadQuestions}
            data-id={id}
          >
            {name}
            <div className="float-right">
              <Badge variant="secondary">{t("Service")} </Badge>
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
                title={t("Edit Service")}
                onClick={(evt) => onEditService(evt, e)}
              >
                <i className="fa fa-pencil-alt"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Archive Service")}
                onClick={(evt) => onArchiveService(evt, e)}
              >
                <i className="fa fa-trash-alt"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent"
                type="button"
                title={t("Move Content Up")}
                onClick={(evt) => onMoveService(evt, index, index - 1)}
              >
                <i className="fa fa-long-arrow-alt-up"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent"
                type="button"
                title={t("Move Content Down")}
                onClick={(evt) => onMoveService(evt, index, index + 1)}
              >
                <i className="fa fa-long-arrow-alt-down"></i>
              </button>
              <button
                className={`mx-1 btn btn-sm ${
                  isActive ? "bg-success" : "bg-danger"
                }`}
                type="button"
                title="Toggle Activation"
                onClick={(evt) => {
                  onDeleteService(evt, e, !isActive);
                }}
              >
                {isActive ? t("Active") : t("In Active")}
              </button>
            </div>
          </Accordion.Toggle>
          <Accordion.Collapse eventKey={id} data-id={id}>
            <Card.Body>
              <div className="my-3">
                {showAllQuestions == true
                  ? serviceQuestions &&
                    serviceQuestions[id] &&
                    serviceQuestions[id].length > 0 &&
                    renderQuestions(serviceQuestions[id], id)
                  : serviceQuestions &&
                    serviceQuestions[id] &&
                    serviceQuestions[id].length > 0 &&
                    renderQuestions(
                      serviceQuestions[id].filter(
                        (ele) => ele.isActive == true
                      ),
                      id
                    )}
              </div>
            </Card.Body>
          </Accordion.Collapse>
        </Card>
      );
    });
    return <Accordion key={0}>{oAccord}</Accordion>;
  };

  const cloneService = (p_data) => {
    toggleCloneServiceModal();
    if (p_data) {
      let aList = [];
      for (let i in p_data) {
        for (let j in p_data[i]) {
          let oTemp = {
            communityId: i,
            languageId: languageId,
            serviceId: j * 1,
          };
          if (p_data[i][j].length > 0) {
            oTemp.questions = p_data[i][j];
          }
          aList.push(oTemp);
        }
      }
      let oRequest = {
        languageId: languageId,
        serviceList: aList,
        targetCommunityId: UUID,
      };
      if (aList.length > 0) {
        setLoading(true);
        API.post(URL.cloneMultipleServices, oRequest)
          .then(({ data }) => {
            setservicesList([]);
            setserviceQuestions(null);
            resetPage();
            loadServices();
          })
          .catch((e) => {
            setLoading(false);
            showAlert();
          });
      }
    }
  };

  const cloneQuestions = (p_questionData, p_selectedService) => {
    toggleCloneServiceModal();
    if (p_selectedService && p_questionData) {
      let aQuestionList = [],
        oRequest = {
          languageId: languageId,
          questionList: [],
          serviceId: p_selectedService.value,
          targetCommunityId: UUID,
        };
      for (let i in p_questionData) {
        for (let j in p_questionData[i]) {
          let oTemp = {
            communityId: i,
            languageId: languageId,
            serviceId: j * 1,
            questions: p_questionData[i][j],
          };
          aQuestionList.push(oTemp);
        }
      }
      oRequest.questionList = aQuestionList;
      if (aQuestionList.length > 0) {
        setLoading(true);
        API.post(URL.cloneServiceQuestions, oRequest)
          .then(({ data }) => {
            setservicesList([]);
            setserviceQuestions(null);
            resetPage();
            loadServices();
          })
          .catch((e) => {
            setLoading(false);
            showAlert();
          });
      }
    }
  };

  const toggleAddtionalConfModal = () => {
    setadditionalConfModal((prev) => !prev);
  };

  const toggleAdditionSupportCastModal = () => {
    setsupportcatsModal((prev) => !prev);
  };

  const toggleResponseviewtModal = () => {
    setresponseview((prev) => !prev);
  };

  const togglmangstatusModal = () => {
    setmangstatusview((prev) => !prev);
  };

  const setSelectTypeValue = (e) => {
    setSelectedType(e);
  };

  const toggleIndicatorModal = () => {
    setAddIndicatorModal((prev) => !prev);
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
      {transferServiceModal && (
        <TransferServiceModal
          isOpen={transferServiceModal}
          toggleModal={toggleTransferServiceModal}
          servicesList={servicesList}
          pid={pid}
          qid={qid}
          add={add}
          linkedData={linkedData}
        />
      )}
      {addCloneServiceModal && (
        <AddCloneServiceModal
          isOpen={addCloneServiceModal}
          toggleModal={toggleCloneServiceModal}
          cloneService={cloneService}
          cloneServiceQuestions={cloneQuestions}
          servicesList={servicesList}
        />
      )}
      {addServiceModal && (
        <AddServiceModal
          isOpen={addServiceModal}
          toggleModal={toggleServiceModal}
          addService={addService}
          currentService={serviceToEdit}
          aiSpecificEnabled={
            enableAiSpecificData ? enableAiSpecificData : false
          }
          editService={editService}
        />
      )}
      {addQuestionModal && (
        <AddQuestionModal
          questionId={questionId}
          isOpen={addQuestionModal}
          toggleModal={toggleQuestionModal}
          addQuestion={addQuestion}
          currentQuestion={questionToEdit}
          editQuestion={editQuestion}
          currentServiceId={currentServiceId}
          optionLabels={optionsLabel}
        />
      )}
      {addDependantModal && (
        <AddDependantqustionModal
          questionId={questionId}
          isOpen={addDependantModal}
          toggleModal={toggleDependantModal}
          addQuestion={addDepQuestion}
          currentParent={currentParentQuestion}
          editQuestion={editDepQuestion}
          currentQuestion={currentDependantQuestion}
          optionLabels={optionsLabel}
        />
      )}
      {additionalConfModal && (
        <AdditionalConfModal
          isOpen={additionalConfModal}
          toggleModal={toggleAddtionalConfModal}
        />
      )}
      {supportcatsModal && (
        <AdditionSupportnCatsModal
          isOpen={supportcatsModal}
          toggleModal={toggleAdditionSupportCastModal}
        />
      )}
      {mangstatusview && (
        <Communitymangstatus
          isOpen={mangstatusview}
          toggleModal={togglmangstatusModal}
        />
      )}
      {addIndicatorModal && (
        <AddIndicatorModal
          isOpen={addIndicatorModal}
          toggleModal={toggleIndicatorModal}
        />
      )}
      <Row>
        <Col sm="4" className="text-left my-3">
          {isCloningAVailable && (
            <Button variant="primary" onClick={toggleCloneServiceModal}>
              {t("Clone Service")}
            </Button>
          )}
        </Col>

        {serviceDropDown.includes(UUID) ? (
          <>
            <Col sm="4" className="my-3">
              <Select
                name="selectType"
                placeholder={t("Select Type")}
                value={selectedType}
                onChange={(e) => setSelectTypeValue(e)}
                options={selectTypeOption}
              />
            </Col>
          </>
        ) : (
          ""
        )}

        <Col sm="12" className="text-right my-3">
          <Button variant="primary" onClick={toggleIndicatorModal}>
            {t("Add Indicator")}
          </Button>
          <Button
            variant="primary"
            className="ml-2"
            onClick={toggleServiceModal}
          >
            {t("Add Service")}
          </Button>
        </Col>

        <Col sm="3" className=" my-3">
          <Button variant="primary" onClick={toggleAddtionalConfModal}>
            {t("Additional Configuration")}
          </Button>
        </Col>

        <Col sm="6" className="my-3 hide">
          <Button variant="primary" onClick={toggleAdditionSupportCastModal}>
            {t("Add Support and Categories")}
          </Button>
        </Col>

        <Col sm="3" className="text-right my-3 hide">
          <Button variant="primary" onClick={toggleResponseviewtModal}>
            {t("Notifications Configuration")}
          </Button>
        </Col>

        <Col sm="12">
          {servicesList.length > 0 ? (
            renderAccordion(servicesList)
          ) : (
            <div className="my-2 text-white">
              <strong>{t("Services not found")}</strong>
            </div>
          )}
        </Col>
      </Row>
      {broadCastModal && (
        <Broadcastchange
          isOpen={broadCastModal}
          toggleModal={toggleBroadCastModal}
          UUID={UUID}
          PageToRedirect={"/layout/services"}
          currentNode={currentEditedNode}
          chatType="Service"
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
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
    languageId: selectedLang.languageId,
    userId: communityData.userId,
    isCloningAVailable,
  };
};

export default connect(mapStateToProps, null)(Services);
