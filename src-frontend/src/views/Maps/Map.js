import React, { Component } from "react";
import { Button } from "reactstrap";
import { compose, withProps, withHandlers } from "recompose";
import { withScriptjs, withGoogleMap, GoogleMap } from "react-google-maps";
import HeatmapLayer from "react-google-maps/lib/components/visualization/HeatmapLayer";
import { connect } from "react-redux";
import { mapStyles, defaultCenter } from "../../data/mapconfig";
import API from "../../services";
import * as URL from "../../services/urls";
// import Loader from "../../components/loaders/loader";
import { mapListUrl } from "../../services/urls";
import { Trans } from "react-i18next";
import { showAlert } from "../../components/core/errorhandling";
import { silverTheme } from "./GMapSilverTheme";
import Chartloader from "../Dashboard/PdfComponents/Chartloader";
import { googleMapsScriptUrl } from "../../config/runtime";

const MapWithAHeatMap = compose(
  withProps({
    googleMapURL: googleMapsScriptUrl,
    loadingElement: <div style={{ height: `100%` }} />,
    containerElement: <div style={{ height: `320px` }} />,
    mapElement: <div style={{ height: `100%` }} />,
  }),
  withHandlers({
    onMarkerClustererClick: () => (markerClusterer) => {
      const clickedMarkers = markerClusterer.getMarkers();
    },
  }),
  withScriptjs,
  withGoogleMap
)((props) => (
  <GoogleMap
    defaultZoom={5}
    defaultCenter={
      props.UUID == "88d06ddd6bd6728cc4a8cef0ef69b028"
        ? { lat: parseFloat(-18.665695), lng: parseFloat(35.529564) }
        : props.latlng && props.latlng.latitude != null
        ? {
            lat: parseFloat(props.latlng.latitude),
            lng: parseFloat(props.latlng.longitude),
          }
        : props.markers[0]
        ? {
            lat: parseFloat(props.markers[0].latitude),
            lng: parseFloat(props.markers[0].longitude),
          }
        : defaultCenter
    }
    options={{
      // styles: mapStyles,
      streetViewControl: false,
      mapTypeControl: false,
      zoomControl: true,
      zoomControlOptions: { position: 5 },
      fullscreenControl: false,
      fullscreenControlOptions: { position: 5 },
      restriction: {
        latLngBounds: { north: 85, south: -85, west: -180, east: 180 },
      },
      styles: silverTheme,
    }}
  >
    <HeatmapLayer
      options={{ radius: 20 }}
      data={props.markers.map(({ latitude, longitude }) => {
        return new window.google.maps.LatLng(latitude, longitude);
      })}
    />
  </GoogleMap>
));

class Map extends Component {
  constructor(props) {
    super(props);
    this.state = {
      loading: true,
      isHeatMap: true,
      mapData: [],
      mapLatLng: [],
      showMarker: false,
      currentMarker: null,
    };
  }

  onMarkerClick = (p_val) => {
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
    this.setState((prev) => {
      let oFinal = { showMarker: !prev.showMarker };
      if (prev.showMarker) {
        oFinal.currentMarker = null;
      }
      return oFinal;
    });
  };

  componentDidMount = () => {
    let oChatAnalysis = {
        communityId: this.props.UUID,
      },
      oRequest = {
        communityId: this.props.UUID,
        languageId: 1,
      },
      oDash = API.post(URL.getCommunityLatLong, oChatAnalysis),
      oDashdata = API.post(mapListUrl, oRequest);
    Promise.all([oDash, oDashdata])
      .then(([casestats, data]) => {
        let aData = data.data.data,
          aLatLng = casestats.data.data,
          aMapData = [];
        aData.forEach((e) => {
          if (e.coordinates && e.coordinates[0] && e.coordinates[1]) {
            aMapData.push({
              ...e,
              latitude: e.coordinates[0],
              longitude: e.coordinates[1],
            });
          }
        });
        this.setState({
          mapData: aMapData,
          mapLatLng: aLatLng,
          loading: false,
        });
      })
      .catch((e) => {
        this.setState({
          loading: false,
        });
        showAlert(e);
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
        {/* <Loader isLoading={loading} /> */}
        {loading ? (
          <Chartloader />
        ) : (
          <div className="container mapprogramSection">
            <div className="row">
              <div className="col-4 my-3 hide">
                <Button color="info" onClick={this.toggleHeatMap}>
                  <Trans>Toggle Heat Map</Trans>
                </Button>
              </div>
              <div className="col-12 px-0 py-0">
                <div className="card">
                  <div className="card-body">
                    <div className="">
                      {/* {isHeatMap ? ( */}
                      <MapWithAHeatMap
                        markers={mapData}
                        UUID={this.props.UUID}
                        latlng={this.state.mapLatLng}
                      />
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        )}
      </>
    );
  }
}

const mapStateToProps = ({ communityData }) => {
  return { UUID: communityData.communityId ? communityData.communityId : null };
};

const modalStyle = {
  maxHeight: "450px",
  height: "450px",
  overflow: "auto",
};

export default connect(mapStateToProps, null)(Map);
