import { HelpCircle, Menu, Search, ShieldCheck, X } from "lucide-react";
import { useState } from "react";
import { NavLink, Outlet } from "react-router-dom";
import { routes } from "../routes/routeRegistry";

export function AppShell() {
  const [menuOpen, setMenuOpen] = useState(false);
  const grouped = routes.reduce<Record<string, typeof routes>>((acc, route) => {
    acc[route.section] = acc[route.section] ?? [];
    acc[route.section].push(route);
    return acc;
  }, {});

  return (
    <div className="min-h-screen bg-white text-base leading-[1.4] text-[#333638]">
      <header className="sticky top-0 z-[1000] flex h-[3.25em] w-full flex-col items-center bg-white shadow-[0_0_0_1px_#eaebec] transition-[background,box-shadow] duration-150 ease-in-out md:h-[4em]">
        <div className="box-border h-full w-full max-w-[1110px] px-[0.67em]">
          <div className="flex h-full items-center justify-between">
            <NavLink
              to={routes[0].navPath}
              className="flex h-full min-w-[2.4em] items-center overflow-hidden text-[#333] animate-[fadein_500ms_ease] md:min-w-[2.667em]"
            >
              <ShieldCheck className="mr-2 h-7 w-7 text-[#7b5fe2]" />
              <span className="truncate text-[1.1487rem] font-medium">
                교수업적평가 공통기능
              </span>
            </NavLink>
            <div className="hidden w-full max-w-[550px] px-4 md:flex">
              <label className="relative w-full">
                <Search className="absolute left-3 top-2.5 h-4 w-4 text-[#959ba0]" />
                <input
                  className="w-full rounded-[4px] border border-[#d5d7d9] bg-white py-2 pl-9 pr-3 text-base text-[#333638] transition-none focus:border-[#7b5fe2] focus:outline-none"
                  placeholder="메뉴, 요구사항, requestId 검색"
                />
              </label>
            </div>
            <div className="ml-auto flex items-center gap-1">
              <span className="hidden rounded-full bg-[#7b5fe2] px-2 py-1 text-xs font-medium text-white sm:inline-flex">
                R09 시스템관리자
              </span>
              <span className="hidden text-[0.7579rem] text-[#6c7377] lg:inline">
                requestId 대기 중
              </span>
              <button
                className="inline-flex h-8 w-8 items-center justify-center rounded-[4px] text-[#333] transition-none hover:bg-[#f1ecff] hover:text-[#7b5fe2]"
                aria-label="도움말"
              >
                <HelpCircle className="h-5 w-5" />
              </button>
              <button
                className="inline-flex h-8 w-8 items-center justify-center rounded-[4px] text-[#333] transition-none hover:bg-[#f1ecff] hover:text-[#7b5fe2] md:hidden"
                aria-label="메뉴"
                aria-expanded={menuOpen}
                onClick={() => setMenuOpen((value) => !value)}
              >
                {menuOpen ? (
                  <X className="h-5 w-5" />
                ) : (
                  <Menu className="h-5 w-5" />
                )}
              </button>
            </div>
          </div>
        </div>
      </header>
      {menuOpen && (
        <button
          aria-label="메뉴 닫기"
          className="fixed inset-0 z-[900] bg-black/30 md:hidden"
          onClick={() => setMenuOpen(false)}
        />
      )}
      <div className="mx-auto grid max-w-[calc(17em+1110px)] grid-cols-1 gap-x-4 px-[0.67em] md:grid-cols-[17em_minmax(0,1fr)]">
        <aside
          className={`${menuOpen ? "fixed left-0 top-[3.25em] z-[1000] block h-[calc(100dvh-3.25em)] w-[17em] animate-[float-down_250ms_ease_forwards] bg-white p-3 shadow-[0_0_30px_-2px_rgba(0,0,0,0.5)]" : "hidden"} overflow-y-auto select-none border-r border-[#eaebec] md:sticky md:top-16 md:block md:h-[calc(100dvh-4em)] md:bg-transparent md:p-0 md:pt-4 md:shadow-none`}
        >
          <SidebarNav grouped={grouped} onNavigate={() => setMenuOpen(false)} />
        </aside>
        <main className="min-w-0 px-0 pb-16 pt-4 md:pb-0">
          <Outlet />
        </main>
      </div>
    </div>
  );
}

function SidebarNav({
  grouped,
  onNavigate,
}: {
  grouped: Record<string, typeof routes>;
  onNavigate: () => void;
}) {
  return (
    <>
      {Object.entries(grouped).map(([section, items]) => (
        <nav className="mb-4" key={section} aria-label={section}>
          <h2 className="mb-1 px-1 text-[0.7579rem] font-semibold uppercase tracking-wide text-[#959ba0]">
            {section}
          </h2>
          {items.map((route) => (
            <NavLink
              key={route.screenId}
              to={route.navPath}
              onClick={onNavigate}
              className={({ isActive }) =>
                `relative inline-flex h-[2.3rem] w-full items-center gap-2 rounded-[4px] px-1 text-[#333638] transition-none hover:bg-[#f1ecff] hover:text-[#7b5fe2] focus:bg-[#f1ecff] focus:text-[#7b5fe2] focus:outline-none ${isActive ? "bg-[#f1ecff] font-medium text-[#7b5fe2]" : ""}`
              }
            >
              <span
                className="h-2 w-2 rounded-full"
                style={{ backgroundColor: route.accent }}
              />
              <span className="truncate">{route.title}</span>
              <span className="ml-auto text-[0.7579rem] text-[#959ba0]">
                {route.screenId.replace("SCR-", "")}
              </span>
            </NavLink>
          ))}
        </nav>
      ))}
    </>
  );
}
