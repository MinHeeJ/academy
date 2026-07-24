import { Loader2, LogIn } from "lucide-react";
import type { FormEvent } from "react";
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { login } from "../../services/api";
import { Button, Card, CardContent, FieldLabel, Input } from "../components/ui";

export function LoginPage() {
  const navigate = useNavigate();
  const [loginId, setLoginId] = useState("admin");
  const [password, setPassword] = useState("");
  const [message, setMessage] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setIsSubmitting(true);
    try {
      const user = await login(loginId, password);
      setMessage(`${user.fullName} 계정으로 로그인되었습니다.`);
      navigate("/admin/users");
    } catch (ex) {
      setMessage(
        ex instanceof Error ? ex.message : "로그인 중 오류가 발생했습니다.",
      );
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <main className="grid min-h-svh flex-col items-center justify-center bg-background lg:grid-cols-2 lg:px-0">
      <section className="px-6 py-8 lg:p-8">
        <div className="mx-auto flex w-full flex-col justify-center space-y-6 sm:w-[30rem] sm:p-8">
          <div className="mb-2 flex items-center justify-center gap-2">
            <div className="grid size-9 place-items-center rounded-lg bg-primary text-sm font-black text-primary-foreground">
              K
            </div>
            <span className="text-xl font-medium">KNUE CMS</span>
          </div>
          <Card className="mx-auto w-full max-w-sm">
            <CardContent className="space-y-5">
              <div className="space-y-2 text-start">
                <h1 className="text-lg font-semibold tracking-tight">
                  교수업적평가시스템 로그인
                </h1>
                <p className="text-sm text-muted-foreground">
                  시스템 공통관리 기능을 사용하려면 계정 정보를 입력하세요.
                </p>
              </div>
              <form className="grid gap-3" onSubmit={submit}>
                <label>
                  <FieldLabel>아이디</FieldLabel>
                  <Input
                    value={loginId}
                    onChange={(event) => setLoginId(event.target.value)}
                    autoComplete="username"
                  />
                </label>
                <label>
                  <FieldLabel>비밀번호</FieldLabel>
                  <Input
                    type="password"
                    value={password}
                    onChange={(event) => setPassword(event.target.value)}
                    autoComplete="current-password"
                  />
                </label>
                <Button
                  className="mt-2 w-full"
                  disabled={isSubmitting}
                  type="submit"
                >
                  {isSubmitting ? (
                    <Loader2 className="animate-spin" />
                  ) : (
                    <LogIn />
                  )}
                  로그인
                </Button>
              </form>
              {message && (
                <p className="rounded-md border border-border bg-muted px-3 py-2 text-sm font-medium text-foreground">
                  {message}
                </p>
              )}
              <p className="px-4 text-center text-xs text-muted-foreground">
                API 응답 기반 인증만 사용하며 브라우저 코드에 서버 주소를
                하드코딩하지 않습니다.
              </p>
            </CardContent>
          </Card>
        </div>
      </section>
      <section className="relative hidden h-full overflow-hidden bg-muted lg:block">
        <div className="absolute left-20 top-[15%] w-[48rem] rounded-2xl border border-border bg-card p-6 shadow-2xl">
          <div className="mb-5 flex items-center justify-between">
            <div>
              <p className="text-sm text-muted-foreground">KNUE 공통관리</p>
              <h2 className="text-2xl font-bold tracking-tight">
                업무 기준정보 통합 콘솔
              </h2>
            </div>
            <span className="rounded-full bg-primary/10 px-3 py-1 text-xs font-semibold text-primary">
              R09
            </span>
          </div>
          <div className="grid grid-cols-3 gap-4">
            {["시스템 관리", "평가 기준", "업무기간"].map((title) => (
              <div
                key={title}
                className="rounded-xl border border-border bg-background p-4 shadow-sm"
              >
                <p className="text-sm font-semibold">{title}</p>
                <div className="mt-4 h-2 rounded bg-muted" />
                <div className="mt-2 h-2 w-2/3 rounded bg-muted" />
              </div>
            ))}
          </div>
          <div className="mt-5 overflow-hidden rounded-xl border border-border">
            <div className="grid grid-cols-5 bg-muted px-4 py-3 text-xs font-semibold text-muted-foreground">
              <span>화면</span>
              <span>역할</span>
              <span>상태</span>
              <span>건수</span>
              <span>변경</span>
            </div>
            {[1, 2, 3, 4].map((row) => (
              <div
                key={row}
                className="grid grid-cols-5 border-t border-border px-4 py-3 text-sm"
              >
                <span>REQ-{114 + row}</span>
                <span>R09</span>
                <span>정상</span>
                <span>{row * 7}</span>
                <span>방금</span>
              </div>
            ))}
          </div>
        </div>
      </section>
    </main>
  );
}
