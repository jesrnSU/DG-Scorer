import type { HoleScore, RoundInput, UserScore } from './api';

// Expected format: header, Par row, then one player row.
export function parseRoundCsv(text: string): RoundInput {
  const lines = text.trim().split('\n');

  const headers = lines[0].split(',').map(value => value.trim());
  const parValues = lines[1].split(',').map(value => value.trim());

  const usernameColumn = headers.indexOf('PlayerName');
  const courseColumn = headers.indexOf('CourseName');
  const layoutColumn = headers.indexOf('LayoutName');
  const dateColumn = headers.indexOf('StartDate');

  const courseName = parValues[courseColumn];
  const courseLayout = parValues[layoutColumn];
  const startDate = parValues[dateColumn] ?? '';
  const date = convertDate(startDate);

  const scores: UserScore[] = [];

  for (let i = 2; i < lines.length; i++) {
    const playerValues = lines[i].split(',').map(value => value.trim());
    const username = playerValues[usernameColumn];
    const holes: HoleScore[] = [];

    for (let column = 0; column < headers.length; column++) {
      const columnName = headers[column];
      if (!/^Hole\d+$/.test(columnName)) continue;

      // For example, Hole1 becomes hole number 1.
      const holeNumber = Number(columnName.replace('Hole', ''));
      const par = Number(parValues[column]);
      const strokes = Number(playerValues[column]);

      holes.push({
        hole_number: holeNumber,
        par,
        strokes,
      });
    }

    scores.push({
      username: username,
      holes: holes,
    });
  }

  return {
    course_name: courseName,
    course_layout_name: courseLayout,
    date,
    user_scores: scores,
  };
}

function convertDate(date: string): string {
  // CSV: 2026-10-10 1542+0200 → API: 2026-10-10T15:42:00+02:00
  const [day, time] = date.split(' ');
  if (!day || !/^\d{4}[+-]\d{4}$/.test(time ?? '')) {
    throw new Error('StartDate must use YYYY-MM-DD HHmm+HHmm, for example 2026-10-10 1542+0200.');
  }
  const hours = time.slice(0, 2);
  const minutes = time.slice(2, 4);
  const offset = time.slice(4, 7) + ':' + time.slice(7, 9);
  return `${day}T${hours}:${minutes}:00${offset}`;
}