import React, { useState, useEffect } from "react";
import { useTranslation } from "react-i18next";
import { Button, Form, Row, Col } from "react-bootstrap";
import { Modal, ModalHeader, ModalBody, ModalFooter } from "reactstrap";
import TextArea from "../../components/Custom/TextArea";
import InputComponent from "../../components/Custom/InputComponent";

const ProvinceModal = ({
  isOpen,
  handleProvinceModal,
  submitProvinceData,
  selectedProvincedata,
}) => {
  const [t] = useTranslation();
  const [provinceData, setProvinceData] = useState({});

  useEffect(() => {
    setProvinceData(selectedProvincedata);
  }, [selectedProvincedata]);

  const isEmptyObject = (obj) => {
    return Object.keys(obj).length === 0;
  };

  const handleInputChange = (p_val, p_name) => {
    let oData = { ...provinceData };
    if (!oData) {
      oData = {};
    }

    if (p_name == "provincealiasname") {
      oData[p_name] = p_val.split(",").map((alias) => alias.trim());
    } else {
      oData[p_name] = p_val;
    }
    setProvinceData(oData);
  };

  return (
    <Modal
      className="casedetailsmodal"
      isOpen={isOpen}
      toggle={handleProvinceModal}
    >
      <ModalHeader toggle={handleProvinceModal}>
        {t("Master Province")}
      </ModalHeader>
      <ModalBody>
        <Form>
          <Form.Group>
            <Form.Label>{t("Province Id * (Required)")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "provinceid")
              }
              value={provinceData ? provinceData.provinceid : ""}
            />
          </Form.Group>
          <Form.Group>
            <Form.Label>{t("Province Name * (Required)")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "provincename")
              }
              value={provinceData ? provinceData.provincename : ""}
            />
          </Form.Group>
          {isEmptyObject(selectedProvincedata) && (
            <Form.Group>
              <Form.Label>{t("Province ISO * (Required)")}</Form.Label>
              <InputComponent
                onChange={({ target }) =>
                  handleInputChange(target.value, "provinceisocode")
                }
                value={provinceData ? provinceData.provinceisocode : ""}
              />
            </Form.Group>
          )}

          {/* <Form.Group>
            <Form.Label>{t("Province ISO 2* (Required)")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "provinceisocode2")
              }
              value={provinceData ? provinceData.provinceisocode2 : ""}
            />
          </Form.Group> */}
          <Form.Group>
            <Form.Label>{t("Province Alias* (Required)")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "provincealiasname")
              }
              value={provinceData ? provinceData.provincealiasname : ""}
            />
            <p>Add comma separated province Alias</p>
          </Form.Group>
        </Form>
      </ModalBody>
      <ModalFooter>
        <Button
          variant="primary"
          onClick={(e) => submitProvinceData(provinceData)}
        >
          {t("Save")}
        </Button>
        <Button variant="danger" onClick={handleProvinceModal}>
          {t("Cancel")}
        </Button>
      </ModalFooter>
    </Modal>
  );
};
export default ProvinceModal;
