import React from "react";
import ChartComponent from "../../components/highcharts/ChartComponent";
import HighchartsReact from "highcharts-react-official";
import Highcharts from "highcharts";
import HighchartMore from "highcharts/highcharts-more";
import ProgressBar from 'react-bootstrap/ProgressBar';
import Dropdown from 'react-bootstrap/Dropdown';
import Form from 'react-bootstrap/Form';
import Button from 'react-bootstrap/Button';
import OverlayTrigger from 'react-bootstrap/OverlayTrigger';
import Tooltip from 'react-bootstrap/Tooltip';
import Card from 'react-bootstrap/Card';

const chart1 = {
  chart: {
      type: 'column'
  },
  title: {
  style: {
           fontWeight: 'bold',
           color:'red'
          },
      text: ''
  },
  /*subtitle: {
      text: 'Data Source: Data source name',
       floating: false,
       useHTML: true,
    align: 'left',
    x: 10,
    verticalAlign: 'bottom',
    y: 15,
    style: {
      fontSize: '9px',
      color: '#014363',
      fontWeight: 'bold',
    }
  },*/
  xAxis: {
labels: {
          style: {
           fontWeight: 'bold',
          }},
      categories: [
          'Availability',
           'Accessibility',
          'Acceptibility',
          'Quality',
          'Stigma',
          'Discrimination',
      ],
      crosshair: true
  },
  yAxis: {
         labels: {
         format: '{value}%',
          style: {
           fontWeight: 'bold',
          }},
      min: 0,
      title: {
          text: ''
      }
  },
  credits: {
   enabled: false
  },
  tooltip: {
      headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
      pointFormat: '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
          '<td style="padding:0"><b>{point.y:,.0f} </b></td></tr>',
      footerFormat: '</table>',
      shared: true,
      useHTML: true
  },
  plotOptions: {
      column: {
          pointPadding: 0.2,
          borderWidth: 0,
          stacking: 'normal',
           dataLabels: {
            format: '<b>{point.y}</b>%',
              enabled: false,
             
               style: {
      
      color: 'white',
     
    }
          }
      }
  },
  series: [{
      name: 'Treatment',
      data: [200, 230, 50, 50,150,110],
      color:'#f8cbad'
      

  }, {
      name: 'Testing',
      data: [50,100, 30, 100,150,80],
      color: '#ffe699'

  }, {
      name: 'Screening',
      data: [100, 50, 150, 50,200,250],
      color: '#2d9290'
      

  }],
  
   exporting: {
        enabled:false 
      },
}

const chart2 = {
  chart: {
      type: 'column'
  },
  title: {
  style: {
           fontWeight: 'bold',
           color:'red'
          },
      text: ''
  },
  /*subtitle: {
      text: 'Data Source: Data source name',
       floating: false,
       useHTML: true,
    align: 'left',
    x: 10,
    verticalAlign: 'bottom',
    y: 15,
    style: {
      fontSize: '9px',
      color: '#014363',
      fontWeight: 'bold',
    }
  },*/
  xAxis: {
labels: {
          style: {
           fontWeight: 'bold',
          }},
      categories: [
          'Availability',
          'Accessibility',
          'Acceptabality',
           'Quality',
      ],
      crosshair: true
  },
  yAxis: {
         labels: {
         format: '{value}%',
          style: {
           fontWeight: 'bold',
          }},
      min: 0,
      title: {
          text: ''
      }
  },
  credits: {
   enabled: false
  },
  tooltip: {
      headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
      pointFormat: '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
          '<td style="padding:0"><b>{point.y:,.0f}% </b></td></tr>',
      footerFormat: '</table>',
      shared: true,
      useHTML: true
  },
  plotOptions: {
      column: {
          pointPadding: 0.2,
          borderWidth: 0,
          //stacking: 'normal',
           dataLabels: {
            format: '<b>{point.y}</b>%',
              enabled: true,
             y:35,
               style: {
     // fontWeight: 'bold',
      color: 'white',
     
    }
          }
      }
  },
  series: [{
      name: '',
      data: [29,20,10,41],
      color:'#02afca',
      showInLegend:false
      

  }, ],
  
   exporting: {
          
      },
}

const chart3 = {
  chart: {
      type: 'line'
  },
  title: {
  style: {
           fontWeight: 'bold',
           color:'red'
          },
      text: ''
  },
  /*subtitle: {
      text: 'Data Source: Data source name',
       floating: false,
       useHTML: true,
    align: 'left',
    x: 10,
    verticalAlign: 'bottom',
    y: 15,
    style: {
      fontSize: '9px',
      color: '#014363',
      fontWeight: 'bold',
    }
  },*/
  xAxis: {
labels: {
          style: {
           fontWeight: 'bold',
          }},
      categories: [
         'Jan','Feb','March','April','May','June','July','August','September'
      ],
      crosshair: true
  },
  yAxis: {
         labels: {
        // format: '{value}%',
          style: {
           fontWeight: 'bold',
          }},
      min: 0,
      title: {
          text: ''
      }
  },
  credits: {
   enabled: false
  },
  tooltip: {
      headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
      pointFormat: '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
          '<td style="padding:0"><b>{point.y:,.0f} </b></td></tr>',
      footerFormat: '</table>',
      shared: true,
      useHTML: true
  },
  plotOptions: {
      line: {
          pointPadding: 0.2,
          borderWidth: 0,
          //stacking: 'normal',
           dataLabels: {
            format: '<b>{point.y}</b>',
              enabled: true,
           //  y:35,
               style: {
     // fontWeight: 'bold',
      color: 'black',
     
    }
          }
      }
  },
  series: [{
      name: 'Barriers to TB Health Services',
      data: [0,10,20,0, 20,40,60,80,100],
      color:'#4472c4',
     // showInLegend:false
     
  }, 
  {
      name: 'Barriers to TB Support Services',
      data: [0,15,0,0,10,20,30,40,50],
      color:'#02afca',
     // showInLegend:false
     
  }, 
  {
      name: 'Human Rights Violations',
      data: [0,0,50,0,15,30,45,60,75],
      color:'#a5a5a5',
     // showInLegend:false
     
  }, 
    {
      name: 'TB Stigma',
      data: [0,0,0,40,30,60,90,110,120],
      color:'#f2a900',
     // showInLegend:false
     
  },],
  
   exporting: {
         
      },
}

const chart4 = {
  chart: {
      type: 'column'
  },
  title: {
  style: {
           fontWeight: 'bold',
           color:'red'
          },
      text: ''
  },
  /*subtitle: {
      text: 'Data Source: Data source name',
       floating: false,
       useHTML: true,
    align: 'left',
    x: 10,
    verticalAlign: 'bottom',
    y: 15,
    style: {
      fontSize: '9px',
      color: '#014363',
      fontWeight: 'bold',
    }
  },*/
  xAxis: {
labels: {
          style: {
           fontWeight: 'bold',
          }},
      categories: [
         'Skin Rash','Red urine','No urine output','Headache','Nausea','Jaundice','Vomiting','Dizziness','Joint pains','Hearing loss','Numbness','Visual impairment','Renal failure','Other'
      ],
      crosshair: true
  },
  yAxis: {
         labels: {
         format: '{value}%',
          style: {
           fontWeight: 'bold',
          }},
      min: 0,
      title: {
          text: ''
      }
  },
  credits: {
   enabled: false
  },
  tooltip: {
      headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
      pointFormat: '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
          '<td style="padding:0"><b>{point.y:,.0f}% </b></td></tr>',
      footerFormat: '</table>',
      shared: true,
      useHTML: true
  },
  plotOptions: {
      column: {
          pointPadding: 0.2,
          borderWidth: 0,
          //stacking: 'normal',
           dataLabels: {
            format: '<b>{point.y}</b>%',
              enabled: true,
           //  y:35,
               style: {
     // fontWeight: 'bold',
      color: 'black',
     
    }
          }
      }
  },
  series: [{
      name: '',
      data: [13, 15, 3, 12, 8, 3, 5, 9, 14, 2, 4, 2, 1, 6],
      color:'#ff0066',
      showInLegend:false
      

  }, ],
  
   exporting: {
         
      },
}

const chart5 = {
  chart: {
      type: 'column'
  },
  title: {
  style: {
           fontWeight: 'bold',
           color:'red'
          },
      text: ''
  },
  /*subtitle: {
      text: 'Data Source: Data source name',
       floating: false,
       useHTML: true,
    align: 'left',
    x: 10,
    verticalAlign: 'bottom',
    y: 15,
    style: {
      fontSize: '9px',
      color: '#014363',
      fontWeight: 'bold',
    }
  },*/
  xAxis: {
labels: {
          style: {
           fontWeight: 'bold',
          }},
      categories: [
          '17-30',
          '31-45',
          '46-65',
           '66 or Older',
      ],
      crosshair: true
  },
  yAxis: {
         labels: {
         format: '{value}',
          style: {
           fontWeight: 'bold',
          }},
      min: 0,
      title: {
          text: ''
      }
  },
  credits: {
   enabled: false
  },
  tooltip: {
      headerFormat: '<span style="font-size:12px">{point.key}</span><table>',
      pointFormat: '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
          '<td style="padding:0"><b>{point.y:,.0f}% </b></td></tr>',
      footerFormat: '</table>',
      shared: true,
      useHTML: true
  },
  plotOptions: {
      column: {
          pointPadding: 0.2,
          borderWidth: 0,
          stacking: 'normal',
           dataLabels: {
            format: '{point.y}%',
              enabled: true,
             
               style: {
      //fontWeight: 'bold',
     textShadow: false,
      color: '#1F2227',
     
    }
          }
      }
  },
  series: [{
      name: '',
      data: [{y:61, color:'#ff0066'},{y:29, color:'#02afca'},{y:9, color:'#f2a900'},{y:1, color:'#4472C4'}],
      showInLegend:false
      

  }, ],
  
   exporting: {
        
      },
}

const chart6 = {
  chart: {
      plotBackgroundColor: null,
      plotBorderWidth: 0,
      plotShadow: false
  },
   title: {
  style: {
           fontWeight: 'bold',
           color:'red'
          },
      text: ''
  },
  credits: {
    enabled: false
  },
 /* subtitle: {
    text: 'Data Source: <a href="https://fdoh.maps.arcgis.com/apps/opsdashboard/index.html#/8d0de33f260d444c852a615dc7837c86">Florida Department of Health, Division of Disease Control and Health Protection</a>',
    floating: false,
    align: 'left',
    x: 10,
    verticalAlign: 'bottom',
    y: 2,
    style: {
      fontSize: '9px',
      color: '#014363',
      fontWeight: 'bold'
    }
  },*/
  
 tooltip: {
 useHTML: true,
 headerFormat: '<span style="font-size:12px">{point.key}</span><table>',
      pointFormat: ': <b>{point.y}</b>%',
      shared: true
  },
  accessibility: {
      point: {
          valueSuffix: '%'
      }
  },
 
  series: [{
      type: 'pie',
      name: '',
      //innerSize: '50%',
      data: [{
          name: 'Male',
          y: 64,
          color: '#f2a900'
          //sliced: true,
          //selected: true
      }, {
          name: 'Female',
          y: 36,
          color: '#02AFCA'
      }
     
      
      ]
  }],
  
  plotOptions: {
      pie: {
          allowPointSelect: true,
          cursor: 'pointer',
          dataLabels: {
          style: {
      fontSize: '15px',
     // color: 'white',
      fontWeight: 'bold'
    },
          distance: -50,
            /*x:50,
            y:50,*/
          format: '<b>{point.y}</b>%',
              enabled: true
          },
          showInLegend: true
      }
  },
  
  exporting: {
    
  },
}

const chart7 = {
  chart: {
      type: 'bar'
  },
  title: {
      text: ''
  },
  subtitle: {
      text: ''
  },
  credits:{
  enabled:false
  },
  exporting:{
    enabled:false
    },
  accessibility: {
      point: {
          valueDescriptionFormat: '{index}. Age {xDescription}, {value}%.'
      }
  },
  xAxis: [{
      categories: [
  '0-4', '5-14', '15-24', '25-34', '35-44', '45-54', '55-64', '>64'
],
      reversed: false,
      labels: {
          step: 1,
        
          // format: '{text}' 
    
      },
      accessibility: {
          description: 'Age (male)'
      }
  }, { // mirror axis on right side
      opposite: true,
      reversed: false,
      categories: [
  '0-4', '5-14', '15-24', '25-34', '35-44', '45-54', '55-64', '>64'
],
      linkedTo: 0,
      labels: {
          step: 1,
          //  format: '{text}' 
      },
      accessibility: {
          description: 'Age (female)'
      }
  }],
  yAxis: {
      title: {
          text: null
      },
      labels: {
          formatter: function () {
              return Math.abs(this.value) + '%';
          },
          enabled:false
      },
      accessibility: {
          description: 'Percentage population',
          rangeDescription: 'Range: 0 to 5%'
      }
  },

  plotOptions: {
      series: {
          stacking: 'normal'
      }
  },

  tooltip: {
      formatter: function () {
          return '<b>' + this.series.name + ', age ' + this.point.category + '</b><br/>' +
              'Population: ' + Highcharts.numberFormat(Math.abs(this.point.y), 1) + '%';
      }
  },

  series: [{
      name: 'Male',
      color:'#0070c0',
      data: [
          -4, -6, -6, -6, -3,
          -3, -2, -1
      ]
  }, {
      name: 'Female',
      color:'#fc0065',
      data: [
          3, 6, 6, 6, 3,
          3, 1, 1
      ]
  }]
}

const chart8 = {
  chart: {
      type: 'pie',
      height:110,
      width:110,
      colors:["#000","#ddd"],
      options3d: {
          enabled: false,
          alpha: 45
      }
  },
  title: {
    style: {
      fontSize: '14px' 
   },
      text: '75%',
       align: 'center',
      verticalAlign: 'middle',
      y: 14,
     
    
  },
  subtitle: {
      text: ''
  },
  credits:{
  enabled:false
  },
  exporting:{
    enabled:false
    },
   tooltip:{
  enabled:false
  },
  plotOptions: {
      pie: {
          innerSize: 40,
          depth: 15,
          dataLabels: {
              enabled: false
          },
      }
  },
  series: [{
      name: 'Medals',
      colors:["#36A98A","#eae8e8"],
      data: [
          ['Norway', 75],
          ['Germany', 25]
          

      ]
  }]
}

const chart9 = {
  chart: {
      type: 'pie',
      height:120,
      width:120,
      colors:["#000","#ddd"],
      options3d: {
          enabled: false,
          alpha: 45
      }
  },
  title: {
      text: '87%',
       align: 'center',
      verticalAlign: 'middle',
      y: 20
  },
  subtitle: {
      text: ''
  },
  credits:{
  enabled:false
  },
  exporting:{
    enabled:false
    },
   tooltip:{
  enabled:false
  },
  plotOptions: {
      pie: {
          innerSize: 55,
          depth: 45,
          dataLabels: {
              enabled: false
          },
      }
  },
  series: [{
      name: 'Medals',
      colors:["#bf9002","#bfbfbf"],
      data: [
          ['Norway', 87],
          ['Germany', 13]
          

      ]
  }]
}

const chart10 = {
  chart: {
      type: 'pie',
      height:120,
      width:120,
      colors:["#000","#ddd"],
      options3d: {
          enabled: false,
          alpha: 45
      }
  },
  title: {
      text: '77%',
       align: 'center',
      verticalAlign: 'middle',
      y: 20
  },
  subtitle: {
      text: ''
  },
  credits:{
  enabled:false
  },
  exporting:{
    enabled:false
    },
   tooltip:{
  enabled:false
  },
  plotOptions: {
      pie: {
          innerSize: 55,
          depth: 45,
          dataLabels: {
              enabled: false
          },
      }
  },
  series: [{
      name: 'Medals',
      colors:["#ed7d32","#bfbfbf"],
      data: [
          ['Norway', 77],
          ['Germany', 23]
          

      ]
  }]
}

const chart11 = {

  title: {
      text: ''
  },

  subtitle: {
      text: ''
  },

  yAxis: {
      title: {
          text: 'Number of People'
      }
  },

  xAxis: {
       categories: ['Apr', 'May', 'Jun',
          'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec','Jan', 'Feb', 'Mar' ],
  },

  legend: {
     
  },
  
  exporting: {
     enabled:false
  },
  credits: {
     enabled:false
  },

  plotOptions: {
      series: {
          label: {
              connectorAllowed: false
          },
         
          
      }
  },

  series: [{
      name: 'Stigma',
      color:"#4472c4",
      data: [25, 22, 20, 20, 19, 18,
          16, 15, 14, 12, 10,8]
  }, {
      name: 'Discrimination',
      color:"#ed7d32",
      data: [22, 24, 20, 18, 20, 16,
          16, 12, 11, 16, 14,8]
  }, {
      name: 'Drug stock out',
      color:"#a5a5a5",
      data: [18, 14, 12, 11, 11, 10,
          6, 6, 4, 4, 2,0]
  }, {
      name: 'Drug side effect',
      color:"#ffc100",
      data: [20, 24, 22, 17, 17, 16,
          16, 12, 12, 8, 6,4]
  }, {
      name: 'Contact screening',
      color:"#5b9bd5",
      data: [15, 14, 12, 11, 11, 11,
          6, 2, 2, 2, 2,2]
  },
  {
      name: 'Onboarded',
      color:"#71ad47",
      data: [12, 11, 11, 10, 10, 10,
          8, 8, 8, 4, 4,4]
  }],

  responsive: {
      rules: [{
          condition: {
              maxWidth: 500
          },
          chartOptions: {
              legend: {
                  layout: 'horizontal',
                  align: 'center',
                  verticalAlign: 'bottom'
              }
          }
      }]
  }

}

const chart12 = {

  title: {
      text: ''
  },

  subtitle: {
      text: ''
  },

  yAxis: {
      title: {
          text: ''
      }
  },

  xAxis: {
       categories: ['Jan', 'Feb', 'Mar','Apr', 'May', 'Jun',
          'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec' ],
  },

  legend: {
     
  },
  
  exporting: {
     enabled:false
  },
  credits: {
     enabled:false
  },

  plotOptions: {
    line: {
      dataLabels: {
          enabled: true
      },
      enableMouseTracking: false
  },
      series: {
          label: {
              connectorAllowed: false
          },
         
          
      }
  },

  series: [{
      name: 'Treatment counselling not provided',
      color:"#4472c4",
      data: [25, 22, 20, 20, 19, 18,
          16, 15, 14, 12, 10,8]
  }, {
      name: 'Stigma at family level',
      color:"#ed7d32",
      data: [22, 24, 20, 18, 20, 16,
          16, 12, 11, 16, 14,8]
  }, {
      name: 'Stigma at community level',
      color:"#a5a5a5",
      data: [18, 14, 12, 11, 11, 10,
          6, 6, 4, 4, 2,0]
  }],

  responsive: {
      rules: [{
          condition: {
              maxWidth: 500
          },
          chartOptions: {
              legend: {
                  layout: 'horizontal',
                  align: 'center',
                  verticalAlign: 'bottom'
              }
          }
      }]
  }

}

const renderTooltip = (props) => (
  <Tooltip id="button-tooltip" {...props}>
    Simple tooltip
  </Tooltip>
);

const DownloadOverviewPageSecondclone = () => {
  return (
    <div className="container-fluid p-0px progdashboardgreen">
      <div className="nationalpdfmaindiv">
        <div className="headerselectionmaindiv ">
          <div className="headerselectiondiv"></div>
          <div className="row mx-0px selectddholder">
            <div className="col-3">
              <p className="headerdropdowntitle">Country</p>
              <Dropdown>
                <Dropdown.Toggle variant="success" id="dropdown-basic">
                  <div className="mozflag"></div>Mozambique
                </Dropdown.Toggle>

                <Dropdown.Menu>
                  <Dropdown.Item href="#/action-1">
                    <div className="kenflag"></div>Kenya
                  </Dropdown.Item>
                  <Dropdown.Item href="#/action-2">
                    <div className="sudflag"></div>Sudan
                  </Dropdown.Item>
                </Dropdown.Menu>
              </Dropdown>
            </div>
            <div className="col-3">
              <p className="headerdropdowntitle">Province</p>
              <Dropdown>
                <Dropdown.Toggle variant="success" id="dropdown-basicsecond">
                  Please select province
                </Dropdown.Toggle>

                <Dropdown.Menu>
                  <Dropdown.Item href="#/action-1">Kenya</Dropdown.Item>
                  <Dropdown.Item href="#/action-2">Sudan</Dropdown.Item>
                </Dropdown.Menu>
              </Dropdown>
            </div>
            <div className="col-3">
              <p className="headerdropdowntitle">District</p>
              <Dropdown>
                <Dropdown.Toggle variant="success" id="dropdown-basicthree">
                  Please select district
                </Dropdown.Toggle>

                <Dropdown.Menu>
                  <Dropdown.Item href="#/action-1">Kenya</Dropdown.Item>
                  <Dropdown.Item href="#/action-2">Sudan</Dropdown.Item>
                </Dropdown.Menu>
              </Dropdown>
            </div>
            <div className="col-3">
              <p className="headerdropdowntitle">Time Period</p>
              <Form.Control type="date" placeholder="name@example.com" />
            </div>
          </div>
          <div className="row mx-0px selectborderdiv"></div>
          <div className="row mx-0px statboxholder">
            <div className="col-12">
              <p className="headerdropdowntitle">Cumulative</p>
            </div>
            <div className="col-3">
              <div className="statboxmaindiv">
                <div className="statboxtopsection">
                  <div className="row">
                    <div className="col-9">
                      <p className="headerdropdowntitle fw-500">
                        TOTAL PEOPLE ENGAGED
                      </p>
                    </div>
                    <div className="col-2 tooltipdivmain">
                      <OverlayTrigger
                        placement="right"
                        delay={{ show: 250, hide: 400 }}
                        overlay={renderTooltip}
                      >
                        <i className="fas fa-info-circle"></i>
                      </OverlayTrigger>
                    </div>
                  </div>
                  <div className="row">
                    <div className="col-12">
                      <p className="statboxnumbers">4479</p>
                      <div className="statbtmicon">
                        <i className="fas fa-users"></i>
                      </div>
                    </div>
                  </div>
                </div>
                <div className="statboxbottomsection">
                  <div className="row">
                    <div className="col-12">
                      <p className="statsmonth">Jan' 2023</p>
                    </div>
                  </div>
                  <div className="row">
                    <div className="col-5">
                      <p className="statboxnumbers">4479</p>
                    </div>
                    <div className="col-7 statpercentholdermain">
                      <p className="statpercentage">
                        <span className="bg-green">32%</span> from last month
                      </p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <div className="col-3">
              <div className="statboxmaindiv">
                <div className="statboxtopsection">
                  <div className="row">
                    <div className="col-9">
                      <p className="headerdropdowntitle fw-500">
                        TOTAL PEOPLE REGISTERED
                      </p>
                    </div>
                    <div className="col-2 tooltipdivmain">
                      <OverlayTrigger
                        placement="right"
                        delay={{ show: 250, hide: 400 }}
                        overlay={renderTooltip}
                      >
                        <i className="fas fa-info-circle"></i>
                      </OverlayTrigger>
                    </div>
                  </div>
                  <div className="row">
                    <div className="col-12">
                      <p className="statboxnumbers">4210</p>
                      <div className="statbtmicon fileicon">
                        <i className="fas fa-file-alt"></i>
                      </div>
                    </div>
                  </div>
                </div>
                <div className="statboxbottomsection">
                  <div className="row">
                    <div className="col-12">
                      <p className="statsmonth">Jan' 2023</p>
                    </div>
                  </div>
                  <div className="row">
                    <div className="col-5">
                      <p className="statboxnumbers">66</p>
                    </div>
                    <div className="col-7 statpercentholdermain">
                      <p className="statpercentage">
                        <span className="bg-green">29%</span> from last month
                      </p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <div className="col-3">
              <div className="statboxmaindiv">
                <div className="statboxtopsection">
                  <div className="row">
                    <div className="col-9">
                      <p className="headerdropdowntitle fw-500">
                        REPORTED CHALLENGES
                      </p>
                    </div>
                    <div className="col-2 tooltipdivmain">
                      <OverlayTrigger
                        placement="right"
                        delay={{ show: 250, hide: 400 }}
                        overlay={renderTooltip}
                      >
                        <i className="fas fa-info-circle"></i>
                      </OverlayTrigger>
                    </div>
                  </div>
                  <div className="row mt-5px">
                    <div className="col-5 pr-0px border-right-white">
                      <p className="statboxnumbers fs-13px">TOTAL PEOPLE</p>
                      <p className="statboxnumbers fs-13px">879</p>
                    </div>
                    <div className="col-7 pr-0px">
                      <p className="statboxnumbers fs-13px">TOTAL REPORTS</p>
                      <p className="statboxnumbers fs-13px">1248</p>
                      <div className="statbtmicon ticon">
                        <i className="fas fa-exclamation-triangle"></i>
                      </div>
                    </div>
                  </div>
                </div>
                <div className="statboxbottomsection">
                  <div className="row">
                    <div className="col-5 border-right-white">
                      <p className="statsmonth">Jan' 2023</p>
                      <p className="statboxnumbers">26</p>
                    </div>
                    <div className="col-7 statpercentholdermain">
                      <p className="statboxnumbers">26</p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <div className="col-3">
              <div className="statboxmaindiv">
                <div className="statboxtopsection">
                  <div className="row">
                    <div className="col-9">
                      <p className="headerdropdowntitle fw-500">
                        CHALLENGES RESOLVED
                      </p>
                    </div>
                    <div className="col-2 tooltipdivmain">
                      <OverlayTrigger
                        placement="right"
                        delay={{ show: 250, hide: 400 }}
                        overlay={renderTooltip}
                      >
                        <i className="fas fa-info-circle"></i>
                      </OverlayTrigger>
                    </div>
                  </div>
                  <div className="row">
                    <div className="col-12">
                      <p className="statboxnumbers">718 (58%)</p>
                      <div className="statbtmicon fileicon">
                        <i className="fas fa-flag-checkered"></i>
                      </div>
                    </div>
                  </div>
                </div>
                <div className="statboxbottomsection">
                  <div className="row">
                    <div className="col-12">
                      <p className="statsmonth">Jan' 2023</p>
                    </div>
                  </div>
                  <div className="row">
                    <div className="col-5">
                      <p className="statboxnumbers">00</p>
                    </div>
                    <div className="col-7 statpercentholdermain">
                      <p className="statpercentage">
                        <span className="bg-red">230%</span> from last month
                      </p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="mapdivholder">
          <div className="row">
            <div className="col-6">
              <Card className="text-left mapseccard">
                <Card.Header>
                  GEOGRAPHICAL DISTRIBUTION OF CHALLENGES
                  <div className="tooltipdivmain">
                    <OverlayTrigger
                      placement="right"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                </Card.Header>
                <Card.Body>
                  <div className="row">
                    <div className="col-8 pr-0px pl-6px mapswitchbtnholdermain">
                      <div className="mapswitchbtnholder">
                        <a href="#" className="active">
                          Administrative Map
                        </a>
                        <a href="#">Facility Map</a>
                        <a href="#">Heat Map</a>
                        <a href="#">Bubble Chart</a>
                      </div>
                    </div>
                    <div className="col-4 mapindchangeholder">
                      <Dropdown>
                        <Dropdown.Toggle variant="success" id="dropdown-map">
                          All Indicators
                        </Dropdown.Toggle>

                        <Dropdown.Menu>
                          <Dropdown.Item href="#/action-1">
                            TB Testing not available
                          </Dropdown.Item>
                          <Dropdown.Item href="#/action-2">
                            TB Treatment quality
                          </Dropdown.Item>
                          <Dropdown.Item href="#/action-2">
                            TB drug stock out
                          </Dropdown.Item>
                          <Dropdown.Item href="#/action-2">
                            Proximity of TB testing center
                          </Dropdown.Item>
                          <Dropdown.Item href="#/action-2">
                            Drug side effect
                          </Dropdown.Item>
                        </Dropdown.Menu>
                      </Dropdown>
                    </div>
                  </div>
                  <div className="row mt-11px">
                    <div className="col-12">
                      <div className="mapdivblank"></div>
                    </div>
                  </div>
                  <div className="row mt-11px">
                    <div className="col-3 pr-0px pl-6px border-right-grey">
                      <p className="statsmonth">Challenges Reported</p>
                    </div>
                    <div className="col-9 maplegendmain">
                      <a href="#">
                        <i className="fas fa-circle greenbgfirst"></i> 1-200
                      </a>
                      <a href="#">
                        <i className="fas fa-circle greenbgsecond"></i> 201-400
                      </a>
                      <a href="#">
                        <i className="fas fa-circle greenbgthird"></i> 401-600
                      </a>
                      <a href="#">
                        <i className="fas fa-circle greenbgfourth"></i> 601-800
                      </a>
                      <a href="#">
                        <i className="fas fa-circle greenbgfifth"></i> 800+
                      </a>
                    </div>
                  </div>
                </Card.Body>
              </Card>
            </div>
            <div className="col-6">
              <Card className="text-left mapseccard">
                <Card.Header>
                  TOP 3 CHALLENGES TREND OVER LAST YEAR
                  <div className="tooltipdivmain">
                    <OverlayTrigger
                      placement="right"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                </Card.Header>
                <Card.Body>
                  <div className="natchartholder">
                    <ChartComponent
                      options={chart12}
                      className=""
                      showBtns={false}
                      hideDropdown={true}
                    />
                  </div>
                </Card.Body>
              </Card>
            </div>
          </div>
        </div>
        <div className="mapdivholder">
          <div className="row">
            <div className="col-12">
              <Card className="text-left progressbarcardsdiv">
                <Card.Header>
                  TOP 3 CHALLENGES FACED BY EACH GENDERS
                  <div className="tooltipdivmain leftalign">
                    <OverlayTrigger
                      placement="right"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                  <div className="chaldropdiv">
                    <Dropdown>
                      <Dropdown.Toggle variant="success" id="dropdown-map">
                        See all
                      </Dropdown.Toggle>

                      <Dropdown.Menu>
                        <Dropdown.Item href="#/action-1">Top 3</Dropdown.Item>
                        <Dropdown.Item href="#/action-2">Top 5</Dropdown.Item>
                        <Dropdown.Item href="#/action-2">Top 10</Dropdown.Item>
                        <Dropdown.Item href="#/action-2">All</Dropdown.Item>
                      </Dropdown.Menu>
                    </Dropdown>
                  </div>
                </Card.Header>
                <Card.Body>
                  <div className="row">
                    <div className="col-3">
                      <div className="challengesinglediv male">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-8 vertcent">
                              <i className="fas fa-male chalgendericon"></i>
                              <p className="gendertitle">Male</p>
                            </div>
                            <div className="col-4 vertcent">
                              <p className="gendertitle">80%</p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row indprogressdiv">
                            <div className="col-8">
                              <p className="w-100 mb-0">
                                <ProgressBar>
                                  <ProgressBar
                                    variant="chartblue"
                                    now={35}
                                    key={1}
                                  />
                                  <ProgressBar
                                    variant="chartwhite"
                                    now={65}
                                    key={2}
                                  />
                                </ProgressBar>
                              </p>
                            </div>
                            <div className="col-4">
                              {" "}
                              <p className="gendertitle ml-0px">35%</p>
                            </div>
                            <div className="col-12">
                              <p className="progressbartitlegrey">
                                Stigma at Family Level
                              </p>
                            </div>
                          </div>

                          <div className="row indprogressdiv">
                            <div className="col-8">
                              <p className="w-100 mb-0">
                                <ProgressBar>
                                  <ProgressBar
                                    variant="chartblue"
                                    now={25}
                                    key={1}
                                  />
                                  <ProgressBar
                                    variant="chartwhite"
                                    now={75}
                                    key={2}
                                  />
                                </ProgressBar>
                              </p>
                            </div>
                            <div className="col-4">
                              {" "}
                              <p className="gendertitle ml-0px">25%</p>
                            </div>
                            <div className="col-12">
                              <p className="progressbartitlegrey">
                                Treatment counseling not provided
                              </p>
                            </div>
                          </div>

                          <div className="row indprogressdiv">
                            <div className="col-8">
                              <p className="w-100 mb-0">
                                <ProgressBar>
                                  <ProgressBar
                                    variant="chartblue"
                                    now={20}
                                    key={1}
                                  />
                                  <ProgressBar
                                    variant="chartwhite"
                                    now={80}
                                    key={2}
                                  />
                                </ProgressBar>
                              </p>
                            </div>
                            <div className="col-4">
                              {" "}
                              <p className="gendertitle ml-0px">20%</p>
                            </div>
                            <div className="col-12">
                              <p className="progressbartitlegrey">
                                Stigma at Community Level
                              </p>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div className="col-3">
                      <div className="challengesinglediv female">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-8 vertcent">
                              <i className="fas fa-female chalgendericon"></i>
                              <p className="gendertitle">Female</p>
                            </div>
                            <div className="col-4 vertcent">
                              <p className="gendertitle">75%</p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row indprogressdiv">
                            <div className="col-8">
                              <p className="w-100 mb-0">
                                <ProgressBar>
                                  <ProgressBar
                                    variant="chartblue"
                                    now={30}
                                    key={1}
                                  />
                                  <ProgressBar
                                    variant="chartwhite"
                                    now={70}
                                    key={2}
                                  />
                                </ProgressBar>
                              </p>
                            </div>
                            <div className="col-4">
                              {" "}
                              <p className="gendertitle ml-0px">30%</p>
                            </div>
                            <div className="col-12">
                              <p className="progressbartitlegrey">
                                Stigma at Family Level
                              </p>
                            </div>
                          </div>

                          <div className="row indprogressdiv">
                            <div className="col-8">
                              <p className="w-100 mb-0">
                                <ProgressBar>
                                  <ProgressBar
                                    variant="chartblue"
                                    now={25}
                                    key={1}
                                  />
                                  <ProgressBar
                                    variant="chartwhite"
                                    now={75}
                                    key={2}
                                  />
                                </ProgressBar>
                              </p>
                            </div>
                            <div className="col-4">
                              {" "}
                              <p className="gendertitle ml-0px">25%</p>
                            </div>
                            <div className="col-12">
                              <p className="progressbartitlegrey">
                                Treatment counseling not provided
                              </p>
                            </div>
                          </div>

                          <div className="row indprogressdiv">
                            <div className="col-8">
                              <p className="w-100 mb-0">
                                <ProgressBar>
                                  <ProgressBar
                                    variant="chartblue"
                                    now={20}
                                    key={1}
                                  />
                                  <ProgressBar
                                    variant="chartwhite"
                                    now={80}
                                    key={2}
                                  />
                                </ProgressBar>
                              </p>
                            </div>
                            <div className="col-4">
                              {" "}
                              <p className="gendertitle ml-0px">20%</p>
                            </div>
                            <div className="col-12">
                              <p className="progressbartitlegrey">
                                Stigma at Community Level
                              </p>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div className="col-3">
                      <div className="challengesinglediv male">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-8 vertcent">
                              {/* <i className="fas fa-male chalgendericon"></i> */}
                              <img
                                src={require("../../assets/images/icons/malefemalepic_prev_ui.png")}
                                alt="gallary"
                                className="h-50px"
                              />
                              <p className="gendertitle">TRANS MAN</p>
                            </div>
                            <div className="col-4 vertcent">
                              <p className="gendertitle">38%</p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row indprogressdiv">
                            <div className="col-8">
                              <p className="w-100 mb-0">
                                <ProgressBar>
                                  <ProgressBar
                                    variant="chartblue"
                                    now={15}
                                    key={1}
                                  />
                                  <ProgressBar
                                    variant="chartwhite"
                                    now={85}
                                    key={2}
                                  />
                                </ProgressBar>
                              </p>
                            </div>
                            <div className="col-4">
                              {" "}
                              <p className="gendertitle ml-0px">15%</p>
                            </div>
                            <div className="col-12">
                              <p className="progressbartitlegrey">
                                Stigma at Family Level
                              </p>
                            </div>
                          </div>

                          <div className="row indprogressdiv">
                            <div className="col-8">
                              <p className="w-100 mb-0">
                                <ProgressBar>
                                  <ProgressBar
                                    variant="chartblue"
                                    now={15}
                                    key={1}
                                  />
                                  <ProgressBar
                                    variant="chartwhite"
                                    now={85}
                                    key={2}
                                  />
                                </ProgressBar>
                              </p>
                            </div>
                            <div className="col-4">
                              {" "}
                              <p className="gendertitle ml-0px">15%</p>
                            </div>
                            <div className="col-12">
                              <p className="progressbartitlegrey">
                                Treatment counseling not provided
                              </p>
                            </div>
                          </div>

                          <div className="row indprogressdiv">
                            <div className="col-8">
                              <p className="w-100 mb-0">
                                <ProgressBar>
                                  <ProgressBar
                                    variant="chartblue"
                                    now={8}
                                    key={1}
                                  />
                                  <ProgressBar
                                    variant="chartwhite"
                                    now={92}
                                    key={2}
                                  />
                                </ProgressBar>
                              </p>
                            </div>
                            <div className="col-4">
                              {" "}
                              <p className="gendertitle ml-0px">8%</p>
                            </div>
                            <div className="col-12">
                              <p className="progressbartitlegrey">
                                Stigma at Community Level
                              </p>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div className="col-3">
                      <div className="challengesinglediv female">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-8 vertcent">
                              {/* <i className="fas fa-female chalgendericon"></i> */}
                              <img
                                src={require("../../assets/images/icons/malefemalepic_prev_ui.png")}
                                alt="gallary"
                                className="h-50px"
                              />
                              <p className="gendertitle">TRANS WOMAN</p>
                            </div>
                            <div className="col-4 vertcent">
                              <p className="gendertitle">22%</p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row indprogressdiv">
                            <div className="col-8">
                              <p className="w-100 mb-0">
                                <ProgressBar>
                                  <ProgressBar
                                    variant="chartblue"
                                    now={10}
                                    key={1}
                                  />
                                  <ProgressBar
                                    variant="chartwhite"
                                    now={90}
                                    key={2}
                                  />
                                </ProgressBar>
                              </p>
                            </div>
                            <div className="col-4">
                              {" "}
                              <p className="gendertitle ml-0px">10%</p>
                            </div>
                            <div className="col-12">
                              <p className="progressbartitlegrey">
                                Stigma at Family Level
                              </p>
                            </div>
                          </div>

                          <div className="row indprogressdiv">
                            <div className="col-8">
                              <p className="w-100 mb-0">
                                <ProgressBar>
                                  <ProgressBar
                                    variant="chartblue"
                                    now={6}
                                    key={1}
                                  />
                                  <ProgressBar
                                    variant="chartwhite"
                                    now={94}
                                    key={2}
                                  />
                                </ProgressBar>
                              </p>
                            </div>
                            <div className="col-4">
                              {" "}
                              <p className="gendertitle ml-0px">6%</p>
                            </div>
                            <div className="col-12">
                              <p className="progressbartitlegrey">
                                Treatment counseling not provided
                              </p>
                            </div>
                          </div>

                          <div className="row indprogressdiv">
                            <div className="col-8">
                              <p className="w-100 mb-0">
                                <ProgressBar>
                                  <ProgressBar
                                    variant="chartblue"
                                    now={6}
                                    key={1}
                                  />
                                  <ProgressBar
                                    variant="chartwhite"
                                    now={94}
                                    key={2}
                                  />
                                </ProgressBar>
                              </p>
                            </div>
                            <div className="col-4">
                              {" "}
                              <p className="gendertitle ml-0px">6%</p>
                            </div>
                            <div className="col-12">
                              <p className="progressbartitlegrey">
                                Stigma at Community Level
                              </p>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </Card.Body>
              </Card>
            </div>
          </div>
        </div>
        <div className="mapdivholder">
          <div className="row">
            <div className="col-12">
              <Card className="text-left progressbarcardsdiv">
                <Card.Header>
                  TOP 3 CHALLENGES FACED BY EACH AGE GROUP
                  <div className="tooltipdivmain leftalign">
                    <OverlayTrigger
                      placement="right"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                  <div className="chaldropdiv">
                    <Dropdown>
                      <Dropdown.Toggle variant="success" id="dropdown-map">
                        See all
                      </Dropdown.Toggle>

                      <Dropdown.Menu>
                        <Dropdown.Item href="#/action-1">Top 3</Dropdown.Item>
                        <Dropdown.Item href="#/action-2">Top 5</Dropdown.Item>
                        <Dropdown.Item href="#/action-2">Top 10</Dropdown.Item>
                        <Dropdown.Item href="#/action-2">All</Dropdown.Item>
                      </Dropdown.Menu>
                    </Dropdown>
                  </div>
                </Card.Header>
                <Card.Body>
                  <div className="row">
                    <div className="col-3">
                      <div className="challengesinglediv age">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-8 vertcent">
                              <i className="fas fa-birthday-cake chalgendericon"></i>
                              <p className="gendertitle">17-30</p>
                            </div>
                            <div className="col-4 vertcent">
                              <p className="gendertitle">37%</p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row indprogressdiv">
                            <div className="col-6 vertcent">
                              <p className="progressbartitlegrey mt-0px">
                                Stigma at Family Level
                              </p>
                            </div>
                            <div className="col-6">
                              <ChartComponent
                                options={chart8}
                                className=""
                                showBtns={false}
                                hideDropdown={true}
                              />
                            </div>
                          </div>
                          <div className="row indprogressdiv">
                            <div className="col-6 vertcent">
                              <p className="progressbartitlegrey mt-0px">
                                Treatment counseling not provided
                              </p>
                            </div>
                            <div className="col-6">
                              <ChartComponent
                                options={chart8}
                                className=""
                                showBtns={false}
                                hideDropdown={true}
                              />
                            </div>
                          </div>
                          <div className="row indprogressdiv">
                            <div className="col-6 vertcent">
                              <p className="progressbartitlegrey mt-0px">
                                Stigma at Community Level
                              </p>
                            </div>
                            <div className="col-6">
                              <ChartComponent
                                options={chart8}
                                className=""
                                showBtns={false}
                                hideDropdown={true}
                              />
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div className="col-3">
                      <div className="challengesinglediv age">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-8 vertcent">
                              <i className="fas fa-birthday-cake chalgendericon"></i>
                              <p className="gendertitle">31-45</p>
                            </div>
                            <div className="col-4 vertcent">
                              <p className="gendertitle">35%</p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row indprogressdiv">
                            <div className="col-6 vertcent">
                              <p className="progressbartitlegrey mt-0px">
                                Stigma at Family Level
                              </p>
                            </div>
                            <div className="col-6">
                              <ChartComponent
                                options={chart8}
                                className=""
                                showBtns={false}
                                hideDropdown={true}
                              />
                            </div>
                          </div>
                          <div className="row indprogressdiv">
                            <div className="col-6 vertcent">
                              <p className="progressbartitlegrey mt-0px">
                                Treatment counseling not provided
                              </p>
                            </div>
                            <div className="col-6">
                              <ChartComponent
                                options={chart8}
                                className=""
                                showBtns={false}
                                hideDropdown={true}
                              />
                            </div>
                          </div>
                          <div className="row indprogressdiv">
                            <div className="col-6 vertcent">
                              <p className="progressbartitlegrey mt-0px">
                                Stigma at Community Level
                              </p>
                            </div>
                            <div className="col-6">
                              <ChartComponent
                                options={chart8}
                                className=""
                                showBtns={false}
                                hideDropdown={true}
                              />
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div className="col-3">
                      <div className="challengesinglediv age">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-8 vertcent">
                              <i className="fas fa-birthday-cake chalgendericon"></i>
                              <p className="gendertitle">46-65</p>
                            </div>
                            <div className="col-4 vertcent">
                              <p className="gendertitle">20%</p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row indprogressdiv">
                            <div className="col-6 vertcent">
                              <p className="progressbartitlegrey mt-0px">
                                Stigma at Family Level
                              </p>
                            </div>
                            <div className="col-6">
                              <ChartComponent
                                options={chart8}
                                className=""
                                showBtns={false}
                                hideDropdown={true}
                              />
                            </div>
                          </div>
                          <div className="row indprogressdiv">
                            <div className="col-6 vertcent">
                              <p className="progressbartitlegrey mt-0px">
                                Treatment counseling not provided
                              </p>
                            </div>
                            <div className="col-6">
                              <ChartComponent
                                options={chart8}
                                className=""
                                showBtns={false}
                                hideDropdown={true}
                              />
                            </div>
                          </div>
                          <div className="row indprogressdiv">
                            <div className="col-6 vertcent">
                              <p className="progressbartitlegrey mt-0px">
                                Stigma at Community Level
                              </p>
                            </div>
                            <div className="col-6">
                              <ChartComponent
                                options={chart8}
                                className=""
                                showBtns={false}
                                hideDropdown={true}
                              />
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div className="col-3">
                      <div className="challengesinglediv age">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-8 vertcent">
                              <i className="fas fa-birthday-cake chalgendericon"></i>
                              <p className="gendertitle">66 or older</p>
                            </div>
                            <div className="col-4 vertcent">
                              <p className="gendertitle">28%</p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row indprogressdiv">
                            <div className="col-6 vertcent">
                              <p className="progressbartitlegrey mt-0px">
                                Stigma at Family Level
                              </p>
                            </div>
                            <div className="col-6">
                              <ChartComponent
                                options={chart8}
                                className=""
                                showBtns={false}
                                hideDropdown={true}
                              />
                            </div>
                          </div>
                          <div className="row indprogressdiv">
                            <div className="col-6 vertcent">
                              <p className="progressbartitlegrey mt-0px">
                                Treatment counseling not provided
                              </p>
                            </div>
                            <div className="col-6">
                              <ChartComponent
                                options={chart8}
                                className=""
                                showBtns={false}
                                hideDropdown={true}
                              />
                            </div>
                          </div>
                          <div className="row indprogressdiv">
                            <div className="col-6 vertcent">
                              <p className="progressbartitlegrey mt-0px">
                                Stigma at Community Level
                              </p>
                            </div>
                            <div className="col-6">
                              <ChartComponent
                                options={chart8}
                                className=""
                                showBtns={false}
                                hideDropdown={true}
                              />
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </Card.Body>
              </Card>
            </div>
          </div>
        </div>
        <div className="mapdivholder repochallengemaindiv">
          <div className="row">
            <div className="col-6">
              <Card className="text-left progressbarcardsdiv">
                <Card.Header>
                  TOP 5 DISTRICTS REPORTING CHALLENGES
                  <div className="tooltipdivmain leftalign">
                    <OverlayTrigger
                      placement="right"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                  <div className="chaldropdiv">
                    <Dropdown>
                      <Dropdown.Toggle variant="success" id="dropdown-map">
                        See all
                      </Dropdown.Toggle>

                      <Dropdown.Menu>
                        <Dropdown.Item href="#/action-1">Top 3</Dropdown.Item>
                        <Dropdown.Item href="#/action-2">Top 5</Dropdown.Item>
                        <Dropdown.Item href="#/action-2">Top 10</Dropdown.Item>
                        <Dropdown.Item href="#/action-2">
                          Go to Facility line list
                        </Dropdown.Item>
                      </Dropdown.Menu>
                    </Dropdown>
                  </div>
                </Card.Header>
                <Card.Body>
                  <div className="row">
                    <div className="col-12">
                      <div className="challengesinglediv age">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-12 vertcent">
                              <p className="gendertitle ml-0px">
                                Morrumbala - 25%
                              </p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row">
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Stigma at Family Level
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Drug stock out
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Denied TB testing
                                  </p>
                                </div>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>

                      <div className="challengesinglediv age">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-12 vertcent">
                              <p className="gendertitle ml-0px">Matola - 19%</p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row">
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Stigma at Family Level
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Drug stock out
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Denied TB testing
                                  </p>
                                </div>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>

                      <div className="challengesinglediv age">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-12 vertcent">
                              <p className="gendertitle ml-0px">
                                Milange - 17%
                              </p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row">
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Stigma at Family Level
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Drug stock out
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Denied TB testing
                                  </p>
                                </div>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>

                      <div className="challengesinglediv age">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-12 vertcent">
                              <p className="gendertitle ml-0px">
                                Namaacha - 16%
                              </p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row">
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Stigma at Family Level
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Drug stock out
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Denied TB testing
                                  </p>
                                </div>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>

                      <div className="challengesinglediv age">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-12 vertcent">
                              <p className="gendertitle ml-0px">Moamba - 11%</p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row">
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Stigma at Family Level
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Drug stock out
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Denied TB testing
                                  </p>
                                </div>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </Card.Body>
              </Card>
            </div>
            <div className="col-6">
              <Card className="text-left progressbarcardsdiv">
                <Card.Header>
                  TOP 5 FACILITIES REPORTING CHALLENGES
                  <div className="tooltipdivmain leftalign">
                    <OverlayTrigger
                      placement="right"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                  <div className="chaldropdiv">
                    <Dropdown>
                      <Dropdown.Toggle variant="success" id="dropdown-map">
                        See all
                      </Dropdown.Toggle>

                      <Dropdown.Menu>
                        <Dropdown.Item href="#/action-1">Top 3</Dropdown.Item>
                        <Dropdown.Item href="#/action-2">Top 5</Dropdown.Item>
                        <Dropdown.Item href="#/action-2">Top 10</Dropdown.Item>
                        <Dropdown.Item href="#/action-2">
                          Go to Facility line list
                        </Dropdown.Item>
                      </Dropdown.Menu>
                    </Dropdown>
                  </div>
                </Card.Header>
                <Card.Body>
                  <div className="row">
                    <div className="col-12">
                      <div className="challengesinglediv age">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-12 vertcent">
                              <p className="gendertitle ml-0px">
                                CS Matola-Gare - 23%
                              </p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row">
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Stigma at Family Level
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Drug stock out
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Denied TB testing
                                  </p>
                                </div>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>

                      <div className="challengesinglediv age">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-12 vertcent">
                              <p className="gendertitle ml-0px">
                                CS Boane - 21%
                              </p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row">
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Stigma at Family Level
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Drug stock out
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Denied TB testing
                                  </p>
                                </div>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>

                      <div className="challengesinglediv age">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-12 vertcent">
                              <p className="gendertitle ml-0px">
                                CS Matola-Rio - 19%
                              </p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row">
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Stigma at Family Level
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Drug stock out
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Denied TB testing
                                  </p>
                                </div>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>

                      <div className="challengesinglediv age">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-12 vertcent">
                              <p className="gendertitle ml-0px">
                                CS Matola - 15%
                              </p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row">
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Stigma at Family Level
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Drug stock out
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Denied TB testing
                                  </p>
                                </div>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>

                      <div className="challengesinglediv age">
                        <div className="headersection">
                          <div className="row">
                            <div className="col-12 vertcent">
                              <p className="gendertitle ml-0px">
                                CS Nobe - 15%
                              </p>
                            </div>
                          </div>
                        </div>
                        <div className="progressbarsection">
                          <div className="row">
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Stigma at Family Level
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Drug stock out
                                  </p>
                                </div>
                              </div>
                            </div>
                            <div className="col-4">
                              <div className="row indprogressdiv">
                                <div className="col-6">
                                  <ChartComponent
                                    options={chart8}
                                    className=""
                                    showBtns={false}
                                    hideDropdown={true}
                                  />
                                </div>
                                <div className="col-6 vertcent">
                                  <p className="progressbartitlegrey mt-0px">
                                    Denied TB testing
                                  </p>
                                </div>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </Card.Body>
              </Card>
            </div>
          </div>
        </div>
        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-2 headervertcenter">
            <p className="mb-0 text-center">
              <img
                src={require("../../assets/images/mozemb.png")}
                alt="gallary"
                className="w-100px"
              />
            </p>
            <p className="text-uppercase text-center mt-10px mb-10px">
              Mozambique
            </p>
          </div>
          <div className="col-7 headervertcenter">
            <p className="mb-0 text-center">
              <img
                src={require("../../assets/images/oibiglogo.png")}
                alt="gallary"
                className="w-300px"
              />
            </p>
            <p className="text-uppercase text-center mb-0 color-titlered fw-bold fs-18px">
              Mozambique
            </p>
            <p className="text-uppercase text-center mt-0px mb-0 font-italic">
              (National report)
            </p>
            <p className="text-center mt-0px mb-10px fw-bold color-titleorange">
              April 2022
            </p>
          </div>
          <div className="col-3 headervertcenter">
            <p className="mb-0 text-center">
              <img
                src={require("../../assets/images/adpp.png")}
                alt="gallary"
                className="w-150px"
              />
            </p>
            <p className="text-uppercase text-center mt-10px mb-10px fs-18px">
              ADPP
            </p>
          </div>
        </div>
        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-12 headervertcenter">
            <p className="redboxtext">Cumulative</p>
          </div>

          <div className="col-3 headervertcenter">
            <p className=" text-center statsnumberred">3293</p>
            <p className=" text-center  statstitlegrey">Onboarded</p>
          </div>
          <div className="col-3 headervertcenter">
            <p className=" text-center statsnumberred">3107</p>
            <p className=" text-center  statstitlegrey">Registered</p>
          </div>
          <div className="col-3 headervertcenter">
            <p className=" text-center statsnumberred">611</p>
            <p className=" text-center  statstitlegrey">Reported barriers</p>
          </div>
          <div className="col-3 headervertcenter">
            <p className=" text-center statsnumberred">
              <span className="leftspantext">52%</span>
              <span className="rightspantext">310</span>
            </p>
            <p className=" text-center  statstitlegrey">Problem resolved</p>
          </div>
        </div>
        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-12 headervertcenter">
            <p className="redboxtext">Apr 2022</p>
          </div>
          <div className="col-3 headervertcenter">
            <p className=" text-center statsnumberred">3293</p>
            <p className=" text-center  statstitlegrey">Onboarded</p>
          </div>
          <div className="col-3 headervertcenter">
            <p className=" text-center statsnumberred">3107</p>
            <p className=" text-center  statstitlegrey">Registered</p>
          </div>
          <div className="col-3 headervertcenter">
            <p className=" text-center statsnumberred">611</p>
            <p className=" text-center  statstitlegrey">Reported barriers</p>
          </div>
          <div className="col-3 headervertcenter">
            <p className=" text-center statsnumberred">
              <span className="leftspantext">52%</span>
              <span className="rightspantext">310</span>
            </p>
            <p className=" text-center  statstitlegrey">Problem resolved</p>
          </div>
        </div>
        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-12 headervertcenter">
            <div className="w-100">
              <p className=" text-center statsnumberred">
                TOP 3 CHALLENGES TRENDS OVER LAST YEAR
              </p>
              <div className="greydivbg">
                <div className="row mx-0px">
                  <div className="col-12">
                    <div className="natchartholder">
                      <ChartComponent
                        options={chart11}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-3 headervertcenter">
            <div className="reddiv">
              <p className="mb-0 text-center">
                <img
                  src={require("../../assets/images/icons/redbrain.png")}
                  alt="gallary"
                  className="w-80px"
                />
              </p>
              <p className="mb-0 text-center yellownumber">3122</p>
              <p className="mb-0 text-center color-white">
                New TB related contents published
              </p>
            </div>
          </div>

          <div className="col-3 headervertcenter">
            <div className="reddiv">
              <p className="mb-0 text-center">
                <img
                  src={require("../../assets/images/icons/redbulb.png")}
                  alt="gallary"
                  className="w-80px"
                />
              </p>
              <p className="mb-0 text-center yellownumber">3420</p>
              <p className="mb-0 text-center color-white">
                People were provided with information on TB
              </p>
            </div>
          </div>
          <div className="col-3 headervertcenter">
            <div className="reddiv">
              <p className="mb-0 text-center">
                <img
                  src={require("../../assets/images/icons/redpeople.png")}
                  alt="gallary"
                  className="w-80px"
                />
              </p>
              <p className="mb-0 text-center yellownumber">2300</p>
              <p className="mb-0 text-center color-white">
                People participated in important discussions on community forum
              </p>
            </div>
          </div>
          <div className="col-3 headervertcenter">
            <div className="reddiv">
              <p className="mb-0 text-center">
                <img
                  src={require("../../assets/images/icons/redmarker.png")}
                  alt="gallary"
                  className="w-80px"
                />
              </p>
              <p className="mb-0 text-center yellownumber">1200</p>
              <p className="mb-0 text-center color-white">
                Were helped with accessing their nearest health facilities
              </p>
            </div>
          </div>
        </div>
        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-12 headervertcenter">
            <div className="w-100">
              <p className=" text-center statsnumberred">
                TOP 3 CHALLENGES FACED BY EACH GENDERS
              </p>
              <div className="greydivbg vert_center p-20px">
                <div className="row mx-0px w-100">
                  <div className="col">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/malefemalepic.png")}
                        alt="gallary"
                        className="mw-30percent"
                      />
                    </p>
                    <p className="blackboldtext">Male</p>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">35%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartblue" now={35} key={1} />
                          <ProgressBar variant="chartgrey" now={65} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Discrimination</p>
                    </div>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">47%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartblue" now={47} key={1} />
                          <ProgressBar variant="chartgrey" now={53} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Stigma</p>
                    </div>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">62%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartblue" now={62} key={1} />
                          <ProgressBar variant="chartgrey" now={38} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Confidentiality</p>
                    </div>
                    <p className="numberdivholder">
                      <span className="spanblue">38%</span>
                    </p>
                  </div>
                  <div className="col">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/malefemalepic.png")}
                        alt="gallary"
                        className="mw-30percent"
                      />
                    </p>
                    <p className="blackboldtext">Female</p>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">35%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartblue" now={35} key={1} />
                          <ProgressBar variant="chartgrey" now={65} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Discrimination</p>
                    </div>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">47%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartblue" now={47} key={1} />
                          <ProgressBar variant="chartgrey" now={53} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Stigma</p>
                    </div>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">62%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartblue" now={62} key={1} />
                          <ProgressBar variant="chartgrey" now={38} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Confidentiality</p>
                    </div>
                    <p className="numberdivholder">
                      <span className="spanpink">42%</span>
                    </p>
                  </div>
                  <div className="col-2 headervertcenter">
                    {/* <p className="mb-0 text-center">
          <img
src={require("../../assets/images/icons/malefemalepic.png")}
alt="gallary"
className="mw-70percent"
/>
          </p> */}
                  </div>
                  <div className="col">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/malefemalepic.png")}
                        alt="gallary"
                        className="mw-30percent"
                      />
                    </p>
                    <p className="blackboldtext">Trans Man</p>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">45%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartblue" now={45} key={1} />
                          <ProgressBar variant="chartgrey" now={55} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Drug stock out</p>
                    </div>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">63%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartblue" now={63} key={1} />
                          <ProgressBar variant="chartgrey" now={37} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Stigma</p>
                    </div>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">32%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartblue" now={32} key={1} />
                          <ProgressBar variant="chartgrey" now={68} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Screening contacts</p>
                    </div>
                    <p className="numberdivholder mt-33px">
                      <div className="spanpink">
                        <span className="smallbluespan">12%</span>
                      </div>
                    </p>
                  </div>
                  <div className="col">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/malefemalepic.png")}
                        alt="gallary"
                        className="mw-30percent"
                      />
                    </p>
                    <p className="blackboldtext">Trans Woman</p>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">35%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartgrey" now={65} key={1} />
                          <ProgressBar variant="chartblue" now={35} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Discrimination</p>
                    </div>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">47%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartgrey" now={53} key={1} />
                          <ProgressBar variant="chartblue" now={47} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Stigma</p>
                    </div>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">62%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartgrey" now={38} key={1} />
                          <ProgressBar variant="chartblue" now={62} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Confidentiality</p>
                    </div>
                    <p className="numberdivholder mt-33px">
                      <div className="spanblue">
                        <span className="smallpinkspan">8%</span>
                      </div>
                    </p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-12 headervertcenter">
            <div className="w-100">
              <p className=" text-center statsnumberred">
                TOP 3 CHALLENGES FACED BY EACH AGE GROUPS
              </p>
              <div className="greydivbg vert_center p-20px flex-column">
                <div className="row mx-0px w-100 mb-30px">
                  <div className="col-4">
                    {" "}
                    <p className="redboxmedtext text-right mt-10px">
                      TOTAL CHALLENGES
                    </p>
                  </div>
                  <div className="col-8">
                    {" "}
                    <p className="redboxmedtext text-center mt-10px">
                      TOP 3 CHALLENGES UNDER EACH AGE CATEGORY
                    </p>
                  </div>
                </div>
                <div className="row mx-0px w-100 mb-30px">
                  <div className="col-4 leftchallengediv">
                    <div className="row">
                      <div className="col-3">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/walkingman.png")}
                            alt="gallary"
                            className=""
                          />
                        </p>
                      </div>
                      <div className="col-6 headervertcenter">
                        <p className="mb-0 text-center">66 AND ABOVE</p>
                      </div>
                      <div className="col-3 headervertcenter">
                        <p className="mb-0 text-center">
                          <span className="challengenumber">8%</span>
                        </p>
                      </div>
                    </div>
                  </div>
                  <div className="col-8">
                    <div className="progressvalue">
                      <div className="row mx-0px">
                        <div className="col">
                          <p className="mb-2 text-center legendcircleholder">
                            <div className="legendcircle bg-charttealdark"></div>
                            ADR management
                          </p>
                        </div>
                        <div className="col">
                          <p className="mb-2 text-center legendcircleholder">
                            <div className="legendcircle bg-charttealmed"></div>
                            Confidentiality
                          </p>
                        </div>
                        <div className="col">
                          <p className="mb-2 text-center legendcircleholder">
                            <div className="legendcircle bg-chartteallight"></div>
                            Discrimination
                          </p>
                        </div>
                      </div>
                    </div>
                    <div className="challengeprogressbarholder">
                      <ProgressBar>
                        <ProgressBar
                          variant="charttealdark"
                          now={35}
                          key={1}
                          label={`35%`}
                        />
                        <ProgressBar
                          variant="charttealmed"
                          now={35}
                          key={2}
                          label={`35%`}
                        />
                        <ProgressBar
                          variant="chartteallight"
                          now={30}
                          key={3}
                          label={`30%`}
                        />
                      </ProgressBar>
                    </div>
                  </div>
                </div>

                <div className="row mx-0px w-100 mb-30px">
                  <div className="col-4 leftchallengediv">
                    <div className="row">
                      <div className="col-3">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/standingman.png")}
                            alt="gallary"
                            className=""
                          />
                        </p>
                      </div>
                      <div className="col-6 headervertcenter">
                        <p className="mb-0 text-center">46-65</p>
                      </div>
                      <div className="col-3 headervertcenter">
                        <p className="mb-0 text-center">
                          <span className="challengenumber">8%</span>
                        </p>
                      </div>
                    </div>
                  </div>
                  <div className="col-8">
                    <div className="progressvalue">
                      <div className="row mx-0px">
                        <div className="col">
                          <p className="mb-2 text-center legendcircleholder">
                            <div className="legendcircle bg-charttealdark"></div>
                            ADR management
                          </p>
                        </div>
                        <div className="col">
                          <p className="mb-2 text-center legendcircleholder">
                            <div className="legendcircle bg-charttealmed"></div>
                            Confidentiality
                          </p>
                        </div>
                        <div className="col">
                          <p className="mb-2 text-center legendcircleholder">
                            <div className="legendcircle bg-chartteallight"></div>
                            Discrimination
                          </p>
                        </div>
                      </div>
                    </div>
                    <div className="challengeprogressbarholder">
                      <ProgressBar>
                        <ProgressBar
                          variant="charttealdark"
                          now={35}
                          key={1}
                          label={`35%`}
                        />
                        <ProgressBar
                          variant="charttealmed"
                          now={35}
                          key={2}
                          label={`35%`}
                        />
                        <ProgressBar
                          variant="chartteallight"
                          now={30}
                          key={3}
                          label={`30%`}
                        />
                      </ProgressBar>
                    </div>
                  </div>
                </div>
                <div className="row mx-0px w-100 mb-30px">
                  <div className="col-4 leftchallengediv">
                    <div className="row">
                      <div className="col-3">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/standingman.png")}
                            alt="gallary"
                            className=""
                          />
                        </p>
                      </div>
                      <div className="col-6 headervertcenter">
                        <p className="mb-0 text-center">31-45</p>
                      </div>
                      <div className="col-3 headervertcenter">
                        <p className="mb-0 text-center">
                          <span className="challengenumber">8%</span>
                        </p>
                      </div>
                    </div>
                  </div>
                  <div className="col-8">
                    <div className="progressvalue">
                      <div className="row mx-0px">
                        <div className="col">
                          <p className="mb-2 text-center legendcircleholder">
                            <div className="legendcircle bg-charttealdark"></div>
                            ADR management
                          </p>
                        </div>
                        <div className="col">
                          <p className="mb-2 text-center legendcircleholder">
                            <div className="legendcircle bg-charttealmed"></div>
                            Confidentiality
                          </p>
                        </div>
                        <div className="col">
                          <p className="mb-2 text-center legendcircleholder">
                            <div className="legendcircle bg-chartteallight"></div>
                            Discrimination
                          </p>
                        </div>
                      </div>
                    </div>
                    <div className="challengeprogressbarholder">
                      <ProgressBar>
                        <ProgressBar
                          variant="charttealdark"
                          now={35}
                          key={1}
                          label={`35%`}
                        />
                        <ProgressBar
                          variant="charttealmed"
                          now={35}
                          key={2}
                          label={`35%`}
                        />
                        <ProgressBar
                          variant="chartteallight"
                          now={30}
                          key={3}
                          label={`30%`}
                        />
                      </ProgressBar>
                    </div>
                  </div>
                </div>

                <div className="row mx-0px w-100 mb-30px">
                  <div className="col-4 leftchallengediv">
                    <div className="row">
                      <div className="col-3">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/standingman.png")}
                            alt="gallary"
                            className=""
                          />
                        </p>
                      </div>
                      <div className="col-6 headervertcenter">
                        <p className="mb-0 text-center">17-30</p>
                      </div>
                      <div className="col-3 headervertcenter">
                        <p className="mb-0 text-center">
                          <span className="challengenumber">8%</span>
                        </p>
                      </div>
                    </div>
                  </div>
                  <div className="col-8">
                    <div className="progressvalue">
                      <div className="row mx-0px">
                        <div className="col">
                          <p className="mb-2 text-center legendcircleholder">
                            <div className="legendcircle bg-charttealdark"></div>
                            ADR management
                          </p>
                        </div>
                        <div className="col">
                          <p className="mb-2 text-center legendcircleholder">
                            <div className="legendcircle bg-charttealmed"></div>
                            Confidentiality
                          </p>
                        </div>
                        <div className="col">
                          <p className="mb-2 text-center legendcircleholder">
                            <div className="legendcircle bg-chartteallight"></div>
                            Discrimination
                          </p>
                        </div>
                      </div>
                    </div>
                    <div className="challengeprogressbarholder">
                      <ProgressBar>
                        <ProgressBar
                          variant="charttealdark"
                          now={35}
                          key={1}
                          label={`35%`}
                        />
                        <ProgressBar
                          variant="charttealmed"
                          now={35}
                          key={2}
                          label={`35%`}
                        />
                        <ProgressBar
                          variant="chartteallight"
                          now={30}
                          key={3}
                          label={`30%`}
                        />
                      </ProgressBar>
                    </div>
                  </div>
                </div>
                <div className="row mx-0px w-100 mb-30px">
                  <div className="col-4 leftchallengediv">
                    <div className="row">
                      <div className="col-3">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/standingchild.png")}
                            alt="gallary"
                            className=""
                          />
                        </p>
                      </div>
                      <div className="col-6 headervertcenter">
                        <p className="mb-0 text-center">0-16</p>
                      </div>
                      <div className="col-3 headervertcenter">
                        <p className="mb-0 text-center">
                          <span className="challengenumber">8%</span>
                        </p>
                      </div>
                    </div>
                  </div>
                  <div className="col-8">
                    <div className="progressvalue">
                      <div className="row mx-0px">
                        <div className="col">
                          <p className="mb-2 text-center legendcircleholder">
                            <div className="legendcircle bg-charttealdark"></div>
                            ADR management
                          </p>
                        </div>
                        <div className="col">
                          <p className="mb-2 text-center legendcircleholder">
                            <div className="legendcircle bg-charttealmed"></div>
                            Confidentiality
                          </p>
                        </div>
                        <div className="col">
                          <p className="mb-2 text-center legendcircleholder">
                            <div className="legendcircle bg-chartteallight"></div>
                            Discrimination
                          </p>
                        </div>
                      </div>
                    </div>
                    <div className="challengeprogressbarholder">
                      <ProgressBar>
                        <ProgressBar
                          variant="charttealdark"
                          now={35}
                          key={1}
                          label={`35%`}
                        />
                        <ProgressBar
                          variant="charttealmed"
                          now={35}
                          key={2}
                          label={`35%`}
                        />
                        <ProgressBar
                          variant="chartteallight"
                          now={30}
                          key={3}
                          label={`30%`}
                        />
                      </ProgressBar>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-12 headervertcenter">
            <div className="w-100">
              <p className=" text-center statsnumberred">
                TOP 3 CHALLENGES FACED BY EACH TB RISK GROUPS/KP
              </p>
              <div className="greydivbg p-20px">
                <div className="row mx-0px w-100 mb-30px">
                  <div className="col-4">
                    {" "}
                    <p className="redboxmedtext text-right mt-10px">
                      TOTAL CHALLENGES
                    </p>
                  </div>
                  <div className="col-8">
                    {" "}
                    <p className="redboxmedtext text-center mt-10px">
                      TOP 3 CHALLENGES UNDER EACH AGE CATEGORY
                    </p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-2 headervertcenter">
                    <p className="mb-0 text-right">
                      <img
                        src={require("../../assets/images/icons/fever.svg")}
                        alt="gallary"
                        className="w-100px"
                      />
                    </p>
                    <p className="mb-0 w-100 text-center">HIV/TB</p>
                  </div>
                  <div className="col-1 headervertcenter">
                    <p className="mb-0 text-center">
                      <span className="challengenumber">8%</span>
                    </p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>

                <div className="row mx-0px">
                  <div className="col-2 headervertcenter">
                    <p className="mb-0 text-right">
                      <img
                        src={require("../../assets/images/icons/miner.svg")}
                        alt="gallary"
                        className="w-100px"
                      />
                    </p>
                    <p className="mb-0 w-100 text-center">MINER</p>
                  </div>
                  <div className="col-1 headervertcenter">
                    <p className="mb-0 text-center">
                      <span className="challengenumber">8%</span>
                    </p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart9}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart9}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart9}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>

                <div className="row mx-0px">
                  <div className="col-2 headervertcenter">
                    <p className="mb-0 text-right">
                      <img
                        src={require("../../assets/images/icons/migrant.svg")}
                        alt="gallary"
                        className="w-100px"
                      />
                    </p>
                    <p className="mb-0 w-100 text-center">MIGRANTS</p>
                  </div>
                  <div className="col-1 headervertcenter">
                    <p className="mb-0 text-center">
                      <span className="challengenumber">8%</span>
                    </p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart10}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart10}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center ">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart10}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px mb-30px">
                  <div className="col-2 headervertcenter">
                    <p className="mb-0 text-right">
                      <img
                        src={require("../../assets/images/icons/miner.svg")}
                        alt="gallary"
                        className="w-100px"
                      />
                    </p>
                    <p className="mb-0 w-100 text-center">SLUM DWELLERS</p>
                  </div>
                  <div className="col-1 headervertcenter">
                    <p className="mb-0 text-center">
                      <span className="challengenumber">8%</span>
                    </p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart9}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart9}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart9}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-6 headervertcenter">
            <div className="w-100">
              <p className=" text-center statsnumberred">
                TOP 3 CHALLENGES FACED BY EACH TB RISK GROUPS/KP
              </p>
              <div className="greydivbg vert_center p-20px flex-column">
                <div className="row mx-0px w-100 mb-3 mt-3">
                  <div className="col-4">
                    <div className="row">
                      <div className="col-12">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/fever.svg")}
                            alt="gallary"
                            className="w-100px"
                          />
                        </p>
                        <p className="mb-0 w-100 text-center">HIV/TB</p>
                      </div>
                    </div>
                  </div>
                  <div className="col-8 headervertcenter">
                    <div className="kpprogressbarholder">
                      <ProgressBar>
                        <ProgressBar
                          variant="chartblue"
                          now={30}
                          key={1}
                          label={`30%`}
                        />
                        <ProgressBar
                          variant="chartpink"
                          now={30}
                          key={2}
                          label={`30%`}
                        />
                        <ProgressBar
                          variant="chartyellow"
                          now={20}
                          key={3}
                          label={`20%`}
                        />
                        <ProgressBar
                          variant="chartlightgreen"
                          now={20}
                          key={4}
                          label={`20%`}
                        />
                      </ProgressBar>
                    </div>
                  </div>
                </div>

                <div className="row mx-0px w-100 mb-3">
                  <div className="col-4">
                    <div className="row">
                      <div className="col-12">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/miner.svg")}
                            alt="gallary"
                            className="w-100px"
                          />
                        </p>
                        <p className="mb-0 w-100 text-center">MINER</p>
                      </div>
                    </div>
                  </div>
                  <div className="col-8 headervertcenter">
                    <div className="kpprogressbarholder">
                      <ProgressBar>
                        <ProgressBar
                          variant="chartblue"
                          now={30}
                          key={1}
                          label={`30%`}
                        />
                        <ProgressBar
                          variant="chartpink"
                          now={30}
                          key={2}
                          label={`30%`}
                        />
                        <ProgressBar
                          variant="chartyellow"
                          now={20}
                          key={3}
                          label={`20%`}
                        />
                        <ProgressBar
                          variant="chartlightgreen"
                          now={20}
                          key={4}
                          label={`20%`}
                        />
                      </ProgressBar>
                    </div>
                  </div>
                </div>

                <div className="row mx-0px w-100 mb-3">
                  <div className="col-4">
                    <div className="row">
                      <div className="col-12">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/migrant.svg")}
                            alt="gallary"
                            className="w-100px"
                          />
                        </p>
                        <p className="mb-0 w-100 text-center">MIGRANTS</p>
                      </div>
                    </div>
                  </div>
                  <div className="col-8 headervertcenter">
                    <div className="kpprogressbarholder">
                      <ProgressBar>
                        <ProgressBar
                          variant="chartblue"
                          now={30}
                          key={1}
                          label={`30%`}
                        />
                        <ProgressBar
                          variant="chartpink"
                          now={30}
                          key={2}
                          label={`30%`}
                        />
                        <ProgressBar
                          variant="chartyellow"
                          now={20}
                          key={3}
                          label={`20%`}
                        />
                        <ProgressBar
                          variant="chartlightgreen"
                          now={20}
                          key={4}
                          label={`20%`}
                        />
                      </ProgressBar>
                    </div>
                  </div>
                </div>

                <div className="row mx-0px w-100 mb-3">
                  <div className="col-4">
                    <div className="row">
                      <div className="col-12">
                        <p className="mb-0 text-center">
                          <img
                            src={require("../../assets/images/icons/migrant.svg")}
                            alt="gallary"
                            className="w-100px"
                          />
                        </p>
                        <p className="mb-0 w-100 text-center">SLUM DWELLERS</p>
                      </div>
                    </div>
                  </div>
                  <div className="col-8 headervertcenter">
                    <div className="kpprogressbarholder">
                      <ProgressBar>
                        <ProgressBar
                          variant="chartblue"
                          now={30}
                          key={1}
                          label={`30%`}
                        />
                        <ProgressBar
                          variant="chartpink"
                          now={30}
                          key={2}
                          label={`30%`}
                        />
                        <ProgressBar
                          variant="chartyellow"
                          now={20}
                          key={3}
                          label={`20%`}
                        />
                        <ProgressBar
                          variant="chartlightgreen"
                          now={20}
                          key={4}
                          label={`20%`}
                        />
                      </ProgressBar>
                    </div>
                  </div>
                </div>
                <div className="row mx-0px w-100 mb-0 mt-4 mb-3">
                  <div className="col-3">
                    <div className="mb-2 legendbox bg-chartblue"></div>
                    <p className="mb-0 text-center fs-12px">MALE</p>
                  </div>
                  <div className="col-3">
                    <div className="mb-2 legendbox bg-chartpink"></div>
                    <p className="mb-0 text-center fs-12px">FEMALE</p>
                  </div>
                  <div className="col-3">
                    <div className="mb-2 legendbox bg-chartyellow"></div>
                    <p className="mb-0 text-center fs-12px">TRANS MAN</p>
                  </div>
                  <div className="col-3">
                    <div className="mb-2 legendbox bg-chartlightgreen"></div>
                    <p className="mb-0 text-center fs-12px">TRANS WOMAN</p>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div className="col-6 headervertcenter justify-space-between">
            <div className="w-100 mb-0px">
              <p className=" text-center statsnumberred">
                ELIGIBLE FOR TPT IDENTIFIED (CUMULATIVE)
              </p>
              <div className="greydivbg p-20px">
                <div className="row mx-0px">
                  <div className="col p-0">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/mancough.png")}
                        alt="gallary"
                        className="w-80px"
                      />
                    </p>
                    <p className="mb-0 text-center clmnumber redcolortext">
                      2472
                    </p>
                    <p className="mb-0 text-center">
                      Active TB patient engaged
                    </p>
                  </div>
                  <div className="col headervertcenter p-0">
                    <i className="fas fa-angle-right arrowrightbig"></i>
                  </div>
                  <div className="col p-0">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/family.png")}
                        alt="gallary"
                        className="w-80px"
                      />
                    </p>
                    <p className="mb-0 text-center clmnumber redcolortext">
                      9833
                    </p>
                    <p className="mb-0 text-center">Household contacts</p>
                  </div>
                  <div className="col headervertcenter p-0">
                    <i className="fas fa-angle-right arrowrightbig"></i>
                  </div>
                  <div className="col p-0">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/childbaloon.png")}
                        alt="gallary"
                        className="w-80px"
                      />
                    </p>
                    <p className="mb-0 text-center clmnumber redcolortext">
                      5213
                    </p>
                    <p className="mb-0 text-center">Child 0-5</p>
                  </div>
                  <div className="col headervertcenter p-0">
                    <i className="fas fa-angle-right arrowrightbig"></i>
                  </div>
                  <div className="col p-0">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/scope.png")}
                        alt="gallary"
                        className="w-80px"
                      />
                    </p>
                    <p className="mb-0 text-center clmnumber redcolortext">
                      4232
                    </p>
                    <p className="mb-0 text-center">Not screened</p>
                  </div>
                </div>
              </div>
            </div>

            <div className="w-100">
              <p className=" text-center statsnumberred">
                ELIGIBLE FOR TPT IDENTIFIED (APR 2022)
              </p>
              <div className="greydivbg p-20px">
                <div className="row mx-0px">
                  <div className="col p-0">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/mancough.png")}
                        alt="gallary"
                        className="w-80px"
                      />
                    </p>
                    <p className="mb-0 text-center clmnumber redcolortext">
                      2472
                    </p>
                    <p className="mb-0 text-center">
                      Active TB patient engaged
                    </p>
                  </div>
                  <div className="col headervertcenter p-0">
                    <i className="fas fa-angle-right arrowrightbig"></i>
                  </div>
                  <div className="col p-0">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/family.png")}
                        alt="gallary"
                        className="w-80px"
                      />
                    </p>
                    <p className="mb-0 text-center clmnumber redcolortext">
                      9833
                    </p>
                    <p className="mb-0 text-center">Household contacts</p>
                  </div>
                  <div className="col headervertcenter p-0">
                    <i className="fas fa-angle-right arrowrightbig"></i>
                  </div>
                  <div className="col p-0">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/childbaloon.png")}
                        alt="gallary"
                        className="w-80px"
                      />
                    </p>
                    <p className="mb-0 text-center clmnumber redcolortext">
                      5213
                    </p>
                    <p className="mb-0 text-center">Child 0-5</p>
                  </div>
                  <div className="col headervertcenter p-0">
                    <i className="fas fa-angle-right arrowrightbig"></i>
                  </div>
                  <div className="col p-0">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/scope.png")}
                        alt="gallary"
                        className="w-80px"
                      />
                    </p>
                    <p className="mb-0 text-center clmnumber redcolortext">
                      4232
                    </p>
                    <p className="mb-0 text-center">Not screened</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-12 headervertcenter">
            <div className="w-100">
              <p className=" text-center statsnumberred">
                GEOGRAPHICAL DISTRIBUTION OF CHALLENGES
              </p>
              <div className="greydivbg">
                <div className="mapholder"></div>
              </div>
            </div>
          </div>
        </div>
        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-6 headervertcenter">
            <div className="w-100 mb-0px">
              <p className=" text-center statsnumberred">
                TOP 5 DISTRICTS REPORTING CHALLENGES
              </p>
              <div className="greydivbg">
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="redtitle">DISTRICTS</p>
                  </div>
                  <div className="col-9 headervertcenter">
                    <p className="redtitle">TOP 3 CHALLENGES</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">15%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 1</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">13%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 2</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">12%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 3</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">11%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 4</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">9%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 5</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div className="col-6 headervertcenter">
            <div className="w-100 mb-0px">
              <p className=" text-center statsnumberred">
                TOP 5 FACILITIES REPORTING CHALLENGES
              </p>
              <div className="greydivbg">
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="redtitle">FACILITY</p>
                  </div>
                  <div className="col-9 headervertcenter">
                    <p className="redtitle">TOP 3 CHALLENGES</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">15%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">FACILITY 1</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">13%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">FACILITY 2</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">12%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">FACILITY 3</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">11%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">FACILITY 4</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">9%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">FACILITY 5</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-6">
            <div className="w-100 greenpathwaydiv">
              <p className=" text-center statsnumberred">
                SOCIAL BARRIERS AFFECTING SCREENING, TESTING , TREATMENT
              </p>
            </div>
          </div>

          <div className="col-6 headervertcenter py-120px">
            <div className="w-100 mb-30px mlminus100">
              <div className="row">
                <div className="col-4 redbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white pl-3">
                    Facility 14
                  </p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
              </div>
            </div>

            <div className="w-100 mb-30px mlminus100">
              <div className="row">
                <div className="col-4 redbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white pl-3">
                    Facility 14
                  </p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
              </div>
            </div>

            <div className="w-100 mb-30px mlminus100">
              <div className="row">
                <div className="col-4 redbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white pl-3">
                    Facility 14
                  </p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
              </div>
            </div>

            <div className="w-100 mb-30px mlminus100">
              <div className="row">
                <div className="col-4 redbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white pl-3">
                    Facility 14
                  </p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
              </div>
            </div>

            <div className="w-100 mb-30px mlminus100">
              <div className="row">
                <div className="col-4 redbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white pl-3">
                    Facility 14
                  </p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
              </div>
            </div>

            <div className="w-100 mb-30px mlminus100">
              <div className="row">
                <div className="col-4 redbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white pl-3">
                    Facility 14
                  </p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
              </div>
            </div>

            <div className="w-100 mb-30px mlminus100">
              <div className="row">
                <div className="col-4 redbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white pl-3">
                    Facility 14
                  </p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
              </div>
            </div>

            <div className="w-100 mb-30px mlminus100">
              <div className="row">
                <div className="col-4 redbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white pl-3">
                    Facility 14
                  </p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
              </div>
            </div>

            <div className="w-100 mb-30px mlminus100">
              <div className="row">
                <div className="col-4 redbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white pl-3">
                    Facility 14
                  </p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
                <div className="col-4 tealbgdivpathway headervertcenter">
                  <p className="mb-0 text-center color-white">Facility 14</p>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-3 headervertcenter">
            <p className=" text-center statsnumberred">3293</p>
            <p className=" text-center  statstitlegrey">Onboarded</p>
          </div>
          <div className="col-3 headervertcenter">
            <p className=" text-center statsnumberred">3107</p>
            <p className=" text-center  statstitlegrey">Registered</p>
          </div>
          <div className="col-3 headervertcenter">
            <p className=" text-center statsnumberred">611</p>
            <p className=" text-center  statstitlegrey">Reported barriers</p>
          </div>
          <div className="col-3 headervertcenter">
            <p className=" text-center statsnumberred">310</p>
            <p className=" text-center  statstitlegrey">Active people</p>
          </div>
        </div>
        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-12 headervertcenter">
            <p className=" text-center statsnumberred">
              AI ENABLED SUMMARY OF ONEIMPOACT CLM DASHBOARD
            </p>
            <p className=" text-left  statstitlegrey p-20px">
              Out of total <span className="fw-bold">611</span> people reported
              challenges, <span className="fw-bold">80%</span> of the challenges
              are reported from 3 districts{" "}
              <span className="fw-bold">(Maputo, Gaza and Manica)</span> out of
              which <span className="fw-bold">60%</span> of the challenges are
              associated with 1 facility{" "}
              <span className="fw-bold">(Facility 2123)</span>.{" "}
              <span className="fw-bold">
                (Stigma, Lack of TPT screening, and Drug stock-out)
              </span>{" "}
              accounts for more than <span className="fw-bold">72%</span> of the
              total challenges reported. These issues has increased by{" "}
              <span className="fw-bold">21%</span> since last month.{" "}
              <span className="fw-bold">60%</span> of the challenges are
              reported by <span className="fw-bold">PLHIV and Miners</span>.
              Female clients are most impacted by{" "}
              <span className="fw-bold">Stigma and confidentiality</span>,
              whereas Male clients have reported{" "}
              <span className="fw-bold">Stigma and drug-stock</span> has one of
              the main barriers to accessing TB services. 54% of the total cases
              reported by people with age group of{" "}
              <span className="fw-bold">25-34</span> followed by{" "}
              <span className="fw-bold">15-24</span>.
            </p>
          </div>
        </div>
        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-6 headervertcenter">
            <div className="w-100">
              <p className=" text-center statsnumberred">NATIONAL MAP</p>
              <div className="greydivbg">
                <div className="mapholder"></div>
              </div>
            </div>
          </div>

          <div className="col-6 headervertcenter">
            <div className="w-100">
              <p className=" text-center statsnumberred">
                AGEWISE DISAGGREGATION
              </p>
              <div className="greydivbg">
                <div className="row mx-0px">
                  <div className="col-9 headervertcenter">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/malefemale.png")}
                        alt="gallary"
                        className="mw-45percent"
                      />
                    </p>
                  </div>
                  {/* <div className="col-6 headervertcenter">
          <p className="mb-0 text-left">
        <img
src={require("../../assets/images/icons/halfwoman.svg")}
alt="gallary"
className="w-100px"
/>
        </p>
        </div> */}
                </div>
                <div className="row mx-0px">
                  <div className="col-9">
                    <div className="natchartholder">
                      <ChartComponent
                        options={chart7}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                  </div>
                  <div className="col-2 headervertcenter">
                    <p className="mb-0 text-left">
                      <img
                        src={require("../../assets/images/icons/walkingman.png")}
                        alt="gallary"
                        className="img-fluid"
                      />
                    </p>
                    <p className="mb-0 text-left">
                      <img
                        src={require("../../assets/images/icons/standingman.png")}
                        alt="gallary"
                        className="img-fluid"
                      />
                    </p>
                    <p className="mb-0 text-left">
                      <img
                        src={require("../../assets/images/icons/standingchild.png")}
                        alt="gallary"
                        className="img-fluid"
                      />
                    </p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-6 headervertcenter">
            <div className="w-100">
              <p className=" text-center statsnumberred">
                GENDERWISE DISAGGREGATION
              </p>
              <div className="greydivbg h-510px vert_center">
                <div className="row mx-0px">
                  <div className="col-4">
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">35%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartgrey" now={65} key={1} />
                          <ProgressBar variant="chartblue" now={35} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Discrimination</p>
                    </div>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">47%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartgrey" now={53} key={1} />
                          <ProgressBar variant="chartblue" now={47} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Stigma</p>
                    </div>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">62%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartgrey" now={38} key={1} />
                          <ProgressBar variant="chartblue" now={62} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Confidentiality</p>
                    </div>
                  </div>
                  <div className="col-4 headervertcenter">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/malefemalepic.png")}
                        alt="gallary"
                        className="mw-70percent"
                      />
                    </p>
                  </div>
                  <div className="col-4">
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">45%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartpink" now={45} key={1} />
                          <ProgressBar variant="chartgrey" now={55} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Drug stock out</p>
                    </div>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">63%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartpink" now={63} key={1} />
                          <ProgressBar variant="chartgrey" now={37} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Stigma</p>
                    </div>
                    <div className="progresspercentdivholder w-100">
                      <p className="progresspercent">32%</p>
                      <p className="w-100 mb-0">
                        <ProgressBar>
                          <ProgressBar variant="chartpink" now={32} key={1} />
                          <ProgressBar variant="chartgrey" now={68} key={2} />
                        </ProgressBar>
                      </p>
                      <p className="progresstitle">Screening contacts</p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div className="col-6 headervertcenter">
            <div className="w-100">
              <p className=" text-center statsnumberred">
                HIGH RISK GROUP DISAGGREGATION
              </p>
              <div className="greydivbg h-510px">
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 text-right">
                      <img
                        src={require("../../assets/images/icons/fever.svg")}
                        alt="gallary"
                        className="w-100px"
                      />
                    </p>
                    <p className="mb-0 w-100 text-center">HIV/TB</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>

                <div className="row mx-0px">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 text-right">
                      <img
                        src={require("../../assets/images/icons/miner.svg")}
                        alt="gallary"
                        className="w-100px"
                      />
                    </p>
                    <p className="mb-0 w-100 text-center">MINER</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart9}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart9}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart9}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>

                <div className="row mx-0px">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 text-right">
                      <img
                        src={require("../../assets/images/icons/migrant.svg")}
                        alt="gallary"
                        className="w-100px"
                      />
                    </p>
                    <p className="mb-0 w-100 text-center">MIGRANTS</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart10}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart10}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center ">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart10}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-12 headervertcenter">
            <div className="w-100">
              <p className=" text-center statsnumberred">
                TOP 5 CHALLENGES TRENDS OVER LAST YEAR
              </p>
              <div className="greydivbg">
                <div className="row mx-0px">
                  <div className="col-12">
                    <div className="natchartholder">
                      <ChartComponent
                        options={chart11}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-12 headervertcenter">
            <div className="w-100">
              <p className=" text-center statsnumberred">
                CLM FRAMEWORK INDICATORS
              </p>
              <div className="greydivbg">
                <div className="row mx-0px">
                  <div className="col-12">
                    <div className="natchartholder">
                      <ChartComponent
                        options={chart1}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-12 headervertcenter">
            <div className="w-100">
              <p className=" text-center statsnumberred">
                CLM INDICATOR FOR PREVENT TB CARE PATHWAY
              </p>
              <div className="greydivbg">
                <div className="row mx-0px">
                  <div className="col">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/people.png")}
                        alt="gallary"
                        className="w-80px"
                      />
                    </p>
                    <p className="mb-0 text-center clmnumber">3400</p>
                    <p className="mb-0 text-center">People onboarded</p>
                  </div>
                  <div className="col">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/mancough.png")}
                        alt="gallary"
                        className="w-80px"
                      />
                    </p>
                    <p className="mb-0 text-center clmnumber">2472</p>
                    <p className="mb-0 text-center">Active TB clients</p>
                  </div>
                  <div className="col">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/family.png")}
                        alt="gallary"
                        className="w-80px"
                      />
                    </p>
                    <p className="mb-0 text-center clmnumber">9833</p>
                    <p className="mb-0 text-center">Household contacts</p>
                  </div>
                  <div className="col">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/childbaloon.png")}
                        alt="gallary"
                        className="w-80px"
                      />
                    </p>
                    <p className="mb-0 text-center clmnumber">5213</p>
                    <p className="mb-0 text-center">Child 0-5</p>
                  </div>
                  <div className="col">
                    <p className="mb-0 text-center">
                      <img
                        src={require("../../assets/images/icons/scope.png")}
                        alt="gallary"
                        className="w-80px"
                      />
                    </p>
                    <p className="mb-0 text-center clmnumber">4232</p>
                    <p className="mb-0 text-center">Not screened</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-3 headervertcenter">
            <div className="reddiv">
              <p className="mb-0 text-center">
                <img
                  src={require("../../assets/images/icons/redbulb.png")}
                  alt="gallary"
                  className="w-80px"
                />
              </p>
              <p className="mb-0 text-center yellownumber">3420</p>
              <p className="mb-0 text-center color-white">
                People were provided with information on TB
              </p>
            </div>
          </div>
          <div className="col-3 headervertcenter">
            <div className="reddiv">
              <p className="mb-0 text-center">
                <img
                  src={require("../../assets/images/icons/redpeople.png")}
                  alt="gallary"
                  className="w-80px"
                />
              </p>
              <p className="mb-0 text-center yellownumber">2300</p>
              <p className="mb-0 text-center color-white">
                People participated in important discussions on community forum
              </p>
            </div>
          </div>
          <div className="col-3 headervertcenter">
            <div className="reddiv">
              <p className="mb-0 text-center">
                <img
                  src={require("../../assets/images/icons/redmarker.png")}
                  alt="gallary"
                  className="w-80px"
                />
              </p>
              <p className="mb-0 text-center yellownumber">1200</p>
              <p className="mb-0 text-center color-white">
                Were helped with accessing their nearest health facilities
              </p>
            </div>
          </div>
          <div className="col-3 headervertcenter">
            <div className="reddiv">
              <p className="mb-0 text-center">
                <img
                  src={require("../../assets/images/icons/redbrain.png")}
                  alt="gallary"
                  className="w-80px"
                />
              </p>
              <p className="mb-0 text-center yellownumber">3122</p>
              <p className="mb-0 text-center color-white">
                Were provided with 24*7 AI helpdesk support
              </p>
            </div>
          </div>
        </div>

        <div className="row bgwhiteopaque mx-0px px40py20 hide">
          <div className="col-6">
            <div className="w-100 greenpathwaydiv">
              <p className=" text-center statsnumberred">
                CLM ACROSS CONTINUUM OF CARE
              </p>
            </div>
          </div>

          <div className="col-6 headervertcenter">
            <div className="w-100 mb-20px">
              <p className=" text-center statsnumberred">
                TOP 5 DISTRICTS REPORTING CHALLENGES
              </p>
              <div className="greydivbg">
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="redtitle">DISTRICTS</p>
                  </div>
                  <div className="col-9 headervertcenter">
                    <p className="redtitle">TOP 3 CHALLENGES</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">15%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 1</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">13%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 2</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">12%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 3</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">11%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 4</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">9%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 5</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
              </div>
            </div>
            <div className="w-100 mb-20px">
              <p className=" text-center statsnumberred">
                TOP 5 FACILITIES REPORTING CHALLENGES
              </p>
              <div className="greydivbg">
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="redtitle">FACILITY</p>
                  </div>
                  <div className="col-9 headervertcenter">
                    <p className="redtitle">TOP 3 CHALLENGES</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">15%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">FACILITY 1</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">13%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">FACILITY 2</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">12%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">FACILITY 3</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">11%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">FACILITY 4</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
                <div className="row mx-0px ">
                  <div className="col-3 headervertcenter">
                    <p className="mb-0 redpercentdiv">9%</p>
                    <p className="mb-0 w-100 darkgreytitlediv">FACILITY 5</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Drug stock out</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Stigma</p>
                  </div>
                  <div className="col-3 ">
                    <div className="natchartholder circlechart">
                      <ChartComponent
                        options={chart8}
                        className=""
                        showBtns={false}
                        hideDropdown={true}
                      />
                    </div>
                    <p className="mb-0 w-100 text-center">Screening contacts</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="row mx-0px ">
          <div className="col-12 headervertcenter px-0px">
            <div className="w-100">
              <div className="redfooterdivbg">
                <div className="row mx-0px">
                  <div className="col-6 footerleftdiv">
                    <p className="mb-0 text-left color-white">
                      Lorem ipsum dolor sit amet, consectetur adipiscing elit,
                      sed do eiusmod tempor incididunt ut labore et dolore magna
                      aliqua. Ut enim ad minim veniam, quis nostrud exercitation
                      ullamco laboris nisi ut aliquip ex ea commodo consequat.
                    </p>
                  </div>
                  <div className="col-6 pl-40px">
                    <p className=" text-left color-white">
                      Need help or have any suggestions?
                    </p>
                    <div className="row contactsection">
                      <div className="col-9">
                        <div className="row">
                          <div className="col-6">
                            <Form.Control type="text" placeholder="Full Name" />
                          </div>
                          <div className="col-6">
                            <Form.Control type="email" placeholder="Email ID" />
                          </div>
                        </div>
                      </div>
                      <div className="col-3"></div>
                    </div>

                    <div className="row contactsection mt-11px">
                      <div className="col-9">
                        <div className="row">
                          <div className="col-12">
                            <Form.Control
                              type="text"
                              placeholder="Your concern or suggestions?"
                            />
                          </div>
                        </div>
                      </div>
                      <div className="col-3">
                        <Button variant="primary" type="submit">
                          Send
                        </Button>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default DownloadOverviewPageSecondclone;
