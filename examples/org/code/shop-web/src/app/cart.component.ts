export class CartComponent {
  items: string[] = [];

  add(item: string): void {
    this.items.push(item);
  }
}
