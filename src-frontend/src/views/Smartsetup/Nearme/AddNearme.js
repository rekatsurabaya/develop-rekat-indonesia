import React, { Component, useState, useEffect } from "react";
import StarRatings from "react-star-ratings";
import Select from "react-select";
import { compose, withProps, withHandlers } from "recompose";
import {
  withScriptjs,
  withGoogleMap,
  GoogleMap,
  Marker,
} from "react-google-maps";
import { mapStyles, defaultCenter } from "../../../data/mapconfig";
import { googleMapsScriptUrl } from "../../../config/runtime";
import * as URL from "../../../services/urls";
import { connect } from "react-redux";
import swal from "sweetalert";
// import { activeNearme } from "../../actions";
import Loader from "../../../components/loaders/loader";
import _ from "lodash";
import { Trans, useTranslation } from "react-i18next";
import {
  successAlert,
  showAlert,
} from "../../../components/core/errorhandling";
import API from "../../../services";
import { resetSelectedNearme } from "../../../actions/index";
import InputComponent from "../../../components/Custom/InputComponent";
import TextArea from "../../../components/Custom/TextArea";
import "react-phone-number-input/style.css";
import PhoneInput from "react-phone-number-input";

const getDefaultValue = () => {
  let getLatLng = localStorage.getItem("latlng");
  if (getLatLng) {
    let getLoc = JSON.parse(getLatLng);
    let latVal = parseFloat(getLoc.lat);
    let lngVal = parseFloat(getLoc.lng);
    let locObj = { lat: latVal, lng: lngVal };
    let finalValue = Object.keys(locObj).length > 0 ? locObj : defaultCenter;
    return finalValue;
  } else {
    localStorage.setItem("latlng",JSON.stringify({lat: defaultCenter.lat, lng: defaultCenter.lng}))
    return defaultCenter;
  }
};

const MapWithMarker = compose(
  withProps({
    googleMapURL: googleMapsScriptUrl,
    loadingElement: <div style={{ height: `100%` }} />,
    containerElement: <div style={{ height: `545px` }} />,
    mapElement: <div style={{ height: `100%` }} />,
  }),
  withScriptjs,
  withGoogleMap
)((props) => (
  <GoogleMap
    defaultZoom={4}
    defaultCenter={getDefaultValue()}
    // defaultCenter={
    //   props
    //     ? {
    //       lat: parseFloat(props.latitude),
    //       lng: parseFloat(props.longitude),
    //     }
    //     : defaultCenter
    // }
    options={{
      styles: mapStyles,
      streetViewControl: false,
      mapTypeControl: false,
    }}
  >
    <Marker
      position={{
        lat: parseFloat(props.latitude),
        lng: parseFloat(props.longitude),
      }}
      draggable={true}
      onDragEnd={props.changeMarkerPosition}
    //   onClick={() => props.onMarkerClick(marker)}
    />
  </GoogleMap>
));

const AddNearme = ({
  UUID,
  selectedNearme,
  updateNearmeStatus,
  resetSelectedNearme,
  gotoNearmeList,
  languageId,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [lat, setlat] = useState("");
  const [lng, setlng] = useState("");
  const [name, setname] = useState("");
  const [country, setCountry] = useState("");
  const [state, setState] = useState("");
  const [communityMaster, setCommunityMaster] = useState([]);
  const [type, settype] = useState("");
  const [email, setemail] = useState("");
  const [contact, setcontact] = useState("");
  const [description, setdescription] = useState("");
  const [updateNearme, setupdateNearme] = useState(false);

  useEffect(() => {
    // like componentwillunmount
    return () => {
      // Anything in here is fired on component unmount.
      resetSelectedNearme();
    };
  }, []);

  useEffect(() => {
    let oRequest = {
      alltypes: true,
      isactive: 1,
      communityId: UUID,
      languageId: languageId,
    };
    let oCommunityTypePromise = API.post(URL.getTypesByCommunityId, oRequest);
    Promise.all([oCommunityTypePromise])
      .then(([communityTypeList]) => {
        let aCommType = communityTypeList.data.data || [];

        setCommunityMaster(
          aCommType.map((e) => {
            return {
              value: e.type,
              label: e.type,
            };
          })
        );

        if (updateNearmeStatus) {
          setlat(selectedNearme.latitude);
          setlng(selectedNearme.longitude);
          setname(selectedNearme.name);
          settype({ value: selectedNearme.type, label: selectedNearme.type });
          setemail(selectedNearme.email);
          setCountry(selectedNearme.country);
          setState(selectedNearme.state);
          setcontact(selectedNearme.phone);
          setdescription(selectedNearme.description);
        }

        setLoading(false);
      })
      .catch((e) => {
        showAlert();
      });
  }, [UUID]);

  useEffect(() => {
    if (!!!lat) {
      navigator.geolocation.getCurrentPosition((position) => {
        setlat(position.coords.latitude);
        setlng(position.coords.longitude);
      });
    }
  }, [lat]);

  const changeMarkerPosition = (e) => {
    setlat(e.latLng.lat());
    setlng(e.latLng.lng());
  };

  const AddNearme = (form) => {
    let params = {
      additionalInfo: null,
      address: null,
      applicantsCount: 0,
      area: null,
      avgRatings: 0,
      city: null,
      code: form.name,
      country: form.country,
      description: form.description,
      district: null,
      email: form.email,
      isactive: 1,
      latitude: form.lat,
      languageId: languageId,
      longitude: form.lng,
      name: form.name,
      otherRemarks: null,
      phone: form.contact,
      postalCode: null,
      scope: null,
      state: form.state,
      subtype: null,
      tags: [form.type.value],
      type: form.type.value,
      communityId: UUID,
    };
    setLoading(false);
    API.post(URL.addNearme, params)
      .then(({ data }) => {
        setLoading(false);

        successAlert(data.message, (willDelete) => {
          setname("");
          settype("");
          setemail("");
          setcontact("");
          setdescription("");
          setCountry("");
          setState("");
        });
      })
      .catch((error) => {
        console.log(error);
        setLoading(false);
        showAlert();
      });
  };

  const UpdateNearMe = (form) => {
    let params = {
      ...selectedNearme,
      code: form.name,
      description: form.description,
      email: form.email,
      country: form.country,
      state: form.state,
      latitude: form.lat,
      longitude: form.lng,
      name: form.name,
      phone: form.contact,
      tags: [form.type.value],
      type: form.type.value,
      communityId: UUID,
      languageId: languageId,
    };
    setLoading(false);
    API.put(URL.updateNearme, params)
      .then(({ data }) => {
        if (data.status === 500) {
          setLoading(false);
          showAlert();
        } else {
          setLoading(false);
          successAlert(data.message, (willDelete) => {
            setname("");
            settype("");
            setemail("");
            setCountry("");
            setState("");
            setcontact("");
            setdescription("");
            gotoNearmeList();
          });
        }
      })
      .catch((error) => {
        setLoading(false);
        showAlert();
      });
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    setLoading(true);
    let oRequest = {
      id: UUID,
      email: email,
      name: name,
      lat: lat,
      lng: lng,
      country: country,
      state: state,
      type: type,
      contact: contact,
      description: description,
    };
    if (updateNearmeStatus) {
      UpdateNearMe(oRequest);
    } else {
      AddNearme(oRequest);
    }
  };

  return (
    <div className="row">
      <div className="col-lg-6">
        <div className="card">
          <Loader isLoading={loading} />
          <div className="card-header">
            <strong>
              <Trans>Add Nearme</Trans>
            </strong>{" "}
            <Trans>Details</Trans>
          </div>
          <form onSubmit={handleSubmit}>
            <div className="card-body">
              <div className="form-group row">
                <label className="col-md-3 col-form-label">
                  <Trans>Name</Trans>
                </label>
                <div className="col-md-9">
                  <InputComponent
                    type="text"
                    name="name"
                    placeholder={t("Enter Name")}
                    className="form-control"
                    id="name"
                    value={name}
                    onChange={({ target }) => setname(target.value)}
                  />
                </div>
              </div>
              <div className="form-group row">
                <label className="col-md-3 col-form-label">
                  <Trans>Type</Trans>
                </label>
                <div className="col-md-9">
                  <Select
                    name="selectedType"
                    placeholder={t("Please Select Nearme Type")}
                    value={type}
                    options={communityMaster}
                    onChange={(e) => settype(e)}
                  />
                </div>
              </div>
              <div className="form-group row">
                <label className="col-md-3 col-form-label">
                  <Trans>Latitude</Trans>
                </label>
                <div className="col-md-9">
                  <InputComponent
                    type="text"
                    name="latitude"
                    placeholder={t("Enter Latitude")}
                    className="form-control"
                    id="latitude"
                    value={lat}
                    onChange={({ target }) => setlat(target.value)}
                  />
                </div>
              </div>
              <div className="form-group row">
                <label className="col-md-3 col-form-label">
                  <Trans>Longitude</Trans>
                </label>
                <div className="col-md-9">
                  <InputComponent
                    type="text"
                    name="longitude"
                    placeholder={t("Enter Longitude")}
                    className="form-control"
                    id="longitude"
                    value={lng}
                    onChange={({ target }) => setlng(target.value)}
                  />
                </div>
              </div>
              <div className="form-group row">
                <label className="col-md-3 col-form-label">
                  <Trans>Country</Trans>
                </label>
                <div className="col-md-9">
                  <InputComponent
                    type="text"
                    name="country"
                    placeholder={t("Enter Country Name")}
                    className="form-control"
                    id="country"
                    value={country}
                    onChange={({ target }) => setCountry(target.value)}
                  />
                </div>
              </div>
              <div className="form-group row">
                <label className="col-md-3 col-form-label">
                  <Trans>State</Trans>
                </label>
                <div className="col-md-9">
                  <InputComponent
                    type="text"
                    name="state"
                    placeholder={t("Enter State Name")}
                    className="form-control"
                    id="state"
                    value={state}
                    onChange={({ target }) => setState(target.value)}
                  />
                </div>
              </div>
              <div className="form-group row">
                <label className="col-md-3 col-form-label">
                  <Trans>Email</Trans>
                </label>
                <div className="col-md-9">
                  <InputComponent
                    className="form-control"
                    type="email"
                    name="email"
                    placeholder={t("Enter Email")}
                    id="email"
                    value={email}
                    onChange={({ target }) => setemail(target.value)}
                  />
                </div>
              </div>
              <div className="form-group row">
                <label className="col-md-3 col-form-label">
                  <Trans>Contact</Trans>
                </label>
                <div className="col-md-9">
                  <PhoneInput
                    country="IN"
                    placeholder={t("Enter Contact")}
                    className="form-control"
                    id="contact"
                    value={contact}
                    //onChange={({ target }) => setcontact(target)}
                    onChange={(e) => setcontact(e)}
                  />
                </div>
              </div>
              <div className="form-group row">
                <label className="col-md-3 col-form-label">
                  <Trans>Description</Trans>
                </label>
                <div className="col-md-9">
                  <TextArea
                    className="form-control"
                    name="summary"
                    placeholder={t("Enter Summary")}
                    row="10"
                    id="community_summary"
                    value={description}
                    onChange={({ target }) => setdescription(target.value)}
                    style={{
                      height: "80px",
                    }}
                  ></TextArea>
                </div>
              </div>
            </div>
            <div className="text-center card-footer">
              {updateNearmeStatus ? (
                <button type="submit" className="mr-3 btn btn-primary btn-sm">
                  <i className="fa fa-dot-circle-o"></i>{" "}
                  <Trans>Update Nearme</Trans>{" "}
                </button>
              ) : (
                <button
                  disabled={!(name && lat && lng && type)}
                  type="submit"
                  className="mr-3 btn btn-primary btn-sm"
                >
                  <i className="fa fa-dot-circle-o"></i>{" "}
                  <Trans>Add Nearme</Trans>{" "}
                </button>
              )}

              <button type="reset" className="btn btn-danger btn-sm">
                <i className="fa fa-ban "></i> <Trans>Clear</Trans>
              </button>
            </div>
          </form>
        </div>
      </div>
      <div className="col-lg-6">
        {lat ? (
          <MapWithMarker
            latitude={lat}
            longitude={lng}
            changeMarkerPosition={changeMarkerPosition}
          />
        ) : (
          <div className="alert alert-warning" role="alert">
            Current Latitude and longitude not found
          </div>
        )}
      </div>
    </div>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  let selectedNearme = null;
  let updateNearmeStatus = false;
  if (communityData.selectedNearme) {
    selectedNearme =
      Object.keys(communityData.selectedNearme).length != 0
        ? communityData.selectedNearme
        : null;
    updateNearmeStatus = Object.keys(communityData.selectedNearme).length > 0;
  }

  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    selectedNearme,
    updateNearmeStatus,
    languageId: selectedLang.languageId,
  };
};

export default connect(mapStateToProps, { resetSelectedNearme })(AddNearme);
