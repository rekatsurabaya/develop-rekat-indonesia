import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { Card, Button, Row, Col, Form } from "react-bootstrap";
import {
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  CustomInput,
} from "reactstrap";
import Select from "react-select";
import * as URL from "../../../../services/urls";
import API from "../../../../services";
import Loader from "../../../../components/loaders/loader";
import {
  showAlert,
  successAlert,
} from "../../../../components/core/errorhandling";
import InputComponent from "../../../../components/Custom/InputComponent";
import Responsesubmit from "./Responsesubmit";
import Communitymangstatus from "./Communitymangstatus";
import Tabs from "react-bootstrap/Tabs";
import Tab from "react-bootstrap/Tab";
import AdditionSupportnCatsModal from "./AdditionSupportnCatsModal";
import EvidenceConfigurationSubmit from "./EvidenceConfigurationSubmit";
import OptionLabel from "./Optionlabel";

const AdditionalConfModal = ({ UUID, languageId, isOpen, toggleModal }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [serviceOptions, setserviceOptions] = useState([]);
  const [timeOptions, settimeOptions] = useState([]);
  const [timeString, settimeString] = useState("");
  const [timeActive, settimeActive] = useState(false);
  const [assistedmodelActive, setassistedmodelActive] = useState(false);
  const [timeUnit, settimeUnit] = useState(null);
  const [services, setservices] = useState([]);
  const [supportcatsModal, setsupportcatsModal] = useState(false);
  const [audioCapture, setAudioCapture] = useState(false);
  const [cameraCapture, setCameraCapture] = useState(false);
  const [imageCapture, setImageCapture] = useState(false);
  const [videoCapture, setVideoCapture] = useState(false);
  const [tabKey, settabKey] = useState("services_config");

  useEffect(() => {
    let oRequest = {
        communityId: UUID,
        languageId: languageId,
      },
      oServicesRequest = API.post(URL.getServiceByCommunityId, oRequest),
      oTimeCOnfRequest = API.post(URL.getMasterConfiguarationTimeList),
      oAssistedRequest = API.post(URL.getAssistedModelFlag, {
        communityId: UUID,
      }),
      oServiceListRequest = { communityId: UUID, languageId: languageId },
      oData = API.post(URL.getServiceEvidenceCaptureFlags, oServiceListRequest);
    Promise.all([oServicesRequest, oTimeCOnfRequest, oAssistedRequest])
      .then(([oService, oTime, oAssistedData]) => {
        let aServices = oService.data.data ? oService.data.data : [],
          aTime = oTime.data.data ? oTime.data.data : [],
          aAssissted = oAssistedData.data.data ? oAssistedData.data.data : [];
        // acats = data.data.data ? data.data.data : [];

        // setImageCapture(acats.isImageCapture);
        // setVideoCapture(acats.isVideoCapture);
        // setCameraCapture(acats.isCameraCapture);
        // setAudioCapture(acats.isAudioCapture)
        setassistedmodelActive(oAssistedData.data.data);
        setserviceOptions(
          aServices.map((e) => {
            return {
              value: e.id,
              label: e.name,
            };
          })
        );
        settimeOptions(
          aTime.map((e) => {
            return {
              value: e.unit,
              label: e.unit,
            };
          })
        );
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
        setLoading(false);
      });
  }, [UUID]);

  const handleSubmit = () => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      isResponseLock: timeActive,
      enableAssistedModelFlag: assistedmodelActive,
      // languageId:languageId,
      serviceIds: services.map(({ value }) => value),
      timeUnit: timeUnit ? timeUnit.value : "",
      timeValue: timeString * 1,
      isAudioCapture: audioCapture,
      isCameraCapture: cameraCapture,
      isImageCapture: imageCapture,
      isVideoCapture: videoCapture,
    };

    API.post(URL.setConfiguarationForService, oRequest)
      .then(() => {
        successAlert(t("Additional Configurations Saved"), () => {
          toggleModal();
        });
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
        setLoading(false);
      });
  };

  const toggleAdditionSupportCastModal = () => {
    setsupportcatsModal((prev) => !prev);
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Modal isOpen={isOpen} toggle={toggleModal} size="xl">
        <ModalHeader toggle={toggleModal}>
          {t("Additional Configuration")}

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
              <Tabs
                defaultActiveKey={tabKey}
                id="uncontrolled-tab-example"
                className="getInvolveTabs"
                onSelect={(k) => settabKey(k)}
              >
                <Tab eventKey="services_config" title="Services Configuration">
                  <Row className="text-white">
                    <Col sm="6">
                      <Form.Group>
                        <Form.Label>{t("Services")}</Form.Label>
                        <Select
                          isMulti={true}
                          name="services"
                          value={services}
                          placeholder={t("Select services")}
                          onChange={(e) => setservices(e)}
                          options={serviceOptions}
                        />
                      </Form.Group>
                    </Col>
                    <Col>
                      <Form.Group>
                        <Form.Label>{t("Response Lock")}</Form.Label>
                        <CustomInput
                          type="switch"
                          id="customeSwitch"
                          name="toggle"
                          checked={timeActive}
                          onChange={() => settimeActive((prev) => !prev)}
                        />
                      </Form.Group>
                    </Col>
                  </Row>
                  <Row className="text-white">
                    <Col>
                      <Form.Group>
                        <Form.Label>{t("Time Value")}</Form.Label>
                        <InputComponent
                          type="number"
                          value={timeString}
                          onChange={({ target }) => settimeString(target.value)}
                          placeholder={t("Enter time value")}
                        />
                      </Form.Group>
                    </Col>
                    <Col>
                      <Form.Group>
                        <Form.Label>{t("Time Unit")}</Form.Label>
                        <Select
                          name="timeunit"
                          value={timeUnit}
                          onChange={(e) => settimeUnit(e)}
                          options={timeOptions}
                          placeholder={t("Select time unit")}
                        />
                      </Form.Group>
                    </Col>
                  </Row>
                  <Row>
                    <Col>
                      <Form.Group>
                        <Form.Label>{t("Enable Assisted Model")}</Form.Label>
                        <CustomInput
                          type="switch"
                          id="customeSwitch1"
                          name="toggle"
                          checked={assistedmodelActive}
                          onChange={() =>
                            setassistedmodelActive((prev) => !prev)
                          }
                        />
                      </Form.Group>
                    </Col>
                  </Row>
                  <Row className="text-white">
                    <Col>
                      <Form.Group>
                        <Form.Label className="pr-4">
                          {t("Enable Image Capture")}
                        </Form.Label>
                        <CustomInput
                          type="switch"
                          id="customeSwitchImage"
                          name="toggle"
                          checked={imageCapture}
                          onChange={() => setImageCapture((prev) => !prev)}
                        />
                      </Form.Group>
                    </Col>
                  </Row>
                  <Row>
                    <Col>
                      <Form.Group>
                        <Form.Label className="pr-4">
                          {t("Enable Video Capture")}
                        </Form.Label>
                        <CustomInput
                          type="switch"
                          id="customeSwitchVideo"
                          name="toggle"
                          checked={videoCapture}
                          onChange={() => setVideoCapture((prev) => !prev)}
                        />
                      </Form.Group>
                    </Col>
                  </Row>
                  <Row>
                    <Col>
                      <Form.Group>
                        <Form.Label className="pr-4">
                          {t("Enable Audio Capture")}
                        </Form.Label>
                        <CustomInput
                          type="switch"
                          id="customeSwitchAudio"
                          name="toggle"
                          checked={audioCapture}
                          onChange={() => setAudioCapture((prev) => !prev)}
                        />
                      </Form.Group>
                    </Col>
                  </Row>
                  <Row>
                    <Col>
                      <Form.Group>
                        <Form.Label className="pr-4">
                          {t("Enable Camera Capture")}
                        </Form.Label>
                        <CustomInput
                          type="switch"
                          id="customeSwitchCamera"
                          name="toggle"
                          checked={cameraCapture}
                          onChange={() => setCameraCapture((prev) => !prev)}
                        />
                      </Form.Group>
                    </Col>
                  </Row>
                  <hr />
                  <Row>
                    <Col>
                      <div className="d-flex justify-content-end">
                        <Button variant="primary" onClick={handleSubmit}>
                          {t("Save")}
                        </Button>
                      </div>
                    </Col>
                  </Row>
                </Tab>
                <Tab
                  eventKey="support_categories"
                  title="Add Support and Categories"
                >
                  {
                    <AdditionSupportnCatsModal
                      toggle={toggleAdditionSupportCastModal}
                      isOpen={isOpen}
                    />
                  }
                </Tab>
                <Tab
                  eventKey="notification_config"
                  title="Notifications Configuration"
                >
                  {
                    <Responsesubmit
                      toggle={toggleAdditionSupportCastModal}
                      isOpen={isOpen}
                    />
                  }
                </Tab>
                <Tab
                  eventKey="community_config"
                  title="Community Management Status"
                >
                  {
                    <Communitymangstatus
                      toggle={toggleAdditionSupportCastModal}
                      isOpen={isOpen}
                    />
                  }
                </Tab>
                <Tab eventKey="evidence_config" title="Evidence Configuration">
                  {
                    <EvidenceConfigurationSubmit
                      toggle={toggleAdditionSupportCastModal}
                      isOpen={isOpen}
                    />
                  }
                </Tab>
                <Tab
                  eventKey="optionlabel_config"
                  title="Option Label Configuration"
                >
                  {tabKey === "optionlabel_config" && (
                    <OptionLabel toggle={toggleModal} />
                  )}
                </Tab>
              </Tabs>
            </Card.Body>
          </Card>
        </ModalBody>
        {/* <ModalFooter>
                    
                </ModalFooter> */}
      </Modal>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
  };
};
export default connect(mapStateToProps, null)(AdditionalConfModal);
