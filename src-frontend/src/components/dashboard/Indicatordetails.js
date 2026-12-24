import React from "react";
import { Card, CardBody } from "reactstrap";
import { Trans,useTranslation } from "react-i18next";
import { connect } from "react-redux";

const Indicatordetails = ({UUID, title, total, data, totalText, showTotal = true })  =>  {
  const [t] = useTranslation();
  const renderIndicators = () => {
    return data.map(({ name, val }, key) => {
      let nPer = total > 0 ? ((val / total) * 100).toFixed(1) * 1 : 0;
      return (
        <div className="row my-2" key={key}>
          <div className="col-4 pt-3 text-left indname">
            <Trans>{name}</Trans>
          </div>
          <div className="col-4 p-0 ">
            <div className="p-2 bg-cloudburst rounded ml-0 my-2 mr-1">
              {val}
            </div>
          </div>
          <div className="col-4 p-0">
            <div className="p-2 bg-cloudburst rounded mr-0 my-2 ml-1">
              {nPer}%
            </div>
          </div>
        </div>
      );
    });
  };

  const renderIndicatorsMobz = () => {
    let conf = "",notconf="",reso="";
     data.map((i,v) => {
       if(i.name == "Confirmed" ){
        conf = i.val;
       }else if(i.name == "NotConfirmed"){
        notconf = i.val;
       }
       else if(i.name == "Resolved"){
        reso =  i.val;
       }
      });
    
      return data.map(({ name, val }, key) => {
        if(name == "Confirmed"){
          let nPer = total > 0 ? ((conf / (conf + notconf )) * 100).toFixed(1) * 1 : 0;
          return (
            <div className="row my-2" key={key}>
              <div className="col-4 pt-3 text-left indname">
                <Trans>{name}</Trans>
              </div>
              <div className="col-4 p-0 ">
                <div className="p-2 bg-cloudburst rounded ml-0 my-2 mr-1">
                  {val}
                </div>
              </div>
              <div className="col-4 p-0">
                <div className="p-2 bg-cloudburst rounded mr-0 my-2 ml-1">
                  {nPer}%
                </div>
              </div>
            </div>
          );
        }else if(name == "NotConfirmed"){
          let nPer = total > 0 ? ((notconf / (conf + notconf )) * 100).toFixed(1) * 1 : 0;
          return (
            <div className="row my-2" key={key}>
              <div className="col-4 pt-3 text-left indname">
                <Trans>{name}</Trans>
              </div>
              <div className="col-4 p-0 ">
                <div className="p-2 bg-cloudburst rounded ml-0 my-2 mr-1">
                  {val}
                </div>
              </div>
              <div className="col-4 p-0">
                <div className="p-2 bg-cloudburst rounded mr-0 my-2 ml-1">
                  {nPer}%
                </div>
              </div>
            </div>
          );
        }/*if(name == "Resolved"){
          let nPer = total > 0 ? ((reso / (conf + notconf + reso)) * 100).toFixed(1) * 1 : 0;
          return (
            <div className="row my-2" key={key}>
              <div className="col-4 pt-3 text-left">
                <Trans>{name}</Trans>
              </div>
              <div className="col-4 p-0 ">
                <div className="p-2 bg-cloudburst rounded ml-0 my-2 mr-1">
                  {val}
                </div>
              </div>
              <div className="col-4 p-0">
                <div className="p-2 bg-cloudburst rounded mr-0 my-2 ml-1">
                  {nPer}%
                </div>
              </div>
            </div>
          );
        }*/else{
          let nPer = total > 0 ? ((val / total) * 100).toFixed(1) * 1 : 0;
          return (
            <div className="row my-2" key={key}>
              <div className="col-4 pt-3 text-left indname">
                <Trans>{name}</Trans>
              </div>
              <div className="col-4 p-0 ">
                <div className="p-2 bg-cloudburst rounded ml-0 my-2 mr-1">
                  {val}
                </div>
              </div>
              <div className="col-4 p-0">
                <div className="p-2 bg-cloudburst rounded mr-0 my-2 ml-1">
                  {nPer}%
                </div>
              </div>
            </div>
          );
        }
      });
  };

  return (
    <Card className="text-white border-0 text-center bg-darkblue px-3 h-300 overflow-auto">
      <CardBody className="pb-0 mb-4">
        <div
          className="font-weight-bold text-uppercase text-truncate mb-3"
          title={t(title)}
        >
          {t(title)}
        </div>
        {showTotal && (
          <div className="row">
            <div className="col-4 py-2 text-left">
              <Trans>{totalText}</Trans>
            </div>
            <div className="col-8 p-2 bg-cloudburst rounded">{total}</div>
          </div>
        )}
        {UUID  == "88d06ddd6bd6728cc4a8cef0ef69b028" ? renderIndicatorsMobz() : renderIndicators()}
      </CardBody>
    </Card>
  );
}

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId
  };
};

export default connect(mapStateToProps, null)(Indicatordetails);
