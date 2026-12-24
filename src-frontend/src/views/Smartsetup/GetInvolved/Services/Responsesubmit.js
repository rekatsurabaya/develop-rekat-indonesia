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

const Responsesubmit = ({ UUID, languageId, isOpen, toggleModal }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [supportOptions, setsupportOptions] = useState([]);
    const [categoryOptions, setcategoryOptions] = useState([]);
    const [categories, setcategories] = useState([]);
    const [supports, setsupports] = useState([]);
    const [handleTrue,sethandleTrue] = useState(false);

    useEffect(() => {
        let  oServiceListRequest = { communityId: UUID},
        oMasterCategoryList = API.post(URL.getResponderNotificationFlag, oServiceListRequest);
        Promise.all([oMasterCategoryList]).then(([oCats]) => {
            let acats = oCats.data.data ? oCats.data.data : [];
            if(oCats.data.status == 200){
                sethandleTrue(acats);
                setLoading(false);
            }else{
                showAlert();
                setLoading(false);
            }
        }).catch(e => {
            showAlert();
            setLoading(false);
        })
    }, []);

    const handleSubmit = () => {
        console.log(categories,supports)
        setLoading(true);
        let oRequestCat = {
            
            communityId:UUID,
            isEnableResponderNotifications:handleTrue
        } 

        let oCatListSave = API.post(URL.updateResponderNotifications, oRequestCat);
      
        Promise.all([oCatListSave]).then(([oCats]) => {
            setLoading(false);
            successAlert(t(''),() =>{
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
            <Modal  size="lg">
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
                                        <Form.Label className="pr-3">
                                            {t('Enable Responder Notifications')}
                                        </Form.Label>
                                            <BootstrapSwitchButton  onChange={e => sethandleTrue(e)} checked={handleTrue ? handleTrue : false} size="xs" />
                                        </Form.Group>
                                </Col>
                                <hr />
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
export default connect(mapStateToProps, null)(Responsesubmit);
