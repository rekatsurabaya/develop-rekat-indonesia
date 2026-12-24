import React from 'react';
import {useTranslation} from 'react-i18next'; 
import {successWarning} from '../core/errorhandling';
import {scriptCheck} from '../../helper';

const TextArea = (props) => {
    const [t] = useTranslation();
    const onChange = (e) =>{
        let {value} = e.target,
            sCheck = scriptCheck(value);
        if(sCheck){
            e.target.value = '';
            successWarning(t('Untrusted content'),t(sCheck));
        }
        props.onChange(e);
    }
    return (
        <textarea {...props} onChange={onChange}/>
    )
}

export default TextArea;
