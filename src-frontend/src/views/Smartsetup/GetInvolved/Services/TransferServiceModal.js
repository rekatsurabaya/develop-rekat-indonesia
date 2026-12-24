import React, { useEffect, useState } from 'react';
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import Select from "react-select";
import { Container, Card, Button, Row, Col, InputGroup, Form, Accordion, Badge } from "react-bootstrap";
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
import InputComponent from '../../../../components/Custom/InputComponent';

const TransferServiceModal = ({ UUID, languageId, isOpen, toggleModal, servicesList, pid, qid, add, linkedData }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [communityList, setcommunityList] = useState([]);
    const [activeTab, setactiveTab] = useState(1);
    const [serviceCloneData, setserviceCloneData] = useState(null)
    const [questionCloneData, setquestionCloneData] = useState(null);
    const [selectedService, setselectedService] = useState(null);
    const [serviceListbyFilter, setServiceListbyFilter] = useState([]);
    const [serviceQuestions, setserviceQuestions] = useState([]);
    const [dataStore, setdataStore] = useState(null);
    const [selectedQuestion, setSelectedQuestion] = useState(null);
    const [questionOption, setQuestionOption] = useState([]);
    const [selectedQuestionOption, setSelectedQuestionOption] = useState([]);
    const [selectedDependentQuestion, setSelectedDependentQuestion] = useState(null);
    const [dependentQuestions, setDependentQuestions] = useState([]);
    const [selectedDependentQuestionOption, setSelectedDependentQuestionOption] = useState(null);
    const [dependentQuestionOption, setDependentQuestionOption] = useState([]);

    useEffect(() => {
        let services = servicesList.filter(item => item.id !== pid);
        let final = services.filter(item => item.isTransferEnabled === false);
        setServiceListbyFilter(final);

        if (linkedData) {
            let service = final.filter(item => item.id === linkedData.targetServiceId);
            if (service.length > 0) {
                setselectedService({ value: service[0].id, label: service[0].name });
                getQuestionByServiceID({ value: service[0].id, label: service[0].name }, linkedData.targetQuestionId, linkedData.targetOptionId, linkedData.targetSubQuestionId, linkedData.targetSubQuestionOptionId);
            }
            // handleQuestionCheck(null, linkedData.targetQuestionId)
            // linkedData.targetOptionId.forEach(element => {
            //     handleOptionCheck(null, element, linkedData.targetQuestionId)
            // });
        }
        setLoading(false)
    }, [UUID]);

    const getQuestionByServiceID = (e, qId = 0, qOId = [], subQId = 0, subQOId = []) => {
        setselectedService(e)
        setdataStore(null)
        getQuestionsByServiceIdForDashboard(e.value, qId, qOId, subQId, subQOId)
    }

    const getQuestionsByServiceIdForDashboard = (p_id, qId = 0, qOId = [], subQId = 0, subQOId = []) => {
        setserviceQuestions([]);
        let oRequest = {
            communityId: UUID,
            languageId: languageId,
            serviceId: p_id
        }

        API.post(URL.getQuestionsByServiceIdForDashboard, oRequest).then(({ data }) => {
            let aData = data.data ? data.data : [],
                aQuestionList = aData.map(({ questionnaire }) => {
                    return questionnaire[0];
                });

            let ques = aQuestionList.length > 0 ? aQuestionList.filter(item => item.id === qId)[0] : null;
            if (ques) {
                // question
                setSelectedQuestion({ value: ques.id, label: ques.question });

                // question option
                let options = ques.optionMap ? Object.keys(ques.optionMap) : [];
                let finalOptions = [];
                options.map(e => {
                    finalOptions.push({ value: e, label: ques.optionMap[e] })
                })

                finalOptions.forEach((e) => {
                    if (qOId.length > 0 && qOId[0] === e.value) {
                        setSelectedQuestionOption([{ value: e.value, label: e.label }]);
                    }
                });
                setQuestionOption(finalOptions);

                //dependent question
                let depQuestion = [];
                let finalDependentOptions = [];
                ques.dependentQuestionsList.forEach((e) => {
                    let options = e.optionMap ? Object.keys(e.optionMap) : [];
                    options.map(f => {
                        if (subQOId && f === subQOId[0]) {
                            setSelectedDependentQuestionOption({ value: f, label: e.optionMap[f] })
                        }
                        finalDependentOptions.push({ value: f, label: e.optionMap[f] })
                    })

                    if (e.subQuestionId === subQId) {
                        setSelectedDependentQuestion({ value: e.subQuestionId, label: e.question })
                    }
                    depQuestion.push({ value: e.subQuestionId, label: e.question })
                });

                setDependentQuestions(depQuestion)
                setDependentQuestionOption(finalDependentOptions)
            }
            setserviceQuestions(aQuestionList);
            setLoading(false);
        }).catch(e => {
            setLoading(false);
            showAlert();
        })
    }

    const handleQuestionCheck = (p_evt, p_id) => {
        let target = "";
        if (p_evt) {
            p_evt.stopPropagation();
            target = p_evt;
        }
        let sCommunityId = UUID,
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
        if (target && !target.target.checked) {
            delete oStore[sCommunityId][p_id]
        }
        setdataStore(oStore);
    }

    const handleOptionCheck = (p_evt, p_id, p_serviceId) => {
        let target = "";
        if (p_evt) {
            p_evt.stopPropagation();
            target = p_evt;
        }
        let sCommunityId = UUID,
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
        if (target && target.target.checked) {
            oStore[sCommunityId][p_serviceId].push(p_id)
        } else if (p_id !== "" && target === "") {
            oStore[sCommunityId][p_serviceId].push(p_id)
        } else {
            let nIndex = oStore[sCommunityId][p_serviceId].indexOf(p_id);
            oStore[sCommunityId][p_serviceId].splice(nIndex, 1);
        }
        setdataStore(oStore);
    }

    // const renderAccordion = (p_data) => {
    //     let sCommunityId = UUID,
    //         oAccord = p_data.map((e, index) => {
    //             let { dependentQuestionsList, id, question, optionMap } = e,
    //                 aOptions = optionMap ? Object.keys(optionMap) : [],
    //                 aFinalOptions = [];
    //             aOptions.map(e => {
    //                 aFinalOptions.push({ key: e, value: optionMap[e] })
    //             })
    //             return (
    //                 <Card key={id}>
    //                     <Accordion.Toggle
    //                         as={Card.Header}
    //                         eventKey={id}
    //                         data-id={id}
    //                     >
    //                         <a> {question}</a>
    //                         <div className="float-right">
    //                             <Form.Check
    //                                 type="checkbox"
    //                                 id={`checkbox~service~${id}`}
    //                                 custom
    //                                 onClick={e => e.stopPropagation()}
    //                             >
    //                                 <Form.Check.Input checked={dataStore && dataStore[sCommunityId] && dataStore[sCommunityId][id]}
    //                                     type="checkbox" onClick={e => e.stopPropagation()}
    //                                     onChange={(e) => handleQuestionCheck(e, id)}
    //                                 />
    //                                 <Form.Check.Label onClick={e => e.stopPropagation()} >{t('')}</Form.Check.Label>
    //                             </Form.Check>
    //                         </div>
    //                     </Accordion.Toggle>
    //                     <Accordion.Collapse eventKey={id} data-id={id}>
    //                         <Card.Body>
    //                             <div className="my-3">
    //                                 <div className="mt-2">
    //                                     {
    //                                         aFinalOptions.length > 0 &&
    //                                         renderQuestions(aFinalOptions, id)
    //                                     }
    //                                 </div>
    //                             </div>
    //                         </Card.Body>
    //                     </Accordion.Collapse>
    //                 </Card>
    //             )
    //         });

    //     return <Accordion key={0}>{oAccord}</Accordion>;
    // }

    // const renderQuestions = (p_data, p_id) => {
    //     let oAccord = [], sCommunityId = UUID;
    //     oAccord = p_data.map((e, index) => {
    //         return (
    //             <Card key={e.key}>
    //                 <Accordion.Toggle
    //                     as={Card.Header}
    //                     eventKey={e.key}
    //                     data-id={e.key}
    //                 >
    //                     <a>  {e.value}</a>
    //                     <div className="float-right">
    //                         <Form.Check
    //                             type="checkbox"
    //                             id={`checkbox~question~${e.key}`}
    //                             custom
    //                             onClick={e => e.stopPropagation()}
    //                         >
    //                             <Form.Check.Input
    //                                 checked={dataStore && dataStore[sCommunityId] && dataStore[sCommunityId][p_id] && dataStore[sCommunityId][p_id].indexOf(e.key) > -1}
    //                                 type="checkbox" onClick={e => e.stopPropagation()}
    //                                 onChange={(y) => handleOptionCheck(y, e.key, p_id)}
    //                             />
    //                             <Form.Check.Label onClick={e => e.stopPropagation()} >{t('')}</Form.Check.Label>
    //                         </Form.Check>
    //                     </div>
    //                 </Accordion.Toggle>
    //             </Card>
    //         )
    //     });

    //     return <Accordion key={`question${p_id}`}>{oAccord}</Accordion>;
    // }

    const SelectedQuestion = (e) => {
        setSelectedQuestion(e)

        let ques = serviceQuestions.filter(item => item.id === e.value)[0];

        // question option
        let options = ques.optionMap ? Object.keys(ques.optionMap) : [];
        if (options.length > 0) {
            let finalOptions = [];
            options.map(e => {
                finalOptions.push({ value: e, label: ques.optionMap[e] })
            })
            setQuestionOption(finalOptions);
        } else {
            setSelectedQuestionOption(null)
            setQuestionOption([]);
        }

        //dependent question
        let depQuestion = [];
        let finalDependentOptions = [];
        if (ques.dependentQuestionsList.length > 0) {
            ques.dependentQuestionsList.forEach((e) => {
                let options = e.optionMap ? Object.keys(e.optionMap) : [];
                options.map(f => {
                    finalDependentOptions.push({ value: f, label: e.optionMap[f] })
                })
                depQuestion.push({ value: e.subQuestionId, label: e.question })
            });

            setDependentQuestions(depQuestion)
            setDependentQuestionOption(finalDependentOptions)
        } else {
            setDependentQuestions([])
            setDependentQuestionOption([])
        }
    }

    const SelectedOption = (e) => {
        setSelectedQuestionOption(e)
    }

    const SelectDependentQuestion = (e) => {
        setSelectedDependentQuestion(e)
    }

    const SelectDependentQuestionOption = (e) => {
        setSelectedDependentQuestionOption(e)
    }

    return (
        <>
            <Loader isLoading={loading} />
            <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
                <ModalHeader toggle={toggleModal}>
                    {t('Transfer Service')}
                </ModalHeader>
                <ModalBody>
                    <Card className="border-0 text-black">
                        <Card.Body>
                            <Container className="mx-0 text-white">
                                <Col sm="12" className="mb-4">
                                    <Row className="pb-3 pt-3 border-bottom-blue">
                                        <Col xs={6}>
                                            <p>Select Service</p>
                                            <Select
                                                name="service"
                                                classNamePrefix={"my-custom-react-select"}
                                                isMulti={false}
                                                placeholder={t("Please Select Service")}
                                                onChange={(e) => getQuestionByServiceID(e)}
                                                value={selectedService}
                                                options={serviceListbyFilter.map((e) => {
                                                    return {
                                                        value: e.id,
                                                        label: e.name,
                                                    };
                                                })}
                                            />
                                        </Col>
                                    </Row>
                                </Col>
                                <Col sm="12" className="my-3">
                                    <Row className="pb-3 pt-3 border-bottom-blue">
                                        <Col xs={6}>
                                            <p>Select Question</p>
                                            <Select
                                                name="service"
                                                classNamePrefix={"my-custom-react-select"}
                                                isMulti={false}
                                                placeholder={t("Please Select Question")}
                                                onChange={(e) => SelectedQuestion(e)}
                                                value={selectedQuestion}
                                                options={serviceQuestions.map((e) => {
                                                    return {
                                                        value: e.id,
                                                        label: e.question,
                                                    };
                                                })}
                                            />
                                        </Col>
                                        {
                                            questionOption.length > 0 &&
                                            <Col xs={6}>
                                                <p>Select Option</p>
                                                <Select
                                                    name="service"
                                                    classNamePrefix={"my-custom-react-select"}
                                                    isMulti={true}
                                                    placeholder={t("Please Select Option")}
                                                    onChange={(e) => SelectedOption(e)}
                                                    value={selectedQuestionOption}
                                                    options={questionOption}
                                                />
                                            </Col>
                                        }

                                        {/* {
                                        serviceQuestions.length > 0 && renderAccordion(serviceQuestions)
                                    } */}
                                    </Row>
                                </Col>
                                <Col sm="12" className="my-3">
                                    {dependentQuestions.length > 0 &&
                                        <Row className="pb-3 pt-3 border-bottom-blue">
                                            <Col xs={6}>
                                                <p>Select Dependent Question</p>
                                                <Select
                                                    name="service"
                                                    classNamePrefix={"my-custom-react-select"}
                                                    isMulti={false}
                                                    placeholder={t("Please Select Dependent Question")}
                                                    onChange={(e) => SelectDependentQuestion(e)}
                                                    value={selectedDependentQuestion}
                                                    options={dependentQuestions}
                                                />
                                            </Col>
                                            <Col xs={6}>
                                                <p>Select Dependent Option</p>
                                                <Select
                                                    name="service"
                                                    classNamePrefix={"my-custom-react-select"}
                                                    isMulti={true}
                                                    placeholder={t("Please Select Dependent Option")}
                                                    onChange={(e) => SelectDependentQuestionOption(e)}
                                                    value={selectedDependentQuestionOption}
                                                    options={dependentQuestionOption}
                                                />
                                            </Col>
                                        </Row>
                                    }
                                </Col>
                            </Container>
                        </Card.Body>
                    </Card>
                </ModalBody>
                <ModalFooter>
                    <Button variant="primary" onClick={e => add(selectedService, selectedQuestion, selectedQuestionOption, selectedDependentQuestion, selectedDependentQuestionOption)}>{t('Save')}</Button>
                </ModalFooter>
            </Modal>
        </>
    )
}

const mapStateToProps = ({ communityData, selectedLang }) => {
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        languageList: communityData.communityLanguageLinking ? communityData.communityLanguageLinking : [],
        languageId: selectedLang.languageId,
    };
};
export default connect(mapStateToProps, null)(TransferServiceModal);
