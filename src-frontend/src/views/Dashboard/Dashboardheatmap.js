import React, { useState, useEffect } from "react";
import { connect } from "react-redux";
import { compose, withProps, withHandlers } from "recompose";
import {
  withScriptjs,
  withGoogleMap,
  GoogleMap,
  Marker,
} from "react-google-maps";
import { MarkerClusterer } from "react-google-maps/lib/components/addons/MarkerClusterer";
import HeatmapLayer from "react-google-maps/lib/components/visualization/HeatmapLayer";
import { mapStyles, defaultCenter, markerDta } from "../../data/mapconfig";
import API from "../../services";
import * as URL from "../../services/urls";
import { googleMapsScriptUrl } from "../../config/runtime";

const MapWithAMarkerClusterer = compose(
  withProps({
    googleMapURL: googleMapsScriptUrl,
    loadingElement: <div style={{ height: `100%` }} />,
    containerElement: <div style={{ height: `300px` }} />,
    mapElement: <div style={{ height: `100%` }} />,
  }),
  withHandlers({
    onMarkerClustererClick: () => (markerClusterer) => {
     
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
        : props.UUID === "81f07a2f7e176e0c0df17bffb4250ca1"
        ? { lat: parseFloat(46.5042913), lng: parseFloat(30.6881883) }
        : props.markers[0]
        ? {
            lat: parseFloat(props.markers[0].latitude),
            lng: parseFloat(props.markers[0].longitude),
          }
        : defaultCenter
    }
    options={{
      styles: mapStyles,
      streetViewControl: false,
      mapTypeControl: false,
    }}
  >
    {/* <MarkerClusterer
            onClick={props.onMarkerClustererClick}
            averageCenter
            enableRetinaIcons
            gridSize={60}
            minimumClusterSize={10}
            >
                {
                    props.markers.map((marker,index) => {
                        return <Marker
                            key={index}
                            position={{ lat: parseFloat(marker.latitude), lng: parseFloat(marker.longitude) }}
                            zIndex={index}
                        />
                    })
                }
        </MarkerClusterer> */}
    <HeatmapLayer
      options={{ radius: 20 }}
      data={props.markers.map(({ latitude, longitude }) => {
        return new window.google.maps.LatLng(latitude, longitude);
      })}
    />
  </GoogleMap>
));

const Dashboardmap = ({ UUID, markers }) => {
  const [getLatLng, setgetLatLng] = useState(null);
  const [loading, setLoading] = useState(false);
  useEffect(() => {
    let oChatAnalysis = {
        communityId: UUID,
      },
      oDash = API.post(URL.getCommunityLatLong, oChatAnalysis);
    Promise.all([oDash])
      .then(([casestats]) => {
        let data = casestats.data.data ? casestats.data.data : [];
        setgetLatLng(data);
        setLoading(true);
      })
      .catch((e) => {
        console.log(e);
        // setLoading(false);
        // showAlert();
      });
  }, [UUID]);

  return loading ? (
    <MapWithAMarkerClusterer
      markers={markers}
      UUID={UUID}
      latlng={getLatLng != null ? getLatLng : ""}
    />
  ) : (
    ""
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
  };
};
export default connect(mapStateToProps, null)(Dashboardmap);
