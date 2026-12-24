import React, { useState } from "react";
import { useTranslation } from "react-i18next";
import { Button, Form } from "react-bootstrap";
import { Modal, ModalHeader, ModalBody, ModalFooter } from "reactstrap";
import Select from "react-select";

const UpdateModal = ({ isOpen, HandledUpdateModal, updateUser }) => {
  const [t] = useTranslation();
  const [listOfValues, setListOfValues] = useState([
    {
      label: "Approved",
      value: "Approved",
    },
    {
      label: "Declined",
      value: "Declined",
    },
  ]);
  const [selectedValue, setSelectedValue] = useState();

  const setUpdatedStatus = (e) => {
    setSelectedValue(e);
  };

  return (
    <Modal
      className="casedetailsmodal"
      isOpen={isOpen}
      toggle={HandledUpdateModal}
    >
      <ModalHeader toggle={HandledUpdateModal}>
        {t("Update Status")}
        <Button
          variant="primary"
          className="userDetailBtn"
          onClick={HandledUpdateModal}
        >
          <i className=" fa fa-window-close color-white "></i>
        </Button>
      </ModalHeader>
      <ModalBody>
        <Form>
          <Form.Group controlId="reason">
            <Form.Label>{t("Select Status")}</Form.Label>
            <Select
              name="comType"
              placeholder={t("Please select status")}
              value={selectedValue}
              onChange={(e) => setUpdatedStatus(e)}
              options={listOfValues}
            />
          </Form.Group>
        </Form>
      </ModalBody>
      <ModalFooter>
        <Button variant="primary" onClick={(e) => updateUser(selectedValue)}>
          {t("Update Status")}
        </Button>
        <Button variant="danger" onClick={(e) => HandledUpdateModal()}>
          {t("Cancel")}
        </Button>
      </ModalFooter>
    </Modal>
  );
};
export default UpdateModal;
