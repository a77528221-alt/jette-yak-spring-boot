import { useState, useCallback, useRef, type ReactNode } from 'react';
import { DialogContext, type ConfirmOptions, type LoadingOptions } from './dialogStore.ts';
import UiDialog from '../components/ui/UiDialog.tsx';
import LoadingOverlay from '../components/ui/LoadingOverlay.tsx';


/**
 * 전역 다이얼로그 및 로딩 오버레이 제공자 (DialogProvider)
 * 
 * 애플리케이션 어디서나 useDialog() 훅을 통해
 * - showAlert(message, title)
 * - showConfirm({ title, description, ... })
 * - showLoading({ title, description })
 * - hideLoading()
 * 을 브라우저 alert/confirm 대신 일관된 디자인으로 호출할 수 있습니다.
 */
export function DialogProvider({ children }: { children: ReactNode }) {
  const [dialog, setDialog] = useState<ConfirmOptions | null>(null);
  const [loading, setLoading] = useState<LoadingOptions | null>(null);
  const resolveRef = useRef<((confirmed: boolean) => void) | null>(null);

  /**
   * 알림 모달 표시 (확인 버튼 클릭 시 resolve되는 Promise 반환)
   */
  const showAlert = useCallback((message: ReactNode, title = '안내') => {
    return new Promise<boolean>((resolve) => {
      resolveRef.current = resolve;
      setDialog({
        title,
        description: message,
        confirmLabel: '확인',
        cancelLabel: '',
        tone: 'default',
        onConfirm: () => {
          setDialog(null);
          resolve(true);
        },
      });
    });
  }, []);

  /**
   * 확인/취소 모달 표시 (Promise 및 onConfirm/onCancel 콜백 동시 지원)
   */
  const showConfirm = useCallback((options: string | ConfirmOptions) => {
    const opts: ConfirmOptions = typeof options === 'string' ? { description: options } : (options || {});
    const {
      title = '확인',
      description = '',
      confirmLabel = '확인',
      cancelLabel = '취소',
      tone = 'danger',
      onConfirm,
      onCancel,
    } = opts;

    return new Promise<boolean>((resolve) => {
      setDialog({
        title,
        description,
        confirmLabel,
        cancelLabel,
        tone,
        onConfirm: () => {
          setDialog(null);
          onConfirm?.();
          resolve(true);
        },
        onCancel: () => {
          setDialog(null);
          onCancel?.();
          resolve(false);
        },
      });
    });
  }, []);

  /**
   * 전체 화면 로딩 오버레이 띄우기
   */
  const showLoading = useCallback((loadingConfig?: string | LoadingOptions) => {
    if (typeof loadingConfig === 'string') {
      setLoading({ title: loadingConfig, description: '잠시만 기다려 주세요.' });
    } else {
      setLoading(loadingConfig || { title: '처리 중입니다...', description: '잠시만 기다려 주세요.' });
    }
  }, []);

  /**
   * 전체 화면 로딩 오버레이 닫기
   */
  const hideLoading = useCallback(() => {
    setLoading(null);
  }, []);

  return (
    <DialogContext.Provider value={{ showAlert, showConfirm, showLoading, hideLoading }}>
      {children}

      {/* 전역 로딩 오버레이 */}
      <LoadingOverlay
        visible={Boolean(loading)}
        title={loading?.title}
        description={loading?.description}
        icon={loading?.icon || '💊'}
      />

      {/* 디자인 통일 공통 모달 (UiDialog) */}
      <UiDialog
        open={Boolean(dialog)}
        title={dialog?.title}
        description={dialog?.description}
        confirmLabel={dialog?.confirmLabel || '확인'}
        cancelLabel={dialog?.cancelLabel}
        tone={dialog?.tone || 'default'}
        onCancel={() => {
          dialog?.onCancel?.();
          setDialog(null);
        }}
        onConfirm={() => {
          if (dialog?.onConfirm) {
            dialog.onConfirm();
          } else {
            setDialog(null);
          }
        }}
      />
    </DialogContext.Provider>
  );
}

