@Entity
@Table(name = "orders")
class Order {
  @Id private Long id;
  private String total;
}
