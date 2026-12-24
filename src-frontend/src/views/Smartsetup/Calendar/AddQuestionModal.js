import React, { useEffect, useState } from 'react';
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
    NavLink
} from "reactstrap";
import { Card, Button, Row, Col, InputGroup, Form } from "react-bootstrap";
import Select from "react-select";
import { aQuestionTypeforspeficic } from "../../../data/config";
import Options from './options/Options';
import InputComponent from '../../../components/Custom/InputComponent';
const AddQuestionModal = ({ isOpen, toggleModal, languageList, addQuestion, currentQuestion, editQuestion }) => {
    const [t] = useTranslation();
    const [activeTab, setactiveTab] = useState(1);
    const [QuestionData, setQuestionData] = useState({});
    const [isMandatory, setisMandatory] = useState(false);
    const [isValidation, setisValidation] = useState(false);


    useEffect(() => {
        if (currentQuestion) {
            let oQuestion = {}, bMandatory = false, bIsValidation = false;
            currentQuestion.forEach(({ languageId, questionName, questionId, type, title, id, optionMap, colorMap, isMandatory, isValidation }) => {
                // console.log(colorMap)
                // console.log(id)
                let aOptions = [];
                let aColor = [];
                for (let o in optionMap) {
                    aOptions.push(optionMap[o]);
                    aColor.push('');
                }
                for (let o in colorMap) {
                    // aColor.push(colorMap[o]);
                    aColor[o * 1 - 1] = colorMap[o];
                }
                oQuestion[languageId] = {
                    title,
                    name: questionName,
                    id: id,
                    questionId: questionId,
                    type: { value: type, label: type },
                    nominals: aOptions,
                    colors: aColor
                }
                bMandatory = isMandatory;
                bIsValidation = isValidation;
            });
            setisMandatory(bMandatory);
            setisValidation(bIsValidation);
            //console.log(oQuestion)
            setQuestionData(oQuestion);
        }
    }, [currentQuestion])

    console.log(QuestionData)

    const handleInputChange = (p_val, p_name, p_id) => {
        console.log(p_val, p_name, p_id)
        console.log(QuestionData)
        let oData = { ...QuestionData };
        if (!oData[p_id]) {
            oData[p_id] = {}
        }
        oData[p_id][p_name] = p_val;
        // console.log(oData)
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
        // console.log(oData)
        setQuestionData(oData);
    }

    const showOption = (p_data) => {
        if (p_data && p_data.type) {
            let { value } = p_data.type;
            return (value === 'radio')
        }
        return false
    }

    const handleOptionsChange = (p_data, { lang }, colors) => {
        //  console.log(lang)
        let oData = { ...QuestionData };
        if (!oData[lang]) {
            oData[lang] = {};
        }
        oData[lang]['nominals'] = p_data;
        oData[lang]['colors'] = colors;
        // console.log(oData)
        setQuestionData(oData);
    }

    const computeNavLinks = () => {
        return languageList.map(({ languageName, languageId }) => {
            // console.log(languageId)
            // if(languageId == 1){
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
            // }

        });
    }
    const computeTabPane = () => {
        return languageList.map(({ languageName, languageId, locale }) => {
            return (
                <TabPane tabId={languageId} key={`tabpane-${languageId}`}>
                    <Form.Group>
                        <Form.Label>
                            {t('Question Title * (Required)')}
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
                            // isDisabled={!!currentQuestion}
                            options={aQuestionTypeforspeficic}
                            onChange={(e) => handleSlectTypeChange(e, 'type')}
                            value={QuestionData[languageId] ? QuestionData[languageId].type : "Radio"}
                        //value={{value:"Radio",label:"Radio"}}
                        />
                    </Form.Group>
                    <Form.Group>
                        {
                            showOption(QuestionData[languageId]) &&
                            <Options
                                flag={false}
                                name={`nominal#${languageName}`} lang={languageId}
                                value={QuestionData[languageId] && QuestionData[languageId].nominals ? QuestionData[languageId].nominals : []}
                                colors={QuestionData[languageId] && QuestionData[languageId].colors ? QuestionData[languageId].colors : []}
                                onChange={handleOptionsChange}

                            />
                        }
                    </Form.Group>
                </TabPane>
            );
        });
    }
    const checkValidation = () => {
        let bFlag = false;
        for (let i in QuestionData) {
            let { name, title } = QuestionData[i];
            bFlag = (name && title);
            if (!bFlag) {
                return !bFlag;
            }
        }
        return !bFlag
    }
    return (
        <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
            <ModalHeader toggle={toggleModal}>
                {t('Add Question')}
            </ModalHeader>
            <ModalBody>
                <Card className="border-0 text-black">
                    <Card.Body>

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
                        <Button variant="primary" disabled={checkValidation()} onClick={e => editQuestion(QuestionData, isMandatory, isValidation)}>{t('Save')}</Button>
                        :
                        <Button variant="primary" disabled={checkValidation()} onClick={e => addQuestion(QuestionData, isMandatory, isValidation)}>{t('Add')}</Button>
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
export default connect(mapStateToProps, null)(AddQuestionModal);
