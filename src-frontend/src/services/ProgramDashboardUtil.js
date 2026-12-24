

export const toggleLegend = (legendEnable,hCHart) => {
    legendEnable = !legendEnable;
    hCHart.current.chart.update({
      legend: {
        enabled: legendEnable
     }
    });

  }
  
  export const toggleChartValues = (p_isPercent,hCHart,legendEnable) => {
    let aData = hCHart.current.chart.series[0].options.data;
    if (p_isPercent) {
      aData = aData.map((e) => {
        return { ...e, y: (e.percent ? e.percent : e[1]) * 1 };
      });
      hCHart.current.chart.update({
        plotOptions: {
          column: {
            dataLabels: {
              format: "{point.y:.1f}%",
            },
          },
        },
        tooltip: {
          formatter: function () {
            return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><b>%</b><br/>`;
            },
            shared: true
        },
        legend: {
          enabled: legendEnable
       }
      });
      hCHart.current.chart.series[0].setData(aData);
    } else {
      aData = aData.map((e) => {
        return { ...e, y: (e.count ? e.count : e[1])  * 1 };
      });
      hCHart.current.chart.update({
        plotOptions: {
          column: {
            dataLabels: {
              format: "{point.y}",
            },
          },
        },
        tooltip: {
          formatter: function () {
            return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><br/>`;
            },
            shared: true
        },
        legend: {
          enabled: legendEnable
       }
      });
      hCHart.current.chart.series[0].setData(aData);
    }
  };

  
  export const toggleStackedChartValues = (p_isPercent,hCHart,legendEnable) => {
    if (p_isPercent) {
      hCHart.current.chart.update({
        plotOptions: {
          column: {
            stacking: "percent",
          },
        },
        legend: {
          enabled: legendEnable
       }
      });
    } else {
      hCHart.current.chart.update({
        plotOptions: {
          column: {
            stacking: "normal",
          },
        },
        legend: {
          enabled: legendEnable
       }
      });
    }
  };

