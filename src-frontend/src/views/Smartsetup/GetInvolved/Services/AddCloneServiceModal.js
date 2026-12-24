import React, { useEffect, useState } from 'react';
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { Container,Card, Button, Row, Col, InputGroup, Form, Accordion, Badge } from "react-bootstrap";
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
import classnames from "classnames";
import Clonequestions from './Clonequestions';
import Cloneservices from './Cloneservices';
import { showAlert, successWarning } from "../../../../components/core/errorhandling";

const AddCloneServiceModal = ({ UUID, isOpen, toggleModal, cloneService,servicesList,cloneServiceQuestions }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [communityList, setcommunityList] = useState([]);
    const [activeTab,setactiveTab] = useState(1);
    const [serviceCloneData,setserviceCloneData] = useState(null)
    const [questionCloneData,setquestionCloneData] = useState(null);
    const [selectedService,setselectedService] = useState(null);

    useEffect(() => {
        let oRequest = {
            communityId: UUID,
            isActive: true
        }
        API.post(URL.communityListForCloning, oRequest).then(({ data }) => {
            setcommunityList(data.data ? data.data : []);
            setLoading(false);
        }).catch(e => {
            console.log(e)
            showAlert();
            setLoading(false);
        })
    }, [UUID]);

    const updateServiceClone = (p_data) =>{
        setserviceCloneData(p_data);
        setquestionCloneData(null);
        setselectedService(null)
    }

    const updateQuestionClone = (p_data,p_service) =>{
        setquestionCloneData(p_data);
        setserviceCloneData(null);
        setselectedService(p_service)
    }

    return (
        <>
            <Loader isLoading={loading} />
            <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
                <ModalHeader toggle={toggleModal}>
                    {t('Clone Service')}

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
                                <Nav tabs>
                                    <NavItem>
                                        <NavLink
                                            className={classnames({ active: activeTab === 1 })}
                                            onClick={() => setactiveTab(1)}
                                        >
                                            {t('Clone questions')}
                                        </NavLink>
                                    </NavItem>
                                    <NavItem>
                                        <NavLink
                                            className={classnames({ active: activeTab === 2 })}
                                            onClick={() => setactiveTab(2)}
                                        >
                                            {t('Clone Service')}
                                        </NavLink>
                                    </NavItem>
                                </Nav>
                                <TabContent activeTab={activeTab}>
                                        <TabPane tabId={1}>
                                            <Row>
                                                <Col sm="12">
                                                    {
                                                       activeTab === 1 &&  
                                                       <Clonequestions 
                                                            communityList={communityList}
                                                            servicesList={servicesList}
                                                            updateQuestionClone={updateQuestionClone}
                                                       /> 
                                                    }
                                                </Col>
                                            </Row>
                                        </TabPane>
                                        <TabPane tabId={2}>
                                            <Row>
                                                <Col sm="12">
                                                    {
                                                       activeTab === 2 &&  
                                                       <Cloneservices 
                                                            communityList={communityList}
                                                            updateServiceClone={updateServiceClone}
                                                       /> 
                                                    }
                                                </Col>
                                            </Row>
                                        </TabPane>
                                </TabContent>
                            </Container>
                        </Card.Body>
                    </Card>
                </ModalBody>
                <ModalFooter>
                    {
                        activeTab === 1 ? 
                        <Button disabled={!(questionCloneData && selectedService)} variant="primary" onClick={e => cloneServiceQuestions(questionCloneData,selectedService)}>{t('Clone')}</Button>
                        :
                        <Button disabled={!serviceCloneData} variant="primary" onClick={e => cloneService(serviceCloneData)}>{t('Clone')}</Button>
                    }
                </ModalFooter>
            </Modal>
        </>
    )
}

const mapStateToProps = ({ communityData }) => {
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        languageList: communityData.communityLanguageLinking ? communityData.communityLanguageLinking : []
    };
};
export default connect(mapStateToProps, null)(AddCloneServiceModal);
