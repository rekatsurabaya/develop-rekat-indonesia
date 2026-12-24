import React, { useEffect, useRef, useState } from "react";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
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
import { Card, Button, Row, Col, InputGroup, Form } from "react-bootstrap";
import Select from "react-select";
import TextArea from "../Custom/TextArea";
import html2canvas from "html2canvas";
import Loader from "../loaders/loader";
import API from "../../services";
import * as URL from "../../services/urls";
import CloudinaryService from '../../services/cloudinary';

import {
  showAlert,
  showErrorMessage,
  successWarning,
} from "../core/errorhandling";

const FeedbackModal = ({
  isOpen,
  toggleModal,
  languageList,
  ismodalClosed,
  UUID
}) => {
  const [t] = useTranslation();
  const [activeTab, setactiveTab] = useState(1);
  const [QuestionData, setQuestionData] = useState({});
  const [isMandatory, setisMandatory] = useState(false);
  const [isValidation, setisValidation] = useState(false);
  const [iscreenshotAttachment, setiscreenshotAttachment] = useState(null);
  const [iscreenshotContinue, setiscreenshotContinue] = useState(null);
  const [addQuestionModal1, setaddQuestionModal1] = useState(false);
  const [isDrawing, setisDrawing] = useState(false);
  const [screenshotFlag, setscreenshotFlag] = useState(false);
  const [scrollHW, setscrollHW] = useState({});
  const [loading, setLoading] = useState(false);

  const canvas = useRef(null);
  const contextRef = useRef(null);

  useEffect(() => {
    //setLoading(true);
    html2canvas(document.querySelector("#root"), {
      allowTaint: true,
      useCORS: true,
    }).then((canvas) => {
      const imageScreen = new Image();
      imageScreen.src = canvas.toDataURL();
      imageScreen.onload = () => setiscreenshotContinue(imageScreen);
    });
    var elmnt = document.getElementById("root");
    var y = elmnt.scrollHeight;
    var x = elmnt.scrollWidth;

    let oData = {};

    oData["height"] = y;
    oData["width"] = x;
    setscrollHW(oData);
  }, [isOpen]);

  useEffect(() => {
    if (addQuestionModal1) {
      setTimeout(() => {
        if (iscreenshotContinue && canvas) {
          const ctx = canvas.current.getContext("2d");
          ctx.fillStyle = "white";
          ctx.fillRect(0, 0, 1000, 800);
          // ctx.drawImage(iscreenshotContinue, 0, 0,800,920)
          ctx.drawImage(iscreenshotContinue, 0, 0);

          const canvas1 = canvas.current;
          const ctx1 = canvas1.getContext("2d");
          ctx1.scale(1, 1);
          ctx1.lineCap = "round";
          ctx1.strokeStyle = "red";
          ctx1.lineWidth = 5;
          contextRef.current = ctx1;
        }
      }, 1200);
    }
  }, [addQuestionModal1]);

  useEffect(() => {
    if (iscreenshotAttachment) {
      setscreenshotFlag(true);
    } else {
      setscreenshotFlag(false);
    }
  }, [iscreenshotAttachment]);

  const handleInputChange = (p_val, p_name) => {
    let oData = { ...QuestionData };
    if (!oData) {
      oData = {};
    }
    oData[p_name] = p_val;
    setQuestionData(oData);
  };

  const computeNavLinks = () => {
    return (
      <NavItem>
        <Loader isLoading={loading} />
        <NavLink className="active"></NavLink>
      </NavItem>
    );
  };

  const computeTabPane = () => {
    return languageList.map(({ languageName, languageId, locale }) => {
      return (
        <TabPane tabId={languageId} key={`tabpane-${languageId}`}>
          <Form.Group>
            <Form.Label>{t("Summary * (Required)")}</Form.Label>
            <TextArea
              className="form-control"
              placeholder={t("Enter your Summary")}
              onChange={({ target }) =>
                handleInputChange(target.value, "title")
              }
              value={QuestionData ? QuestionData.title : ""}
            />
          </Form.Group>
          <Form.Group>
            <Form.Label>{t("Description * (Required)")}</Form.Label>
            <TextArea
              className="form-control"
              placeholder={t("Enter your Description")}
              onChange={({ target }) => handleInputChange(target.value, "desc")}
              value={QuestionData ? QuestionData.desc : ""}
            />
          </Form.Group>
          {screenshotFlag ? (
            <Form.Group>
              <Form.Label>{t("Screenshot")}</Form.Label>
              <div id="attachedscrssnhot">
                <img
                  src={iscreenshotAttachment}
                  id="canvas"
                  width={scrollHW.width}
                  height={scrollHW.height}
                />
              </div>
            </Form.Group>
          ) : (
            ""
          )}

          <div className="highlightbtn">
            <Button variant="primary" onClick={(e) => screenshot()}>
              {t("Screenshot")}
            </Button>
          </div>
        </TabPane>
      );
    });
  };

  const checkValidation = () => {
    let bFlag = false;
    for (let i in QuestionData) {
      let { title, desc } = QuestionData[i];
      bFlag = title && desc;
      if (!bFlag) {
        return !bFlag;
      }
    }
    return !bFlag;
  };

  const screenshot = () => {
    setaddQuestionModal1((prev) => !prev);
  };

  const continueScreen = (e) => {
    setaddQuestionModal1((prev) => !prev);
    var image = new Image();
    image.src = canvas.current.toDataURL();
    setiscreenshotAttachment(canvas.current.toDataURL());
  };

  const toggleDataModal = () => {
    setaddQuestionModal1((prev) => !prev);
  };

  const startDrawing = ({ nativeEvent }) => {
    const { offsetX, offsetY } = nativeEvent;
    contextRef.current.beginPath();
    contextRef.current.moveTo(offsetX, offsetY);
    setisDrawing(true);
  };

  const finishDrawing = () => {
    contextRef.current.closePath();
    setisDrawing(false);
    var image = new Image();
    image.src = canvas.current.toDataURL();
    setiscreenshotAttachment(canvas.current.toDataURL());
  };

  const draw = ({ nativeEvent }) => {
    if (!isDrawing) {
      return;
    }
    const { offsetX, offsetY } = nativeEvent;
    contextRef.current.lineTo(offsetX, offsetY);
    contextRef.current.stroke();
  };

  const send = () => {
    setLoading(true);
    let imgContent = iscreenshotAttachment
      ? iscreenshotAttachment.split("data:image/png;base64,")
      : null;

    if (QuestionData.title && QuestionData.desc) {
      if (iscreenshotAttachment) {
        let oRequest = {
          communityid: UUID
        }

        API.post(URL.getDashboardConfigurationByCommunityId, oRequest).then(({ data }) => {
          let oCommData = data.data

          let cloundName = oCommData.cloudinaryCloudName,
            cloundPreset = oCommData.cloudinaryPreset;

          const dataForm = new FormData();
          dataForm.append('upload_preset', cloundPreset);
          dataForm.append('file', iscreenshotAttachment);

          CloudinaryService.post(`/${cloundName}/upload`, dataForm).then(({ data }) => {
            let oRequest = {
              summary: QuestionData.title,
              description: QuestionData.desc,
              communityId: UUID,
            };

            let jiraURL = API.post(URL.raiseJiraIssueForCommunity, oRequest);
            Promise.all([jiraURL])
              .then(([res]) => {
                let response = res.data;
                let request = {
                  communityId: UUID,
                  filePath: data.secure_url,
                  issueId: response.data
                }

                API.post(URL.setJiraFeeedbackAttachmnetForCommunity, request)
                  .then(({ imageRes }) => {
                    ismodalClosed(true);
                    setLoading(false);
                    successWarning(
                      t("Your feedback has been submitted successfully"),
                      ""
                    );
                  })
                  .catch((err) => {
                    showAlert();
                    setLoading(false);
                  });
              })
              .catch((error) => {
                setLoading(false);
              })
          }).catch(error => {
            setLoading(false);
          });
        }).catch(error => {
          setLoading(false);
        });
      } else {
        let oRequest = {
          summary: QuestionData.title,
          description: QuestionData.desc,
          communityId: UUID,
        };

        API.post(URL.raiseJiraIssueForCommunity, oRequest)
          .then(({ res }) => {
            ismodalClosed(true);
            setLoading(false);
            successWarning(
              t("Your feedback has been submitted successfully"),
              ""
            );
          })
          .catch((err) => {
            showAlert();
            setLoading(false);
          });
      }


    } else {
      setLoading(false);
      showErrorMessage(
        t("All fields are mandatory."),
        t("Please check all fields before submitting."),
        () => {
          //setisLoading(false);
        }
      );
    }
  };

  return (
    <>
      <Modal
        isOpen={isOpen}
        toggle={toggleModal}
        size="lg"
        className="highlightscroll"
      >
        <ModalHeader toggle={toggleModal}>{t("Feedback")}
        <Button
          variant="primary"
          className="userDetailBtn"
          onClick={() => toggleModal(false)}
        >
          <i className=" fa fa-window-close color-white "></i>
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
          <Button variant="primary" onClick={(e) => send()}>
            {t("Send")}
          </Button>
        </ModalFooter>
      </Modal>
      <Modal
        isOpen={addQuestionModal1}
        toggle={toggleDataModal}
        size="lg"
        className="highlightscroll"
      >
        <ModalHeader toggle={toggleDataModal}>
          {t("Please highlight the area on the captured screenshot")}
        </ModalHeader>
        <ModalBody>
          <Card className="border-0 text-black">
            <Card.Body>
              <TabPane>
                <div id="attachedscrssnhot">
                  <canvas
                    ref={canvas}
                    width={scrollHW.width}
                    height={scrollHW.height}
                    onMouseDown={startDrawing}
                    onMouseUp={finishDrawing}
                    onMouseMove={draw}
                  ></canvas>
                </div>
              </TabPane>
            </Card.Body>
          </Card>
        </ModalBody>
        <ModalFooter>
          <Button variant="primary" onClick={(e) => continueScreen(e)}>
            {t("Continue")}
          </Button>
        </ModalFooter>
      </Modal>
    </>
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

export default connect(mapStateToProps, null)(FeedbackModal);
