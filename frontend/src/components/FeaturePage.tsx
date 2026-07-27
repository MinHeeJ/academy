import { useEffect, useMemo, useState } from "react";
import {
  CheckCircle2,
  Clock3,
  Download,
  FileText,
  History,
  MoreHorizontal,
  Search,
  ShieldCheck,
  UploadCloud,
} from "lucide-react";
import {
  fetchList,
  postBatchExecution,
  postExcelUpload,
  saveRecord,
  type FeatureRecord,
  type ListPayload,
} from "../lib/api";
import { screenById, type ScreenId } from "../screens";
import { ScreenIcon } from "./Icons";
import { StateFeedback, type ViewState } from "./StateFeedback";
import { SummaryCard } from "./SummaryCard";

export function FeaturePage({ screenId }: { screenId: ScreenId }) {
  const screen = screenById[screenId];
  const [query, setQuery] = useState("");
  const [state, setState] = useState<ViewState>("loading");
  const [payload, setPayload] = useState<ListPayload | null>(null);
  const [selected, setSelected] = useState<FeatureRecord | null>(null);
  const [toast, setToast] = useState("");
  const [reason, setReason] = useState("업무 기준정보 변경");
  const canWrite = useMemo(
    () => screen.roles.includes("R09") || screen.roles.includes("R07"),
    [screen.roles],
  );

  async function load(targetQuery = query) {
    setState("loading");
    try {
      const response = await fetchList(screen.apiPath, targetQuery);
      setPayload(response.data);
      setSelected(response.data.items[0] ?? null);
      setState(response.data.items.length ? "success" : "empty");
    } catch (error) {
      setState(
        (error as Error).message.includes("권한") ? "permission" : "error",
      );
    }
  }

  useEffect(() => {
    setQuery("");
    setPayload(null);
    setSelected(null);
    void load("");
  }, [screen.route]);

  async function save() {
    if (!canWrite || !reason.trim()) {
      setToast("저장 권한과 변경 사유를 확인하세요.");
      return;
    }
    try {
      if (screen.apiPath === "/api/excel-uploads")
        await postExcelUpload(screen.apiPath);
      else if (screen.apiPath === "/api/batch-executions")
        await postBatchExecution(screen.apiPath);
      else await saveRecord(screen.apiPath, `${screen.title} UI 저장`, reason);
      setToast("성공: 저장 후 재조회가 완료되었습니다.");
      await load();
    } catch (error) {
      setToast(`오류: ${(error as Error).message}`);
    }
  }

  return (
    <>
      <div className="mb-4 rounded-2xl bg-white p-4 shadow-[0_8px_24px_rgba(123,95,226,0.12)] dark:bg-[#1a1a1a]">
        <div className="flex flex-wrap items-start justify-between gap-3">
          <div className="min-w-0">
            <div className="flex flex-wrap items-center gap-2 text-xs font-medium">
              <span className="inline-flex items-center gap-1.5 text-[#333638] dark:text-white">
                <span
                  className={`h-3 w-3 rounded-[3px] ${screen.categoryColor}`}
                />
                {screen.sourceId}
              </span>
              <span className={`rounded-full px-2 py-1 ${screen.accent}`}>
                {screen.roles} 권한 화면
              </span>
            </div>
            <h1 className="mt-2 flex items-center gap-2 text-2xl font-bold leading-tight text-[#333638] md:text-[1.52rem] dark:text-white">
              <span className="inline-flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-[#f0edfc] text-[#7b5fe2]">
                <ScreenIcon icon={screen.icon} className="h-6 w-6" />
              </span>
              {screen.title}
            </h1>
            <p className="mt-2 max-w-[760px] text-sm leading-[1.4] text-[#6c7377] md:text-base">
              {screen.description}
            </p>
          </div>
          <button
            onClick={() => load()}
            className="inline-flex items-center gap-2 rounded-full bg-[#7b5fe2] px-4 py-2 text-white transition-colors duration-200 hover:bg-[#5739c5] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#7b5fe2] focus-visible:ring-offset-2 motion-reduce:transition-none"
          >
            <Search className="h-4 w-4" />
            조회
          </button>
        </div>
        <div className="mt-4 grid gap-3 md:grid-cols-[1fr_auto_auto]">
          <input
            className="rounded-lg border border-[#c0c3c5] bg-white px-3 py-2 text-base text-[#333638] placeholder:text-[#959b9f] transition-colors duration-200 focus:border-[#7b5fe2] focus:outline-none focus:ring-2 focus:ring-[#7b5fe2]/30 motion-reduce:transition-none"
            placeholder="검색조건: ID, 명칭, 상태"
            value={query}
            onChange={(event) => setQuery(event.target.value)}
            onKeyDown={(event) => {
              if (event.key === "Enter") void load();
            }}
          />
          <button
            onClick={() => {
              setQuery("");
              void load("");
            }}
            className="rounded-full px-3 py-2 text-[#333638] transition-colors duration-200 hover:bg-[#f1ecff] hover:text-[#7b5fe2] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#7b5fe2] focus-visible:ring-offset-2 motion-reduce:transition-none"
          >
            초기화
          </button>
          <button
            onClick={save}
            className="rounded-full border border-[#7b5fe2] px-4 py-2 text-[#7b5fe2] transition-colors duration-200 hover:bg-[#f1ecff] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#7b5fe2] focus-visible:ring-offset-2 motion-reduce:transition-none"
          >
            {screen.ctaLabel}
          </button>
        </div>
      </div>

      <div className="mb-4 grid gap-4 md:grid-cols-3">
        <SummaryCard
          label="조회 건수"
          value={payload?.total ?? 0}
          helper="DB/API 응답 기준"
        />
        <SummaryCard
          label="화면 상태"
          value={state}
          helper="loading·empty·error·permission·success"
        />
        <SummaryCard label="권한" value={screen.roles} helper={screen.group} />
      </div>

      <div className="rounded-t-2xl bg-white p-4 pb-0 shadow-[0_8px_24px_rgba(123,95,226,0.12)] dark:bg-[#1a1a1a]">
        <div className="flex flex-wrap items-stretch gap-2">
          {["Latest", "Categories", "권한/이력", "첨부", "도움말"].map(
            (pill, index) => (
              <button
                key={pill}
                className={`relative min-h-[30px] rounded-lg px-3 py-[0.65em] text-sm transition-colors duration-200 hover:bg-[#f1ecff] hover:text-[#7b5fe2] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#7b5fe2] focus-visible:ring-offset-2 motion-reduce:transition-none ${index === 0 ? "text-[#7b5fe2] after:absolute after:bottom-0 after:left-0 after:right-0 after:h-[2px] after:bg-[#7b5fe2]" : "text-[#6c7377]"}`}
              >
                {pill}
              </button>
            ),
          )}
        </div>
      </div>
      <div className="rounded-b-2xl bg-white p-4 pt-0 shadow-[0_8px_24px_rgba(123,95,226,0.12)] dark:bg-[#1a1a1a]">
        <StateFeedback state={state} onRetry={() => load()} />
        {state === "success" && payload ? (
          <FeatureTable
            items={payload.items}
            selectedId={selected?.recordId}
            onSelect={setSelected}
          />
        ) : null}
      </div>

      <div className="mt-4 grid gap-4 lg:grid-cols-[minmax(0,1fr)_280px]">
        <DetailPanel
          selected={selected}
          reason={reason}
          setReason={setReason}
          save={save}
          setToast={setToast}
          canWrite={canWrite}
        />
        <WorkflowHelp screenId={screenId} />
      </div>
      {toast ? (
        <div className="fixed bottom-4 left-1/2 z-[700] max-w-[calc(100vw-2rem)] -translate-x-1/2 rounded-full bg-white px-5 py-3 text-sm shadow-lg transition-all duration-150 ease-out dark:bg-[#1a1a1a]">
          {toast}
        </div>
      ) : null}
    </>
  );
}

function FeatureTable({
  items,
  selectedId,
  onSelect,
}: {
  items: FeatureRecord[];
  selectedId?: number;
  onSelect: (item: FeatureRecord) => void;
}) {
  return (
    <div className="overflow-x-auto">
      <table className="w-full border-collapse">
        <thead className="text-xs font-medium text-[#959b9f] md:text-sm">
          <tr>
            <th className="py-3 pr-4 text-left">id/name/status</th>
            <th className="hidden w-28 text-center sm:table-cell">source</th>
            <th className="w-24 text-right md:text-center">updated_at</th>
            <th className="w-16 text-right">actions</th>
          </tr>
        </thead>
        <tbody>
          {items.map((item) => (
            <tr
              key={item.recordId}
              onClick={() => onSelect(item)}
              className={`cursor-pointer border-b border-[#e9ebec] transition-colors duration-200 last:border-b-0 hover:bg-[#f1ecff]/40 focus-visible:outline-none motion-reduce:transition-none ${selectedId === item.recordId ? "bg-[#f1ecff]/50 shadow-[-3px_0_0_#7b5fe2]" : ""}`}
              tabIndex={0}
            >
              <td className="py-5 pr-4 align-top">
                <div className="text-base font-normal leading-snug text-[#333638] transition-colors duration-200 hover:text-[#7b5fe2] md:text-[1.15rem] dark:text-white">
                  {item.title}
                </div>
                <div className="mt-1.5 flex flex-wrap items-center gap-x-2 gap-y-1 text-[0.87rem] leading-[1.4] text-[#959b9f]">
                  <span className="inline-flex items-center gap-1.5 text-xs font-medium text-[#333638]">
                    <span className="h-3 w-3 rounded-[3px] bg-[#7b5fe2]" />
                    {item.businessId}
                  </span>
                  <span className="rounded bg-[#f0edfc] px-1.5 py-0.5 text-xs text-[#7b5fe2]">
                    {item.status}
                  </span>
                  <span>{item.ownerName}</span>
                </div>
              </td>
              <td className="hidden text-center text-sm text-[#959b9f] sm:table-cell">
                {item.sourceId}
              </td>
              <td className="text-right text-sm text-[#959b9f] md:text-center">
                {new Date(item.updatedAt).toLocaleDateString("ko-KR")}
              </td>
              <td className="text-right">
                <button className="inline-flex h-9 w-9 items-center justify-center rounded-full text-[#7b5fe2] transition-colors duration-200 hover:bg-[#f1ecff]">
                  <MoreHorizontal className="h-4 w-4" />
                  <span className="sr-only">상세</span>
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function DetailPanel({
  selected,
  reason,
  setReason,
  save,
  setToast,
  canWrite,
}: {
  selected: FeatureRecord | null;
  reason: string;
  setReason: (value: string) => void;
  save: () => void;
  setToast: (value: string) => void;
  canWrite: boolean;
}) {
  return (
    <div className="rounded-2xl bg-white p-4 shadow-[0_8px_24px_rgba(123,95,226,0.12)] dark:bg-[#1a1a1a]">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <h2 className="font-bold text-[#333638] dark:text-white">
          상세 drawer: 기본정보 | 권한/이력 | 첨부
        </h2>
        <span className="inline-flex items-center gap-1 rounded-full bg-[#f0edfc] px-2 py-1 text-xs text-[#7b5fe2]">
          <Clock3 className="h-3 w-3" />
          실시간 API 데이터
        </span>
      </div>
      <div className="mt-3 rounded-lg bg-[#f8f7fc] p-3 text-sm text-[#6c7377]">
        {selected ? (
          <dl className="grid gap-3 md:grid-cols-2">
            <div>
              <dt className="text-xs text-[#959b9f]">업무 ID</dt>
              <dd className="font-semibold text-[#333638]">
                {selected.businessId}
              </dd>
            </div>
            <div>
              <dt className="text-xs text-[#959b9f]">상태</dt>
              <dd>{selected.status}</dd>
            </div>
            <div className="md:col-span-2">
              <dt className="text-xs text-[#959b9f]">명칭</dt>
              <dd className="font-semibold text-[#333638]">{selected.title}</dd>
            </div>
            <div>
              <dt className="text-xs text-[#959b9f]">담당자</dt>
              <dd>{selected.ownerName}</dd>
            </div>
            <div>
              <dt className="text-xs text-[#959b9f]">수정일</dt>
              <dd>{new Date(selected.updatedAt).toLocaleString("ko-KR")}</dd>
            </div>
          </dl>
        ) : (
          <div className="flex items-center gap-2">
            <FileText className="h-4 w-4 text-[#7b5fe2]" />
            목록에서 항목을 선택하세요.
          </div>
        )}
      </div>
      <label className="mt-3 block text-sm text-[#6c7377]">
        변경/삭제 사유
        <input
          value={reason}
          onChange={(event) => setReason(event.target.value)}
          className="mt-1 w-full rounded-lg border border-[#c0c3c5] px-3 py-2 transition-colors duration-200 focus:border-[#7b5fe2] focus:outline-none focus:ring-2 focus:ring-[#7b5fe2]/30"
        />
      </label>
      <div className="mt-3 flex flex-wrap gap-2">
        <button
          onClick={save}
          disabled={!canWrite}
          className="inline-flex items-center gap-2 rounded-full bg-[#7b5fe2] px-4 py-2 text-white transition-colors duration-200 hover:bg-[#5739c5] disabled:cursor-not-allowed disabled:bg-[#c0c3c5]"
        >
          <CheckCircle2 className="h-4 w-4" />
          저장
        </button>
        <button
          onClick={() =>
            setToast("확인: 삭제/중지는 사유 입력 후 서버에서 논리삭제됩니다.")
          }
          className="rounded-full bg-red-50 px-4 py-2 text-[#c80001] transition-colors duration-200 hover:bg-red-100"
        >
          삭제/중지
        </button>
        <button className="inline-flex items-center gap-2 rounded-full px-4 py-2 text-[#7b5fe2] transition-colors duration-200 hover:bg-[#f1ecff]">
          <History className="h-4 w-4" />
          이력보기
        </button>
        <button className="inline-flex items-center gap-2 rounded-full px-4 py-2 text-[#7b5fe2] transition-colors duration-200 hover:bg-[#f1ecff]">
          <Download className="h-4 w-4" />
          Excel
        </button>
      </div>
    </div>
  );
}

function WorkflowHelp({ screenId }: { screenId: ScreenId }) {
  const isExcel = screenId === "files-excel";
  return (
    <div className="rounded-2xl bg-[#f0edfc] p-4 text-sm text-[#6c7377] shadow-lg">
      <b className="text-[#333638]">도움말/정책 링크</b>
      <div className="mt-3 space-y-2">
        {(isExcel
          ? ["템플릿 다운로드", "업로드", "검증 결과", "오류 행 없을 때 반영"]
          : ["권한 재검증", "변경 사유 입력", "이력 보존", "서버 접근통제"]
        ).map((step, index) => (
          <div
            key={step}
            className="flex items-center gap-2 rounded-lg bg-white/70 px-3 py-2"
          >
            <span className="inline-flex h-6 w-6 items-center justify-center rounded-full bg-[#7b5fe2] text-xs font-bold text-white">
              {index + 1}
            </span>
            {step}
          </div>
        ))}
      </div>
      <p className="mt-3 flex items-start gap-2">
        <ShieldCheck className="mt-0.5 h-4 w-4 shrink-0 text-[#090]" />
        권한 없는 기능은 UI에서 숨기고 직접 API 요청은 서버에서 차단합니다.
      </p>
      {isExcel ? (
        <p className="mt-2 flex items-start gap-2">
          <UploadCloud className="mt-0.5 h-4 w-4 shrink-0 text-[#7b5fe2]" />
          오류 행이 있으면 전체 반영하지 않는 절차를 유지합니다.
        </p>
      ) : null}
    </div>
  );
}
