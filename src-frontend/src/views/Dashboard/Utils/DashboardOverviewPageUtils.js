import ls from "localstorage-slim";

const setApiResponseInLocalStorage = (
  strorageKey,
  storageData,
  filter,
  ttl = 43200
) => {
  if (filter && filter.isDefaultFilters) {
    ls.set(`cache-${strorageKey}`, JSON.stringify(storageData), {
      ttl: ttl,
      encrypt: true,
    });
  }
};

const getApiResponseInLocalStorage = (strorageKey) => {
  const fetchedData = ls.get(`cache-${strorageKey}`, { decrypt: true });
  return JSON.parse(fetchedData);
};

const getKeyName = (strorageKey) => {
  return `cache-${strorageKey}`;
};

function removeCachedKeyFromLocalStorage() {
  // Get all the keys in localStorage.
  const keys = Object.keys(localStorage);

  // Loop through the keys and remove any that match the pattern.
  for (const key of keys) {
    if (key.match(/^cache-/)) {
      localStorage.removeItem(key);
    }
  }
}

function removeCachedKeyLapLocationFromLocalStorage() {
  // Loop through the keys and remove any that match the pattern.
      localStorage.removeItem("cache-community/getUserLocationByServiceIndicators");
    
}

export const DashboardOverviewPageUtils = {
  setApiResponseInLocalStorage: setApiResponseInLocalStorage,
  getApiResponseInLocalStorage: getApiResponseInLocalStorage,
  getKeyName: getKeyName,
  removeCachedKeyFromLocalStorage: removeCachedKeyFromLocalStorage,
  removeCachedKeyLapLocationFromLocalStorage:removeCachedKeyLapLocationFromLocalStorage
};
