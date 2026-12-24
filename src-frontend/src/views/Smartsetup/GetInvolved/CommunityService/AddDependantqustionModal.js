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
import InputComponent from '../../../../components/Custom/InputComponent';
const AddDependantqustionModal = ({ languageList, isOpen, toggleModal, addQuestion, currentParent, editQuestion, currentQuestion }) => {
    const [t] = useTranslation();
    const [activeTab, setactiveTab] = useState(1);
    const [isMandatory, setisMandatory] = useState(false);
    const [QuestionData, setQuestionData] = useState({});
    const [depOptions, setdepOptions] = useState([])
    const [parentQuestion, setparentQuestion] = useState({});

    useEffect(() => {
        if (currentParent) {
            let oParent = {};
            currentParent.forEach(({ languageId, question, type, title, optionMap, optionWeightageMap, isMandatory }) => {
                let aOptions = [], aOptionsWeightage = [];
                for (let i in optionMap) {
                    aOptions.push({ label: optionMap[i], value: i });
                }

                for (let o in optionWeightageMap) {
                    aOptionsWeightage.push(optionWeightageMap[o]);
                }

                oParent[languageId] = {
                    options: aOptions,
                    optionWeightAge: aOptionsWeightage,
                }
            });
            setparentQuestion(oParent);
        }
    }, [currentParent])

    useEffect(() => {
        if (currentQuestion) {
            let oSurvey = {}, bMandatory = false;
            currentQuestion.forEach(({ languageId, question, type, title, optionMap, optionWeightageMap, isMandatory, selectedOption }) => {
                let aOptions = [], aOptionsWeightage = [], oParent = currentParent.filter(e => e.languageId === languageId)[0], aDepndant = [];
                for (let o in optionMap) {
                    aOptions.push(optionMap[o]);
                }


                for (let o in optionWeightageMap) {
                    aOptionsWeightage.push(optionWeightageMap[o]);
                }
                if (typeof selectedOption === 'string' && selectedOption) {
                    aDepndant = [{ value: selectedOption, label: oParent && oParent.optionMap[selectedOption] ? oParent.optionMap[selectedOption] : selectedOption }]
                }
                if (Array.isArray(selectedOption)) {
                    aDepndant = selectedOption.map(e => {
                        return { value: e, label: oParent && oParent.optionMap[e] ? oParent.optionMap[e] : e }
                    })
                }
                oSurvey[languageId] = {
                    title,
                    name: question,
                    type: { value: type, label: capitalizeFirstLetter(type) },
                    nominals: aOptions,
                    optionWeightAge: aOptionsWeightage,
                    // dependant:selectedOption ? { value:selectedOption , label: oParent && oParent.optionMap[selectedOption] ? oParent.optionMap[selectedOption] :selectedOption } : ''
                    dependant: aDepndant
                }
                bMandatory = isMandatory;
            });
            setisMandatory(bMandatory);
            setQuestionData(oSurvey);
        }
    }, [currentQuestion])

    const handleInputChange = (p_val, p_name, p_id) => {
        let oData = { ...QuestionData };
        if (!oData[p_id]) {
            oData[p_id] = {}
        }
        oData[p_id][p_name] = p_val;
        setQuestionData(oData);
    }

    const handleDependantOptionChange = (p_val, p_name, p_id) => {
        let oData = { ...QuestionData }, aOptionsVal = p_val.map(({ value }) => value);
        languageList.forEach(({ languageId }) => {
            let { options } = parentQuestion[languageId] ? parentQuestion[languageId] : {};
            if (!oData[languageId]) {
                oData[languageId] = {}
            }
            if (options && Array.isArray(options)) {
                oData[languageId][p_name] = options.filter(({ value }) => aOptionsVal.indexOf(value) > -1);
            }
        })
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
            return (value === 'dropdown' || value === 'radio' || value === 'checkbox')
        }
        return false
    }
    const computeTabPane = () => {
        return languageList.map(({ languageName, languageId, locale }) => {
            return (
                <TabPane tabId={languageId} key={`tabpane-${languageId}`}>
                    <Form.Group>
                        <Form.Label>
                            {t('Dependant')}
                        </Form.Label>
                        <Select
                            name={`dependant#${languageName}`}
                            placeholder={t("Please Dependant Option")}
                            isMulti={true}
                            options={parentQuestion[languageId] ? parentQuestion[languageId].options : []}
                            onChange={(e) => handleDependantOptionChange(e, 'dependant', languageId)}
                            value={QuestionData[languageId] ? QuestionData[languageId].dependant : ''}
                        />
                    </Form.Group>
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
                                flag={false}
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
        <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
            <ModalHeader toggle={toggleModal}>
                {t('Add Question')}

                    <Button 
                        variant="primary" 
                        onClick={toggleModal}
                    >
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
    )
}

const mapStateToProps = ({ communityData }) => {
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        languageList: communityData.communityLanguageLinking ? communityData.communityLanguageLinking : []
    };
};
export default connect(mapStateToProps, null)(AddDependantqustionModal);
