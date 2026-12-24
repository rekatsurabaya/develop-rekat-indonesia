import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
import { Button, Accordion, Card, Row, Col } from "react-bootstrap";
import Loader from "../../../components/loaders/loader";
import API from "../../../services";
import * as URL from "../../../services/urls";
import AddEditComponentModal from "./AddEditComponentModal";
import { setUserDetail } from '../../../actions';
import { successWarning, showAlert } from "../../../components/core/errorhandling";
import lsencryption from '../../../services/lsencryption';
import { useTranslation } from 'react-i18next';

const ComponentManagement = ({ UUID, communityData, setUserDetail }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [modal, setModal] = useState(false);
  const [isEdit, setIsEdit] = useState(false);
  const [dashboardList, setdashboardList] = useState([]);
  const [mobileList, setmobileList] = useState([]);
  const [selectedLang, setselectedLang] = useState(
    communityData.communityLanguageLinking[0]
  );
  const [defaultLanguage, setdefaultLanguage] = useState(
    communityData.communityLanguageLinking.filter((e) => e.isDefault)[0]
  );
  const [selectedComponent, setselectedComponent] = useState({});

  useEffect(() => {
    getComponentHierarchy();
  }, [UUID]);

  const getComponentHierarchy = (p_reload) => {
    let oComponentListReq = {
      communityId: UUID,
    };
    let componentListAPI = API.post(URL.getComponentList, oComponentListReq).then(({ data }) => {
      let { componentList } = data.data,
        {
          dashboardSections,
          mobileSections,
        } = componentList;
      setdashboardList(dashboardSections);
      setmobileList(mobileSections);
      if (p_reload) {
        let oCommunityData = { ...communityData, componentList };
        lsencryption.set('community', JSON.stringify(oCommunityData));
        setUserDetail(oCommunityData);
      }
      setLoading(false);
    })
      .catch((err) => {
        console.log("err:", err)
        showAlert(err);
      });
  };

  const updateComponentMenuList = (params) => {
    setLoading(true);

    // console.log(params)
    params.path = (params.path.toLowerCase()).replace(/ /g, '')
    let oUpdateComponentMenuList = params;
    console.log(oUpdateComponentMenuList)
    API.put(URL.updateComponent, oUpdateComponentMenuList)
      .then((res) => {
        getComponentHierarchy(true);
        // setLoading(false);
      })
      .catch((err) => {
        console.log("err:", err);
        showAlert();
      });
  };

  const addComponentMenuList = (params) => {
    setLoading(true);
    console.log(params)
    var obj =
    {
      "backgroundImage": params.backgroundImage,
      "className": params.className,
      "communityId": UUID,
      "componentStyle": params.componentStyle,
      "componentType": params.componentType,
      "description": params.description,
      "icon": params.icon,
      "iconColor": params.iconColor,
      "layout": params.layout,
      "name": params.name,
      "parentComponentId": params.componentId != undefined ? params.componentId : 0,
      "path": (params.name.toLowerCase()).replace(/ /g, ''),
      "section": params.section,
      "visible": params.visible,
      "appStoreLink": params.appStoreLink,
      "playStoreLink": params.playStoreLink
    }

    let oUpdateComponentMenuList = obj;
    console.log(oUpdateComponentMenuList)
    API.post(URL.addComponent, oUpdateComponentMenuList)
      .then((res) => {
        getComponentHierarchy(true);
        // setLoading(false);
      })
      .catch((err) => {
        console.log("err:", err);
        showAlert();
      });
  };

  const onEditClick = (e, p_node, section, parent) => {
    console.log("onEditClick:", e, p_node, section);
    e.stopPropagation();
    setIsEdit(true);
    setselectedComponent({ ...p_node, section: section, parent });
    setModal(!modal);
  };

  const onAddClick = (e, p_node, section, parent) => {
    console.log(e, p_node, section, parent);
    e.stopPropagation();
    setIsEdit(false);
    setselectedComponent({ ...p_node, section: section, parent });
    setModal(!modal);
  };

  const toggleModal = () => {
    setIsEdit(false);
    setModal(!modal);
  };

  const updateForm = (form) => {
    console.log("updateForm>>", form);

    if (form.parent == '') {
      form['parentComponentId'] = 0
    } else {
      form['parentComponentId'] = form.parent.componentId
    }

    if (form["childs"]) delete form["childs"];
    if (form["parent"]) delete form["parent"];

    console.log("updateFormreq>>", form, isEdit);
    let redirectTo = isEdit ? updateComponentMenuList({ ...form, communityId: UUID }) : addComponentMenuList({ ...form, communityId: UUID })
    // updateComponentMenuList({...form, communityId: UUID});
  };

  const onArchiveQuestion = (evt, p_data, section, p_parent) => {
    console.log(p_parent)
    evt.stopPropagation();
    setLoading(true);
    let oRequest = {
      "communityId": UUID,
      "componentId": p_data.componentId,
      "parentComponentId": p_parent.componentId,
      "section": section
    }
    successWarning('', t('Do you want to delete content'), (willDelete) => {
      if (willDelete) {
        setLoading(true);
        API.post(URL.delComponent, oRequest).then(({ data }) => {
          getComponentHierarchy(true);
        }).catch(e => {
          setLoading(false);
          showAlert();
        })
      } else {
        setLoading(false);
      }
    });
  }


  const onMoveQuestion = (evt, p_data, p_parent, section, p_from, p_to, p_childs) => {
    evt.stopPropagation();
    let aFinalList = [];
    console.log(evt, p_data, p_parent, section, p_from, p_to, p_childs)
    let aService = p_parent.childs != undefined ? p_parent.childs.slice() : p_childs.slice(),
      nLen = aService.length,
      nTarget = p_to === -1 ? nLen - 1 : p_to > nLen - 1 ? 0 : p_to;
    console.log(aService)
    if (aService.length !== 1) {
      setLoading(true);
      let oNode = aService.splice(p_from, 1)[0];
      aService.splice(nTarget, 0, oNode);
      let oRequest = {
        communityId: UUID,
        childComponentIdList: [],
        parentComponentId: p_parent.componentId != undefined ? p_parent.componentId : 0,
        section: section
      }
      aService.map(({ sequenceId, componentId }, index) => {
        oRequest.childComponentIdList.push(componentId);
      })
      //console.log(oRequest)
      API.post(URL.changeComponentSequence, oRequest).then((res) => {
        getComponentHierarchy(true);
      })
        .catch((err) => {
          setLoading(false);
          showAlert();
        })
    }
  }

  const renderAccordion = (p_childs, p_id, p_parent = '', section = '') => {
    const oAccord = p_childs.map((e, index) => {
      let { componentId, contentList, name, hasChild, childs } = e;
      return (
        <Card key={componentId}>
          <Accordion.Toggle
            as={Card.Header}
            eventKey={componentId}
            // onClick={accordionToggle}
            data-id={componentId}
            data-haschild={hasChild}
            data-childloaded={childs !== undefined}
            data-parent={p_id}
          >
            {name}
            <div className="float-right">
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Add Content")}
                onClick={(evt) => onAddClick(evt, e, section, p_parent)}
              >
                <i className="fa fa-plus"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Edit Content")}
                onClick={(evt) => onEditClick(evt, e, section, p_parent)}
              >
                <i className="fa fa-pencil-alt"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Delete Content")}
                onClick={(evt) => onArchiveQuestion(evt, e, section, p_parent)}
              >
                <i className="fa fa-trash-alt"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent"
                type="button"
                title={t("Move Content Down")}
                onClick={(evt) =>
                  onMoveQuestion(evt, e, p_parent, section, index, index + 1, p_childs)
                }
              >
                <i className="fa fa-long-arrow-alt-down"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent"
                type="button"
                title={t("Move Content Up")}
                onClick={(evt) =>
                  onMoveQuestion(evt, e, p_parent, section, index, index - 1, p_childs)
                }
              >
                <i className="fa fa-long-arrow-alt-up"></i>
              </button>


            </div>
          </Accordion.Toggle>
          {childs && childs.length > 0 && (
            <Accordion.Collapse eventKey={componentId} data-id={componentId}>
              <Card.Body>
                {/* <div className="my-3">
                {contentList.map(
                  ({ shortDesc, title, description, longDesc }) => {
                    return (
                      <div key={contentName}>
                        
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
                      </div>
                    );
                  }
                )}
              </div> */}
                {childs &&
                  childs.length > 0 &&
                  renderAccordion(childs, componentId, e, section)}
              </Card.Body>
            </Accordion.Collapse>
          )}
        </Card>
      );
    });
    return <Accordion key={p_id}>{oAccord}</Accordion>;
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid my-4 managecomponentspage">
        <Card>
          <Card.Header>
            {t("Dashboard Menu List")}
            <button
              className="btn btn-sm btn-custom bg-transparent mx-1 float-lg-right"
              type="button"
              title={t("Add Content")}
              onClick={(evt) => onAddClick(evt, "", "dashboardSections", 0)}
            >
              <i className="fa fa-plus"></i>
            </button>
            {/* <Button
              variant="primary"
              onClick={() => setChatModal(false)}
            >
              <i className=" fa fa-window-close "></i>
            </Button> */}
          </Card.Header>
          <Card.Body>
            <Row>
              <Col md={12}>
                {renderAccordion(
                  dashboardList,
                  "dashboardSections",
                  "",
                  "dashboardSections"
                )}
              </Col>
            </Row>
          </Card.Body>
        </Card>
        <Card>
          <Card.Header>
            {t("Mobile Menu List")}
            <button
              className="btn btn-sm btn-custom bg-transparent mx-1 float-lg-right"
              type="button"
              title={t("Add Content")}
              onClick={(evt) => onAddClick(evt, "", "mobileSections", 0)}
            >
              <i className="fa fa-plus"></i>
            </button>
          </Card.Header>

          <Card.Body>
            <Row>
              <Col md={12}>
                {renderAccordion(
                  mobileList,
                  "mobileSections",
                  "",
                  "mobileSections"
                )}
              </Col>
            </Row>
          </Card.Body>
        </Card>
      </div>
      <AddEditComponentModal
        isOpen={modal}
        isEdit={isEdit}
        selectedComponent={selectedComponent}
        toggleModal={() => toggleModal()}
        updateForm={(form) => updateForm(form)}
      />
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    communityData: communityData,
  };
};

export default connect(mapStateToProps, { setUserDetail })(ComponentManagement);
