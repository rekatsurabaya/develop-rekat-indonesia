import React, { Component, useState, useEffect } from "react";
import StarRatings from "react-star-ratings";
import * as URL from "../../../services/urls";
import { connect } from "react-redux";
import swal from "sweetalert";
// import { activeNearme } from "../../actions";
import Loader from "../../../components/loaders/loader";
import _ from "lodash";
import { Trans } from "react-i18next";
import API from "../../../services";
import { successAlert, showAlert } from "../../../components/core/errorhandling";
import { setSelectedNearme } from "../../../actions/index";

const NearmeList = ({ UUID, userId, setSelectedNearme, gotoAddNearme, languageId }) => {
  const [loading, setLoading] = useState(true);
  const [nearmeList, setnearmeList] = useState([]);

  useEffect(() => {
    getNearmeList();
  }, [UUID]);

  const getNearmeList = () => {
    setLoading(true);
    let oNearmeListRequest = {
      communityId: UUID,
      isactive: 1,
      languageId: languageId
    };
    let oNearMeList = API.post(URL.getNearmeByCommunityId, oNearmeListRequest);
    Promise.all([oNearMeList]).then(([resnearmelist]) => {
      let nearmeList = resnearmelist.data.data || [];
      setnearmeList(nearmeList);
      setLoading(false);
    }).catch(e =>{
      showAlert();
    });
  };

  const onEdit = (e) => {
    setSelectedNearme(e.nearme);
    gotoAddNearme();
  };

  const updateNearme = (nearmeobj) => {
    setLoading(true);
    let params = {
      ...nearmeobj,
      isactive: 0,
      languageId: languageId
    };
    API.put(URL.updateNearme, params)
      .then(({ data }) => {
        setLoading(false);
        successAlert("Nearme deactivated", (willDelete) => {
          getNearmeList();
        });
      })
      .catch((error) => {
        setLoading(false);
        showAlert();
      });
  };

  const onDelete = (e) => {
    updateNearme(e.nearme);
  };

  const addRating = (rating, nearme) => {
    setLoading(true);
    let params = {
      applicantId: userId,
      nearmeId: nearme.id,
      rate: rating,
      scope: nearme.scope,
      communityId: UUID,
    };
    API.post(URL.addNearmeRating, params)
    .then(({ data }) => {
      getNearmeList();
    })
    .catch((error) => {
      setLoading(false);
      showAlert();
    });
  };

  return (
    <>
      <Loader isLoading={loading} />
      <ul className="list-group">
        {nearmeList.length > 0 ? (
          nearmeList.map((nearme, key) => {
            return (
              <li
                key={key}
                className="list-group-item list-group-item-action flex-column align-items-start"
              >
                <div className="d-flex w-100 justify-content-between">
                  <h5 className="mb-1">{nearme.name}</h5>
                  <small className="text-muted">
                    <StarRatings
                      rating={nearme.avgRatings ? nearme.avgRatings : 0}
                      starRatedColor="#FFD700"
                      starDimension="20px"
                      starSpacing="2px"
                      changeRating={(e) => addRating(e, nearme)}
                    />
                    <button
                      className="btn btn-sm btn-custom badge-success"
                      onClick={() => onEdit({ nearme })}
                    >
                      <span className="fa fa-pencil" aria-hidden="true"></span>{" "}
                      <Trans>Edit</Trans>
                    </button>
                    <button
                      className="btn btn-sm btn-custom badge-danger"
                      onClick={() => onDelete({ nearme })}
                    >
                      <span className="fa fa-trash" aria-hidden="true"></span>{" "}
                      <Trans>Deactive</Trans>
                    </button>
                  </small>
                </div>

                {nearme.city && nearme.state && nearme.country && (
                  <p className="mb-1">
                    {nearme.city}, {nearme.state}, {nearme.country}
                  </p>
                )}

                <small className="text-muted">{nearme.type}</small>
              </li>
            );
          })
        ) : (
          <div className="py-3 text-center">No Data</div>
        )}
      </ul>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return { 
    UUID: communityData.communityId ? communityData.communityId : null,
    userId: communityData.userId ? communityData.userId : null,
    languageId: selectedLang.languageId
  };
};

export default connect(mapStateToProps, { setSelectedNearme })(NearmeList);
