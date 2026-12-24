import React,{useState,useEffect} from 'react';
import {Card ,Button,Form,Row,Col} from 'react-bootstrap';
import {  Dropdown, DropdownToggle, DropdownMenu, DropdownItem } from 'reactstrap';
import  {useTranslation} from 'react-i18next'
import { connect } from "react-redux";
import { reloadPage } from "../../actions";
import Loader from "../../components/loaders/loader";
import API from "../../services";
import * as URL from "../../services/urls";
import { showAlert } from "../../components/core/errorhandling";
import ChartComponent from "../../components/highcharts/ChartComponent";
import DrilldownChartComponent from "../../components/highcharts/DrilldownChartComponent";
import {
    lineConfig,
    columnConfig,
    pieConf,
    bubbleConfig
  } from "../../components/highcharts/chartconfig";

const Chartsrepresent = ({ UUID, reloadPage, appState, languageId}) => {
    const [t] = useTranslation();
    const [serviceData, setServiceData] = useState([]);
    const [channelwiseregistrationData, setchannelwiseregistrationData] = useState([]);
    const [yearList,setyearList] = useState([]);
    const [isLangDropdownOpen,setIsLangDropdownOpen] = useState(false);
    const [changeYear,setchangeYear] = useState({"value":"2021","label":"2021"});
    const [chartType,setchartType] = useState("Column");
    const [bubbleChart,setbubbleChart] = useState([]);
    useEffect(() => {
        let oConfigFilter = {
            communityId: UUID,
          },
          oConfig =  API.post(URL.getDashboardChartsData,oConfigFilter),
          oBubble = API.post(URL.getBubbleDashboardChartsData,{})
      
          Promise.all([oConfig,oBubble]).then(([config,bubbledata]) => {
            let aData = config.data.data || [];
            let yearData = [];
            let bubbleValue = bubbledata.data.data.responseData || [];
            setbubbleChart(bubbleValue)
            Object.keys(aData[0]).map((i,v) => {
              if(i != "socialChannels"){
              Object.keys(aData[0][i]).map((data,index) =>{
                var obj ={};
                obj.label =data;
                obj.value = data;
                yearData.push(obj)
              })
            }
            })
            setyearList(Object.values(yearData.reduce((acc,cur)=>Object.assign(acc,{[cur.label]:cur}),{})));
            setServiceData(aData);
          }).catch(e =>{
            console.log(e);
           // showAlert();
           // setLoading(false);
          })
    }, [UUID]);


    const computePieSummary = (data) => {
      if (serviceData.length) {
       let xaxis = Object.keys(serviceData[0].channelwiseregistration);
       let arraytemp = [];
       var chartData = {
       };
        
       Object.keys(serviceData[0].channelwiseregistration).map((i,v) =>{
        if(!chartData[i]){
            chartData[i] = {
                "categories" :[],
                "series": {}
            }
        }
        Object.keys(serviceData[0].channelwiseregistration[i]).map((j,k) => {
            chartData[i].categories.push(j);
            serviceData[0].channelwiseregistration[i][j].map((a,b) => {
                let sKey = Object.keys(a)[0];
               if(!chartData[i].series[sKey]){
                  chartData[i].series[sKey] = []
                }else{
                    chartData[i].series[sKey].push(a[sKey])
                }
            })
        })
       })
      var tempYear = data != undefined ? data : "2021";

      Object.keys(chartData[tempYear].series).map((i,v) => {
        var obj ={};
        obj.name = i;
        obj.data = chartData[tempYear].series[i]
        arraytemp.push(obj)
      })
      
        
        arraytemp.map((i,v) => {
          var a = i.data;
          var sum = a.reduce(function(a, b) { return a + b; }, 0);
          return i.data = [sum]
        })

        var temparray = [{
          "name":"Brand",
          "data":[]
          }]
          
          for(var i in arraytemp){
            var obj ={}
            obj.name = arraytemp[i].name;
            obj.y = arraytemp[i].data[0]
            temparray[0].data.push(obj)
          }

        let oChartConf1 = pieConf(
          temparray[0].data,
          t("Channel Wise Registration"),
          "",
          '56'
        );
        oChartConf1.tooltip.enabled = false;
      return oChartConf1;
    }
    return null;
    }

    const computeServiceSummary = (data) => {

        if (serviceData.length) {
           let xaxis = Object.keys(serviceData[0].channelwiseregistration);
           let arraytemp = [];
           var chartData = {
           };
            
           Object.keys(serviceData[0].channelwiseregistration).map((i,v) =>{
            if(!chartData[i]){
                chartData[i] = {
                    "categories" :[],
                    "series": {}
                }
            }
            
            Object.keys(serviceData[0].channelwiseregistration[i]).map((j,k) => {
                chartData[i].categories.push(j);
                serviceData[0].channelwiseregistration[i][j].map((a,b) => {
                    let sKey = Object.keys(a)[0];
                   if(!chartData[i].series[sKey]){
                      chartData[i].series[sKey] = []
                    }else{
                        chartData[i].series[sKey].push(a[sKey])
                    }
                })
            })
           })

          var tempYear = data != undefined ? data : "2021";

          Object.keys(chartData[tempYear].series).map((i,v) => {
            var obj ={};
            obj.name = i;
            obj.data = chartData[tempYear].series[i]
            arraytemp.push(obj)
          })

            let oChartConf = columnConfig(
              'column',
              arraytemp,
              chartData[tempYear].categories,
              t("Channel Wise Registration")
            );
              oChartConf.tooltip.enabled = true;
              oChartConf.plotOptions.column.dataLabels.enabled = false;
              oChartConf.legend.enabled = true;
              oChartConf.plotOptions.column.stacking = 'percent'
              oChartConf.tooltip =  {
                formatter() {   // Use a normal fn, not a fat arrow fn
                  return this.points.reduce(function (s, point) {
                    return s + '<br/>' + point.series.name + ': ' +
                    point.y + ' (' + parseInt(point.percentage) +'%)';
                  }, '<b>' + this.x + '</b>');
                },
              shared: true
        }
        return oChartConf;
        }
        return null;

       
      };

      const computeRegistration = (data) => {
        if (serviceData.length) {
           let xaxis = Object.keys(serviceData[0].registrationvsregistration);
           let arraytemp = [];
           var chartData = {
           
        };
            
           Object.keys(serviceData[0].registrationvsregistration).map((i,v) =>{
            if(!chartData[i]){
                chartData[i] = {
                    "categories" :[],
                    "series": {}
                }
            }
            
            Object.keys(serviceData[0].registrationvsregistration[i]).map((j,k) => {
                chartData[i].categories.push(j);
                serviceData[0].registrationvsregistration[i][j].map((a,b) => {
                    let sKey = Object.keys(a)[0];
                    Object.keys(a).map((h,l) => {
                      if(!chartData[i].series[h]){
                        chartData[i].series[h] = []
                      }else{
                          chartData[i].series[h].push(a[h])
                      }
                    })
                })
            })
           })
          
           var tempYear = data != undefined ? data : "2021";
           let colors = ['#2f7ed8', '#db722c'];
          Object.keys(chartData[tempYear].series).map((i,v) => {
            var obj ={};
            if(i == "registrationCount"){
              obj.name = "Registration";
            }else if(i == "reportedCount"){
              obj.name = "Issue Reported";
            }else{
              obj.name = i;
            }
            
            obj.color = colors[v];
            obj.data = chartData[tempYear].series[i]
            arraytemp.push(obj)
          })
    
          let oChartConf2 = columnConfig(
              'column',
              arraytemp,
              chartData[tempYear].categories,
            t("Registration Vs Issue Reported")
          );
          oChartConf2.tooltip.enabled = true;
          oChartConf2.plotOptions.column.dataLabels.enabled = false;
          oChartConf2.legend.enabled = true;
          return oChartConf2;
        }
        return null;
      };

      const computeBubbleChart = () => {
        let bubbleTempArray = [];
        Object.keys(bubbleChart).map((j,k) => {
          var obj = {
            name: j,
            data: [{
                name: j,
                value: k
            }]
        }

        bubbleTempArray.push(obj);
        })

        let bubbleConf = bubbleConfig(
          'packedbubble',
          bubbleTempArray,
          t("Most Used Keywords")
        );
       // bubbleConf.legend.enabled = true;
        return bubbleConf;
      }

      const languageToggle = () => {
        setIsLangDropdownOpen(prev => !prev)
    }

    const handleLanguageChange = (p_val) => {
      setchangeYear(p_val)
    }

    return (
      <div>
         <Dropdown  isOpen={isLangDropdownOpen} toggle={languageToggle} className="mt-3 mb-4 text-right mr-4">
                <DropdownToggle caret  outline color="light">
                   {changeYear.length != 0 ? changeYear.label : 'Select Year'}
                </DropdownToggle>
                <DropdownMenu>
                {
               yearList.map((ele,ind) => <DropdownItem key={ind} onClick={e => handleLanguageChange(ele)}>{ele.value}</DropdownItem>)
              }
                </DropdownMenu>
            </Dropdown>
           
            <Card>
            <Card.Body>
                <Row>
                    
                    <Col sm="12" md="6">
                      <div className="chartRadio">
                                <Form.Check type="radio" id={`radio`} custom>
                                    <Form.Check.Input type="radio" name="checkbased"   checked={chartType == "Column"}  onChange={e => setchartType('Column')}/>
                                    <Form.Check.Label>{t('Column')}</Form.Check.Label>
                                </Form.Check>
                                <Form.Check type="radio" id={`radio~1`} custom>
                                    <Form.Check.Input type="radio"   name="checkbased"  checked={chartType == "Pie"}  onChange={e => setchartType('Pie')} />
                                    <Form.Check.Label>{t('Pie')}</Form.Check.Label>
                                </Form.Check>
                                </div>
                                {chartType == "Pie" && (<ChartComponent
                      options={computePieSummary(changeYear.label)}
                      className="h-500 overflow-auto"
                    />
                    )}
                    {chartType == "Column" && (<ChartComponent
                      options={computeServiceSummary(changeYear.label)}
                      className="h-200 overflow-auto"
                    />
                    )}

                  </Col>
                  <Col sm="12" md="6">
                    <ChartComponent
                      options={computeRegistration(changeYear.label)}
                      className="h-200 overflow-auto"
                    />
                  </Col>
                    
                  <Col sm="12" md="6">
                    <ChartComponent
                      options={computeBubbleChart()}
                      className="h-400 overflow-auto"
                    />
                  </Col>
                </Row>
            </Card.Body>
        </Card>
      </div>
       
    )
}

const mapStateToProps = ({ communityData, appState, selectedLang }) => {
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        communityData: communityData,
        appState: appState,
        languageId: selectedLang.languageId,
        languageList: communityData.communityLanguageLinking ? communityData.communityLanguageLinking : []
    };
};

export default connect(mapStateToProps, { reloadPage })(Chartsrepresent);
