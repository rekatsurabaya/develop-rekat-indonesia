import React, { useEffect, useState } from 'react';
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { Card, Button, Row, Col, Form } from "react-bootstrap";
import {
    Modal,
    ModalHeader,
    ModalBody,
    CustomInput
} from "reactstrap";
import Select from "react-select";
import * as URL from '../../../../services/urls';
import API from '../../../../services';
import Loader from "../../../../components/loaders/loader";
import { showAlert, successAlert } from "../../../../components/core/errorhandling";
import InputComponent from '../../../../components/Custom/InputComponent';
import Tabs from 'react-bootstrap/Tabs';
import Tab from 'react-bootstrap/Tab';

const AdditionalConfModal = ({ UUID, languageId, isOpen, toggleModal }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [audioCapture, setAudioCapture] = useState(false);
    const [cameraCapture, setCameraCapture] = useState(false);
    const [imageCapture, setImageCapture] = useState(false);
    const [videoCapture, setVideoCapture] = useState(false);
    const [surveyOptions, setsurveyOptions] = useState([]);
    const [surveys, setsurveys] = useState([]);

    useEffect(() => {
        let oRequest = {
            communityId: UUID,
            languageId: languageId
        },
            oSurveysRequest = API.post(URL.getSurveyByCommunityId, oRequest);
        Promise.all([oSurveysRequest]).then(([oSurvey]) => {
            let aSurvey = oSurvey.data.data ? oSurvey.data.data : [];
            setsurveyOptions(aSurvey.map(e => {
                return {
                    value: e.id,
                    label: e.name
                }
            }));
            setLoading(false);
        }).catch(e => {
            showAlert();
            setLoading(false);
        })
    }, [UUID]);

    const handleSubmit = () => {
        setLoading(true);
        let oRequest = {
            communityId: UUID,
            surveyIds: surveys.map(({ value }) => value),
            isAudioCapture: audioCapture,
            isCameraCapture: cameraCapture,
            isImageCapture: imageCapture,
            isVideoCapture: videoCapture
        }

        API.post(URL.setConfiguarationForSurvey, oRequest).then(() => {
            successAlert(t('Additional Configurations Saved'), () => {
                toggleModal();
            });
            setLoading(false);
        }).catch(e => {
            showAlert();
            setLoading(false);
        });
    }

    return (
        <>
            <Loader isLoading={loading} />
            <Modal isOpen={isOpen} toggle={toggleModal} size="xl">
                <ModalHeader toggle={toggleModal}>
                    {t('Additional Configuration')}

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
                            <Tabs defaultActiveKey="surveys_config" id="uncontrolled-tab-example" className="getInvolveTabs">
                                <Tab eventKey="surveys_config" title="Surveys Configuration">
                                    <Row className="text-white">
                                        <Col sm="6">
                                            <Form.Group>
                                                <Form.Label>
                                                    {t('Surveys')}
                                                </Form.Label>
                                                <Select
                                                    isMulti={true}
                                                    name="surveys"
                                                    value={surveys}
                                                    placeholder={t('Select surveys')}
                                                    onChange={e => setsurveys(e)}
                                                    options={surveyOptions}
                                                />
                                            </Form.Group>
                                        </Col>
                                    </Row>
                                    <Row className="text-white">
                                        <Col>
                                            <Form.Group>
                                                <Form.Label className="pr-4">
                                                    {t('Enable Image Capture')}
                                                </Form.Label>
                                                <CustomInput
                                                    type="switch"
                                                    id='customeSwitchImage'
                                                    name='toggle'
                                                    checked={imageCapture}
                                                    onChange={() => setImageCapture(prev => !prev)}
                                                />
                                            </Form.Group>
                                        </Col>
                                    </Row>
                                    <Row>
                                        <Col>
                                            <Form.Group>
                                                <Form.Label className="pr-4">
                                                    {t('Enable Video Capture')}
                                                </Form.Label>
                                                <CustomInput
                                                    type="switch"
                                                    id='customeSwitchVideo'
                                                    name='toggle'
                                                    checked={videoCapture}
                                                    onChange={() => setVideoCapture(prev => !prev)}
                                                />
                                            </Form.Group>
                                        </Col>
                                    </Row>
                                    <Row>
                                        <Col>
                                            <Form.Group>
                                                <Form.Label className="pr-4">
                                                    {t('Enable Audio Capture')}
                                                </Form.Label>
                                                <CustomInput
                                                    type="switch"
                                                    id='customeSwitchAudio'
                                                    name='toggle'
                                                    checked={audioCapture}
                                                    onChange={() => setAudioCapture(prev => !prev)}
                                                />
                                            </Form.Group>
                                        </Col>
                                    </Row>
                                    <Row>
                                        <Col>
                                            <Form.Group>
                                                <Form.Label className="pr-4">
                                                    {t('Enable Camera Capture')}
                                                </Form.Label>
                                                <CustomInput
                                                    type="switch"
                                                    id='customeSwitchCamera'
                                                    name='toggle'
                                                    checked={cameraCapture}
                                                    onChange={() => setCameraCapture(prev => !prev)}
                                                />
                                            </Form.Group>
                                        </Col>
                                    </Row>
                                    <hr />
                                    <Row>
                                        <Col>
                                            <div className="d-flex justify-content-end">
                                                <Button variant="primary" onClick={handleSubmit}>{t('Save')}</Button>
                                            </div>
                                        </Col>
                                    </Row>
                                </Tab>
                            </Tabs>
                        </Card.Body>
                    </Card>
                </ModalBody>
                {/* <ModalFooter>
                    
                </ModalFooter> */}
            </Modal>
        </>
    )
}

const mapStateToProps = ({ communityData, selectedLang }) => {
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        languageId: selectedLang.languageId
    };
};
export default connect(mapStateToProps, null)(AdditionalConfModal);
