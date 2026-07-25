import { ChevronRight } from "lucide-react";
import { useEffect, useMemo, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { apiRequest } from "../api/client";
import { routes, UiRoute } from "../routes/routeRegistry";
import { DataStatePanel } from "./DataStatePanel";
import { DetailDrawer } from "./DetailDrawer";
import { SearchFilterCard } from "./SearchFilterCard";

type Row = Record<string, unknown>;
type PageData =
  | {
      operationId: string;
      items: Row[];
      state: "empty" | "success";
      page: number;
      size: number;
      totalElements: number;
    }
  | Record<string, unknown>;

export function ResourcePage({ route }: { route: UiRoute }) {
  const params = useParams();
  const [keyword, setKeyword] = useState("");
  const [requestId, setRequestId] = useState<string>();
  const [state, setState] = useState<
    "loading" | "empty" | "error" | "permission" | "success"
  >("loading");
  const [data, setData] = useState<PageData>();
  const [selected, setSelected] = useState<Row | null>(null);
  const [message, setMessage] = useState("");

  const fetchData = async () => {
    setState("loading");
    try {
      const apiPath = resolveApiPath(route.apiPath, params);
      const path =
        route.method === "GET"
          ? `${apiPath}${apiPath.includes("?") ? "&" : "?"}keyword=${encodeURIComponent(keyword)}`
          : apiPath;
      const envelope = await apiRequest<PageData>(
        path,
        route.method === "GET"
          ? {}
          : {
              method: route.method,
              body: JSON.stringify(defaultBody(route.operation, params)),
            },
      );
      setRequestId(envelope.requestId);
      setData(envelope.data);
      const items = Array.isArray((envelope.data as { items?: Row[] })?.items)
        ? (envelope.data as { items: Row[] }).items
        : envelope.data
          ? [envelope.data as Row]
          : [];
      setSelected(items[0] ?? null);
      setState(items.length === 0 ? "empty" : "success");
      setMessage("ApiResponse envelope와 canonical trace를 확인했습니다.");
    } catch (error) {
      const envelope = error as {
        requestId?: string;
        error?: { code: string; message: string };
      };
      setRequestId(envelope.requestId);
      setState(envelope.error?.code === "FORBIDDEN" ? "permission" : "error");
      setMessage(envelope.error?.message ?? "오류 응답을 확인해 주세요.");
    }
  };

  useEffect(() => {
    void fetchData();
  }, [route.route]);

  const rows = useMemo(() => {
    const items = (data as { items?: Row[] } | undefined)?.items;
    return Array.isArray(items) ? items : data ? [data as Row] : [];
  }, [data]);
  const columns = Array.from(
    new Set(
      rows.flatMap((row) =>
        Object.keys(row).filter((key) => !isSensitiveFileColumn(key)),
      ),
    ),
  ).slice(0, 6);
  const relatedRoutes = routes
    .filter(
      (item) =>
        item.section === route.section && item.screenId !== route.screenId,
    )
    .slice(0, 4);

  return (
    <div className="mx-auto max-w-[1110px]">
      <div className="mb-3 flex flex-wrap items-stretch gap-3">
        <div className="mr-auto flex flex-wrap gap-0">
          <span className="inline-flex h-[2.25rem] items-center rounded-[4px] bg-[#f1ecff] px-[0.65em] font-medium text-[#7b5fe2]">
            {route.screenId}
          </span>
          <span className="inline-flex h-[2.25rem] items-center rounded-[4px] px-[0.65em] text-[#6c7377]">
            {route.canonicalId}
          </span>
          <span className="inline-flex h-[2.25rem] items-center rounded-[4px] px-[0.65em] text-[#6c7377]">
            {route.method}
          </span>
        </div>
        <button
          disabled={route.method === "GET" || state === "loading"}
          onClick={fetchData}
          className="inline-flex items-center justify-center gap-2 rounded-[4px] bg-[#7b5fe2] px-3 py-2 text-base font-medium leading-[1.2] text-white transition-none hover:bg-[#6547d8] disabled:cursor-not-allowed disabled:opacity-60"
        >
          {route.method === "GET" ? "조회 전용" : "사유 확인 후 실행"}
        </button>
      </div>

      <section className="mb-3 border-b border-[#eaebec] pb-4">
        <div className="flex flex-wrap items-center gap-1 text-[0.8706rem] text-[#6c7377]">
          <span className="inline-flex items-center gap-1 text-[#4f5558]">
            <span
              className="h-2 w-2 rounded-full"
              style={{ backgroundColor: route.accent }}
            />
            {route.section}
          </span>
          <ChevronRight className="h-4 w-4 text-[#959ba0]" />
          <span>{route.role}</span>
        </div>
        <h1 className="mt-2 text-[2rem] font-normal leading-[1.2] text-[#333638] md:text-[2.296rem]">
          {route.title}
        </h1>
        <p className="mt-2 text-[0.8706rem] leading-[1.4] text-[#6c7377]">
          {route.operation}
        </p>
      </section>

      <div className="mb-3 flex flex-wrap items-stretch gap-3">
        {relatedRoutes.map((item) => (
          <Link
            key={item.screenId}
            to={item.navPath}
            className="inline-flex h-[2.25rem] items-center rounded-[4px] px-[0.65em] text-[#333638] transition-none hover:bg-[#f1ecff] hover:text-[#7b5fe2] focus:bg-[#f1ecff] focus:text-[#7b5fe2] focus:outline-none"
          >
            {item.title}
          </Link>
        ))}
      </div>

      <SearchFilterCard
        keyword={keyword}
        isMutating={state === "loading"}
        onKeywordChange={setKeyword}
        onSubmit={fetchData}
        onReset={() => {
          setKeyword("");
          void fetchData();
        }}
      />

      <DataStatePanel
        state={state}
        requestId={requestId}
        message={message}
        requiredRole={route.role}
        canonicalId={route.canonicalId}
        onRetry={fetchData}
      />

      <div className="overflow-x-auto">
        <table className="w-full border-collapse">
          <thead className="border-b border-[#eaebec] text-[0.8706rem] text-[#4f5558]">
            <tr>
              {(columns.length > 0
                ? columns
                : ["상태", "operation", "canonical_id"]
              ).map((column) => (
                <th
                  key={column}
                  className="px-1 py-2.5 text-left font-normal first:pl-6 last:pr-6"
                >
                  {column}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {rows.map((row, index) => (
              <tr
                tabIndex={0}
                onClick={() => setSelected(row)}
                key={String(row.id ?? row.fileId ?? row.executionId ?? index)}
                className="border-b border-[#eaebec] bg-white transition-none hover:bg-[#f9f9f9] focus:outline-none focus:shadow-[inset_3px_0_0_#7b5fe2]"
              >
                {columns.map((column, columnIndex) => (
                  <td
                    key={column}
                    className="align-middle px-1 py-5 first:pl-6 last:pr-6"
                  >
                    <Cell
                      value={row[column]}
                      accent={columnIndex === 0 ? route.accent : undefined}
                    />
                  </td>
                ))}
              </tr>
            ))}
            {state !== "loading" && rows.length === 0 && (
              <tr className="border-b border-[#eaebec] bg-white">
                <td
                  className="px-6 py-8 text-center text-[0.8706rem] text-[#6c7377]"
                  colSpan={Math.max(columns.length, 3)}
                >
                  표시할 행이 없습니다. 상단 상태 패널에서 재조회하거나 조건을
                  초기화하세요.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      <DetailDrawer
        selected={selected}
        fallback={{
          state,
          requestId,
          route: route.route,
          canonicalId: route.canonicalId,
        }}
      />
    </div>
  );
}

function Cell({ value, accent }: { value: unknown; accent?: string }) {
  if (Array.isArray(value)) {
    return (
      <span className="inline-flex flex-wrap items-center gap-1 text-[0.7579rem] text-[#6c7377]">
        {value.map((item) => (
          <span key={String(item)} className="hover:text-[#7b5fe2]">
            {String(item)}
          </span>
        ))}
      </span>
    );
  }
  if (typeof value === "boolean") {
    return (
      <span className="inline-flex min-w-[1.25rem] items-center justify-center rounded-full bg-[#7b5fe2] px-1.5 py-0.5 text-xs font-medium text-white">
        {value ? "예" : "아니오"}
      </span>
    );
  }
  return (
    <span className="inline-flex items-center gap-2 text-[#4f5558]">
      {accent && (
        <span
          className="h-2 w-2 rounded-full"
          style={{ backgroundColor: accent }}
        />
      )}
      {String(value ?? "-")}
    </span>
  );
}

function resolveApiPath(
  path: string,
  params: Record<string, string | undefined>,
) {
  return path.replace(/\{([^}]+)\}/g, (_, key: string) => params[key] ?? key);
}

function isSensitiveFileColumn(key: string) {
  const lowered = key.toLowerCase();
  return (
    lowered.includes("storage") ||
    lowered === "path" ||
    lowered.endsWith("path")
  );
}

function defaultBody(
  operation: string,
  params: Record<string, string | undefined>,
) {
  if (operation.includes("createExcelUpload")) {
    return { businessType: "COMMON", totalRows: 3, validRows: 3, errorRows: 0 };
  }
  if (operation.includes("deleteAttachment")) {
    return { fileId: params.fileId, reason: "사용자 확인 후 논리삭제" };
  }
  if (operation.includes("createBatchExecution")) {
    return { batchId: "COMMON-SYNC", reason: "수동 실행" };
  }
  if (operation.includes("createBatchRetry")) {
    return {
      executionId: params.executionId ?? "66666666-6666-6666-6666-666666666666",
      reason: "실패 건 재처리",
    };
  }
  return { active: false, reason: "상태 변경" };
}
