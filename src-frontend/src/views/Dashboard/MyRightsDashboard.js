import React, { useState, useEffect } from "react";
import { useTranslation } from "react-i18next";
import { connect } from "react-redux";
import { Container,Card, Button, Row, Col } from "react-bootstrap";
import Loader from "../../components/loaders/loader";
import API from "../../services";
import * as URL from "../../services/urls";
import * as CHARTCONF from "../../components/highcharts/chartconfig";
import ChartComponent from "../../components/highcharts/ChartComponent";
const MyRightsDashboard = ({UUID,languageId}) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [caseStatusList,setcaseStatusList] = useState(null);
    const [totalCount,settotalCount] = useState(0);
    const [categories,setcategories] = useState(null);
    const [gender,setgender] = useState(null);
    const [supportList,setsupportList] = useState(null)
    
    const optionsManipulation = (p_options) => {
        p_options.tooltip = {
          formatter: function() {
            // console.log("this.series", this)
              return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><b>%</b><br/>`;
          },
          shared: true
      }
        return p_options;
    };

    useEffect(() =>{
        let oRequest = {
            communityId: UUID,
            languageId: 1,
            selectedLanguage: languageId
        }
        API.post(URL.getCaseListForDashboard,oRequest).then(({data}) =>{
            let aData = data.data ? data.data : [],oStatus = {},oGender = {},
            oSupport = {},oCats = {};
            aData.forEach(({gender,caseStatus,caseCategory,caseReport}) => {
                oStatus[caseStatus] = (oStatus[caseStatus] || 0) + 1;
                if(gender){
                    oGender[gender] = (oGender[gender] || 0) + 1;
                }
                if(Array.isArray(caseCategory)){
                    caseCategory.forEach(({categoryName}) =>{
                        oCats[categoryName] = (oCats[categoryName] || 0) + 1;
                    });
                }
                if(Array.isArray(caseReport)){
                    caseReport.forEach(({supportName}) =>{
                        oSupport[supportName] = (oSupport[supportName] || 0) + 1;
                    })
                }
            });
            setcaseStatusList(oStatus);
            settotalCount(aData.length);
            setcategories(oCats);
            setgender(oGender);
            setsupportList(oSupport)
            setLoading(false);
        }).catch(e =>{
            setLoading(false);
        })
    },[UUID]);

    const computeBarChart = (p_data,p_text='',p_height) => {
        let aLables = [],
        oColumns = [],nTotal = 0;
        for(let j in p_data){
            nTotal += p_data[j];
        }
        if(nTotal === 0){
            return null;
        }
        for (let y in p_data) {
            aLables.push(t(y));
            let nCount = parseInt(p_data[y]),
                nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
            oColumns.push({
                name: t(y),
                count: nCount,
                y: nCount,
                percent: nPer,
            });
        }

        let oChartConf = CHARTCONF.columnConfig(
            "column",
            [{ name: t("Services"), data: oColumns }],
            aLables,
            t(p_text),
            '',
            p_height
        );
        // return oChartConf;
        let finalOptions = optionsManipulation(oChartConf)
        return finalOptions;
    };

    const computePieChart = (p_data,p_text='') => {
        let oData = {},
            nTotal = 0,
            aLables = [],
            aPie = [];
        for (let i in p_data) {
            nTotal += p_data[i];
            oData[i] = p_data[i];
            aLables.push(i);
        }
        
        for (let y in aLables) {
            let nCount = parseInt(oData[aLables[y]]),
            nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
            aPie.push({
            name: aLables[y],
            count: nCount,
            y: nCount,
            percent: nPer,
            });
        }
    
        let oChartConf = CHARTCONF.pieConf(
            aPie,
            t(p_text)
        );
        return oChartConf;
    }

    
    return (
        <>
            <Loader isLoading={loading} />
            <Container>
                <Row className="my-2">
                    {
                       caseStatusList &&  
                        <Col sm="12">
                            <ChartComponent
                                options={computeBarChart(caseStatusList,"Case Wise Distribution",35)}
                                className="h-400 overflow-auto"
                            />
                        </Col>
                    }
                    {
                        categories &&  
                        <Col sm="12" md="6"> 
                            <ChartComponent
                                options={computePieChart(categories,'Category Wise Distribution')}
                                className="h-400 overflow-auto"
                            />
                        </Col>
                    }
                    {/* {
                        gender &&  
                        <Col sm="12" md="6"> 
                            <ChartComponent
                                options={computePieChart(gender,'Gender Wise Distribution')}
                                className="h-400 overflow-auto"
                            />
                        </Col>
                    } */}
                    {
                       supportList &&  
                        <Col sm="12" md="6">
                            <ChartComponent
                                options={computeBarChart(supportList,'Support Wise Distribution')}
                                className="h-400 overflow-auto"
                            />
                        </Col>
                    }
                </Row>
            </Container>
        </>
    )
}


const mapStateToProps = ({ communityData , selectedLang}) => {
    return {
      UUID: communityData.communityId ? communityData.communityId : null,
      languageId:selectedLang ? selectedLang.languageId : 1
    };
  };
  
export default connect(mapStateToProps, null)(MyRightsDashboard);
