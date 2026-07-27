type Props = {
  open: boolean;
  title: string;
  reason: string;
  onReasonChange: (value: string) => void;
  onConfirm: () => void;
  onClose: () => void;
};

export function ConfirmReasonDialog({
  open,
  title,
  reason,
  onReasonChange,
  onConfirm,
  onClose,
}: Props) {
  if (!open) return null;
  return (
    <div className="fixed inset-0 z-50 grid place-items-center bg-slate-950/50 p-4 backdrop-blur-sm">
      <div className="w-full max-w-md rounded-xl border bg-white p-6 shadow-2xl">
        <div className="flex items-start gap-3">
          <div className="grid h-9 w-9 place-items-center rounded-lg bg-red-50 text-sm font-bold text-red-600">
            !
          </div>
          <div>
            <h2 className="text-lg font-semibold tracking-tight">{title}</h2>
            <p className="mt-1 text-sm leading-6 text-slate-500">
              삭제·회수·중지·강제종료는 감사 추적을 위해 처리 사유가 필요합니다.
            </p>
          </div>
        </div>
        <label className="mt-5 grid gap-2 text-sm font-medium text-slate-700">
          처리 사유
          <textarea
            className="h-28 w-full resize-none rounded-md border border-slate-300 bg-transparent p-3 text-sm shadow-sm transition-colors duration-200 placeholder:text-slate-400 focus-visible:border-academy-blue focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-academy-blue/30"
            value={reason}
            onChange={(event) => onReasonChange(event.target.value)}
            aria-label="처리 사유"
            placeholder="감사 로그에 남길 사유를 입력하세요."
          />
        </label>
        <div className="mt-5 flex flex-wrap justify-end gap-2">
          <button
            className="h-9 rounded-md border bg-white px-4 text-sm font-medium text-slate-700 shadow-sm transition-all duration-200 hover:bg-slate-50 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-academy-blue/30"
            onClick={onClose}
          >
            취소
          </button>
          <button
            className="h-9 rounded-md bg-red-600 px-4 text-sm font-medium text-white shadow-sm transition-all duration-200 hover:bg-red-700 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-red-500/30 disabled:pointer-events-none disabled:bg-slate-300"
            onClick={onConfirm}
            disabled={!reason.trim()}
          >
            확인
          </button>
        </div>
      </div>
    </div>
  );
}
