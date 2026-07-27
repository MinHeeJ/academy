import type { ReactNode } from "react";

type StatusCardProps = {
  title: string;
  description: string;
  tone: "blue" | "amber" | "red" | "emerald" | "slate";
  children?: ReactNode;
};

const toneClass = {
  blue: "border-blue-200 bg-blue-50 text-blue-900",
  amber: "border-amber-200 bg-amber-50 text-amber-900",
  red: "border-red-200 bg-red-50 text-red-900",
  emerald: "border-emerald-200 bg-emerald-50 text-emerald-900",
  slate: "border-slate-200 bg-white text-slate-700",
};

function StatusCard({ title, description, tone, children }: StatusCardProps) {
  return (
    <div className={`rounded-xl border p-5 shadow-sm ${toneClass[tone]}`}>
      <div className="flex items-start gap-3">
        <span className="mt-0.5 inline-flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-white/70 text-sm font-bold shadow-sm">
          {tone === "red"
            ? "!"
            : tone === "emerald"
              ? "✓"
              : tone === "amber"
                ? "↯"
                : "•"}
        </span>
        <div className="min-w-0">
          <h2 className="text-sm font-semibold tracking-tight">{title}</h2>
          <p className="mt-1 text-sm opacity-80">{description}</p>
          {children ? <div className="mt-4">{children}</div> : null}
        </div>
      </div>
    </div>
  );
}

export function LoadingState() {
  return (
    <div className="rounded-xl border bg-white p-5 shadow-sm">
      <div className="mb-4 flex items-center justify-between">
        <div>
          <div className="h-4 w-36 animate-pulse rounded bg-slate-200" />
          <div className="mt-2 h-3 w-64 animate-pulse rounded bg-slate-100" />
        </div>
        <div className="h-8 w-24 animate-pulse rounded-md bg-slate-100" />
      </div>
      <div className="overflow-hidden rounded-md border">
        {[0, 1, 2, 3].map((row) => (
          <div
            key={row}
            className="grid grid-cols-4 gap-4 border-b p-3 last:border-b-0"
          >
            {[0, 1, 2, 3].map((cell) => (
              <div
                key={cell}
                className="h-3 animate-pulse rounded bg-slate-100"
              />
            ))}
          </div>
        ))}
      </div>
      <p className="mt-3 text-xs text-slate-500">
        목록 API 호출 중입니다. 장시간 작업은 진행 패널에서 상태를 계속
        표시합니다.
      </p>
    </div>
  );
}

export function EmptyState() {
  return (
    <StatusCard
      title="조회 결과가 없습니다"
      description="권한 범위 내 자료가 없거나 검색 조건과 일치하는 항목이 없습니다. 조건을 조정한 뒤 다시 조회하세요."
      tone="slate"
    />
  );
}

export function ErrorState({ message }: { message: string }) {
  return (
    <StatusCard
      title="처리 중 오류가 발생했습니다"
      description={message}
      tone="red"
    />
  );
}

export function PermissionState() {
  return (
    <StatusCard
      title="접근 권한이 없습니다"
      description="현재 역할로는 이 메뉴를 사용할 수 없습니다. 권한이 필요한 경우 시스템 관리자에게 요청하세요."
      tone="amber"
    />
  );
}

export function SuccessToast({ message }: { message: string }) {
  return <StatusCard title="성공" description={message} tone="emerald" />;
}
