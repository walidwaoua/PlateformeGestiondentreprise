import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom, timeout } from 'rxjs';
import { authConfig } from '../../../core/auth/auth.config';

interface StockAgentResponse {
  answer: string;
}

@Injectable({ providedIn: 'root' })
export class StockAgentApi {
  private readonly http = inject(HttpClient);

  ask(question: string): Promise<StockAgentResponse> {
    return firstValueFrom(this.http.post<StockAgentResponse>(
      `${authConfig.trustedApiBaseUrls[0]}/agents/stock/ask`, { question },
    ).pipe(timeout(180_000)));
  }
}
