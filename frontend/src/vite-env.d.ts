/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_API_BASE_URL: string;
  readonly VITE_AUTH_SERVICE_URL: string;
  readonly VITE_USER_SERVICE_URL: string;
  readonly VITE_FITNESS_SERVICE_URL: string;
  readonly VITE_MEAL_SERVICE_URL: string;
  readonly VITE_CHAT_SERVICE_URL: string;
  readonly VITE_SUBSCRIPTION_SERVICE_URL: string;
  readonly VITE_NOTIFICATION_SERVICE_URL: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
