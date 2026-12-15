import { expect, it } from "vitest";
import { sortGuessHistory } from "./guessHistory";

const guesses = [
  { guessText: "오늘 저녁에 고기를 먹었다", similarity: 28.8, attemptNumber: 1 },
  { guessText: "저녁에 외식을 했다", similarity: 14.6, attemptNumber: 2 },
  { guessText: "오늘도 고기를 먹었다", similarity: 27.6, attemptNumber: 3 },
  { guessText: "오늘 저녁을 먹었다", similarity: 26.3, attemptNumber: 4 },
  { guessText: "오늘도 저녁에 고기를 먹었다", similarity: 27.6, attemptNumber: 5 },
  { guessText: "친구와 저녁을 먹었다", similarity: 19.4, attemptNumber: 6 },
];

it("최신순은 마지막에 입력한 문장부터 표시합니다", () => {
  const sorted = sortGuessHistory(guesses, "latest");

  expect(sorted.map((guess) => guess.attemptNumber)).toEqual([6, 5, 4, 3, 2, 1]);
});

it("전체 기록을 유사도 높은 순으로 정렬하고 동점이면 최근 추측을 먼저 표시합니다", () => {
  const sorted = sortGuessHistory(guesses, "similarity");

  expect(sorted.map((guess) => guess.attemptNumber)).toEqual([1, 5, 3, 4, 6, 2]);
});

it("시도 번호가 없으면 정렬 전 입력 순서로 번호를 부여하고 기존 번호는 유지합니다", () => {
  const history = [
    { ...guesses[0], attemptNumber: null },
    { ...guesses[1], attemptNumber: 7 },
  ];

  expect(sortGuessHistory(history, "similarity").map((guess) => guess.attemptNumber)).toEqual([1, 7]);
  expect(sortGuessHistory(history, "latest").map((guess) => guess.attemptNumber)).toEqual([7, 1]);
  expect(history[0].attemptNumber).toBeNull();
});

it.each(["latest", "similarity"] as const)("%s 정렬 후에도 원본 입력 순서와 마지막 추측이 유지됩니다", (order) => {
  const history = structuredClone(guesses);

  sortGuessHistory(history, order);

  expect(history).toEqual(guesses);
});
