import React, { useState, useEffect } from "react";
import { useTranslation } from "react-i18next";
import { connect } from "react-redux";
import { Modal, ModalHeader, ModalBody, ModalFooter } from "reactstrap";
import { Row, Col, Button, Container } from "react-bootstrap";
import UserDiscussion from "../Inbox/UserDiscussion";

const Chatmodal = ({ openModal, handleToggleModal, data, UUID, senderId }) => {
  const [t] = useTranslation();
  return (
    <Modal size="lg" isOpen={openModal} toggle={handleToggleModal}>
      <ModalHeader toggle={handleToggleModal}>{t("Chat")}
      <Button
          variant="primary"
          onClick={() => handleToggleModal(false)}
          >
          <i className=" fa fa-window-close "></i>
          </Button>
      </ModalHeader>
      <ModalBody>
        <Container>
          <UserDiscussion
            senderId={senderId}
            userName={data.userName || ""}
            data={{
              communityId: UUID,
              id: data.id,
              fcmId: data.communicationDetails
                ? data.communicationDetails.fcmId
                : "",
              isactive: true,
            }}
          />
        </Container>
      </ModalBody>
      {/* <ModalFooter>
        <Button onClick={handleToggleModal}>Ok</Button>
      </ModalFooter> */}
    </Modal>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId,
    senderId: communityData.userId,
  };
};

export default connect(mapStateToProps, null)(Chatmodal);
