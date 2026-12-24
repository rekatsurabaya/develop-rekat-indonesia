export const columnConfig = (
  charttype,
  seriesdata,
  xaxis,
  charttitle,
  yaxis = "",
  height
) => {
  return {
    chart: {
      plotBackgroundColor: null,
      plotBorderWidth: null,
      plotShadow: false,
      type: charttype,
      height: height ? height + "%" : (9 / 16) * 100 + "%",
      marginBottom: 100,
    },
    
    title: {
      text: charttitle,
      widthAdjust: -50,
      float: true,
      verticalAlign: "top",
      style: {
        color: "#000000",
      },
    },
    xAxis: {
      categories: xaxis,
    },
    yAxis: {
      title: {
        text: yaxis,
      },
    },
    legend: {
      enabled:false,
  },
    colors: ["#000000"],
    tooltip: {
      enabled: true,
      headerFormat: "",
      pointFormat:
        '<span style="color:{point.color}">{point.name}</span>: <b>{point.count}</b> ({point.y:.2f}%)</b> of total: {point.total}<br/>',
      formatter: function (e) {
        if (charttype === "pie") {
          let total = 0;
          seriesdata[0].data.map((ele) => {
            total = total + ele[1];
          });
          return (
            this.point.name +
            " : <b>" +
            this.y +
            " (" +
            ((this.y / total) * 100).toFixed(0) +
            "%)</b>"
          );
        }
        return this.x + " : <b>" + this.y.toFixed(0) + "</b>";
      },
    },
    accessibility: {
      point: {
        valueSuffix: "%",
      },
    },
    credits: {
      enabled: false,
    },
    plotOptions: {
      pie: {
        allowPointSelect: false,
        cursor: "pointer",
        dataLabels: {
          enabled: false,
        },
      },
      column: {
        borderWidth: 0,
        dataLabels: {
          enabled: true,
          // format: "{point.count} ({point.percent:.1f}%)",
          formatter: function () {
            if (this.y !== 0 && this.y > 100) {
              return Math.round((this.y / this.y) * 100) + "%";
            } else if (this.y === 0) {
              return Math.round(this.y) + "%";
            } else {
              return Math.round(this.y) + "%";
            }
          },
        },
      },
    },
    series: seriesdata,
  };
};

export const stackConfig = (
  charttype,
  seriesdata,
  xaxis,
  charttitle,
  yaxis = ""
) => {
  return {
    chart: {
      plotBackgroundColor: null,
      plotBorderWidth: null,
      plotShadow: false,
      type: charttype,
      height: (9 / 12) * 100 + "%",
    },
    title: {
      text: charttitle,
      widthAdjust: -50,
      style: {
        color: "#000000",
      },
    },
    xAxis: {
      categories: xaxis,
    },
    yAxis: {
      title: {
        text: yaxis,
      },
    },
    tooltip: {
      enabled: true,
      pointFormat:
        '<span style="color:{series.color}">{series.name}</span>: <b>{point.y}</b> ({point.percentage:.0f}%)<br/>',
      shared: true,
    },
    accessibility: {
      point: {
        valueSuffix: "%",
      },
    },
    credits: {
      enabled: false,
    },
    plotOptions: {
      column: {
        borderWidth: 0,
        stacking: "percent",
      },
    },
    series: seriesdata,
  };
};

export const pieConf = (p_data, p_text, p_drilldown, p_height) => {
  return {
    chart: {
      plotBackgroundColor: null,
      plotBorderWidth: null,
      plotShadow: false,
      type: "pie",
      // height: p_height ? p_height + "%" : (9 / 12) * 100 + "%",
    },
    title: {
      text: "",
      widthAdjust: -50,
      style: {
        color: "#ededed",
      },
    },
    // tooltip: {
    //   pointFormat:
    //     '<span style="color:#080807">{point.name}</span>: {point.y}</b> of total: {point.total}<br/>',
    // },
    tooltip: {
      pointFormat: "{series.name}: <b>{point.y:.1f}%</b>",
    },
    accessibility: {},
    plotOptions: {
      pie: {
        // colors: ["#5f9ea0", "#66cdaa", "#a0d6b4", "#008080"],
        allowPointSelect: true,
        cursor: "pointer",
        dataLabels: {
          enabled: true,
          formatter: function () {
            return Math.round(this.y) + "%";
          },
        },
        showInLegend: false,
      },
    },
    credits: {
      enabled: false,
    },
    series: [{ name: "", data: p_data,  allowPointSelect:true,
    size: '50%',
    innerSize:'80%', }],
    drilldown: {
      series: p_drilldown ? p_drilldown : [],
    },
  };
};
// Create the chart

export const lineConfig = (seriesdata, xaxis, charttitle, yaxis = "", height) => {
  return {
    chart: {
      plotBackgroundColor: null,
      plotBorderWidth: null,
      plotShadow: false,
      type: "line",
      height: height ? height : (9 / 16) * 100 + "%",
    },
    title: {
      text: charttitle,
      widthAdjust: -50,
      style: {
        color: "#ffc107",
      },
    },
    xAxis: {
      categories: xaxis,
      visible: true,
      gridLineWidth: 0,
    },
    yAxis: {
      gridLineWidth: 0,
      title: {
        text: yaxis,
      },
    },
    legend: {
      enabled: true,
    },
    colors: [
      "#326D72",
      "#90ed7d",
      "#f7a35c",
      "#8085e9",
      "#f15c80",
      "#e4d354",
      "#2b908f",
      "#f45b5b",
      "#91e8e1",
    ],
    tooltip: {
      enabled: true,
      headerFormat: "",
      pointFormat:
        '<span style="color:{point.color}">{point.name}</span>: <b>{point.count}</b> ({point.y:.2f}%)</b> of total: {point.total}<br/>',
      formatter: function (e) {
        return this.x + " : <b>" + this.y.toFixed(0) + "</b>";
      },
    },
    accessibility: {
      point: {
        valueSuffix: "%",
      },
    },
    credits: {
      enabled: false,
    },
    plotOptions: {
      pie: {
        innerSize:100,
        borderWidth: 0,
        allowPointSelect: false,
        cursor: "pointer",
        dataLabels: {
          enabled: false,
        },

      },
      column: {
        borderWidth: 0,
        dataLabels: {
          enabled: true,
          // format: "{point.count} ({point.percent:.1f}%)"
          formatter: function () {
            return Math.round(this.y) + "%";
          },
        },
      },
      series: {
        borderWidth: 0,
    
          allowPointSelect:true,
          size: '20%',
          innerSize:'50%',
   
        dataLabels: {
          enabled: false,
          format: "{point.y}",
        },
      },

    },
    series: seriesdata,
    exporting:{
      enabled: false,
    }
  };
};

export const drilldownConfig = (p_title, p_series, p_drill, height,chart_type="column") => {
  return {
    chart: {
      type: chart_type,
      plotBackgroundColor: null,
      plotBorderWidth: null,
      plotShadow: false,
      height: height ? height + "%" : (9 / 16) * 100 + "%",
      
    },

    title: {
      text: p_title,
      widthAdjust: -50,
      style: {
        color: "#ffc107",
      },
    },
    accessibility: {
      announceNewData: {
        enabled: true,
      },
    },
    xAxis: {
      type: "category",
    },
    yAxis: {
      title: {
        text: "",
      },
    },
    legend: {
      enabled: false,
    },
    lang: {
      drillUpText: "◁ Back",
    },
    plotOptions: {
      series: {
        borderWidth: 0,
        dataLabels: {
          enabled: false,
          format: "{point.y}",
        },
      },
      column: {
        borderWidth: 0,
        dataLabels: {
          enabled: true,
          color:'red',
          format: "{point.y} %",
          
          style: {
            textShadow: false,
            textOutline:0,
          borderWidth: 0,
          
        }
        },
      },
    },
    credits: {
      enabled: false,
    },
    colors: [
      "#326D72",
      "#90ed7d",
      "#f7a35c",
      "#8085e9",
      "#f15c80",
      "#e4d354",
      "#2b908f",
      "#f45b5b",
      "#91e8e1",
    ],
    tooltip: {
      enabled: true,
      headerFormat: "",
      pointFormat:
        '<span style="color:{point.color}">{point.name}</span>: <b>{point.y}</b><b>%</b><br/>',
    },
    series: p_series,
    exporting: {
      enabled: false
    },
    drilldown: {
      // drillUpButton: {
      //   position: {
      //     verticalAlign: "bottom",
      //     width: 390,
      //     height: 230,
      //   }
      // },
      series: p_drill,
      
    
    },
  };
};

export const bubbleConfig = (charttype, seriesdata, charttitle, height) => {
  return {
    chart: {
      plotBackgroundColor: null,
      plotBorderWidth: null,
      plotShadow: false,
      type: charttype,
      height: height ? height + "%" : (9 / 16) * 100 + "%",
    },
    title: {
      text: charttitle,
      widthAdjust: -50,
      style: {
        color: "#ffc107",
      },
    },
    legend: {
      enabled: false,
    },
    tooltip: {
      useHTML: true,
      headerFormat: " ",
      pointFormat: "<b>{point.name}:</b> {point.value}",
    },
    accessibility: {
      point: {
        valueSuffix: "%",
      },
    },
    credits: {
      enabled: false,
    },
    plotOptions: {
      packedbubble: {
        minSize: "50%",
        maxSize: "450%",
        zMin: 0,
        zMax: 1000,
        layoutAlgorithm: {
          splitSeries: false,
          gravitationalConstant: 0.02,
        },
        dataLabels: {
          enabled: true,
          format: "{point.name}",
          filter: {
            property: "y",
            operator: ">",
            value: 0,
          },
          style: {
            color: "#fff",
            textOutline: "none",
            fontWeight: "normal",
            fontSize: "13px",
            width: "58px",
            textOverflow: "ellipsis",
          },
        },
      },
    },
    series: seriesdata,
  };
};

const getPointCategoryName = (point, dimension) => {
  var series = point.series,
    isY = dimension === "y",
    axis = series[isY ? "yAxis" : "xAxis"];
  return axis.categories[point[isY ? "y" : "x"]];
};

export const heatConfig = (
  charttype,
  seriesdata,
  xaxis,
  ycategories,
  charttitle,
  height
) => {
  return {
    chart: {
      type: charttype,
      height: height ? height + "%" : (9 / 16) * 100 + "%",
    },
    title: {
      text: charttitle,
      widthAdjust: -50,
      style: {
        color: "#ededed",
      },
    },
    xAxis: {
      categories: ycategories,
    },
    yAxis: {
      categories: xaxis,
      title: null,
      reversed: true,
    },
    legend: {
      enabled: true,
    },
    exporting:{
      enabled: false,
    },
    colorAxis: {
      min: 0,
      minColor: "#2f98e0",
      maxColor: "#1C5D8A",
    },
    tooltip: {
      formatter: function () {
        return (
          "<b>" +
          getPointCategoryName(this.point, "x") +
          "</b> <br><b>App - " +
          this.point.secondY.app +
          "</b> <br><b>Whatsapp - " +
          this.point.secondY.whatsapp +
          "</b> <br><b>Telegram - " +
          this.point.secondY.telegram +
          "</b> <br><b>Facebook - " +
          this.point.secondY.facebook +
          "</b> <br><b>Bot - " +
          this.point.secondY.bot +
          "</b> <br><b>" +
          getPointCategoryName(this.point, "y") +
          "</b>"
        );
      },
    },
    accessibility: {
      point: {
        descriptionFormatter: function (point) {
          var ix = point.index + 1,
            xName = getPointCategoryName(point, "x"),
            yName = getPointCategoryName(point, "y"),
            val = point.value;
          return ix + ". " + xName + " sales " + yName + ", " + val + ".";
        },
      },
    },
    credits: {
      enabled: false,
    },

    series: seriesdata,
    responsive: {
      rules: [
        {
          condition: {
            maxWidth: 1000,
          },
          chartOptions: {
            yAxis: {
              labels: {
                formatter: function () {
                  return this.value;
                },
              },
            },
          },
        },
      ],
    },
  };
};

export const columnConfigPer = (
  charttype,
  seriesdata,
  xaxis,
  charttitle,
  yaxis = "",
  height
) => {
  return {
    chart: {
      plotBackgroundColor: null,
      plotBorderWidth: null,
      plotShadow: false,
      type: charttype,
      height: height ? height + "%" : (9 / 16) * 100 + "%",
    },
    title: {
      text: charttitle,
      widthAdjust: -50,
      style: {
        color: "#000000",
      },
    },
    xAxis: {
      categories: xaxis,
    },
    yAxis: {
      title: {
        text: yaxis,
      },
    },
    legend: {
      enabled: false,
    },
    tooltip: {
      enabled: true,
      headerFormat: "",
      pointFormat:
        '<span style="color:{point.color}">{point.name}</span>: <b>{point.count}</b> ({point.y:.2f}%)</b> of total: {point.total}<br/>',
      formatter: function (e) {
        if (charttype === "pie") {
          let total = 0;
          seriesdata[0].data.map((ele) => {
            total = total + ele[1];
          });
          return (
            this.point.name +
            " : <b>" +
            this.y +
            " (" +
            ((this.y / total) * 100).toFixed(0) +
            "%)</b>"
          );
        }
        return this.x + " : <b>" + this.y.toFixed(0) + "</b>";
      },
    },
    accessibility: {
      point: {
        valueSuffix: "%",
      },
    },
    credits: {
      enabled: false,
    },
    plotOptions: {
      pie: {
        allowPointSelect: false,
        cursor: "pointer",
        dataLabels: {
          enabled: false,
        },
      },
      column: {
        borderWidth: 0,
        dataLabels: {
          enabled: true,
          formatter: function () {
            return Math.round(this.y) + "%";
          },
          //format: "{point.percent:.1f}%",
        },
      },
    },
    series: seriesdata,
    colors: ["#000000"],
  };
};

