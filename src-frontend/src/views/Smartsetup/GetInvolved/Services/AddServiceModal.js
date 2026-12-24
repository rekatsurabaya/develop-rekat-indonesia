import React, { useEffect, useState } from 'react';
import { connect } from "react-redux";
import { Trans, useTranslation } from "react-i18next";
import { Card, Button, Row, Col, InputGroup, Form } from "react-bootstrap";
import { FormGroup, Label, Input } from 'reactstrap';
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
    CustomInput
} from "reactstrap";
import API from '../../../../services';
import * as URL from '../../../../services/urls';
import CloudinaryService from '../../../../services/cloudinary';
import Loader from "../../../../components/loaders/loader";
import InputComponent from '../../../../components/Custom/InputComponent';

const AddServiceModal = ({ UUID, langId, languageList, isOpen, toggleModal, addService, currentService, editService, aiSpecificEnabled }) => {
    const [t] = useTranslation();
    const [activeTab, setactiveTab] = useState(1);
    const [ServiceData, setServiceData] = useState({});
    const [loading, setLoading] = useState(false);
    const [serviceDataTransfer, setServiceDataTransfer] = useState(false);
    const [isAIspecificEnable, setisAIspecificEnable] = useState(false);

    useEffect(() => {
        if (currentService) {
            let oSurvey = {}
            currentService.forEach(({ langugageId, name, description, iconUrl, isTransferEnabled, serviceInfo }) => {
                oSurvey[langugageId] = { name, description, iconUrl, isTransferEnabled, serviceInfo }
                setServiceDataTransfer(isTransferEnabled)
            });
            setServiceData(oSurvey);
            setisAIspecificEnable(aiSpecificEnabled)
        }
    }, [currentService, aiSpecificEnabled])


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
                    CloudinaryService.post(`/${cloundName}/upload`, dataForm).then(({ data }) => {
                        handleInputChange(data.secure_url, 'iconUrl', p_language);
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
        
        let oData = { ...ServiceData };
        if (!oData[p_id]) {
            oData[p_id] = {}
        }
        if (p_name === 'iconUrl') {
            languageList.forEach(({ languageId }) => {
                if (!oData[languageId]) {
                    oData[languageId] = {}
                }
                oData[languageId][p_name] = p_val
            })
        } else {
            oData[p_id][p_name] = p_val;
        }
        setServiceData(oData);
    }

    const setServiceDataVal = () => {
        setServiceDataTransfer(!serviceDataTransfer)
        handleInputChange(!serviceDataTransfer, 'isTransferEnabled', langId)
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
                            value={ServiceData[languageId] ? ServiceData[languageId].name : ''}
                        />
                    </Form.Group>
                    <Form.Group >
                        <Form.Label>
                            {t('Description')}
                        </Form.Label>
                        <InputComponent
                            onChange={({ target }) => handleInputChange(target.value, 'description', languageId)}
                            value={ServiceData[languageId] ? ServiceData[languageId].description : ''}
                        />
                    </Form.Group>
                    {UUID === "823be5671217d3f9de8f02d94d0a3886" &&
                        <Form.Group >
                            <Form.Label>
                                {t('Service Information')}
                            </Form.Label>
                            <InputComponent
                                onChange={({ target }) => handleInputChange(target.value, 'serviceInfo', languageId)}
                                value={ServiceData[languageId] ? ServiceData[languageId].serviceInfo : ''}
                            />
                        </Form.Group>
                    }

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
                                src={ServiceData[languageId] ? ServiceData[languageId].iconUrl : ''}
                                className="img-responsive noImage"
                                onError={(e) => {
                                    e.target.src = require("../../../../assets/images/no-image.png");
                                }}
                            />

                        </Col>
                    </Row>
                    <Row>
                        <Col lg="9">
                            <Form.Group >
                                <Form.Label>
                                    {t("Transfer Bot Data")}
                                    <p>(We can capture all the bot responses into there respective services)</p>
                                </Form.Label>
                                <CustomInput
                                    type="switch"
                                    id='customeSwitch'
                                    name='toggle'
                                    checked={serviceDataTransfer}
                                    onChange={() => setServiceDataVal()}
                                />
                            </Form.Group>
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
                    {currentService ? t('Edit Service') : t('Add Service')}

                    <Button
                        variant="primary"
                        onClick={toggleModal}
                    >
                        <i className=" fa fa-window-close "></i>
                    </Button>
                </ModalHeader>
                <ModalBody>
                    <Card className="border-0 text-black">
                        <div className="my-2 ml-4">
                            <Form.Check
                                disabled
                                type="checkbox"
                                id='is_AIspecific_checkbox1'
                            >
                                <Form.Check.Input type="checkbox" checked={isAIspecificEnable} onChange={({ target }) => setisAIspecificEnable(target.checked)} />
                                <Form.Check.Label>{t('AI Specific Enabled')}</Form.Check.Label>
                            </Form.Check>
                        </div>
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
                        currentService ?
                            <Button variant="primary" onClick={e => editService(ServiceData, isAIspecificEnable)}>{t('Save')}</Button>
                            :
                            <Button variant="primary" onClick={e => addService(ServiceData, isAIspecificEnable)}>{t('Add')}</Button>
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
        langId: selectedLang.languageId
    };
};
export default connect(mapStateToProps, null)(AddServiceModal);
