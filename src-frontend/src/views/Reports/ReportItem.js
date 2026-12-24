import React,{useState} from 'react';
import {useTranslation} from 'react-i18next';
import {connect} from 'react-redux';
import API from '../../services';
import Loader from "../../components/loaders/loader";
import {casereportsWithComments,casereportsWithWithoutComments,baseUrl} from '../../services/urls';
import { showAlert } from '../../components/core/errorhandling';

const ReportItem = ({UUID,title,subtitle,withComments})=> {
    const [loading,setLoading] = useState(false);
    const [t] = useTranslation();
    const onClick = (e) =>{
        setLoading(true)
        e.preventDefault();
        let oRequest = {
            communityId:UUID
        },
        sUrl = withComments ? casereportsWithComments : casereportsWithWithoutComments;
        API.post(sUrl,oRequest).then(({data}) =>{
            let sPath = data.data.path,
                sFilename = sPath ? sPath.split('/excel')[1] : '', 
                sFinalUrl = '';
            if(sFilename){
                sFinalUrl = `${baseUrl}/excel${sFilename}`;
                window.open(sFinalUrl);
            }
            setLoading(false);
        }).catch(e =>{
            console.log(e);
            showAlert();
            setLoading(false);
        });
    }
    return (
        <>
            <Loader isLoading={loading} />
            <div className="list-group-item list-group-item-action my-1 border-top card-header" onClick={onClick}>
                <div className="d-flex w-100 justify-content-between">
                    <h5 className="mb-1">{t(title)}</h5>
                </div>
                <small>{t(subtitle)}</small>
            </div>
        </>
    )
}

const mapStateToProps = ({communityData}) => {
    return {UUID:communityData.communityId ? communityData.communityId : null}
}

export default connect(mapStateToProps,null)(ReportItem);

