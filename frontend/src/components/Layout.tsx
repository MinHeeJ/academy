import { Bell, HelpCircle, Search, Settings } from "lucide-react";
import { NavLink, Outlet } from "react-router-dom";
import { screens } from "../screens";
import { ScreenIcon } from "./Icons";

const groups = [
  "시스템 관리",
  "파일·데이터 관리",
  "보안·감사 관리",
  "시스템 운영 관리",
] as const;

export function Layout() {
  return (
    <div className="min-h-screen bg-[#f8f7fc] text-[#333638] antialiased dark:bg-black dark:text-white">
      <div className="fixed inset-0 -z-20 bg-[#f8f7fc] dark:bg-black" />
      <div className="fixed inset-x-0 top-0 -z-10 h-[640px] bg-gradient-to-b from-[#e1d5ff] to-[#f8f7fc] dark:from-[#1f1740] dark:to-black" />
      <header className="sticky top-0 z-50 h-[3.66em] border-b border-[#e9ebec] bg-white shadow-[0_0_0_1px_#e9ebec] md:h-16 dark:border-[#383838] dark:bg-[#1a1a1a]">
        <div className="mx-auto flex h-full max-w-[1110px] items-center px-4 md:px-6">
          <NavLink
            to="/admin/users"
            className="mr-4 flex min-w-[42px] items-center gap-2 motion-safe:animate-[fadein_.5s_ease] motion-reduce:animate-none"
          >
            <span className="inline-flex h-10 w-10 items-center justify-center rounded-full bg-[#7b5fe2] text-sm font-bold text-white shadow-[0_8px_18px_rgba(123,95,226,0.24)]">
              KN
            </span>
            <span className="hidden max-w-[250px] truncate font-semibold text-[#333638] md:block dark:text-white">
              한국교원대학교 교수업적평가시스템
            </span>
          </NavLink>
          <label className="mx-auto hidden max-w-[550px] flex-1 items-center gap-2 rounded-full border border-[#c0c3c5] bg-white px-3 py-2 transition-colors duration-200 focus-within:border-[#7b5fe2] focus-within:ring-2 focus-within:ring-[#7b5fe2]/30 md:flex dark:border-[#383838] dark:bg-[#1a1a1a]">
            <Search className="h-4 w-4 text-[#959b9f]" />
            <input
              className="w-full bg-transparent text-sm outline-none placeholder:text-[#959b9f]"
              placeholder="통합검색"
              aria-label="통합검색"
            />
          </label>
          <div className="ml-auto flex items-center gap-1 md:gap-2">
            {[Search, HelpCircle, Bell, Settings].map((Icon, index) => (
              <button
                key={index}
                className="inline-flex h-10 w-10 items-center justify-center rounded-full text-[#6c7377] transition-colors duration-200 hover:text-[#7b5fe2] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#7b5fe2] focus-visible:ring-offset-2 motion-reduce:transition-none"
                aria-label={`헤더 작업 ${index + 1}`}
              >
                <Icon className="h-5 w-5" />
              </button>
            ))}
            <button className="hidden rounded-full px-3.5 py-2 text-sm text-[#333638] transition-colors duration-200 hover:bg-[#f1ecff] hover:text-[#7b5fe2] md:inline-flex">
              로그인
            </button>
            <button className="rounded-full bg-[#7b5fe2] px-3.5 py-2 text-sm text-white transition-colors duration-200 hover:bg-[#5739c5] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#7b5fe2] focus-visible:ring-offset-2">
              사용자
            </button>
          </div>
        </div>
      </header>
      <main className="mx-auto grid max-w-[1110px] gap-4 px-4 pb-16 pt-6 md:grid-cols-[272px_minmax(0,1fr)] md:px-6 md:pt-8">
        <aside className="rounded-2xl bg-white p-3 shadow-[0_8px_24px_rgba(123,95,226,0.12)] md:sticky md:top-24 md:self-start dark:bg-[#1a1a1a]">
          <p className="px-3 pb-2 text-xs font-semibold uppercase tracking-[0.12em] text-[#959b9f]">
            공통기능 메뉴
          </p>
          <nav className="space-y-4" aria-label="주요 화면 메뉴">
            {groups.map((group) => (
              <div key={group}>
                <p className="px-3 pb-1 text-[0.7rem] font-bold text-[#6c7377]">
                  {group}
                </p>
                <div className="space-y-1">
                  {screens
                    .filter((screen) => screen.group === group)
                    .map((screen) => (
                      <NavLink
                        key={screen.route}
                        to={screen.route}
                        className={({ isActive }) =>
                          `flex min-h-[2.3rem] items-center gap-2 rounded-full px-3 py-2 text-left text-sm transition-colors duration-200 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#7b5fe2] focus-visible:ring-offset-2 motion-reduce:transition-none ${isActive ? "bg-[#f1ecff] text-[#7b5fe2] shadow-[-3px_0_0_#7b5fe2]" : "text-[#6c7377] hover:bg-[#f1ecff] hover:text-[#7b5fe2]"}`
                        }
                      >
                        <ScreenIcon
                          icon={screen.icon}
                          className="h-4 w-4 shrink-0"
                        />
                        <span className="truncate">{screen.title}</span>
                      </NavLink>
                    ))}
                </div>
              </div>
            ))}
          </nav>
        </aside>
        <section className="min-w-0">
          <Outlet />
        </section>
      </main>
    </div>
  );
}
