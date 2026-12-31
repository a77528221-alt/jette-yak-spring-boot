export {}

declare global {
  interface Window {
    /** 휴대폰 앱(WebView) 안에서 열렸을 때만 있음 */
    ReactNativeWebView?: { postMessage: (message: string) => void }
    __isReactNativeApp?: boolean
    /** 앱이 고른 사진을 웹으로 넘겨줄 때 부르는 함수 */
    __onNativeImageReceived?: (dataUrl: string, fileName?: string) => Promise<void>
  }
}
