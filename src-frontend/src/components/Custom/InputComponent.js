import React from "react";
import { Input } from "reactstrap";
import { useTranslation } from "react-i18next";
import { successWarning } from "../core/errorhandling";
import { scriptCheck } from "../../helper";

const InputComponent = (props) => {
  const [t] = useTranslation();

  const onChange = (e) => {
    let { value } = e.target;

    // Script check
    let sCheck = scriptCheck(value);

    if (sCheck) {
      e.target.value = "";
      successWarning(t("Untrusted content"), t(sCheck));
      // Call onChange with empty value instead of modifying e.target directly
      props.onChange({
        target: {
          ...e.target,
          value: "",
        },
      });
      return;
    }

    // Normal onChange handling
    props.onChange(e);
  };

  return <Input {...props} onChange={onChange} />;
};

export default InputComponent;
