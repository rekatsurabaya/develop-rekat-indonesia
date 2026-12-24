import React, { useState, useEffect } from "react";
import { Accordion, Card, Badge } from "react-bootstrap";
import { Trans } from "react-i18next";
import Loader from "../../components/loaders/loader";
import API from "../../services";
import * as URL from "../../services/urls";
import Casedetails from "./Casedetails";
import { showAlert } from "../../components/core/errorhandling";
import { convertToLocale } from "../../helper";
import { useDispatch } from "react-redux";
import { setFilterData } from "../../actions";
import Drawer from "react-modern-drawer";
import "react-modern-drawer/dist/index.css";
import { Button } from "reactstrap";

const BadgeVariant = {
  Open: "dark",
  Declined: "danger",
  Resolved: "success",
  Validated: "info",
  Confirmed: "secondary",
  NotConfirmed: "warning",
  "Unable to resolve": "light",
  "Suspected TB case": "warning",
};
const CaseOrder = {
  0: "Open",
  1: "Validated",
  2: "Declined",
  3: "Resolved",
  4: "Confirmed",
  5: "NotConfirmed",
  6: "Unable to resolve",
  7: "Deactivate",
  8: "Suspected TB case",
};
const InboxtabMobile = ({
  cases,
  data,
  UUID,
  notificationState,
  updateData,
  loadMore,
  showOptnButton,
}) => {
  const [activeCase, setActiveCase] = useState(null);
  const [loading, setLoading] = useState(true);
  const [categories, setcategories] = useState([]);
  const [supports, setsupports] = useState([]);
  const [responderModuleFlag, setresponderModuleFlag] = useState(false);
  const [responderList, setresponderList] = useState([]);
  const [selectedIds, setSelectedIds] = useState([]);
  const [isOpen, setIsOpen] = useState(false);

  const dispatch = useDispatch();

  useEffect(() => {
    dispatch(setFilterData(null));
    return () => {
      dispatch(setFilterData(null));
    };
  }, []);

  useEffect(() => {
    setActiveCase(null);
    let oRequest = {
        communityId: UUID,
      },
      oGetUserListRequest = {
        communityId: UUID,
        roleType: ["Responder"],
      },
      oSupportList = API.post(URL.getCommunitySupportList, oRequest),
      oCatList = API.post(URL.getCommunityCategoryList, oRequest),
      oResponderModule = API.post(URL.getResponderNotificationFlag, oRequest),
      oUsersList = API.post(URL.getApplicantByCommunityId, oGetUserListRequest);
    Promise.all([oCatList, oSupportList, oResponderModule, oUsersList])
      .then(([ocatList, oSupList, oResp, oRespoUsers]) => {
        let aCatList = ocatList.data.data ? ocatList.data.data : [],
          asupList = oSupList.data.data ? oSupList.data.data : [],
          aUserList = Array.isArray(oRespoUsers.data.data)
            ? oRespoUsers.data.data
            : [];
        setcategories(aCatList);
        setsupports(asupList);
        setresponderModuleFlag(!!oResp.data.data);
        setresponderList(
          aUserList.map(({ userName, id }) => {
            return { label: userName, value: id };
          })
        );
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        alert("here comes");
        showAlert();
      });
  }, [data]);

  useEffect(() => {
    if (notificationState && notificationState.caseId) {
      setLoading(true);
      setActiveCase(null);
    }
  }, [notificationState]);

  useEffect(() => {
    if (activeCase) {
      setLoading(false);
    }
  }, [activeCase]);

  const sendtId = (data) => {
    if (!selectedIds.includes(data)) {
      // this if condition only add for envelope open and close based on UI side on click of casess
      setSelectedIds([...selectedIds, data]);
    }
    setLoading(true);
    let oRequest = {
        id: data,
      },
      oSetId = API.post(URL.updateCaseSetForService, oRequest);
    Promise.all([oSetId])
      .then(([oSetIdRes]) => {
        // let oSetIdResponse = oSetIdRes.data.data ? oSetIdRes.data.data : []
        let oSetIdResponse = oSetIdRes.data ? oSetIdRes.data : [];
        setLoading(false);
        // let list = document.querySelector(`#unique_${data} .orangeCircle`).classList
        // list.add("hideCircle");
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const toggleDrawer = () => {
    setIsOpen((prevState) => !prevState);
  };

  const setParameter = (e) => {
    updateData(e);
  };

  const computeAccordion = () => {
    let o,
      nIndex = 0,
      aCards = [];
    for (o in CaseOrder) {
      let i = CaseOrder[o];
      let nCount = 0;
      if (!data[i]) {
        // ordering of inbox
        continue;
      } else if (cases !== null) {
        nCount = cases[i];
      } else {
        nCount = data[i].length;
      }

      let sKey = `${nIndex}`,
        oCard = (
          <Card className="border-bottom" key={`card~${nIndex}`}>
            <Accordion.Toggle
              as={Card.Header}
              eventKey={sKey}
              className="d-flex justify-content-between"
              onClick={() => setParameter(i)}
            >
              <Trans>{i}</Trans>{" "}
              <Badge className="align-self-center" variant={BadgeVariant[i]}>
                {nCount}
              </Badge>
            </Accordion.Toggle>
            <Accordion.Collapse eventKey={sKey}>
              <Card.Body className="p-0" style={accordionStyle}>
                {data[i].map((oCases, index) => {
                  if (
                    oCases.caseId !== null &&
                    notificationState &&
                    notificationState.caseId === oCases.caseId &&
                    !activeCase
                  ) {
                    setActiveCase(oCases);
                  }

                  if (oCases.caseId !== null) {
                    const caseReadByUiSide = selectedIds.includes(
                      oCases.caseId
                    );
                    const postValidateStatus =
                      oCases.postValidateStatus === "Very Urgent"
                        ? "#b71c1c"
                        : oCases.postValidateStatus === "Urgent"
                        ? "#ef6c00"
                        : oCases.postValidateStatus === "Not Urgent"
                        ? "	#ffea00"
                        : "";
                    return (
                      <>
                        <div
                          key={oCases.caseId}
                          id={"unique_" + oCases.caseId}
                          className={`p-2 border-bottom case_item ${
                            activeCase && activeCase.caseId === oCases.caseId
                              ? "active"
                              : ""
                          }`}
                          onClick={() => {
                            toggleDrawer();
                            setActiveCase(oCases);
                            sendtId(oCases.caseId);
                          }}
                        >
                          <div className="d-flex w-100 justify-content-between pb-1">
                            <h6 className="mb-0 text-white">
                              {oCases.userName ? oCases.userName : "Anonymous"}
                            </h6>
                            <small>
                              <span className="badge badge-light">
                                {oCases.channel ? oCases.channel : "App"}
                              </span>
                            </small>
                            <small className="align-self-center">
                              #{oCases.caseId}
                            </small>
                          </div>
                          <div className="pb-1">
                            <small>
                              {oCases.city ? `${oCases.city},` : ""}{" "}
                              {oCases.country ? oCases.country : ""}{" "}
                            </small>
                          </div>
                          <small>
                            {convertToLocale(oCases.createdDate).format(
                              "MMM Do YYYY, h:mm a"
                            )}
                          </small>
                          <small className="float-right">
                            {oCases.y != 0 ? (
                              <Badge
                                className="align-self-center mr-2 msgcount"
                                variant={BadgeVariant[i]}
                              >
                                {oCases.y}
                              </Badge>
                            ) : (
                              ""
                            )}
                            <i
                              className={`fa ${
                                caseReadByUiSide || oCases.caseReadByAdmin
                                  ? "fa-envelope-open"
                                  : "fa-envelope"
                              }`}
                            ></i>
                            {!oCases.isRead ? (
                              <i
                                style={{ color: "#ef550a", marginLeft: "5px" }}
                                className={`fa fa-solid fa-circle orangeCircle`}
                              ></i>
                            ) : (
                              ""
                            )}
                            {postValidateStatus && (
                              <i
                                style={{
                                  color: `${postValidateStatus}`,
                                  marginLeft: "5px",
                                }}
                                className={`fa fa-solid fa-flag`}
                              ></i>
                            )}
                          </small>
                        </div>
                        {index + 2 > data[i].length && (
                          <>
                            <div className="d-flex w-100">
                              <h6 className="text-info InboxtabMobilePagination">
                                {"0 -"} {data[i].length}
                              </h6>
                              {data[i].length >= 48 && (
                                <h6
                                  className="text-info cursorPointer loadmore"
                                  onClick={() => loadMore(i)}
                                >
                                  {"Load more"}
                                </h6>
                              )}
                            </div>
                          </>
                        )}
                      </>
                    );
                  }
                })}
              </Card.Body>
            </Accordion.Collapse>
          </Card>
        );
      nIndex++;
      aCards.push(oCard);
    }
    return aCards;
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Button
        className="inboxleftBtnChild inboxMobileButton"
        variant="primary"
        onClick={toggleDrawer}
      >
        <Trans>Cases</Trans>
      </Button>
      <div className="row bg-white">
        <Drawer
          open={isOpen}
          onClose={toggleDrawer}
          direction="left"
          className="bla bla bla"
        >
          {/* <div>Hello World</div> */}
          <div className="col-12 mobileInboxCases">
            <Accordion defaultActiveKey="0">{computeAccordion()}</Accordion>
          </div>
        </Drawer>

        <div className="col-12 py-3 position-relative">
          {activeCase ? (
            <Casedetails
              data={activeCase}
              categories={categories}
              supports={supports}
              bIsSupport={categories.length > 0 || supports.length > 0}
              responderModule={responderModuleFlag}
              responderList={responderList}
              UUID={UUID}
            />
          ) : (
            <div className="text-center alert alert-warning" role="alert">
              <Trans>Please select case!</Trans>
            </div>
          )}
        </div>
      </div>
    </>
  );
};

const accordionStyle = { maxHeight: "300px", overflow: "auto" };
export default InboxtabMobile;
