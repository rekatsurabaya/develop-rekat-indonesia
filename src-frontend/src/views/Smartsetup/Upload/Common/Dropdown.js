import Select from "react-select";
import React, { useEffect, useState } from 'react'
import { Form } from 'react-bootstrap'
import { useTranslation } from 'react-i18next';
import Dropdownloader from "./Dropdownloader";

function Dropdown({ list, setSelectedValue }) {
  // state for the current option
  const [selected, setselected] = useState(undefined);
  const [t] = useTranslation();

  useEffect(() => {
    if (list.length > 0) {
      setSelectedValue(list[0].value)
    }
  }, [list])

  // function to handle option change 
  const handleSelected = (value) => {
    setselected(value);
    setSelectedValue(value ? value.value : undefined)
  };

  return (
    <>
      <Form.Group>
        <div className='dropdownwrapper mr-2'>
          <Select
            options={list}
            value={selected != null ? { label: t(selected.label), value: selected.value } : list[0]}
            getOptionLabel={(list) => t(list.label)}
            getOptionValue={(list) => list.value}
            placeholder={<Dropdownloader />}
            onChange={(e) => handleSelected(e)}
          />
        </div>
      </Form.Group>
    </>
  )
}

export default Dropdown
