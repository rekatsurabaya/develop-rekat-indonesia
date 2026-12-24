import React, { useState, useMemo, useEffect } from "react";

import { connect } from "react-redux";
import { mapStyles, defaultCenter } from "../../../data/mapconfig";
import API from "../../../services";
import Loader from "../../../components/loaders/loader";
// import { mapListUrl } from "../../../services/urls";
import * as URL from "../../../services/urls";
// import Spiderfy from "./Spiderfy";
import Facilitydetails from "./Facilitydetails";
import { Trans } from "react-i18next";
import { showAlert } from "../../../components/core/errorhandling";

import L from "leaflet";
import { MapContainer, TileLayer, Marker, Popup, useMap } from "react-leaflet";
import FullscreenControl from "react-leaflet-fullscreen-plugin";
import "leaflet-dvf";
import "leaflet-geometryutil";
//import MarkerClusterGroup from "react-leaflet-markercluster";

require("leaflet-dvf/dist/css/dvf.css");

const FacilityMap = ({ UUID, languageId, toggleWidth }) => {
  const [loading, setLoading] = useState(true);
  const [mapData, setMapData] = useState([]);
  const [mapReference, setMapReference] = useState(null);
  const [currentMapKey, setCurrentMapKey] = useState(0);
  const [mapDefaultZoom, setMapDefaultZoom] = useState(6);
  const [expandIcon, setExpandIcon] = useState("fas fa-expand");

  const markerIcon = L.icon({
    iconUrl:
      "https://res.cloudinary.com/digz7clcj/image/upload/v1606307981/fkkiblwsxjyen8ryx3rx.svg",
    iconSize: [35, 35],
    iconAnchor: null,
    popupAnchor: null,
    shadowUrl: null,
    shadowSize: null,
    shadowAnchor: null,
    //className: "leaflet-div-icon",
  });

  //L.Marker.prototype.options.icon = DefaultIcon;

  const getMarkerData = () => {
    let oRequest = {
      communityId: UUID,
      isactive: 1,
      languageId: languageId,
    };
    // let oRequest = {
    //   communityId: this.props.UUID,
    //   questionId: 663,
    //   serviceId: 514,
    // };
    //getNearmeListByServiceQuestionId
    //getNearmeByCommunityId
    API.post(URL.getNearmeByCommunityId, oRequest)
      .then(({ data }) => {
        console.log(data);
        let aData = data.data,
          //let aData = data.data.nearmeList,
          aMapData = aData,
          aMapDataTemp = [];
        aMapDataTemp = aMapData.filter(
          (i) => i.typeIcon != null && i.typeIcon != ""
        );
        setMapData(aMapDataTemp);
        setLoading(false);
        setCurrentMapKey((prev) => prev + 1);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const resetMap = (e) => {
    e.preventDefault();
    console.log("Reset Marker Map");
    //console.log("Map Marker Ref:", currentMapReference);
    //console.log(currentMapReference);
    //console.log(mapDefaultZoom);

    let mapDefaultCenter =
      UUID === "6664290824508fa495cb0d962e625546"
        ? {
            lat: parseFloat(50.466574),
            lng: parseFloat(30.427237),
          }
        : defaultCenter;

    mapReference.setZoom(mapDefaultZoom);
    mapReference.setView(mapDefaultCenter);
    setCurrentMapKey((prev) => prev + 1);
  };

  const MapReferenceMarker = () => {
    const map = useMap();
    setMapReference(map);
    return null;
  };

  const toggleMapSize = (e) => {
    e.preventDefault();
    toggleWidth();
    console.log(mapReference);

    setTimeout(function () {
      mapReference.invalidateSize();

      // if (expandIcon === "fas fa-expand") {
      //   setExpandIcon("fas fa-compress");
      // } else {
      //   setExpandIcon("fas fa-expand");
      // }
    }, 400);

    return null;
  };

  useEffect(() => {
    console.log("getMarkerData");
    getMarkerData();
  }, []);

  return (
    <>
      <Loader isLoading={loading} />
      {!loading && (
        <>
          <MapContainer
            //refs={this.mapReference}
            //ref={(ref) => (this.mapRef = ref)}
            key={currentMapKey}
            style={{ height: "320px", zIndex: "10" }}
            //style={mapStyle}
            center={
              UUID === "6664290824508fa495cb0d962e625546"
                ? {
                    lat: parseFloat(50.466574),
                    lng: parseFloat(30.427237),
                  }
                : mapData && mapData[0]
                ? {
                    lat: parseFloat(mapData[0].latitude),
                    lng: parseFloat(mapData[0].longitude),
                  }
                : defaultCenter
            }
            zoom={mapDefaultZoom}
            //bounds={L.geoJson(geoJsonData).getBounds()}
            scrollWheelZoom={false}
          >
            <TileLayer
              //attribution='&copy; <a href="https://stadiamaps.com/">Stadia Maps</a>, &copy; <a href="https://openmaptiles.org/">OpenMapTiles</a> &copy; <a href="http://openstreetmap.org">OpenStreetMap</a> contributors'
              //url="https://cartodb-basemaps-{s}.global.ssl.fastly.net/light_all/{z}/{x}/{y}.png"
              //url="https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png"
              //url="https://{s}.basemaps.cartocdn.com/rastertiles/voyager_labels_under/{z}/{x}/{y}{r}.png"
              //url="https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png"
              url="https://{s}.tile.openstreetmap.de/{z}/{x}/{y}.png"
            />
            {/* <TileLayer url="https://{s}.tile.openstreetmap.de/{z}/{x}/{y}.png" /> */}
            <MapReferenceMarker />
            {/* <MarkerClusterGroup> */}
            {mapData
              ? mapData.map((marker, id) => (
                  <Marker
                    key={`marker-${id}`}
                    icon={L.icon({
                      iconUrl: marker.typeIcon,
                      iconSize: [35, 35],
                      iconAnchor: null,
                      popupAnchor: null,
                      shadowUrl: null,
                      shadowSize: null,
                      shadowAnchor: null,
                      //className: "leaflet-div-icon",
                    })}
                    position={[marker.latitude, marker.longitude]}
                  >
                    {/* <Marker key={`marker-${id}`} position={[5.415047, -5.569382]}> */}

                    <Popup>
                      <Facilitydetails data={marker} />
                    </Popup>
                  </Marker>
                ))
              : ""}
            {/* </MarkerClusterGroup> */}
            <FullscreenControl position="topleft" />
          </MapContainer>

          <div className="leaflet-top leaflet-right">
            <div className="leaflet-control leaflet-bar">
              <div
                className=""
                onClick={toggleMapSize}
                style={{
                  position: "absolute",
                  right: "9px",
                  background: "#1d2028",
                  top: "9px",
                  color: "#fff",
                  width: "30px",
                  height: "30px",
                  padding: "6px",
                  border: "1px solid #c8ced3",
                }}
              >
                <i className={expandIcon}></i>
              </div>
            </div>
          </div>
          <div className="reset-top leaflet-top leaflet-left">
            <div className="leaflet-top leaflet-left" style={{ width: "95px" }}>
              <div className="leaflet-control leaflet-bar">
                <div
                  className="resetButton"
                  onClick={resetMap}
                  style={{
                    left: "9px",
                    position: "relative",
                    background: "#1d2028 !important",
                    borderColor: "#fff !important",
                    color: "#fff !important",
                  }}
                >
                  <i className="fas fa-sync-alt"></i>
                </div>
              </div>
            </div>
          </div>
        </>
      )}
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
  };
};

export default connect(mapStateToProps, null)(FacilityMap);
