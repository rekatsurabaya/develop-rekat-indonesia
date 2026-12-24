import React, { useState, useEffect } from "react";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { Container, Row, Col } from "react-bootstrap";
import OperationalUpdate from "../../components/operationalUpdate/OperationalUpdate";
import Indicator from "../../components/dashboard/Indicator";
import { final_config } from "../../services/firebase";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
import getInvovedImg from "../../assets/images/involvedUpdate.png";
import getKnowledgeableImg from "../../assets/images/knowledgeableUpdate.png";
import getFacilityImg from "../../assets/images/facilityUpdate.png";
import getConnectedImg from "../../assets/images/getConnected.png";

const OperationalStatistics = ({ UUID, languageId }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const discussionBoardURL = `${final_config.databaseURL}/${UUID}/discussionboard.json`;
  const adminURL = `${final_config.databaseURL}/${UUID}/admin.json`;
  const groupURL = `${final_config.databaseURL}/${UUID}/group.json`;
  const peerURL = `${final_config.databaseURL}/${UUID}/peer.json`;
  const DBURL = `${final_config.databaseURL}/${UUID}/user_usage.json`;
  const newDBURL = `${final_config.databaseURL}/${UUID}/sturctured_data.json`;
  const [involvedupdate, setInvolvedupdate] = useState([
    {
      title: "NUMBER OF DATA POINTS",
      count: "0",
    },
    {
      title: "NUMBER OF PEOPLE ACCESSING GET INVOLVED",
      count: "0",
    },
    {
      title: "PEOPLE ACCESSING GET INVOLVED",
      count: "0%",
    },
  ]);

  const [knowledgeableUpdate, setKnowledgeableUpdate] = useState([]);

  const [connectedUpdate, setConnectedUpdate] = useState([]);

  const [facilitiesUpdate, setFacilitiesUpdate] = useState([
    {
      title: "TOTAL FACILITIES",
      count: 0,
    },
    {
      title: "HOSPITALS",
      count: 0,
    },
    {
      title: "LABORATORIES",
      count: 0,
    },
    {
      title: "DOTS CENTER",
      count: 0,
    },
    {
      title: "OTHERS",
      count: 0,
    },
  ]);

  const [totalOnboarded, setTotalOnboarded] = useState(0);
  const [totalRegistered, setTotalRegistered] = useState(0);
  const [totalReportedCases, setTotalReportedCases] = useState(0);
  const [totalReportedCasesPercentage, settotalReportedCasesPercentage] =
    useState(0);
  const [activeMembers, setactiveMembers] = useState(0);
  useEffect(() => {
    let oRequest = {
        communityId: UUID,
        languageId: languageId,
      },
      oReuest1 = {
        communityId: UUID,
      },
      oOverviewRequest = API.post(URL.getOperationalOverviewContent, oRequest),
      oStatRequest = API.post(URL.getDashboardOverviewStats, oReuest1),
      oFacilityRequest = API.post(URL.getNearmeFacilityStats, oReuest1),
      oModeratorCount = API.post(URL.getModeratorCount, {
        communityId: UUID,
        isModeratorRequired: true,
      }),
      //oDiscussionBoardData = API.get(discussionBoardURL),
      oAdminData = API.get(adminURL, { isFirebase: true }),
      oGroupData = API.get(groupURL, { isFirebase: true }),
      oPeerData = API.get(peerURL, { isFirebase: true }),
      oKnowledgableStatsData = API.post(URL.getKnowledgableStats, oReuest1),
      oFireBaseData = API.get(DBURL, { isFirebase: true }),
      oNewFireBaseData = API.get(newDBURL, { isFirebase: true });
    Promise.all([
      oOverviewRequest,
      oStatRequest,
      oFacilityRequest,
      //  oDiscussionBoardData,
      oAdminData,
      oGroupData,
      oPeerData,
      oKnowledgableStatsData,
      oFireBaseData,
      oNewFireBaseData,
      oModeratorCount,
    ])
      .then(
        ([
          overviewInfo,
          statInfo,
          facilityStat,
          // discussionBoardData,
          adminData,
          groupData,
          peerData,
          knowledgableStatsData,
          firebasedata,
          oNewFireBaseData,
          moderatorCount,
        ]) => {
          let oOverView = overviewInfo.data.data ? overviewInfo.data.data : {},
            oStat = statInfo.data.data ? statInfo.data.data : {},
            oFacility = facilityStat.data.data ? facilityStat.data.data : {},
            nModerator = moderatorCount.data.data
              ? moderatorCount.data.data.count
              : 0;
          // Firebase Discussion board
          // let discussionboard = [];
          // const map = new Map();
          // if (discussionBoardData) {
          //   // get unique data based on userID
          //   for (var data in discussionBoardData.data) {
          //     if (data != "discussionalert") {
          //       let appModulePerUser = discussionBoardData.data[data];
          //       for (var userList in appModulePerUser) {
          //         let userChat = appModulePerUser[userList];
          //         if (!map.has(userChat.userid)) {
          //           map.set(userChat.userid, true);
          //           discussionboard.push(userChat);
          //         }
          //       }
          //     }
          //   }
          // }

          // Firebase Admin
          // let adminArray = [];
          // if (adminData) {
          //   for (var adminKey in adminData.data) {
          //     //const adminMap = new Map();
          //     let adminChat = adminData.data[adminKey];
          //     for (var chatKey in adminChat) {
          //       let chat = adminChat[chatKey];
          //       adminArray.push(chat);
          //     }
          //   }
          // }

          // Firebase Group chats
          let groupChatArray = [];
          if (groupData) {
            for (var groupChatKey in groupData.data) {
              let groupChat = groupData.data[groupChatKey];
              const groupMap = new Map();
              for (var groupChatNode in groupChat) {
                let groupNode = groupChat[groupChatNode];
                if (!groupMap.has(groupNode.userid)) {
                  groupMap.set(groupNode.userid, true);
                  // groupChatArray.push(groupNode);
                }
                groupChatArray.push(groupNode);
              }
            }
          }

          // Firebase Admin
          let peerArray = [];
          if (peerData) {
            for (var peerKey in peerData.data) {
              //const adminMap = new Map();
              let peerChat = peerData.data[peerKey];
              for (var chatKey in peerChat) {
                let chat = peerChat[chatKey];
                peerArray.push(chat);
              }
            }
          }

          let numOfChats =
            // discussionboard.length +
            // adminArray.length +
            groupChatArray.length;
          // peerArray.length;
          setConnectedUpdate([
            {
              title: "NUMBER OF CHATS",
              count: `${numOfChats}`,
            },
            {
              title: "NUMBER OF MODERATIONS",
              count: nModerator,
            },
            {
              title: "NUMBER OF ONE TO ONE CHAT",
              count: `${peerArray.length}`,
            },
          ]);

          // Knowledgable Stats
          let lastWeekContent = 0;
          let totalContent = 0;
          if (knowledgableStatsData && knowledgableStatsData.data) {
            lastWeekContent = knowledgableStatsData.data.data.lastWeekContent;
            totalContent = knowledgableStatsData.data.data.totalContent;
          }
          let activeCountData = oNewFireBaseData.data;

          let oData = firebasedata.data ? firebasedata.data : {},
            nUsersCount = oData ? Object.keys(oData).length : 0;

          let nNumber = getTotalHitsInInfo(oData);
          // setactiveMembers(nUsersCount);
          setactiveMembers(activeCountData.user_usage.activeMembers);
          setKnowledgeableUpdate([
            {
              title: "CONTENT UPDATED TILL DATE",
              count: `${totalContent}`,
            },
            {
              title: "CONTENT UPDATED LAST WEEK",
              count: `${lastWeekContent}`,
            },
            {
              title: "PEOPLE ACCESSING GET KNOWLEGEABLE",
              count: `${Math.round(
                (nNumber / oOverView.numberOfApplicantAndGuestUsers) * 100
              )} %`,
            },
          ]);

          setTotalOnboarded(oOverView.numberOfApplicantAndGuestUsers);
          setTotalRegistered(oOverView.numberOfApplicants);
          setTotalReportedCases(oOverView.numberOfUsersWhoRaiseCase);
          settotalReportedCasesPercentage(
            (
              (oOverView.numberOfUsersWhoRaiseCase /
                oOverView.numberOfApplicantAndGuestUsers) *
              100
            ).toFixed(1)
          );
          /* GetInvolved */
          let aInvolved = [...involvedupdate],
            nPercent =
              oStat.peopleReportingCount && oStat.totalUsersCount
                ? oStat.peopleReportingCount / oStat.totalUsersCount
                : 0;
          aInvolved[0].count = oStat.casesCount ? oStat.casesCount : 0;
          aInvolved[1].count = oStat.peopleReportingCount
            ? oStat.peopleReportingCount
            : 0;

          aInvolved[2].count = Math.round(nPercent * 100) + "%";
          setInvolvedupdate(aInvolved);
          /* Facilities */
          let aFacilities = [...facilitiesUpdate],
            aSubFacilities = oFacility.subFacility || [];
          aFacilities[0].count = oFacility.facilityCount
            ? oFacility.facilityCount
            : 0;

          aSubFacilities.forEach(({ type, count }) => {
            switch (type.toUpperCase()) {
              case "HOSPITALS":
                aFacilities[1].count = count;
                break;
              case "LABORATORIES":
                aFacilities[2].count = count;
                break;
              case "DOTS CENTER":
                aFacilities[3].count = count;
                break;
              default:
                aFacilities[4].count += count;
            }
          });
          setFacilitiesUpdate(aFacilities);
          /*  */
          setLoading(false);
        }
      )
      .catch((e) => {
        console.log(e);
        setLoading(false);
      });
  }, [UUID, languageId]);

  const getTotalHitsInInfo = (firebaseData) => {
    let oUniqueIds = {};
    for (let i in firebaseData) {
      for (let j in firebaseData[i]) {
        let sModule = firebaseData[i][j].module,
          sSubModule = firebaseData[i][j].submodule,
          userId = firebaseData[i][j].userId;
        if (!oUniqueIds[sModule]) {
          oUniqueIds[sModule] = {};
        }
        if (!sSubModule && sModule) {
          oUniqueIds[sModule][userId] = true;
        }
      }
    }
    let nInfo = oUniqueIds.Information
        ? Object.keys(oUniqueIds.Information).length
        : 0,
      ngetKnow = oUniqueIds.Knowyourrights
        ? Object.keys(oUniqueIds.Knowyourrights).length
        : 0;

    return nInfo + ngetKnow;
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Container className="my-3">
        <Row>
          <Col sm="12" md="3">
            <Indicator value={totalOnboarded} text="Total Onboarded" />
          </Col>
          <Col sm="12" md="3">
            <Indicator value={totalRegistered} text="Total Registered" />
          </Col>
          <Col sm="12" md="3">
            <Indicator
              value={totalReportedCases}
              text="PEOPLE REPORTED BARRIERS"
              // percentage={totalReportedCasesPercentage}
            />
          </Col>
          <Col sm="12" md="3">
            <Indicator value={activeMembers} text="Active Members" />
          </Col>
        </Row>
        <Row className="operationalstatsboxcontainer">
          <Col sm="12" md="6">
            <OperationalUpdate
              title="GET INVOLVED UPDATES"
              data={involvedupdate}
              imgPath={getInvovedImg}
              tooltip={t(
                "Gives an insight on the Number of Data points present , Number of Broadcast sent  & Percentage of people accessing 'Get Involved' module"
              )}
            />
          </Col>
          <Col sm="12" md="6">
            <OperationalUpdate
              title="GET KNOWLEDGEABLE UPDATES"
              data={knowledgeableUpdate}
              imgPath={getKnowledgeableImg}
              tooltip={t(
                "Gives an insight on  the number of contents updated  and the number of contents updated last week in the module 'Get Knowledgable'"
              )}
            />
          </Col>
          <Col sm="12" md="6">
            <OperationalUpdate
              title="“GET CONNECTED” UPDATES"
              data={connectedUpdate}
              imgPath={getConnectedImg}
              tooltip={t(
                "Gives an insight on Number of Chats present , Number of Moderations present & Number of One to One chat"
              )}
            />
          </Col>
          <Col sm="12" md="6">
            <OperationalUpdate
              title="“GET ACCESS” FACILITIES UPDATES"
              data={facilitiesUpdate}
              imgPath={getFacilityImg}
              tooltip={t(
                "Gives an insight on various facilties currently been displayed on the Near Me Map"
              )}
            />
          </Col>
        </Row>
      </Container>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
  };
};

export default connect(mapStateToProps, null)(OperationalStatistics);
