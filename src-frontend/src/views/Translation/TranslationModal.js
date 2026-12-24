import React, { useState, useEffect } from "react";
import { Modal, ModalBody, ModalHeader, ModalFooter } from "reactstrap";
import { connect } from "react-redux";
import { Card, Button } from "react-bootstrap";
import { useTranslation } from "react-i18next";
import InputComponent from "../../components/Custom/InputComponent";
const TranslationModal = ({
  languagelist,
  isOpen,
  handleModal,
  currentRow,
  isEdit,
  toggleModal,
}) => {
  const [t] = useTranslation();
  const [label, setLabel] = useState(isEdit ? currentRow.label : "");
  const [translations, setTranslations] = useState(
    currentRow
      ? languagelist.map(({ languageId }) => currentRow[languageId])
      : []
  );

  const onSubmit = () => {
    handleModal(label, translations);
  };

  const handleChange = (p_val, index) => {
    let aTemp = [...translations];
    aTemp[index] = p_val;
    setTranslations(aTemp);
  };

  const computeLangFields = () => {
    return languagelist.map(({ languageId, languageName }, index) => {
      return (
        <div className="form-group" key={languageName}>
          <label className="control-label">{languageName}</label>
          <InputComponent
            className="form-control"
            type="text"
            name="label"
            placeholder={t("Please enter text")}
            value={translations[index]}
            onChange={({ target }) => handleChange(target.value, index)}
          />
        </div>
      );
    });
  };

  return (
    <>
      <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
        <ModalHeader toggle={toggleModal}>
          {isEdit ? t("Edit") : t("Add")}

          <Button variant="primary" onClick={toggleModal}>
            <i className=" fa fa-window-close "></i>
          </Button>
        </ModalHeader>
        <ModalBody>
          <Card className="border-0 text-black">
            <Card.Body>
              <div className="form-group">
                <label className="control-label">{t("Label")}</label>
                <InputComponent
                  className="form-control"
                  type="text"
                  name="label"
                  placeholder={t("Please enter label")}
                  value={label}
                  disabled={isEdit}
                  onChange={({ target }) => setLabel(target.value)}
                />
              </div>
              {computeLangFields()}
            </Card.Body>
          </Card>
        </ModalBody>
        <ModalFooter>
          <Button variant="danger" onClick={toggleModal}>
            {t("Cancel")}
          </Button>
          <Button variant="primary" onClick={onSubmit}>
            {isEdit ? t("Save") : t("Add")}
          </Button>
        </ModalFooter>
      </Modal>
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return { languagelist: communityData.communityLanguageLinking };
};

export default connect(mapStateToProps, null)(TranslationModal);
