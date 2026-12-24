import React from 'react';
import { Card, CardBody} from 'reactstrap';
import {Trans} from 'react-i18next';
import mapImage from '../../assets/images/map.png'

export default function Indicatorcommunity({title,data}) {

    const renderIndicators = () => {
        return data.map(({name,val},key) => {
            return (
                <div className="row my-2" key={key}>
                    <div className="col-8 p-2 text-left"><Trans>{name}</Trans></div>
                    <div className="col-4 p-2">{val}</div>
                </div>
            )
        })
    }

    return (
        <Card className="text-white border-0 text-center bg-darkblue px-3 h-250 overflow-auto">
            <CardBody className="pb-0 mb-4">
                <div className="font-weight-bold text-uppercase text-warning text-truncate mb-3" title={title}>{title}</div>
                <div className="row">
                    <div className="col-4 m-auto">
                        <img className="img-fluid" src={mapImage} alt="indicator"/>
                    </div>
                    <div className="col-8">
                        {renderIndicators()}
                    </div>
                </div>
            </CardBody>
        </Card>
    )
}
