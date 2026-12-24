import React, { useEffect, useState } from 'react';
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { Card, Button, Row, Col, InputGroup, Form } from "react-bootstrap";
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
import Loader from "../../../../components/loaders/loader";
import LegendCom from '../LegendCom';

const AddLegendModal = ({ UUID, languageList, isOpen, toggleModal, addLegend, currentLegend, legendToEdit }) => {
    const [t] = useTranslation();
    const [activeTab, setactiveTab] = useState(1);
    const [loading, setLoading] = useState(false);
    const [surveyId, setSurveyId] = useState(0)
    const [selectedLegends, setSelectedLegends] = useState([{ range: "", message: "", language: 1 }]);

    useEffect(() => {
        if (currentLegend) {
            let aLegend = [];
            legendToEdit.forEach(({ languageId, legends }) => {
                let legendKey = Object.keys(legends);
                legendKey.forEach(element => {
                    aLegend.push({ range: legends[element], message: element, language: languageId })
                });
            });
            setSelectedLegends(aLegend);
            let { id } = currentLegend;
            setSurveyId(id);
        }
    }, [currentLegend])


    const computeNavLinks = () => {
        return languageList.map(({ languageName, languageId }) => {
            return (
                <NavItem key={languageId}>
                    <NavLink
                        onClick={() => setactiveTab(languageId)}
                        className={`${activeTab === languageId ? "active" : ""}`}
                    >
                        {t(languageName)}
                    </NavLink>
                </NavItem>
            );
        });
    }

    const computeTabPane = () => {
        return languageList.map(({ languageName, languageId }, index) => {
            return (
                <TabPane tabId={languageId} key={`tabpane-${languageId}`}>
                    <LegendCom
                        langId={languageId}
                        selectedLegends={selectedLegends}
                        onAddLegend={addRange}
                        removeFormFields={removeFormFields}
                        handleChange={handleChange}
                    />
                </TabPane>
            );
        });
    }

    const addRange = (p_lang, p_index) => {
        setSelectedLegends([...selectedLegends, { range: "", message: "", language: activeTab }])
    }

    let removeFormFields = (i) => {
        let newFormValues = [...selectedLegends];
        newFormValues.splice(i, 1);
        setSelectedLegends(newFormValues)
    }

    let handleChange = (i, e, langId) => {
        let newFormValues = [...selectedLegends];
        newFormValues[i][e.target.name] = e.target.value;
        setSelectedLegends(newFormValues);
    }

    return (
        <>
            <Loader isLoading={loading} />
            <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
                <ModalHeader toggle={toggleModal}>
                    {t('Add Legend')}
                </ModalHeader>
                <ModalBody>
                    <Card className="border-0 text-black">
                        <Card.Body>
                            <Nav tabs>
                                {computeNavLinks()}
                            </Nav>
                            <TabContent activeTab={activeTab}>{computeTabPane()}</TabContent>
                        </Card.Body>
                    </Card>
                </ModalBody>
                <ModalFooter>
                    <Button variant="primary" onClick={e => addLegend(selectedLegends, surveyId, activeTab)}>{t('Add')}</Button>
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
export default connect(mapStateToProps, null)(AddLegendModal);
