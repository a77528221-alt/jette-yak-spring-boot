import { createContext, type ReactNode } from 'react';

export type DialogTone = 'default' | 'danger';

export interface ConfirmOptions {
  title?: string;
  description?: ReactNode;
  confirmLabel?: string;
  cancelLabel?: string;
  tone?: DialogTone;
  onConfirm?: () => void;
  onCancel?: () => void;
}

export interface LoadingOptions {
  title?: string;
  description?: string;
  icon?: ReactNode;
}

export interface DialogApi {
  /** 확인을 누르면 끝나는 안내창 */
  showAlert: (message: ReactNode, title?: string) => Promise<boolean>;
  /** 확인이면 true, 취소면 false */
  showConfirm: (options: string | ConfirmOptions) => Promise<boolean>;
  showLoading: (config?: string | LoadingOptions) => void;
  hideLoading: () => void;
}


export const DialogContext = createContext<DialogApi | null>(null);
