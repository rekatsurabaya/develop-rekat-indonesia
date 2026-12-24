import React from 'react';
import {
    Dropdown,
    DropdownToggle,
    DropdownMenu,
    DropdownItem,
  } from "reactstrap";
import {useTranslation} from 'react-i18next';

const FilterDropdown = ({isOpen,value,options,setValue,setopen,text,name,disabled}) => {
    const [t] = useTranslation();
    return (
        <div className="custom-dropdown mr-2">
            <Dropdown isOpen={isOpen} toggle={() =>{setopen(prev => !prev)}} name={name} disabled={disabled} >
                <DropdownToggle caret  outline color="light" disabled={disabled}>
                    {value ? value.label : t(text)}
                </DropdownToggle>
                <DropdownMenu>
                    {
                        options.map((ele,ind) => <DropdownItem key={ind} onClick={e => setValue(ele)}>{ele.label}</DropdownItem>)
                    }
                </DropdownMenu>
            </Dropdown>
        </div>
    )
}

export default FilterDropdown;
