import React from "react"
import {ColorRing, RotatingLines} from 'react-loader-spinner'

const ComponentLoader = () => {

    return (
        <RotatingLines
            strokeColor="grey"
            strokeWidth="5"
            animationDuration="0.75"
            width="30"
            visible={true}
        />
    )
}
export default ComponentLoader
