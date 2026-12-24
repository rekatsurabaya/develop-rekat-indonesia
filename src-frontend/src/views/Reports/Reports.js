import React from 'react';
import ReportItem from './ReportItem';

const Reports = () => {
    return (
        <div className="my-4 inbox container-fluid">
            <div className="bg-white animated fadeIn mx-0 row">
                <div className="col-12 p-0">
                    <div className="card border-0">
                        <div className="card-header bg-transparent font-weight-bold">Reports</div>
                        <div className="card-body">
                            <div className="list-group">
                                <ReportItem withComments={false} title="Community Snapshot Report" subtitle="without comments"/>
                                <ReportItem withComments={true} title="Community Snapshot Report" subtitle="including comments"/>
                            </div>
                        </div>
                    </div>
                </div>
            </div>  
        </div>
    )
}

export default Reports;
