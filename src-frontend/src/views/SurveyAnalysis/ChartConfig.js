const getChartData = (data) => {
  console.log("data>>>", data);
  let finalDisObj = {};
  let count = [];
  let percent = [];
  let label = Object.keys(data);
  let totalCount = Object.values(data).reduce((t, value) => t + value, 0);

  Object.keys(data).forEach((item, index) => {
    let number = data[item];
    let calculatePercent = Math.round((data[item] / totalCount) * 100);
    percent = [...percent, isNaN(calculatePercent) ? 0 : calculatePercent];
    count = [...count, number];
  });

  finalDisObj = {
    number: count,
    percent,
    label,
  };
  return finalDisObj;
};

const getPieChartData = (data) => {
  let finalObject = {};
  let pieChartSeries = [];
  let colorArr = ["#f2aa84", "#96dcf8", "#008080"];
  let totalCount = Object.values(data).reduce((t, value) => t + value, 0);
  Object.keys(data).forEach((item, index) => {
    let count = Math.round((data[item] / totalCount) * 100);
    pieChartSeries = [
      ...pieChartSeries,
      {
        name: item,
        y: isNaN(count) ? 0 : count,
        color: colorArr[index],
      },
    ];
  });
  finalObject["seriesData"] = pieChartSeries;
  finalObject["categories"] = Object.keys(data);

  return finalObject;
};

export const colConfig = (data, title, type, height, number = "number") => {
  let chartDetails = getChartData(data);
  return {
    chart: {
      type: type,
      height: height,
    },
    title: {
      text: title,
      align: "center",
      style: {
        color: "#008080",
      },
    },
    /*  subtitle: {
          text: 'Source: <a ' +
              'href="https://en.wikipedia.org/wiki/List_of_continents_and_continental_subregions_by_population"' +
              'target="_blank">Wikipedia.org</a>',
          align: 'left'
      }, */
    xAxis: {
      categories:
        Object.keys(chartDetails).length > 0 ? chartDetails.label : [],
      title: {
        text: null,
      },
      gridLineWidth: 1,
      lineWidth: 0,
    },
    yAxis: {
      min: 0,
      title: {
        text: "",
        align: "high",
      },

      gridLineWidth: 0,
    },
    plotOptions: {
      bar: {
        /*   borderRadius: '50%', */
        dataLabels: {
          enabled: true,
          format: `${
            number == "percent"
              ? "{point.y:.0f}{point.percent:.0f}%"
              : "{point.y:.0f}{point.percent:.0f}"
          }`,
        },
        /*  groupPadding: 0.1 */
      },
      column: {
        /*   borderRadius: '50%', */
        dataLabels: {
          enabled: true,
          format: `${
            number == "percent"
              ? "{point.y:.0f}{point.percent:.0f}%"
              : "{point.y:.0f}{point.percent:.0f}"
          }`,
        },
        /*  groupPadding: 0.1 */
      },
    },
    legend: {
      enabled: false,
    },
    credits: {
      enabled: false,
    },
    tooltip: {
      pointFormat: `${
        number == "percent"
          ? "<span>{point.y:.f} <br>{point.percent:.0f}% </span>"
          : "<span>{point.y:.f} <br>{point.percent:.0f}</span>"
      }`,
    },
    series: [
      {
        // name: "Year 1990",
        data: number == "percent" ? chartDetails.percent : chartDetails.number,
        color: "#008080",
      },
    ],
    exporting: {
      buttons: {
        contextButton: {
          enabled: false,
          align: "right",
          // x: 50
          x: 0,
          y: -10,
          verticalAlign: "top",
        },
      },
    },
  };
};

export const colConfigTwo = (data, title, type, height, number = "number") => {
  let chartDetails = getChartData(data);
  return {
    chart: {
      type: "column",
      marginTop: 50,
    },
    title: {
      text: "",
    },
    xAxis: {
      type: "category",
    },
    yAxis: {
      min: 0,
      title: {
        text: "",
      },
      labels: {
        format: number == "percent" ? "{value}%" : "{value}",
      },
    },
    credits: {
      enabled: false,
    },

    tooltip: {
      enabled: true,
      headerFormat: "",
      pointFormat:
        number == "percent"
          ? '<span style="color:{point.color}">{point.name}</span>: <b>{point.y}</b><b>%</b><br/>'
          : number == "number"
          ? '<span style="color:{point.color}">{point.name}</span>: <b>{point.y}</b><b></b><br/>'
          : "",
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
          enabled: true,
          format: number == "percent" ? "{y}%" : "{y}",
        },
      },
    },
    series: [
      {
        name: "Home",
        colorByPoint: true,
        data: chartDetails.number,
        colors: [
          "#4472c4",
          "#ed7d32",
          "#35a98a",
          "#ffc100",
          "#5b9bd5",
          "#71ad47",
        ],
      },
    ],

    exporting: {
      enabled: false,
    },
  };
};

export const thematicPieConfig = (data, title, type, verticalAlign) => {
  let chartDetails = getPieChartData(data);
  return {
    chart: {
      type: type,
      height: "100%",
    },
    title: {
      text: title,
    },
    tooltip: {
      pointFormat: "<span>{point.y:.f}%</span>",
      //  enabled:false,
    },
    legend: {
      verticalAlign: verticalAlign,
    },

    /*  subtitle: {
        text:
        'Source:<a href="https://www.mdpi.com/2072-6643/11/3/684/htm" target="_default">MDPI</a>'
    }, */
    plotOptions: {
      series: {
        allowPointSelect: true,
        cursor: "pointer",
        dataLabels: {
          enabled: true,
          pointFormat: "<span>{point.y:.f}%</span>",
          distance: -30,
          color: "white",
        },
      },
    },
    credits: {
      enabled: false,
    },

    series: [
      {
        name: "Percentage",
        colorByPoint: true,
        showInLegend: true,
        data: chartDetails.seriesData,
      },
    ],
    exporting: {
      buttons: {
        contextButton: {
          align: "right",
          // x: 50
          x: 0,
          y: -10,
          verticalAlign: "top",
          enabled: false,
        },
      },
    },
  };
};

export const PieConfig = (data, title, type, verticalAlign) => {
  let chartDetails = getPieChartData(data);
  return {
    chart: {
      type: type,
      height: "60%",
    },
    title: {
      text: title,
    },
    tooltip: {
      pointFormat: "<span>{point.y:.f}%</span>",
      //  enabled:false,
    },
    legend: {
      align: "right",
      verticalAlign: "middle",
      labelFormatter: function () {
        var words = this.name.split(/[\s]+/);
        var numWordsPerLine = 4;
        var str = [];
        for (var word in words) {
          if (word > 0 && word % numWordsPerLine == 0) str.push("<br>");
          str.push(words[word]);
        }
        return str.join(" ");
      },
    },

    /*  subtitle: {
        text:
        'Source:<a href="https://www.mdpi.com/2072-6643/11/3/684/htm" target="_default">MDPI</a>'
    }, */
    plotOptions: {
      series: {
        allowPointSelect: true,
        cursor: "pointer",
        dataLabels: {
          enabled: true,
          pointFormat: "<span>{point.y:.f}%</span>",
          distance: -30,
          color: "white",
        },
      },
    },
    credits: {
      enabled: false,
    },

    series: [
      {
        name: "Percentage",
        colorByPoint: true,
        showInLegend: true,
        data: chartDetails.seriesData,
      },
    ],
    exporting: {
      buttons: {
        contextButton: {
          align: "right",
          // x: 50
          x: 0,
          y: -10,
          verticalAlign: "top",
          enabled: false,
        },
      },
    },
  };
};
