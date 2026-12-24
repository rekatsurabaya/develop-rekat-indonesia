import React, { Component } from "react";
import { Modal, ModalHeader, ModalBody, Button } from "reactstrap";
import { compose, withProps, withHandlers } from "recompose";
import {
  withScriptjs,
  withGoogleMap,
  GoogleMap,
  Marker,
} from "react-google-maps";
import { MarkerClusterer } from "react-google-maps/lib/components/addons/MarkerClusterer";
import HeatmapLayer from "react-google-maps/lib/components/visualization/HeatmapLayer";
import { connect } from "react-redux";
import { mapStyles, defaultCenter } from "../../../data/mapconfig";
import { googleMapsScriptUrl } from "../../../config/runtime";
import API from "../../../services";
import Loader from "../../../components/loaders/loader";
// import { mapListUrl } from "../../../services/urls";
import * as URL from "../../../services/urls";
// import Spiderfy from "./Spiderfy";
import Casedetails from "./Casedetails";
import { Trans } from "react-i18next";
import { showAlert } from "../../../components/core/errorhandling";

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
    localStorage.setItem(
      "latlng",
      JSON.stringify({ lat: defaultCenter.lat, lng: defaultCenter.lng })
    );
    return defaultCenter;
  }
};

const MapWithMarker = compose(
  withProps({
    googleMapURL:
      googleMapsScriptUrl,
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
    //   props.UUID == "6664290824508fa495cb0d962e625546"
    //     ? {
    //         lat: parseFloat(50.466574),
    //         lng: parseFloat(30.427237),
    //       }
    //     : props.markers && props.markers[0]
    //     ? {
    //         lat: parseFloat(props.markers[0].latitude),
    //         lng: parseFloat(props.markers[0].longitude),
    //       }
    //     : defaultCenter
    // }
    // options={{
    //   styles: mapStyles,
    //   streetViewControl: false,
    //   mapTypeControl: false,
    // }}
    options={{
      styles: mapStyles,
      streetViewControl: false,
      mapTypeControl: false,
      zoomControl: true,
      zoomControlOptions: { position: 5 },
      fullscreenControl: true,
      fullscreenControlOptions: { position: 5 },
      restriction: {
        latLngBounds: { north: 85, south: -85, west: -180, east: 180 },
      },
    }}
  >
    {props.markers &&
      props.markers.map((marker, index) => {
        return (
          <Marker
            key={index}
            icon={{
              url: marker.typeIcon ? marker.typeIcon : "",
              scaledSize: new window.google.maps.Size(30, 30),
            }}
            position={{
              lat: parseFloat(marker.latitude),
              lng: parseFloat(marker.longitude),
            }}
            onClick={() => props.onMarkerClick(marker)}
            zIndex={index}
            title={marker.type || ""}
          />
        );
      })}
  </GoogleMap>
));

class NearmeMap extends Component {
  constructor(props) {
    super(props);
    this.state = {
      loading: true,
      isHeatMap: false,
      mapData: [],
      showMarker: false,
      currentMarker: null,
    };
  }

  onMarkerClick = (p_val) => {
    console.log(p_val);
    this.setState(
      (prev) => {
        return {
          currentMarker: p_val,
        };
      },
      () => this.toggleMarker()
    );
  };

  toggleMarker = () => {
    console.log("showMarker");
    this.setState((prev) => {
      let oFinal = { showMarker: !prev.showMarker };
      if (prev.showMarker) {
        oFinal.currentMarker = null;
      }
      return oFinal;
    });
  };

  loadData = ({ questionId, serviceId, serviceOptions, globalFilters }) => {
    this.setState({
      loading: true,
      mapData: [],
    });
  };

  getLocation = () => {
    this.setState({
      latLng: {},
      loading: true,
    });
    let reqPara = {
      id: this.props.UUID,
    };

    let locServiceList = API.post(URL.getCommunityAndBranding, reqPara);
    Promise.all([locServiceList])
      .then(([onearme]) => {
        console.log("onearme", onearme.data.data);
        const finalData = onearme.data.data ? onearme.data.data : {};

        localStorage.setItem(
          "latlng",
          JSON.stringify({ lat: finalData.latitude, lng: finalData.longitude })
        );
        this.setState({
          latLng: {
            lat: parseFloat(finalData.latitude),
            lng: parseFloat(finalData.longitude),
          },
          loading: false,
        });
      })
      .catch((e) => {
        this.setState({
          loading: false,
        });
      });
  };

  componentDidMount = () => {
    let oRequest = {
      communityId: this.props.UUID,
      isactive: 1,
      languageId: this.props.languageId,
    };
    API.post(URL.getNearmeByCommunityId, oRequest)
      .then(({ data }) => {
        console.log(data);
        let aData = data.data,
          aMapData = aData || [],
          aMapDataTemp = [];
        aMapDataTemp = aMapData.filter(
          (i) => i.typeIcon != null && i.typeIcon != ""
        );
        this.setState({
          mapData: aMapDataTemp,
          loading: false,
        });
      })
      .catch((e) => {
        this.setState({
          loading: false,
        });
        showAlert();
      });
  };

  toggleHeatMap = () => {
    this.setState((prev) => {
      return {
        isHeatMap: !prev.isHeatMap,
      };
    });
  };

  render() {
    let { loading, isHeatMap, mapData, showMarker, currentMarker } = this.state;
    return (
      <>
        <Loader isLoading={loading} />
        {!loading && (
          <div className="container">
            <div className="row">
              <div className="col-12">
                {/*<div className="card">
                  <div className="card-body">*/}
                <MapWithMarker
                  markers={mapData}
                  onMarkerClick={(marker) => this.onMarkerClick(marker)}
                />
                {/* </div>
                </div>*/}
              </div>
            </div>
          </div>
        )}
        {showMarker && currentMarker && (
          <Modal isOpen={showMarker} toggle={this.toggleMarker} size="md-down">
            <ModalHeader toggle={this.toggleMarker}>
              Facility Id#{currentMarker.id}
            </ModalHeader>
            <ModalBody className="px-3 py-2" style={modalStyle}>
              {<Casedetails data={currentMarker} />}
            </ModalBody>
          </Modal>
        )}
      </>
    );
  }
}

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
  };
};

const modalStyle = {
  maxHeight: "450px",
  height: "450px",
  overflow: "auto",
};

export default connect(mapStateToProps, null)(NearmeMap);
