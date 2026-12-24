import React, { Component } from "react";
import { compose, withProps, withHandlers } from "recompose";
import {
  withScriptjs,
  withGoogleMap,
  GoogleMap,
  Marker,
  InfoWindow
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
import Facilitydetails from "./Facilitydetails";
import { Trans } from "react-i18next";
import { showAlert } from "../../../components/core/errorhandling";



const MapWithMarker = compose(
  withProps({
    googleMapURL: googleMapsScriptUrl,
    loadingElement: <div style={{ height: `100%` }} />,
    containerElement: <div style={{ height: `545px` }} />,
    mapElement: <div style={{ height: `100%` }} />,
  }),
  withScriptjs,
  withGoogleMap
)((props) => {
  return (
    <GoogleMap
      defaultZoom={7}
      defaultCenter={
        props.dataInfo && props.dataInfo.profile.location ? {
          lat: parseFloat(props.dataInfo.profile.location.coordinates[0]),
              lng: parseFloat(props.dataInfo.profile.location.coordinates[1]),
        }
        
            : defaultCenter
      }
      options={{
        styles: mapStyles,
        streetViewControl: false,
        mapTypeControl: false,
      }}
    >
      {props.dataInfo && Object.entries(props.dataInfo).map((marker, index) => {
       return (
            <Marker
              ref={props.ref}
              key={index}
              icon={{
               // url: marker.typeIcon,
               // scaledSize: new window.google.maps.Size(30, 30)
              }}
              position={{
                lat: marker[0] == "profile" && marker[1].location != null ? parseFloat(marker[1].location.coordinates[0])  : "",
                lng:marker[0] == "profile" && marker[1].location != null  ?  parseFloat(marker[1].location.coordinates[1]) : "",
              }}
              onClick={() => props.onMarkerClick(marker, index)}
              zIndex={index}
              title={marker.type || ''}
              onMouseOver={props.handleMouseOver}
              onMouseOut={props.handleMouseExit}
            >
              {props.showInfoWindow[index] && (
                <InfoWindow className="info-popup">
                  <div className="facilityDetailsPopup">
                    <div className="facilityDetailsPopupDiv">
                      {<p style={{color:'black'}}>UserId: {props.dataInfo.id}</p>}
                      {<p style={{color:'black'}}>UserName: {props.dataInfo.userName}</p>}
                      {<p style={{color:'black'}}>No Of Issues Raised: {props.dataInfo.noOfIssuesRaised}</p>}
                      {<p style={{color:'black'}}>Address: {props.dataInfo.locationDetails.formattedAddress}</p>}
                      
                      {/* <hr/> */}
              
                
                      </div>  
                    </div>
                  {/*<Facilitydetails data={marker} />*/}
                </InfoWindow>
              )}
            </Marker>
          );
         
       /* */
      })}
    </GoogleMap>
  )
  });

class FacilityMap extends Component {
  constructor(props) {
    super(props);
    this.state = {
      loading: true,
      isHeatMap: false,
      mapData: [],
      showMarker: {},
      currentMarker: null,
    };
    this.fooRef = React.createRef();
  }

  onMarkerClick = (p_val, index) => {
    this.setState(
      (prev) => {
        return {
          currentMarker: p_val,
        };
      },
      () => this.toggleMarker(index)
    );
  };

  toggleMarker = (index) => {
    console.log('showMarker')
    this.setState((prev) => {
      let oFinal = { showMarker: { [index]: prev.showMarker[index] ? !prev.showMarker[index] : true } };
      if (prev.showMarker) {
        oFinal.currentMarker = null;
      }
      return oFinal;
    });

  };

  componentDidMount = () => {
    let oRequest = {
      communityId: this.props.UUID,
      isactive: 1,
      languageId: this.props.languageId
    };
    let aData = [
      {
        "id": 10380,
        "communityId": "6664290824508fa495cb0d962e625546",
        "name": "КЗ КОР «Київський обласний центр профілактики та боротьби з ВІЛ/СНІДом»",
        "description": "",
        "code": "КЗ КОР «Київський обласний центр профілактики та боротьби з ВІЛ/СНІДом»",
        "email": "",
        "phone": "",
        "latitude": "50.471592100000002",
        "longitude": "30.469395200000001",
        "country": "Ukraine",
        "state": "Kyiv",
        "district": "",
        "city": "",
        "area": null,
        "postalCode": null,
        "type": "Hospitals",
        "subtype": null,
        "tags": [
          "Hospitals"
        ],
        "scope": null,
        "applicantsCount": null,
        "avgRatings": null,
        "address": "",
        "additionalInfo": null,
        "otherRemarks": null,
        "isactive": 1,
        "languageId": 1,
        "location": null,
        "createdDate": "2021-11-04 08:14:19",
        "createdBy": null,
        "lastModifiedDate": "2021-11-04 08:14:19",
        "lastModifiedBy": null,
        "typeIcon": "https://res.cloudinary.com/digz7clcj/image/upload/v1606307981/fkkiblwsxjyen8ryx3rx.svg",
        "extensionData": null,
        "barangay": null,
        "region": null
      }
    ],
    aMapData = aData,
    aMapDataTemp = [];
    aMapDataTemp = aMapData.filter(i => i.typeIcon != null && i.typeIcon != '')
    this.setState({
      mapData: aMapDataTemp,
      loading: false,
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
                {this.props.dataInfo?.profile?.location?.coordinates.length ?
                
                <MapWithMarker
                  ref={ref => this.fooRef = ref}
                  markers={mapData}
                  onMarkerClick={(marker, index) => this.onMarkerClick(marker, index)}
                  showInfoWindow={this.state.showMarker}
                  dataInfo={this.props.dataInfo}
                /> :  <div style={{height: '100px', display: 'flex', justifyContent: 'center', paddingTop: '20px'}}>Location Co-ordinates Not Available</div>
  }
                {/* </div>
                </div>*/}
              </div>
            </div>
          </div>
        )}
        {/* {showMarker && currentMarker && (
          
          <Modal isOpen={showMarker} toggle={this.toggleMarker} size="md-down" className="facilityDetailsModal">
            <ModalHeader toggle={this.toggleMarker}>
            Facility Id#{currentMarker.id}
            </ModalHeader>
            <ModalBody className="px-3 py-2" style={modalStyle}>
              {<Facilitydetails data={currentMarker} /> }
              <p ref={ref => this.fooRef = ref} data-tip='tooltip'>ttttbtbtthht</p>
              <button onClick={() => { ReactTooltip.show(this.fooRef) }}>awdwd</button>
              <ReactTooltip>
                <Facilitydetails data={currentMarker} />
              </ReactTooltip>
             </ModalBody>
          </Modal>
        )} */}
      </>
    );
  }
}


const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId
  };
};

const modalStyle = {
  maxHeight: "450px",
  height: "450px",
  overflow: "auto",
};

export default connect(mapStateToProps, null)(FacilityMap);
