import {
  AlertTriangle,
  CheckCircle2,
  LockKeyhole,
  RefreshCw,
  SearchX,
} from "lucide-react";

export type ViewState =
  | "loading"
  | "empty"
  | "error"
  | "permission"
  | "success";

export function StateFeedback({
  state,
  onRetry,
}: {
  state: ViewState;
  onRetry: () => void;
}) {
  if (state === "loading") {
    return (
      <div
        className="space-y-3 py-4"
        aria-live="polite"
        aria-label="loading skeleton: 데이터를 불러오는 중입니다"
      >
        {[0, 1, 2].map((item) => (
          <div key={item} className="rounded-2xl border border-[#e9ebec] p-4">
            <div className="h-4 w-2/3 animate-pulse rounded-full bg-[#f1ecff] motion-reduce:animate-none" />
            <div className="mt-3 flex gap-2">
              <div className="h-3 w-20 animate-pulse rounded-full bg-[#e9ebec] motion-reduce:animate-none" />
              <div className="h-3 w-28 animate-pulse rounded-full bg-[#e9ebec] motion-reduce:animate-none" />
            </div>
          </div>
        ))}
        <p className="sr-only">
          loading skeleton: 데이터를 불러오는 중입니다...
        </p>
      </div>
    );
  }
  if (state === "empty") {
    return (
      <div className="my-4 rounded-2xl border border-dashed border-[#c0c3c5] bg-[#f8f7fc] px-6 py-12 text-center">
        <SearchX className="mx-auto h-10 w-10 text-[#7b5fe2]" />
        <h2 className="mt-3 text-lg font-bold text-[#333638]">
          empty: 조회 결과가 없습니다.
        </h2>
        <p className="mt-2 text-sm text-[#6c7377]">
          검색 조건을 줄이거나 초기화한 뒤 다시 조회하세요.
        </p>
        <button
          onClick={onRetry}
          className="mt-4 inline-flex items-center gap-2 rounded-full bg-[#7b5fe2] px-4 py-2 text-sm text-white transition-colors duration-200 hover:bg-[#5739c5] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#7b5fe2] focus-visible:ring-offset-2"
        >
          <RefreshCw className="h-4 w-4" />
          다시 조회
        </button>
      </div>
    );
  }
  if (state === "permission") {
    return (
      <div className="my-4 rounded-2xl bg-red-50 px-6 py-12 text-center text-[#c80001]">
        <LockKeyhole className="mx-auto h-10 w-10" />
        <h2 className="mt-3 text-lg font-bold">
          permission-denied: 접근 권한이 없습니다.
        </h2>
        <p className="mt-2 text-sm">
          현재 역할로 조회할 수 없는 화면입니다. 권한 부여 후 다시 시도하세요.
        </p>
      </div>
    );
  }
  if (state === "error") {
    return (
      <div className="my-4 rounded-2xl bg-red-50 px-6 py-12 text-center text-[#c80001]">
        <AlertTriangle className="mx-auto h-10 w-10" />
        <h2 className="mt-3 text-lg font-bold">error: 오류가 발생했습니다.</h2>
        <p className="mt-2 text-sm">
          네트워크 또는 서버 응답을 확인한 뒤 재시도하세요.
        </p>
        <button
          onClick={onRetry}
          className="mt-4 inline-flex items-center gap-2 rounded-full bg-white px-4 py-2 text-sm text-[#7b5fe2] transition-colors duration-200 hover:bg-[#f1ecff] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#7b5fe2] focus-visible:ring-offset-2"
        >
          <RefreshCw className="h-4 w-4" />
          retry
        </button>
      </div>
    );
  }
  return (
    <div
      className="mb-2 flex items-center gap-2 text-sm text-[#090]"
      aria-live="polite"
    >
      <CheckCircle2 className="h-4 w-4" />
      success: 조회 성공
    </div>
  );
}
