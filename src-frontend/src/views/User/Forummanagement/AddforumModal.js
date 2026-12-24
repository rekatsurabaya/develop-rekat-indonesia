import React, { useState, useEffect } from "react";
import {
  Modal,
  ModalBody,
  ModalHeader,
  ModalFooter,
  CustomInput,
} from "reactstrap";
import { Button, Row, Col, Card } from "react-bootstrap";
import Select from "react-select";
import { useTranslation } from "react-i18next";
import API from "../../../services";
import * as URL from "../../../services/urls";
import CloudinaryService from "../../../services/cloudinary";
import Loader from "../../../components/loaders/loader";
import InputComponent from "../../../components/Custom/InputComponent";
import { qaBranches } from "../../../services/CommunitySpecific";
const AddforumModal = ({
  isOpen,
  toggleModal,
  isEdit,
  UUID,
  onSubmit,
  currentGroup,
  currentGroupUsers,
}) => {
  const [t] = useTranslation();
  const [groupName, setgroupName] = useState(
    isEdit ? currentGroup.groupName : ""
  );
  const [description, setdescription] = useState("");
  const [groupIcon, setgroupIcon] = useState(
    isEdit ? currentGroup.urlOfIcon : ""
  );
  const [users, setUsers] = useState([]);
  const [usersRoleType, setusersRoleType] = useState([]);
  const [groupMembers, setgroupMembers] = useState([]);
  const [isActive, setisActive] = useState(
    isEdit ? currentGroup.isactive : true
  );
  const [isAudioSwitchEnabled, setIsAudioSwitchEnabled] = useState(
    isEdit ? currentGroup.isVoiceNoteEnabled : false
  );
  const [isModeratorRequired, setModerator] = useState(
    isEdit ? currentGroup.isModeratorRequired : false
  );
  const [pollEnable, setPollEnable] = useState(
    isEdit ? currentGroup.pollEnable : false
  );
  const [loading, setLoading] = useState(true);
  const [moderatorUserList, setModeratorUserList] = useState([]);
  const [selectedmoderatorUserList, setmoderators] = useState([]);
  const [selectedRoleList, setselectedRoleList] = useState([]);
  const [moderatorSelector, setmoderatorSelector] = useState([]);
  const [selecorg, setselecorg] = useState("");
  const [appli, setappli] = useState([]);
  const [orgdata, setorgdata] = useState([]);

  useEffect(() => {
    setselecorg(
      currentGroup && currentGroup.organisation
        ? { label: currentGroup.organisation, value: currentGroup.organisation }
        : ""
    );
    let oRequest = {
      communityId: UUID,
      roleType: ["Applicant", "Patient"],
    };

    let UsersByCommunityId = API.post(URL.getUsersByCommunityId, oRequest),
      MasterRoleTypeList = API.post(URL.getMasterRoleTypeList);
    Promise.all([UsersByCommunityId, MasterRoleTypeList])
      .then(([data, masterdata]) => {
        console.log(data, masterdata.data.data);
        let aData = data.data.data ? data.data.data : [],
          aUsers = [],
          aUserMaster = [],
          aMasterdata = masterdata.data.data ? masterdata.data.data : [];
        aData.forEach((e) => {
          // if (e.nickName) {
          //     aUsers.push({ ...e, label: e.nickName, value: e.id })
          // }
          aUsers.push({
            ...e,
            label: e.userName || `${t("Anonymous")}_${e.id}`,
            value: e.id,
          });
        });

        aMasterdata.forEach((e) => {
          // if (e.nickName) {
          //     aUsers.push({ ...e, label: e.nickName, value: e.id })
          // }
          aUserMaster.push({ ...e, label: e.roleType, value: e.id });
        });
        setusersRoleType(aUserMaster);
        setUsers(aUsers);
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
      });

    let request = {
      communityId: UUID,
      roleType: ["SuperAdmin", "Admin", "Provider"],
    };

    API.post(URL.getUsersForForumGroupByCommunityId, request)
      .then(({ data }) => {
        let aUsers = [];
        let aSelectedUser = [];
        data.data.forEach((e) => {
          aUsers.push({
            ...e,
            label: e.nickName || `${t("Anonymous")}_${e.id}`,
            value: e.id,
          });
          if (e.forumGroupApproved) {
            aSelectedUser.push({
              ...e,
              label: e.nickName || `${t("Anonymous")}_${e.id}`,
              value: e.id,
            });
          }
        });

        setmoderators(aSelectedUser);
        setModeratorUserList(aUsers);
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
      });
    let oGetUserListRequest = {
      communityId: UUID,
    };
    API.post(URL.getOrganizationForCommunity, oGetUserListRequest)
      .then((res) => {
        if (res.data.data == null) {
          setorgdata([]);
        } else {
          let aData = [];
          res.data.data.masterOrganizationList.map((o) => {
            aData.push({ label: o.name, value: o.name });
          });
          // console.log(aData)
          setorgdata(aData);
        }

        setLoading(false);
      })
      .catch((err) => {
        setorgdata([]);
      });

    let aRequest = {
      communityId: UUID,
      registrationInfoFlag: true,
      roleType: ["Applicant"],
    };

    let applicantAPI = API.post(URL.getApplicantByCommunityId, aRequest);
    Promise.all([applicantAPI])
      .then(([applicants]) => {
        setappli(applicants.data.data);
      })
      .catch((e) => {
        //   showAlert(e);
      });
  }, [UUID]);

  useEffect(() => {
    if (users != undefined) {
      let aSelectedUser = [];
      users.map((i, v) => {
        if (selectedRoleList.roleType == i.roleType) {
          console.log(i);
          aSelectedUser.push({ ...i, label: i.label, value: i.id });
          //setModeratorUserList
        } else {
          aSelectedUser = [];
        }
      });
      setModeratorUserList(aSelectedUser);
    }
  }, [selectedRoleList]);

  useEffect(() => {
    if (currentGroupUsers.length > 0) {
      let aUsers = [];
      currentGroupUsers.forEach((e) => {
        aUsers.push({
          ...e,
          label: e.userName || `${t("Anonymous")}_${e.id}`,
          value: e.id,
        });
      });
      setgroupMembers(aUsers);
    }
  }, [currentGroupUsers.length]);

  useEffect(() => {
    let aUsers = [];
    if (currentGroup != null) {
      moderatorUserList.forEach((j) => {
        if (currentGroup.moderatorUserId == j.id) {
          aUsers.push({
            ...j,
            label: j.userName || `${t("Anonymous")}_${j.id}`,
            value: j.id,
          });
        }
      });
    }

    setmoderatorSelector(aUsers);
  }, [currentGroup, moderatorUserList]);

  const handleFileChange = ({ target }) => {
    setLoading(true);
    let oRequest = {
        communityid: UUID,
      },
      oFile = target.files[0];
    API.post(URL.getDashboardConfigurationByCommunityId, oRequest)
      .then(({ data }) => {
        console.log(data);
        let oCommData = data.data;
        if (oFile) {
          let cloundName = oCommData.cloudinaryCloudName,
            cloundPreset = oCommData.cloudinaryPreset;

          const dataForm = new FormData();
          dataForm.append("upload_preset", cloundPreset);
          dataForm.append("file", oFile);
          CloudinaryService.post(`/${cloundName}/upload`, dataForm)
            .then(({ data }) => {
              setgroupIcon(data.secure_url);
              setLoading(false);
            })
            .catch((error) => {
              setLoading(false);
            });
        } else {
          setLoading(false);
        }
      })
      .catch((error) => {
        setLoading(false);
      });
  };

  const addusergrp = (e) => {
    setselecorg(e);
    addusertogrp(e);
  };

  const addusertogrp = (e) => {
    var userarr = [];
    appli.map((a) => {
      if (
        a.registrationInfoList.registrationInfo &&
        a.registrationInfoList.registrationInfo.length > 0
      ) {
        a.registrationInfoList.registrationInfo.forEach((r) => {
          if (
            (r.name.toLowerCase() == "what network are you with?" ||
              r.name.toLowerCase() == "please select your country") &&
            r.response.length > 0
          ) {
            // console.log("selectuser",a,r,e)
            var resp = r.optionMap[r.response[0]];
            if (resp == e.value) {
              userarr.push(a);
            }
          }
        });
      }
    });
    var filteruser = [];
    if (userarr.length > 0) {
      userarr.map((u) => {
        filteruser.push(users.filter((f) => f.id == u.id)[0]);
      });
    }
    setgroupMembers(filteruser);
  };

  const handleSubmit = () => {
    setLoading(true);
    let aMembers = [];
    console.log(groupMembers);
    groupMembers.forEach((e) => {
      delete e.value;
      delete e.label;
      aMembers.push({ ...e });
    });
    console.log(aMembers);
    onSubmit({
      groupName,
      description,
      groupMembers: aMembers,
      groupIcon,
      isActive,
      isAudioSwitchEnabled,
      isModeratorRequired,
      moderatorSelector,
      pollEnable,
      selectedRoleList,
      selecorg,
    });
  };
  return (
    <>
      <Loader isLoading={loading} />
      <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
        <ModalHeader toggle={toggleModal}>
          {isEdit ? t("Edit Forum") : t("Add Forum")}

          <Button variant="primary" onClick={toggleModal}>
            <i className=" fa fa-window-close "></i>
          </Button>
        </ModalHeader>
        <ModalBody>
          <Card className="border-0">
            <Card.Body>
              <Row>
                <Col sm="12">
                  <div className="form-group">
                    <label className="control-label">{t("Group Name")}</label>
                    <InputComponent
                      type="text"
                      name="groupname"
                      placeholder={t("Enter Group Name")}
                      className="form-control"
                      value={groupName}
                      onChange={({ target }) => setgroupName(target.value)}
                    />
                  </div>
                </Col>
                <Col sm="12">
                  <div className="form-group">
                    <label className="control-label">
                      {t("Group Description")}
                    </label>
                    <InputComponent
                      type="text"
                      name="description"
                      placeholder={t("Enter Group Description")}
                      className="form-control"
                      value={description}
                      onChange={({ target }) => setdescription(target.value)}
                    />
                  </div>
                </Col>
                {qaBranches.includes(UUID) && (
                  <Col sm="12">
                    <div className="form-group">
                      <label className="control-label">
                        {t("Select organisation")}
                      </label>
                      <Select
                        isMulti={false}
                        name=""
                        value={selecorg}
                        onChange={(e) => addusergrp(e)}
                        options={orgdata}
                      />
                    </div>
                  </Col>
                )}
                <Col sm="12">
                  <div className="form-group">
                    <label className="control-label">{t("Select Users")}</label>
                    <Select
                      isMulti={true}
                      name="forumusers"
                      value={groupMembers}
                      onChange={(e) => setgroupMembers(e)}
                      options={users}
                    />
                  </div>
                </Col>
              </Row>
              <Row>
                <Col sm="3">
                  <div className="form-group">
                    <label>{t("Group Icon")}</label>
                    <InputComponent
                      type="file"
                      name="groupIcon"
                      className="communityLogo_fileupload form-control-file"
                      accept=".jpg, .jpeg, .png"
                      onChange={handleFileChange}
                    />
                    <Button variant="link" onClick={(e) => setgroupIcon("")}>
                      {t("Clear")}
                    </Button>
                  </div>
                </Col>
                <Col className="logoThumbnails text-right my-2" sm="3">
                  <img
                    alt=""
                    src={groupIcon}
                    className="img-responsive noImage"
                    onError={(e) => {
                      e.target.src = require("../../../assets/images/no-image.png");
                    }}
                  />
                </Col>
                <Col sm="3">
                  <div className="form-group">
                    <label>{t("Active")}</label>
                    <CustomInput
                      type="switch"
                      id="CustomSwitch_1"
                      name="customswitch"
                      checked={isActive}
                      onChange={({ target }) => {
                        setisActive(target.checked);
                      }}
                    />
                  </div>
                </Col>
                <Col sm="3">
                  <div className="form-group">
                    <label>{t("Voice Note")}</label>
                    <CustomInput
                      type="switch"
                      id="audio-switch"
                      name="audioSwitch"
                      checked={isAudioSwitchEnabled}
                      onChange={({ target }) => {
                        setIsAudioSwitchEnabled(target.checked);
                      }}
                    />
                  </div>
                </Col>
              </Row>
              <Row>
                <Col sm="6">
                  <div className="form-group">
                    <label>{t("Enable Moderator")}</label>
                    <CustomInput
                      type="switch"
                      id="ModeratorCustomSwitch_2"
                      name="moderatorCustomswitch2"
                      checked={isModeratorRequired}
                      onChange={({ target }) => {
                        setModerator(target.checked);
                      }}
                    />
                  </div>
                </Col>
                <Col sm="6">
                  <div className="form-group">
                    <label>{t("Enable Poll")}</label>
                    <CustomInput
                      type="switch"
                      id="pollEnableSwitch"
                      name="pollEnableswitch"
                      checked={pollEnable}
                      onChange={({ target }) => {
                        setPollEnable(target.checked);
                      }}
                    />
                  </div>
                </Col>
                {/*
                                    isModeratorRequired &&
                                    <Col sm="6">
                                        <div className="form-group">
                                            <label className="control-label">{t('Select Role Type')}</label>
                                            <Select
                                                isMulti={false}
                                                name="roletype"
                                                value={selectedRoleList}
                                                onChange={e => setselectedRoleList(e)}
                                                options={usersRoleType}
                                            />
                                        </div>
                                    </Col>*/}

                {isModeratorRequired && (
                  <Col sm="6">
                    <div className="form-group">
                      <label className="control-label">
                        {t("Select Moderator Users")}
                      </label>
                      <Select
                        isMulti={false}
                        name="moderator"
                        value={moderatorSelector}
                        onChange={(e) => setmoderatorSelector(e)}
                        options={moderatorUserList}
                      />
                    </div>
                  </Col>
                )}
              </Row>
            </Card.Body>
          </Card>
        </ModalBody>
        <ModalFooter>
          <Button variant="danger" onClick={toggleModal}>
            {t("Cancel")}
          </Button>
          <Button
            variant="primary"
            disabled={!groupName}
            onClick={handleSubmit}
          >
            {isEdit ? t("Save") : t("Add")}
          </Button>
        </ModalFooter>
      </Modal>
    </>
  );
};

export default AddforumModal;
