import React from 'react'
import { ThreeDots } from 'react-loader-spinner'

function Dropdownloader() {
    return (
        <div className='spinner-loader'>
            <ThreeDots
                height="50" 
                width="50" 
                radius="9"
                color="#aeb1b4" 
                ariaLabel="three-dots-loading"
                wrapperStyle={{}}
                wrapperClassName=""
                visible={true}
            />
        </div>
    )
}

export default Dropdownloader