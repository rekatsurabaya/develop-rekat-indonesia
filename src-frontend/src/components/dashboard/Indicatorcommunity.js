import React from 'react';
import { Card, CardBody} from 'reactstrap';
import {Trans} from 'react-i18next';

export default function Indicatorcommunity({title,data}) {

    const renderIndicators = () => {
        return data.map(({name,val},key) => {
            let [active,champ] = val;
            return (
                <div className="row my-2" key={key}>
                    <div className="col-4 pt-3"><Trans>{name}</Trans></div>
                    <div className="col-4 p-0 ">
                        <div className="p-2 bg-cloudburst rounded ml-0 my-2 mr-1">{active}</div>
                    </div>
                    <div className="col-4 p-0">
                        <div className="p-2 bg-cloudburst rounded mr-0 my-2 ml-1">{champ}</div>
                    </div>
                </div>
            )
        })
    }

    return (
        <Card className="text-white border-0 text-center bg-darkblue px-3 h-300 overflow-auto">
            <CardBody className="pb-0 mb-4">
                <div className="font-weight-bold text-uppercase text-warning text-truncate mb-3" title={title}><Trans>{title}</Trans></div>
                <div className="row">
                    <div className="col-4 p-2"><Trans>Total Reported</Trans></div>
                    <div className="col-4 p-2"><Trans>Active Members</Trans></div>
                    <div className="col-4 p-2"><Trans>Champions</Trans></div>
                </div>
                {renderIndicators()}
            </CardBody>
        </Card>
    )
}
