import React, { useState, useEffect } from 'react';
import { Modal, ModalBody, ModalHeader, ModalFooter, Dropdown, DropdownToggle, DropdownMenu, DropdownItem } from 'reactstrap';
import { connect } from 'react-redux';
import { Card, Button, Row, Col, Form } from "react-bootstrap";
import { useTranslation } from 'react-i18next'
import { CKEditor } from '@ckeditor/ckeditor5-react';
import ClassicEditor from '@ckeditor/ckeditor5-build-classic';
import API from '../../../services';
import * as URL from '../../../services/urls';
import Loader from "../../../components/loaders/loader";
import Select from "react-select";
import TextArea from '../../../components/Custom/TextArea';
const ConfigurationModal = ({ mobileSection, isOpen, handleModal, currentNode, isEdit, UUID, toggleModal, selectedLanguage }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(false);
    const [mobileSectionList, setMobileList] = useState([]);
    const [selectedComponent, setSelectedComponent] = useState([]);
    const [freeText, setFreeTextValue] = useState([]);
    const [phrases, setPhrasesValue] = useState([]);
    const [talkBackBasedOnQuestions, setTalkBackQuestionValue] = useState([]);
    const [editId, setEditId] = useState(0)
    const [language, setSelectedLanguage] = useState(0)

    useEffect(() => {
        if (isEdit && currentNode) {
            setFreeTextValue(currentNode.freeText)
            setEditId(currentNode.id)

            let components = [];
            mobileSection.filter(function (obj) {
                if (obj.isactive && obj.visible) {
                    components.push(obj)
                } else if ((obj.childs) || [].length > 0) {
                    obj.childs.filter(function (val) {
                        if (val.isactive && val.visible) {
                            components.push(val)
                        }
                    });
                }
            });
            let aFinalList = components.map(e => {
                return {
                    value: e.componentId,
                    label: e.label,
                    ...e
                }
            })

            setMobileList(aFinalList);
            var result = aFinalList.find(obj => {
                return obj.value === currentNode.componentId
            })
            setSelectedComponent(result)
            let phrs = currentNode.phrases.join("|")
            setPhrasesValue(phrs)
            setTalkBackQuestionValue(JSON.stringify(currentNode.talkBackBasedOnQuestions))
            let lang = selectedLanguage.filter(function (obj) {
                return obj.languageId === currentNode.languageId;
            });
            if (lang.length > -1) {
                setSelectedLanguage(lang[0]);
            }
        } else {

            let components = [];
            mobileSection.filter(function (obj) {
                if (obj.isactive && obj.visible) {
                    components.push(obj)
                } else if ((obj.childs) || [].length > 0) {
                    obj.childs.filter(function (val) {
                        if (val.isactive && val.visible) {
                            components.push(val)
                        }
                    });
                }
            });
            let aFinalList = components.map(e => {
                return {
                    value: e.componentId,
                    label: e.label,
                    ...e
                }
            })

            setMobileList(aFinalList);
        }

    }, [isEdit, currentNode])

    const setcomponent = (e) => {
        setSelectedComponent(e)
    }

    const setFreeText = (e) => {
        setFreeTextValue(e)
    }

    const setPhrases = (e) => {
        setPhrasesValue(e)
    }

    const setTalkBackQuestion = (e) => {
        setTalkBackQuestionValue(e)
    }

    const onSubmit = () => {
        let phrasesSplit = phrases.split('|')
        let oRequest = {
            id: editId,
            communityId: UUID,
            componentId: selectedComponent.componentId,
            componentName: selectedComponent.label,
            freeText: freeText,
            phrases: phrasesSplit,
            talkBackBasedOnQuestions: JSON.parse(talkBackBasedOnQuestions),
            languageId: language.languageId
        }
        handleModal(oRequest);
    }

    return (<>
        <Loader isLoading={loading} />
        <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
            <ModalHeader toggle={toggleModal}>
                {isEdit ? t('Edit') : t('Add')}
                <Button
                    variant="primary"
                    onClick={() => toggleModal(false)}
                >
                    <i className=" fa fa-window-close "></i>
                </Button>
            </ModalHeader>
            <ModalBody>
                <Card className="border-0 text-black">
                    <Card.Body>
                        <div className="row">
                            <div className="col-12 col-md-6">
                                <div className="form-group">
                                    <Form.Label>
                                        {t('Select Component')}
                                    </Form.Label>
                                    <Select
                                        isMulti={false}
                                        name="components"
                                        value={selectedComponent}
                                        onChange={e => setcomponent(e)}
                                        options={mobileSectionList}
                                    />
                                </div>
                            </div>
                            <div className="col-12 col-md-6">
                                <div className="form-group">
                                    <Form.Label>
                                        {t('Select Language')}
                                    </Form.Label>
                                    <Select
                                        isMulti={false}
                                        name="language"
                                        value={language}
                                        onChange={e => setSelectedLanguage(e)}
                                        options={selectedLanguage}
                                    />
                                </div>
                            </div>
                            <div className="col-12">
                                <div className="form-group">
                                    <label className="control-label">{t('Voice Command')}</label>
                                    <TextArea type="text"
                                        name="freeText"
                                        placeholder={t("Enter Voice Command")}
                                        className="form-control"
                                        value={freeText}
                                        onChange={({ target }) => setFreeText(target.value)}
                                    />
                                </div>
                            </div>
                            <div className="col-12">
                                <div className="form-group">
                                    <label className="control-label">{t('Component Synonyms')}</label>
                                    <TextArea type="text"
                                        name="phrases"
                                        placeholder={t("Enter Component Synonyms")}
                                        className="form-control"
                                        value={phrases}
                                        onChange={({ target }) => setPhrases(target.value)}
                                    />
                                    <p className="text-danger">{t("Add pipe(|) separated value")}</p>
                                </div>
                            </div>
                            <div className="col-12">
                                <div className="form-group">
                                    <label className="control-label">{t('Configure Bot Response (Voice)')}</label>
                                    <TextArea type="text"
                                        name="talkBackBasedOnQuestions"
                                        placeholder={t("Enter Talk Configure Bot Response (Voice)")}
                                        className="form-control"
                                        value={talkBackBasedOnQuestions}
                                        onChange={({ target }) => setTalkBackQuestion(target.value)}
                                    />
                                    <span className="text-danger">{t("Enter valid Json format")}</span>
                                    <span className="text-danger pl-5
                                    "><a href={require("./jsonfile.txt")} download={t("JSON format file")}>{t("Download Json format file")}</a></span>
                                </div>
                            </div>
                        </div>
                    </Card.Body>
                </Card>
            </ModalBody>
            <ModalFooter>
                <Button variant="danger" onClick={toggleModal}>{t('Cancel')}</Button>
                <Button variant="primary" onClick={onSubmit}>{isEdit ? t('Save') : t('Add')}</Button>
            </ModalFooter>
        </Modal>
    </>
    )
}

const mapStateToProps = ({ communityData }) => {
    return { mobileSection: communityData.componentList.mobileSections }
}

export default connect(mapStateToProps, null)(ConfigurationModal);