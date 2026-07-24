import { useMemo, useState } from "react";
import {
  Link,
  NavLink,
  Outlet,
  useLocation,
  useNavigate,
} from "react-router-dom";
import { Bell, ChevronRight, Menu, Search, X } from "lucide-react";
import { routeContracts, type RouteContract } from "../contracts";

const grouped = routeContracts.reduce<Record<string, RouteContract[]>>(
  (acc, contract) => {
    (acc[contract.menuGroup] ||= []).push(contract);
    return acc;
  },
  {},
);

function isActivePath(currentPath: string, itemRoute: string) {
  if (itemRoute === "/health")
    return currentPath === "/health" || currentPath === "/api/health";
  return currentPath === itemRoute;
}

export function AppShell() {
  const [mobileOpen, setMobileOpen] = useState(false);
  const [menuFilter, setMenuFilter] = useState("");
  const location = useLocation();
  const navigate = useNavigate();
  const filteredGroups = useMemo(() => {
    const query = menuFilter.trim().toLowerCase();
    if (!query) return grouped;
    return Object.entries(grouped).reduce<Record<string, RouteContract[]>>(
      (acc, [group, items]) => {
        const matches = items.filter((item) =>
          `${item.title} ${item.canonicalId} ${item.operationId} ${item.route}`
            .toLowerCase()
            .includes(query),
        );
        if (matches.length > 0) acc[group] = matches;
        return acc;
      },
      {},
    );
  }, [menuFilter]);

  const sidebar = (
    <aside className="h-full overflow-y-auto rounded-[16px] bg-white p-4 shadow-card lg:sticky lg:top-20 lg:max-h-[calc(100vh-6rem)]">
      <div className="mb-4 rounded-[16px] bg-[#f8f7fc] p-3">
        <div className="text-xs font-semibold uppercase tracking-wide text-[#959b9f]">
          Admin Navigation
        </div>
        <div className="mt-2 text-sm leading-5 text-[#6d7377]">
          Discourse Meta의 좌측 메뉴처럼 route 단위로 전환됩니다.
        </div>
      </div>
      <label className="relative mb-4 block">
        <Search
          className="absolute left-3 top-1/2 -translate-y-1/2 text-[#959b9f]"
          size={16}
        />
        <input
          className="h-10 w-full rounded-full border border-[#d4d7d9] bg-white px-4 pl-9 text-sm text-[#333638] placeholder:text-[#959b9f] focus:border-[#7b5fe2] focus:outline-none"
          placeholder="메뉴 필터"
          value={menuFilter}
          onChange={(event) => setMenuFilter(event.target.value)}
        />
      </label>
      {Object.entries(filteredGroups).map(([group, contracts]) => (
        <section key={group} className="mb-5">
          <h2 className="mb-2 px-3 text-xs font-semibold text-[#959b9f]">
            {group}
          </h2>
          <div className="space-y-1">
            {contracts.map((item) => (
              <NavLink
                key={item.canonicalId}
                to={item.route}
                onClick={() => setMobileOpen(false)}
                className={() => {
                  const active = isActivePath(location.pathname, item.route);
                  return `flex w-full items-center justify-between rounded-full px-3 py-2 text-left text-sm transition-colors duration-150 motion-reduce:transition-none ${active ? "bg-[#f1ecff] text-[#7b5fe2] shadow-[-3px_0_0_#7b5fe2]" : "text-[#333638] hover:bg-[#f1ecff] hover:text-[#7b5fe2]"}`;
                }}
              >
                <span className="truncate">{item.title} 화면</span>
                <ChevronRight size={14} />
              </NavLink>
            ))}
          </div>
        </section>
      ))}
    </aside>
  );

  return (
    <div className="min-h-screen bg-[#f8f7fc] text-[#333638] antialiased">
      <div className="fixed inset-0 -z-20 bg-[#f8f7fc]" />
      <div className="fixed inset-x-0 top-0 -z-10 h-[640px] bg-gradient-to-b from-[#e1d5ff] to-[#f8f7fc]" />
      <div className="pointer-events-none fixed right-[8%] top-28 -z-10 hidden size-36 rounded-full bg-[#7b5fe2]/10 blur-3xl xl:block" />
      <div className="pointer-events-none fixed left-[5%] top-80 -z-10 hidden size-28 rounded-full bg-[#e45735]/10 blur-3xl xl:block" />

      <header className="sticky top-0 z-50 h-[3.66em] bg-white shadow-sm transition-[background,box-shadow] duration-150 md:h-16 motion-reduce:transition-none">
        <div className="mx-auto flex h-full max-w-[1110px] items-center px-[0.67em]">
          <button
            className="inline-flex size-10 items-center justify-center rounded-full text-[#6d7377] transition-colors hover:text-[#333638] lg:hidden"
            aria-label="메뉴 열기"
            onClick={() => setMobileOpen(true)}
          >
            <Menu size={20} />
          </button>
          <Link
            to="/admin/users"
            className="flex h-[42px] min-w-[42px] items-center gap-2 rounded-full px-2 text-left transition-colors hover:bg-[#f1ecff]"
          >
            <span className="flex size-10 items-center justify-center rounded-full bg-[#7b5fe2] text-sm font-bold text-white">
              KN
            </span>
            <span className="hidden font-semibold md:block">
              교수업적평가시스템
            </span>
          </Link>
          <div className="mx-auto hidden max-w-[550px] flex-1 justify-center md:flex">
            <label className="relative w-full max-w-[550px]">
              <Search
                className="absolute left-4 top-1/2 -translate-y-1/2 text-[#959b9f]"
                size={18}
              />
              <input
                className="h-11 w-full rounded-full border border-[#d4d7d9] bg-white px-5 pl-11 text-base text-[#333638] placeholder:text-[#959b9f] focus:border-[#7b5fe2] focus:outline-none"
                placeholder="메뉴, 요구사항, operation 검색"
                value={menuFilter}
                onChange={(event) => setMenuFilter(event.target.value)}
              />
            </label>
          </div>
          <div className="ml-auto flex items-center gap-2">
            <button
              className="inline-flex size-10 items-center justify-center rounded-full text-[#6d7377] transition-colors hover:text-[#333638]"
              aria-label="알림"
            >
              <Bell size={18} />
            </button>
            <span className="hidden rounded-full bg-[#f1ecff] px-3 py-1 text-sm font-medium text-[#7b5fe2] sm:inline-flex">
              role R09
            </span>
            <button className="rounded-full bg-[#7b5fe2] px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-[#5739c5]">
              Profile
            </button>
          </div>
        </div>
      </header>

      {mobileOpen ? (
        <div
          className="fixed inset-0 z-[60] bg-black/20 p-4 lg:hidden"
          role="dialog"
          aria-modal="true"
        >
          <div className="mb-3 flex justify-end">
            <button
              className="inline-flex size-10 items-center justify-center rounded-full bg-white text-[#333638]"
              onClick={() => setMobileOpen(false)}
              aria-label="메뉴 닫기"
            >
              <X size={20} />
            </button>
          </div>
          {sidebar}
        </div>
      ) : null}

      <div className="mx-auto grid w-full max-w-[1110px] grid-cols-1 gap-6 px-4 pt-6 md:px-0 lg:grid-cols-[17em_minmax(0,1fr)]">
        <div className="hidden lg:block">{sidebar}</div>
        <main className="min-w-0 pb-12">
          <Outlet />
        </main>
      </div>

      <footer className="mx-auto flex max-w-[1110px] flex-wrap gap-4 px-4 py-10 text-sm text-[#6d7377] md:px-0">
        <button
          onClick={() => navigate("/admin/ui/reference")}
          className="text-[#7b5fe2] hover:text-[#5739c5] hover:underline"
        >
          레퍼런스 디자인 계약
        </button>
        <span>·</span>
        <span>Meta Discourse density, purple accent, rounded cards</span>
      </footer>
    </div>
  );
}
