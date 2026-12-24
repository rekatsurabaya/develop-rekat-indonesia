import React, { useState, useEffect } from "react";
import { connect } from "react-redux";
import { ListGroup, Card, Button, Row, Col, Badge } from "react-bootstrap";
import { useTranslation } from "react-i18next";
import API from "../../../services/";
import * as URL from "../../../services/urls";
import NearmetypeModal from "./NearmetypeModal";
import Loader from "../../../components/loaders/loader";
import AddNearmeCloneServiceModal from "../Nearme/AddNearmeCloneServiceModal";
import swal from "sweetalert";
import { showAlert } from "../../../components/core/errorhandling";

const Nearmetypes = ({ UUID, languageId }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [nearmeTypes, setnearmeTypes] = useState([]);
  const [isOpen, setisOpen] = useState(false);
  const [currentType, setcurrentType] = useState(null);
  const [addNearmeCloneServiceModal, setNearmeCloneServiceModal] =
    useState(false);

  const loadNearmeTypes = () => {
    let oRequest = {
      alltypes: true,
      communityId: UUID,
      isactive: true,
      languageId: languageId,
    };
    API.post(URL.getTypesByCommunityId, oRequest)
      .then(({ data }) => {
        setnearmeTypes(data.data);
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
        showAlert();
      });
  };
  useEffect(() => {
    loadNearmeTypes();
  }, [UUID]);

  const onEditClick = (evt, p_val) => {
    setcurrentType(p_val);
  };

  useEffect(() => {
    if (currentType) {
      toggleModal();
    }
  }, [currentType]);

  const renderListofQuestions = () => {
    let oList = (
      <ListGroup>
        {nearmeTypes.map((e, _ind) => {
          let { type } = e;
          let { available } = "";
          if (e.isExist != undefined && e.isExist) {
            //available = "Exist in community"
            available = <i className="fa fa-check" aria-hidden="true"></i>;
          }
          return (
            <ListGroup.Item key={_ind} as={Card.Header} className="my-2">
              {type}
              <div className="float-right">
                <Badge variant="secondary">{available}</Badge>
                <button
                  className="btn btn-sm btn-custom bg-transparent"
                  type="button"
                  title={t("Edit nearme type")}
                  onClick={(evt) => onEditClick(evt, e)}
                >
                  <i className="fa fa-pencil-alt"></i>
                </button>
              </div>
            </ListGroup.Item>
          );
        })}
      </ListGroup>
    );
    return oList;
  };

  const addNearmeType = () => {
    toggleModal();
  };

  const toggleModal = () => {
    if (isOpen) {
      setcurrentType(null);
    }
    setisOpen((prev) => !prev);
  };
  const onSubmit = ({ nearmeCode, nearmeType, nearmeLabel, icon }) => {
    setLoading(true);
    if (currentType) {
      let oReuest = {
        code: nearmeCode,
        iconUrl: icon,
        id: currentType.id,
        isactive: true,
        label: nearmeLabel,
        languageId: languageId,
        type: nearmeType,
      };
      API.put(URL.updateNearmeType, oReuest)
        .then(({ data }) => {
          toggleModal();
          loadNearmeTypes();
        })
        .catch((e) => {
          console.log(e);
          setLoading(false);
          showAlert();
        });
    } else {
      let oReuest = {
        code: nearmeCode,
        iconUrl: icon,
        isactive: true,
        label: nearmeLabel,
        languageId: languageId,
        type: nearmeType,
      };
      API.post(URL.addNearmeType, oReuest)
        .then(({ data }) => {
          console.log(data);
          if (data.status == 404) {
            setLoading(false);

            swal(data.message, {
              icon: "error",
            });
          } else {
            toggleModal();
            loadNearmeTypes();
          }
        })
        .catch((e) => {
          console.log(e);
          setLoading(false);
          showAlert();
        });
    }
  };

  const toggleNearmeCloneServiceModal = () => {
    setNearmeCloneServiceModal((prev) => !prev);
  };

  return (
    <>
      <Loader isLoading={loading} />
      {addNearmeCloneServiceModal && (
        <AddNearmeCloneServiceModal
          isOpen={addNearmeCloneServiceModal}
          toggleModal={toggleNearmeCloneServiceModal}
        />
      )}
      <Row>
        <Col sm="6" className="text-left my-2">
          <Button
            size="sm"
            variant="primary"
            onClick={toggleNearmeCloneServiceModal}
          >
            {t("Clone Nearme Service")}
          </Button>
          <span className="ml-2 mt-2 fa fa-info hide">
            Master list of near-me types available across all communities
          </span>
        </Col>
        <Col sm="6" className="text-right my-2">
          <Button size="sm" variant="primary" onClick={addNearmeType}>
            {t("Add Nearme Type")}
          </Button>
        </Col>
        <Col sm="12">{renderListofQuestions()}</Col>
      </Row>
      {isOpen && (
        <NearmetypeModal
          isOpen={isOpen}
          UUID={UUID}
          toggleModal={toggleModal}
          onSubmit={onSubmit}
          isEdit={!!currentType}
          currentType={currentType}
        />
      )}
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId,
    languageId: selectedLang.languageId,
  };
};
export default connect(mapStateToProps, null)(Nearmetypes);
