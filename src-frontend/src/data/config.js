import React from "react";
import { Trans } from "react-i18next";

export const aQuestionType = [
  { value: "text", label: "Text" },
  { value: "number", label: "Number" },
  { value: "date", label: "Date" },
  { value: "dropdown", label: "Dropdown" },
  { value: "radio", label: "Radio" },
  { value: "checkbox", label: "Checkbox" },
  { value: "nearme", label: "Nearme" },
  { value: "facility", label: "Facility" },
  { value: "time", label: "Time" },
  { value: "country", label: "Country" },
  { value: "province", label: "Province" },
  { value: "district", label: "District" },
];


export const aQuestionTypeforspeficic = [{ value: "radio", label: "Radio" }];

export const aUserOnBoardingQuestionType = [
  { value: "text", label: "Text" },
  { value: "freetext", label: "Freetext" },
  { value: "number", label: "Number" },
  { value: "date", label: "Date" },
  { value: "dropdown", label: "Dropdown" },
  { value: "radio", label: "Radio" },
  { value: "checkbox", label: "Checkbox" },
  { value: "nearme", label: "Nearme" },
  { value: "facility", label: "Facility" },
  { value: "time", label: "Time" },
  { value: "country", label: "Country" },
  { value: "province", label: "Province" },
  { value: "district", label: "District" },
];

export const aServiceSurveyType = [
  { value: 1, label: "Availability" },
  { value: 2, label: "Accessibility" },
  { value: 3, label: "Acceptibility" },
  { value: 4, label: "Quality" },
  { value: 5, label: "Privacy" },
  { value: 6, label: "Discrimination" },
];

export const optionLabels = [
  { value: "SCREENING", label: <Trans>SCREENING</Trans> },
  { value: "TESTING", label: <Trans>TESTING</Trans> },
  { value: "TREATMENT", label: <Trans>TREATMENT</Trans> },
];
