import React,{useState,useEffect} from 'react';
import { Modal, ModalHeader, ModalBody } from 'reactstrap';
import { compose, withProps, withHandlers } from "recompose";
import { withScriptjs, withGoogleMap, GoogleMap, Marker } from "react-google-maps";
import { MarkerClusterer } from "react-google-maps/lib/components/addons/MarkerClusterer";
import HeatmapLayer from "react-google-maps/lib/components/visualization/HeatmapLayer";
import {Button} from 'reactstrap';
import {connect} from 'react-redux';
import {mapStyles,defaultCenter,markerDta} from '../../data/mapconfig';
import API from '../../services';
import Loader from '../../components/loaders/loader';
import {mapListUrl} from '../../services/urls';
import Spiderfy from './Spiderfy';
import Casedetails from './Casedetails';
import { googleMapsScriptUrl } from "../../config/runtime";


const MapWithAMarkerClusterer = compose(
    withProps({
        googleMapURL: googleMapsScriptUrl,
        loadingElement: <div style={{ height: `100%` }} />,
        containerElement: <div style={{ height: `545px` }} />,
        mapElement: <div style={{ height: `100%` }} />
    }),
    withHandlers({
        onMarkerClustererClick: () => (markerClusterer) => {
            const clickedMarkers = markerClusterer.getMarkers();
            console.log(`Current clicked markers length: ${clickedMarkers.length}`)
            console.log(clickedMarkers)
        },
    }),
    withScriptjs,
    withGoogleMap
)(props =>
    <GoogleMap
    defaultZoom={5}
    defaultCenter={
        props.markers[0] ? 
        { lat: parseFloat(props.markers[0].latitude), lng: parseFloat(props.markers[0].longitude)}
        :defaultCenter
    }
    options={{
        styles: mapStyles
    }}
  >
      
        <MarkerClusterer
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
                            onClick={()=> props.onMarkerClick(marker)}
                            zIndex={index}
                        />
                    })
                }
        </MarkerClusterer>
  </GoogleMap>
);

const MapWithAHeatMap = compose(
    withProps({
        googleMapURL: googleMapsScriptUrl,
        loadingElement: <div style={{ height: `100%` }} />,
        containerElement: <div style={{ height: `545px` }} />,
        mapElement: <div style={{ height: `100%` }} />
    }),
    withHandlers({
        onMarkerClustererClick: () => (markerClusterer) => {
            const clickedMarkers = markerClusterer.getMarkers();
            console.log(`Current clicked markers length: ${clickedMarkers.length}`)
            console.log(clickedMarkers)
        },
    }),
    withScriptjs,
    withGoogleMap
)(props =>
    <GoogleMap
    defaultZoom={5}
    defaultCenter={
        props.markers[0] ? 
        { lat: parseFloat(props.markers[0].latitude), lng: parseFloat(props.markers[0].longitude)}
        :defaultCenter
    }
    options={{
        styles: mapStyles
    }}
  >
    <HeatmapLayer options={{radius:20}} data={props.markers.map(({latitude,longitude})=> {
        return new window.google.maps.LatLng(latitude,longitude)
    })}/>
  </GoogleMap>
);

const Map = ({UUID}) => {
    const [loading,setLoading] = useState(true);
    const [isHeatMap,setIsHeatMap] = useState(false);
    const [mapData,setMapData] = useState([]);
    const [showMarker,setShowMarker] = useState(false);
    const [currentMarker,setCurrentMarker] = useState(null);

    useEffect(() =>{
        console.log(UUID);
        let oRequest = {
            communityId: UUID,
            languageId:1
        };
        API.post(mapListUrl,oRequest).then(({data}) =>{
            console.log(data);
            let aData = data.data,
                aMapData = [];
            aData.forEach(e => {
                if(e.coordinates[0] && e.coordinates[1]){
                    aMapData.push({...e,latitude:e.coordinates[0],longitude:e.coordinates[1]})
                }
            })
            setMapData(aMapData);
            setLoading(false);
        }).catch(e=>{
            setLoading(false);
        })
    },[]);

    useEffect(() =>{
        if(currentMarker){
            setShowMarker(prev => !prev);
        }
    },[currentMarker]);

    const onMarkerClick = (p_val) =>{
        console.log(p_val)
        setCurrentMarker(p_val);
    }

    const heatMapToggle = () =>{
        console.log(isHeatMap)
        setIsHeatMap(prev => !prev);
    }

    const toggleMarker = () =>{
        if(showMarker){
            setCurrentMarker(null);
        }
        setShowMarker(prev => !prev);
    }

    return (
        <>
            <Loader isLoading={loading}/>
            {   !loading && 
                <div className="container">
                    <div className="row">
                        <div className="col-12">
                            <div className="card">
                                <div className="card-body">
                                    {
                                        isHeatMap ? 
                                        <MapWithAHeatMap 
                                            markers={mapData}
                                        />:
                                        <MapWithAMarkerClusterer 
                                            onMarkerClick={onMarkerClick} 
                                            markers={mapData}
                                        />
                                    }
                                </div>
                            </div>
                            
                        </div>
                    </div>
                </div>
            }
            {
                showMarker &&
                <Modal isOpen={showMarker} toggle={toggleMarker} size='lg'>
                    <ModalHeader toggle={toggleMarker}>Case Id#{currentMarker.caseId}</ModalHeader>
                    <ModalBody className="px-3 py-2" style={modalStyle}>
                        <Casedetails data={currentMarker}/>
                    </ModalBody>
                </Modal>
            }
        </>
    )
}

const mapStateToProps = ({communityData}) => {
    return {UUID:communityData.communityId ? communityData.communityId : null}
}

const modalStyle= {
    maxHeight:'450px',
    height:'450px',
    overflow:'auto'
}


export default connect(mapStateToProps,null)(Map);
