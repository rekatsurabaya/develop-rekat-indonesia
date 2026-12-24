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
import Select from "react-select";
import classnames from "classnames";
import { showAlert, successWarning } from "../../../../components/core/errorhandling";
import Clonequestions from './Clonequestions';
import Clonesurveys from './Clonesurveys';

const AddCloneSurveyModal = ({ UUID, isOpen, toggleModal, cloneSurveyQuestion,surveyList,cloneSurvey }) => {
    const [t] = useTranslation();
    const [activeTab,setactiveTab] = useState(1);
    const [loading, setLoading] = useState(true);
    const [selectedSurvey, setSelectedSurvey] = useState(null);
    const [selectedSection, setSelectedSection] = useState(null);
    const [communityList, setcommunityList] = useState([]);
    const [questionCloneData,setquestionCloneData] = useState(null);

    useEffect(() =>{
        setquestionCloneData(null);
    },[activeTab]);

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
    }, [UUID])

    const updateQuestionClone = (p_data,p_survey,p_section) =>{
        setquestionCloneData(p_data);
        setSelectedSurvey(p_survey);
        setSelectedSection(p_section);
    }

    const updateSurveyClone = (p_data) =>{
        setquestionCloneData(p_data);
        setSelectedSurvey(null);
        setSelectedSection(null);
    }

    return (
        <>
            <Loader isLoading={loading} />
            <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
                <ModalHeader toggle={toggleModal}>
                    {t('Clone Survey')}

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
                                            {t('Clone Survey')}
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
                                                            currentList={surveyList}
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
                                                       <Clonesurveys 
                                                            communityList={communityList}
                                                            updateSurveyClone={updateSurveyClone}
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
                        <Button disabled={!(questionCloneData&&selectedSurvey&&selectedSection)} variant="primary" onClick={e => cloneSurveyQuestion(questionCloneData,selectedSurvey,selectedSection)}>{t('Clone')}</Button> 
                        :
                        <Button disabled = {!questionCloneData} variant="primary" onClick={e => cloneSurvey(questionCloneData)}>{t('Clone')}</Button>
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
export default connect(mapStateToProps, null)(AddCloneSurveyModal);
