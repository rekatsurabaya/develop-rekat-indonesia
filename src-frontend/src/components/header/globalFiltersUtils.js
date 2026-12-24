var _ = require("underscore");

const getDataSourceOptions = (setDataSourceOptions, allDS) => {
    const groupedDS = _.groupBy(allDS, 'masterSource')
    const allMasterSource = Object.keys(groupedDS)
    let options = []
    allMasterSource.map((masterSource) => {
        const masterSourceData = groupedDS[masterSource]
        let children = []
        masterSourceData.length && masterSourceData.map((childData) => {
            children = [...children, {
                label: childData.dataSource,
                value: childData.masterSourceId,
                type: childData.masterSource,
                masterSourceId: childData.masterSourceId
            }]
        })
        options = [...options,
        {
            label: masterSource,
            value: masterSource,
            type: masterSource,
            children: children,
        }
        ]
    })
    setDataSourceOptions(options)
}

const transformDataForRedux = (selectedDataSource) => {
    //generate this dynamically
    let selectedDSObject = {
    }

    selectedDataSource.length > 0 && selectedDataSource.map((DSDelected) => {
        if (!selectedDSObject.hasOwnProperty(DSDelected[0].toLowerCase())) {
            selectedDSObject[DSDelected[0].toLowerCase()] = []
        }
        DSDelected.map((values, index) => {
            if (index != 0) {
                selectedDSObject[DSDelected[0].toLowerCase()] = [...selectedDSObject[DSDelected[0].toLowerCase()], values]
            }
        })
    })
    return selectedDSObject
}

export const globalFilterUtils = {
    getDataSourceOptions: getDataSourceOptions,
    transformDataForRedux: transformDataForRedux

}