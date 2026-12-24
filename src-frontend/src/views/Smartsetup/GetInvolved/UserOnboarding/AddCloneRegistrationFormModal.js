import React, { useEffect, useState } from 'react';
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { Card, Button, Row, Col, InputGroup, Form, Accordion, Badge } from "react-bootstrap";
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
import Loader from "../../../../components/loaders/loader";
import Container from 'reactstrap/lib/Container';
import Select from "react-select";
import { showAlert, successWarning } from "../../../../components/core/errorhandling";
import InputComponent from '../../../../components/Custom/InputComponent';
const AddCloneRegistrationFormModal = ({ UUID,languageId, isOpen, toggleModal, registrationForm }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [selectedCommunity, setSelectedCommunity] = useState(null);
    const [communityList, setcommunityList] = useState([]);
    const [currentQuestionList,setcurrentQuestionList] = useState([]);
    const [dataStore,setdataStore] = useState(null);

    useEffect(() => {
        let oRequest = {
            communityId: UUID,
            isActive: true
        }
        API.post(URL.communityListForCloning, oRequest).then(({ data }) => {
            console.log(data);
            setcommunityList(data.data ? data.data : []);
            setLoading(false);
        }).catch(e => {
            console.log(e)
            showAlert();
            setLoading(false);
        })
    }, [UUID]);

    useEffect(() =>{
        if(selectedCommunity){
            setLoading(true);
            let oRequest = {
                communityId: selectedCommunity.value,
                languageId: languageId
            }
            API.post(URL.getRegistrationQuestionsForDashboard, oRequest).then(({ data }) => {
                let aData = data.data ? data.data : [],aCurr = aData.map(({questionList}) => questionList[0]);
                setcurrentQuestionList(aCurr);  
                setLoading(false);
            }).catch(e => {
                setLoading(false);
                console.log(e)
            })
        }
    },[selectedCommunity,languageId]);

    const handleQuestionCheck = (p_val,p_id) =>{
        let {value} = selectedCommunity,{checked} = p_val,oStore = dataStore ? Object.assign({},dataStore) : dataStore;
         
        if(!oStore){
            oStore = {}
        }
        if(!oStore[value]){
            oStore[value] = {}
        }
        oStore[value][p_id]  = checked;
        
        setdataStore(oStore);
    }

    const renderAccordion = () => {
        let sCurrentCommunity = selectedCommunity.value,
            oAccord = currentQuestionList.map((e, index) => {
            let { id, name, questionId, optionMap,type } = e,
                aOptions = optionMap ? Object.keys(optionMap) : [];
            return (
                <Card key={id}>
                    <Accordion.Toggle
                        as={Card.Header}
                        eventKey={id}
                        data-id={id}
                    >
                        {name}
                        <div className="float-right">
                            <Form.Check
                                type="checkbox"
                                id={`checkbox~question~${questionId}`}
                                custom
                            >
                                <Form.Check.Input checked={dataStore && dataStore[sCurrentCommunity] && dataStore[sCurrentCommunity][questionId]} type="checkbox" onChange={({target}) => handleQuestionCheck(target,questionId)}/>
                                <Form.Check.Label>{t('')}</Form.Check.Label>
                            </Form.Check>
                        </div>
                    </Accordion.Toggle>
                    <Accordion.Collapse eventKey={id}  data-id={id}>
                        <Card.Body>
                            <div className="my-3">
                                <strong>
                                    {`${t('Type')} : ${type}`}
                                </strong>
                                <div className="mt-2">
                                    {
                                        aOptions.length > 0 && 
                                        aOptions.map((ele,p_index) =>{
                                            return (
                                                <Form.Group key={p_index}>
                                                    <InputComponent type="text" value={optionMap[ele]} readOnly/>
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
        });
        return <Accordion key={0}>{oAccord}</Accordion>;
    }

    return (
        <>
            <Loader isLoading={loading} />
            <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
                <ModalHeader toggle={toggleModal}>
                    {t('Clone Registration Form')}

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
                            <Container className="mx-0 text-white">
                                <Row className="my-3">
                                    <Col md="8">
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
                                </Row>
                                <Row>
                                    <Col>
                                        <h5 className="text-white">{t('Check option below to clone')}</h5>
                                    </Col>
                                </Row>
                                <Row>
                                    <Col>
                                        {
                                            currentQuestionList.length > 0 &&  renderAccordion()
                                        }
                                    </Col>
                                </Row>
                            </Container>
                        </Card.Body>
                    </Card>
                </ModalBody>
                <ModalFooter>
                    {
                        <Button disabled={!(dataStore && selectedCommunity)} variant="primary" onClick={e => registrationForm(dataStore)}>{t('Clone')}</Button>
                    }
                </ModalFooter>
            </Modal>
        </>
    )
}

const mapStateToProps = ({ communityData, selectedLang }) => {
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        languageId:selectedLang.languageId,
        languageList: communityData.communityLanguageLinking ? communityData.communityLanguageLinking : []
    };
};
export default connect(mapStateToProps, null)(AddCloneRegistrationFormModal);
