import { Link } from "react-router-dom";
import { Card, CardContent } from "../components/ui";

export function NotFoundPage() {
  return (
    <Card className="mx-auto max-w-xl">
      <CardContent className="flex flex-col items-center gap-3 text-center">
        <p className="text-sm font-semibold text-muted-foreground">404</p>
        <h1 className="text-2xl font-bold tracking-tight">
          등록되지 않은 화면입니다
        </h1>
        <p className="text-sm text-muted-foreground">
          화면 목록에 없는 route로 접근했습니다. 메뉴에서 업무 화면을 다시
          선택하세요.
        </p>
        <Link
          className="mt-2 inline-flex h-9 items-center justify-center rounded-md border border-primary bg-primary px-4 py-2 text-sm font-medium text-primary-foreground shadow-sm transition-all duration-200 hover:bg-primary/90 focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-ring/20"
          to="/admin/users"
        >
          사용자 관리로 이동
        </Link>
      </CardContent>
    </Card>
  );
}
