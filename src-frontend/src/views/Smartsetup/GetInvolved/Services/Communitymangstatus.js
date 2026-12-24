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
import InputComponent from '../../../../components/Custom/InputComponent';

const Communitymangstatus = ({ UUID, languageId, isOpen, toggleModal }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [supportOptions, setsupportOptions] = useState([]);
    const [categoryOptions, setcategoryOptions] = useState([]);
    const [categories, setcategories] = useState([]);
    const [supports, setsupports] = useState([]);
    const [handleTrue,sethandleTrue] = useState(false);
    const [serviceOptions, setserviceOptions] = useState([]);
    const [timeString, settimeString] = useState('');
    const [masteDataddition,setmasteDataddition] = useState(false);
    const [timeActive, settimeActive] = useState(false);
    const [services, setservices] = useState([]);
    const [getCaseId,setgetCaseId] = useState(null);
    useEffect(() => {
        let  oServiceListRequest = API.post(URL.getCaseStatusesForCommunity,{ communityId: UUID}),
        oMasterCategoryList = API.post(URL.getMasterCaseStatusList);
        Promise.all([oMasterCategoryList,oServiceListRequest]).then(([oCats,commdata]) => {
            let acats = oCats.data.data ? oCats.data.data : [];
           
            if(commdata.data.data != null){
                 console.log(commdata)
                  let valueArrData = [];
                commdata.data.data.caseStatus.forEach(i => {
                    console.log(i)
                     var obj = {
                        value:i.id,
                        id:i.id,
                        label:i.status,
                        status:i.status,
                        isactive: true
                    }
                    valueArrData.push(obj)
                })
                setservices(valueArrData);
                settimeActive(commdata.data.data.caseStatusFeedback);
                setgetCaseId(commdata.data.data.id);
            }
            if(oCats.data.status == 200){
                let valueArr = [];
                sethandleTrue(acats);
                setLoading(false);
                acats.forEach(i => {
                    console.log(i)
                    var obj = {
                        value:i.id,
                        id:i.id,
                        label:i.status,
                        status:i.status,
                        isactive: true
                    }
                    valueArr.push(obj)
                })

                setserviceOptions(valueArr)
            }else{
                showAlert();
                setLoading(false);
            }
        }).catch(e => {
            showAlert();
            setLoading(false);
        })
    }, [UUID,masteDataddition]);

   

    const handleSubmit = () => {
      //  console.log(getCaseId)
        setLoading(true);
        let oRequestCat = {
            status:timeString
        },
        oRequestoncase = {
            "caseStatus": services,
            "caseStatusFeedback": timeActive,
            "communityId": UUID,
            "isActive": true,
            "id":getCaseId != null ? getCaseId : null
            }

        let oCatListSave = API.post(URL.addMasterCaseStatus, oRequestCat),
        oCommtSave = API.post(URL.saveCaseStatusForCommunity, oRequestoncase);
      
        Promise.all([oCatListSave,oCommtSave]).then(([oCats,commdata]) => {
            setLoading(false);
            settimeString('')
            successAlert(t(''),() =>{
              // toggleModal();
              setmasteDataddition(true)
            })
        }).catch(e => {
            showAlert();
            setLoading(false);
            setmasteDataddition(false)
        })
    }


    return (
        <>
        <Loader isLoading={loading} />
        <Row className="text-white">
            <Col>
                <Form.Group>
                    <Form.Label>{t('Master Case')}</Form.Label>
                        <Select
                            isMulti={false}
                            name="services"
                            // value={services}
                            placeholder={t('Select Master Case')}
                            //onChange={e => setservices(e)}
                            options={serviceOptions}
                        />
                </Form.Group>
            </Col>
             <Col>
                <Form.Group>
                    <Form.Label>{t('Community Wise Case Status')}</Form.Label>
                        <Select
                            isMulti={true}
                            name="wisecase"
                            value={services}
                            placeholder={t('Select Community Wise Case  Status')}
                            onChange={e => setservices(e)}
                            options={serviceOptions}
                        />
                </Form.Group>
            </Col>
        </Row>
         <Row>
             <Col>
                <Form.Group>
                    <Form.Label>{t('Add Master Case  Name')}</Form.Label>
                        <InputComponent type="text" 
                            value={timeString} 
                            onChange={({ target }) => settimeString(target.value)}
                            placeholder={t("Add Master Case Name")}
                        />
                </Form.Group>
            </Col>
             <Col>
                <Form.Group>
                    <Form.Label>{t('Case Status Feedback Status')}</Form.Label>
                        <CustomInput
                            type="switch"
                            id='customeSwitchss'
                            name='toggle'
                            checked={timeActive}
                            onChange={() => settimeActive(prev => !prev)}
                        />
                </Form.Group>
            </Col>
         </Row>
            <Row className="text-white">
                <Col>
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
export default connect(mapStateToProps, null)(Communitymangstatus);
