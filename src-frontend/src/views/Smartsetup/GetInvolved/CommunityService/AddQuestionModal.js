import React, { useEffect, useState } from 'react';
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
    NavLink
} from "reactstrap";
import Select from "react-select";
import { capitalizeFirstLetter } from '../../../../helper';
import { aQuestionType } from "../../../../data/config";
import Options from './options/Options';
import API from '../../../../services';
import * as URL from '../../../../services/urls';
import Loader from '../../../../components/loaders/loader';
import Optioncomp from '../OptionComp';
import InputComponent from '../../../../components/Custom/InputComponent';

let surveySectionFlag = false;
const AddQuestionModal = ({ UUID, languageId, languageList, isOpen, toggleModal, addQuestion, currentQuestion, editQuestion, currQues, currntSection }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [activeTab, setactiveTab] = useState(1);
    const [isMandatory, setisMandatory] = useState(false);
    const [QuestionData, setQuestionData] = useState({});
    const [questionOption, setquestionOption] = useState(null);
    const [optionMaps, setoptionMaps] = useState(null);
    const [optionMarksMap, setoptionMarksMap] = useState(null);

    useEffect(() => {
        if (currntSection) {
            let oRequest = {
                communityId: UUID,
                surveyId: currntSection.surveyId,
            };
            API.post(URL.getSurveyById, oRequest)
                .then(({ data }) => {
                    let aData = data.data ? data.data : [];
                    if (aData[0].surveyScoreFlag) {
                        surveySectionFlag = aData[0].surveyScoreFlag;
                    }
                })
                .catch((e) => {
                    console.log(e);
                });
        }

        if (currentQuestion) {
            let oRequest = {
                communityId: UUID,
                surveyId: currentQuestion.surveyId,
            };
            API.post(URL.getSurveyById, oRequest)
                .then(({ data }) => {
                    let aData = data.data ? data.data : [];
                    if (aData[0].surveyScoreFlag) {
                        surveySectionFlag = aData[0].surveyScoreFlag;
                    }
                })
                .catch((e) => {
                    console.log(e);
                });

            let oSurvey = {}, bMandatory = false;
            currentQuestion.questions.forEach(({ languageId, question, type, title, optionMap, optionWeightageMap, isMandatory, dependentQuestion, dependentOption }) => {
                let aOptions = [];
                let aOptionsWeightage = [];
                for (let o in optionMap) {
                    aOptions.push(optionMap[o]);
                }
                for (let o in optionWeightageMap) {
                    aOptionsWeightage.push(optionWeightageMap[o]);
                }
                oSurvey[languageId] = {
                    title,
                    name: question,
                    type: { value: type, label: capitalizeFirstLetter(type) },
                    nominals: aOptions,
                    optionWeightAge: aOptionsWeightage,
                    dependantQuestion: dependentQuestion ? dependentQuestion : [],
                    dependantOptions: dependentOption
                }
                bMandatory = isMandatory;
            });
            setisMandatory(bMandatory);
            setQuestionData(oSurvey);
        }
    }, [currentQuestion]);

    useEffect(() => {
        if (currQues || currntSection) {

            let nSectionId = 0, nSurveyId = 0;
            if (currQues) {
                nSectionId = currQues.sectionId;
                nSurveyId = currQues.surveyId;
            } else {
                nSectionId = currntSection.id;
                nSurveyId = currntSection.surveyId;
            }
            let oRequest = {
                communityId: UUID,
                sectionId: nSectionId,
                surveyId: nSurveyId
            }
            API.post(URL.getQuestionsBySurveyAndSectionIdForAllLanguage, oRequest).then(({ data }) => {
                let nQuestionId = 0, oData = data.data && data.data.responseObject ? data.data.responseObject : {},
                    oFinalData = {}, oLangData = {}, oOptionMap = {}, oOptionWeightageMap = {};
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
                    (oFinalData[i] || []).forEach(({ languageId, optionMap, optionWeightageMap, question, title, questionId }) => {
                        oLangData[languageId] = oLangData[languageId] || [];
                        oLangData[languageId].push({ label: question || title, value: questionId });
                        if (!oOptionMap[languageId]) {
                            oOptionMap[languageId] = {};
                            oOptionWeightageMap[languageId] = {};
                        }
                        let aOptions = [];
                        let aOptionMarks = [];
                        for (let k in optionMap) {
                            aOptions.push({ value: k, label: optionMap[k], questionId: questionId })
                        }
                        for (let k in optionWeightageMap) {
                            aOptionMarks.push({ value: k, label: optionWeightageMap[k], questionId: questionId })
                        }
                        oOptionMap[languageId][questionId] = aOptions
                        oOptionWeightageMap[languageId][questionId] = aOptionMarks
                    });
                }

                setquestionOption(oLangData);
                setoptionMaps(oOptionMap);
                setoptionMarksMap(oOptionWeightageMap);

                setLoading(false);
            }).catch(e => {
                setLoading(false);
            })
        }
    }, [currQues, currntSection]);

    const handleInputChange = (p_val, p_name, p_id) => {
        let oData = { ...QuestionData };
        if (!oData[p_id]) {
            oData[p_id] = {}
        }
        oData[p_id][p_name] = p_val;
        setQuestionData(oData);
    }

    const handleSlectTypeChange = (p_val, p_name) => {
        let oData = { ...QuestionData };
        languageList.forEach(({ languageName, languageId }) => {
            if (!oData[languageId]) {
                oData[[languageId]] = {}
            }
            oData[[languageId]][p_name] = p_val;
        })
        setQuestionData(oData);
    }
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
    }
    const handleOptionsChange = (p_data, { lang }, p_event) => {
        let oData = { ...QuestionData };
        languageList.forEach(({ languageName, languageId }) => {
            if (!oData[languageId]) {
                oData[languageId] = {};
            }
            if (lang === languageId || !oData[languageId]['nominals']) {
                oData[languageId]['nominals'] = p_data.slice();
                oData[languageId]['optionWeightAge'] = p_data.slice();
            } else if (oData[languageId]['nominals'].length < p_data.length) {
                oData[languageId]['nominals'].push(p_data[p_data.length - 1]);
                oData[languageId]['optionWeightAge'].push(p_data[p_data.length - 1]);
            }
        })
        setQuestionData(oData);
    }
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
            return (value === 'dropdown' || value === 'radio' || value === 'checkbox')
        }
        return false
    }

    const getCurrentOptions = (p_lang) => {
        if (QuestionData[p_lang] && QuestionData[p_lang].dependantQuestion && optionMaps) {
            let { value } = QuestionData[p_lang].dependantQuestion;
            return optionMaps[p_lang] && optionMaps[p_lang][value] ? optionMaps[p_lang][value] : []
        }
        return [];
    }
    const addQuestionOption = (p_lang, p_index) => {
        let oData = { ...QuestionData };
        if (p_index !== undefined) {
            oData[p_lang].dependantQuestion.splice(p_index, 1);
            oData[p_lang].dependantOptions.splice(p_index, 1);
        } else {
            if (!oData[p_lang]) {
                oData[p_lang] = { dependantQuestion: [], dependantOptions: [] }
            }
            if (!oData[p_lang].dependantQuestion) {
                oData[p_lang].dependantQuestion = [];
            }
            if (!oData[p_lang].dependantOptions) {
                oData[p_lang].dependantOptions = []
            }
            oData[p_lang].dependantQuestion.push(null)
            oData[p_lang].dependantOptions.push([])
        }
        setQuestionData(oData);
    }
    const changeQuestionOption = (p_lang, p_e, p_index) => {
        let oData = { ...QuestionData };
        if (!oData[p_lang]) {
            oData[p_lang] = { dependantQuestion: [] }
        }
        oData[p_lang].dependantQuestion[p_index] = p_e;
        setQuestionData(oData);
    }
    const changeOptionset = (p_lang, p_val, p_index) => {
        let oData = { ...QuestionData };
        if (!oData[p_lang]) {
            oData[p_lang] = { dependantOptions: [] }
        }
        oData[p_lang].dependantOptions[p_index] = p_val
        setQuestionData(oData);
    }
    const computeTabPane = () => {
        return languageList.map(({ languageName, languageId, locale }) => {
            return (
                <TabPane tabId={languageId} key={`tabpane-${languageId}`}>
                    <Optioncomp
                        langId={languageId}
                        questionOptions={questionOption && questionOption[languageId] ? questionOption[languageId] : []}
                        options={optionMaps && optionMaps[languageId] ? optionMaps[languageId] : null}
                        optionsMarks={optionMarksMap && optionMarksMap[languageId] ? optionMarksMap[languageId] : null}
                        selectedQuestions={QuestionData[languageId] && QuestionData[languageId].dependantQuestion ? QuestionData[languageId].dependantQuestion : []}
                        selectedOptions={QuestionData[languageId] ? QuestionData[languageId].dependantOptions : []}
                        onAddQuestion={addQuestionOption}
                        onChangeQuestion={changeQuestionOption}
                        onChangeOptionset={changeOptionset}
                    />
                    <Form.Group>
                        <Form.Label>
                            {t('Question Title')}
                        </Form.Label>
                        <InputComponent
                            onChange={({ target }) => handleInputChange(target.value, 'title', languageId)}
                            value={QuestionData[languageId] ? QuestionData[languageId].title : ''}
                        />
                    </Form.Group>
                    <Form.Group>
                        <Form.Label>
                            {t('Question Name * (Required)')}
                        </Form.Label>
                        <InputComponent
                            onChange={({ target }) => handleInputChange(target.value, 'name', languageId)}
                            value={QuestionData[languageId] ? QuestionData[languageId].name : ''}
                        />
                    </Form.Group>
                    <Form.Group>
                        <Form.Label>
                            {t('Question Type * (Required)')}
                        </Form.Label>
                        <Select
                            name={`type#${languageName}`}
                            placeholder={t("Please Select Type")}
                            options={aQuestionType}
                            onChange={(e) => handleSlectTypeChange(e, 'type')}
                            value={QuestionData[languageId] ? QuestionData[languageId].type : ''}
                        />
                    </Form.Group>
                    <Form.Group>
                        {
                            showOption(QuestionData[languageId]) &&
                            <Options
                                flag={surveySectionFlag}
                                name={`nominal#${languageName}`} lang={languageId} optionWeightage={QuestionData[languageId] && QuestionData[languageId].optionWeightAge ? QuestionData[languageId].optionWeightAge : []}
                                value={QuestionData[languageId] && QuestionData[languageId].nominals ? QuestionData[languageId].nominals : []}
                                onChange={handleOptionsChange}
                            />
                        }
                    </Form.Group>
                </TabPane>
            );
        });
    }

    return (
        <>
            <Loader isLoading={loading} />
            <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
                <ModalHeader toggle={toggleModal}>
                    {t('Add Question')}
                </ModalHeader>
                <ModalBody>
                    <Card className="border-0 text-black">
                        <Card.Body>
                            <div className="my-2">
                                <Form.Check
                                    disabled
                                    type="checkbox"
                                    id='mandatory_question_checkbox'
                                >
                                    <Form.Check.Input type="checkbox" checked={isMandatory} onChange={({ target }) => setisMandatory(target.checked)} />
                                    <Form.Check.Label>{t('Mandatory')}</Form.Check.Label>
                                </Form.Check>
                            </div>
                            <Nav tabs>
                                {computeNavLinks()}
                            </Nav>
                            <TabContent activeTab={activeTab}>{computeTabPane()}</TabContent>
                        </Card.Body>
                    </Card>
                </ModalBody>
                <ModalFooter>
                    {
                        currentQuestion ?
                            <Button variant="primary" onClick={e => editQuestion(QuestionData, isMandatory)}>{t('Save')}</Button>
                            :
                            <Button variant="primary" onClick={e => addQuestion(QuestionData, isMandatory)}>{t('Add')}</Button>
                    }
                </ModalFooter>
            </Modal>
        </>
    )
}

const mapStateToProps = ({ communityData, selectedLang }) => {
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        languageList: communityData.communityLanguageLinking ? communityData.communityLanguageLinking : [],
        languageId: selectedLang.languageId
    };
};
export default connect(mapStateToProps, null)(AddQuestionModal);
