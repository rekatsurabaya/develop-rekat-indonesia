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
import API from '../../../services';
import * as URL from '../../../services/urls';
import Loader from "../../../components/loaders/loader";
import Select from "react-select";
import classnames from "classnames";
import { showAlert, successWarning } from "../../../components/core/errorhandling";

const IntiateSurveyModal = ({ UUID, isOpen, toggleModal, surveyList }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [selectedSurvey, setselectedSurvey] = useState(null);
    const [sectionList, setsectionList] = useState([]);
    const [selectedSection, setselectedSection] = useState(null);
    const [numbersFile, setnumbersFile] = useState('');
    const [channelList, setchannelList] = useState([]);
    const [selectdChannel, setselectdChannel] = useState({ label: "WhatsApp", value: "WhatsApp" });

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
        dataForm.append("languageId", 1);
        //dataForm.append("sectionId", selectedSection.value);
        //dataForm.append("surveyId", selectedSurvey.value);
        //dataForm.append("channelType", selectdChannel.value);
        // ,{ headers: { "Content-Type": "multipart/form-data" } }
        API.post(URL.broadcastBotMessage, dataForm, { headers: { "Content-Type": "multipart/form-data" } }).then(({ data }) => {
            toggleModal();
            setLoading(false);
        }).catch(e => {
            console.log(e);
            toggleModal();
            setLoading(false);
        })
    }

    const download = () => {
        let oFileDownload = API.post(URL.getSampleSurveyExcel);
        Promise.all([oFileDownload]).then(([downloadurl]) => {
            let excelContent = downloadurl.data.data.fileData;
            const fileBlob = new Blob(
                [base64ToUint8Array(excelContent)],
                { type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" }
            );

            let objectURL = URL.createObjectURL(fileBlob);
            const exportLinkElement = document.createElement('a');
            exportLinkElement.hidden = true;
            exportLinkElement.download = "Sample_Download_" + new Date().toLocaleString() + ".xlsx";
            exportLinkElement.href = objectURL;
            exportLinkElement.text = "downloading...";

            document.body.appendChild(exportLinkElement);
            exportLinkElement.click();

            URL.revokeObjectURL(objectURL);
            exportLinkElement.remove();
        }).catch(e => {
            showAlert();
        });
    }

    // Function to convert base 64 API into string
    const base64ToUint8Array = (string) => {
        let raw = window.atob(string);
        let rawLength = raw.length;
        let array = new Uint8Array(new ArrayBuffer(rawLength));
        for (var i = 0; i < rawLength; i += 1) {
            array[i] = raw.charCodeAt(i);
        }
        return array;
    };

    return (
        <>
            <Loader isLoading={loading} />
            <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
                <ModalHeader toggle={toggleModal}>
                    {t('Initiate User Onboarding')}

                    <Button
                        variant="primary"
                        onClick={toggleModal}
                    >
                        <i className=" fa fa-window-close "></i>
                    </Button>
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
                                        isDisabled={true}
                                    />
                                </Form.Group>
                            </Col>
                        </Row>
                        {/* <Row>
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
                        </Row> */}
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
                                    <Button variant="link" onClick={e => download()}>{t('Download Sample file')}</Button>
                                </Form.Group>
                            </Col>
                        </Row>
                    </Container>
                </ModalBody>
                <ModalFooter>
                    {/* disabled={!(numbersFile && selectedSection && selectedSurvey && selectdChannel)}  */}
                    <Button variant="primary" onClick={handlesubmit}>{t('Submit')}</Button>
                    <Button variant="danger" onClick={toggleModal}>{t('Cancel')}</Button>
                </ModalFooter>
            </Modal>
        </>
    )
}

const mapStateToProps = ({ communityData }) => {
    console.log(communityData)
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        languageList: communityData.communityLanguageLinking ? communityData.communityLanguageLinking : []
    };
};
export default connect(mapStateToProps, null)(IntiateSurveyModal);
