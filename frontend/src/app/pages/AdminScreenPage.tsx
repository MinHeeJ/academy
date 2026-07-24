import {
  AlertCircle,
  Check,
  Download,
  Loader2,
  Lock,
  RotateCcw,
  Save,
  Search,
} from "lucide-react";
import { useEffect, useMemo, useState } from "react";
import type { ReactNode } from "react";
import {
  getPaged,
  saveRecord,
  type ApiErrorDetails,
  type PagedResult,
} from "../../services/api";
import { screens, type ScreenConfig } from "../screens";
import {
  Badge,
  Button,
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
  FieldLabel,
  Input,
  Select,
  Skeleton,
  Textarea,
  cx,
} from "../components/ui";

type LoadState = "loading" | "success" | "empty" | "error" | "permission";

type AdminScreenPageProps = {
  route: string;
};

export function AdminScreenPage({ route }: AdminScreenPageProps) {
  const screen = useMemo(
    () => screens.find((item) => item.route === route) ?? screens[0],
    [route],
  );
  return <ScreenWorkspace key={screen.route} screen={screen} />;
}

function ScreenWorkspace({ screen }: { screen: ScreenConfig }) {
  const [keyword, setKeyword] = useState("");
  const [filter, setFilter] = useState("");
  const [state, setState] = useState<LoadState>("loading");
  const [result, setResult] = useState<PagedResult | null>(null);
  const [selected, setSelected] = useState<Record<string, unknown> | null>(
    null,
  );
  const [toast, setToast] = useState("");
  const [error, setError] = useState<ApiErrorDetails | null>(null);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [saving, setSaving] = useState(false);
  const [lastChangedAt, setLastChangedAt] = useState("");

  useEffect(() => {
    void load();
  }, [screen.route]);

  async function load() {
    setState("loading");
    setError(null);
    try {
      const data = await getPaged(screen.apiPath, keyword, filter);
      setResult(data);
      setSelected(data.items[0] ?? null);
      setState(data.items.length === 0 ? "empty" : "success");
    } catch (ex) {
      const details = normalizeError(ex, "조회 중 오류가 발생했습니다.");
      setError(details);
      setState(
        details.message.includes("권한") || details.code === "FORBIDDEN"
          ? "permission"
          : "error",
      );
    }
  }

  async function save() {
    const businessKey = String(
      selected?.businessKey ?? `${screen.route.split("/").pop()}-${Date.now()}`,
    );
    const body = {
      businessKey,
      title: selected?.title ?? screen.title,
      status: selected?.status ?? "ACTIVE",
      versionStatus: selected?.versionStatus ?? "DRAFT",
      changedReason: "화면 저장",
    };
    setSaving(true);
    try {
      const endpoint =
        screen.method === "PUT" && screen.route === "/admin/roles"
          ? `${screen.apiPath}/R01`
          : screen.apiPath;
      const method = screen.method ?? "POST";
      const saved = await saveRecord(endpoint, body, method);
      setToast("저장되었습니다.");
      setLastChangedAt(saved?.changedAt ?? new Date().toISOString());
      setConfirmOpen(false);
      await load();
    } catch (ex) {
      const details = normalizeError(ex, "저장 중 오류가 발생했습니다.");
      setToast(
        details.requestId
          ? `${details.message} (requestId: ${details.requestId})`
          : details.message,
      );
    } finally {
      setSaving(false);
    }
  }

  const statusTone =
    state === "success"
      ? "success"
      : state === "loading"
        ? "muted"
        : state === "empty"
          ? "warning"
          : "danger";

  return (
    <section className="flex flex-1 flex-col gap-4 sm:gap-6">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <div className="flex flex-wrap items-center gap-2">
            <Badge tone="muted">{screen.roles}</Badge>
            <Badge tone={statusTone}>{stateText(state)}</Badge>
            {lastChangedAt && (
              <span className="text-xs text-muted-foreground">
                최종 변경 {formatTimestamp(lastChangedAt)}
              </span>
            )}
          </div>
          <p className="mt-2 max-w-3xl text-sm text-muted-foreground">
            검색 조건, 목록, 상세 편집, 저장 확인 흐름을 한 화면에서 처리합니다.
            데이터는 {screen.apiPath} 상대 API에서 조회합니다.
          </p>
        </div>
        <Button variant="outline" size="sm" aria-label="엑셀 다운로드 준비중">
          <Download />
          엑셀 준비중
        </Button>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <MetricCard
          label="허용 역할"
          value={screen.roles}
          helper="직접 접근 시 권한 상태 표시"
        />
        <MetricCard
          label="목록 크기"
          value={`${result?.page.size ?? 20}건`}
          helper="20 / 50 / 100 기준"
        />
        <MetricCard
          label="전체 건수"
          value={`${result?.page.totalElements ?? 0}건`}
          helper="서버 페이지 응답 기준"
        />
        <MetricCard
          label="화면 상태"
          value={stateText(state)}
          helper="loading / empty / error 포함"
        />
      </div>

      <SearchPanel
        screen={screen}
        keyword={keyword}
        filter={filter}
        setKeyword={setKeyword}
        setFilter={setFilter}
        onSearch={load}
      />

      <Card className="overflow-hidden">
        <CardHeader className="flex flex-row items-start justify-between gap-3 pb-4">
          <div>
            <CardTitle>목록</CardTitle>
            <CardDescription>
              서버 조회 결과를 표시하며 행 hover, 선택, 수평 스크롤을
              지원합니다.
            </CardDescription>
          </div>
          <Badge tone="muted">
            page {result?.page.page ?? 0} /{" "}
            {Math.max(result?.page.totalPages ?? 0, 1)}
          </Badge>
        </CardHeader>
        <CardContent className="pt-0">
          <DataTableState
            state={state}
            screen={screen}
            result={result}
            selected={selected}
            error={error}
            onSelect={setSelected}
            onReset={() => {
              setKeyword("");
              setFilter("");
              void load();
            }}
          />
        </CardContent>
      </Card>

      <DetailEditor
        screen={screen}
        selected={selected}
        result={result}
        toast={toast}
        onCancel={() => setSelected(result?.items[0] ?? null)}
        onSave={() => setConfirmOpen(true)}
      />

      {confirmOpen && (
        <div
          className="fixed inset-0 z-50 grid place-items-center bg-black/35 p-4 backdrop-blur-sm"
          role="dialog"
          aria-modal="true"
          aria-labelledby="confirm-title"
        >
          <Card className="w-full max-w-md shadow-2xl">
            <CardHeader>
              <CardTitle id="confirm-title">변경사항을 저장할까요?</CardTitle>
              <CardDescription>
                저장 후 목록을 재조회하고 성공 시 변경 timestamp를 표시합니다.
              </CardDescription>
            </CardHeader>
            <CardContent className="flex justify-end gap-2 pt-0">
              <Button
                variant="outline"
                onClick={() => setConfirmOpen(false)}
                disabled={saving}
              >
                취소
              </Button>
              <Button onClick={save} disabled={saving}>
                {saving ? <Loader2 className="animate-spin" /> : <Save />} 저장
              </Button>
            </CardContent>
          </Card>
        </div>
      )}
    </section>
  );
}

function MetricCard({
  label,
  value,
  helper,
}: {
  label: string;
  value: string;
  helper: string;
}) {
  return (
    <Card className="gap-4 transition-all duration-200 hover:-translate-y-0.5 hover:shadow-md">
      <CardHeader className="pb-2">
        <CardTitle className="text-sm font-medium text-muted-foreground">
          {label}
        </CardTitle>
      </CardHeader>
      <CardContent className="pt-0">
        <div className="text-2xl font-bold tracking-tight">{value}</div>
        <p className="mt-1 text-xs text-muted-foreground">{helper}</p>
      </CardContent>
    </Card>
  );
}

function SearchPanel({
  screen,
  keyword,
  filter,
  setKeyword,
  setFilter,
  onSearch,
}: {
  screen: ScreenConfig;
  keyword: string;
  filter: string;
  setKeyword: (value: string) => void;
  setFilter: (value: string) => void;
  onSearch: () => void;
}) {
  const fields = screen.filters.length > 0 ? screen.filters : ["키워드"];
  return (
    <Card>
      <CardHeader className="pb-4">
        <CardTitle className="flex items-center gap-2">
          <Search className="size-4" /> 검색 조건
        </CardTitle>
        <CardDescription>
          검색어와 선택 필터는 값이 있을 때만 API query에 포함됩니다.
        </CardDescription>
      </CardHeader>
      <CardContent className="pt-0">
        <div className="grid gap-3 md:grid-cols-2 xl:grid-cols-4">
          {fields.map((field) => {
            const isKeyword = isKeywordField(field);
            return (
              <label key={field}>
                <FieldLabel required={field.includes("*")}>
                  {field.replace("*", "")}
                </FieldLabel>
                <Input
                  value={isKeyword ? keyword : filter}
                  onChange={(event) =>
                    isKeyword
                      ? setKeyword(event.target.value)
                      : setFilter(event.target.value)
                  }
                  placeholder={`${field.replace("*", "")} 입력`}
                />
              </label>
            );
          })}
        </div>
        <div className="mt-4 flex flex-wrap gap-2">
          <Button onClick={onSearch}>
            <Search /> 검색
          </Button>
          <Button
            variant="outline"
            onClick={() => {
              setKeyword("");
              setFilter("");
              window.setTimeout(onSearch, 0);
            }}
          >
            <RotateCcw /> 초기화
          </Button>
        </div>
      </CardContent>
    </Card>
  );
}

function DataTableState({
  state,
  screen,
  result,
  selected,
  error,
  onSelect,
  onReset,
}: {
  state: LoadState;
  screen: ScreenConfig;
  result: PagedResult | null;
  selected: Record<string, unknown> | null;
  error: ApiErrorDetails | null;
  onSelect: (value: Record<string, unknown>) => void;
  onReset: () => void;
}) {
  if (state === "loading") {
    return (
      <div className="space-y-2 rounded-md border border-border p-4">
        {Array.from({ length: 6 }).map((_, index) => (
          <Skeleton key={index} className="h-10 w-full" />
        ))}
      </div>
    );
  }
  if (state === "empty") {
    return (
      <StateBox
        title="조회 결과가 없습니다"
        description="검색 조건을 유지한 상태에서 결과가 비어 있습니다. 조건을 초기화하거나 다른 키워드로 조회하세요."
        action={
          <Button variant="outline" size="sm" onClick={onReset}>
            <RotateCcw /> 조건 초기화
          </Button>
        }
      />
    );
  }
  if (state === "permission") {
    return (
      <StateBox
        tone="danger"
        icon={<Lock className="size-8" />}
        title="403 Permission Denied"
        description="권한이 없어 화면을 표시할 수 없습니다. 관리자에게 역할 부여 상태를 확인하세요."
        detail={error?.requestId ? `requestId: ${error.requestId}` : undefined}
      />
    );
  }
  if (state === "error") {
    return (
      <StateBox
        tone="danger"
        title="데이터 조회 오류"
        description={error?.message ?? "조회 중 오류가 발생했습니다."}
        detail={error?.requestId ? `requestId: ${error.requestId}` : undefined}
      />
    );
  }
  return (
    <div className="overflow-hidden rounded-md border border-border">
      <div className="overflow-x-auto">
        <table className="w-full min-w-[840px] caption-bottom text-sm">
          <thead className="bg-muted/70">
            <tr className="border-b border-border">
              <th className="h-10 w-16 px-3 text-left align-middle text-xs font-semibold text-muted-foreground">
                선택
              </th>
              {screen.columns.map((column) => (
                <th
                  className="h-10 px-3 text-left align-middle text-xs font-semibold text-muted-foreground"
                  key={column}
                >
                  {column}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {result?.items.map((item, index) => {
              const isSelected = selected === item;
              return (
                <tr
                  className={cx(
                    "border-b border-border transition-colors duration-150 hover:bg-muted/50",
                    isSelected && "bg-muted",
                  )}
                  key={String(item.id ?? item.businessKey ?? index)}
                  onClick={() => onSelect(item)}
                >
                  <td className="p-3 align-middle">
                    <input
                      className="size-4 accent-primary"
                      type="radio"
                      checked={isSelected}
                      onChange={() => onSelect(item)}
                      aria-label={`${index + 1}번째 행 선택`}
                    />
                  </td>
                  {screen.columns.map((column) => (
                    <td
                      className="max-w-64 truncate p-3 align-middle"
                      key={column}
                    >
                      {renderCell(item, column)}
                    </td>
                  ))}
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
      <div className="flex flex-col gap-3 px-3 py-3 text-sm text-muted-foreground sm:flex-row sm:items-center sm:justify-between">
        <span>총 {result?.page.totalElements ?? 0}건</span>
        <div className="flex items-center gap-2">
          <span>페이지 크기</span>
          <Badge tone="muted">20</Badge>
          <Badge tone="muted">50</Badge>
          <Badge tone="muted">100</Badge>
        </div>
      </div>
    </div>
  );
}

function DetailEditor({
  screen,
  selected,
  result,
  toast,
  onCancel,
  onSave,
}: {
  screen: ScreenConfig;
  selected: Record<string, unknown> | null;
  result: PagedResult | null;
  toast: string;
  onCancel: () => void;
  onSave: () => void;
}) {
  return (
    <Card>
      <CardHeader className="pb-4">
        <CardTitle className="flex items-center gap-2">
          <Check className="size-4" /> 상세 / 편집
        </CardTitle>
        <CardDescription>
          필수 항목과 변경사유를 명확히 표시합니다. 저장 전 확인 모달을
          거칩니다.
        </CardDescription>
      </CardHeader>
      <CardContent className="pt-0">
        <div className="grid gap-3 md:grid-cols-2 xl:grid-cols-4">
          {screen.fields.map((field) => {
            const required = field.includes("*");
            const clean = field.replace("*", "");
            return (
              <label
                className={
                  field.includes("사유") ||
                  field.includes("목적") ||
                  field.includes("설명")
                    ? "md:col-span-2"
                    : undefined
                }
                key={field}
              >
                <FieldLabel required={required}>{clean}</FieldLabel>
                {field.includes("사유") ||
                field.includes("목적") ||
                field.includes("설명") ? (
                  <Textarea
                    key={`${screen.route}-${field}-${String(selected?.id ?? selected?.businessKey ?? "none")}`}
                    defaultValue={String(selected?.[fieldKey(field)] ?? "")}
                    placeholder={`${clean} 입력`}
                  />
                ) : field.includes("여부") ? (
                  <Select
                    key={`${screen.route}-${field}-${String(selected?.id ?? selected?.businessKey ?? "none")}`}
                    defaultValue={String(
                      selected?.[fieldKey(field)] ?? "ACTIVE",
                    )}
                  >
                    <option>사용</option>
                    <option>미사용</option>
                  </Select>
                ) : (
                  <Input
                    key={`${screen.route}-${field}-${String(selected?.id ?? selected?.businessKey ?? "none")}`}
                    defaultValue={String(selected?.[fieldKey(field)] ?? "")}
                    placeholder={`${clean} 입력`}
                  />
                )}
              </label>
            );
          })}
        </div>
        <div className="mt-4 flex flex-wrap items-center gap-2">
          <Button onClick={onSave} disabled={!result}>
            <Save /> 저장
          </Button>
          <Button variant="outline" onClick={onCancel}>
            취소
          </Button>
          {toast && (
            <span className="rounded-md border border-border bg-muted px-3 py-2 text-sm font-semibold text-foreground">
              {toast}
            </span>
          )}
        </div>
      </CardContent>
    </Card>
  );
}

function StateBox({
  title,
  description,
  detail,
  action,
  tone = "normal",
  icon,
}: {
  title: string;
  description: string;
  detail?: string;
  action?: ReactNode;
  tone?: "normal" | "danger";
  icon?: ReactNode;
}) {
  return (
    <div
      className={cx(
        "flex min-h-64 flex-col items-center justify-center rounded-md border border-dashed p-8 text-center",
        tone === "danger"
          ? "border-destructive/30 bg-red-50/50 text-red-950"
          : "border-border bg-muted/30",
      )}
    >
      <div
        className={cx(
          "mb-3 grid size-12 place-items-center rounded-full",
          tone === "danger"
            ? "bg-red-100 text-red-700"
            : "bg-background text-muted-foreground",
        )}
      >
        {icon ?? <AlertCircle className="size-8" />}
      </div>
      <h3 className="text-base font-semibold">{title}</h3>
      <p className="mt-1 max-w-lg text-sm text-muted-foreground">
        {description}
      </p>
      {detail && (
        <p className="mt-2 rounded-md bg-background px-2 py-1 font-mono text-xs text-muted-foreground">
          {detail}
        </p>
      )}
      {action && <div className="mt-4">{action}</div>}
    </div>
  );
}

function normalizeError(ex: unknown, fallback: string): ApiErrorDetails {
  if (ex instanceof Error) {
    const maybe = ex as Error & { details?: ApiErrorDetails };
    return maybe.details ?? { message: ex.message || fallback };
  }
  return { message: fallback };
}

function stateText(state: LoadState) {
  const labels: Record<LoadState, string> = {
    loading: "조회중",
    success: "정상",
    empty: "빈 결과",
    error: "오류",
    permission: "권한없음",
  };
  return labels[state];
}

function isKeywordField(field: string) {
  return (
    field === "키워드" ||
    field.includes("명") ||
    field.includes("사용자") ||
    field.includes("코드")
  );
}

function fieldKey(field: string) {
  return field.replace("*", "").replace(/\s/g, "");
}

function renderCell(item: Record<string, unknown>, column: string) {
  const raw = cellValue(item, column);
  const normalized = raw.toUpperCase();
  if (
    ["ACTIVE", "사용", "CONFIRMED", "정상"].includes(normalized) ||
    raw === "사용"
  )
    return <Badge tone="success">{raw}</Badge>;
  if (["DRAFT", "대기", "진행중"].includes(normalized))
    return <Badge tone="warning">{raw}</Badge>;
  if (
    ["INACTIVE", "미사용", "DISCARDED", "오류"].includes(normalized) ||
    raw === "미사용"
  )
    return <Badge tone="danger">{raw}</Badge>;
  return raw;
}

function cellValue(item: Record<string, unknown>, column: string) {
  const keys = [
    column,
    column.replace(/\s/g, ""),
    "title",
    "businessKey",
    "status",
  ];
  const value = keys
    .map((key) => item[key])
    .find(
      (candidate) =>
        candidate !== undefined && candidate !== null && candidate !== "",
    );
  if (typeof value === "boolean") return value ? "사용" : "미사용";
  return String(value ?? "-");
}

function formatTimestamp(value: string) {
  try {
    return new Intl.DateTimeFormat("ko-KR", {
      dateStyle: "short",
      timeStyle: "short",
    }).format(new Date(value));
  } catch {
    return value;
  }
}
