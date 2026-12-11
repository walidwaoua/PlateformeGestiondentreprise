import { Component, input } from '@angular/core';

const paths = {
  logo: 'M12 2.5 21 7.5v9l-9 5-9-5v-9l9-5ZM3 7.5l9 5 9-5M12 12.5v9M7.5 5l9 5v4',
  dashboard: 'M3 3h7v7H3zM14 3h7v4h-7zM14 11h7v10h-7zM3 14h7v7H3z',
  box: 'm12 3 8 4.5v9L12 21l-8-4.5v-9L12 3ZM4 7.5l8 4.5 8-4.5M12 12v9',
  stock: 'm3 10 9-6 9 6M5 9v11h14V9M8 20v-8h8v8M8 16h8',
  orders: 'M6 7V4h12v3M4 7h16v13H4zM9 12h6',
  spark: 'M12 2c0 6.5 3.5 10 10 10-6.5 0-10 3.5-10 10 0-6.5-3.5-10-10-10 6.5 0 10-3.5 10-10Z',
  settings: 'M4 6h16M4 12h16M4 18h16M8 4v4M16 10v4M10 16v4',
  search: 'M20 20l-4-4M17.5 10.5a7 7 0 1 1-14 0 7 7 0 0 1 14 0Z',
  bell: 'M18 8a6 6 0 0 0-12 0c0 6-3 9-3 9h18s-3-3-3-9M10 21h4',
  moon: 'M20.8 15A9 9 0 0 1 9 3.2 9 9 0 1 0 20.8 15Z',
  sun: 'M12 2v2m0 16v2M2 12h2m16 0h2M5 5l1.5 1.5m11 11L19 19M5 19l1.5-1.5m11-11L19 5m-2 7a5 5 0 1 1-10 0 5 5 0 0 1 10 0Z',
  plus: 'M12 5v14M5 12h14',
  download: 'M12 3v12m-5-5 5 5 5-5M4 17v4h16v-4',
  warning: 'M12 9v4m0 4h.01M10.3 4l-8 15a1 1 0 0 0 .9 1.5h17.6a1 1 0 0 0 .9-1.5l-8-15a2 2 0 0 0-3.4 0Z',
  clock: 'M12 7v5l3 2m6-2a9 9 0 1 1-18 0 9 9 0 0 1 18 0Z',
  arrow: 'M4 12h15m-6-6 6 6-6 6',
  check: 'm5 12 4 4L19 6',
  close: 'm6 6 12 12M6 18 18 6',
  menu: 'M4 6h16M4 12h16M4 18h16',
  calendar: 'M4 6h16v15H4zM4 10h16M8 3v5M16 3v5',
  logout: 'M9 4H5v16h4M16 8l4 4-4 4M8 12h12',
} as const;

export type IconName = keyof typeof paths;

@Component({
  selector: 'app-icon',
  template: '<svg viewBox="0 0 24 24" aria-hidden="true"><path [attr.d]="paths[name()]" /></svg>',
  styles: [':host { display: inline-flex; width: 1.125em; height: 1.125em; flex: none; } svg { width: 100%; height: 100%; fill: none; stroke: currentColor; stroke-width: 1.7; stroke-linecap: round; stroke-linejoin: round; }'],
})
export class Icon {
  readonly name = input.required<IconName>();
  protected readonly paths = paths;
}
