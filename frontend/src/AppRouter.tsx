import { Navigate, Route, Routes } from "react-router-dom";
import { AppShell } from "./components/AppShell";
import { ResourcePage } from "./components/ResourcePage";
import { defaultRoute, routes, UiRoute } from "./routes/routeRegistry";

export function AppRouter() {
  return (
    <Routes>
      <Route element={<AppShell />}>
        <Route index element={<Navigate to={defaultRoute.navPath} replace />} />
        {routes.map((route) => (
          <Route
            key={route.screenId}
            path={route.route}
            element={<ScreenRoute route={route} />}
          />
        ))}
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  );
}

function ScreenRoute({ route }: { route: UiRoute }) {
  return <ResourcePage route={route} />;
}

function NotFoundPage() {
  return (
    <section className="rounded-[8px] border border-[#eaebec] bg-white p-6 shadow-[0_2px_6px_0_#00000014]">
      <p className="text-[0.7579rem] font-semibold uppercase tracking-wide text-[#959ba0]">
        404
      </p>
      <h1 className="mt-2 text-[2rem] font-normal leading-[1.2] text-[#333638]">
        등록되지 않은 route입니다.
      </h1>
      <p className="mt-2 text-[0.8706rem] leading-[1.4] text-[#6c7377]">
        ui-design.md 화면 목록에 정의된 메뉴를 사이드바에서 선택해 주세요.
      </p>
    </section>
  );
}
