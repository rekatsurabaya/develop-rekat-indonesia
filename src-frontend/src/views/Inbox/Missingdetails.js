import React from "react";
import swal from "sweetalert";
import { Button } from "react-bootstrap";

const missingDetailsMsg = () => {
  swal({
    text: "Please contact your administrator",
    icon: "info",
    button: "OK",
  });
};

function Missingdetails() {
  return (
    <Button
      variant="primary"
      className="floating_button"
      onClick={missingDetailsMsg}
    >
      <i className="fa fa-comments"></i>
    </Button>
  );
}

export default Missingdetails;
