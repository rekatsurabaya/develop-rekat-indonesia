import React from "react"
import { Card, CardBody } from "reactstrap";
import {Container} from "react-bootstrap";
import ComponentLoader from "../../Common/ComponentLoader/ComponentLoader";
import {Alert,} from "react-bootstrap";
import { useTranslation } from "react-i18next";

const CardPlaceholder = ({status}) => {
    const [t] = useTranslation()
    return (
    <Card className={`component-loader bg-darkblue border-0 infoIcon h-400 overflow-auto`}>
      <CardBody>
      <Container>
        {status 
        ? 
        <Alert variant="warning" className="text-center my-3">
              {t("Currently no data is available for this category")}
        </Alert> 
        :<ComponentLoader/>}
      </Container>
      </CardBody>
    </Card>
    )
}

export default CardPlaceholder