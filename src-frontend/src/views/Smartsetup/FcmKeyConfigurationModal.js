import React, { useState, useEffect } from "react";
import { useTranslation } from "react-i18next";
import { Button, Form, Row, Col, Container } from "react-bootstrap";
import { Modal, ModalHeader, ModalBody, ModalFooter } from "reactstrap";
import InputComponent from "../../components/Custom/InputComponent";
import fcm_icon from "../../assets/images/fcm_icon.png";

const FcmKeyConfigurationModal = ({
  isOpen,
  handleFcmKeyConfigurationModal,
  submitFcmKeyData,
  selectedFcmKeydata,
}) => {
  const [t] = useTranslation();
  const [fcmKeyData, setFcmKeyData] = useState({});

  useEffect(() => {
    setFcmKeyData(selectedFcmKeydata);
  }, [selectedFcmKeydata]);

  const isEmptyObject = (obj) => {
    return Object.keys(obj).length === 0;
  };

  const handleInputChange = (p_val, p_name) => {
    let oData = { ...fcmKeyData };
    if (!oData) {
      oData = {};
    }

    oData[p_name] = p_val;
    setFcmKeyData(oData);
  };

  return (
    <Modal
      className="fcmkeyconfigurationmodal"
      size="lg"
      isOpen={isOpen}
      toggle={handleFcmKeyConfigurationModal}
    >
      <ModalHeader toggle={handleFcmKeyConfigurationModal}>
        {t("FCM Configuration")}
        <img src={fcm_icon} className="fcmIconStyle" alt="FCM Icon" />
      </ModalHeader>
      <ModalBody>
        <Container className="px-3">
          <Form>
            <Row>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>{t("Type * (Required)")}</Form.Label>
                  <InputComponent
                    onChange={({ target }) =>
                      handleInputChange(target.value, "type")
                    }
                    value={fcmKeyData ? fcmKeyData.type : ""}
                  />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>{t("Project Id * (Required)")}</Form.Label>
                  <InputComponent
                    onChange={({ target }) =>
                      handleInputChange(target.value, "project_id")
                    }
                    value={fcmKeyData ? fcmKeyData.project_id : ""}
                  />
                </Form.Group>
              </Col>
            </Row>

            <Row>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>{t("Private Key Id * (Required)")}</Form.Label>
                  <InputComponent
                    onChange={({ target }) =>
                      handleInputChange(target.value, "private_key_id")
                    }
                    value={fcmKeyData ? fcmKeyData.private_key_id : ""}
                  />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>{t("Private Key * (Required)")}</Form.Label>
                  <InputComponent
                    onChange={({ target }) =>
                      handleInputChange(target.value, "private_key")
                    }
                    value={fcmKeyData ? fcmKeyData.private_key : ""}
                  />
                </Form.Group>
              </Col>
            </Row>

            <Row>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>{t("Client Email * (Required)")}</Form.Label>
                  <InputComponent
                    onChange={({ target }) =>
                      handleInputChange(target.value, "client_email")
                    }
                    value={fcmKeyData ? fcmKeyData.client_email : ""}
                  />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>{t("Client Id * (Required)")}</Form.Label>
                  <InputComponent
                    onChange={({ target }) =>
                      handleInputChange(target.value, "client_id")
                    }
                    value={fcmKeyData ? fcmKeyData.client_id : ""}
                  />
                </Form.Group>
              </Col>
            </Row>

            <Row>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>{t("Auth URI * (Required)")}</Form.Label>
                  <InputComponent
                    onChange={({ target }) =>
                      handleInputChange(target.value, "auth_uri")
                    }
                    value={fcmKeyData ? fcmKeyData.auth_uri : ""}
                  />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>{t("Token URI * (Required)")}</Form.Label>
                  <InputComponent
                    onChange={({ target }) =>
                      handleInputChange(target.value, "token_uri")
                    }
                    value={fcmKeyData ? fcmKeyData.token_uri : ""}
                  />
                </Form.Group>
              </Col>
            </Row>

            <Row>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>
                    {t("Auth Provider x509 Cert URL * (Required)")}
                  </Form.Label>
                  <InputComponent
                    onChange={({ target }) =>
                      handleInputChange(
                        target.value,
                        "auth_provider_x509_cert_url"
                      )
                    }
                    value={
                      fcmKeyData ? fcmKeyData.auth_provider_x509_cert_url : ""
                    }
                  />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>
                    {t("Client x509 Cert URL * (Required)")}
                  </Form.Label>
                  <InputComponent
                    onChange={({ target }) =>
                      handleInputChange(target.value, "client_x509_cert_url")
                    }
                    value={fcmKeyData ? fcmKeyData.client_x509_cert_url : ""}
                  />
                </Form.Group>
              </Col>
            </Row>

            <Row>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>{t("Universe Domain * (Required)")}</Form.Label>
                  <InputComponent
                    onChange={({ target }) =>
                      handleInputChange(target.value, "universe_domain")
                    }
                    value={fcmKeyData ? fcmKeyData.universe_domain : ""}
                  />
                </Form.Group>
              </Col>
            </Row>
          </Form>
        </Container>
      </ModalBody>
      <ModalFooter>
        <Button variant="primary" onClick={(e) => submitFcmKeyData(fcmKeyData)}>
          {t("Save")}
        </Button>
        <Button variant="danger" onClick={handleFcmKeyConfigurationModal}>
          {t("Cancel")}
        </Button>
      </ModalFooter>
    </Modal>
  );
};
export default FcmKeyConfigurationModal;
