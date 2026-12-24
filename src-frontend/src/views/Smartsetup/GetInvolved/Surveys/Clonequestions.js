import React,{useState,useEffect} from 'react'
import {Row, Col,Accordion,Card ,Form} from "react-bootstrap";
import { connect } from "react-redux";
import Select from "react-select";
import { useTranslation } from "react-i18next";
import API from '../../../../services';
import * as URL from '../../../../services/urls';
import Loader from "../../../../components/loaders/loader";
import InputComponent from '../../../../components/Custom/InputComponent';
const Clonequestions = ({communityList,currentList,languageId,UUID,updateQuestionClone}) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(false);
    const [selectedCommunity,setSelectedCommunity] = useState(null);
    const [selectedSurvey,setselectedSurvey] = useState(null);
    const [surveyList,setsurveyList] = useState([]);
    const [surveySections,setsurveySections] = useState(null);
    const [selectedSection,setselectedSection] = useState(null);
    const [currentSections,setcurrentSections] = useState([]);
    const [dataStore,setdataStore] = useState(null);

    useEffect(() =>{
        if(selectedSurvey){
            setLoading(true);
            let oRequest = {
                communityId: UUID,
                languageId: languageId,
                surveyId: selectedSurvey.value,
                type: 'dashboard'
            };
            
            API.post(URL.getSectionBySurveyId, oRequest).then(({ data }) => {
                setcurrentSections(data.data ? data.data : [])
                setLoading(false);
            });
        }
    },[UUID,selectedSurvey,languageId])

    useEffect(() =>{
        if(selectedCommunity){
            setLoading(true);
            let oRequest = {
                communityId: selectedCommunity.value,
                languageId: languageId,
                type: "dashboard"
            };
            API.post(URL.getSurveyByCommunityId, oRequest).then(({ data }) => {
                let aSurveys = data.data ? data.data : [];
                setsurveyList(aSurveys)
                setLoading(false);
            });
        }
    },[selectedCommunity,languageId]);

    const loadSections = (e) => {
        e.stopPropagation();
        let oData = e.target.dataset;
        if (surveySections === null || !surveySections[oData.id]) {
            setLoading(true);
            let oRequest = {
                communityId: selectedCommunity.value,
                languageId: languageId,
                surveyId: oData.id,
                type: 'dashboard'
            };
            API.post(URL.getSectionBySurveyId, oRequest).then(({ data }) => {
                let oSec = surveySections;
                if (!surveySections) {
                    oSec = {}
                }
                oSec[oData.id] = data.data ? data.data : [];
                setsurveySections(oSec);
                setLoading(false);
            });
        }
    }

    const loadQuestions = (e) => {
        e.stopPropagation();
        setLoading(true);
        let oData = e.target.dataset;
        let oRequest = {
            communityId: selectedCommunity.value,
            languageId: 1,
            sectionId: oData.id,
            surveyId: oData.surveyid,
        };
        API.post(URL.getSurveyQuestionsForDashboard, oRequest).then(({ data }) => {
            let aQuestion = data.data ? data.data : [], oStore = surveySections;
            oStore[oData.surveyid].forEach(elem => {
                if (elem.id === oData.id * 1) {
                    elem.questions = aQuestion.map(question => {
                        return question.questionnaire[0]
                    })
                }
            });
            setsurveySections(oStore);
            setLoading(false);
        });
    }

    const handleQuestionCheck = (p_evt,p_qId,p_secId,p_survey_d) =>{
        p_evt.stopPropagation();
        let {target} = p_evt,
            sCommunityId = selectedCommunity.value,
            oStore = dataStore ? Object.assign({},dataStore) : dataStore;
        if(!oStore){
            oStore = {}
        }
        if(!oStore[sCommunityId]){
            oStore[sCommunityId] = {}
        }
        if(!oStore[sCommunityId][p_survey_d]){
            oStore[sCommunityId][p_survey_d] = {}
        }
        if(!oStore[sCommunityId][p_survey_d][p_secId]){
            oStore[sCommunityId][p_survey_d][p_secId] = []
        }
        if(target.checked){
            oStore[sCommunityId][p_survey_d][p_secId].push(p_qId)
        }else{
            let nIndex = oStore[sCommunityId][p_survey_d][p_secId].indexOf(p_qId);
            oStore[sCommunityId][p_survey_d][p_secId].splice(nIndex,1);
            if(oStore[sCommunityId][p_survey_d][p_secId].length === 0){
                delete oStore[sCommunityId][p_survey_d][p_secId];
            }
        }
        updateQuestionClone(oStore,selectedSurvey,selectedSection);
        setdataStore(oStore);
    }

    const renderQuestions = (p_data, p_id, p_surveyID, p_isDep, p_parent) => {

        let questions = [],sCommunityId = selectedCommunity.value;
        if (p_isDep) {
            questions = p_data
        } else {
            questions = p_data.questions;
        }
        let oAccord = [];
        if (questions) {
            oAccord = questions.map((surveyQ, index) => {
                let { dependentQuestionsList, id, question, type, isActive , optionMap } = surveyQ,
                    aOptions = optionMap ? Object.keys(optionMap) : [];

                return (
                    <Card key={`${type}~${id}`}>
                        <Accordion.Toggle
                            as={Card.Header}
                            eventKey={`${type}~${id}`}
                            data-id={`${type}~${id}`}
                        >
                            {question}
                            <div className="float-right">
                                <Form.Check
                                    type="checkbox"
                                    id={`checkbox~question~${id}`}
                                    custom
                                    onClick ={e => e.stopPropagation()} 
                                >
                                    <Form.Check.Input 
                                        checked={dataStore && dataStore[sCommunityId] && dataStore[sCommunityId][p_surveyID] 
                                            && dataStore[sCommunityId][p_surveyID][p_id] && dataStore[sCommunityId][p_surveyID][p_id].indexOf(id) > -1}
                                        type="checkbox" onClick ={e => e.stopPropagation()} 
                                        onChange={(e) => handleQuestionCheck(e,id,p_id,p_surveyID)}
                                    />
                                    <Form.Check.Label onClick ={e => e.stopPropagation()} >{t('')}</Form.Check.Label>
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

            })
        }
        return <Accordion key={`question${p_id}`}>{oAccord}</Accordion>;
    }

    const renderAccordion = () => {
        let oAccord = surveyList.map((e, index) => {
            let { name, sequenceId, id, description, isActive } = e;
            return (
                <Card key={id}>
                    <Accordion.Toggle
                        as={Card.Header}
                        eventKey={id}
                        onClick={loadSections}
                        data-id={id}
                    >
                        {name}
                        <div className="float-right">
                            

                        </div>
                    </Accordion.Toggle>
                    <Accordion.Collapse eventKey={id} data-id={id}>
                        <Card.Body>
                            <div className="my-3">
                            {
                                    (surveySections && surveySections[id] && surveySections[id].length > 0) ?
                                        surveySections[id].map((e, p_index) => {
                                            let { name, description, id, surveyId, isActive } = e;
                                            return (
                                                <Accordion key={id}>
                                                    <Card key={id}>
                                                        <Accordion.Toggle
                                                            as={Card.Header}
                                                            eventKey={id}
                                                            onClick={loadQuestions}
                                                            data-surveyid={surveyId}
                                                            data-id={id}
                                                        >
                                                            {name}
                                                            <div className="float-right">
                                                               

                                                            </div>
                                                        </Accordion.Toggle>
                                                        <Accordion.Collapse eventKey={id} data-id={id}>
                                                            <Card.Body>
                                                                <div className="my-3">
                                                                    {
                                                                        renderQuestions(surveySections[surveyId][p_index], id, surveyId)
                                                                    }
                                                                </div>
                                                            </Card.Body>
                                                        </Accordion.Collapse>
                                                    </Card>
                                                </Accordion>
                                            )
                                        })
                                        :
                                        <div className="my-2 text-white">
                                            <strong>{t('Section not found')}</strong>
                                        </div>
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
                    {
                        <Select
                            name="serviceClone"
                            styles={{
                                menu: provided => ({ ...provided, zIndex: 9999 })
                            }}
                            placeholder={t("Select Survey to Clone")}
                            value={selectedSurvey}
                            onChange={(e) => setselectedSurvey(e)}
                            options={currentList.map(({ id, name }) => {
                                return {
                                    value: id,
                                    label: name
                                }
                            })}
                        />
                    }
                </Col>
                <Col md="6">
                    {
                        <Select
                            name="sections"
                            styles={{
                                menu: provided => ({ ...provided, zIndex: 9999 })
                            }}
                            placeholder={t("Select Section")}
                            value={selectedSection}
                            onChange={(e) => setselectedSection(e)}
                            options={currentSections.map(({ id, name }) => {
                                return {
                                    value: id,
                                    label: name
                                }
                            })}
                        />
                    }
                </Col>
                <Col md="12" className="my-3">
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
                        surveyList.length > 0 ? renderAccordion() :
                        <div className="my-2 text-white">
                            <strong>{t('Surveys not found')}</strong>
                        </div>
                    }
                </Col>
            </Row>
        </>
    )
}
const mapStateToProps = ({ communityData,selectedLang }) => {
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        languageId: selectedLang.languageId
    };
};
export default connect(mapStateToProps, null)(Clonequestions);
