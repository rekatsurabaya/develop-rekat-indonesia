import React, { useEffect, useState } from "react";
import {
  Container,
  Card,
  Button,
  Row,
  Col,
  InputGroup,
  Form,
  Accordion,
  Badge,
} from "react-bootstrap";
import { useTranslation } from "react-i18next";
import { Modal, ModalHeader, ModalBody, ModalFooter } from "reactstrap";
import Select from "react-select";
import Loader from "../../../components/loaders/loader";
import API from "../../../services";
import * as URL from "../../../services/urls";
import { BroadCastMessage } from "../../../services/fcm";
import TextArea from "../../../components/Custom/TextArea";
import swal from "sweetalert";

const Broadcastchange = ({
  isOpen,
  toggleModal,
  UUID,
  PageToRedirect,
  currentNode,
  chatType,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [message, setmessage] = useState("");
  const [appMessage, setappMessage] = useState("");
  const [userList, setuserList] = useState([]);
  const [channels, setchannels] = useState([]);
  const [selectedchannels, setselectedchannels] = useState([]);

  useEffect(() => {
    let oRequest = {
      communityId: UUID,
    },
      oList = API.post(URL.getApplicantByCommunityId, oRequest),
      oChannels = API.post(URL.getCommunityChannelConfiguration, oRequest);
    Promise.all([oList, oChannels])
      .then(([{ data }, channels]) => {
        let aList = data.data || [],
          oCh = channels.data.data ? channels.data.data : {},
          aChannelDetails = oCh.channelDetails ? oCh.channelDetails : [];

        aChannelDetails.push({ channelName: "App" });
        setuserList(aList);
        setchannels(aChannelDetails);
        setLoading(false);
      })
      .catch((error) => {
        console.log(error);
        setLoading(false);
      });
  }, [UUID]);

  const Broadcast = () => {
    setLoading(true);
    let aUsers = userList.filter(({ fcmId }) => fcmId),
      aFcmIds = aUsers.map(({ fcmId }) => fcmId),
      sMessage = message
        ? message
        : t("Check out our new information available!"),
      oBroadCastRequest = {
        message: appMessage ? appMessage
          : t("Check out our new information available!"),
        fcmId: aFcmIds,
        page: PageToRedirect,
        users: userList,
        pageService: {
          id: currentNode ? currentNode : "",
          type: currentNode ? "update" : "new",
        },
        chatType: chatType ? chatType : "",
      },
      oRequest = {
        communityId: UUID,
        message: sMessage,
        channelTypes: selectedchannels.map(({ value }) => value),
      };
    if (appMessage && checkTypes("app") && aFcmIds.length > 0) {
      BroadCastMessage(oBroadCastRequest);
    }
    if (message || appMessage) {
      API.post(URL.sendNotificationForContentUpdate, oRequest)
        .then(({ data }) => {
          setLoading(false);
          toggleModal();
          swal(t("New information has been broadcast!"), {
            icon: "success",
          });
        })
        .catch((e) => {
          setLoading(false);
          toggleModal();
        });
    } else {
      setLoading(false);
      toggleModal();
    }
  };
  const checkTypes = (p_types) => {
    let oVal = selectedchannels.filter(
      ({ value }) => value.toLowerCase() === p_types
    )[0];
    if (oVal) {
      return true;
    }
    return false;
  };
  return (
    <>
      <Loader isLoading={loading} />
      <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
        <ModalHeader toggle={toggleModal}>
          {t("Your Information is successfully updated!")}
        </ModalHeader>
        <ModalBody>
          <Card className="border-0 text-black">
            <Card.Body>
              <Container className="mx-0 text-white">
                <Row>
                  <Col>
                    <Form.Group>
                      <Form.Label>{t("Channel Selection")}</Form.Label>
                      <Select
                        name="channelType"
                        classNamePrefix={"my-custom-react-select"}
                        isMulti={true}
                        placeholder={t("Please select Channel")}
                        onChange={(e) => setselectedchannels(e)}
                        value={selectedchannels}
                        options={channels.map(({ channelName }) => {
                          return {
                            value: channelName,
                            label: channelName,
                          };
                        })}
                      />
                    </Form.Group>
                  </Col>
                  {checkTypes("whatsapp") && (
                    <Col sm="12">
                      <Form.Group>
                        <Form.Label>
                          {t(
                            "Would you like to inform this update to your users?"
                          )}
                        </Form.Label>
                        <TextArea
                          className="form-control"
                          onChange={({ target }) => setmessage(target.value)}
                          value={message}
                          placeholder={t(
                            'Enter your message that you would like to broadcast for example e.g, "Check out our new information available!"'
                          )}
                        />
                        <Form.Label className="my-2">
                          {message
                            ? `Thank you for your trust in ${message}. We would like to inform you that a new information has been published on ${message}`
                            : ""}
                        </Form.Label>
                      </Form.Group>
                    </Col>
                  )}
                  {checkTypes("app") && (
                    <Col sm="12">
                      <Form.Group>
                        <Form.Label>
                          {t(
                            "Would you like to inform this update to your mobile app users?"
                          )}
                        </Form.Label>
                        <TextArea
                          className="form-control"
                          onChange={({ target }) => setappMessage(target.value)}
                          value={appMessage}
                          placeholder={t(
                            'Enter your message that you would like to broadcast for example e.g, "Check out our new information available!"'
                          )}
                        />
                      </Form.Group>
                    </Col>
                  )}
                </Row>
              </Container>
            </Card.Body>
          </Card>
        </ModalBody>
        <ModalFooter>
          <Button variant="danger" onClick={toggleModal}>
            {t("Cancel")}
          </Button>
          <Button
            variant="primary"
            disabled={!(message || appMessage)}
            onClick={Broadcast}
          >
            {t("Broadcast")}
          </Button>
        </ModalFooter>
      </Modal>
    </>
  );
};

export default Broadcastchange;
