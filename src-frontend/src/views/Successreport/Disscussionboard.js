import React, { useState, useEffect, useRef } from "react";
import { Button, Form, Row, Col, Badge } from "react-bootstrap";
import { connect } from "react-redux";
import { Modal, ModalHeader, ModalBody, ModalFooter } from "reactstrap";
import { useTranslation } from "react-i18next";
import moment from "moment";
import { auth, db } from "../../services/firebase";
import { FcmNotification } from "../../services/fcm";
import { validURL } from "../../helper";
// import { Badge } from 'reactour';
import API from "../../services";
import * as URL from "../../services/urls";
import InputComponent from "../../components/Custom/InputComponent";

const Disscussionboard = ({
  UUID,
  languageId,
  data,
  senderId,
  userName,
  usertype,
}) => {
  const [chatModal, setChatModal] = useState(false);
  const [chatText, setChatText] = useState("");
  const [chatRoom, setChatRoom] = useState("");
  const [chatHistory, setChatHistory] = useState([]);
  const [adminUnrad, setadminUnrad] = useState(0);
  const [t] = useTranslation();
  const firebaseUser = auth().currentUser;
  const scrollView = useRef();

  useEffect(() => {
    if (data) {
      /* let chatRefId = [data.userId, data.id, senderId].sort(function (a, b) {
                return a - b;
            }), */
      // sChatRoomUrl = `${data.communityId}/peer/${chatRefId.join('-')}`;
      let sChatRoomUrl = `${data.communityId}/discussionboard/${data.id}`;
      setChatRoom(sChatRoomUrl);
    }
  }, [data, senderId]);

  useEffect(() => {
    if (chatRoom) {
      db.ref(chatRoom).on("value", chatSnapShot);
    }
  }, [chatRoom]);

  const scrollDown = () => {
    if (scrollView.current) {
      scrollView.current.scrollIntoView({ behavior: "smooth" });
    }
  };

  useEffect(() => {
    if (chatModal) {
      setTimeout(() => {
        scrollDown();
      }, 100);
    }
  }, [chatModal, chatHistory]);

  const chatSnapShot = (snapshot) => {
    let chats = [],
      nAdminUnread = 0;
    snapshot.forEach((snap) => {
      var chatNode = {};
      chatNode = snap.val();
      chatNode.key = snap.key;
      nAdminUnread += chatNode.adminunread || 0;
      chats.push(chatNode);
    });
    chats.sort(function (a, b) {
      return a.timestamp - b.timestamp;
    });
    setadminUnrad(nAdminUnread);
    db.ref(chatRoom).off("value", chatSnapShot);
  };

  const showDisscussionBoard = () => {
    if (!chatModal) {
      db.ref(chatRoom).on("value", (snapshot) => {
        let chats = [];
        snapshot.forEach((snap) => {
          var chatNode = {};
          chatNode = snap.val();
          chatNode.key = snap.key;
          chatNode.adminunread = 0;
          db.ref(chatRoom + "/" + chatNode.key).set(chatNode);
          chats.push(chatNode);
        });
        chats.sort(function (a, b) {
          return a.timestamp - b.timestamp;
        });
        setChatHistory(chats);
        setadminUnrad(0);
        scrollDown();
      });
    }
    setChatModal((prev) => !prev);
  };

  const sendChatText = async () => {
    let oChat = {
        content: chatText,
        timestamp: Date.now(),
        fbuid: firebaseUser.uid,
        systemuid: "",
        name: userName,
        avatarurl: "",
        usertype: usertype,
        userid: senderId,
        chatType: "service",
      },
      sName =
        data.userDetails && data.userDetails.userName
          ? data.userDetails.userName
          : "",
      sFCMID = data.fcmId ? data.fcmId : "",
      oFcmRequest = {
        message: `Message : ${chatText}`,
        name: sName,
        userId: data.userId,
        caseId: data.id,
        fcmId: sFCMID,
        caseStatus: "/layout/services",
        chatType: "service",
      };
    FcmNotification(oFcmRequest);
    await db.ref(chatRoom).push(oChat);
    let oRequest = {
      communityId: UUID,
      message: `${chatText}`,
      userIdList: [data.userId],
    };

    API.post(URL.broadcastNotificationsviaSocialMediaChannels, oRequest)
      .then(({ data }) => {
        console.log(data);
      })
      .catch((e) => {
        console.log(e);
      });
    setChatText("");
  };

  const checkContant = (p_str) => {
    if (validURL(p_str)) {
      return (
        <a
          href={p_str}
          style={{ wordBreak: "break-all" }}
          target="_blank"
          rel="noopener noreferrer"
        >
          {p_str}
        </a>
      );
    }
    return p_str ? p_str : "";
  };

  const handleKeyDown = (e) => {
    if (e.key === "Enter") {
      sendChatText();
    }
  };

  return (
    <>
      <Button
        variant="primary"
        className="floating_button"
        onClick={showDisscussionBoard}
      >
        <i className="fa fa-comments"></i>
        {adminUnrad > 0 && (
          <Badge variant="danger" className="mx-2">
            {adminUnrad}
          </Badge>
        )}
      </Button>

      <Modal isOpen={chatModal} toggle={showDisscussionBoard}>
        <ModalHeader toggle={showDisscussionBoard}>
          {t("Discussion Board")}
        </ModalHeader>
        <ModalBody className="inbox_chat h-300 px-2 overflow-auto text-dark">
          {chatHistory.map((e, i) => {
            let sTime = e.timestamp
              ? moment(e.timestamp).format("MMM Do YYYY, h:mm a")
              : "";
            return firebaseUser.uid === e.fbuid ? (
              <div className="response_chat pb-3" key={`chat_${i}`}>
                <div className="chat_content">
                  <div className="text">{checkContant(e.content)}</div>
                </div>
                <div className="dateTime">
                  <small> {sTime} </small>
                </div>
              </div>
            ) : (
              <div className="request_chat pb-3" key={`chat_${i}`}>
                <div className="chat_content">
                  <div className="text">{checkContant(e.content)}</div>
                </div>
                <div className="dateTime">
                  <small> {sTime} </small>
                </div>
              </div>
            );
          })}
          <div ref={scrollView}></div>
        </ModalBody>
        <ModalFooter className="d-block">
          <Row>
            <Col md="10" className="pl-20px">
              <Form.Group controlId="formChatText" className="mb-2">
                <InputComponent
                  type="text"
                  placeholder={t("Enter your message here")}
                  onKeyDown={handleKeyDown}
                  value={chatText}
                  onChange={(e) => setChatText(e.target.value)}
                />
              </Form.Group>
            </Col>
            <Col md="2" className="pl-5px">
              <Button
                variant="primary"
                onClick={sendChatText}
                disabled={!chatText}
              >
                {t("Send")}
              </Button>
            </Col>
          </Row>
        </ModalFooter>
      </Modal>
    </>
  );
};

const mapStateToProps = ({ communityData, appState, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang ? selectedLang.languageId : 1,
  };
};

export default connect(mapStateToProps, null)(Disscussionboard);
