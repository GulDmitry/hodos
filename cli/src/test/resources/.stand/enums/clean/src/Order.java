@Entity
@Table(name = "orders")
class Order {
  @Id private Long id;

  @Enumerated(EnumType.STRING)
  private Status status;

  enum Status {
    OPEN,
    PAID,
    CLOSED
  }
}
