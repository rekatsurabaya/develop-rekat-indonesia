import React, { useState, useEffect } from "react";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import Loader from "../../components/loaders/loader";
import { getDashboardConfigurationByCommunityId } from "../../services/urls";
import API from "../../services";
import InputComponent from "../../components/Custom/InputComponent";

const Appconfig = ({ UUID, goToNext, nextTab }) => {
  const [loading, setLoading] = useState(true);
  const [confData, setconfData] = useState(null);
  const [t] = useTranslation();

  /* CDM */
  useEffect(() => {
    let oRequest = {
      communityid: UUID,
    };
    API.post(getDashboardConfigurationByCommunityId, oRequest)
      .then(({ data }) => {
        console.log(data);
        setconfData(data.data);
        setLoading(false);
      })
      .catch((error) => {
        setLoading(false);
      });
  }, [UUID]);
  /*  */

  const handleSubmit = () => {
    goToNext(nextTab);
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="card">
        <form onSubmit={handleSubmit}>
          <div className="card-body">
            <h4 className="title">Cloudinary Setting</h4>
            <div className="row">
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">Cloudinary Cloud Name</label>
                  <InputComponent
                    type="text"
                    name="cloudinaryCloudName"
                    placeholder={t("Enter Cloudinary Cloud Name")}
                    className="form-control"
                    id="cloudinaryCloudName"
                    disabled
                    value={confData ? confData.cloudinaryCloudName : ""}
                  />
                </div>
              </div>
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">Cloudinary Preset</label>
                  <InputComponent
                    type="text"
                    name="cloudinaryPreset"
                    placeholder={t("Enter Cloudinary Preset")}
                    className="form-control"
                    id="cloudinaryPreset"
                    disabled
                    value={confData ? confData.cloudinaryPreset : ""}
                  />
                </div>
              </div>
            </div>
            <h4 className="title">Mixpanel Setting</h4>
            <div className="row">
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">Mixpanel Api Key</label>
                  <InputComponent
                    type="text"
                    name="mixpanelApiKey"
                    placeholder={t("Enter Mixpanel Api Key")}
                    className="form-control"
                    id="mixpanelApiKey"
                    disabled
                    value={confData ? confData.mixpanelApiKey : ""}
                  />
                </div>
              </div>
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">Mixpanel Api Secret</label>
                  <InputComponent
                    type="text"
                    name="mixpanelApiSecret"
                    placeholder={t("Enter Mixpanel Api Secret")}
                    className="form-control"
                    id="mixpanelApiSecret"
                    disabled
                    value={confData ? confData.mixpanelApiSecret : ""}
                  />
                </div>
              </div>
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">Mixpanel Token</label>
                  <InputComponent
                    type="text"
                    name="mixpanelToken"
                    placeholder={t("Enter Mixpanel Token")}
                    className="form-control"
                    id="mixpanelToken"
                    disabled
                    value={confData ? confData.mixpanelToken : ""}
                  />
                </div>
              </div>
            </div>
            <h4 className="title">Onesignal Setting</h4>
            <div className="row">
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">onesignal appId</label>
                  <InputComponent
                    type="text"
                    name="onesignal_appId"
                    placeholder={t("Enter onesignal appId")}
                    className="form-control"
                    id="onesignal_appId"
                    disabled
                    value={confData ? confData.onesignalAppid : ""}
                  />
                </div>
              </div>
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">
                    onesignal explorer appId
                  </label>
                  <InputComponent
                    type="text"
                    name="onesignal_explorer_appId"
                    placeholder={t("Enter onesignal explorer appId")}
                    className="form-control"
                    id="onesignal_explorer_appId"
                    disabled
                    value={confData ? confData.onesignalExplorerAppid : ""}
                  />
                </div>
              </div>
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">
                    onesignal explorer restApi
                  </label>
                  <InputComponent
                    type="text"
                    name="onesignal_explorer_restApi"
                    placeholder={t("Enter onesignal explorer restApi")}
                    className="form-control"
                    id="onesignal_explorer_restApi"
                    disabled
                    value={confData ? confData.onesignalExplorerRestapi : ""}
                  />
                </div>
              </div>
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">onesignal restApi</label>
                  <InputComponent
                    type="text"
                    name="onesignal_restApi"
                    placeholder={t("Enter onesignal restApi")}
                    className="form-control"
                    id="onesignal_restApi"
                    disabled
                    value={confData ? confData.onesignalRestapi : ""}
                  />
                </div>
              </div>
            </div>
          </div>
          <div className="text-center card-footer">
            <button type="submit" className="mr-3 btn btn-primary btn-sm">
              <i className="fa fa-dot-circle-o"></i> {t("Continue")}{" "}
            </button>
            {/* <button className="btn btn-danger btn-sm float-right d-none" onClick={handleDeactivate}><i className="fa fa-ban"></i> Deactive</button> */}
          </div>
        </form>
      </div>
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return { UUID: communityData.communityId ? communityData.communityId : null };
};

export default connect(mapStateToProps, null)(Appconfig);
