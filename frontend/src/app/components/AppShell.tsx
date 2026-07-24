import {
  ChevronRight,
  LogOut,
  PanelLeft,
  Search,
  ShieldCheck,
} from "lucide-react";
import { NavLink, Outlet, useLocation } from "react-router-dom";
import { screens } from "../screens";
import { Badge, Button, cx } from "./ui";

export function AppShell() {
  const location = useLocation();
  const current =
    screens.find((screen) => screen.route === location.pathname) ?? screens[0];
  const groups = Array.from(new Set(screens.map((screen) => screen.group)));

  return (
    <div className="min-h-svh bg-sidebar text-foreground lg:grid lg:grid-cols-[18rem_minmax(0,1fr)]">
      <aside className="sticky top-0 z-40 flex max-h-svh flex-col overflow-y-auto border-r border-sidebar-border bg-sidebar px-3 py-4 text-sidebar-foreground max-lg:relative max-lg:max-h-96">
        <div className="mb-4 flex items-center gap-3 rounded-lg px-3 py-2">
          <div className="grid size-9 place-items-center rounded-lg bg-sidebar-primary text-sm font-black text-sidebar-primary-foreground shadow-sm">
            K
          </div>
          <div className="min-w-0">
            <strong className="block truncate text-sm font-semibold">
              KNUE 교수업적평가시스템
            </strong>
            <span className="block truncate text-xs text-sidebar-foreground/65">
              공통기능 1차 관리 콘솔
            </span>
          </div>
        </div>
        <nav className="space-y-5" aria-label="관리 메뉴">
          {groups.map((group) => (
            <section key={group} className="space-y-1">
              <p className="px-3 text-xs font-semibold text-sidebar-foreground/55">
                {group}
              </p>
              {screens
                .filter((screen) => screen.group === group)
                .map((screen) => {
                  const Icon = screen.icon;
                  return (
                    <NavLink
                      className={({ isActive }) =>
                        cx(
                          "group flex min-h-9 items-center gap-2 rounded-md px-3 py-2 text-sm transition-all duration-200 hover:bg-sidebar-accent hover:text-sidebar-accent-foreground focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-sidebar-ring/25",
                          isActive &&
                            "bg-sidebar-accent text-sidebar-accent-foreground shadow-sm",
                        )
                      }
                      key={screen.route}
                      title={screen.title}
                      to={screen.route}
                    >
                      <Icon className="size-4 shrink-0 opacity-85" />
                      <span className="truncate">{screen.title}</span>
                      {screen.route === current.route && (
                        <ChevronRight className="ms-auto size-4 shrink-0" />
                      )}
                    </NavLink>
                  );
                })}
            </section>
          ))}
        </nav>
      </aside>
      <div className="min-w-0 rounded-none bg-background lg:m-2 lg:ms-0 lg:rounded-xl lg:shadow-sm">
        <header className="sticky top-0 z-30 h-16 border-b border-border bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/80">
          <div className="flex h-full items-center gap-3 px-4 sm:gap-4">
            <Button variant="outline" size="icon" aria-label="사이드바">
              <PanelLeft />
            </Button>
            <div className="h-6 w-px bg-border" />
            <div className="min-w-0 flex-1">
              <div className="flex items-center gap-2 text-xs text-muted-foreground">
                <span>공통관리</span>
                <ChevronRight className="size-3" />
                <span className="truncate">{current.group}</span>
              </div>
              <h1 className="truncate text-lg font-semibold tracking-tight sm:text-xl">
                {current.title}
              </h1>
            </div>
            <div className="hidden h-9 w-64 items-center gap-2 rounded-md border border-input bg-background px-3 text-sm text-muted-foreground shadow-sm md:flex">
              <Search className="size-4" />
              <span>전체 메뉴 검색</span>
            </div>
            <Badge>R09</Badge>
            <div className="hidden items-center gap-2 rounded-lg border border-border bg-card px-3 py-2 text-sm shadow-sm sm:flex">
              <ShieldCheck className="size-4 text-primary" />
              <strong>시스템관리자</strong>
            </div>
            <Button variant="ghost" size="icon" aria-label="로그아웃">
              <LogOut />
            </Button>
          </div>
        </header>
        <main className="px-4 py-6 @container sm:px-6">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
