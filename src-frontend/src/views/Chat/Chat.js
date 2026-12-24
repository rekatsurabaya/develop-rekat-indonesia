import React, { useState, useEffect } from "react";
import { useTranslation } from "react-i18next";
import { connect } from "react-redux";
import {
  Row,
  Col,
  ListGroup,
  Card,
  Accordion,
  Badge,
  Form,
} from "react-bootstrap";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
import UserDiscussion from "../Inbox/UserDiscussion";
import { auth, db } from "../../services/firebase";
import { compare } from "../../helper";
import InputComponent from "../../components/Custom/InputComponent";

const Userchat = ({ communityData, languageId }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [userList, setuseList] = useState([]);
  const [searchChat, setsearchChat] = useState("");
  const [searchList, setsearchList] = useState([]);
  const [selectedNode, setselectedNode] = useState(null);
  const [reload, setReload] = useState(true);
  const [tempData, setTempdata] = useState();
  const [defaultChat, setDefaultChat] = useState();

  useEffect(() => {
    let oRequest = {
      communityId: communityData.communityId,
    };

    let request = {
      communityId: communityData.communityId,
      languageId: languageId,
    };

    let oGetApplicantByCommunityId = API.post(
        URL.getApplicantByCommunityId,
        oRequest
      ),
      oGetUserRegistrationList = API.post(URL.getUserRegistrationList, request);
    Promise.all([oGetApplicantByCommunityId, oGetUserRegistrationList])
      .then(([userlist, userdetails]) => {
        let aData = userlist.data ? userlist.data.data : [],
          oUsers = [],
          bFlag = true;
        let i = 0;

        aData.forEach(({ userName, id, nickName, fcmId, isactive }) => {
          let chatRefId = [id, communityData.userId].sort(function (a, b) {
              return a - b;
            }),
            sChatRoomUrl = `${communityData.communityId}/admin/${chatRefId.join(
              "-"
            )}`;
          db.ref(sChatRoomUrl).on("value", (snapshot) => {
            i++;
            let chats = [],
              nAdminUnread = 0;
            snapshot.forEach((snap) => {
              var chatNode = {};
              chatNode = snap.val();
              chatNode.key = snap.key;
              nAdminUnread += chatNode.adminunread;
              chats.push(chatNode);
            });
            chats.sort(function (a, b) {
              return a.timestamp - b.timestamp;
            });
            if (bFlag) {
              oUsers.push({
                value: chats[chats.length - 1]
                  ? chats[chats.length - 1].timestamp
                  : 0,
                id: id,
                userName,
                nickName,
                fcmId,
                adminunread: nAdminUnread,
                isactive: isactive,
              });
            } else {
              setReload(true);
              let nIndex = oUsers.findIndex((e) => id === e.id);
              oUsers[nIndex] = {
                ...oUsers[nIndex],
                value: chats[chats.length - 1]
                  ? chats[chats.length - 1].timestamp
                  : 0,
                adminunread: 0,
              };

              oUsers.map((e) => {
                let obj = userdetails.data.data.filter((result) => {
                  return result.id === e.id;
                });
                if (
                  obj &&
                  obj[0].registrationResponseList &&
                  obj[0].registrationResponseList.length > 0
                ) {
                  e.age = obj[0].registrationResponseList[0].response
                    ? obj[0].registrationResponseList[0].response[0]
                    : "";
                  e.gender =
                    obj[0].registrationResponseList[1] &&
                    obj[0].registrationResponseList[1].response
                      ? obj[0].registrationResponseList[1].response[0]
                      : "";
                  e.township =
                    obj[0].registrationResponseList[3] &&
                    obj[0].registrationResponseList[3].response
                      ? obj[0].registrationResponseList[3].response[0]
                      : "";
                  if (
                    obj[0].registrationResponseList[4] &&
                    obj[0].registrationResponseList[4].response &&
                    obj[0].registrationResponseList[4].response.length > 0
                  ) {
                    e.keypopulation =
                      obj[0].registrationResponseList[4].response.join(",");
                  } else if (
                    obj[0].registrationResponseList[4] &&
                    obj[0].registrationResponseList[4].response
                  ) {
                    e.keypopulation =
                      obj[0].registrationResponseList[4].response[0];
                  }
                  if (
                    obj[0].registrationResponseList[5] &&
                    obj[0].registrationResponseList[5].response &&
                    obj[0].registrationResponseList[5].response.length > 0
                  ) {
                    e.nickName = obj[0].registrationResponseList[5].response
                      ? obj[0].registrationResponseList[5].response[0]
                      : "";
                  }
                } else {
                  e.age = "";
                  e.gender = "";
                  e.township = "";
                  e.keypopulation = "";
                  e.nickName = "";
                }
              });

              setuseList(oUsers.sort(compare));
              setTimeout(() => {
                setReload(false);
              }, 10);
            }
            if (i === aData.length) {
              oUsers.map((e) => {
                let obj = userdetails.data.data.filter((result) => {
                  return result.id === e.id;
                });
                if (
                  obj &&
                  obj[0].registrationResponseList &&
                  obj[0].registrationResponseList.length > 0
                ) {
                  e.age = obj[0].registrationResponseList[0].response
                    ? obj[0].registrationResponseList[0].response[0]
                    : "";
                  e.gender =
                    obj[0].registrationResponseList[1] &&
                    obj[0].registrationResponseList[1].response
                      ? obj[0].registrationResponseList[1].response[0]
                      : "";
                  e.township =
                    obj[0].registrationResponseList[3] &&
                    obj[0].registrationResponseList[3].response
                      ? obj[0].registrationResponseList[3].response[0]
                      : "";

                  if (
                    obj[0].registrationResponseList[4] &&
                    obj[0].registrationResponseList[4].response &&
                    obj[0].registrationResponseList[4].response.length > 0
                  ) {
                    e.keypopulation =
                      obj[0].registrationResponseList[4].response.join(",");
                  } else if (
                    obj[0].registrationResponseList[4] &&
                    obj[0].registrationResponseList[4].response
                  ) {
                    e.keypopulation =
                      obj[0].registrationResponseList[4].response[0];
                  }
                  if (
                    obj[0].registrationResponseList[5] &&
                    obj[0].registrationResponseList[5].response &&
                    obj[0].registrationResponseList[5].response.length > 0
                  ) {
                    e.nickName = obj[0].registrationResponseList[5].response
                      ? obj[0].registrationResponseList[5].response[0]
                      : "";
                  }
                } else {
                  e.age = "";
                  e.gender = "";
                  e.township = "";
                  e.keypopulation = "";
                  e.nickName = "";
                }
              });

              setuseList(oUsers.sort(compare));
              setsearchList(oUsers.sort(compare));
              setLoading(false);
              bFlag = false;
            }
          });
        });
      })
      .catch((error) => {
        console.log(error);
        setLoading(false);
      });
  }, []);

  useEffect(() => {
    const delayDebounceFn = setTimeout(() => {
      var serachlistvalue = userList.filter((val) => {
        if (searchChat == "") {
          return val;
        } else if (
          val.id
            .toString()
            .toLowerCase()
            .includes(searchChat.toString().toLowerCase()) ||
          (val.nickName || "").toLowerCase().includes(searchChat.toLowerCase())
        ) {
          return val;
        }
      });

      setsearchList(serachlistvalue);
    }, 1000);

    return () => clearTimeout(delayDebounceFn);
  }, [searchChat]);

  const computeAccordion = () => {
    let aList = searchChat ? searchList : userList,
      aCards = aList.map(
        ({
          userName,
          id,
          nickName,
          fcmId,
          adminunread,
          isactive,
          age,
          gender,
          township,
          keypopulation,
        }) => {
          return (
            <Card
              key={id}
              className={`bg-white ${id === selectedNode ? "active" : ""}`}
              index={id}
            >
              <Accordion.Toggle as={Card.Header} eventKey={id} className="">
                <Row>
                  <Col lg="8">
                    <p className="mb-1"> {userName || nickName || id}</p>
                    <p className="mb-1 small">{township}</p>
                    <p className="mb-1 small">{keypopulation}</p>
                  </Col>
                  <Col
                    lg="4"
                    className="d-flex align-items-center justify-content-center flex-column"
                  >
                    <p className="mb-1">
                      {adminunread > 0 && (
                        <Badge className="mx-2" variant="light">
                          {adminunread}
                        </Badge>
                      )}
                      <i className="fa fa-comment-dots"></i>
                    </p>
                    <p className="mb-1 small keypoplabel">{gender}</p>
                  </Col>
                </Row>
              </Accordion.Toggle>
            </Card>
          );
        }
      );
    computeChatBox();
    return aCards;
  };

  const computeChatBox = () => {
    let aList = searchChat ? searchList : userList,
      aCards = aList.map(
        ({ userName, id, nickName, fcmId, adminunread, isactive }) => {
          return (
            <div>
              {id === selectedNode && (
                <UserDiscussion
                  senderId={communityData.userId}
                  userName={userName || ""}
                  data={{
                    communityId: communityData.communityId,
                    id,
                    fcmId,
                    isactive,
                  }}
                />
              )}
            </div>
          );
        }
      );
    return aCards;
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container mt-3 userchatPage m-4 pt-4 pb-4 pr-4">
        <Row className="mb-2">
          <Col sm="6"></Col>
          <Col sm="6" className="text-right">
            <InputComponent
              type="text"
              placeholder={t("Search here..")}
              value={searchChat}
              onChange={(event) => setsearchChat(event.target.value)}
              style={{
                float: "right",
                padding: "5px 12px",
                borderRadius: "5px",
              }}
              className="user-chat-serach-box"
            />
          </Col>
        </Row>
        <div className="row ml-3">
          <div className="col-3 py-3 chatlistaccordionholder">
            {userList.length > 0 && (
              <Accordion
                onSelect={(e) => {
                  if (e) {
                    setselectedNode(e);
                  }
                }}
              >
                {computeAccordion()}
              </Accordion>
            )}
          </div>
          <div className="col-9 py-3 pt-0 mb-0 position-relative card chatsectionwrap">
            {<div>{computeChatBox()}</div>}
          </div>
        </div>
      </div>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    communityData: communityData ? communityData : null,
    languageId: selectedLang ? selectedLang.languageId : 1,
  };
};

export default connect(mapStateToProps)(Userchat);
