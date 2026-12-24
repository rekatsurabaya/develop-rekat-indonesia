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
import API from '../../../services';
import * as URL from '../../../services/urls';
import Loader from "../../../components/loaders/loader";
import Container from 'reactstrap/lib/Container';
import Select from "react-select";
import { showAlert, successWarning } from "../../../components/core/errorhandling";

const CloneAdditionalModal = ({ UUID,languageId, isOpen, toggleModal, cloneContent }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [selectedCommunity, setSelectedCommunity] = useState(null);
    const [communityList, setcommunityList] = useState([]);
    const [currentContentList,setcurrentContentList] = useState([])
    const [dataStore,setdataStore] = useState(null);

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

    useEffect(() =>{
        if(selectedCommunity){
            setLoading(true);
            let oRequest = {
                communityId: selectedCommunity.value
            }
            API.post(URL.contentListByCommunityId, oRequest).then(({ data }) => {
                let oData = data.data,
                    aContntList = oData.contentTypeList ? oData.contentTypeList : [] 
                aContntList = aContntList.filter(({contentType}) => contentType !== 'form');
                setcurrentContentList(aContntList)
                setLoading(false);
            })
            .catch((e) => {
                setLoading(false);
                showAlert();
            });
        }
    },[selectedCommunity,languageId]);

    const handleQuestionCheck = (p_val,p_id) =>{
        let {value} = selectedCommunity,{checked} = p_val,oStore = dataStore ? Object.assign({},dataStore) : dataStore;
         
        if(!oStore){
            oStore = {}
        }
        if(!oStore[p_id]){
            oStore[p_id] = {}
        }
        if(checked){
            oStore[p_id]  = {[value]:checked};
        }else{
            delete oStore[p_id]
        }
        setdataStore(oStore);
    }

    const renderAccordion = () => {
        let sCurrentCommunity = selectedCommunity.value,
            oAccord = currentContentList.map((e, index) => {
            let { contentId,contentName,contentType } = e;
            return (
                <Card key={contentId}>
                    <Accordion.Toggle
                        as={Card.Header}
                        eventKey={contentId}
                        data-id={contentId}
                    >
                        {contentName}
                        <div className="float-right">
                            <Form.Check
                                type="checkbox"
                                id={`checkbox~content~${contentId}`}
                                custom
                            >
                                <Form.Check.Input checked={dataStore && dataStore[contentType] && dataStore[contentType][sCurrentCommunity]} type="checkbox" onChange={({target}) => handleQuestionCheck(target,contentType)}/>
                                <Form.Check.Label>{t('')}</Form.Check.Label>
                            </Form.Check>
                        </div>
                    </Accordion.Toggle>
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
                    {t('Clone CMS')}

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
                                            currentContentList.length > 0 &&  renderAccordion()
                                        }
                                    </Col>
                                </Row>
                            </Container>
                        </Card.Body>
                    </Card>
                </ModalBody>
                <ModalFooter>
                    {
                        <Button disabled={!(dataStore && selectedCommunity)} variant="primary" onClick={e => cloneContent(dataStore)}>{t('Clone')}</Button>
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
export default connect(mapStateToProps, null)(CloneAdditionalModal);
