type DetailDrawerProps = {
  selected: Record<string, unknown> | null;
  fallback: Record<string, unknown>;
};

export function DetailDrawer({ selected, fallback }: DetailDrawerProps) {
  return (
    <aside className="mt-4 rounded-[8px] border border-[#eaebec] bg-white shadow-[0_2px_6px_0_#00000014] xl:sticky xl:top-24">
      <div className="flex items-center justify-between border-b border-[#eaebec] px-4 py-3">
        <h2 className="text-[1.1487rem] font-normal leading-[1.2] text-[#333638]">
          상세 / before-after / trace
        </h2>
        <span className="rounded-full bg-[#eaebec] px-[0.42em] py-[0.21em] text-[0.7579rem] text-[#959ba0]">
          DetailDrawer
        </span>
      </div>
      <pre className="max-h-[420px] overflow-auto bg-[#f9f9f9] p-4 text-[0.8706rem] leading-[1.5] text-[#333638]">
        {JSON.stringify(selected ?? fallback, null, 2)}
      </pre>
    </aside>
  );
}
