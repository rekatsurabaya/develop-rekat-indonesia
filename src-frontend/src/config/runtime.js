/**
 * Build-time configuration via Create React App (REACT_APP_*).
 * Copy .env.example to .env and set values for your environment.
 */

const trimTrailingSlash = (url) => (url || "").replace(/\/$/, "");

const ensureTrailingSlash = (url) => {
  if (!url) return "";
  return url.endsWith("/") ? url : `${url}/`;
};

export const apiUrl = ensureTrailingSlash(process.env.REACT_APP_API_URL);

export const baseUrl =
  trimTrailingSlash(process.env.REACT_APP_BASE_URL) ||
  (typeof window !== "undefined" ? window.location.origin : "");

export const feedbackUrl = process.env.REACT_APP_FEEDBACK_URL || "";

export const firebaseDiscussionBoardUrl =
  process.env.REACT_APP_FIREBASE_DISCUSSION_BOARD_URL || "";

export const mobileAppUrl = trimTrailingSlash(
  process.env.REACT_APP_MOBILE_APP_URL || ""
);

export const streetViewBaseUrl = trimTrailingSlash(
  process.env.REACT_APP_STREET_VIEW_BASE_URL || ""
);

export const reportsBaseUrl = trimTrailingSlash(
  process.env.REACT_APP_REPORTS_BASE_URL || ""
);

export const mongodbChartsBaseUrl =
  process.env.REACT_APP_MONGODB_CHARTS_BASE_URL || "";

export const whatsappBrandLine =
  process.env.REACT_APP_WHATSAPP_BRAND_LINE || "Support Team";

export const networkCheckUrl =
  process.env.REACT_APP_NETWORK_CHECK_URL ||
  (baseUrl ? `${baseUrl}/favicon.ico` : "");

export const googleMapsScriptUrl = `https://maps.googleapis.com/maps/api/js?key=${encodeURIComponent(
  process.env.REACT_APP_GOOGLE_MAPS_API_KEY || ""
)}&v=3.exp&libraries=geometry,drawing,places,visualization`;

export const twilioAccountSid = process.env.REACT_APP_TWILIO_ACCOUNT_SID || "";

export const twilioWhatsappFrom =
  process.env.REACT_APP_TWILIO_WHATSAPP_FROM || "";

export const whatsappMessageCaseResolved = twilioAccountSid
  ? `https://api.twilio.com/2010-04-01/Accounts/${twilioAccountSid}/Messages.json`
  : "";

export const getTwilioBasicAuthHeader = () => {
  const token = process.env.REACT_APP_TWILIO_AUTH_TOKEN;
  if (!twilioAccountSid || !token) {
    return null;
  }
  return `Basic ${btoa(`${twilioAccountSid}:${token}`)}`;
};

export const isTwilioWhatsappConfigured = () =>
  Boolean(
    whatsappMessageCaseResolved &&
      getTwilioBasicAuthHeader() &&
      twilioWhatsappFrom
  );

export const streetViewUrl = (lat, lng) => {
  if (!streetViewBaseUrl || lat == null || lng == null) {
    return "#";
  }
  return `${streetViewBaseUrl}/streetview.html?lat=${lat}&lng=${lng}`;
};

export const reportPdfUrl = (filename) => {
  if (!reportsBaseUrl || !filename) {
    return "#";
  }
  return `${reportsBaseUrl}/${filename}`;
};

export const routerBasename = () => {
  const publicUrl = process.env.PUBLIC_URL || "";
  if (!publicUrl || publicUrl === ".") {
    return "";
  }
  return trimTrailingSlash(publicUrl);
};

export const appRootUrl = () => {
  if (typeof window === "undefined") {
    return "";
  }
  const base = routerBasename();
  return `${window.location.origin}${base ? `${base}/` : "/"}`;
};