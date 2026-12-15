const API_BASE_URL = (
  import.meta.env.PUBLIC_API_BASE_URL ?? 'http://localhost:8080'
).replace(/\/$/, '');

export interface HoleScore {
  hole_number: number;
  par: number | null;
  strokes: number;
}

export interface User {
  id: number;
  username: string;
}

export interface UserScore {
  // Must match an existing user.
  username: string;
  holes: HoleScore[];
}

interface RoundDetails {
  course_name: string;
  course_layout_name: string;
  date: string; // RFC 3339 timestamp including timezone.
}

// Data the browser sends when creating a round.
export interface RoundInput extends RoundDetails {
  user_scores: UserScore[];
}

// The backend returns the requested player's scores when retrieving their rounds.
export interface Round extends RoundDetails, UserScore {
  id: number;
}

// Shared response handling for all API calls.
async function readResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const body = await response.json().catch(() => null);

    throw new Error(
      typeof body?.error === 'string'
        ? body.error
        : `Request failed (${response.status})`
    );
  }

  return response.json() as Promise<T>;
}

export async function saveRound(
  round: RoundInput
): Promise<{ id: number; message: string }> {
  const response = await fetch(`${API_BASE_URL}/api/v1/rounds`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(round),
  });

  return readResponse<{ id: number; message: string }>(response);
}

export async function getRound(id: number): Promise<Round> {
  const response = await fetch(`${API_BASE_URL}/api/v1/rounds/${id}`);
  return readResponse<Round>(response);
}

export async function getUserRounds(username: string): Promise<Round[]> {
  const query = new URLSearchParams({ username });
  const response = await fetch(`${API_BASE_URL}/api/v1/rounds?${query}`);
  return readResponse<Round[]>(response);
}

export async function getAllUsers(): Promise<User[]> {
  const response = await fetch(`${API_BASE_URL}/api/v1/users`);
  return readResponse<User[]>(response);
}
