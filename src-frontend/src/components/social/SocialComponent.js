import React, { useState } from "react";
import { Card, CardBody } from "reactstrap";
import { useTranslation } from "react-i18next";
import {
  Container,
  Row,
  Col,
  Button,
  Dropdown,
  DropdownButton,
  OverlayTrigger,
  Tooltip,
} from "react-bootstrap";
import API from "../../services";
import * as URL from "../../services/urls";
import whatsapp from "../../assets/images/social/whatsapp.png";
import facebook from "../../assets/images/social/facebook.png";
import mobileApp from "../../assets/images/social/mobileappnew.png";
import webapp from "../../assets/images/social/web.png";
import telegram from "../../assets/images/social/telegram.png";
import viber from "../../assets/images/social/viber.png";
import bot from "../../assets/images/social/bot.png";
import ussd from "../../assets/images/social/ussd.png";
import noimage from "../../assets/images/social/no-image.png";
import HighchartsReact from "highcharts-react-official";
import Highcharts from "highcharts";
import ChartComponent from "../highcharts/ChartComponent";



const SocialComponent = ({
  showBtns,
  title,
  data,
  tooltip,
  moduleWiseUsageData,
}) => {
  const [t] = useTranslation();
  const renderTooltip = (props) => (
    <Tooltip id="button-tooltip" {...props}>
      {tooltip}
    </Tooltip>
  );

  
  

  const [activeTab, setActiveTab] = useState(["1", true]);
  const toggle = (tab) => {
    // Dropdown selection
    if (activeTab[0] !== tab) setActiveTab([tab, true]);
  };

  // const renderList = (data) => {
  //   let rows = data;
  //   return (
  //     <>
  //       {rows.map((row) => (
  //         <Row style={styles.listAlign}>
  //           <Col xs={2}>
  //           {/* <ChartComponent
  //                             // options={disAggretionChart(item)}
  //                             // key={disAggreationDropdown}
  //                             className=""
  //                             showBtns={false}
  //                             hideDropdown={true}
  //                           /> */}
  //           {/* <HighchartsReact highcharts={Highcharts} options={props.value} /> */}
  //             {/* <div style={{ width: "80%", margin: "0 auto" }}> */}
  //             {/* {row.logo === "whatsapp" ? (
  //               <img src={whatsapp} alt="whatsapp" style={{ width: "100%" }} />
  //             ) : (
  //               ""
  //             )}
  //             {row.logo === "facebook" ? (
  //               <img src={facebook} alt="facebook" style={{ width: "100%" }} />
  //             ) : (
  //               ""
  //             )}
  //             {row.logo === "mobileApp" ? (
  //               <img
  //                 src={mobileApp}
  //                 alt="mobileApp"
  //                 style={{ width: "100%" }}
  //               />
  //             ) : (
  //               ""
  //             )}
  //             {row.logo === "webapp" ? (
  //               <img src={webapp} alt="webapp" style={{ width: "100%" }} />
  //             ) : (
  //               ""
  //             )}
  //             {row.logo === "viber" ? (
  //               <img src={viber} alt="viber" style={{ width: "100%" }} />
  //             ) : (
  //               ""
  //             )}
  //             {row.logo === "ussd" ? (
  //               <img src={ussd} alt="ussd" style={{ width: "100%" }} />
  //             ) : (
  //               ""
  //             )}
  //             {row.logo === "telegram" ? (
  //               <img src={telegram} alt="telegram" style={{ width: "100%" }} />
  //             ) : (
  //               ""
  //             )}
  //             {row.logo === "bot" ? (
  //               <img src={bot} alt="bot" style={{ width: "100%" }} />
  //             ) : (
  //               ""
  //             )} */}
  //             {/* </div> */}
  //           </Col>
  //           <Col xs={8} style={styles.countlabel}>
  //             {t(row.title)}
  //           </Col>
  //           <Col style={styles.countText}>{row.count}</Col>
  //         </Row>
  //       ))}
  //     </>
  //   );
  // };

  const channelUsageChart = (item ) => {
    
    let categoiesArr = []
    let valuesArr = []
    if(item.length > 0){
      item.forEach((ele) => {
        categoiesArr.push(ele.logo)
        if(ele.count == undefined){
          valuesArr.push(0)
        }else{
          valuesArr.push(ele.count)
        }
        
      })
      
    }
    if (true) {
      const disaggbyage = {
        chart: {
          type: "column",
          width: 300,
          height:350,
        },
        title: {
          text: "",
        },
        subtitle: {
          text: "",
        },
        credits: {
          enabled: false,
        },
        legend: {
          enabled: false,
        },
        exporting: {
          enabled: false,
        },
        xAxis: {
          categories: categoiesArr,
          crosshair: true,
        },
        yAxis: {
          min: 0,
          title: {
            text: "",
          },
          labels: {
            format: "{value}",
          },
        },
        tooltip: {
          headerFormat:
            '<span style="font-size:10px">{point.key}</span><table>',
          pointFormat:
            '<tr style="background:transparent"><td style="padding:0;background:transparent;color:#000000">{series.name}: </td>' +
            `<td style="padding:0;background:transparent;color:#000000"><b>  {point.y} ${
               ""
            }</b></td></tr>`,
          footerFormat: "</table>",
          shared: true,
          useHTML: true,
        },
        plotOptions: {
          column: {
            colorByPoint: true,
            pointPadding: 0.2,
            borderWidth: 0,
            dataLabels: {
              enabled: true,
              format:  "{point.y}",
            },
          },
          bar: {
            dataLabels: {
              enabled: true,
              format:  "{point.y}",
            },
          },
        },
        series: [
          {
            name: "",
            colors: ["#38A889","#7F7F7F","#FFBF00","#ED7D32","#FF0066"],
            data: valuesArr,
          },
        ],

        responsive: {
          rules: [
            {
              condition: {
                maxWidth: 300,
              },
              chartOptions: {
                legend: {
                  align: "center",
                  verticalAlign: "bottom",
                  layout: "horizontal",
                },
                yAxis: {
                  labels: {
                    align: "left",
                    x: 0,
                    y: -5,
                  },
                  title: {
                    text: null,
                  },
                },
                subtitle: {
                  text: null,
                },
                credits: {
                  enabled: false,
                },
              },
            },
          ],
        },
      };

      return disaggbyage;
    }
  };

  const renderList = (data) => {
    let rows = data;
    console.log("renderList",data)
    return (
      <>
        {rows.map((row) => (
          <Row style={styles.listAlign}>
            <Col xs={2}>
            {/* <ChartComponent
                              // options={disAggretionChart(item)}
                              // key={disAggreationDropdown}
                              className=""
                              showBtns={false}
                              hideDropdown={true}
                            /> */}
            {/* <HighchartsReact highcharts={Highcharts} options={props.value} /> */}
              {/* <div style={{ width: "80%", margin: "0 auto" }}> */}
              {/* {row.logo === "whatsapp" ? (
                <img src={whatsapp} alt="whatsapp" style={{ width: "100%" }} />
              ) : (
                ""
              )}
              {row.logo === "facebook" ? (
                <img src={facebook} alt="facebook" style={{ width: "100%" }} />
              ) : (
                ""
              )}
              {row.logo === "mobileApp" ? (
                <img
                  src={mobileApp}
                  alt="mobileApp"
                  style={{ width: "100%" }}
                />
              ) : (
                ""
              )}
              {row.logo === "webapp" ? (
                <img src={webapp} alt="webapp" style={{ width: "100%" }} />
              ) : (
                ""
              )}
              {row.logo === "viber" ? (
                <img src={viber} alt="viber" style={{ width: "100%" }} />
              ) : (
                ""
              )}
              {row.logo === "ussd" ? (
                <img src={ussd} alt="ussd" style={{ width: "100%" }} />
              ) : (
                ""
              )}
              {row.logo === "telegram" ? (
                <img src={telegram} alt="telegram" style={{ width: "100%" }} />
              ) : (
                ""
              )}
              {row.logo === "bot" ? (
                <img src={bot} alt="bot" style={{ width: "100%" }} />
              ) : (
                ""
              )} */}
              {/* </div> */}
            </Col>
            {/* <Col xs={8} style={styles.countlabel}>
              {t(row.title)}
            </Col>
            <Col style={styles.countText}>{row.count}</Col> */}
          </Row>
        ))}
      </>
    );
  };

  let disAggretionChart = (data) => {
    let valuesArr = []
    let catArr = []
    let percentArr = []
    
      catArr = Object.keys(data.percent)
      valuesArr = Object.values(data.percent)
      
      valuesArr.forEach((ele) => {
        percentArr.push(ele.toString() + "%")
      })
  
     
  
    const chartradial = {
        colors: ['#FFD700', '#C0C0C0', '#CD7F32'],
        chart: {
            type: 'column',
            inverted: true,
            polar: true,
            style: {
              fontFamily: 'Roboto'
          },
            width:300,
            height:280
        },
        title: {
            text: "",
            align: 'left'
        },
        subtitle: {
            text: '',
            align: 'left'
        },
        tooltip: {
            outside: true,
            pointFormat:
              '<tr style="background:transparent"><td style="padding:0;background:transparent;color:#000000">{series.name}: </td>' +
              `<td style="padding:0;background:transparent;color:#000000"><b>  {point.y} %</b></td></tr>`
        },
        credits:{
        enabled:false
        },
        legend:{
          enabled:false
          },
        pane: {
            size: '85%',
            innerSize: '20%',
            endAngle: 270
        },
        exporting: {
          enabled: false
      },
        xAxis: {
            tickInterval: 1,
            labels: {
                align: 'right',
                useHTML: true,
                allowOverlap: true,
                step: 1,
                y: 3,
               
                style: {
                    fontSize: '11px'
                }
            },
            lineWidth: 0,
            categories: catArr
        },
        yAxis: {
            crosshair: {
                enabled: true,
                color: '#333'
            },
            labels: {
              formatter: function () {
                  return  this.axis.defaultLabelFormatter.call(this) + '%';
              }            
          },
           
            lineWidth: 3,
            lineColor:"#ddd",
            min:0,
            max:100,
            tickInterval: 10,
            reversedStacks: false,
            endOnTick: true,
            showLastLabel: true
        },
        plotOptions: {
            column: {
                stacking: 'normal',
                dataLabels: {
                  enabled: true,
                  format: '{y}%'
              },
              labels: {
                format: '{y}%' // The $ is literally a dollar unit
            },
                colorByPoint: true,
                borderWidth: 0,
                pointPadding: 0,
                groupPadding: 0.15
            }
        },
        series: [{
            name: 'Challenges by Disaggregation',
            colors: ['#38a889', '#ed7d32', '#ffbf00','#0070c0','#FF0066'],
            data: valuesArr
        }
        
      ]
    }
    return chartradial
  }
  
  
  // const renderActiveUserIn30days = (data) => {
  //   let rows = data;
  //   if (rows) {
  //     console.log('renderActiveUserIn30days>>111', rows)
  //     return (
  //       <>
  //         {Object.keys(rows).map(key => (
  //           <Row style={styles.listAlign}>
  //             <Col xs={2}>
  //               {/* <div style={{ width: "80%", margin: "0 auto" }}> */}
  //               {key === "whatsapp" ? (
  //                 <img
  //                   src={whatsapp}
  //                   alt="whatsapp"
  //                   style={{ width: "100%" }}
  //                 />
  //               ) : (
  //                 ""
  //               )}
  //               {key === "facebook" ? (
  //                 <img
  //                   src={facebook}
  //                   alt="facebook"
  //                   style={{ width: "100%" }}
  //                 />
  //               ) : (
  //                 ""
  //               )}
  //               {key.toLocaleLowerCase() === "mobileapp" ? (
  //                 <img
  //                   src={mobileApp}
  //                   alt="mobileApp"
  //                   style={{ width: "100%" }}
  //                 />
  //               ) : (
  //                 ""
  //               )}
  //               {key === "webapp" ? (
  //                 <img src={webapp} alt="webapp" style={{ width: "100%" }} />
  //               ) : (
  //                 ""
  //               )}
  //               {key === "viber" ? (
  //                 <img src={viber} alt="viber" style={{ width: "100%" }} />
  //               ) : (
  //                 ""
  //               )}
  //               {key === "ussd" ? (
  //                 <img src={ussd} alt="ussd" style={{ width: "100%" }} />
  //               ) : (
  //                 ""
  //               )}
  //               {key === "telegram" ? (
  //                 <img
  //                   src={telegram}
  //                   alt="telegram"
  //                   style={{ width: "100%" }}
  //                 />
  //               ) : (
  //                 ""
  //               )}
  //               {key === "bot" ? (
  //                 <img src={bot} alt="bot" style={{ width: "100%" }} />
  //               ) : (
  //                 ""
  //               )}
  //               {/* </div> */}
  //             </Col>
  //             <Col xs={8} style={styles.modulecountlabel}>PEOPLE ON {key}</Col>
  //             <Col style={styles.countText}>{rows[key]}</Col>
  //           </Row>
  //         ))}
  //       </>
  //     );
  //   } else {
  //     return null;
  //   }
  // };

  return (
    <Card className={`bg-darkblue border-0 infoIcon h-400 overflow-auto `}>
      <CardBody>
        <>
          {showBtns && (
            <div className="text-right my-2 mr-2 hide">
              {/* <Button variant="primary" size="sm" className="mx-2 hide">
                #
              </Button>
              <Button
                variant="primary"
                className="mx-2 hide"
                size="sm"
              >
                %
              </Button> */}
              {/*  <Button
                variant="primary"
                className="mx-2"
                size="sm"
              >
                <i className="fas fa-chart-line"></i>
              </Button> */}
              {/* <DropdownButton
                id="dropdown-basic-button"
                title={t("Disaggregation")}
                variant="secondary"
                style={{ display: "inline-block", marginLeft: "10px" }}
              >
                <div>
                  <Dropdown.Header onClick={() => toggle("1")}>
                    GENDER
                  </Dropdown.Header>
                  <div
                    className={
                      activeTab[0] == "1" && activeTab[1] ? "" : "hide"
                    }
                    style={{ maxHeight: "125px", overflowY: "auto" }}
                  >
                    <Dropdown.Item href="#">Male</Dropdown.Item>
                    <Dropdown.Item href="#">Female</Dropdown.Item>
                    <Dropdown.Item href="#">Transgender</Dropdown.Item>
                  </div>
                </div>
                <div>
                  <Dropdown.Header onClick={() => toggle("2")}>
                    AGE GROUPS
                  </Dropdown.Header>
                  <div
                    className={
                      activeTab[0] == "2" && activeTab[1] ? "" : "hide"
                    }
                    style={{ maxHeight: "125px", overflowY: "auto" }}
                  >
                    <Dropdown.Item href="#">18 to 30</Dropdown.Item>
                    <Dropdown.Item href="#">31 to 45</Dropdown.Item>
                    <Dropdown.Item href="#">46 to 65</Dropdown.Item>
                    <Dropdown.Item href="#">66 or older</Dropdown.Item>
                  </div>
                </div>
                <div>
                  <Dropdown.Header onClick={() => toggle("3")}>
                    KEY POPULATIONS
                  </Dropdown.Header>
                  <div
                    className={
                      activeTab[0] == "3" && activeTab[1] ? "" : "hide"
                    }
                    style={{ maxHeight: "125px", overflowY: "auto" }}
                  >
                    <Dropdown.Item href="#">
                      Person living with HIV
                    </Dropdown.Item>
                    <Dropdown.Item href="#">Healthcare worker</Dropdown.Item>
                    <Dropdown.Item href="#">Miner</Dropdown.Item>
                    <Dropdown.Item href="#">Urban poor</Dropdown.Item>
                    <Dropdown.Item href="#">Rural poor</Dropdown.Item>
                    <Dropdown.Item href="#">Prisoner</Dropdown.Item>
                    <Dropdown.Item href="#">Refugee</Dropdown.Item>
                    <Dropdown.Item href="#">Migrant</Dropdown.Item>
                    <Dropdown.Item href="#">
                      Person who uses drugs
                    </Dropdown.Item>
                    <Dropdown.Item href="#">
                      Person with a disability
                    </Dropdown.Item>
                    <Dropdown.Item href="#">
                      Ethnic minority/indigenous person
                    </Dropdown.Item>
                  </div>
                </div>
                <div>
                  <Dropdown.Header onClick={() => toggle("4")}>
                    TB/NON TB
                  </Dropdown.Header>
                  <div
                    className={
                      activeTab[0] == "4" && activeTab[1] ? "" : "hide"
                    }
                    style={{ maxHeight: "125px", overflowY: "auto" }}
                  >
                    <Dropdown.Item href="#">Drug susceptible TB</Dropdown.Item>
                    <Dropdown.Item href="#">
                      Multi-drug resistant TB
                    </Dropdown.Item>
                    <Dropdown.Item href="#">
                      Extensively-drug resistant TB
                    </Dropdown.Item>
                    <Dropdown.Item href="#">I do not have TB</Dropdown.Item>
                  </div>
                </div>
              </DropdownButton> */}
              <p
                style={{ textAlign: "right", display: "inline-block" }}
                className="mx-2"
              >
                <OverlayTrigger
                  placement="bottom"
                  delay={{ show: 250, hide: 400 }}
                  overlay={renderTooltip}
                >
                  <Button style={styles.infoButton} className="infoIconButton">
                    <i
                      className="fa fa-info-circle"
                      aria-hidden="true"
                      style={{ fontSize: "20px" }}
                    ></i>
                  </Button>
                </OverlayTrigger>
              </p>
            </div>
          )}

          <Container>
            <Row>
              <Col xs={12} className="usageonboardmain">
                <h5 className="text-center hide" style={styles.headingText}>
                  {title}
                </h5>
                {/* {renderList(data)} */}
                <ChartComponent
                    options={channelUsageChart(data)}
                    // key={updateAgeChart + "" + filterMenu}
                    className=""
                    // showBtns={false}
                    hideDropdown={true}
                  />
              </Col>
              {/* <Col xs={12}>
                <h5 className="text-center" style={styles.headingText}>
                  {t("ACTIVE USERS IN LAST 30 DAYS")}
                </h5>
                {renderActiveUserIn30days(moduleWiseUsageData)}
              </Col> */}
            </Row>
          </Container>
        </>
      </CardBody>
    </Card>
  );
};

const styles = {
  listAlign: {
    display: "flex",
    alignItems: "center",
    marginBottom: "15px",
  },
  countlabel: {
    fontSize: ".8rem",
  },
  modulecountlabel: {
    fontSize: ".8rem",
    textTransform: "uppercase",
  },
  countText: {
    fontSize: ".8rem",
    fontWeight: "500",
  },
  headingText: {
    color: "#fff",
    margin: "38px 0 23px",
  },
  infoButton: {
    padding: "0",
    border: "0",
  },
};
export default SocialComponent;
