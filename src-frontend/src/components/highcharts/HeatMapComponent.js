import React from 'react';
import HighchartsReact from 'highcharts-react-official';
import Highcharts from 'highcharts';
import { Card, CardBody } from 'reactstrap';
import heatmap from 'highcharts/modules/heatmap';
require('highcharts/modules/exporting')(Highcharts);
heatmap(Highcharts)

const HeatMapComponent = ({ options, className = '' }) => {
    return (
        <Card className={`bg-darkblue border-0 ${className}`}>
            <CardBody>
                <div className="chart-wrapper">
                    <HighchartsReact
                        highcharts={Highcharts}
                        allowChartUpdate={true}
                        options={options}
                    />
                </div>
            </CardBody>
        </Card>
    );
}

export default HeatMapComponent;