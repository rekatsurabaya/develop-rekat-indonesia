import React, { useState, useEffect } from "react";
import {
  Modal,
  ModalBody,
  ModalHeader,
  ModalFooter,
  Nav,
  NavItem,
  NavLink,
  TabContent,
  TabPane,
} from "reactstrap";
import { connect } from "react-redux";
import { Card, Button, Form } from "react-bootstrap";
import { useTranslation } from "react-i18next";
import TextArea from "../../components/Custom/TextArea";
import { getWordListByLanguageId } from "../../services/urls";
import API from "../../services";
import { isArray } from "lodash";

const RestrictedWordModal = ({
  languagelist,
  isOpen,
  handleRestrictedModal,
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
  const [activeTab, setactiveTab] = useState(1);
  const [ServiceData, setServiceData] = useState({});

  const onSubmit = () => {
    handleRestrictedModal(label, ServiceData);
  };

  useEffect(() => {
    getDefaultData(1);
  }, []);

  const getDefaultData = async (languageId) => {
    setactiveTab(languageId);
    try {
      const requestPayload = {
        languageId: languageId,
      };
      await API.post(getWordListByLanguageId, requestPayload).then(
        (response) => {
          if (Array.isArray(response?.data?.data)) {
            let words = response.data.data[0].words;

            const updatedServiceData = {
              [response.data.data[0].languageId]: { words },
            };
            setServiceData(updatedServiceData);
          }
        }
      );
    } catch (error) {
      console.error(error);
    }
  };

  const computeNavLinks = () => {
    return languagelist.map(({ languageName, languageId }) => {
      return (
        <NavItem key={languageId}>
          <NavLink
            onClick={() => getDefaultData(languageId)}
            className={`${activeTab === languageId ? "active" : ""}`}
          >
            {t(languageName)}
          </NavLink>
        </NavItem>
      );
    });
  };
  const computeTabPane = () => {
    return languagelist.map(({ languageName, languageId }) => {
      return (
        <TabPane tabId={languageId} key={`tabpane-${languageId}`}>
          <Form.Group>
            <Form.Label>{t("Add Restricted words")}</Form.Label>
            <TextArea
              className="form-control"
              placeholder={t("Enter comma separated abusive words")}
              onChange={({ target }) =>
                handleInputChange(target.value, "words", languageId)
              }
              value={
                ServiceData[languageId] ? ServiceData[languageId].words : ""
              }
            />
          </Form.Group>
        </TabPane>
      );
    });
  };

  const handleInputChange = (inputValue, name, id) => {
    const words = inputValue.split(",").map((word) => word);
    const updatedServiceData = {
      [id]: { words },
    };

    setServiceData(updatedServiceData);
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
              <Nav tabs>{computeNavLinks()}</Nav>
              <TabContent activeTab={activeTab}>{computeTabPane()}</TabContent>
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

export default connect(mapStateToProps, null)(RestrictedWordModal);
