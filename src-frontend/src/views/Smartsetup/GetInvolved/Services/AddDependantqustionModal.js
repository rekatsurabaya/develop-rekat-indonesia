import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { Card, Button, Row, Col, InputGroup, Form } from "react-bootstrap";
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
  Label,
  Input,
} from "reactstrap";
import Select from "react-select";
import { capitalizeFirstLetter } from "../../../../helper";
import { aQuestionType } from "../../../../data/config";
import Options from "../Surveys/options/Options";
import InputComponent from "../../../../components/Custom/InputComponent";
import * as URL from "../../../../services/urls";
import API from "../../../../services";
import { Cascader } from "antd";
import swal from "sweetalert";
import Collapse from "react-bootstrap/Collapse";
import CloudinaryService from "../../../../services/cloudinary";
import Loader from "../../../../components/loaders/loader";

var _ = require("underscore");

const AddDependantqustionModal = ({
  UUID,
  languageId,
  languageList,
  isOpen,
  toggleModal,
  addQuestion,
  currentParent,
  editQuestion,
  currentQuestion,
  optionLabels,
  questionId,
}) => {
  const [t] = useTranslation();
  const [activeTab, setactiveTab] = useState(1);
  const [isMandatory, setisMandatory] = useState(true);
  const [QuestionData, setQuestionData] = useState({});
  const [depOptions, setdepOptions] = useState([]);
  const [parentQuestion, setparentQuestion] = useState({});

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
  const [questionImage, setQuestionImage] = useState("");
  const [open, setOpen] = useState(false);
  const [imgZoomIn, setImgZoomIn] = useState(false);
  const [loading, setLoading] = useState(false);
  const [image, setImage] = useState("");
  const [cloudData, setCloudData] = useState({
    cloudName: "",
    cloudPreset: "",
  });

  useEffect(() => {
    if (currentParent) {
      let oParent = {};
      currentParent.forEach(
        ({ languageId, question, type, title, optionMap, isMandatory }) => {
          let aOptions = [];
          for (let i in optionMap) {
            aOptions.push({ label: optionMap[i], value: i });
          }
          oParent[languageId] = {
            options: aOptions,
          };
        }
      );
      setparentQuestion(oParent);
    }
  }, [currentParent]);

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
          selectedOption,
          optionLabelMap,
          id,
          questionId,
          commonIdentifier,
        }) => {
          let aOptions = [],
            aOptionLabelMap = [],
            oParent = currentParent.filter(
              (e) => e.languageId === languageId
            )[0],
            aDepndant = [];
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
                questionId: id,
                parentQuestionId: questionId,
              });
            else {
              oOptionListData[languageId] = [];
              oOptionListData[languageId].push({
                value: o,
                label: optionMap[o],
                questionId: id,
                parentQuestionId: questionId,
              });
            }
          }
          setOptionListData(oOptionListData);
          if (typeof selectedOption === "string" && selectedOption) {
            aDepndant = [
              {
                value: selectedOption,
                label:
                  oParent && oParent.optionMap[selectedOption]
                    ? oParent.optionMap[selectedOption]
                    : selectedOption,
              },
            ];
          }
          if (Array.isArray(selectedOption)) {
            aDepndant = selectedOption.map((e) => {
              return {
                value: e,
                label:
                  oParent && oParent.optionMap[e] ? oParent.optionMap[e] : e,
              };
            });
          }
          oSurvey[languageId] = {
            title,
            name: question,
            type: { value: type, label: capitalizeFirstLetter(type) },
            nominals: aOptions,
            /* dependant:selectedOption ? 
                    { value:selectedOption ,  label: oParent && oParent.optionMap[selectedOption] ? oParent.optionMap[selectedOption] :selectedOption }
                    : 
                    '' */
            dependant: aDepndant,
            optionLabels: aOptionLabelMap,
            commonIdentifier,
          };
          bMandatory = isMandatory;
        }
      );
      setisMandatory(bMandatory);
      setQuestionData(oSurvey);
    }
  }, [currentQuestion]);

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

  // old function

  // const handleInputChange = (p_val, p_name, p_id) => {
  //   let oData = { ...QuestionData };
  //   if(p_name =="imageTags"){
  //     setLoading(true);
  //     let oRequest = {
  //       communityid: UUID,
  //     },
  //     oFile = p_val.target.files[0];
  //     setLoading(true);
  //   API.post(URL.getDashboardConfigurationByCommunityId, oRequest).then(({ data }) => {
  //       let oCommData = data.data;
  //       if (oFile) {
  //           let cloundName = oCommData.cloudinaryCloudName,
  //               cloundPreset = oCommData.cloudinaryPreset;

  //           const dataForm = new FormData();
  //           dataForm.append("upload_preset", cloundPreset);
  //           dataForm.append("file", oFile);
  //           CloudinaryService.post(`/${cloundName}/upload`, dataForm)
  //               .then(({ data }) => {
  //                 setLoading(false);
  //                   setQuestionImage(data.secure_url);
  //                   // handleInputChange(data.secure_url, p_name, p_id);
  //                   let imageTags = [];
  //                   imageTags.push(data.secure_url);
  //                   languageList.forEach(({ languageName, languageId }) => {
  //                     oData[languageId][p_name] = imageTags;
  //                   });
  //                 })
  //                 .catch((error) => {
  //                   setLoading(false);
  //                 });
  //               } else {
  //                 setLoading(false);
  //               }
  //             })
  //             .catch((error) => {
  //               setLoading(false);
  //             });
  //             // checkIsValid(oData);
  //             setQuestionData(oData);
  //           }
  //           else{
  //             if (!oData[p_id]) {
  //               oData[p_id] = {};
  //             }
  //             oData[p_id][p_name] = p_val;
  //           }
  //           // checkIsValid(oData);
  //           setQuestionData(oData);
  // };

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

      //checkIsValid(oData);
      setQuestionData(oData);
    } else {
      if (!oData[p_id]) {
        oData[p_id] = {};
      }
      oData[p_id][p_name] = p_val;
    }

    //checkIsValid(oData);
    setQuestionData(oData);
  };

  const handleDependantOptionChange = (p_val, p_name, p_id) => {
    let oData = { ...QuestionData },
      aOptionsVal = p_val.map(({ value }) => value);
    languageList.forEach(({ languageId }) => {
      let { options } = parentQuestion[languageId]
        ? parentQuestion[languageId]
        : {};
      if (!oData[languageId]) {
        oData[languageId] = {};
      }
      if (options && Array.isArray(options)) {
        oData[languageId][p_name] = options.filter(
          ({ value }) => aOptionsVal.indexOf(value) > -1
        );
      }
    });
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
    setQuestionData(oData);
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
  /* const handleOptionsChange = (p_data,{lang}) =>{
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

  const colorStyles = {
    option: (styles, { data, isDisabled, isFocused, isSelected }) =>
      data.mapped ? { ...styles, backgroundColor: "#f3d491" } : { ...styles },
  };

  const computeTabPane = () => {
    return languageList.map(({ languageName, languageId, locale }) => {
      return (
        <TabPane tabId={languageId} key={`tabpane-${languageId}`}>
          <Loader isLoading={loading} />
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
            <Form.Label>{t("Dependant")}</Form.Label>
            <Select
              name={`dependant#${languageName}`}
              placeholder={t("Please Dependant Option")}
              isMulti={true}
              options={
                parentQuestion[languageId]
                  ? parentQuestion[languageId].options
                  : []
              }
              onChange={(e) =>
                handleDependantOptionChange(e, "dependant", languageId)
              }
              value={
                QuestionData[languageId]
                  ? QuestionData[languageId].dependant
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
  };

  const handleIndicatorSelect = (selectedIndicator) => {
    let oindicatorQuestionMappingList = indicatorQuestionMappingList;
    let oSelectedIndicator = [];
    optionListData[languageId].map((opt) => {
      let filterIndicatorOnSelectedId = oindicatorQuestionMappingList.filter(
        (indicatorList) => indicatorList.indicatorId === selectedIndicator.value
      );
      let idx =
        filterIndicatorOnSelectedId.length > 0
          ? _.findIndex(filterIndicatorOnSelectedId[0]?.indicatorQuestionList, {
              questionId: opt.questionId,
              languageId: languageId,
              parentQuestionId: opt.parentQuestionId,
            })
          : -1;
      if (idx !== -1) {
        if (
          filterIndicatorOnSelectedId[0]?.indicatorQuestionList[
            idx
          ]?.selectedOptions.includes(opt.value)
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
              questionId: question.id,
              languageId: question.languageId,
            })
          : -1;
      if (idx == -1) {
        if (selectedOption && selectedOption.length > 0) {
          oindicatorAddQuestionInMappingList.indicatorQuestionList = [
            ...oindicatorAddQuestionInMappingList.indicatorQuestionList,
            {
              questionId: question.id,
              parentQuestionId: question.questionId,
              subQuestionId: question.subQuestionId
                ? question.subQuestionId
                : 0,
              selectedOptions: selectedOption.flat(),
              languageId: question.languageId,
            },
          ];
        }
      } else {
        filterIndicatorOnSelectedId[0].indicatorQuestionList[
          idx
        ].selectedOptions = selectedOption.flat();
      }
    });
    idx != -1
      ? (oindicatorQuestionMappingRequest.indicatorQuestionMapping =
          selectedOption.length > 0
            ? oindicatorQuestionMappingList
            : oindicatorQuestionMappingList.filter(
                (indicatorList) =>
                  indicatorList.indicatorId != selectedIndicator.value
              ))
      : (oindicatorQuestionMappingRequest.indicatorQuestionMapping =
          selectedOption.length > 0
            ? [
                ...oindicatorQuestionMappingList,
                oindicatorAddQuestionInMappingList,
              ]
            : oindicatorQuestionMappingList);
    API.post(
      URL.addUpdateIndicatorQuestionMapping,
      oindicatorQuestionMappingRequest
    ).then(({ data }) => {
      if (data.status == 200) {
        // setselectedOption([])
        let oRequest = { communityId: UUID };
        API.post(URL.getIndicatorQuestionMapping, oRequest).then(({ data }) => {
          setIndicatorQuestionMappingRequest(
            data.data.indicatorQuestionLinking
          );
          setIndicatorQuestionMappingList(
            data.data.indicatorQuestionLinking.indicatorQuestionMapping
          );
        });
        swal(t("Mapping Updated"), {
          icon: "success",
        });
      }
    });
  };
  return (
    <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
      <ModalHeader toggle={toggleModal}>{t("Add Question")}</ModalHeader>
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
          >
            {t("Save")}
          </Button>
        ) : (
          <Button
            variant="primary"
            onClick={(e) => addQuestion(QuestionData, isMandatory)}
          >
            {t("Add")}
          </Button>
        )}
      </ModalFooter>
    </Modal>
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
export default connect(mapStateToProps, null)(AddDependantqustionModal);
