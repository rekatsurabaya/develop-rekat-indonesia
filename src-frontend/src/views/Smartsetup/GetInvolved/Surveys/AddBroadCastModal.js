import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { Card, Button, Row, Col, InputGroup, Form } from "react-bootstrap";
import {
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  TabContent,
  TabPane,
  Nav,
  NavItem,
  NavLink,
} from "reactstrap";
import InputComponent from "../../../../components/Custom/InputComponent";

const AddBroadCastModal = ({
  languageList,
  isOpen,
  toggleModal,
  sendBroadCastMessage,
  currentSection,
  editSection,
  optionWeightageEnable,
}) => {
  const [t] = useTranslation();
  const [activeTab, setactiveTab] = useState(1);
  const [broadcastMessageData, setBroadcastMessageData] = useState({});
  const [isWeightageEnabled, setisWeightageEnabled] = useState(false);

  const handleInputChange = (p_val, p_name, p_id) => {
    let oRequest = { ...broadcastMessageData };
    if (!oRequest[p_name]) {
      oRequest[p_name] = {};
    }
    oRequest[p_name] = p_val;

    setBroadcastMessageData(oRequest);
  };

  //   const computeNavLinks = () => {
  //     return languageList.map(({ languageName, languageId }) => {
  //       return (
  //         <NavItem key={languageId}>
  //           <NavLink
  //             onClick={() => setactiveTab(languageId)}
  //             className={`${activeTab === languageId ? "active" : ""}`}
  //           >
  //             {t(languageName)}
  //           </NavLink>
  //         </NavItem>
  //       );
  //     });
  //   };
  //   const computeTabPane = () => {
  //     return languageList.map(({ languageName, languageId }) => {
  //       return (
  //         <TabPane tabId={languageId} key={`tabpane-${languageId}`}>
  //           <Form.Group>
  //             <Form.Label>{t("Section Name")}</Form.Label>
  //             <InputComponent
  //               onChange={({ target }) =>
  //                 handleInputChange(target.value, "name", languageId)
  //               }
  //               value={
  //                 SectionData[languageId] ? SectionData[languageId].name : ""
  //               }
  //             />
  //           </Form.Group>
  //           <Form.Group>
  //             <Form.Label>{t("Section Description")}</Form.Label>
  //             <InputComponent
  //               onChange={({ target }) =>
  //                 handleInputChange(target.value, "description", languageId)
  //               }
  //               value={
  //                 SectionData[languageId]
  //                   ? SectionData[languageId].description
  //                   : ""
  //               }
  //             />
  //           </Form.Group>
  //         </TabPane>
  //       );
  //     });
  //   };

  return (
    <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
      <ModalHeader toggle={toggleModal}>
        {t("Broadcast Message")}

        <Button variant="primary" onClick={toggleModal}>
          <i className=" fa fa-window-close "></i>
        </Button>
      </ModalHeader>
      <ModalBody>
        <Card className="border-0 text-black">
          <Card.Body>
            <Form.Group>
              <Form.Label>{t("Title")}</Form.Label>
              <InputComponent
                onChange={({ target }) =>
                  handleInputChange(target.value, "title")
                }
                value={broadcastMessageData["title"]}
              />
            </Form.Group>
            <Form.Group>
              <Form.Label>{t("Description")}</Form.Label>
              <InputComponent
                onChange={({ target }) =>
                  handleInputChange(target.value, "description")
                }
                value={broadcastMessageData["description"]}
              />
            </Form.Group>
          </Card.Body>
        </Card>
      </ModalBody>
      <ModalFooter>
        <Button
          variant="primary"
          onClick={(e) => sendBroadCastMessage(broadcastMessageData)}
        >
          {t("Send")}
        </Button>
      </ModalFooter>
    </Modal>
  );
};

const mapStateToProps = ({ communityData }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
  };
};
export default connect(mapStateToProps, null)(AddBroadCastModal);
