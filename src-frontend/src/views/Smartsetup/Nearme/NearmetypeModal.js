import React, { useState } from 'react'
import { Modal, ModalBody, ModalHeader, ModalFooter } from 'reactstrap';
import { Button, Row, Col, Card } from "react-bootstrap";
import { useTranslation } from 'react-i18next';
import API from "../../../services";
import * as URL from "../../../services/urls";
import CloudinaryService from '../../../services/cloudinary';
import Loader from "../../../components/loaders/loader";
import { showAlert } from '../../../components/core/errorhandling';
import InputComponent from '../../../components/Custom/InputComponent';
const NearmetypeModal = ({ UUID, toggleModal, isOpen, isEdit, onSubmit, currentType }) => {
    console.log(currentType);
    const [t] = useTranslation();
    const [loading, setLoading] = useState(false);
    const [nearmeCode, setnearmeCode] = useState(isEdit ? (currentType.code || currentType.type) : '');
    const [nearmeType, setnearmeType] = useState(isEdit ? currentType.type : '');
    const [nearmeLabel, setnearmeLabel] = useState(isEdit ? currentType.label : '');
    const [icon, setIcon] = useState(isEdit ? currentType.iconUrl : '');


    const handleFileChange = ({ target }) => {
        setLoading(true);
        let oRequest = {
            communityid: UUID,
        },
            oFile = target.files[0];
        API.post(URL.getDashboardConfigurationByCommunityId, oRequest).then(({ data }) => {
            console.log(data);
            let oCommData = data.data;
            if (oFile) {
                let cloundName = oCommData.cloudinaryCloudName,
                    cloundPreset = oCommData.cloudinaryPreset;

                const dataForm = new FormData();
                dataForm.append("upload_preset", cloundPreset);
                dataForm.append("file", oFile);
                CloudinaryService.post(`/${cloundName}/upload`, dataForm)
                    .then(({ data }) => {
                        setIcon(data.secure_url);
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
                showAlert();
            });
    };

    const handleSubmit = () => {
        onSubmit({ nearmeCode, nearmeType, nearmeLabel, icon });
    }
    return (
        <>
            <Loader isLoading={loading} />
            <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
                <ModalHeader toggle={toggleModal}>
                    {t('Nearme Type')}
                    <Button
                        variant="primary"
                        onClick={() => toggleModal(false)}
                    >
                        <i className=" fa fa-window-close "></i>
                    </Button>
                </ModalHeader>
                <ModalBody>
                    <Card className="border-0">
                        <Card.Body >
                            <Row>
                                <Col sm="12">
                                    <div className="form-group">
                                        <label className="control-label">{t('Nearme Type')}</label>
                                        <InputComponent type="text"
                                            name="type"
                                            placeholder={t("Enter Nearme Type")}
                                            className="form-control"
                                            value={nearmeType}
                                            onChange={({ target }) => setnearmeType(target.value)}
                                        />
                                    </div>
                                </Col>
                                <Col sm="6 hide">
                                    <div className="form-group">
                                        <label className="control-label">{t('Nearme Code')}</label>
                                        <InputComponent type="text"
                                            name="code"
                                            placeholder={t("Enter Nearme Code")}
                                            className="form-control"
                                            value={nearmeCode}
                                            onChange={({ target }) => setnearmeCode(target.value)}
                                        />
                                    </div>
                                </Col>
                                <Col sm="12">
                                    <div className="form-group">
                                        <label className="control-label">{t('Label')}</label>
                                        <InputComponent type="text"
                                            name="label"
                                            placeholder={t("Enter Nearme label")}
                                            className="form-control"
                                            value={nearmeLabel}
                                            onChange={({ target }) => setnearmeLabel(target.value)}
                                        />
                                    </div>
                                </Col>
                            </Row>
                            <Row>
                                <Col sm="3">
                                    <div className="form-group">
                                        <label>{t("Icon")}</label>
                                        <InputComponent
                                            type="file"
                                            name="icon"
                                            className="communityLogo_fileupload form-control-file"
                                            accept=".jpg, .jpeg, .png"
                                            onChange={handleFileChange}
                                        />
                                        <Button variant="link" onClick={e => setIcon('')}>{t('Clear')}</Button>
                                    </div>
                                </Col>
                                <Col className="logoThumbnails text-right my-2" sm="3">
                                    <img
                                        alt=""
                                        src={icon}
                                        className="img-responsive noImage"
                                        onError={(e) => {
                                            e.target.src = require("../../../assets/images/no-image.png");
                                        }}
                                    />
                                </Col>
                            </Row>
                        </Card.Body>
                    </Card>
                </ModalBody>
                <ModalFooter>
                    <Button variant="danger" onClick={toggleModal}>{t('Cancel')}</Button>
                    <Button variant="primary" disabled={!nearmeType} onClick={handleSubmit}>{isEdit ? t('Save') : t('Add')}</Button>
                </ModalFooter>
            </Modal>
        </>
    )
}
export default NearmetypeModal;
