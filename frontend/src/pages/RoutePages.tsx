import { useEffect, useMemo, useState } from "react";
import {
  FileUp,
  MessageSquarePlus,
  Shield,
  Sparkles,
  TableProperties,
} from "lucide-react";
import {
  createExcelUpload,
  createFile,
  fetchList,
  patchCodeUsage,
  type GenericList,
} from "../api";
import { routeContracts, type RouteContract } from "../contracts";
import {
  Badge,
  PrimaryButton,
  SecondaryButton,
  SkeletonTable,
  StateGuideItem,
  StatePanel,
  type UiStateName,
} from "../components/ui";

type Row = Record<string, unknown>;

function valueOf(row: Row, key: string): string {
  const payload = row.payload as Record<string, unknown> | undefined;
  const normalized = key.toLowerCase().replace(/ /g, "");
  const candidates = [
    key,
    normalized,
    key.replace(/ /g, ""),
    "businessKey",
    "title",
    "status",
  ];
  for (const candidate of candidates) {
    const direct = row[candidate];
    if (direct !== undefined && direct !== null)
      return Array.isArray(direct) ? direct.join(", ") : String(direct);
    const nested = payload?.[candidate];
    if (nested !== undefined && nested !== null)
      return Array.isArray(nested) ? nested.join(", ") : String(nested);
  }
  return String(row.title ?? row.businessKey ?? row.id ?? "-");
}

function categoryColor(index: number) {
  return ["#00AEEF", "#ED207B", "#12A89D", "#997E7E", "#e45735", "#7b5fe2"][
    index % 6
  ];
}

function stateLabel(state: UiStateName) {
  return {
    loading: "Loading",
    empty: "Empty",
    error: "Error",
    "permission-denied": "Permission",
    success: "Success",
  }[state];
}

export function RoutePage({ contract }: { contract: RouteContract }) {
  const [filter, setFilter] = useState("");
  const [state, setState] = useState<UiStateName>("loading");
  const [list, setList] = useState<GenericList>({
    items: [],
    page: 0,
    total: 0,
  });
  const [error, setError] = useState("");
  const [selected, setSelected] = useState<Row | null>(null);
  const [actionResult, setActionResult] = useState<Row | null>(null);
  const [activeTab, setActiveTab] = useState<"list" | "detail" | "states">(
    "list",
  );

  useEffect(() => {
    let cancelled = false;
    setState("loading");
    setActionResult(null);
    fetchList(contract, filter)
      .then((response) => {
        if (cancelled) return;
        setList(response.data);
        setSelected(response.data.items[0] ?? null);
        setState(response.data.items.length === 0 ? "empty" : "success");
      })
      .catch((reason) => {
        if (cancelled) return;
        setError(reason?.error?.message ?? "데이터를 불러오지 못했습니다.");
        setState(
          reason?.error?.code === "FORBIDDEN" ? "permission-denied" : "error",
        );
      });
    return () => {
      cancelled = true;
    };
  }, [contract, filter]);

  const stats = useMemo(
    () => [
      {
        label: "등록 route",
        value: routeContracts.length,
        icon: TableProperties,
      },
      { label: "현재 요구사항", value: "연결됨", icon: Shield },
      { label: "UI states", value: "5개", icon: Sparkles },
    ],
    [contract.canonicalId],
  );

  async function runPrimaryAction() {
    try {
      if (contract.operationId === "updateCodeUsage")
        setActionResult(
          (await patchCodeUsage("PROCESS_STATUS.SUBMITTED")).data,
        );
      else if (contract.operationId === "createExcelUpload")
        setActionResult((await createExcelUpload()).data);
      else if (contract.operationId === "createFile")
        setActionResult((await createFile()).data);
      else
        setActionResult({
          안내: "현재 OpenAPI 계약은 조회 중심입니다. 저장/삭제 API가 없어 preview만 제공합니다.",
          operationId: contract.operationId,
        });
      setActiveTab("detail");
    } catch (reason: any) {
      setError(reason?.error?.message ?? "작업 실패");
      setState("error");
    }
  }

  return (
    <>
      <section className="pb-8 pt-2 text-center">
        <div className="mx-auto mb-4 inline-flex items-center gap-2 rounded-full bg-white px-4 py-2 text-sm text-[#6d7377] shadow-card">
          <span className="size-2 rounded-full bg-[#7b5fe2]" />
          Admin / {contract.menuGroup}
        </div>
        <h1 className="text-4xl font-semibold leading-tight text-[#333638]">
          {contract.title}
        </h1>
        <p className="mx-auto mt-4 max-w-2xl text-base leading-6 text-[#6d7377]">
          {contract.operationId} / {contract.apiPath} · {contract.canonicalId} ·
          source_id: {contract.sourceId ?? "null"}
        </p>
      </section>

      <section className="mb-4 grid gap-3 md:grid-cols-3">
        {stats.map((stat) => (
          <div
            key={stat.label}
            className="rounded-[16px] bg-white p-4 shadow-card transition-shadow duration-300 ease-in-out hover:shadow-hover motion-reduce:transition-none"
          >
            <stat.icon className="mb-2 text-[#7b5fe2]" size={20} />
            <div className="text-sm text-[#959b9f]">{stat.label}</div>
            <div className="mt-1 text-lg font-bold text-[#333638]">
              {stat.value}
            </div>
          </div>
        ))}
      </section>

      <section className="rounded-t-[16px] bg-white p-4 pb-0 shadow-card">
        <div className="flex flex-wrap items-stretch gap-3">
          {(["list", "detail", "states"] as const).map((tab) => (
            <button
              key={tab}
              onClick={() => setActiveTab(tab)}
              className={`border-b-2 px-0 py-3 text-base transition-colors duration-150 hover:text-[#7b5fe2] ${activeTab === tab ? "border-[#7b5fe2] text-[#7b5fe2]" : "border-transparent text-[#333638]"}`}
            >
              {tab === "list"
                ? stateLabel(state)
                : tab === "detail"
                  ? "Detail"
                  : "States"}
            </button>
          ))}
          <div className="ml-auto flex flex-wrap items-center gap-2">
            {contract.searchFields.map((field) => (
              <input
                key={field}
                className="h-10 rounded-[8px] border border-[#d4d7d9] bg-white px-3 text-sm text-[#333638] placeholder:text-[#959b9f] focus:border-[#7b5fe2] focus:outline-none"
                placeholder={field}
                onChange={(event) => setFilter(event.target.value)}
              />
            ))}
            <SecondaryButton onClick={() => setFilter("")}>
              조건 초기화
            </SecondaryButton>
            <PrimaryButton
              onClick={runPrimaryAction}
              disabled={state === "loading"}
            >
              <FileUp size={16} />
              {contract.operationId.startsWith("create") ||
              contract.operationId.startsWith("update")
                ? "실행"
                : "Preview"}
            </PrimaryButton>
          </div>
        </div>
      </section>

      <section className="rounded-b-[16px] bg-white p-4 pt-0 shadow-card">
        {activeTab === "list" ? (
          <ResourceStateView
            contract={contract}
            rows={list.items}
            state={state}
            error={error}
            selected={selected}
            setSelected={setSelected}
            resetFilter={() => setFilter("")}
          />
        ) : null}
        {activeTab === "detail" ? (
          <DetailPanel
            contract={contract}
            selected={actionResult ?? selected}
          />
        ) : null}
        {activeTab === "states" ? <StateCatalog current={state} /> : null}
      </section>

      <section className="mt-6 grid gap-6 lg:grid-cols-[minmax(0,1fr)_18rem]">
        <div className="rounded-[16px] bg-white p-4 shadow-card">
          <h2 className="mb-3 text-xl font-semibold text-[#333638]">
            상세 / 감사 trace
          </h2>
          <div className="flex flex-wrap gap-2 text-sm">
            <Badge>canonical trace 연결</Badge>
            <Badge>source trace 연결</Badge>
            <Badge>{contract.operationId}</Badge>
            <Badge>{contract.entityName}</Badge>
          </div>
          <pre className="mt-4 max-h-72 overflow-auto rounded-[8px] border border-[#eaebec] bg-[#f8f9f9] p-4 text-sm text-[#333638]">
            {JSON.stringify(
              actionResult ??
                selected ?? { 안내: "행을 선택하면 상세가 표시됩니다." },
              null,
              2,
            )}
          </pre>
          <p className="mt-3 text-sm leading-6 text-[#6d7377]">
            OpenAPI에 없는 저장/삭제는 실제 호출하지 않고 disabled/preview로
            표시합니다. 파일 화면은 storage path/key를 렌더링하지 않습니다.
          </p>
        </div>
        <div className="rounded-[16px] bg-white p-4 shadow-card">
          <h2 className="mb-3 text-xl font-semibold text-[#333638]">
            상태 가이드
          </h2>
          {(
            [
              "loading",
              "empty",
              "error",
              "permission-denied",
              "success",
            ] as UiStateName[]
          ).map((name) => (
            <StateGuideItem key={name} name={name} active={state === name} />
          ))}
        </div>
      </section>
    </>
  );
}

function ResourceStateView({
  contract,
  rows,
  state,
  error,
  selected,
  setSelected,
  resetFilter,
}: {
  contract: RouteContract;
  rows: Row[];
  state: UiStateName;
  error: string;
  selected: Row | null;
  setSelected: (row: Row) => void;
  resetFilter: () => void;
}) {
  if (state === "loading")
    return <SkeletonTable columns={Math.max(contract.columns.length, 3)} />;
  if (state === "empty")
    return (
      <StatePanel
        state="empty"
        title="조건에 맞는 데이터가 없습니다."
        description="조건을 초기화하거나 다른 검색어를 입력하세요. 도움말 화면에서 검색 가능한 필드와 표준 문구를 확인할 수 있습니다."
        action={
          <SecondaryButton onClick={resetFilter}>조건 초기화</SecondaryButton>
        }
      />
    );
  if (state === "permission-denied")
    return (
      <StatePanel
        state="permission-denied"
        title="권한이 없습니다."
        description={`route guard와 API 403을 동일하게 표시합니다. ${error}`}
      />
    );
  if (state === "error")
    return (
      <StatePanel
        state="error"
        title="오류가 발생했습니다."
        description={error}
      />
    );
  return (
    <DataTable
      contract={contract}
      rows={rows}
      selected={selected}
      setSelected={setSelected}
    />
  );
}

function DataTable({
  contract,
  rows,
  selected,
  setSelected,
}: {
  contract: RouteContract;
  rows: Row[];
  selected: Row | null;
  setSelected: (row: Row) => void;
}) {
  return (
    <div className="overflow-x-auto">
      <table className="w-full border-collapse table-fixed md:table-auto">
        <thead>
          <tr>
            {contract.columns.map((column) => (
              <th
                key={column}
                className="border-b border-[#eaebec] px-3 py-3 text-left text-base font-normal text-[#959b9f]"
              >
                {column}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((row, index) => {
            const active = selected === row;
            return (
              <tr
                key={String(row.id ?? index)}
                onClick={() => setSelected(row)}
                tabIndex={0}
                className={`cursor-pointer border-b border-[#eaebec] transition-shadow duration-150 focus-visible:outline-none focus-visible:shadow-[-3px_0_0_#7b5fe2] ${active ? "shadow-[-3px_0_0_#7b5fe2]" : "hover:shadow-[-3px_0_0_#7b5fe2]"}`}
              >
                {contract.columns.map((column, cellIndex) => (
                  <td
                    key={column}
                    className="px-3 py-3 align-top text-sm text-[#333638]"
                  >
                    <div className="flex min-w-[7rem] items-start gap-2">
                      {cellIndex === 0 ? (
                        <span
                          className="mt-1 size-2 shrink-0 rounded-full"
                          style={{ backgroundColor: categoryColor(index) }}
                        />
                      ) : null}
                      <span
                        className={
                          cellIndex === 0
                            ? "font-medium hover:text-[#7b5fe2]"
                            : "text-[#6d7377]"
                        }
                      >
                        {valueOf(row, column)}
                      </span>
                    </div>
                  </td>
                ))}
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}

function DetailPanel({
  contract,
  selected,
}: {
  contract: RouteContract;
  selected: Row | null;
}) {
  return (
    <div className="grid gap-6 py-5 lg:grid-cols-[minmax(0,1fr)_9rem]">
      <article className="min-w-0">
        <div className="mb-5 flex flex-wrap items-center gap-2">
          <Badge>{contract.menuGroup}</Badge>
          <Badge tone="neutral">API 계약</Badge>
        </div>
        <h2 className="text-3xl font-normal leading-tight text-[#333638]">
          {contract.title} 상세 검토
        </h2>
        <p className="mt-3 text-base leading-6 text-[#6d7377]">
          Discourse topic detail의 title metadata, post stream, action rhythm을
          관리 화면 상세 패널로 변환했습니다.
        </p>
        <div className="mt-6 grid gap-3 md:grid-cols-[45px_minmax(0,690px)]">
          <div className="flex size-[45px] items-center justify-center rounded-full bg-[#7b5fe2] font-bold text-white">
            R09
          </div>
          <div className="rounded-[16px] border border-[#eaebec] bg-white p-4">
            <div className="mb-4 flex flex-wrap items-center gap-2 text-sm text-[#959b9f]">
              <strong className="text-[#333638]">시스템 관리자</strong>
              <span>audit trace</span>
              <span className="ml-auto">현재 화면 계약</span>
            </div>
            <pre className="max-h-72 overflow-auto rounded-[8px] bg-[#f8f9f9] p-4 text-sm leading-6 text-[#333638]">
              {JSON.stringify(
                selected ?? { 안내: "목록 행을 선택하세요." },
                null,
                2,
              )}
            </pre>
            <div className="mt-4 flex flex-wrap gap-2">
              <SecondaryButton>공유</SecondaryButton>
              <SecondaryButton>북마크</SecondaryButton>
              <PrimaryButton>
                <MessageSquarePlus size={16} />
                감사 사유 입력
              </PrimaryButton>
            </div>
          </div>
        </div>
      </article>
      <aside className="hidden lg:block">
        <div className="sticky top-20 rounded-[16px] bg-[#f8f7fc] p-4 text-sm text-[#6d7377]">
          <div className="mb-3 h-32 rounded-full border-l-4 border-[#7b5fe2] pl-4 text-[#7b5fe2]">
            1 / 1<br />
            현재 상세
          </div>
          <div>{contract.operationId}</div>
        </div>
      </aside>
    </div>
  );
}

function StateCatalog({ current }: { current: UiStateName }) {
  return (
    <div className="grid gap-3 py-5 md:grid-cols-2">
      {(
        [
          "loading",
          "empty",
          "error",
          "permission-denied",
          "success",
        ] as UiStateName[]
      ).map((name) => (
        <div
          key={name}
          className={`rounded-[16px] border p-4 transition-shadow duration-300 hover:shadow-hover ${current === name ? "border-[#7b5fe2] bg-[#f1ecff]" : "border-[#eaebec] bg-white"}`}
        >
          <div className="mb-2 flex items-center justify-between">
            <h3 className="text-lg font-bold text-[#333638]">{name}</h3>
            {current === name ? <Badge>현재 상태</Badge> : null}
          </div>
          <p className="text-sm leading-6 text-[#6d7377]">
            loading skeleton, empty panel, error banner, permission-denied 403
            panel, success list/detail tabs를 모든 화면에서 동일 패턴으로
            제공합니다.
          </p>
        </div>
      ))}
    </div>
  );
}
