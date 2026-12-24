import React,{useEffect,useState} from 'react';
import { compose, withProps, withHandlers } from "recompose";
import {
  withScriptjs,
  withGoogleMap,
  GoogleMap,
  Marker,
} from "react-google-maps";
import { mapStyles, defaultCenter } from "../../data/mapconfig";
import { connect } from "react-redux";
import { Row,Col,Alert } from 'react-bootstrap';
import { googleMapsScriptUrl } from "../../config/runtime";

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
  zoom={5}
    center={
      props
        ? {
          lat: parseFloat(props.latitude),
          lng: parseFloat(props.longitude),
        }
        : defaultCenter
    }
    options={{
      // styles: mapStyles,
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

const DefaultMapView = ({ UUID, onMove,location}) => {
  const [loading, setLoading] = useState(true);
  const [lat, setlat] = useState("");
  const [lng, setlng] = useState("");

  useEffect(() => {
    if(location.lat){
      setlat(location.lat);
      setlng(location.lon);
    }else if (!!!lat) {
      navigator.geolocation.getCurrentPosition((position) => {
        setlat(position.coords.latitude);
        setlng(position.coords.longitude);
        onMove({lat:position.coords.latitude,lon:position.coords.longitude});
      });
    }
  }, [lat,location]);

  const changeMarkerPosition = (e) => {
      let nLat = e.latLng.lat(),
      nLon = e.latLng.lng();
    setlat(nLat);
    setlng(nLon);
    onMove({lat:nLat,lon:nLon});
  };

    return (
        <>
            {lat ? (
                <MapWithMarker
                    latitude={lat}
                    longitude={lng}
                    changeMarkerPosition={changeMarkerPosition}
                />
            ) : (
                <Alert variant="warning">
                    Current Latitude and longitude not found
                </Alert>
            )}
        </>
    );
};

const mapStateToProps = ({ communityData }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null
  };
};

export default connect(mapStateToProps,null)(DefaultMapView);

