import React, { useState, useEffect } from "react";
import { useTranslation } from "react-i18next";
import { Button, Form, Row, Col } from "react-bootstrap";
import { Modal, ModalHeader, ModalBody, ModalFooter } from "reactstrap";
import TextArea from "../../components/Custom/TextArea";
import InputComponent from "../../components/Custom/InputComponent";

const CountryModal = ({
  isOpen,
  handleCountryModal,
  submitCountryData,
  selectedCountrydata,
}) => {
  const [t] = useTranslation();
  const [caseUpdateReason, setcaseUpdateReason] = useState("");
  const [countryData, setCountryData] = useState({});

  useEffect(() => {
    setCountryData(selectedCountrydata);
  }, [selectedCountrydata]);

  const handleInputChange = (p_val, p_name) => {
    let oData = { ...countryData };
    if (!oData) {
      oData = {};
    }

    if (p_name == "countryaliasname") {
      oData[p_name] = p_val.split(",").map((alias) => alias.trim());
    } else {
      oData[p_name] = p_val;
    }
    setCountryData(oData);
  };

  return (
    <Modal
      className="casedetailsmodal"
      isOpen={isOpen}
      toggle={handleCountryModal}
    >
      <ModalHeader toggle={handleCountryModal}>{t("Master Location")}</ModalHeader>
      <ModalBody>
        <Form>
          <Form.Group>
            <Form.Label>{t("Country Id * (Required)")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "countryid")
              }
              value={countryData ? countryData.countryid : ""}
            />
          </Form.Group>
          <Form.Group>
            <Form.Label>{t("Country Name * (Required)")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "countryname")
              }
              value={countryData ? countryData.countryname : ""}
            />
          </Form.Group>
          <Form.Group>
            <Form.Label>{t("Country ISO * (Required)")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "countryisocode")
              }
              value={countryData ? countryData.countryisocode : ""}
            />
          </Form.Group>
          <Form.Group>
            <Form.Label>{t("Country ISO 2* (Required)")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "countryisocode2")
              }
              value={countryData ? countryData.countryisocode2 : ""}
            />
          </Form.Group>
          <Form.Group>
            <Form.Label>{t("Country Alias* (Required)")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "countryaliasname")
              }
              value={countryData ? countryData.countryaliasname : ""}
            />
            <p>Add comma separated country Alias</p>
          </Form.Group>
        </Form>
      </ModalBody>
      <ModalFooter>
        <Button
          variant="primary"
          onClick={(e) => submitCountryData(countryData)}
        >
          {t("Save")}
        </Button>
        <Button variant="danger" onClick={handleCountryModal}>
          {t("Cancel")}
        </Button>
      </ModalFooter>
    </Modal>
  );
};
export default CountryModal;
