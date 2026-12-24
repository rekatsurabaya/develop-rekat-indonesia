import { saveAs } from "file-saver";

const toCSV = function(table){
    return table
      .map((row) =>
        row
          .map((cell) => {
            if(cell !== undefined){
                // We remove blanks and check if the column contains
                // other whitespace,`,` or `"`.
                // In that case, we need to quote the column.
            if (cell.replace(/ /g, "").match(/[\s,"]/)) {
              return '"' + cell.replace(/"/g, '""') + '"';
            }
            return cell;
            }
          })
          .join(",")
      )
      .join("\n");
  };

export const CSVEXPORTSave = function ({ baseProps },fileName) {
    
    let { columns, data } = baseProps,
    aFinalData = [],
    aCols = [];

    columns = columns.filter(({ csvExport }) => csvExport === undefined);
    columns.forEach(({ text }) => {
        aCols = [...aCols, text];
    });

    aFinalData = [ ...aFinalData, aCols];

    data.forEach((e) => {
        let aData = [];
        columns.forEach(({ dataField }) => {
        let sStr;  

        sStr = typeof(e[dataField]) == "number" ? e[dataField].toString() : (e[dataField] || "").toString();
        aData = [...aData, sStr];
    });
    
    aFinalData = [...aFinalData, aData];
  });

  var csvData = toCSV(aFinalData);
  var BOM = "\uFEFF";
  var acsvData = BOM + csvData;
  var blob = new Blob([acsvData], { type: "text/csv;charset=utf-8" });
  saveAs(blob, fileName + `.csv`);

  };





