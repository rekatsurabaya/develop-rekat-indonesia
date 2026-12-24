import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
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
} from "reactstrap";
import { Card, Button, Row, Col, Form } from "react-bootstrap";
import Select from "react-select";
import { capitalizeFirstLetter } from "../../../../helper";
import { aUserOnBoardingQuestionType } from "../../../../data/config";
import Options from "../Surveys/options/Options";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import Loader from "../../../../components/loaders/loader";
import Optioncomp from "../OptionComp";
import InputComponent from "../../../../components/Custom/InputComponent";
import { Input, Label } from "reactstrap";
import { Cascader } from "antd";
import swal from "sweetalert";
import i18n from "../../../../components/core/i18n";
import { logError } from "../../../../helper/auth";
import CloudinaryService from "../../../../services/cloudinary";
import Collapse from "react-bootstrap/Collapse";
var _ = require("underscore");

const AddQuestionModal = ({
  UUID,
  isOpen,
  toggleModal,
  languageId,
  selectedLang,
  languageList,
  addQuestion,
  currentQuestion,
  editQuestion,
  aliseNameData,
}) => {
  const [t] = useTranslation();
  const [activeTab, setactiveTab] = useState(1);
  const [activeLocale, setActiveLocale] = useState("en_US");
  const [QuestionData, setQuestionData] = useState({});
  const [isMandatory, setisMandatory] = useState(true);
  const [isValidation, setisValidation] = useState(false);
  const [questionOption, setquestionOption] = useState(null);
  const [optionMaps, setoptionMaps] = useState(null);
  const [loading, setLoading] = useState(true);
  const [isValid, setIsValid] = useState(false);
  const [open, setOpen] = useState(false);
  const [imgZoomIn, setImgZoomIn] = useState(false);

  const [indicatorQuestionMappingRequest, setIndicatorQuestionMappingRequest] =
    useState({});
  const [indicatorQuestionMappingList, setIndicatorQuestionMappingList] =
    useState([]);
  const [
    indicatorQuestionMappingListRender,
    setIndicatorQuestionMappingListRender,
  ] = useState([]);
  const [selectedIndicator, setSelectedIndicator] = useState({});
  const [optionListData, setOptionListData] = useState({});
  const [selectedOption, setselectedOption] = useState([]);
  const [provinceOptionList, setProvinceOptionList] = useState([]);
  const [questionImage, setQuestionImage] = useState("");
  const [logo, setLogo] = useState("");
  const [image, setImage] = useState("");
  const [cloudData, setCloudData] = useState({
    cloudName: "",
    cloudPreset: "",
  });

  useEffect(() => {
    let oRequest = {
      communityId: UUID,
    };
    getAllIndicatorList();
    API.post(URL.getRegistrationQuestionsForAllLanguage, oRequest)
      .then(({ data }) => {
        let nQuestionId = 0,
          oData =
            data.data && data.data.responseObject
              ? data.data.responseObject
              : {},
          oFinalData = {},
          oLangData = {},
          oOptionMap = {};
        if (currentQuestion) {
          nQuestionId = currentQuestion[0].questionId;
          for (let j in oData) {
            if (j != nQuestionId) {
              oFinalData[j] = oData[j];
            }
          }
        } else {
          oFinalData = oData;
        }
        for (let i in oFinalData) {
          (oFinalData[i] || []).forEach(
            ({ languageId, optionMap, question, title, questionId }) => {
              oLangData[languageId] = oLangData[languageId] || [];
              oLangData[languageId].push({
                label: question || title,
                value: questionId,
              });
              if (!oOptionMap[languageId]) {
                oOptionMap[languageId] = {};
              }
              let aOptions = [];
              for (let k in optionMap) {
                aOptions.push({
                  value: k,
                  label: optionMap[k],
                  questionId: questionId,
                });
              }
              oOptionMap[languageId][questionId] = aOptions;
            }
          );
        }
        setquestionOption(oLangData);
        setoptionMaps(oOptionMap);
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
      });
  }, []);

  useEffect(() => {
    let oRequest = {
      communityid: UUID,
    };
    API.post(URL.getDashboardConfigurationByCommunityId, oRequest)
      .then(({ data }) => {
        let oCommData = data.data;
        let cloudName = oCommData.cloudinaryCloudName,
          cloudPreset = oCommData.cloudinaryPreset;
        setCloudData({ cloudName: cloudName, cloudPreset: cloudPreset });
      })
      .catch((error) => {});
  }, [UUID]);

  useEffect(() => {
    if (aliseNameData && activeTab) {
      let oRequest = {
        communityId: UUID,
        languageId: activeTab,
        labelType: "Dashboard",
      };
      API.post(URL.getTranslationsByCommunityId, oRequest)
        .then(({ data }) => {
          let oData = data.data,
            oTranslation = oData.label ? oData.label : {};

          i18n.addResources(activeLocale, "translation", oTranslation);
          i18n.changeLanguage(activeLocale);
          const newProvinceOptionList = aliseNameData.map((splitData) => ({
            label: t(splitData),
            value: t(splitData),
          }));
          setProvinceOptionList(newProvinceOptionList);
        })
        .catch((err) => {
          const errorObj = {
            component: "AddQuestionModal",
            method: "Modal Closed",
            error: err,
          };
          logError(errorObj);
        });
    }
  }, [activeTab, aliseNameData]);

  useEffect(() => {
    if (Object.keys(QuestionData).length > 0) {
      checkIsValid(QuestionData);
    }
  }, [activeTab]);

  useEffect(() => {
    if (currentQuestion) {
      if (currentQuestion && currentQuestion[0].imageTags != null) {
        setImage(currentQuestion && currentQuestion[0]?.imageTags);
      } else {
        setImage("");
      }

      let oRequest = {
        communityId: UUID,
      };

      API.post(URL.getMasterIndicatorMapping, oRequest).then((res) => {
        let masterIndicatorMappingList =
          res.data.data.masterIndicatorMappingList;
        API.post(URL.getUserIndicatorQuestionMapping, oRequest)
          .then(({ data }) => {
            setIndicatorQuestionMappingRequest(
              data.data.userIndicatorQuestionLinking
            );
            setIndicatorQuestionMappingList(
              data.data.userIndicatorQuestionLinking
                .userIndicatorQuestionMapping
            );
            masterIndicatorMappingList.map((indicator, idx) => {
              if (indicator.isActive) {
                setIndicatorQuestionMappingListRender((prevVals) => [
                  ...prevVals,
                  { label: indicator.indicatorLabel, value: indicator.id },
                ]);
              }
            });
          })
          .catch((err) => {
            let oIndicatorQuestionLinking = {
              communityId: UUID,
              userIndicatorQuestionMapping: [],
            };
            setIndicatorQuestionMappingRequest(oIndicatorQuestionLinking);
            setIndicatorQuestionMappingList([]);
            masterIndicatorMappingList.map((indicator, idx) => {
              if (indicator.isActive) {
                setIndicatorQuestionMappingListRender((prevVals) => [
                  ...prevVals,
                  { label: indicator.indicatorLabel, value: indicator.id },
                ]);
              }
            });
          });
      });
      let oQuestion = {},
        bMandatory = false,
        bIsValidation = false;
      currentQuestion.forEach(
        ({
          languageId,
          question,
          type,
          title,
          optionMap,
          isMandatory,
          isValidation,
          dependentQuestion,
          dependentOption,
          questionId,
          commonIdentifier,
        }) => {
          let aOptions = [];
          let oOptionListData = optionListData;
          for (let o in optionMap) {
            aOptions.push(optionMap[o]);

            if (oOptionListData[languageId])
              oOptionListData[languageId].push({
                value: o,
                label: optionMap[o],
                questionId: questionId,
              });
            else {
              oOptionListData[languageId] = [];
              oOptionListData[languageId].push({
                value: o,
                label: optionMap[o],
                questionId: questionId,
              });
            }
          }
          setOptionListData(oOptionListData);
          oQuestion[languageId] = {
            commonIdentifier,
            title,
            name: question,
            type: { value: type, label: capitalizeFirstLetter(type) },
            nominals: aOptions,
            dependantQuestion: dependentQuestion ? dependentQuestion : [],
            dependantOptions: dependentOption,
          };
          bMandatory = isMandatory;
          bIsValidation = isValidation;
        }
      );
      setisMandatory(bMandatory);
      setisValidation(bIsValidation);
      setQuestionData(oQuestion);
    }
  }, [currentQuestion]);

  const getAllIndicatorList = () => {
    let oRequest = {
      communityId: UUID,
    };
    let allIndicatorMapping = API.post(URL.getMasterIndicatorMapping, oRequest);

    Promise.all([allIndicatorMapping])
      .then(([allIndicators]) => {
        let oData =
          allIndicators.data.data &&
          Object.keys(allIndicators.data.data).length > 0
            ? allIndicators.data.data
            : {};
        let masterIndicatorMappingList = oData.masterIndicatorMappingList;

        masterIndicatorMappingList.map((indicator, idx) => {
          if (indicator.isActive) {
            setIndicatorQuestionMappingListRender((prevVals) => [
              ...prevVals,
              { label: indicator.indicatorLabel, value: indicator.id },
            ]);
          }
        });
      })
      .catch((e) => {
        // showAlert();
        setLoading(false);
      });
  };

  const handleInputChange = (p_val, p_name, p_id) => {
    let oData = { ...QuestionData };
    if (p_name == "imageTags") {
      let oFile;

      if (p_val != "removeImage") {
        oFile = p_val.target.files[0];
        setImage(URL.createObjectURL(oFile));
        const dataForm = new FormData();
        dataForm.append("upload_preset", cloudData.cloudPreset);
        dataForm.append("file", oFile);
        CloudinaryService.post(`/${cloudData.cloudName}/upload`, dataForm)
          .then(({ data }) => {
            setLoading(false);
            setQuestionImage(data.secure_url);
            // handleInputChange(data.secure_url, p_name, p_id);
            let imageTags = [];
            imageTags.push(data.secure_url);
            languageList.forEach(({ languageName, languageId }) => {
              oData[languageId][p_name] = imageTags;
            });
          })
          .catch((error) => {
            setLoading(false);
          });
      } else {
        oFile = "";
        setImage("");
      }

      checkIsValid(oData);
      setQuestionData(oData);
    } else {
      if (!oData[p_id]) {
        oData[p_id] = {};
      }
      oData[p_id][p_name] = p_val;
    }

    checkIsValid(oData);
    setQuestionData(oData);
  };

  const handleSlectTypeChange = (p_val, p_name) => {
    let oData = { ...QuestionData };
    languageList.forEach(({ languageName, languageId }) => {
      if (!oData[languageId]) {
        oData[[languageId]] = {};
      }
      oData[[languageId]][p_name] = p_val;
    });

    checkIsValid(oData);
    setQuestionData(oData);
  };
  const checkIsValid = (data) => {
    if (data) {
      if (data[activeTab]) {
        if (
          data[activeTab]["title"] &&
          data[activeTab]["name"] &&
          data[activeTab]["type"]
        ) {
          return setIsValid(true);
        } else {
          return setIsValid(false);
        }
      } else {
        return setIsValid(false);
      }
    }
  };

  const showOption = (p_data) => {
    if (p_data && p_data.type) {
      let { value } = p_data.type;
      return value === "dropdown" || value === "radio" || value === "checkbox";
    }
    return false;
  };

  const handleOptionsChange = (p_data, { lang }, p_event) => {
    let oData = { ...QuestionData };
    languageList.forEach(({ languageName, languageId }) => {
      if (!oData[languageId]) {
        oData[languageId] = {};
      }
      if (lang === languageId || !oData[languageId]["nominals"]) {
        oData[languageId]["nominals"] = p_data.slice();
      } else if (oData[languageId]["nominals"].length < p_data.length) {
        oData[languageId]["nominals"].push(p_data[p_data.length - 1]);
      }
    });
    setQuestionData(oData);
  };

  const getCurrentOptions = (p_lang) => {
    if (
      QuestionData[p_lang] &&
      QuestionData[p_lang].dependantQuestion &&
      optionMaps
    ) {
      let { value } = QuestionData[p_lang].dependantQuestion;
      return optionMaps[p_lang] && optionMaps[p_lang][value]
        ? optionMaps[p_lang][value]
        : [];
    }
    return [];
  };

  /*  const handleOptionsChange = (p_data,{lang}) =>{
         let oData = {...QuestionData};
         if(!oData[lang]){
             oData[lang] = {};
         }
         oData[lang]['nominals'] = p_data;
         setQuestionData(oData);
     } */

  const computeNavLinks = () => {
    return languageList.map((langValue) => {
      const setActiveTabLang = (langValue) => {
        setactiveTab(langValue.languageId);
        setActiveLocale(langValue.locale);
      };
      return (
        <NavItem key={langValue.languageId}>
          <NavLink
            onClick={(e) => setActiveTabLang(langValue)}
            className={`${activeTab === langValue.languageId ? "active" : ""}`}
          >
            {t(langValue.languageName)}
          </NavLink>
        </NavItem>
      );
    });
  };
  const addQuestionOption = (p_lang, p_index) => {
    let oData = { ...QuestionData };
    if (p_index !== undefined) {
      oData[p_lang].dependantQuestion.splice(p_index, 1);
      oData[p_lang].dependantOptions.splice(p_index, 1);
    } else {
      if (!oData[p_lang]) {
        oData[p_lang] = { dependantQuestion: [], dependantOptions: [] };
      }
      if (!oData[p_lang].dependantQuestion) {
        oData[p_lang].dependantQuestion = [];
      }
      if (!oData[p_lang].dependantOptions) {
        oData[p_lang].dependantOptions = [];
      }
      oData[p_lang].dependantQuestion.push(null);
      oData[p_lang].dependantOptions.push([]);
    }
    setQuestionData(oData);
  };
  const changeQuestionOption = (p_lang, p_e, p_index) => {
    let oData = { ...QuestionData };
    if (!oData[p_lang]) {
      oData[p_lang] = { dependantQuestion: [] };
    }
    oData[p_lang].dependantQuestion[p_index] = p_e;
    setQuestionData(oData);
  };
  const changeOptionset = (p_lang, p_val, p_index) => {
    let oData = { ...QuestionData };
    if (!oData[p_lang]) {
      oData[p_lang] = { dependantOptions: [] };
    }
    oData[p_lang].dependantOptions[p_index] = p_val;
    setQuestionData(oData);
  };

  // Code for indicator mapping
  const handleIndicatorSelect = (selectedIndicator) => {
    let oindicatorQuestionMappingList = indicatorQuestionMappingList;
    if (
      _.findIndex(oindicatorQuestionMappingList, {
        indicatorId: selectedIndicator.value,
      }) == -1
    ) {
      setSelectedIndicator(selectedIndicator);
      setselectedOption([]);
      return;
    }
    let indicatorIndex = _.findIndex(oindicatorQuestionMappingList, {
      indicatorId: selectedIndicator.value,
    });
    let oSelectedIndicator = [];
    optionListData[languageId].map((opt) => {
      let idx = _.findIndex(
        oindicatorQuestionMappingList[indicatorIndex].indicatorQuestionList,
        { questionId: opt.questionId, languageId: languageId }
      );
      if (idx != -1) {
        if (
          oindicatorQuestionMappingList[indicatorIndex].indicatorQuestionList[
            idx
          ].selectedOptions.includes(opt.value)
        )
          oSelectedIndicator.push([opt.value]);
      }
    });
    setSelectedIndicator(selectedIndicator);
    setselectedOption(oSelectedIndicator);
  };
  const onOptionChange = (e, op) => {
    setselectedOption(e);
  };
  const mapIndicator = () => {
    let oindicatorQuestionMappingRequest = indicatorQuestionMappingRequest,
      oindicatorQuestionMappingList = indicatorQuestionMappingList;
    currentQuestion.map((question) => {
      let indicatorIndex = _.findIndex(oindicatorQuestionMappingList, {
        indicatorId: selectedIndicator.value,
      });
      let idx;
      if (indicatorIndex != -1)
        idx = _.findIndex(
          oindicatorQuestionMappingList[indicatorIndex].indicatorQuestionList,
          { questionId: question.questionId, languageId: question.languageId }
        );
      if (indicatorIndex == -1) {
        let tempObj = {
          indicatorId: selectedIndicator.value,
          indicatorName: selectedIndicator.label,
          indicatorQuestionList: [],
        };
        tempObj.indicatorQuestionList.push({
          questionId: question.questionId,
          parentQuestionId: 0,
          subQuestionId: question.subQuestionId ? question.subQuestionId : 0,
          selectedOptions: selectedOption.flat(),
          languageId: question.languageId,
        });
        oindicatorQuestionMappingList.push(tempObj);
      } else if (idx == -1) {
        oindicatorQuestionMappingList[
          indicatorIndex
        ].indicatorQuestionList.push({
          questionId: question.questionId,
          parentQuestionId: 0,
          subQuestionId: question.subQuestionId ? question.subQuestionId : 0,
          selectedOptions: selectedOption.flat(),
          languageId: question.languageId,
        });
      } else {
        let currentOption =
          oindicatorQuestionMappingList[indicatorIndex].indicatorQuestionList[
            idx
          ].selectedOptions;
        oindicatorQuestionMappingList[indicatorIndex].indicatorQuestionList[
          idx
        ].selectedOptions = selectedOption.flat();
      }
    });
    oindicatorQuestionMappingRequest.userIndicatorQuestionMapping =
      oindicatorQuestionMappingList;
    setLoading(true);
    API.post(
      URL.addUpdateUserIndicatorQuestionMapping,
      oindicatorQuestionMappingRequest
    )
      .then(({ data }) => {
        setLoading(false);
        if (data.status == 200) {
          setselectedOption([]);
          swal(t("Mapping Updated"), {
            icon: "success",
          });
        }
      })
      .catch((e) => {
        setLoading(false);
      });
  };

  const modelClosed = () => {
    let oRequest = {
      communityId: UUID,
      languageId: selectedLang.languageId,
      labelType: "Dashboard",
    };
    API.post(URL.getTranslationsByCommunityId, oRequest)
      .then(({ data }) => {
        let oData = data.data,
          oTranslation = oData.label ? oData.label : {};

        i18n.addResources(selectedLang.locale, "translation", oTranslation);
        i18n.changeLanguage(selectedLang.locale);
      })
      .catch((err) => {
        const errorObj = {
          component: "AddQuestionModal",
          method: "Modal Closed",
          error: err,
        };
        logError(errorObj);
      });
  };
  const enlargeImg = (e) => {
    setImgZoomIn((prev) => !prev);
  };
  // END
  const computeTabPane = () => {
    return languageList.map(({ languageName, languageId, locale }) => {
      const handleSelectProvince = (p_val, lang) => {
        let aOptionsVal = p_val.map(({ value }) => value);
        let oData = { ...QuestionData };
        languageList.forEach(({ languageName, languageId }) => {
          if (!oData[languageId]) {
            oData[languageId] = {};
          }

          if (lang === languageId) {
            oData[languageId]["nominals"] = aOptionsVal.slice();
          }
        });
        setQuestionData(oData);
        checkIsValid(oData);
      };

      const handleSelectDistrict = (p_val, lang) => {
        let aOptionsVal = p_val.map(({ value }) => value);
        let oData = { ...QuestionData };
        languageList.forEach(({ languageName, languageId }) => {
          if (!oData[languageId]) {
            oData[languageId] = {};
          }

          if (lang === languageId) {
            oData[languageId]["nominals"] = aOptionsVal.slice();
          }
        });
        setQuestionData(oData);
      };
      return (
        <TabPane tabId={languageId} key={`tabpane-${languageId}`}>
          <Optioncomp
            langId={languageId}
            questionOptions={
              questionOption && questionOption[languageId]
                ? questionOption[languageId]
                : []
            }
            options={
              optionMaps && optionMaps[languageId]
                ? optionMaps[languageId]
                : null
            }
            selectedQuestions={
              QuestionData[languageId] &&
              QuestionData[languageId].dependantQuestion
                ? QuestionData[languageId].dependantQuestion
                : []
            }
            selectedOptions={
              QuestionData[languageId]
                ? QuestionData[languageId].dependantOptions
                : []
            }
            onAddQuestion={addQuestionOption}
            onChangeQuestion={changeQuestionOption}
            onChangeOptionset={changeOptionset}
          />
          <Form.Group>
            <Form.Label>{t("Common Identifier")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "commonIdentifier", languageId)
              }
              value={
                QuestionData[languageId]
                  ? QuestionData[languageId].commonIdentifier
                  : ""
              }
            />
          </Form.Group>
          <Form.Group>
            <Form.Label>{t("Question Title")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "title", languageId)
              }
              value={
                QuestionData[languageId] ? QuestionData[languageId].title : ""
              }
            />
          </Form.Group>
          <Button
            onClick={() => setOpen(!open)}
            aria-controls="example-collapse-text"
            aria-expanded={open}
            className="add-image-button"
          >
            Add Image
          </Button>
          <Collapse className="form-accordion" in={open}>
            <Form.Group>
              <Row>
                <Col xs={4} className="clearImageBtn">
                  <Label for="exampleFile" className="inputLabel">
                    {image != "" ? "Change File" : "Choose File"}
                  </Label>
                  <Input
                    type="file"
                    name="exampleFile"
                    id="exampleFile"
                    className="communityLogo_fileupload image-preview-input form-control-file logo_show"
                    accept=".jpg, .jpeg, .png"
                    onChange={(e) =>
                      handleInputChange(e, "imageTags", languageId)
                    }
                  />
                  <Button
                    onClick={(e) => {
                      handleInputChange("removeImage", "imageTags", languageId);
                    }}
                    aria-controls="example-collapse-text"
                    aria-expanded={open}
                    className="add-image-button"
                  >
                    Clear
                  </Button>
                </Col>
                <Col xs={8}>
                  <div className="col-lg-3 logoThumbnails text-right my-2">
                    {/* <Button className="removeImage"
                onClick={(e) =>{handleInputChange("removeImage", "imageTags", languageId)}}
                ><i class="fa fa-times" aria-hidden="true"></i></Button> */}
                    <img
                      alt=""
                      src={image}
                      className="img-responsive noImage"
                      onError={(e) => {
                        e.target.src = require("../../../../assets/images/no-image.png"); // default image
                      }}
                    />
                  </div>
                </Col>
              </Row>
            </Form.Group>
          </Collapse>
          <Form.Group>
            <Form.Label>{t("Question Name * (Required)")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "name", languageId)
              }
              value={
                QuestionData[languageId] ? QuestionData[languageId].name : ""
              }
            />
          </Form.Group>
          <Form.Group>
            <Form.Label>{t("Question Type * (Required)")}</Form.Label>
            <Select
              name={`type#${languageName}`}
              placeholder={t("Please Select Type")}
              // isDisabled={!!currentQuestion}
              options={aUserOnBoardingQuestionType}
              onChange={(e) => handleSlectTypeChange(e, "type")}
              value={
                QuestionData[languageId] ? QuestionData[languageId].type : ""
              }
            />
          </Form.Group>

          <Form.Group>
            {QuestionData[languageId] &&
              QuestionData[languageId].commonIdentifier?.toUpperCase() ===
                "PROVINCE" &&
              showOption(QuestionData[languageId]) && (
                <>
                  <Form.Label>{t("Please Select Province")}</Form.Label>
                  <Select
                    isMulti
                    name="province"
                    value={
                      QuestionData[languageId] &&
                      QuestionData[languageId].nominals
                        ? QuestionData[languageId].nominals.map((nominal) => ({
                            value: nominal,
                            label: nominal,
                          }))
                        : []
                    }
                    onChange={(e) => handleSelectProvince(e, languageId)}
                    options={provinceOptionList}
                    closeMenuOnSelect={false}
                  />
                </>
              )}
          </Form.Group>

          <Form.Group>
            {QuestionData[languageId] &&
              QuestionData[languageId].commonIdentifier?.toUpperCase() ===
                "DISTRICT" &&
              showOption(QuestionData[languageId]) && (
                <>
                  <Form.Label>{t("Please Select District")}</Form.Label>
                  <Select
                    isMulti
                    name="district"
                    value={
                      QuestionData[languageId] &&
                      QuestionData[languageId].nominals
                        ? QuestionData[languageId].nominals.map((nominal) => ({
                            value: nominal,
                            label: nominal,
                          }))
                        : []
                    }
                    onChange={(e) => handleSelectDistrict(e, languageId)}
                    options={[]}
                    closeMenuOnSelect={false}
                  />
                </>
              )}
          </Form.Group>
          <Form.Group>
            {!(
              (QuestionData[languageId] &&
                QuestionData[languageId].commonIdentifier?.toUpperCase() ===
                  "PROVINCE") ||
              (QuestionData[languageId] &&
                QuestionData[languageId].commonIdentifier?.toUpperCase() ===
                  "DISTRICT")
            ) &&
              showOption(QuestionData[languageId]) && (
                <Options
                  flag={false}
                  name={`nominal#${languageName}`}
                  lang={languageId}
                  value={
                    QuestionData[languageId] &&
                    QuestionData[languageId].nominals
                      ? QuestionData[languageId].nominals
                      : []
                  }
                  onChange={handleOptionsChange}
                />
              )}
          </Form.Group>
          <Row>
            <Col lg={5}>
              <Form.Group>
                <Form.Label>{t("Indicator Name")}</Form.Label>
                <Select
                  name={`indicator#${languageName}`}
                  placeholder={t("Please Select Indicator Name")}
                  options={indicatorQuestionMappingListRender}
                  onChange={(e) => handleIndicatorSelect(e)}
                  value={selectedIndicator}
                />
              </Form.Group>
            </Col>
            <Col lg={5}>
              <Form.Group>
                <Form.Label>{t("Option List")}</Form.Label>
                <Cascader
                  style={{ width: "100%" }}
                  options={optionListData[languageId]}
                  onChange={(e, op) => onOptionChange(e, op)}
                  multiple
                  value={selectedOption}
                  placeholder={t("Please Select")}
                  dropdownMenuColumnStyle={{
                    maxWidth: "250px",
                  }}
                />
              </Form.Group>
            </Col>
            <Col lg={2}>
              <Button
                variant="primary"
                className="mt-4"
                onClick={(e) => mapIndicator()}
              >
                {t("Map")}
              </Button>
            </Col>
          </Row>
        </TabPane>
      );
    });
  };
  return (
    <>
      <Loader isLoading={loading} />
      <Modal
        isOpen={isOpen}
        toggle={toggleModal}
        onExit={modelClosed}
        size="lg"
      >
        <ModalHeader toggle={toggleModal}>
          {t("Add Question")}

          <Button variant="primary" onClick={toggleModal}>
            <i className=" fa fa-window-close "></i>
          </Button>
        </ModalHeader>
        <ModalBody>
          <Card className="border-0 text-black">
            <Card.Body>
              <div className="my-2">
                <Form.Check
                  disabled
                  type="checkbox"
                  id="mandatory_question_checkbox"
                >
                  <Form.Check.Input
                    type="checkbox"
                    checked={isMandatory}
                    onChange={({ target }) => setisMandatory(target.checked)}
                  />
                  <Form.Check.Label>{t("Mandatory")}</Form.Check.Label>
                </Form.Check>
                <Form.Check
                  disabled
                  type="checkbox"
                  id="validation_question_checkbox"
                >
                  <Form.Check.Input
                    type="checkbox"
                    checked={isValidation}
                    onChange={({ target }) => setisValidation(target.checked)}
                  />
                  <Form.Check.Label>{t("Validation")}</Form.Check.Label>
                </Form.Check>
              </div>
              <Nav tabs>{computeNavLinks()}</Nav>
              <TabContent activeTab={activeTab}>{computeTabPane()}</TabContent>
            </Card.Body>
          </Card>
        </ModalBody>
        <ModalFooter>
          {currentQuestion ? (
            <Button
              variant="primary"
              disabled={!isValid}
              onClick={(e) => {
                editQuestion(QuestionData, isMandatory, isValidation);
              }}
            >
              {t("Save")}
            </Button>
          ) : (
            <Button
              variant="primary"
              disabled={!isValid}
              onClick={(e) =>
                addQuestion(QuestionData, isMandatory, isValidation)
              }
            >
              {t("Add")}
            </Button>
          )}
        </ModalFooter>
      </Modal>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
    languageId: selectedLang.languageId,
    selectedLang,
  };
};
export default connect(mapStateToProps, null)(AddQuestionModal);
