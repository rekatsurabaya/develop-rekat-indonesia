import React, { useState, useEffect } from 'react'
import { Row, Col, Accordion, Card, Form } from "react-bootstrap";
import { connect } from "react-redux";
import Select from "react-select";
import { useTranslation } from "react-i18next";
import API from '../../../../services';
import * as URL from '../../../../services/urls';
import Loader from "../../../../components/loaders/loader";
import InputComponent from '../../../../components/Custom/InputComponent';
const Cloneservices = ({ communityList, languageId, updateServiceClone }) => {
    const [t] = useTranslation();
    const [selectedCommunity, setSelectedCommunity] = useState(null);
    const [serviceList, setserviceList] = useState([]);
    const [loading, setLoading] = useState(false);
    const [serviceQuestions, setserviceQuestions] = useState(null);
    const [dataStore, setdataStore] = useState(null);

    useEffect(() => {
        if (selectedCommunity) {
            setLoading(true);
            let oRequest = {
                communityId: selectedCommunity.value,
                languageId: languageId,
                type: 'dashboard',
            }
            API.post(URL.getServiceByCommunityId, oRequest).then(({ data }) => {
                setserviceList(data.data ? data.data : []);
                setLoading(false);
            }).catch(e => {
                setLoading(false);
            })
        }
    }, [selectedCommunity, languageId])

    const loadQuestions = (e) => {
        e.stopPropagation();
        let oData = e.target.dataset;
        if ((serviceQuestions === null || !serviceQuestions[oData.id])) {
            setLoading(true);
            let oRequest = {
                communityId: selectedCommunity.value,
                languageId: languageId,
                serviceId: oData.id
            }
            API.post(URL.getQuestionsByServiceIdForDashboard, oRequest).then(({ data }) => {
                let aData = data.data ? data.data : [],
                    aQuestionList = aData.map(({ questionnaire }) => {
                        return questionnaire[0];
                    });

                let oSec = serviceQuestions;
                if (!serviceQuestions) {
                    oSec = {}
                }
                oSec[oData.id] = aQuestionList;
                setserviceQuestions(oSec);
                setLoading(false);
            }).catch(e => {
                setLoading(false);
            })
        }
    }

    const handleServiceCheck = (p_evt, p_id) => {
        p_evt.stopPropagation();
        let { target } = p_evt,
            sCommunityId = selectedCommunity.value,
            oStore = dataStore ? Object.assign({}, dataStore) : dataStore;
        if (!oStore) {
            oStore = {}
        }
        if (!oStore[sCommunityId]) {
            oStore[sCommunityId] = {}
        }
        if (!oStore[sCommunityId][p_id]) {
            oStore[sCommunityId][p_id] = []
        }
        if (!target.checked) {
            delete oStore[sCommunityId][p_id]
        }
        updateServiceClone(oStore);
        setdataStore(oStore);
    }

    const handleQuestionCheck = (p_evt, p_id, p_serviceId) => {
        p_evt.stopPropagation();
        let { target } = p_evt,
            sCommunityId = selectedCommunity.value,
            oStore = dataStore ? Object.assign({}, dataStore) : dataStore;
        if (!oStore) {
            oStore = {}
        }
        if (!oStore[sCommunityId]) {
            oStore[sCommunityId] = {}
        }
        if (!oStore[sCommunityId][p_serviceId]) {
            oStore[sCommunityId][p_serviceId] = []
        }
        if (target.checked) {
            oStore[sCommunityId][p_serviceId].push(p_id)
        } else {
            let nIndex = oStore[sCommunityId][p_serviceId].indexOf(p_id);
            oStore[sCommunityId][p_serviceId].splice(nIndex, 1);
        }
        updateServiceClone(oStore);
        setdataStore(oStore);
    }

    const renderQuestions = (p_data, p_id) => {
        let oAccord = [], sCommunityId = selectedCommunity.value;
        oAccord = p_data.map((e, index) => {
            let { id, question, type, optionMap } = e,
                aOptions = optionMap ? Object.keys(optionMap) : [];

            return (
                <Card key={`${type}~${id}`}>
                    <Accordion.Toggle
                        as={Card.Header}
                        eventKey={`${type}~${id}`}
                        data-id={`${type}~${id}`}
                    >
                        <a>  {question}</a>
                        <div className="float-right">
                            <Form.Check
                                type="checkbox"
                                id={`checkbox~question~${id}`}
                                custom
                                onClick={e => e.stopPropagation()}
                            >
                                <Form.Check.Input
                                    checked={dataStore && dataStore[sCommunityId] && dataStore[sCommunityId][p_id] && dataStore[sCommunityId][p_id].indexOf(id) > -1}
                                    type="checkbox" onClick={e => e.stopPropagation()}
                                    onChange={(e) => handleQuestionCheck(e, id, p_id)}
                                />
                                <Form.Check.Label onClick={e => e.stopPropagation()} >{t('')}</Form.Check.Label>
                            </Form.Check>
                        </div>
                    </Accordion.Toggle>
                    <Accordion.Collapse eventKey={`${type}~${id}`} data-id={`${type}~${id}`}>
                        <Card.Body>
                            <div className="my-3">
                                <strong>
                                    {`${t('Type')} : ${type}`}
                                </strong>
                                <div className="mt-2">
                                    {
                                        aOptions.length > 0 &&
                                        aOptions.map((ele, p_index) => {
                                            return (
                                                <Form.Group key={p_index}>
                                                    <InputComponent type="text" value={optionMap[ele]} readOnly />
                                                </Form.Group>
                                            )
                                        })
                                    }
                                </div>
                            </div>
                        </Card.Body>
                    </Accordion.Collapse>
                </Card>
            )

        })
        return <Accordion key={`question${p_id}`}>{oAccord}</Accordion>;
    }

    const renderAccordion = (p_data) => {

        let sCommunityId = selectedCommunity.value,
            oAccord = p_data.map((e, index) => {
                let { id, name } = e;
                return (
                    <Card key={id}>
                        <Accordion.Toggle
                            as={Card.Header}
                            eventKey={id}
                            onClick={loadQuestions}
                            data-id={id}
                        >
                            <a> {name}</a>
                            <div className="float-right">
                                <Form.Check
                                    type="checkbox"
                                    id={`checkbox~service~${id}`}
                                    custom
                                    onClick={e => e.stopPropagation()}
                                >
                                    <Form.Check.Input checked={dataStore && dataStore[sCommunityId] && dataStore[sCommunityId][id]}
                                        type="checkbox" onClick={e => e.stopPropagation()}
                                        onChange={(e) => handleServiceCheck(e, id)}
                                    />
                                    <Form.Check.Label onClick={e => e.stopPropagation()} >{t('')}</Form.Check.Label>
                                </Form.Check>

                            </div>

                        </Accordion.Toggle>
                        <Accordion.Collapse eventKey={id} data-id={id}>
                            <Card.Body>
                                <div className="my-3">
                                    {
                                        serviceQuestions && serviceQuestions[id] && serviceQuestions[id].length > 0 &&
                                        renderQuestions(serviceQuestions[id], id)
                                    }
                                </div>
                            </Card.Body>
                        </Accordion.Collapse>
                    </Card>
                )
            });
        return <Accordion key={0}>{oAccord}</Accordion>;
    }

    return (
        <>
            <Loader isLoading={loading} />
            <Row className="my-3">
                <Col md="6">
                    <Select
                        name="Communityclone"
                        styles={{
                            menu: provided => ({ ...provided, zIndex: 9999 })
                        }}
                        placeholder={t("Select Community to Clone")}
                        value={selectedCommunity}
                        onChange={(e) => setSelectedCommunity(e)}
                        options={communityList.map(({ communityId, communityName }) => {
                            return {
                                value: communityId,
                                label: communityName
                            }
                        })}
                    />
                </Col>
                <Col sm="12" className="my-3">
                    {
                        serviceList.length > 0 && renderAccordion(serviceList)
                    }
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
export default connect(mapStateToProps, null)(Cloneservices);
