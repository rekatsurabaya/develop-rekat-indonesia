import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
import _ from "lodash";
import { useTranslation } from "react-i18next";
import { Card, Button, Row, Col, Form, Accordion } from "react-bootstrap";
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
import { Tree } from "antd";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import CloudinaryService from "../../../../services/cloudinary";
import Loader from "../../../../components/loaders/loader";
import InputComponent from "../../../../components/Custom/InputComponent";
import Select from "react-select";

const AddSurveyModal = ({
  UUID,
  languageId,
  languageList,
  isOpen,
  toggleModal,
  addSurvey,
  currentSurvey,
  editSurvey,
  sectionEnabled,
  aiSpecificEnable,
  optionWeightageEnable,
}) => {
  const [t] = useTranslation();
  const [activeTab, setactiveTab] = useState(1);
  const [SurveyData, setSurveyData] = useState({});
  const [loading, setLoading] = useState(false);
  const [isSectionEbabled, setisSectionEbabled] = useState(false);
  const [isAIspecificEnabled, setisAIspecificEnabled] = useState(false);
  const [isWeightageEnabled, setisWeightageEnabledEnabled] = useState(false);
  const [isSurveyRegistor, setIsSurveyRegistor] = useState(false);
  const [selectedSurveyCategory, setSelectedSurveyCategory] = useState(null);
  const [expandedKeys, setExpandedKeys] = useState(["0-0-0", "0-0-1"]);
  const [regquescheckedkeys, setregquescheckedkeys] = useState(["0-0-0"]);
  const [autoExpandParent, setAutoExpandParent] = useState(true);
  const [selectedRegQuesKeys, setselectedRegQuesKeys] = useState([]);
  const [masterDataOfAllLanguage, setMasterDataOfAllLanguage] = useState(null);
  const [regQuesMenu, setregQuesMenu] = useState([]);
  const [aRegOptions, setaRegOptions] = useState([]);
  const [surveyCategoryOptionsList, setSurveyCategoryOptionsList] = useState(
    []
  );
  const [filteredSelectedReqQuesMenuList, setfilteredSelectedReqQuesMenuList] =
    useState([]);

  useEffect(() => {
    if (UUID) {
      setLoading(true);
      let p = [];
      let masterdataofalllanguage = [];
      let oRequest = {
        communityId: UUID,
        languageId: languageId,
      };
      p.push(API.post(URL.getGlobalFiltersForCommunity, oRequest));

      Promise.all([...p]).then((res) => {
        res.map((o) => {
          masterdataofalllanguage.push(o.data.data);
        });
        setMasterDataOfAllLanguage(masterdataofalllanguage);
        setLoading(false);
      });

      let surveyCategoriesRequest = {
        communityId: UUID,
      };
      API.post(URL.getSurveyCategories, surveyCategoriesRequest).then(
        ({ data }) => {
          const activeList = data.data
            .filter((o) => o.isActive)
            .map((o) => ({
              id: o.id,
              label: o.surveyCategory,
              value: o.surveyCategory,
            }));
          setSurveyCategoryOptionsList(activeList);
        }
      );
    }
  }, [UUID]);

  useEffect(() => {
    setfilteredSelectedReqQuesMenuList(aRegOptions);
    let list = computeComponentMenu(aRegOptions);
    setregQuesMenu(list);
    computeActiveRegQuesComponent(aRegOptions);
  }, [aRegOptions]);

  useEffect(() => {
    if (masterDataOfAllLanguage) {
      let masterdataofselectedlang = masterDataOfAllLanguage.find(
        (ol, i) => ol?.languageId == languageId
      );

      let otherLanguages = masterDataOfAllLanguage.filter(
        (ol, i) => ol?.languageId !== languageId
      );
      let { registrationQuestionsFilters } = masterdataofselectedlang
          ? masterdataofselectedlang
          : {},
        aOptions = [],
        aRegQuestions = (registrationQuestionsFilters || []).map((e) => {
          return e.questionList[0];
        });
      computeRegistrationDD(aOptions, aRegQuestions);
      setaRegOptions(aOptions);
      if (currentSurvey) {
        computefilterdata(currentSurvey[0].registrationInfoFilter, aOptions);
      }
    }
  }, [masterDataOfAllLanguage]);

  useEffect(() => {
    if (currentSurvey) {
      let oSurvey = {};
      currentSurvey.forEach(({ languageId, name, description, iconUrl }) => {
        oSurvey[languageId] = { name, description, iconUrl };
      });
      setSurveyData(oSurvey);
      setisSectionEbabled(sectionEnabled);
      setisAIspecificEnabled(aiSpecificEnable);
      setisWeightageEnabledEnabled(optionWeightageEnable);
      setIsSurveyRegistor(currentSurvey[0].specialSurvey);
      setSelectedSurveyCategory([
        {
          id: currentSurvey[0].masterCategory,
          label: currentSurvey[0].categoryName,
          value: currentSurvey[0].categoryName,
        },
      ]);
    }
  }, [currentSurvey, sectionEnabled, aiSpecificEnable, optionWeightageEnable]);

   const computefilterdata = async (registrationInfoFilter, aRegOption) => {
     const recurFunc = (aRegOption) => {
       let updateMenuList = aRegOption.map((e, index) => {
         let { label, value, children, parentid, leveloneparentid } = e;
         let isactivestatus = false;

         if (children && children.length > 0) {
           // Check for parent level
           let found = registrationInfoFilter.find(
             (o) => o.questionId === parentid && o.option === label
           );
           if (found) {
             isactivestatus = true;
           }

           return {
             ...e,
             key: `${label}${value}`,
             title: label,
             isactive: isactivestatus,
             children: recurFunc(children),
           };
         }

         if (parentid !== undefined) {
           // Check for last children
           let cfound = registrationInfoFilter.find(
             (o) =>
               o.questionId === parentid &&
               o.option === label &&
               o.additionalParam.dependentquestionid == leveloneparentid
           );
           if (cfound) {
             isactivestatus = true;
           }
         }

         return {
           ...e,
           key: `${label}${value}`,
           id: value,
           title: label,
           isactive: isactivestatus,
         };
       });
       return updateMenuList;
     };

     let list = await recurFunc(aRegOption);
     setaRegOptions(list);
   };

  const computeActiveRegQuesComponent = (selectedReqQuesMenuList1) => {
    let checkedcomp = [];
    const recurFunc = (selectedReqQuesMenuList1) => {
      selectedReqQuesMenuList1.map((e) => {
        let { label, value, children, isactive } = e;
        if (children && children.length > 0) {
          return recurFunc(children);
        }
        if (isactive) {
          checkedcomp.push(`${label}${value}`);
        }
      });
    };
    recurFunc(selectedReqQuesMenuList1);
    setregquescheckedkeys(checkedcomp);
  };

  const computeRegistrationDD = (p_aOptions, p_aQues) => {
    p_aQues.forEach((e) => {
      let {
          dependentQuestionsList,
          question,
          name,
          questionId,
          id,
          optionMap,
          subQuestionId,
        } = e,
        oOption = {
          label: question,
          value: subQuestionId ? `${questionId}~${subQuestionId}` : questionId,
          type: "q",
          currentId: id,
          leveloneparentid: subQuestionId ? subQuestionId : questionId,
          toplevelquestionid: questionId,
        };
      if (optionMap && Object.keys(optionMap).length) {
        oOption.children = [];
        for (let k in optionMap) {
          oOption.children.push({
            value: subQuestionId
              ? `${questionId}~${subQuestionId}~${optionMap[k]}`
              : `${questionId}~${optionMap[k]}`,
            label: optionMap[k],
            type: "o",
            parentid: questionId,
            optionkey: k,
            currentId: id,
            leveloneparentid: subQuestionId ? subQuestionId : questionId,
            toplevelquestionid: questionId,
          });
        }
      }
      if (dependentQuestionsList && dependentQuestionsList.length > 0) {
        if (!oOption.children) {
          oOption.children = [];
        }
        computeRegistrationDD(oOption.children, dependentQuestionsList);
      }
      p_aOptions.push(oOption);
    });
  };

  const computeComponentMenu = (aServiceOptions) => {
    let updateMenuList = [];
    updateMenuList = aServiceOptions.map((e, index) => {
      let { label, value, children, optionkey, parentname } = e;
      if (children && children.length > 0) {
        return {
          ...e,
          key: `${label}${value}`,
          title: label,
          parent: parentname,
          children: computeComponentMenu(children),
        };
      }

      return {
        ...e,
        key: `${label}${value}`,
        id: value,
        title: label,
        optionkey: optionkey,
        parent: parentname,
      };
    });

    return updateMenuList;
  };

  const computeRegQuesSelection = (regquescheckedkeys, nodeObj) => {
    let tempComp = _.cloneDeep(regQuesMenu);
    let selectedNode = _.concat(regquescheckedkeys, nodeObj.halfCheckedKeys);

    tempComp.forEach(function iter(a) {
      if (selectedNode.includes(a.key)) {
        a.isactive = true;
      } else {
        a.isactive = false;
      }
      Array.isArray(a.children) && a.children.forEach(iter);
    });

    setfilteredSelectedReqQuesMenuList(tempComp);
  };

  const onExpand = (expandedKeys) => {
    setExpandedKeys(expandedKeys);
    setAutoExpandParent(false);
  };

  const onRegQuesCheck = (checkedKeys, nodeObj) => {
    setregquescheckedkeys(checkedKeys);
    computeRegQuesSelection(checkedKeys, nodeObj);
  };

  const onSelectRegQues = (selectedRegQuesKeys, info) => {
    setselectedRegQuesKeys(selectedRegQuesKeys);
  };

  const handleFileChange = ({ target }, p_language) => {
    setLoading(true);
    let oRequest = {
        communityid: UUID,
      },
      oFile = target.files[0];
    API.post(URL.getDashboardConfigurationByCommunityId, oRequest)
      .then(({ data }) => {
        let oCommData = data.data;
        if (oFile) {
          let cloundName = oCommData.cloudinaryCloudName,
            cloundPreset = oCommData.cloudinaryPreset;

          const dataForm = new FormData();
          dataForm.append("upload_preset", cloundPreset);
          dataForm.append("file", oFile);
          CloudinaryService.post(`/${cloundName}/upload`, dataForm)
            .then(({ data }) => {
              handleInputChange(data.secure_url, "iconUrl", p_language);
              setLoading(false);
            })
            .catch((error) => {
              setLoading(false);
            });
        } else {
          setLoading(false);
        }
      })
      .catch((error) => {
        setLoading(false);
      });
  };

  const handleInputChange = (p_val, p_name, p_id) => {
    let oData = { ...SurveyData };
    if (!oData[p_id]) {
      oData[p_id] = {};
    }
    if (p_name === "iconUrl") {
      languageList.forEach(({ languageId }) => {
        if (!oData[languageId]) {
          oData[languageId] = {};
        }
        oData[languageId][p_name] = p_val;
      });
    } else {
      oData[p_id][p_name] = p_val;
    }
    setSurveyData(oData);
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

  const computeTabPane = () => {
    return languageList.map(({ languageName, languageId }) => {
      return (
        <TabPane tabId={languageId} key={`tabpane-${languageId}`}>
          <Form.Group>
            <Form.Label>{t("Name")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "name", languageId)
              }
              value={SurveyData[languageId] ? SurveyData[languageId].name : ""}
            />
          </Form.Group>
          <Form.Group>
            <Form.Label>{t("Description")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "description", languageId)
              }
              value={
                SurveyData[languageId] ? SurveyData[languageId].description : ""
              }
            />
          </Form.Group>
          <Row>
            <Col lg="3">
              <Form.Group>
                <Form.Label>{t("Logo")}</Form.Label>
                <InputComponent
                  type="file"
                  name="logo"
                  className="communityLogo_fileupload form-control-file"
                  accept=".jpg, .jpeg, .png"
                  onChange={(e) => handleFileChange(e, languageId)}
                />
                <Button
                  variant="link"
                  onClick={(e) => handleInputChange("", "iconUrl", languageId)}
                >
                  {t("Clear")}
                </Button>
              </Form.Group>
            </Col>
            <Col lg="3" className="logoThumbnails text-right my-2">
              <img
                alt=""
                src={
                  SurveyData[languageId] ? SurveyData[languageId].iconUrl : ""
                }
                className="img-responsive noImage"
                onError={(e) => {
                  e.target.src = require("../../../../assets/images/no-image.png");
                }}
              />
            </Col>
          </Row>
        </TabPane>
      );
    });
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
        <ModalHeader toggle={toggleModal}>
          {t("Add Survey")}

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
                  id="is_SectionEbabled_checkbox"
                >
                  <Form.Check.Input
                    type="checkbox"
                    checked={isSectionEbabled}
                    onChange={({ target }) =>
                      setisSectionEbabled(target.checked)
                    }
                  />
                  <Form.Check.Label>{t("Section Enabled")}</Form.Check.Label>
                </Form.Check>
              </div>
              <div className="my-2">
                <Form.Check
                  disabled
                  type="checkbox"
                  id="is_AIspecific_checkbox"
                >
                  <Form.Check.Input
                    type="checkbox"
                    checked={isAIspecificEnabled}
                    onChange={({ target }) =>
                      setisAIspecificEnabled(target.checked)
                    }
                  />
                  <Form.Check.Label>
                    {t("AI Specific Enabled")}
                  </Form.Check.Label>
                </Form.Check>
              </div>
              <div className="my-2">
                <Form.Check
                  disabled
                  type="checkbox"
                  id="is_Weightage_Specific_checkbox"
                >
                  <Form.Check.Input
                    type="checkbox"
                    checked={isWeightageEnabled}
                    onChange={({ target }) =>
                      setisWeightageEnabledEnabled(target.checked)
                    }
                  />
                  <Form.Check.Label>
                    {t("Enable Weightage for survey")}
                  </Form.Check.Label>
                </Form.Check>
              </div>

              <div className="my-2">
                <Form.Check
                  disabled
                  type="checkbox"
                  id="is_Survey_Specific_Checkbox"
                >
                  <Form.Check.Input
                    type="checkbox"
                    checked={isSurveyRegistor}
                    onChange={({ target }) =>
                      setIsSurveyRegistor(target.checked)
                    }
                  />
                  <Form.Check.Label>
                    {t("Link Survey With Registration")}
                  </Form.Check.Label>
                </Form.Check>
              </div>

              <Nav tabs>{computeNavLinks()}</Nav>
              <TabContent activeTab={activeTab}>{computeTabPane()}</TabContent>

              <div className="row mt-2">
                <div className="my-2 col-sm-6">
                  <Form.Group>
                    <Form.Label>{t("Survey Category")}</Form.Label>
                    <Select
                      name="Please select Survey Category"
                      placeholder={t("Please select Survey Category")}
                      onChange={(e) => setSelectedSurveyCategory(e)}
                      value={selectedSurveyCategory}
                      options={surveyCategoryOptionsList}
                    />
                  </Form.Group>
                </div>
              </div>
              {isSurveyRegistor && (
                <div className="row registration-section">
                  <div className="col-lg-12">
                    <Accordion>
                      <Card>
                        <Card.Header>
                          <Accordion.Toggle
                            as={Button}
                            variant="link"
                            eventKey="0"
                            className="button-header"
                          >
                            Registration
                          </Accordion.Toggle>
                        </Card.Header>
                        <Accordion.Collapse eventKey="0">
                          <Card.Body>
                            <div className="row">
                              <div className="col-lg-12">
                                <Tree
                                  checkable
                                  onExpand={onExpand}
                                  expandedKeys={expandedKeys}
                                  autoExpandParent={autoExpandParent}
                                  onCheck={(checkedKeys, nodeObj) =>
                                    onRegQuesCheck(checkedKeys, nodeObj)
                                  }
                                  checkedKeys={regquescheckedkeys}
                                  onSelect={(e) => onSelectRegQues(e)}
                                  selectedKeys={selectedRegQuesKeys}
                                  treeData={regQuesMenu}
                                />
                              </div>
                            </div>
                          </Card.Body>
                        </Accordion.Collapse>
                      </Card>
                    </Accordion>
                  </div>
                </div>
              )}
            </Card.Body>
          </Card>
        </ModalBody>
        <ModalFooter>
          {currentSurvey ? (
            <Button
              variant="primary"
              onClick={(e) =>
                editSurvey(
                  SurveyData,
                  isSectionEbabled,
                  isAIspecificEnabled,
                  isWeightageEnabled,
                  isSurveyRegistor,
                  filteredSelectedReqQuesMenuList,
                  selectedSurveyCategory
                )
              }
            >
              {t("Save")}
            </Button>
          ) : (
            <Button
              variant="primary"
              onClick={() =>
                addSurvey(
                  SurveyData,
                  isSectionEbabled,
                  isAIspecificEnabled,
                  isWeightageEnabled,
                  isSurveyRegistor,
                  filteredSelectedReqQuesMenuList,
                  selectedSurveyCategory
                )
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
  };
};
export default connect(mapStateToProps, null)(AddSurveyModal);
