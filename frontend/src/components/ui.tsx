import type { ReactNode } from "react";
import { AlertCircle, CheckCircle2, Search, ShieldAlert } from "lucide-react";

export type UiStateName =
  | "loading"
  | "empty"
  | "error"
  | "permission-denied"
  | "success";

export function Badge({
  children,
  tone = "purple",
}: {
  children: ReactNode;
  tone?: "purple" | "neutral" | "danger" | "success";
}) {
  const styles = {
    purple: "bg-[#f1ecff] text-[#7b5fe2]",
    neutral: "bg-[#f1f2f3] text-[#6d7377]",
    danger: "bg-[#fff0f0] text-[#c80001]",
    success: "bg-[#eef9ee] text-[#090]",
  }[tone];
  return (
    <span
      className={`inline-flex items-center rounded-full px-2 py-1 text-xs font-medium ${styles}`}
    >
      {children}
    </span>
  );
}

export function PrimaryButton({
  children,
  disabled,
  onClick,
}: {
  children: ReactNode;
  disabled?: boolean;
  onClick?: () => void;
}) {
  return (
    <button
      disabled={disabled}
      onClick={onClick}
      className="inline-flex items-center justify-center gap-2 rounded-full bg-[#7b5fe2] px-4 py-2 text-sm font-medium text-white transition-colors duration-150 hover:bg-[#5739c5] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#7b5fe2] focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:bg-[#a99af0] motion-reduce:transition-none"
    >
      {children}
    </button>
  );
}

export function SecondaryButton({
  children,
  onClick,
}: {
  children: ReactNode;
  onClick?: () => void;
}) {
  return (
    <button
      onClick={onClick}
      className="inline-flex items-center justify-center gap-2 rounded-full bg-[#f1f2f3] px-4 py-2 text-sm font-medium text-[#333638] transition-colors duration-150 hover:bg-[#e5e7e8] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#7b5fe2] focus-visible:ring-offset-2 motion-reduce:transition-none"
    >
      {children}
    </button>
  );
}

export function SkeletonTable({ columns = 5 }: { columns?: number }) {
  return (
    <div className="space-y-3 py-5" aria-label="loading skeleton">
      <div
        className="grid gap-3"
        style={{ gridTemplateColumns: `repeat(${columns}, minmax(88px, 1fr))` }}
      >
        {Array.from({ length: columns }).map((_, index) => (
          <div
            key={index}
            className="h-4 animate-pulse rounded-full bg-[#e7defd] motion-reduce:animate-none"
          />
        ))}
      </div>
      {Array.from({ length: 5 }).map((_, row) => (
        <div
          key={row}
          className="grid gap-3 rounded-[8px] border border-[#eaebec] bg-white p-3"
          style={{
            gridTemplateColumns: `repeat(${columns}, minmax(88px, 1fr))`,
          }}
        >
          {Array.from({ length: columns }).map((_, cell) => (
            <div
              key={cell}
              className="h-5 animate-pulse rounded-full bg-[#f1ecff] motion-reduce:animate-none"
            />
          ))}
        </div>
      ))}
    </div>
  );
}

export function StatePanel({
  state,
  title,
  description,
  action,
}: {
  state: Exclude<UiStateName, "loading" | "success">;
  title: string;
  description: string;
  action?: ReactNode;
}) {
  const icon =
    state === "permission-denied" ? (
      <ShieldAlert size={24} />
    ) : state === "error" ? (
      <AlertCircle size={24} />
    ) : (
      <Search size={24} />
    );
  const tone =
    state === "error" || state === "permission-denied"
      ? "text-[#c80001] bg-[#fff0f0]"
      : "text-[#7b5fe2] bg-[#f1ecff]";
  return (
    <div className="rounded-b-[16px] py-12 text-center">
      <div
        className={`mx-auto mb-4 flex size-14 items-center justify-center rounded-full ${tone}`}
      >
        {icon}
      </div>
      <h2 className="text-xl font-semibold text-[#333638]">{title}</h2>
      <p className="mx-auto mt-2 max-w-lg text-sm leading-6 text-[#6d7377]">
        {description}
      </p>
      {action ? <div className="mt-5 flex justify-center">{action}</div> : null}
    </div>
  );
}

export function StateGuideItem({
  name,
  active,
}: {
  name: UiStateName;
  active: boolean;
}) {
  return (
    <div
      className={`mb-2 flex items-center justify-between gap-2 rounded-[8px] p-2 transition-colors duration-150 ${active ? "bg-[#f1ecff] text-[#7b5fe2]" : "bg-[#f8f7fc] text-[#6d7377]"}`}
    >
      <span className="inline-flex items-center gap-2">
        <CheckCircle2 size={16} />
        {name}
      </span>
      {active ? <Badge>현재</Badge> : null}
    </div>
  );
}
