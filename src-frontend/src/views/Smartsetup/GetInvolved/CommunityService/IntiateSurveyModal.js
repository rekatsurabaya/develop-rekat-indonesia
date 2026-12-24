import React, { useEffect, useState } from 'react';
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { Container, Card, Button, Row, Col, InputGroup, Form, Accordion, Badge } from "react-bootstrap";
import {
    Modal,
    ModalHeader,
    ModalBody,
    ModalFooter,
    Input
} from "reactstrap";
import API from '../../../../services';
import * as URL from '../../../../services/urls';
import Loader from "../../../../components/loaders/loader";
import Select from "react-select";
import classnames from "classnames";
import { showAlert, successWarning } from "../../../../components/core/errorhandling";

const IntiateSurveyModal = ({ UUID, isOpen, toggleModal, surveyList }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [selectedSurvey, setselectedSurvey] = useState(null);
    const [sectionList, setsectionList] = useState([]);
    const [selectedSection, setselectedSection] = useState(null);
    const [numbersFile, setnumbersFile] = useState('');
    const [channelList, setchannelList] = useState([]);
    const [selectdChannel, setselectdChannel] = useState(null);

    const ecxcelUrl = `${URL.baseUrl}/excel/customerSurveys.xlsx`;

    useEffect(() => {
        let oRequest = {
            communityId: UUID
        }
        API.post(URL.getCommunityChannelConfiguration, oRequest).then(({ data }) => {
            let { vasConfigDetails, channelDetails } = data.data ? data.data : {}, aData = [];

            if (channelDetails && Array.isArray(channelDetails)) {
                let oFilter = channelDetails.filter(({ channelName }) => channelName.toLowerCase() === 'whatsapp')[0];
                if (oFilter) {
                    aData.push({ label: 'WhatsApp', value: 'WHATSAPP' });
                }
            }
            if (vasConfigDetails && Array.isArray(vasConfigDetails)) {
                let oFilter = vasConfigDetails.filter(({ serviceType }) => serviceType.toLowerCase() === 'ivr')[0];
                if (oFilter) {
                    aData.push({ label: 'IVR', value: 'IVR' });
                }
            }
            setchannelList(aData);
            setLoading(false);
        }).catch(e => {
            setLoading(false);
        });
    }, [])

    useEffect(() => {
        if (selectedSurvey) {
            setLoading(true);
            let oRequest = {
                communityId: UUID,
                languageId: 1,
                surveyId: selectedSurvey.value,
                type: 'dashboard'
            };
            API.post(URL.getSectionBySurveyId, oRequest).then(({ data }) => {
                setsectionList(data.data ? data.data : [])
                setLoading(false);
            }).catch(e => {
                setLoading(false);
            });
        }

    }, [selectedSurvey])

    const handleNumbersFile = ({ target }) => {
        let oFile = target.files[0];
        setnumbersFile(oFile);
    }


    const handlesubmit = () => {
        setLoading(true);
        const dataForm = new FormData();
        dataForm.append("communityId", UUID);
        dataForm.append("file", numbersFile);
        dataForm.append("sectionId", selectedSection.value);
        dataForm.append("surveyId", selectedSurvey.value);
        dataForm.append("channelType", selectdChannel.value);
        API.post(URL.broadcastUploadSurveys, dataForm, { headers: { "Content-Type": "multipart/form-data" } }).then(({ data }) => {
            toggleModal();
            setLoading(false);
        }).catch(e => {
            console.log(e);
            toggleModal();
            setLoading(false);
        })
    }


    return (
        <>
            <Loader isLoading={loading} />
            <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
                <ModalHeader toggle={toggleModal}>
                    {t('Initiate Survey')}
                </ModalHeader>
                <ModalBody>
                    <Container >
                        <Row>
                            <Col sm="6">
                                <Form.Group>
                                    <Form.Label>{t('Channel Selection')}</Form.Label>
                                    <Select
                                        name="channelSelection"
                                        classNamePrefix={"my-custom-react-select"}
                                        placeholder={t("Please select Channel")}
                                        onChange={(e) => setselectdChannel(e)}
                                        value={selectdChannel}
                                        // isMulti={true}
                                        options={channelList}
                                    // isDisabled ={true}
                                    />
                                </Form.Group>
                            </Col>
                        </Row>
                        <Row>
                            <Col sm="6">
                                <Form.Group>
                                    <Form.Label>{t('Surveys')}</Form.Label>
                                    <Select
                                        name="survey"
                                        classNamePrefix={"my-custom-react-select"}
                                        placeholder={t("Please select Survey")}
                                        onChange={(e) => setselectedSurvey(e)}
                                        value={selectedSurvey}
                                        options={surveyList.map(({ name, id }) => {
                                            return {
                                                value: id,
                                                label: name,
                                            };
                                        })}
                                    />
                                </Form.Group>
                            </Col>
                            <Col sm="6">
                                <Form.Group>
                                    <Form.Label>{t('Section')}</Form.Label>
                                    <Select
                                        name="section"
                                        classNamePrefix={"my-custom-react-select"}
                                        placeholder={t("Please select section")}
                                        onChange={(e) => setselectedSection(e)}
                                        value={selectedSection}
                                        options={sectionList.map(({ name, id }) => {
                                            return {
                                                value: id,
                                                label: name,
                                            };
                                        })}
                                    />

                                </Form.Group>
                            </Col>
                        </Row>
                        <Row>
                            <Col sm="3">
                                <Form.Group>
                                    <Form.Label>{t('Upload Numbers')}</Form.Label>
                                    <Input
                                        type="file"
                                        name="resolutionprotocol"
                                        className="communityLogo_fileupload form-control-file"
                                        accept=".xls, .xlsx"
                                        onChange={handleNumbersFile}
                                    />
                                    <Button variant="link" onClick={e => setnumbersFile('')}>{t('Clear')}</Button>
                                    <Button variant="link" onClick={e => window.open(ecxcelUrl)}>{t('Download Sample file')}</Button>
                                </Form.Group>
                            </Col>
                        </Row>
                    </Container>
                </ModalBody>
                <ModalFooter>
                    <Button disabled={!(numbersFile && selectedSection && selectedSurvey && selectdChannel)} variant="primary" onClick={handlesubmit}>{t('Submit')}</Button>
                    <Button variant="danger" onClick={toggleModal}>{t('Cancel')}</Button>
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
export default connect(mapStateToProps, null)(IntiateSurveyModal);
