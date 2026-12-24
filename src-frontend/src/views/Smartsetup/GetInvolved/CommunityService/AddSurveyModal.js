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
import API from '../../../../services';
import * as URL from '../../../../services/urls';
import CloudinaryService from '../../../../services/cloudinary';
import Loader from "../../../../components/loaders/loader";
import InputComponent from '../../../../components/Custom/InputComponent';

const AddSurveyModal = ({ UUID, languageList, isOpen, toggleModal, addSurvey, currentSurvey, editSurvey, sectionEnabled, aiSpecificEnable, optionWeightageEnable }) => {
    const [t] = useTranslation();
    const [activeTab, setactiveTab] = useState(1);
    const [SurveyData, setSurveyData] = useState({});
    const [loading, setLoading] = useState(false);
    const [isSectionEbabled, setisSectionEbabled] = useState(false);
    const [isAIspecificEnabled, setisAIspecificEnabled] = useState(false);
    const [isWeightageEnabled, setisWeightageEnabledEnabled] = useState(false);

    useEffect(() => {
        if (currentSurvey) {
            let oSurvey = {}
            currentSurvey.forEach(({ languageId, name, description, iconUrl }) => {
                oSurvey[languageId] = { name, description, iconUrl }
            });
            setSurveyData(oSurvey);
            setisSectionEbabled(sectionEnabled);
            setisAIspecificEnabled(aiSpecificEnable)
            setisWeightageEnabledEnabled(optionWeightageEnable)
        }
    }, [currentSurvey, sectionEnabled, aiSpecificEnable, optionWeightageEnable])


    const handleFileChange = ({ target }, p_language) => {
        setLoading(true);
        let oRequest = {
            communityid: UUID,
        },
            oFile = target.files[0];
        API.post(URL.getDashboardConfigurationByCommunityId, oRequest)
            .then(({ data }) => {
                console.log(data);
                let oCommData = data.data;
                if (oFile) {
                    let cloundName = oCommData.cloudinaryCloudName,
                        cloundPreset = oCommData.cloudinaryPreset;

                    const dataForm = new FormData();
                    dataForm.append("upload_preset", cloundPreset);
                    dataForm.append("file", oFile);
                    CloudinaryService.post(`/${cloundName}/upload`, dataForm).then(({ data }) => {
                        handleInputChange(data.secure_url, 'iconUrl', p_language)
                        setLoading(false);
                    }).catch((error) => {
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
            oData[p_id] = {}
        }
        if (p_name === 'iconUrl') {
            languageList.forEach(({ languageId }) => {
                if (!oData[languageId]) {
                    oData[languageId] = {}
                }
                oData[languageId][p_name] = p_val;
            })
        } else {
            oData[p_id][p_name] = p_val;
        }
        setSurveyData(oData);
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
    const computeTabPane = () => {
        return languageList.map(({ languageName, languageId }) => {
            return (
                <TabPane tabId={languageId} key={`tabpane-${languageId}`}>
                    <Form.Group>
                        <Form.Label>
                            {t('Name')}
                        </Form.Label>
                        <InputComponent
                            onChange={({ target }) => handleInputChange(target.value, 'name', languageId)}
                            value={SurveyData[languageId] ? SurveyData[languageId].name : ''}
                        />
                    </Form.Group>
                    <Form.Group >
                        <Form.Label>
                            {t('Description')}
                        </Form.Label>
                        <InputComponent
                            onChange={({ target }) => handleInputChange(target.value, 'description', languageId)}
                            value={SurveyData[languageId] ? SurveyData[languageId].description : ''}
                        />
                    </Form.Group>
                    <Row>
                        <Col lg="3">
                            <Form.Group >
                                <Form.Label>
                                    {t('Logo')}
                                </Form.Label>
                                <InputComponent
                                    type="file"
                                    name="logo"
                                    className="communityLogo_fileupload form-control-file"
                                    accept=".jpg, .jpeg, .png"
                                    onChange={e => handleFileChange(e, languageId)}
                                />
                                <Button variant="link" onClick={e => handleInputChange('', 'iconUrl', languageId)}>{t('Clear')}</Button>
                            </Form.Group>
                        </Col>
                        <Col lg="3" className="logoThumbnails text-right my-2">
                            <img
                                alt=""
                                src={SurveyData[languageId] ? SurveyData[languageId].iconUrl : ''}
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
    }

    return (
        <>
            <Loader isLoading={loading} />
            <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
                <ModalHeader toggle={toggleModal}>
                    {t('Add Survey')}
                </ModalHeader>
                <ModalBody>
                    <Card className="border-0 text-black">
                        <Card.Body>
                            <div className="my-2">
                                <Form.Check
                                    disabled
                                    type="checkbox"
                                    id='is_SectionEbabled_checkbox'
                                >
                                    <Form.Check.Input type="checkbox" checked={isSectionEbabled} onChange={({ target }) => setisSectionEbabled(target.checked)} />
                                    <Form.Check.Label>{t('Section Enabled')}</Form.Check.Label>
                                </Form.Check>
                            </div>
                            <div className="my-2">
                                <Form.Check
                                    disabled
                                    type="checkbox"
                                    id='is_AIspecific_checkbox'
                                >
                                    <Form.Check.Input type="checkbox" checked={isAIspecificEnabled} onChange={({ target }) => setisAIspecificEnabled(target.checked)} />
                                    <Form.Check.Label>{t('AI Specific Enabled')}</Form.Check.Label>
                                </Form.Check>
                            </div>
                            <div className="my-2">
                                <Form.Check
                                    disabled
                                    type="checkbox"
                                    id='is_AIspecific_checkbox'
                                >
                                    <Form.Check.Input type="checkbox" checked={isWeightageEnabled} onChange={({ target }) => setisWeightageEnabledEnabled(target.checked)} />
                                    <Form.Check.Label>{t('Enable Weightage for survey')}</Form.Check.Label>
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
                        currentSurvey ?
                            <Button variant="primary" onClick={e => editSurvey(SurveyData, isSectionEbabled, isAIspecificEnabled, isWeightageEnabled)}>{t('Save')}</Button>
                            :
                            <Button variant="primary" onClick={e => addSurvey(SurveyData, isSectionEbabled, isAIspecificEnabled, isWeightageEnabled)}>{t('Add')}</Button>
                    }
                </ModalFooter>
            </Modal>
        </>
    )
}

const mapStateToProps = ({ communityData }) => {
    console.log(communityData);
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        languageList: communityData.communityLanguageLinking ? communityData.communityLanguageLinking : []
    };
};
export default connect(mapStateToProps, null)(AddSurveyModal);
