export class OrderService {
  constructor(private http: HttpClient) {}

  list() {
    return this.http.get('/orders');
  }
}
