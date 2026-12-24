import React, { useState, useEffect } from 'react';
import { connect } from 'react-redux';
import { ListGroup, Card, Button, Row, Col, Badge } from 'react-bootstrap';
import { useTranslation } from 'react-i18next';
import API from '../../../services/'
import * as URL from '../../../services/urls';
import NearmetypeModal from './NearmetypeModal';
import Loader from "../../../components/loaders/loader";
import AddNearmeCloneServiceModal from "../Nearme/AddNearmeCloneServiceModal";
import swal from 'sweetalert';
import { showAlert, successWarning } from '../../../components/core/errorhandling';
import BootstrapSwitchButton from 'bootstrap-switch-button-react'
import { isNull } from 'lodash';

const Nearmeconfig = ({ UUID, languageId }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [Nearmeconfig, setNearmeconfig] = useState([])
    const [Nearmeconfigdata, setNearmeconfigdata] = useState([])
    const [isOpen, setisOpen] = useState(false);
    const [currentType, setcurrentType] = useState(null);
    const [addNearmeCloneServiceModal, setNearmeCloneServiceModal] = useState(false);
    const [confId, setconfId] = useState({
    });
    let [form, setform] = useState({});
    let dataaray = []

    const loadNearmeconfig = () => {

        setLoading(true)
        let oRequest = {
            alltypes: true,
            communityId: UUID,
            isactive: true,
            languageId: languageId
        },
            getCommReq = {
                communityId: UUID,

            }

        let roletype = API.post(URL.getTypesByCommunityId, oRequest),
            roletype1 = API.post(URL.getCommunityNearmeConfiguration, getCommReq);
        Promise.all([roletype, roletype1])
            .then(([resroletype, resroletype1]) => {
                console.log("resroletype>>", resroletype,resroletype1);
                // console.log(resroletype1.data.data.communityNearmeConfiguration)
                let formData = resroletype1.data.data.communityNearmeConfiguration != null ? resroletype1.data.data.communityNearmeConfiguration.communityNearmeConfig : [];
                let formData1 = resroletype1.data.data.communityNearmeConfiguration != null ? resroletype1.data.data.communityNearmeConfiguration : []
                formData.forEach((i, v) => {
                    if (i == "Google" && v == 0) {
                        formData.unshift(null)
                    }
                    // console.log(i,v)
                })

                //  console.log(formData)
                setform(formData1)
                setNearmeconfig(resroletype.data.data);
                setNearmeconfigdata(formData)
                setLoading(false)

            })
            .catch((e) => {
                console.log(e);
                setLoading(false)
                showAlert();
            });
    }
    useEffect(() => {
        loadNearmeconfig();
    }, [UUID]);


    const handleTrue = (e, data) => {
        let updatedForm = Object.assign({}, form);
        updatedForm = {
            ...form,
            [data]: e,
        };
        // console.log("handleSelect111>>", updatedForm);

        setform(updatedForm);
    }

    const handleData = (i, v, z) => {
        let updatedForm = Object.assign({}, form);
        if (Object.keys(updatedForm).length == 0) {
            updatedForm['communityNearmeConfig'] = [null,null]
        }else{
            if (i == true) {
                updatedForm.communityNearmeConfig[v] = z;
            }
    
            if (i == false) {
                updatedForm.communityNearmeConfig.splice(v, 1)
            }
        }

      setform(updatedForm)

        //  console.log(updatedForm)

    }

    const handleSubmit = (e) => {
        //console.log("handleSubmit>>", form);
        setLoading(true)
        var obj = {
            "communityId": UUID,
            "communityNearmeConfig": form.communityNearmeConfig,
            "distance": form.distance
        }

        let roletype = API.post(URL.communityNearmeConfiguartion, obj);
        Promise.all([roletype])
            .then(([resroletype]) => {
                // console.log("resroletype>>", resroletype);
                loadNearmeconfig()
                successWarning(t('Nearme Configuration Added Successfully'), '');
                setLoading(false);
            })
            .catch((e) => {
                showAlert(e);
                setLoading(false);
            });

    };

    if (Nearmeconfigdata != undefined) {
        // console.log(form['communityNearmeConfig'])
    }

    return (
        <>
            <Loader isLoading={loading} />
            <Card>
                <Card.Header>Set Configuration Details For Provider User</Card.Header>
                <Card.Body>
                    <Row>
                        <Col sm={4}>
                            <label className="pr-4" for="head">{t('Imonitor')}</label>
                            <BootstrapSwitchButton onChange={e => handleData(e, 0, 'Imonitor')} checked={Nearmeconfigdata != undefined && Nearmeconfigdata[0] == "Imonitor" ? true : false} size="xs" />
                        </Col>
                        <Col sm={4}>
                            <label className="pr-4" for="head">{t('Google')}</label>
                            <BootstrapSwitchButton onChange={e => handleData(e, 1, 'Google')} checked={Nearmeconfigdata != undefined && Nearmeconfigdata[1] == "Google" ? true : false} size="xs" />
                        </Col>
                    </Row>
                    <hr className="text-white border-top" />
                    <Row className="mt-3">
                        <Col sm={1}><label className="control-label mb-0">{t("Distance")}</label></Col>
                        <Col sm={3}> <input
                            type="tel"
                            maxlength="4"
                            name="name"
                            placeholder={t('Enter the distance')}
                            className="form-control"
                            id="distance_name"
                            onChange={e => handleTrue(e.target.value, 'distance')}
                            value={form != undefined ? form['distance'] : ""}
                        /></Col>
                        <Col sm={2}><label className="control-label mb-0">{t("Km")}</label></Col>


                    </Row>

                </Card.Body>
                <Card.Footer>
                    <div className="bg-transparent text-center">
                        <Button variant="primary" onClick={handleSubmit}>
                            Submit
                        </Button>
                    </div>
                </Card.Footer>
            </Card>




        </>
    )
}

const mapStateToProps = ({ communityData, selectedLang }) => {
    return { UUID: communityData.communityId, languageId: selectedLang.languageId };
};
export default connect(mapStateToProps, null)(Nearmeconfig);


