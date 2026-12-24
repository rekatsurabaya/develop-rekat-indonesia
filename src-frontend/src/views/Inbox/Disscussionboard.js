import React, { useState, useEffect, useRef } from "react";
import {
  Button,
  Form,
  Row,
  Col,
  Badge,
  Container,
  Image,
} from "react-bootstrap";
import { connect } from "react-redux";
import { Modal, ModalHeader, ModalBody, ModalFooter } from "reactstrap";
import { useTranslation } from "react-i18next";
import moment from "moment";
import { auth, db, storageRef } from "../../services/firebase";
import { FcmNotification } from "../../services/fcm";
import {
  isValidImage,
  validFirbaseAudio,
  validFirbasePdf,
  validFirbaseVideo,
  validURL,
  whatsAppMessageRequest,
} from "../../helper";
// import { Badge } from 'reactour';
import API from "../../services";
import * as URL from "../../services/urls";
import PdfLoader from "../../components/loaders/PdfLoader";
import { logError } from "../../helper/auth";
import { exportMessage } from "../../services/CommunitySpecific";
import {
  getTwilioBasicAuthHeader,
  isTwilioWhatsappConfigured,
  mobileAppUrl,
  twilioWhatsappFrom,
  whatsappBrandLine,
} from "../../config/runtime";
import TextArea from "../../components/Custom/TextArea";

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
  const [chatMedia, setChatMedia] = useState();
  const [mediaType, setMediaType] = useState();
  const [loading, setLoading] = useState(false);
  const [userProfileData, setUserProfileData] = useState({});
  const [openModal, setOpenModal] = useState(false);
  const [t] = useTranslation();
  const firebaseUser = auth().currentUser;
  const scrollView = useRef();
  const [textInputToggler, setTextInputToggler] = useState();
  const [mediaInputToggler, setMediaInputToggler] = useState();
  const inputFile = useRef(null);

  let alteredMediaType = mediaType && mediaType.split("/");
  let finalMediaType =
    alteredMediaType && alteredMediaType.includes("pdf")
      ? alteredMediaType[1]
      : alteredMediaType && alteredMediaType[0];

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

  const viewProfileInfo = () => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
      userId: data.userId,
    };
    API.post(URL.getUserRegistrationInfoByUserId, oRequest).then(({ data }) => {
      let oData = data.data;
      setUserProfileData(oData);
      handleToggleModal();
      setLoading(false);
    });
  };

  const handleToggleModal = () => {
    setOpenModal((prev) => !prev);
  };

  // const closeDisscussionBoard = () => {
  //   return <CloseButton />;
  // }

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
        type: finalMediaType ? finalMediaType : "",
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
      .then(({ data }) => {})
      .catch((e) => {
        console.log(e);
      });
    setChatText("");
    setTextInputToggler(false);
    setMediaInputToggler(false);
    if (exportMessage.includes(UUID) && isTwilioWhatsappConfigured()) {
      let userPhoneNumber;
      let userName;
      data.userRegistrationResponseList.forEach((user) => {
        if (user.commonIdentifier?.toUpperCase() === "PHONENUMBER") {
          userPhoneNumber = user.responseList.join("");
        }
        if (user.commonIdentifier?.toUpperCase() === "PROFILE") {
          userName = user.responseList.join("");
        }
      });
      let msg = `Dear ${
        userName || data.userId
      }, There is a new message on your reported challenge.
Case ID: ${data.id}.
To check the message click the link below and login
${mobileAppUrl}

Regards,
${whatsappBrandLine}`;
      var payload = {
        To: "whatsapp:" + userPhoneNumber,
        From: twilioWhatsappFrom,
        Body: msg,
      };
      const formData = new FormData();
      Object.keys(payload).forEach((key) => {
        formData.append(key, payload[key]);
      });
      return whatsAppMessageRequest(
        URL.whatsappMessageCaseResolved,
        formData,
        {
          Authorization: getTwilioBasicAuthHeader(),
          "Content-Type": "application/x-www-form-urlencoded",
        }
      )
        .then((res) => {
          return Promise.resolve(res);
        })
        .catch((err) => {
          var errorObj = {
            component: "Casedetails",
            method: "sendWhatsAppMessage",
            error: err,
          };
          logError(errorObj);
          return Promise.reject(err);
        });
    }
  };

  const checkContant = (p_str) => {
    if (isValidImage(p_str)) {
      return <img className="img-fluid" src={p_str} alt="image" />;
    } else if (validFirbaseVideo(p_str)) {
      return <video className="chatMediaImg" src={p_str} controls />;
    } else if (validFirbasePdf(p_str)) {
      return (
        <a href={p_str} className="downloadPdfBtn" target="_blank">
          Download PDF
        </a>
      );
    } else if (validFirbaseAudio(p_str)) {
      return <audio src={p_str} controls />;
    } else if (validURL(p_str)) {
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

  const handleImageAsFile = (e) => {
    var that = this;
    try {
      if (e.target.files[0]) {
        setLoading(true);
        setTextInputToggler(true);
        const attachment = e.target.files[0];
        setMediaType(e.target.files[0].type);
        const uploadTask = storageRef
          .ref(`/images/${attachment.name}`)
          .put(attachment);

        uploadTask.on(
          "state_changed",
          (snapShot) => {},
          (err) => {
            setLoading(false);
          },
          () => {
            storageRef
              .ref("images")
              .child(attachment.name)
              .getDownloadURL()
              .then((fireBaseUrl) => {
                setChatText(fireBaseUrl);
                setLoading(false);
              });
          }
        );
      }
    } catch (err) {
      var errorObj = {
        component: "ChatWindow",
        method: "handleImageAsFile",
        error: err,
      };
      setLoading(false);
      // logError(errorObj);
    }
  };

  const resetImgAsFile = () => {
    setChatText("");
    setTextInputToggler(false);
    if (inputFile.current) {
      inputFile.current.value = "";
      inputFile.current.type = "text";
      inputFile.current.type = "file";
    }
  };

  const handleTextInput = (e) => {
    const text = e.target.value;
    setChatText(text);
    if (text) {
      setMediaInputToggler(true);
    } else {
      setMediaInputToggler(false);
    }
  };

  const getAllQUestions = (p_data, p_arr = []) => {
    (p_data || []).forEach((e) => {
      if (Array.isArray(e)) {
        e.forEach((el) => {
          if (Array.isArray(el)) {
            p_arr.push(...el);
          } else {
            p_arr.push(el);
          }
        });
      } else {
        let { dependentQuestionsList } = e;
        p_arr.push(e);
        if (dependentQuestionsList && dependentQuestionsList.length > 0) {
          getAllQUestions(dependentQuestionsList, p_arr);
        }
      }
    });
    return p_arr;
  };

  return (
    <>
      <PdfLoader isLoading={loading} />
      <Button
        variant="primary"
        className="floating_button user-floting-button"
        onClick={showDisscussionBoard}
      >
        <i className="fa fa-comments"></i>
        {adminUnrad > 0 && (
          <Badge variant="danger" className="mx-2">
            {adminUnrad}
          </Badge>
        )}
      </Button>
      <Button
        variant="primary"
        className="floating_button"
        onClick={viewProfileInfo}
      >
        <i className="fa fa-user"></i>
      </Button>

      <Modal
        isOpen={chatModal}
        toggle={showDisscussionBoard}
        className="discussionboard_title"
      >
        <ModalHeader toggle={showDisscussionBoard}>
          {t("Discussion Board")}

          <Button variant="primary" onClick={() => setChatModal(false)}>
            <i className=" fa fa-window-close "></i>
          </Button>
        </ModalHeader>
        <ModalBody className="inbox_chat h-300 px-2 overflow-auto text-dark">
          {chatHistory.map((e, i) => {
            let sTime = e.timestamp
              ? moment(e.timestamp).format("MMM Do YYYY, h:mm a")
              : "";
            return firebaseUser.uid != e.fbuid ? (
              <div className="response_chat pb-3" key={`chat_${i}`}>
                <div className="chat_content">
                  <small>
                    <strong>{e.name}</strong>
                  </small>
                  <div className="text">{checkContant(e.content)}</div>
                </div>
                <div className="dateTime">
                  <small> {sTime} </small>
                </div>
              </div>
            ) : (
              <div className="request_chat pb-3" key={`chat_${i}`}>
                <div className="chat_content">
                  <small>
                    <strong>{e.name}</strong>
                  </small>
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
        <ModalFooter className="d-block inbox-d-block">
          <Row>
            <Col md="10" className="pl-20px">
              <Form.Group controlId="formChatText" className="mb-2">
                {/* <InputComponent
                  type="text"
                  placeholder={t("Enter your message here")}
                  onKeyDown={handleKeyDown}
                  value={chatText}
                  onChange={(e) => setChatText(e.target.value)}
                /> */}
                <div className="input-chat">
                  {/* <InputComponent
                    type="text"
                    placeholder={t("Enter your message here")}
                    onKeyDown={handleKeyDown}
                    value={chatText}
                    onChange={(e) => handleTextInput(e)}
                    disabled={textInputToggler}
                  /> */}
                  <TextArea
                    type="text"
                    className="inboxTextArea"
                    placeholder={t("Enter your message here")}
                    onKeyDown={handleKeyDown}
                    value={chatText}
                    onChange={(e) => handleTextInput(e)}
                    disabled={textInputToggler}
                    rows={5}
                  />

                  <span class="icon-div texteditorIcon">
                    <i class="fa fa-paperclip attachIcon" aria-hidden="true">
                      <input
                        ref={inputFile}
                        type="file"
                        name="logo"
                        className="communityLogo_fileupload attachFileInput form-control-file logo_show"
                        accept="audio/*,video/*,image/*,.pdf/*"
                        onChange={(e) => handleImageAsFile(e)}
                        disabled={mediaInputToggler}
                      />
                    </i>
                    {textInputToggler && (
                      <i
                        class="fa fa-times removeIcon"
                        onClick={resetImgAsFile}
                        aria-hidden="true"
                      />
                    )}
                  </span>
                </div>
                {/* <InputComponent
                    type="file"
                    name="logo"
                    className="communityLogo_fileupload form-control-file logo_show"
                    accept="audio/*,video/*,image/*,.pdf/*"
                    onChange={(e) => handleImageAsFile(e)}
                  /> */}
              </Form.Group>
            </Col>
            <Col md="2" className="pl-5px chatBoxButton">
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
      <Modal fullscreen="lg" isOpen={openModal}>
        <ModalHeader>
          {t("User profile detail")}
          <Button variant="primary" onClick={handleToggleModal}>
            <i className=" fa fa-window-close "></i>
          </Button>
        </ModalHeader>
        <ModalBody className="user-profile-discussion-board">
          <Container>
            {userProfileData && Object.keys(userProfileData).length > 0 && (
              <>
                <Row className="my-3">
                  <Col>Avtaar</Col>:
                  <Col>
                    {userProfileData.profile.avtaar ? (
                      <Image
                        alt={userProfileData.profile.avtaar}
                        src={userProfileData.profile.avtaar}
                        className="img-responsive noImage"
                      />
                    ) : (
                      <p>{t("Not Available!")}</p>
                    )}
                  </Col>
                </Row>
                <Row className="my-3">
                  <Col>{"Phone Number"}</Col>:
                  <Col>
                    {userProfileData.profile.phoneNumber
                      ? userProfileData.profile.phoneNumber
                      : t("Not Available!")}
                  </Col>
                </Row>
              </>
            )}

            {userProfileData &&
              userProfileData.registrationInfoList &&
              (
                getAllQUestions(
                  userProfileData.registrationInfoList.questionAnswerList
                ) || []
              ).map(({ name, responseList, questionId }) => {
                return responseList && responseList.length > 0 ? (
                  <Row className="my-3" key={questionId}>
                    <Col>{name}</Col>:<Col>{responseList.join(",")}</Col>
                  </Row>
                ) : (
                  ""
                );
              })}
          </Container>
        </ModalBody>
        <ModalFooter>
          <Button onClick={handleToggleModal}>Ok</Button>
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
