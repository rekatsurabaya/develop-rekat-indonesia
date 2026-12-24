import React, { useCallback, useEffect, useState } from "react";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { Card, Button, Row, Col, Form } from "react-bootstrap";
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
import Select from "react-select";
import { capitalizeFirstLetter } from "../../../../helper";
import { aQuestionType } from "../../../../data/config";
import Options from "../Surveys/options/Options";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import Loader from "../../../../components/loaders/loader";
import Optioncomp from "../OptionComp";
import InputComponent from "../../../../components/Custom/InputComponent";
import { Cascader } from "antd";
import swal from "sweetalert";
import { Input, Label } from "reactstrap";
import CloudinaryService from "../../../../services/cloudinary";
import Collapse from "react-bootstrap/Collapse";

var _ = require("underscore");

const AddQuestionModal = ({
  UUID,
  languageId,
  languageList,
  isOpen,
  toggleModal,
  addQuestion,
  currentQuestion,
  editQuestion,
  currentServiceId,
  optionLabels,
  questionId,
}) => {
  const [t] = useTranslation();
  const [activeTab, setactiveTab] = useState(1);
  const [isMandatory, setisMandatory] = useState(true);
  const [QuestionData, setQuestionData] = useState({});
  const [loading, setLoading] = useState(true);
  const [questionOption, setquestionOption] = useState(null);
  const [optionMaps, setoptionMaps] = useState(null);
  const [isValid, setIsValid] = useState(false);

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
  const [open, setOpen] = useState(false);
  const [imgZoomIn, setImgZoomIn] = useState(false);
  const [questionImage, setQuestionImage] = useState("");
  const [logo, setLogo] = useState("");
  const [image, setImage] = useState("");
  const [cloudData, setCloudData] = useState({
    cloudName: "",
    cloudPreset: "",
  });

  // commenting below code because this code enable save button while changing the language tab in add/edit question pop up model

  // useEffect(() => {
  //   if (Object.keys(QuestionData).length > 0) {
  //     checkIsValid(QuestionData)
  //   }
  // }, [activeTab])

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
      // API.post(URL.getMasterIndicatorMapping,{}).then(res => {
      //   let masterIndicatorMappingList = res.data.data.masterIndicatorMappingList
      //   API.post(URL.getIndicatorQuestionMapping,oRequest).then(({data}) => {
      //     setIndicatorQuestionMappingRequest(data.data.indicatorQuestionLinking)
      //     setIndicatorQuestionMappingList(data.data.indicatorQuestionLinking.indicatorQuestionMapping)

      //     masterIndicatorMappingList.map((indicator) => {
      //       if (indicator.isActive) {
      //           setIndicatorQuestionMappingListRender((prevVals) => [...prevVals, { "label": indicator.indicatorLabel, "value": indicator.id }]);
      //       }
      //     })
      //   })
      // })
      API.post(URL.getMasterIndicatorMapping, oRequest).then((res) => {
        let masterIndicatorMappingList =
          res.data.data.masterIndicatorMappingList;
        API.post(URL.getIndicatorQuestionMapping, oRequest).then(({ data }) => {
          setIndicatorQuestionMappingRequest(
            data?.data?.indicatorQuestionLinking || []
          );
          setIndicatorQuestionMappingList(
            data?.data?.indicatorQuestionLinking?.indicatorQuestionMapping || []
          );

          let list = [];
          const MappedIndicators =
            data?.data?.indicatorQuestionLinking?.indicatorQuestionMapping ||
            [];
          masterIndicatorMappingList.map((masterList) => {
            const getFilteredMasterId = MappedIndicators.filter(
              (list) => list.indicatorId == masterList.id
            );
            const filterByQuestion =
              getFilteredMasterId.length > 0
                ? (getFilteredMasterId[0].indicatorQuestionList || []).filter(
                    (list) => list.questionId == questionId
                  )
                : [];

            if (masterList?.isActive) {
              if (
                getFilteredMasterId.length > 0 &&
                filterByQuestion.length > 0
              ) {
                list = [
                  ...list,
                  {
                    label: `${masterList.indicatorLabel}`,
                    value: masterList.id,
                    mapped: true,
                  },
                ];
              } else {
                list = [
                  ...list,
                  {
                    label: `${masterList.indicatorLabel}`,
                    value: masterList.id,
                    mapped: false,
                  },
                ];
              }
            }
          });
          setIndicatorQuestionMappingListRender(list);
        });
      });
      let oSurvey = {},
        bMandatory = false;
      currentQuestion.forEach(
        ({
          languageId,
          question,
          type,
          title,
          optionMap,
          isMandatory,
          dependentQuestion,
          dependentOption,
          optionLabelMap,
          questionId,
          commonIdentifier,
        }) => {
          let aOptions = [],
            aOptionLabelMap = [];
          let oOptionListData = optionListData;
          for (let o in optionMap) {
            aOptions.push(optionMap[o]);
            if (optionLabelMap) {
              aOptionLabelMap.push({
                value: optionLabelMap[o] ? optionLabelMap[o] : "",
                label: optionLabelMap[o] ? optionLabelMap[o] : "",
              });
            }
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
          oSurvey[languageId] = {
            title,
            name: question,
            type: { value: type, label: capitalizeFirstLetter(type) },
            nominals: aOptions,
            dependantQuestion: dependentQuestion ? dependentQuestion : [],
            dependantOptions: dependentOption,
            optionLabels: aOptionLabelMap,
            commonIdentifier,
          };
          bMandatory = isMandatory;
        }
      );
      // console.log("bMandatory1",bMandatory,oSurvey)
      setisMandatory(bMandatory);
      setQuestionData(oSurvey);
    }
  }, [currentQuestion]);

  useEffect(() => {
    if (currentServiceId) {
      let oRequest = {
        communityId: UUID,
        languageId: languageId,
        serviceId: currentServiceId,
      };
      API.post(URL.getQuestionsByServiceIdForAllLanguage, oRequest)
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
    }
  }, [currentServiceId]);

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
            // setImage(data.secure_url)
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

  const colorStyles = {
    option: (styles, { data, isDisabled, isFocused, isSelected }) =>
      data.mapped ? { ...styles, backgroundColor: "#f3d491" } : { ...styles },
  };

  const checkIsValid = (data) => {
    if (data) {
      // if (data[activeTab]) {
      //   if (data[activeTab]["title"] && data[activeTab]["name"] && data[activeTab]["type"]) {
      //     return setIsValid(true)
      //   } else {
      //     return setIsValid(false)
      //   }
      // } else {
      //   return setIsValid(false)
      // }
      setIsValid(true);
    }
  };
  const enlargeImg = (e) => {
    setImgZoomIn((prev) => !prev);
  };

  const computeNavLinks = () => {
    return languageList.map(({ languageName, languageId }) => {
      return (
        <NavItem key={languageId}>
          <NavLink
            onClick={() => setactiveTab(languageId)}
            className={`${activeTab === languageId ? "active" : ""}`}
          >
            {t(languageName)}
          </NavLink>
        </NavItem>
      );
    });
  };
  const handleOptionsChange = (p_data, { lang }, p_event) => {
    setIsValid(true);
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
  /*  const handleOptionsChange = (p_data,{lang}) =>{
         let oData = {...QuestionData};
         if(!oData[lang]){
             oData[lang] = {};
         }
         oData[lang]['nominals'] = p_data;
         setQuestionData(oData);
     } */
  const showOption = (p_data) => {
    if (p_data && p_data.type) {
      let { value } = p_data.type;
      return value === "dropdown" || value === "radio" || value === "checkbox";
    }
    return false;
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
  const handleIndicatorSelect = (selectedIndicator) => {
    let oindicatorQuestionMappingList = indicatorQuestionMappingList;
    let oSelectedIndicator = [];
    (optionListData[languageId] || []).map((opt) => {
      let filterIndicatorOnSelectedId = oindicatorQuestionMappingList.filter(
        (indicatorList) => indicatorList.indicatorId === selectedIndicator.value
      );
      let idx =
        filterIndicatorOnSelectedId.length > 0
          ? _.findIndex(filterIndicatorOnSelectedId[0]?.indicatorQuestionList, {
              questionId: opt.questionId,
              languageId: languageId,
            })
          : -1;
      if (idx !== -1) {
        if (
          filterIndicatorOnSelectedId[0].indicatorQuestionList[
            idx
          ].selectedOptions.includes(opt.value)
        )
          oSelectedIndicator.push([opt.value]);
      }
    });
    setSelectedIndicator(selectedIndicator);
    setselectedOption(oSelectedIndicator);
    checkIsValid(oSelectedIndicator);
  };
  const onOptionChange = (e, op) => {
    setselectedOption(e);
  };
  const mapIndicator = () => {
    let oindicatorAddQuestionInMappingList = {
        indicatorId: selectedIndicator.value,
        indicatorName: selectedIndicator.label,
        isActive: true,
        indicatorQuestionList: [],
      },
      idx,
      oindicatorQuestionMappingRequest = indicatorQuestionMappingRequest,
      oindicatorQuestionMappingList = indicatorQuestionMappingList;
    currentQuestion.map((question) => {
      let filterIndicatorOnSelectedId = oindicatorQuestionMappingList.filter(
        (indicatorList) => indicatorList.indicatorId === selectedIndicator.value
      );
      idx =
        filterIndicatorOnSelectedId.length > 0
          ? _.findIndex(filterIndicatorOnSelectedId[0].indicatorQuestionList, {
              questionId: question.questionId,
              languageId: question.languageId,
            })
          : -1;
      if (idx == -1) {
        if (selectedOption && selectedOption.length >= 0) {
          oindicatorAddQuestionInMappingList.indicatorQuestionList = [
            ...oindicatorAddQuestionInMappingList.indicatorQuestionList,
            {
              questionId: question.questionId,
              parentQuestionId: 0,
              subQuestionId: question.subQuestionId
                ? question.subQuestionId
                : 0,
              selectedOptions: selectedOption.flat(),
              languageId: question.languageId,
            },
          ];
        }
      } else {
        let currentOption =
          filterIndicatorOnSelectedId[0].indicatorQuestionList[idx]
            .selectedOptions;
        filterIndicatorOnSelectedId[0].indicatorQuestionList[
          idx
        ].selectedOptions = selectedOption.flat();
      }
    });
    idx != -1
      ? (oindicatorQuestionMappingRequest.indicatorQuestionMapping =
          selectedOption.length > 0
            ? oindicatorQuestionMappingList
            : oindicatorQuestionMappingList)
      : // oindicatorQuestionMappingList.filter(
        //     (indicatorList) =>
        //       indicatorList.indicatorId != selectedIndicator.value
        //   ))
        (oindicatorQuestionMappingRequest.indicatorQuestionMapping =
          selectedOption.length > 0
            ? [
                ...oindicatorQuestionMappingList,
                oindicatorAddQuestionInMappingList,
              ]
            : //oindicatorQuestionMappingList
              [
                ...oindicatorQuestionMappingList,
                oindicatorAddQuestionInMappingList,
              ]);
    setLoading(true);
    API.post(
      URL.addUpdateIndicatorQuestionMapping,
      oindicatorQuestionMappingRequest
    )
      .then(({ data }) => {
        setLoading(false);
        let oRequest = { communityId: UUID };
        API.post(URL.getIndicatorQuestionMapping, oRequest).then(({ data }) => {
          setIndicatorQuestionMappingRequest(
            data.data.indicatorQuestionLinking
          );
          setIndicatorQuestionMappingList(
            data.data.indicatorQuestionLinking.indicatorQuestionMapping
          );
        });
        if (data.status == 200) {
          // setselectedOption([])
          swal(t("Mapping Updated"), {
            icon: "success",
          });
        }
      })
      .catch((e) => {
        setLoading(false);
      });
  };
  const computeTabPane = () => {
    return languageList.map(({ languageName, languageId, locale }) => {
      return (
        <TabPane tabId={languageId} key={`tabpane-${languageId}`}>
          <Loader isLoading={loading} />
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
            <Form.Group>
              <Form.Label>{t("Common Identifier")}</Form.Label>
              <InputComponent
                onChange={({ target }) =>
                  handleInputChange(
                    target.value,
                    "commonIdentifier",
                    languageId
                  )
                }
                value={
                  QuestionData[languageId]
                    ? QuestionData[languageId].commonIdentifier
                    : ""
                }
              />
            </Form.Group>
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
              options={aQuestionType}
              onChange={(e) => handleSlectTypeChange(e, "type")}
              value={
                QuestionData[languageId] ? QuestionData[languageId].type : ""
              }
            />
          </Form.Group>
          <Row>
            <Col>
              <Form.Group>
                {showOption(QuestionData[languageId]) && (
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
            </Col>
            <Col>
              {showOption(QuestionData[languageId]) && (
                <Form.Group>
                  {(QuestionData[languageId] &&
                  QuestionData[languageId].nominals
                    ? QuestionData[languageId].nominals
                    : []
                  ).map((e, index) => {
                    return (
                      <Select
                        name={`optionlabel#${languageName}`}
                        placeholder={t("Please Select Option Label")}
                        options={optionLabels}
                        onChange={(e) =>
                          handleOptionLabelChange(languageId, e, index)
                        }
                        value={
                          QuestionData[languageId] &&
                          QuestionData[languageId].optionLabels
                            ? QuestionData[languageId].optionLabels[index]
                            : null
                        }
                        styles={{
                          container: (base) => ({
                            ...base,
                            height: "35px",
                            marginTop: "4px",
                          }),
                        }}
                      />
                    );
                  })}
                </Form.Group>
              )}
            </Col>
          </Row>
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
                  styles={colorStyles}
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

  const handleOptionLabelChange = (p_id, p_val, p_index) => {
    let oData = { ...QuestionData };
    languageList.forEach(({ languageId }) => {
      if (!oData[languageId]) {
        oData[languageId] = {};
      }
      if (!oData[languageId]["optionLabels"]) {
        oData[languageId]["optionLabels"] = [];
      }
      oData[languageId]["optionLabels"][p_index] = p_val;
    });
    setQuestionData(oData);
    checkIsValid(oData);
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
        <ModalHeader toggle={toggleModal}>
          {currentQuestion ? t("Edit Question") : t("Add Question")}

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
                    onChange={({ target }) => {
                      setisMandatory(target.checked);
                      checkIsValid(target.checked);
                    }}
                  />
                  <Form.Check.Label>{t("Mandatory")}</Form.Check.Label>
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
              onClick={(e) => editQuestion(QuestionData, isMandatory)}
              disabled={!isValid}
            >
              {t("Save")}
            </Button>
          ) : (
            <Button
              variant="primary"
              onClick={(e) => addQuestion(QuestionData, isMandatory)}
              disabled={!isValid}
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
  };
};
export default connect(mapStateToProps, null)(AddQuestionModal);
