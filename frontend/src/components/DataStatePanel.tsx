type Props = {
  state: "loading" | "empty" | "error" | "permission" | "success";
  requestId?: string;
  message?: string;
  currentRole?: string;
  requiredRole?: string;
  canonicalId?: string;
  onRetry?: () => void;
};

export function DataStatePanel({
  state,
  requestId,
  message,
  currentRole = "R09",
  requiredRole,
  canonicalId,
  onRetry,
}: Props) {
  const labels = {
    loading: "데이터를 불러오는 중입니다.",
    empty: "조회 조건에 맞는 데이터가 없습니다.",
    error: "요청 처리 중 오류가 발생했습니다.",
    permission: "권한이 없어 화면을 표시할 수 없습니다.",
    success: "정상 조회되었습니다.",
  } as const;

  return (
    <section
      className="mb-3 rounded-[8px] border border-[#eaebec] bg-[#f9f9f9] p-4"
      aria-live="polite"
    >
      <div className="flex flex-wrap items-center gap-3">
        {state === "loading" && (
          <span className="h-[30px] w-[30px] rounded-full border-4 border-[#eaebec] border-t-[#7b5fe2] animate-spin" />
        )}
        {state !== "loading" && (
          <span
            className={`h-2.5 w-2.5 rounded-full ${state === "success" ? "bg-[#009900]" : state === "error" || state === "permission" ? "bg-[#c80001]" : "bg-[#7b5fe2]"}`}
          />
        )}
        <strong className="text-[#4f5558]">{labels[state]}</strong>
        <span className="text-[0.8706rem] text-[#6c7377]">{message}</span>
        {state === "permission" && (
          <span className="rounded-[4px] border border-[#d5d7d9] bg-white px-2 py-1 text-[0.7579rem] text-[#6c7377]">
            현재 {currentRole} · 필요 {requiredRole ?? "-"} ·{" "}
            {canonicalId ?? "-"}
          </span>
        )}
        <span className="ml-auto text-[0.7579rem] text-[#959ba0]">
          requestId {requestId ?? "-"}
        </span>
        {(state === "empty" || state === "error") && (
          <button
            onClick={onRetry}
            className="inline-flex items-center justify-center gap-2 rounded-[4px] bg-[#f2f3f3] px-3 py-2 text-base font-medium leading-[1.2] text-[#333638] transition-none hover:bg-[#eaebec]"
          >
            다시 조회
          </button>
        )}
      </div>
      {state === "loading" && <SkeletonRows />}
      {state === "empty" && (
        <div className="mt-4 rounded-[4px] border border-dashed border-[#d5d7d9] bg-white p-4 text-center text-[0.8706rem] text-[#6c7377]">
          조건을 초기화하거나 범위를 넓혀 다시 조회해 주세요.
        </div>
      )}
    </section>
  );
}

function SkeletonRows() {
  return (
    <div className="mt-4 space-y-2">
      {[0, 1, 2].map((item) => (
        <div
          key={item}
          className="h-10 rounded-[4px] bg-[linear-gradient(to_right,#f2f3f3_8%,#eaebec_18%,#f2f3f3_33%)] bg-[length:800px_104px] animate-[placeHolderShimmer_4s_linear_infinite]"
        />
      ))}
    </div>
  );
}
