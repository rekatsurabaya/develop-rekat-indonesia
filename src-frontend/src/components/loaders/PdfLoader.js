import React from "react";
import { Alert } from "reactstrap";
import { useTranslation } from "react-i18next";
import { ColorRing } from "react-loader-spinner";

function PdfLoader({ isLoading }) {
  const [t] = useTranslation();

  if (isLoading) {
    return (
      <div className="preloading pdfLoading">
        <Alert variant="warning" className="text-center alert-warning my-3">
          <p>
            <span>{t("Loading...")}</span>
            <span className="starLoader">
              <ColorRing
                visible={true}
                height="80"
                width="80"
                ariaLabel="blocks-loading"
                wrapperStyle={{}}
                wrapperClass="blocks-wrapper"
                colors={["#856404", "#856404", "#856404", "#856404", "#856404"]}
              />
            </span>
          </p>
        </Alert>
      </div>
    );
  } else {
    return null;
  }
}

export default PdfLoader;
