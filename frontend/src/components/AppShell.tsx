import { NavLink, Outlet, useLocation, useNavigate } from "react-router-dom";
import { appRoutes } from "../routes";

const groupHints: Record<string, string> = {
  "시스템 관리": "사용자·조직·권한·환경설정",
  "파일·데이터 관리": "첨부파일·엑셀 업로드/다운로드",
  "보안·감사 관리": "개인정보·접속현황·감사로그",
  "시스템 운영 관리": "배치 정의·실행·결과",
};

const groupIcons: Record<string, string> = {
  "시스템 관리": "⌘",
  "파일·데이터 관리": "⇪",
  "보안·감사 관리": "◈",
  "시스템 운영 관리": "◎",
};

const groups = Array.from(new Set(appRoutes.map((route) => route.group)));

export function AppShell() {
  const location = useLocation();
  const navigate = useNavigate();
  const activeRoute = appRoutes.find(
    (route) => route.path === location.pathname,
  );

  return (
    <div className="min-h-svh bg-slate-100 text-slate-950">
      <div className="grid min-h-svh grid-cols-1 md:grid-cols-[18rem_1fr]">
        <aside className="border-r border-slate-200 bg-white md:sticky md:top-0 md:h-svh">
          <div className="flex h-16 items-center gap-3 border-b border-slate-200 px-4">
            <div className="grid h-9 w-9 place-items-center rounded-lg bg-academy-navy text-sm font-bold text-white shadow-sm">
              KN
            </div>
            <div className="min-w-0">
              <p className="truncate text-sm font-semibold leading-5">
                교수업적평가시스템
              </p>
              <p className="truncate text-xs text-slate-500">
                Common Admin Console
              </p>
            </div>
          </div>
          <nav className="no-scrollbar h-[calc(100svh-8rem)] space-y-5 overflow-y-auto p-3">
            {groups.map((group) => (
              <section key={group}>
                <div className="mb-2 px-2">
                  <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wide text-slate-500">
                    <span className="grid h-5 w-5 place-items-center rounded-md bg-slate-100 text-slate-600">
                      {groupIcons[group]}
                    </span>
                    {group}
                  </div>
                  <p className="mt-1 text-xs text-slate-400">
                    {groupHints[group]}
                  </p>
                </div>
                <div className="space-y-1">
                  {appRoutes
                    .filter((route) => route.group === group)
                    .map((route) => (
                      <NavLink
                        key={route.path}
                        to={route.path}
                        className={({ isActive }) =>
                          `group flex items-center justify-between rounded-md px-3 py-2 text-sm transition-all duration-200 ${
                            isActive
                              ? "bg-academy-navy text-white shadow-sm"
                              : "text-slate-600 hover:bg-slate-100 hover:text-slate-950"
                          }`
                        }
                      >
                        <span className="truncate">
                          {route.title.replace(" ", "\u200b ")}
                        </span>
                        <span className="ml-2 text-[10px] opacity-60 transition-transform duration-200 group-hover:translate-x-0.5">
                          →
                        </span>
                      </NavLink>
                    ))}
                </div>
              </section>
            ))}
          </nav>
          <div className="border-t border-slate-200 p-3">
            <div className="rounded-xl border bg-slate-50 p-3">
              <p className="text-sm font-medium">admin</p>
              <p className="text-xs text-slate-500">R09 · 시스템관리자</p>
            </div>
          </div>
        </aside>
        <div className="min-w-0">
          <header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-slate-200 bg-white/90 px-4 shadow-sm backdrop-blur md:px-6">
            <div className="min-w-0">
              <p className="text-xs text-slate-500">
                Breadcrumb &gt; {activeRoute?.group ?? "메뉴"}
              </p>
              <h1 className="truncate text-base font-semibold tracking-tight md:text-lg">
                현재 화면 · {activeRoute?.title ?? "공통 관리"}
              </h1>
            </div>
            <div className="flex items-center gap-2">
              <div className="hidden rounded-md border bg-white px-3 py-1.5 text-sm text-slate-500 shadow-xs sm:block">
                /api 상대경로
              </div>
              <button
                className="rounded-md border bg-white px-3 py-1.5 text-sm font-medium text-slate-700 shadow-xs transition-all duration-200 hover:bg-slate-50 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-academy-blue/40"
                onClick={() => {
                  localStorage.removeItem("academy.authenticated");
                  navigate("/login", { replace: true });
                }}
              >
                로그아웃
              </button>
            </div>
          </header>
          <main className="mx-auto w-full max-w-7xl px-4 py-6 md:px-6">
            <Outlet />
          </main>
        </div>
      </div>
    </div>
  );
}
