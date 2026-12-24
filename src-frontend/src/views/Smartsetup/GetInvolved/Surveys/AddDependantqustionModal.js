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
import Options from "./options/Options";
import InputComponent from "../../../../components/Custom/InputComponent";
import Collapse from "react-bootstrap/Collapse";
import CloudinaryService from "../../../../services/cloudinary";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import Loader from "../../../../components/loaders/loader";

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
}) => {
  const [t] = useTranslation();
  const [activeTab, setactiveTab] = useState(1);
  const [isMandatory, setisMandatory] = useState(true);
  const [QuestionData, setQuestionData] = useState({});
  const [depOptions, setdepOptions] = useState([]);
  const [parentQuestion, setparentQuestion] = useState({});
  const [questionImage, setQuestionImage] = useState("");
  const [open, setOpen] = useState(false);
  const [imgZoomIn, setImgZoomIn] = useState(false);
  const [loading, setLoading] = useState(false);
  const [image, setImage] = useState("");
  const [terminatedSurvey, setTerminatedSurvey] = useState(false);
  const [cloudData, setCloudData] = useState({
    cloudName: "",
    cloudPreset: "",
  });
  const [terminatedSurveyOptionList, setTerminatedSurveyOptionList] = useState(
    []
  );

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
    const nomialsArray =
      QuestionData[languageId] && QuestionData[languageId].nominals
        ? QuestionData[languageId].nominals
        : [];
    const terminatedOptions = [];
    nomialsArray.forEach((nomial, index) => {
      terminatedOptions.push({
        label: nomial,
        value: `option_${index + 1}`,
      });
    });
    setTerminatedSurveyOptionList(terminatedOptions);
  }, [QuestionData]);

  useEffect(() => {
    if (currentParent) {
      let oParent = {};
      currentParent.forEach(
        ({
          languageId,
          question,
          type,
          title,
          optionMap,
          optionWeightageMap,
          isMandatory,
        }) => {
          let aOptions = [],
            aOptionsWeightage = [];
          for (let i in optionMap) {
            aOptions.push({ label: optionMap[i], value: i });
          }

          for (let o in optionWeightageMap) {
            aOptionsWeightage.push(optionWeightageMap[o]);
          }

          oParent[languageId] = {
            options: aOptions,
            optionWeightAge: aOptionsWeightage,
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

      let oSurvey = {},
        bMandatory = false,
        terminatedFlag = false;
      currentQuestion.forEach(
        ({
          languageId,
          question,
          type,
          title,
          optionMap,
          optionWeightageMap,
          isMandatory,
          selectedOption,
          commonIdentifier,
          terminateQues,
          terminateQuesFlag,
        }) => {
          let aOptions = [],
            aOptionsWeightage = [],
            oParent = currentParent.filter(
              (e) => e.languageId === languageId
            )[0],
            aDepndant = [];
          for (let o in optionMap) {
            aOptions.push(optionMap[o]);
          }

          for (let o in optionWeightageMap) {
            aOptionsWeightage.push(optionWeightageMap[o]);
          }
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
          const optionList = [];
          Object.keys(optionMap).forEach((o) => {
            if (terminateQues?.includes(o)) {
              optionList.push({
                label: optionMap[o],
                value: o,
              });
            }
          });
          oSurvey[languageId] = {
            title,
            name: question,
            type: { value: type, label: capitalizeFirstLetter(type) },
            nominals: aOptions,
            optionWeightAge: aOptionsWeightage,
            // dependant:selectedOption ? { value:selectedOption , label: oParent && oParent.optionMap[selectedOption] ? oParent.optionMap[selectedOption] :selectedOption } : ''
            dependant: aDepndant,
            commonIdentifier,
            teminateQues: optionList,
            terminateQuesFlag,
          };
          bMandatory = isMandatory;
          terminatedFlag = terminateQuesFlag;
        }
      );
      setisMandatory(bMandatory);
      setTerminatedSurvey(terminatedFlag);
      setQuestionData(oSurvey);
    }
  }, [currentQuestion]);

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

  const handleTerminateTypeChange = (p_val, p_name) => {
    let oData = { ...QuestionData };
    languageList.forEach(({ languageName, languageId }) => {
      if (!oData[languageId]) {
        oData[[languageId]] = {};
      }
      oData[[languageId]][p_name] = p_val;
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
        oData[languageId]["optionWeightAge"] = p_data.slice();
      } else if (oData[languageId]["nominals"].length < p_data.length) {
        oData[languageId]["nominals"].push(p_data[p_data.length - 1]);
        oData[languageId]["optionWeightAge"].push(p_data[p_data.length - 1]);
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
          {terminatedSurvey && (
            <Form.Group>
              <Form.Label>{t("Terminate on")}</Form.Label>
              <Select
                name={`type#${languageName}`}
                placeholder={t("Please Select Terminated Survey")}
                options={terminatedSurveyOptionList}
                onChange={(e) => handleTerminateTypeChange(e, "teminateQues")}
                isMulti={true}
                value={
                  QuestionData[languageId]
                    ? QuestionData[languageId].teminateQues
                    : ""
                }
              />
            </Form.Group>
          )}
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
          <Form.Group>
            {showOption(QuestionData[languageId]) && (
              <Options
                name={`nominal#${languageName}`}
                lang={languageId}
                optionWeightage={
                  QuestionData[languageId] &&
                  QuestionData[languageId].optionWeightAge
                    ? QuestionData[languageId].optionWeightAge
                    : []
                }
                value={
                  QuestionData[languageId] && QuestionData[languageId].nominals
                    ? QuestionData[languageId].nominals
                    : []
                }
                onChange={handleOptionsChange}
              />
            )}
          </Form.Group>
        </TabPane>
      );
    });
  };

  const onCheckboxChange = (e) => {
    setTerminatedSurvey(e.target.checked);
  };

  return (
    <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
      <ModalHeader toggle={toggleModal}>
        {t("Add Question")}
        <Button
          variant="primary"
          className="userDetailBtn"
          onClick={() => toggleModal(false)}
        >
          <i className=" fa fa-window-close color-white "></i>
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
            </div>
            <Form.Group className="radio-language-container">
              <Nav tabs>{computeNavLinks()}</Nav>
              <Form.Check
                type="switch"
                id={`terminated-Survey`}
                label={t("Terminated Survey")}
                checked={terminatedSurvey}
                onChange={(e) => onCheckboxChange(e)}
              />
            </Form.Group>
            <TabContent activeTab={activeTab}>{computeTabPane()}</TabContent>
          </Card.Body>
        </Card>
      </ModalBody>
      <ModalFooter>
        {currentQuestion ? (
          <Button
            variant="primary"
            onClick={(e) =>
              editQuestion(QuestionData, isMandatory, terminatedSurvey)
            }
          >
            {t("Save")}
          </Button>
        ) : (
          <Button
            variant="primary"
            onClick={(e) =>
              addQuestion(QuestionData, isMandatory, terminatedSurvey)
            }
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
