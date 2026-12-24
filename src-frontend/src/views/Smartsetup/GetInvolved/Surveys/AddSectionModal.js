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
import InputComponent from '../../../../components/Custom/InputComponent';

const AddSectionModal = ({ languageList, isOpen, toggleModal, addSection, currentSection, editSection, optionWeightageEnable }) => {
    const [t] = useTranslation();
    const [activeTab, setactiveTab] = useState(1);
    const [SectionData, setSectionData] = useState({});
    const [isWeightageEnabled, setisWeightageEnabled] = useState(false);

    useEffect(() => {
        if (currentSection) {
            let oSurvey = {}
            currentSection.forEach(({ languageId, name, description, sectionScoreFlag }) => {
                oSurvey[languageId] = { name, description, sectionScoreFlag }
                setisWeightageEnabled(sectionScoreFlag);
            });
            setSectionData(oSurvey);
        }
    }, [currentSection])

    const handleInputChange = (p_val, p_name, p_id) => {
        let oData = { ...SectionData };
        if (!oData[p_id]) {
            oData[p_id] = {}
        }
        oData[p_id][p_name] = p_val;
        setSectionData(oData);
    }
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
        return languageList.map(({ languageName, languageId }) => {
            return (
                <TabPane tabId={languageId} key={`tabpane-${languageId}`}>
                    <Form.Group>
                        <Form.Label>
                            {t('Section Name')}
                        </Form.Label>
                        <InputComponent
                            onChange={({ target }) => handleInputChange(target.value, 'name', languageId)}
                            value={SectionData[languageId] ? SectionData[languageId].name : ''}
                        />
                    </Form.Group>
                    <Form.Group >
                        <Form.Label>
                            {t('Section Description')}
                        </Form.Label>
                        <InputComponent
                            onChange={({ target }) => handleInputChange(target.value, 'description', languageId)}
                            value={SectionData[languageId] ? SectionData[languageId].description : ''}
                        />
                    </Form.Group>
                </TabPane>
            );
        });
    }

    return (
        <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
            <ModalHeader toggle={toggleModal}>
                {t('Add Section')}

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
                        {/* {!optionWeightageEnable &&
                            <>
                                <div className="my-2">
                                    <Form.Check
                                        disabled
                                        type="checkbox"
                                        id='is_weightage_checkbox'
                                    >
                                        <Form.Check.Input type="checkbox" checked={isWeightageEnabled} onChange={({ target }) => setisWeightageEnabled(target.checked)} />
                                        <Form.Check.Label>{t('Enable Weightage for Section')}</Form.Check.Label>
                                    </Form.Check>
                                </div>
                            </>
                        } */}
                        <Nav tabs>
                            {computeNavLinks()}
                        </Nav>
                        <TabContent activeTab={activeTab}>{computeTabPane()}</TabContent>
                    </Card.Body>
                </Card>
            </ModalBody>
            <ModalFooter>
                {
                    currentSection ?
                        <Button variant="primary" onClick={e => editSection(SectionData)}>{t('Save')}</Button>
                        :
                        <Button variant="primary" onClick={e => addSection(SectionData)}>{t('Add')}</Button>
                }
            </ModalFooter>
        </Modal>
    )
}

const mapStateToProps = ({ communityData }) => {
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        languageList: communityData.communityLanguageLinking ? communityData.communityLanguageLinking : []
    };
};
export default connect(mapStateToProps, null)(AddSectionModal);
