import React, {useState, useEffect} from 'react'
import Dropdown from './Common/Dropdown';
import Fileupload from './Common/Fileupload';
import DownloadTemplate from './Common/DownloadTemplate';
import { useTranslation } from "react-i18next";
import moment from "moment";
import Loader from "../../../components/loaders/loader";
import API from "../../../services";
import * as URL from "../../../services/urls";
import { connect } from "react-redux";
import _, { forEach } from "lodash";
import {
  filterData,
  filterServiceData,
  computeLocationFilters,
} from "../../../helper";

function UploadSurvey({ UUID, languageId, globalFilters }) {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [activeTab, setactiveTab] = useState("");
  const [serviceData, setserviceData] = useState([]);
  const [serviceList, setserviceList] = useState([]);
  const [currentServiceData, setCurrentServiceData] = useState([]);
  const [questionList, setQuestionList] = useState([]);
  const [serviceQuestionResponseData, setserviceQuestionResponseData] = useState([])
  useEffect(() => {
    setLoading(true);
 
    let oServiceListRequest = { communityId: UUID, languageId: languageId };
    
    let oServiceList = API.post(
      URL.getSurveyByCommunityId,
      oServiceListRequest
    );
    Promise.all([oServiceList])
      .then(([serviceList]) => {
        let services =
          serviceList && serviceList.data ? serviceList.data.data : [];
        
          let options = [];
          services.forEach((s, idx) => { 
            let optionsObj = {
            // id: s.id,
            label: s.name,
            value: s.id
          }
          options = [  ...options ,optionsObj ];
        })
        setserviceList(options)
      })
  }, [UUID, ]);


  
  return (
    <>
      <div className='tempdropdownwrapper'>
        <div className='tempdropdownleftdiv'>
          <DownloadTemplate />
        </div>
        <div className='tempdropdownrightdiv'>
          <Dropdown list={serviceList} />
        </div>
      </div>
      <Fileupload permittedfileExt={["xlsx"]} />
    </>
  )
};

const mapStateToProps = ({ communityData, selectedLang, globalFilters }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang ? selectedLang.languageId : 1,
    globalFilters: globalFilters,
  };
};

export default connect(mapStateToProps, null)(UploadSurvey);