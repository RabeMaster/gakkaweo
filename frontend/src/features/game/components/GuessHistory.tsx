import { useMemo, useState } from "react";
import { sortGuessHistory, type GuessItem, type GuessSortOrder } from "@/features/game/guessHistory";
import { Button } from "@/shared/ui/Button";
import { SimilarityBadge } from "@/shared/ui/SimilarityBadge";

interface GuessHistoryProps {
  guesses: GuessItem[];
}

const PAGE_SIZE = 5;

const SORT_OPTIONS = [
  { value: "latest", label: "최신순" },
  { value: "similarity", label: "유사도 높은 순" },
] as const;

const ITEM_CLASS =
  "flex items-center justify-between border-4 border-black dark:border-white shadow-brutal bg-white dark:bg-gray-900 p-2 md:p-3";

const PLACEHOLDER_CLASS =
  "flex items-center justify-between border-4 border-transparent p-2 md:p-3 shadow-brutal invisible";

function PlaceholderRow() {
  return (
    <div className={PLACEHOLDER_CLASS} aria-hidden="true">
      <div className="flex items-center gap-3">
        <span className="text-sm font-bold tabular-nums shrink-0">#0</span>
        <span className="font-medium">&nbsp;</span>
      </div>
      <span className="inline-block border-2 border-transparent px-2 py-0.5 text-sm font-bold tabular-nums">0.0%</span>
    </div>
  );
}

export function GuessHistory({ guesses }: GuessHistoryProps) {
  const [page, setPage] = useState(0);
  const [order, setOrder] = useState<GuessSortOrder>("latest");

  const sorted = useMemo(() => sortGuessHistory(guesses, order), [guesses, order]);
  const totalPages = Math.max(1, Math.ceil(sorted.length / PAGE_SIZE));
  const safePage = Math.min(page, totalPages - 1);
  const pageGuesses = sorted.slice(safePage * PAGE_SIZE, (safePage + 1) * PAGE_SIZE);
  const placeholderCount = PAGE_SIZE - pageGuesses.length;

  function handleSortChange(value: GuessSortOrder) {
    setOrder(value);
    setPage(0);
  }

  return (
    <div className="@container space-y-3">
      <div className="flex flex-wrap items-center gap-x-4 gap-y-3">
        <h2 className="text-xl md:text-2xl font-extrabold">추측 기록</h2>
        {guesses.length > 1 && (
          <div
            role="radiogroup"
            aria-label="추측 기록 정렬"
            className="order-last @lg:order-none grid w-full @lg:w-auto grid-cols-[2fr_3fr] @lg:grid-cols-[5rem_7.5rem] border-2 border-black dark:border-white shadow-brutal-sm"
          >
            {SORT_OPTIONS.map(({ value, label }) => (
              <label key={value} className="relative cursor-pointer last:border-l-2 border-black dark:border-white">
                <input
                  type="radio"
                  name="guess-history-sort"
                  value={value}
                  checked={order === value}
                  onChange={() => handleSortChange(value)}
                  className="peer sr-only"
                />
                <span
                  className={[
                    "flex h-10 @lg:h-9 items-center justify-center gap-1 text-sm font-bold hover:underline underline-offset-4",
                    "peer-focus-visible:outline-3 peer-focus-visible:outline-offset-2 peer-focus-visible:outline-indigo-500 dark:peer-focus-visible:outline-indigo-400",
                    order === value
                      ? "bg-yellow-300 text-black"
                      : "bg-white dark:bg-gray-900 text-black dark:text-white",
                  ].join(" ")}
                >
                  {order === value && (
                    <svg width="15" height="15" viewBox="0 0 16 16" fill="none" aria-hidden="true">
                      <path d="m2.5 8 3.6 3.7 7.5-8" stroke="currentColor" strokeWidth="2.6" />
                    </svg>
                  )}
                  {label}
                </span>
              </label>
            ))}
          </div>
        )}
        {totalPages > 1 && (
          <div className="ml-auto flex items-center gap-2">
            <Button size="sm" variant="secondary" disabled={safePage === 0} onClick={() => setPage(safePage - 1)}>
              이전
            </Button>
            <span className="text-sm font-bold text-gray-500 dark:text-gray-400 tabular-nums" aria-live="polite">
              {safePage + 1} / {totalPages}
            </span>
            <Button
              size="sm"
              variant="secondary"
              disabled={safePage >= totalPages - 1}
              onClick={() => setPage(safePage + 1)}
            >
              다음
            </Button>
          </div>
        )}
      </div>

      <div className="space-y-3">
        {pageGuesses.map((guess) => (
          <div key={`${guess.attemptNumber}-${guess.guessText}`} className={ITEM_CLASS}>
            <div className="flex items-center gap-3">
              <span className="text-sm font-bold text-gray-500 dark:text-gray-400 tabular-nums shrink-0">
                #{guess.attemptNumber}
              </span>
              <span className="font-medium min-w-0 break-words">{guess.guessText}</span>
            </div>
            <SimilarityBadge similarity={guess.similarity} />
          </div>
        ))}
        {placeholderCount > 0 &&
          Array.from({ length: placeholderCount }, (_, i) => <PlaceholderRow key={`placeholder-${i}`} />)}
      </div>
    </div>
  );
}
