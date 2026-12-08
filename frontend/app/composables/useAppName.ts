// Working product name from runtime config (NUXT_PUBLIC_APP_NAME); never hard-code it in pages or i18n.
export function useAppName(): string {
  return useRuntimeConfig().public.appName
}
