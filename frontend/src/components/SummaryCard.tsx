import type { ReactNode } from "react";

export function SummaryCard({
  label,
  value,
  helper,
}: {
  label: string;
  value: ReactNode;
  helper?: string;
}) {
  return (
    <div className="rounded-2xl bg-white p-3 shadow-[0_8px_24px_rgba(123,95,226,0.12)] transition-shadow duration-300 ease-in-out hover:shadow-[0_12px_32px_rgba(123,95,226,0.18)] motion-reduce:transition-none dark:bg-[#1a1a1a]">
      <div className="text-xs text-[#959b9f]">{label}</div>
      <div className="mt-1 text-lg font-bold text-[#6c7377] dark:text-white">
        {value}
      </div>
      {helper ? <p className="mt-1 text-xs text-[#959b9f]">{helper}</p> : null}
    </div>
  );
}
