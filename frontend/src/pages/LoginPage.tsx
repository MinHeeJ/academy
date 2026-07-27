import { FormEvent, useState } from "react";
import { useNavigate } from "react-router-dom";
import { login } from "../api/client";
import {
  ErrorState,
  LoadingState,
  SuccessToast,
} from "../components/StatePanels";

export function LoginPage() {
  const navigate = useNavigate();
  const [userId, setUserId] = useState("admin");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [success, setSuccess] = useState(false);
  const [loading, setLoading] = useState(false);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError("");
    setSuccess(false);
    if (!userId.trim() || !password.trim()) {
      setError("사용자 ID와 비밀번호를 모두 입력하세요.");
      return;
    }
    setLoading(true);
    const result = await login(userId, password);
    setLoading(false);
    if (!result.success) {
      setError(result.error?.message ?? "로그인 오류");
      return;
    }
    localStorage.setItem("academy.authenticated", "true");
    setSuccess(true);
    navigate("/admin/users");
  }

  return (
    <div className="relative grid min-h-svh bg-white lg:grid-cols-2">
      <section className="flex items-center justify-center px-6 py-10 lg:p-8">
        <div className="mx-auto flex w-full max-w-sm flex-col justify-center space-y-6">
          <div className="flex items-center justify-center gap-2">
            <div className="grid h-9 w-9 place-items-center rounded-lg bg-academy-navy text-sm font-bold text-white shadow-sm">
              KN
            </div>
            <span className="text-xl font-medium tracking-tight">
              KNUE Admin
            </span>
          </div>
          <div className="space-y-2 text-left">
            <h1 className="text-lg font-semibold tracking-tight">
              공통기능 로그인
            </h1>
            <p className="text-sm text-slate-500">
              한국교원대학교 교수업적평가시스템 관리 콘솔에 로그인하세요.
            </p>
          </div>
          <form onSubmit={submit} className="grid gap-4">
            <label className="grid gap-2 text-sm font-medium">
              사용자 ID
              <input
                className="h-9 w-full rounded-md border border-slate-300 bg-transparent px-3 py-1 text-sm shadow-sm transition-colors duration-200 placeholder:text-slate-400 focus-visible:border-academy-blue focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-academy-blue/30"
                value={userId}
                onChange={(e) => setUserId(e.target.value)}
                placeholder="admin"
              />
            </label>
            <label className="grid gap-2 text-sm font-medium">
              <span className="flex items-center justify-between">
                비밀번호
                <span className="text-xs font-normal text-slate-500 underline underline-offset-4">
                  운영자에게 문의
                </span>
              </span>
              <input
                className="h-9 w-full rounded-md border border-slate-300 bg-transparent px-3 py-1 text-sm shadow-sm transition-colors duration-200 placeholder:text-slate-400 focus-visible:border-academy-blue focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-academy-blue/30"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="비밀번호"
              />
            </label>
            {loading ? <LoadingState /> : null}
            {error ? <ErrorState message={error} /> : null}
            {success ? <SuccessToast message="로그인 성공" /> : null}
            <button
              className="inline-flex h-9 items-center justify-center gap-2 rounded-md bg-academy-navy px-4 py-2 text-sm font-medium text-white shadow-sm transition-all duration-200 hover:bg-academy-navy/90 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-academy-blue/40 disabled:pointer-events-none disabled:opacity-50"
              disabled={loading}
            >
              {loading ? "로그인 중..." : "로그인"}
            </button>
          </form>
          <p className="px-2 text-center text-xs leading-5 text-slate-500">
            로그인하면 개인정보 보호 및 감사 정책에 따른 접속 기록 수집에 동의한
            것으로 처리됩니다.
          </p>
        </div>
      </section>
      <section className="relative hidden overflow-hidden bg-slate-100 lg:block">
        <div className="absolute inset-0 bg-[radial-gradient(circle_at_top_left,#dbeafe,transparent_35%),linear-gradient(135deg,#f8fafc,#dbeafe)]" />
        <div className="absolute left-20 top-[15%] w-[760px] rounded-2xl border bg-white p-4 shadow-2xl">
          <div className="mb-4 flex h-11 items-center justify-between rounded-xl bg-slate-50 px-4">
            <div>
              <p className="text-xs text-slate-500">Dashboard Preview</p>
              <p className="text-sm font-semibold">공통관리 현황</p>
            </div>
            <div className="h-8 w-24 rounded-md bg-academy-navy" />
          </div>
          <div className="grid grid-cols-4 gap-3">
            {["사용자", "권한", "첨부", "배치"].map((label) => (
              <div key={label} className="rounded-xl border p-3">
                <p className="text-xs text-slate-500">{label}</p>
                <div className="mt-3 h-6 rounded bg-slate-100" />
              </div>
            ))}
          </div>
          <div className="mt-4 grid grid-cols-[1.3fr_0.7fr] gap-3">
            <div className="rounded-xl border p-4">
              <div className="h-44 rounded-lg bg-gradient-to-t from-blue-100 to-slate-50" />
            </div>
            <div className="space-y-3 rounded-xl border p-4">
              {[0, 1, 2, 3].map((item) => (
                <div key={item} className="flex items-center gap-3">
                  <div className="h-8 w-8 rounded-full bg-slate-100" />
                  <div className="h-3 flex-1 rounded bg-slate-100" />
                </div>
              ))}
            </div>
          </div>
        </div>
      </section>
    </div>
  );
}
