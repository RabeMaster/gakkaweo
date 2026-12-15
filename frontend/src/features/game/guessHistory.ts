export interface GuessItem {
  guessText: string;
  similarity: number;
  attemptNumber: number | null;
}

export type GuessSortOrder = "latest" | "similarity";

export function sortGuessHistory(guesses: readonly GuessItem[], order: GuessSortOrder) {
  const items = guesses.map((guess, index) => ({
    ...guess,
    attemptNumber: guess.attemptNumber ?? index + 1,
  }));

  if (order === "latest") {
    return items.reverse();
  }
  return items.sort((a, b) => b.similarity - a.similarity || b.attemptNumber - a.attemptNumber);
}
