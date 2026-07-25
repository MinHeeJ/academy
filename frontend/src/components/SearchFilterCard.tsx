type Props = {
  keyword: string;
  isMutating: boolean;
  onKeywordChange: (value: string) => void;
  onSubmit: () => void;
  onReset: () => void;
};

export function SearchFilterCard({
  keyword,
  isMutating,
  onKeywordChange,
  onSubmit,
  onReset,
}: Props) {
  return (
    <section className="mb-3 rounded-[8px] border border-[#eaebec] bg-white shadow-[0_2px_6px_0_#00000014]">
      <div className="border-b border-[#eaebec] px-4 py-3">
        <h2 className="text-[0.8706rem] font-semibold uppercase tracking-wide text-[#959ba0]">
          Search / Filter
        </h2>
      </div>
      <div className="grid gap-3 p-4 sm:grid-cols-[minmax(0,1fr)_160px_112px_112px]">
        <input
          value={keyword}
          onChange={(event) => onKeywordChange(event.target.value)}
          className="w-full rounded-[4px] border border-[#d5d7d9] bg-white px-[0.65em] py-2 text-base text-[#333638] transition-none focus:border-[#7b5fe2] focus:outline-none"
          placeholder="keyword/date/status/scope 검색"
          disabled={isMutating}
        />
        <select className="box-border h-full cursor-pointer rounded-[4px] border border-[#d5d7d9] bg-white px-[0.65em] py-2 text-base font-medium transition-none focus:border-[#7b5fe2] focus:outline-none">
          <option>전체 상태</option>
          <option>ACTIVE</option>
          <option>DISABLED</option>
          <option>PENDING</option>
        </select>
        <button
          onClick={onSubmit}
          disabled={isMutating}
          className="inline-flex items-center justify-center gap-2 rounded-[4px] bg-[#7b5fe2] px-3 py-2 text-base font-medium leading-[1.2] text-white transition-none hover:bg-[#6547d8] disabled:cursor-not-allowed disabled:opacity-60"
        >
          조회
        </button>
        <button
          onClick={onReset}
          className="inline-flex items-center justify-center gap-2 rounded-[4px] bg-[#f2f3f3] px-3 py-2 text-base font-medium leading-[1.2] text-[#333638] transition-none hover:bg-[#eaebec]"
        >
          초기화
        </button>
      </div>
    </section>
  );
}
