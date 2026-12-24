import React, { useState, useEffect } from "react";
import { connect } from "react-redux";
import { Button, Accordion, Card, Row, Col } from "react-bootstrap";
import { useTranslation } from "react-i18next";
import {
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
} from "reactstrap";
import InfoModal from "./InfoModal";
import * as URL from "../../../services/urls";
import API from "../../../services";
import Loader from "../../../components/loaders/loader";
import {
  successWarning,
  showAlert,
} from "../../../components/core/errorhandling";
import CloneCmsModal from "./CloneCmsModal";
import Broadcastupdates from "./Broadcastupdates";
import pinfilledwhite from "../../../assets/images/icons/pinfilledwhite.svg";
import pinoutlinedwhite from "../../../assets/images/icons/pinoutlinedwhite.svg";

const GetInformation = ({
  communityData,
  languageId,
  goToNext,
  nextTab,
  isCloningAVailable,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [modal, setModal] = useState(false);
  const [baseContentId, setBaseContentId] = useState(1);
  const [baseNode, setBaseNode] = useState(null);
  const [dataStore, setDataStore] = useState([]);
  const [isEdit, setIsEdit] = useState(false);
  const [currentNode, setCurrentnode] = useState(null);
  const [reloadPage, setReloadPage] = useState(false);
  const [isLangDropdownOpen, setisLangDropdownOpen] = useState(false);
  const [selectedLang, setselectedLang] = useState(
    communityData.communityLanguageLinking[0]
  );
  const [defaultLanguage, setdefaultLanguage] = useState(
    communityData.communityLanguageLinking.filter((e) => e.isDefault)[0] ||
      communityData.communityLanguageLinking[0]
  );
  const { masterRoleType } = communityData;
  const [roleType, setRoleType] = useState(masterRoleType.roleType);
  const [cmsModal, setcmsModal] = useState(false);
  const [broadcastModal, setbroadcastModal] = useState(false);
  const [contenttoBeBroadcasted, setcontenttoBeBroadcasted] = useState(null);
  const [pinnedDataArr, setPinnedDataArr] = useState([]);
  const [remove, setRemove] = useState(true);
  const [scrollXPosition, setScrollXPosition] = useState();
  const [scrollYPosition, setScrollYPosition] = useState();

  useEffect(() => {
    if (defaultLanguage.languageId === selectedLang.languageId) {
      setDataStore([]);
      setLoading(true);
      loadContentForDashboard();
      loadContentpinned();
    }
  }, [communityData, baseContentId, reloadPage, selectedLang]);

  /* check  */
  useEffect(() => {
    if (defaultLanguage.languageId !== selectedLang.languageId) {
      setDataStore([]);
      setLoading(true);
      let oRequest = {
        contentId: 1,
        parentId: 0,
        communityId: communityData.communityId,
        languageId: selectedLang.languageId,
      };
      API.put(URL.checkIfChildPresent, oRequest)
        .then(({ data }) => {
          let nId = data.data;
          if (nId) {
            loadContentForDashboard();
          } else {
            successWarning(
              "Copy",
              t("Do You want to copy default language information"),
              (willDelete) => {
                if (willDelete) {
                  copyContentToAnotherLang();
                } else {
                  setLoading(false);
                }
              }
            );
          }
          // setLoading(false);
        })
        .catch((e) => {
          setLoading(false);
          showAlert();
        });
    }
  }, [selectedLang, reloadPage]);

  const copyContentToAnotherLang = () => {
    let oRequest = {
      communityId: communityData.communityId,
      contentType: "cms",
      defaultLanguageId: defaultLanguage.languageId,
      targetLanguageId: selectedLang.languageId,
    };
    API.post(URL.copyContentToAnotherLanguage, oRequest)
      .then(({ data }) => {
        loadContentForDashboard();
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const loadContentForDashboard = () => {
    let oRequest = {
      communityId: communityData.communityId,
      contentId: baseContentId,
      languageId: selectedLang.languageId,
      roleId: communityData.roleId,
      userId: communityData.userId,
    };
    API.post(URL.getContentForDashboard, oRequest)
      .then(({ data }) => {
        if (data.data) {
          let oData = data.data,
            { contentId } = oData;
          computedatstore(oData);
          setBaseContentId(contentId);
          setBaseNode(oData);
        } else {
          /*  for multilingual  */
          let oData = {
            contentId: 1,
            parentId: 0,
            contentName: "Get Information",
            contentList: [],
            communityId: communityData.communityId,
            childs: [],
          };
          computedatstore(oData);
          setBaseContentId(1);
          setBaseNode(oData);
        }
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const loadContentpinned = (langID = selectedLang) => {
    let oRequest = {
      communityId: communityData.communityId,
      languageId: langID.languageId,
      getIsPinned: true,
    };
    API.post(URL.getPinnedCmsData, oRequest)
      .then(({ data }) => {
        if (data.data) {
          let arr = data.data.filter((val) => val.isPin == true);
          setPinnedDataArr(arr);
        }
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const computedatstore = (p_data) => {
    let {
        contentName,
        childs,
        contentId,
        contentList,
        hasChild,
        parentId,
        id,
        isactive,
        socialEnable,
        isPinData,
      } = p_data,
      oStore = {
        contentName,
        contentId,
        contentList,
        hasChild: hasChild || childs.length > 0,
        parentId,
        id,
        childs: [],
        isactive,
        socialEnable,
        isPinData,
      };
    childs.forEach((element) => {
      let {
        contentName,
        contentId,
        contentList,
        hasChild,
        parentId,
        id,
        isactive,
        socialEnable,
        isPinData,
      } = element;
      oStore.childs.push({
        contentName,
        contentId,
        contentList,
        hasChild,
        parentId,
        id,
        isactive,
        socialEnable,
        isPinData,
      });
    });
    setDataStore([oStore]);
  };

  const addChildToStore = (p_store, p_childs, p_id) => {
    let i,
      nLen = p_store.length;
    for (i = 0; i < nLen; i++) {
      let { contentId } = p_store[i];

      if (contentId === p_id) {
        p_store[i].childs = p_childs;
      } else {
        if (p_store[i].childs) {
          addChildToStore(p_store[i].childs, p_childs, p_id);
        }
      }
    }
    return p_store;
  };

  const updateStore = (p_store, p_child) => {
    let i,
      nLen = p_store.length,
      childId = p_child.contentId;
    for (i = 0; i < nLen; i++) {
      let { contentId } = p_store[i];

      if (contentId === childId) {
        p_store[i] = { ...p_child, hasChild: Array.isArray(p_child.childs) };
      } else {
        if (p_store[i].childs) {
          updateStore(p_store[i].childs, p_child);
        }
      }
    }
    return p_store;
  };

  const saveContentState = (p_data) => {
    let aStore = dataStore.slice();
    updateStore(aStore, p_data);
    setDataStore(aStore);
    setLoading(false);
  };

  /* const findParentNode = (store,node) => {
        let i,nLen = store.length;
        for(i = 0;i < nLen; i++){
            if(store[i].contentId === node.contentId){
                return null
            }else{
                let childs = store[i].childs || [],
                    oTemp = childs.filter(({contentId}) => contentId === node.contentId)[0]
                if(oTemp){
                    setCurrentParent({...store[i]});
                    return
                }else{
                    findParentNode(childs,node)
                }
            }
        }
    } */

  const accordionToggle = (e) => {
    let oData = e.target.dataset;
    if (oData.haschild === "true" && oData.childloaded === "false") {
      setLoading(true);
      let oRequest = {
        communityId: communityData.communityId,
        contentId: oData.id * 1,
        languageId: selectedLang.languageId,
        roleId: communityData.roleId,
        userId: communityData.userId,
      };
      API.post(URL.getContentForDashboard, oRequest)
        .then(({ data }) => {
          let oData = data.data;
          let { contentId, childs } = oData,
            aChilds = [];
          childs.forEach((element) => {
            let { contentName, contentId, contentList, hasChild } = element;
            aChilds.push({ contentName, contentId, contentList, hasChild });
          });
          let oStore = addChildToStore(dataStore, childs, contentId);
          setDataStore(oStore);
          setLoading(false);
        })
        .catch((e) => {
          setLoading(false);
          showAlert();
        });
    }
  };

  const checkIfChildExist = (p_node) => {
    setLoading(true);
    let { contentId, parentId } = p_node,
      oRequest = {
        contentId: contentId,
        parentId: parentId,
        communityId: communityData.communityId,
        languageId: selectedLang.languageId,
      };
    API.put(URL.checkIfChildPresent, oRequest)
      .then(({ data }) => {
        let nId = data.data;
        if (nId) {
          p_node = { ...p_node, id: nId };
        }
        setCurrentnode(p_node);
        setScrollYPosition(window.pageYOffset);
        toggleModal();
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const addBaseNode = () => {
    setCurrentnode({ ...baseNode });
    setIsEdit(false);
    setScrollYPosition(window.pageYOffset);
    toggleModal();
  };

  const onAddClick = (e, p_node) => {
    e.stopPropagation();
    setIsEdit(false);
    checkIfChildExist(p_node);
  };

  const onEditClick = (e, p_node) => {
    e.stopPropagation();
    setIsEdit(true);
    checkIfChildExist(p_node);
  };

  const onDeleteClick = (e, p_node) => {
    e.stopPropagation();
    setScrollYPosition(window.pageYOffset);
    successWarning(
      p_node.contentName,
      t("Do you want to delete information, it won't be recoverable"),
      (willDelete) => {
        if (willDelete) {
          setLoading(true);
          let { contentId, parentId } = p_node,
            oRequest = {
              contentId: contentId,
              parentId: parentId,
              communityId: communityData.communityId,
              languageId: selectedLang.languageId,
            };

          API.put(URL.deleteContentFromDashboard, oRequest)
            .then(({ data }) => {
              saveContentState(data.data);
              // setReloadPage((prev) => !prev);
            })
            .catch((e) => {
              setLoading(false);
              showAlert();
            });
          setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
        }
      }
    );
  };

  const onMoveContent = (e, node, p_parent, p_curIndex, p_targetIndex) => {
    e.stopPropagation();
    let { childs, parentId, contentId } = p_parent,
      aMaped = childs.map(({ contentId }) => contentId),
      nMapedLen = aMaped.length,
      nTarget =
        p_targetIndex === -1
          ? nMapedLen - 1
          : p_targetIndex > nMapedLen - 1
          ? 0
          : p_targetIndex;
    if (nMapedLen !== 1) {
      setLoading(true);
      aMaped.splice(p_curIndex, 1);
      aMaped.splice(nTarget, 0, node.contentId);
      let oRequest = {
        contentId: contentId,
        parentId: parentId,
        communityId: communityData.communityId,
        languageId: selectedLang.languageId,
      };
      API.put(URL.checkIfChildPresent, oRequest)
        .then(({ data }) => {
          let nId = data.data;
          if (nId) {
            let oSeqReq = {
              communityId: communityData.communityId,
              contentId: contentId,
              id: nId,
              languageId: selectedLang.languageId,
              parentId: parentId,
              childIds: aMaped,
              changeSequenceForOtherLang: true,
            };
            API.put(URL.changeSequenceForContent, oSeqReq).then(({ data }) => {
              saveContentState(data.data);
              // setReloadPage((prev) => !prev);
            });
          }
        })
        .catch((e) => {
          setLoading(false);
          showAlert();
        });
    }
  };

  const handleModal = (p_data) => {
    if (!isEdit) {
      addInformation(p_data, { ...currentNode });
    } else {
      editInformation(p_data, { ...currentNode });
    }
    toggleModal();
  };

  const addInformation = (p_child, p_parent) => {
    setLoading(true);

    let oData = {},
      nParent = undefined,
      aPaths = [];
    findParentNode(dataStore[0].childs, true, oData, aPaths);
    let sPath = aPaths.filter((e) => {
      let aSplit = e.split("-"),
        nInd = aSplit.length - 1;
      return aSplit[nInd] * 1 === p_parent.contentId * 1;
    });
    for (let j in oData) {
      if (oData[j].indexOf(p_parent.contentId) > -1) {
        nParent = j;
        break;
      }
    }
    setcontenttoBeBroadcasted({
      ...p_parent,
      root: nParent,
      path: sPath[0] ? sPath[0].split("-") : [],
    });

    let { id, contentId, parentId, contentName, contentList } = p_parent,
      {
        title,
        shortdesc,
        sourceLabel,
        organisationName,
        country,
        sourceURL,
        longdesc,
        logoUrl,
        logoName,
        description,
        backgroundImage,
        infographics,
        socialMediaLike,
        socialMediaComment,
      } = p_child,
      oRequest = {
        id: id,
        communityId: communityData.communityId,
        contentId: contentId,
        parentId: parentId,
        contentName: contentName,
        contentList: contentList,
        hasChild: true,
        contentType: "cms",
        copyToOtherLanguages: true,
        childs: [
          {
            parentId: contentId,
            contentName: title,
            contentList: [
              {
                logo: logoName,
                title: title,
                shortDesc: shortdesc,
                sourceLabel: sourceLabel,
                sourceURL: sourceURL,
                longDesc: longdesc,
                organisationName,
                country,
                description: description,
                logoURL: logoUrl,
                backgroundImage: backgroundImage,
                infographics: infographics,
              },
            ],
            hasChild: false,
          },
        ],
        languageId: selectedLang.languageId,
        likeEnable: socialMediaLike,
        commentEnable: socialMediaComment,
      };
    API.post(URL.addContentFromDashboard, oRequest)
      .then(({ data }) => {
        saveContentState(data.data);
        setTimeout(() => toggleBroadCastModal(), 1000);

        if (data.data && data.data.childs.length > 0) {
          let request = data.data.childs[data.data.childs.length - 1];
          request.communityId = data.data.communityId;
          request.languageId = data.data.languageid;
          API.post(URL.addUpdatePinnedCmsData, request)
            .then(({ res }) => {})
            .catch((e) => {
              console.log(e);
            });
        }
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const findParentNode = (
    store,
    isParent,
    p_data,
    p_path,
    p_parent,
    p_sNext = ""
  ) => {
    store.forEach(({ contentId, childs }) => {
      if (isParent) {
        p_parent = contentId;
        p_data[contentId] = [];
        p_path.push(contentId.toString());
      } else {
        p_data[p_parent].push(contentId);
        p_path.push(p_sNext ? `${p_sNext}-${contentId}` : contentId);
      }
      if (childs && childs.length) {
        findParentNode(
          childs,
          false,
          p_data,
          p_path,
          p_parent,
          p_sNext ? `${p_sNext}-${contentId}` : contentId
        );
      }
    });
  };

  const editInformation = (p_edited, p_node) => {
    setLoading(true);
    let oData = {},
      nParent = undefined,
      aPaths = [];
    findParentNode(dataStore[0].childs, true, oData, aPaths);
    let sPath = aPaths.filter((e) => {
      let aSplit = e.split("-"),
        nInd = aSplit.length - 1;
      return aSplit[nInd] * 1 === p_node.contentId * 1;
    });
    for (let j in oData) {
      if (oData[j].indexOf(p_node.contentId) > -1) {
        nParent = j;
        break;
      }
    }
    setcontenttoBeBroadcasted({
      ...p_node,
      root: nParent,
      path: sPath[0].split("-"),
    });
    let { contentId, parentId, hasChild } = p_node,
      {
        title,
        logoName,
        shortdesc,
        sourceLabel,
        sourceURL,
        organisationName,
        country,
        longdesc,
        description,
        logoUrl,
        backgroundImage,
        infographics,
        socialMediaLike,
        socialMediaComment,
      } = p_edited,
      oRequest = {
        contentId: contentId,
        parentId: parentId,
        contentName: title,
        hasChild: hasChild,
        contentList: [
          {
            logo: logoName,
            title: title,
            shortDesc: shortdesc,
            sourceLabel,
            sourceURL,
            organisationName,
            country,
            longDesc: longdesc,
            description: description,
            logoURL: logoUrl,
            backgroundImage: backgroundImage,
            infographics: infographics,
            likeEnable: socialMediaLike,
            commentEnable: socialMediaComment,
          },
        ],
        communityId: communityData.communityId,
        languageId: selectedLang.languageId,
        likeEnable: socialMediaLike,
        commentEnable: socialMediaComment,
      };
    API.put(URL.updateContentFromDashboard, oRequest)
      .then(({ data }) => {
        /* saving state */
        saveContentState(data.data);
        /* commented */
        // setReloadPage((prev) => !prev);
        setTimeout(() => toggleBroadCastModal(), 1000);
        // toggleBroadCastModal();
        oRequest.isActive = p_node.isactive;
        API.post(URL.addUpdatePinnedCmsData, oRequest)
          .then(({ res }) => {})
          .catch((e) => {
            console.log(e);
          });
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const toggleModal = () => {
    if (modal) {
      setCurrentnode(null);
      setIsEdit(false);
      setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
    }
    setModal((prev) => !prev);
    setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
  };

  const handleActivation = (e, p_node) => {
    e.stopPropagation();
    setLoading(true);
    let { contentId, parentId, isactive } = p_node,
      oRequest = {
        communityId: communityData.communityId,
        contentId: contentId,
        isActive: !isactive,
        languageId: selectedLang.languageId,
        parentId: parentId,
      };

    API.post(URL.activeInactiveContent, oRequest)
      .then(({ data }) => {
        successWarning(
          "Confirmation",
          "Successfully updated status.",
          "",
          "Ok"
        );
        saveContentState(data.data);
        oRequest.contentList = p_node.contentList;
        oRequest.contentName = p_node.contentName;
        oRequest.hasChild = p_node.hasChild;
        oRequest.socialEnable = p_node.socialEnable;
        API.post(URL.addUpdatePinnedCmsData, oRequest)
          .then(({ res }) => {})
          .catch((e) => {
            console.log(e);
          });
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
        showAlert();
      });
  };

  const overWritedefault = () => {
    successWarning(
      "Overwrite",
      t("Do You want to overwrite default language information"),
      (willDelete) => {
        if (willDelete) {
          setLoading(true);
          copyContentToAnotherLang();
        }
      }
    );
  };

  const setPinnedContent = (e) => {
    setLoading(true);
    let oRequest = e;
    oRequest.isPinData = !e.isPinData;
    oRequest.communityId = communityData.communityId;
    oRequest.languageId = selectedLang.languageId;

    API.put(URL.updateContentFromDashboard, oRequest)
      .then(({ data }) => {
        if (data.data && data.status && data.status == "200") {
          let oData = data.data;

          oRequest.isPin = oRequest.isPinData;
          oRequest.isActive = oRequest.isactive;
          API.post(URL.addUpdatePinnedCmsData, oRequest)
            .then(({ res }) => {
              // loadContentForDashboard(); // Commenting this for IN-5046
              loadContentpinned();
            })
            .catch((e) => {
              console.log(e);
            });
        }
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const resetPinnedContent = (e) => {
    setLoading(true);
    let oRequest = e;

    oRequest.isPin = !e.isPin;
    oRequest.communityId = communityData.communityId;
    oRequest.languageId = selectedLang.languageId;
    oRequest.isActive = e.isactive;

    API.post(URL.addUpdatePinnedCmsData, oRequest)
      .then(({ res }) => {
        oRequest.isPinData = oRequest.isPin;
        API.put(URL.updateContentFromDashboard, oRequest)
          .then(({ data }) => {
            if (data.data && data.status && data.status == "200") {
              loadContentForDashboard();
              loadContentpinned();
            }
          })
          .catch((e) => {
            console.log(e);
          });
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const fetchPinnedContent = (languageDt) => {
    setselectedLang(languageDt);
    loadContentpinned(languageDt);
  };

  const renderAccordion = (p_childs, p_id, p_parent) => {
    const oAccord = p_childs.map((e, index) => {
      let {
        contentId,
        contentList,
        contentName,
        hasChild,
        childs,
        isactive,
        isPinData,
      } = e;
      return (
        <Card key={contentId}>
          <a>
            <Accordion.Toggle
              as={Card.Header}
              eventKey={contentId}
              onClick={accordionToggle}
              data-id={contentId}
              data-haschild={hasChild}
              data-childloaded={childs !== undefined}
              data-parent={p_id}
              className="pinnedAccordian"
            >
              <p className="accordianTxt">{contentName}</p>
              <div className="float-right">
                <>
                  <button
                    className="btn btn-sm btn-custom bg-transparent pinwhitebtn"
                    type="button"
                    title="Pin Content"
                    onClick={(evt) => {
                      setPinnedContent(e);
                    }}
                  >
                    {isactive ? (
                      <img
                        src={isPinData ? pinfilledwhite : pinoutlinedwhite}
                        className="pinnedimage"
                      />
                    ) : (
                      ""
                    )}
                  </button>
                  <button
                    className="btn btn-sm btn-custom bg-transparent"
                    type="button"
                    title="Move Content Down"
                    onClick={(evt) =>
                      onMoveContent(evt, e, p_parent, index, index + 1)
                    }
                  >
                    <i className="fa fa-long-arrow-alt-down"></i>
                  </button>
                  <button
                    className="btn btn-sm btn-custom bg-transparent"
                    type="button"
                    title="Move Content Up"
                    onClick={(evt) =>
                      onMoveContent(evt, e, p_parent, index, index - 1)
                    }
                  >
                    <i className="fa fa-long-arrow-alt-up"></i>
                  </button>
                </>
                {roleType === "SuperAdmin" && (
                  <button
                    className="btn btn-sm btn-custom bg-transparent"
                    type="button"
                    title="Delete Content"
                    onClick={(evt) => onDeleteClick(evt, e)}
                  >
                    <i className="fa fa-trash"></i>
                  </button>
                )}
                <button
                  className="btn btn-sm btn-custom bg-transparent mx-1"
                  type="button"
                  title="Edit Content"
                  onClick={(evt) => onEditClick(evt, e)}
                >
                  <i className="fa fa-pencil-alt"></i>
                </button>

                <button
                  className="btn btn-sm btn-custom bg-transparent"
                  type="button"
                  title="Add Content"
                  onClick={(evt) => onAddClick(evt, e)}
                >
                  <i className="fa fa-plus"></i>
                </button>
                <button
                  className={`mx-1 btn btn-sm ${
                    isactive ? "bg-success" : "bg-danger"
                  }`}
                  type="button"
                  title="Toggle Activation"
                  onClick={(evt) => handleActivation(evt, e)}
                >
                  {/* {isactive ? <i className="fa fa-ban"></i> : <i className="fa fa-check"></i>} */}
                  {isactive ? t("Active") : t("In Active")}
                </button>
              </div>
            </Accordion.Toggle>
          </a>
          <Accordion.Collapse eventKey={contentId} data-id={contentId}>
            <Card.Body>
              <div className="my-3">
                {contentList &&
                  contentList.map(
                    ({
                      shortDesc,
                      sourceLabel,
                      sourceURL,
                      title,
                      description,
                      longDesc,
                    }) => {
                      return (
                        <div key={contentName}>
                          {/* <h6>{title}</h6> */}
                          <div
                            className="mb-2"
                            dangerouslySetInnerHTML={{ __html: shortDesc }}
                          ></div>
                          <div
                            className="mb-2"
                            dangerouslySetInnerHTML={{ __html: longDesc }}
                          ></div>
                          <div
                            className="mb-2"
                            dangerouslySetInnerHTML={{ __html: description }}
                          ></div>
                          <div
                            className="mb-2"
                            dangerouslySetInnerHTML={{ __html: sourceLabel }}
                          ></div>
                          <div
                            className="mb-2"
                            dangerouslySetInnerHTML={{ __html: sourceURL }}
                          ></div>
                        </div>
                      );
                    }
                  )}
              </div>
              {hasChild &&
                childs &&
                childs.length > 0 &&
                renderAccordion(childs, contentId, e)}
            </Card.Body>
          </Accordion.Collapse>
        </Card>
      );
    });
    return <Accordion key={p_id}>{oAccord}</Accordion>;
  };

  const toggleCMSModal = () => {
    setScrollYPosition(window.pageYOffset);
    setcmsModal((prev) => !prev);
    setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
  };
  const cloneContent = (p_data) => {
    let aCloneList = [];
    for (let i in p_data) {
      for (let j in p_data[i]) {
        if (p_data[i][j]) {
          aCloneList.push({ communityId: i, contentId: j * 1 });
        }
      }
    }
    let oRequest = {
      cloneContentList: aCloneList,
      languageId: languageId,
      targetCommunityId: communityData.communityId,
    };
    if (aCloneList.length > 0) {
      setLoading(true);
      API.post(URL.cloneMultipleCommunityContent, oRequest)
        .then(({ data }) => {
          setReloadPage((prev) => !prev);
        })
        .catch((e) => {
          setLoading(false);
          showAlert();
        });
    }
    toggleCMSModal();
  };
  const toggleBroadCastModal = () => {
    if (broadcastModal) {
      setcontenttoBeBroadcasted(null);
      setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
    }
    setbroadcastModal((prev) => !prev);
    setTimeout(() => window.scrollTo(0, scrollYPosition), 900);
  };
  return (
    <>
      <Loader isLoading={loading} />
      {cmsModal && (
        <CloneCmsModal
          isOpen={cmsModal}
          toggleModal={toggleCMSModal}
          cloneContent={cloneContent}
        />
      )}
      <Card className="pinnedSection">
        <Card.Body>
          {isCloningAVailable && (
            <Row>
              <Col sm="6" className="text-left my-3">
                <Button variant="primary" onClick={toggleCMSModal}>
                  {t("Clone Content")}
                </Button>
              </Col>
            </Row>
          )}
          <Row className="my-0 mb-5 pb-3 border-bottom-blue">
            <Col xs="12">
              <p className="pinnedsectiontitle">{t("Pinned Content")} </p>
            </Col>
            <div className="pinneddivholdermain col-12">
              {pinnedDataArr &&
                pinnedDataArr.length > 0 &&
                pinnedDataArr.map((val) => {
                  return (
                    <Col xs="4">
                      <div className="pinneddiv">
                        <p className="pinneddivtitle">
                          <span className="pinnedtitleleft">
                            {val.contentName}
                          </span>
                          <span
                            className="pinnedspanicon"
                            onClick={() => {
                              resetPinnedContent(val);
                            }}
                          >
                            <img
                              src={
                                val.isPin ? pinfilledwhite : pinoutlinedwhite
                              }
                              className="pinnedimage"
                            />
                          </span>
                        </p>
                        <p
                          className="pinnedtext"
                          style={{ minHeight: "140px" }}
                          dangerouslySetInnerHTML={{
                            __html: val.contentList[0]?.description
                              ? val.contentList[0]?.description.length > 200
                                ? val.contentList[0]?.description.substring(
                                    0,
                                    200
                                  ) + "..."
                                : val.contentList[0]?.description
                              : "No Description",
                          }}
                        ></p>
                      </div>
                    </Col>
                  );
                })}

              {pinnedDataArr && pinnedDataArr.length == 0 && (
                <div class="theme-pincolor" style={{ color: "#505050" }}>
                  {t("No Pinned Data!")}
                </div>
              )}
            </div>
          </Row>
          <div className="border-main">
            <Row className="my-3">
              <Col>
                <Dropdown
                  isOpen={isLangDropdownOpen}
                  toggle={() => setisLangDropdownOpen((prev) => !prev)}
                  className=" mr-3"
                >
                  <DropdownToggle caret outline color="light">
                    {selectedLang.languageName}
                  </DropdownToggle>
                  <DropdownMenu>
                    {communityData.communityLanguageLinking.map((ele, ind) => (
                      <DropdownItem
                        key={ind}
                        onClick={(e) => fetchPinnedContent(ele)}
                      >
                        {ele.languageName}
                      </DropdownItem>
                    ))}
                  </DropdownMenu>
                </Dropdown>
              </Col>
              {(roleType === "SuperAdmin" || roleType === "Admin") &&
                (selectedLang.languageId === defaultLanguage.languageId ? (
                  <Col className="text-right">
                    <Button
                      className="mb-4"
                      size="sm"
                      variant="primary"
                      onClick={addBaseNode}
                    >
                      {t("Add Information")}
                    </Button>
                  </Col>
                ) : (
                  <Col className="text-right">
                    <Button
                      className="mb-4"
                      size="sm"
                      variant="primary"
                      onClick={overWritedefault}
                    >
                      {t("Overwrite Information")}
                    </Button>
                  </Col>
                ))}
            </Row>
            {dataStore.map((e) => {
              let { contentId, childs } = e;
              return childs.length
                ? renderAccordion(childs, contentId, e)
                : null;
            })}
          </div>
        </Card.Body>
        {/* <Card.Footer className="text-center">
          <Button
            variant="primary"
            size="sm"
            onClick={(e) => goToNext(nextTab)}
          >
            {t("Continue")}
          </Button>
        </Card.Footer> */}
      </Card>
      {(currentNode || isEdit) && (
        <InfoModal
          isOpen={modal}
          handleModal={handleModal}
          toggleModal={toggleModal}
          currentNode={currentNode}
          isEdit={isEdit}
          UUID={communityData.communityId}
        />
      )}
      {broadcastModal && (
        <Broadcastupdates
          isOpen={broadcastModal}
          toggleModal={toggleBroadCastModal}
          UUID={communityData.communityId}
          currentNode={contenttoBeBroadcasted}
        />
      )}
    </>
  );
};
const mapStateToProps = ({ communityData, isCloningAVailable }) => {
  return { communityData: communityData, languageId: 1, isCloningAVailable };
};
export default connect(mapStateToProps, null)(GetInformation);
