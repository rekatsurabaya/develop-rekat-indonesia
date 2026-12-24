import React, { useEffect, useState } from 'react';
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { Card, Button, Row, Col, Form } from "react-bootstrap";
import {
    Modal,
    ModalHeader,
    ModalBody,
    ModalFooter,
    CustomInput
} from "reactstrap";
import Select from "react-select";
import * as URL from '../../../../services/urls';
import API from '../../../../services';
import Loader from "../../../../components/loaders/loader";
import { showAlert, successAlert } from "../../../../components/core/errorhandling";
import BootstrapSwitchButton from 'bootstrap-switch-button-react'

const EvidenceConfigurationSubmit = ({ UUID, languageId, isOpen, toggleModal }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [supportOptions, setsupportOptions] = useState([]);
    const [categoryOptions, setcategoryOptions] = useState([]);
    const [categories, setcategories] = useState([]);
    const [supports, setsupports] = useState([]);
    const [handleTrue, sethandleTrue] = useState(false);
    const [audioCapture, setAudioCapture] = useState(false);
    const [cameraCapture, setCameraCapture] = useState(false);
    const [imageCapture, setImageCapture] = useState(false);
    const [videoCapture, setVideoCapture] = useState(false);

    useEffect(() => {
        let oServiceListRequest = { communityId: UUID },
            oData = API.post(URL.getCommunityEvidenceCaptureFlags, oServiceListRequest);
        Promise.all([oData]).then(([data]) => {
            let acats = data.data.data ? data.data.data : [];
            if (data.data.status == 200) {
                setImageCapture(acats.isImageCapture);
                setVideoCapture(acats.isVideoCapture);
                setCameraCapture(acats.isCameraCapture);
                setAudioCapture(acats.isAudioCapture)
                setLoading(false);
            } else {
                showAlert();
                setLoading(false);
            }
        }).catch(e => {
            showAlert();
            setLoading(false);
        })
    }, []);

    const handleSubmit = () => {
        console.log(categories, supports)
        setLoading(true);
        let oRequestCat = {
            communityId: UUID,
            isAudioCapture: audioCapture,
            isCameraCapture: cameraCapture,
            isImageCapture: imageCapture,
            isVideoCapture: videoCapture
        }

        let oCatListSave = API.post(URL.setCommunityEvidenceCaptureFlags, oRequestCat);

        Promise.all([oCatListSave]).then(([oCats]) => {
            setLoading(false);
            successAlert(t(''), () => {
                // toggleModal();
            })
        }).catch(e => {
            showAlert();
            setLoading(false);
        })
    }



    return (
        <>
            <Loader isLoading={loading} />
            <Modal size="lg">
                <ModalHeader>
                    {t('Responder Notifications')}
                </ModalHeader>
                <ModalBody>
                    <Card className="border-0 text-black">
                        <Card.Body>

                        </Card.Body>
                    </Card>
                </ModalBody>
                <ModalFooter>
                    <Button variant="primary" onClick={handleSubmit}>{t('Save')}</Button>
                </ModalFooter>
            </Modal>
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
            <Row>
                <Col sm={12}>
                    <div className="d-flex justify-content-end">
                        <Button variant="primary" onClick={handleSubmit}>{t('Save')}</Button>
                    </div>
                </Col>
            </Row>
        </>
    )
}

const mapStateToProps = ({ communityData, selectedLang }) => {
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        languageId: selectedLang.languageId
    };
};
export default connect(mapStateToProps, null)(EvidenceConfigurationSubmit);
